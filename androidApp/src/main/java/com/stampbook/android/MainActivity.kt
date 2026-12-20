package com.stampbook.android

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.stampbook.android.ui.StampbookApp
import com.stampbook.shared.createStampbookSdk

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val sdk = createStampbookSdk(applicationContext)
        setContent {
            StampbookApp(sdk = sdk)
        }
    }
}
