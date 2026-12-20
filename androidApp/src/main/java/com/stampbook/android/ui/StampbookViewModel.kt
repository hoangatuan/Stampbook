package com.stampbook.android.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.stampbook.shared.StampbookSdk
import com.stampbook.shared.domain.ImportOutcome
import com.stampbook.shared.model.FlightTicket
import com.stampbook.shared.model.Passport
import com.stampbook.shared.model.PassportStamp
import com.stampbook.shared.model.SampleBoardingPass
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class StampbookViewModel(
    val sdk: StampbookSdk,
) : ViewModel() {
    val passport: StateFlow<Passport?> = sdk.observePassport()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

    val tickets: StateFlow<List<FlightTicket>> = sdk.observeTickets()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val stamps: StateFlow<List<PassportStamp>> = sdk.observeStamps()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val samples: List<SampleBoardingPass> = sdk.samplePasses()

    private val _message = MutableStateFlow<String?>(null)
    val message: StateFlow<String?> = _message.asStateFlow()

    private val _needsOnboarding = MutableStateFlow(true)
    val needsOnboarding: StateFlow<Boolean> = _needsOnboarding.asStateFlow()

    init {
        viewModelScope.launch {
            sdk.bootstrap()
            _needsOnboarding.value = sdk.needsOnboarding()
        }
    }

    fun completeOnboarding() {
        _needsOnboarding.value = false
    }

    fun importSample(sampleId: String) {
        viewModelScope.launch {
            _message.value = describe(sdk.importSample(sampleId))
        }
    }

    fun importRaw(raw: String) {
        viewModelScope.launch {
            _message.value = describe(sdk.importRaw(raw))
        }
    }

    fun clearMessage() {
        _message.value = null
    }

    private fun describe(outcome: ImportOutcome): String = when (outcome) {
        is ImportOutcome.Collected -> {
            val route = outcome.tickets.joinToString { "${it.originIata} → ${it.destinationIata}" }
            "Collected $route"
        }
        is ImportOutcome.AlreadyCollected -> "That flight is already in your ticket box."
        is ImportOutcome.Failed -> outcome.message
    }

    companion object {
        fun factory(sdk: StampbookSdk): ViewModelProvider.Factory =
            object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    return StampbookViewModel(sdk) as T
                }
            }
    }
}
