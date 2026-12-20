package com.stampbook.android.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.stampbook.shared.model.SampleBoardingPass

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ScanPassSheet(
    samples: List<SampleBoardingPass>,
    onImportSample: (String) -> Unit,
    onImportRaw: (String) -> Unit,
    onDismiss: () -> Unit,
) {
    var pasted by remember { mutableStateOf("") }

    ModalBottomSheet(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Text("Collect a boarding pass")
            Text("Camera scanning can be wired to ML Kit later. For now, import a sample pass or paste a BCBP string.")

            samples.forEach { sample ->
                Button(
                    onClick = { onImportSample(sample.id) },
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text("${sample.route}  ·  ${sample.label}")
                }
            }

            Spacer(Modifier.height(4.dp))
            OutlinedTextField(
                value = pasted,
                onValueChange = { pasted = it },
                modifier = Modifier.fillMaxWidth(),
                label = { Text("Paste BCBP barcode") },
                minLines = 3,
            )
            Button(
                onClick = { onImportRaw(pasted) },
                enabled = pasted.isNotBlank(),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text("Import pasted barcode")
            }
            TextButton(onClick = onDismiss, modifier = Modifier.fillMaxWidth()) {
                Text("Close")
            }
            Spacer(Modifier.height(24.dp))
        }
    }
}
