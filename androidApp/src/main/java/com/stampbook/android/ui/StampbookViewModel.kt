package com.stampbook.android.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.stampbook.shared.StampbookSdk
import com.stampbook.shared.domain.ImportOutcome
import com.stampbook.shared.geo.TicketStampStatus
import com.stampbook.shared.model.Airport
import com.stampbook.shared.model.Airline
import com.stampbook.shared.model.FlightTicket
import com.stampbook.shared.model.ManualFlightInput
import com.stampbook.shared.model.Passport
import com.stampbook.shared.model.PassportStamp
import com.stampbook.shared.model.SampleBoardingPass
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

/** V3: Pending stamp placement after Create Flight → Save & Stamp. */
data class PendingStampPlacement(
    val stampId: String,
    val ticketId: String,
    val countryCode: String,
    val countryName: String,
    val pageNumber: Int,
    val originIata: String,
    val destinationIata: String,
    val isRestamp: Boolean = false,
)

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

    /** V3: Pending stamp placement for free-place mode. */
    private val _pendingStampPlacement = MutableStateFlow<PendingStampPlacement?>(null)
    val pendingStampPlacement: StateFlow<PendingStampPlacement?> = _pendingStampPlacement.asStateFlow()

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

    fun ticketStampStatus(ticket: FlightTicket): TicketStampStatus =
        sdk.ticketStampStatus(ticket, stamps.value)

    fun ticketBadgeLabel(ticket: FlightTicket): String =
        sdk.ticketBadgeLabel(ticket, stamps.value)

    // === Create Flight & Stamp Placement ===

    fun searchAirports(query: String): List<Airport> = sdk.searchAirports(query)

    fun allAirports(): List<Airport> = sdk.allAirports()

    fun allAirlines(): List<Airline> = sdk.allAirlines()

    fun airport(iata: String): Airport? = sdk.airport(iata)

    /** Creates a flight from manual input. On success, sets up pendingStampPlacement for free-place mode. */
    fun createFlight(
        originIata: String,
        destinationIata: String,
        flightDateIso: String,
        airlineCode: String = "",
        flightNumber: String = "",
        seat: String? = null,
        gate: String? = null,
        onComplete: (Boolean) -> Unit,
    ) {
        viewModelScope.launch {
            val passengerName = passport.value?.holderName
                ?: passport.value?.displayName
                ?: "TRAVELER"
            val input = ManualFlightInput(
                airlineCode = airlineCode,
                flightNumber = flightNumber,
                originIata = originIata,
                destinationIata = destinationIata,
                flightDateIso = flightDateIso,
                seat = seat?.takeIf { it.isNotEmpty() },
                gate = gate?.takeIf { it.isNotEmpty() },
                cabinClass = null,
                passengerName = passengerName,
                pnr = null,
            )
            when (val outcome = sdk.importManual(input)) {
                is ImportOutcome.Collected -> {
                    val stamp = outcome.stamps.firstOrNull()
                    val ticket = outcome.tickets.firstOrNull()
                    if (stamp != null && ticket != null) {
                        _pendingStampPlacement.value = PendingStampPlacement(
                            stampId = stamp.id,
                            ticketId = ticket.id,
                            countryCode = stamp.countryCode,
                            countryName = stamp.countryName,
                            pageNumber = stamp.pageNumber,
                            originIata = originIata,
                            destinationIata = destinationIata,
                            isRestamp = false,
                        )
                    }
                    onComplete(true)
                }
                is ImportOutcome.AlreadyCollected -> {
                    _message.value = "That flight is already in your ticket box."
                    onComplete(false)
                }
                is ImportOutcome.Failed -> {
                    _message.value = outcome.message
                    onComplete(false)
                }
            }
        }
    }

    fun beginStampPlacement(ticket: FlightTicket) {
        viewModelScope.launch {
            val stamp = sdk.mintStampForTicket(ticket.id) ?: run {
                _message.value = "This flight cannot be stamped."
                return@launch
            }
            _pendingStampPlacement.value = PendingStampPlacement(
                stampId = stamp.id,
                ticketId = ticket.id,
                countryCode = stamp.countryCode,
                countryName = stamp.countryName,
                pageNumber = stamp.pageNumber,
                originIata = ticket.originIata,
                destinationIata = ticket.destinationIata,
                isRestamp = false,
            )
        }
    }

    fun beginRestamp(ticket: FlightTicket) {
        val stamp = stamps.value.firstOrNull { it.ticketId == ticket.id }
        if (stamp == null) {
            beginStampPlacement(ticket)
            return
        }
        _pendingStampPlacement.value = PendingStampPlacement(
            stampId = stamp.id,
            ticketId = ticket.id,
            countryCode = stamp.countryCode,
            countryName = stamp.countryName,
            pageNumber = stamp.pageNumber,
            originIata = ticket.originIata,
            destinationIata = ticket.destinationIata,
            isRestamp = true,
        )
    }

    /** V3 Free-Place: place stamp on the currently visible visa page. */
    fun placeStamp(stampId: String, pageNumber: Int, posX: Double, posY: Double) {
        // Dismiss first so UI teardown cannot treat a successful place as Cancel.
        _pendingStampPlacement.value = null
        viewModelScope.launch {
            sdk.placeStampOnPage(stampId, pageNumber, posX, posY)
        }
    }

    /** Add a blank visa page; returns the new page number. */
    fun addVisaPage(onCreated: (Int) -> Unit) {
        viewModelScope.launch {
            val page = sdk.addVisaPage()
            onCreated(page)
        }
    }

    /** Effective visa page count (persisted + stamped). */
    fun passportVisaPageCount(stamps: List<PassportStamp>, passport: Passport?): Int {
        val stamped = stamps.maxOfOrNull { it.pageNumber } ?: 0
        val persisted = passport?.visaPageCount ?: 1
        return maxOf(persisted, stamped, 1)
    }

    /** Cancel pending stamp placement without placing. */
    fun cancelStampPlacement() {
        val pending = _pendingStampPlacement.value
        _pendingStampPlacement.value = null
        if (pending == null || pending.isRestamp) return
        viewModelScope.launch {
            sdk.deleteUnconfirmedStamp(pending.stampId)
        }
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
