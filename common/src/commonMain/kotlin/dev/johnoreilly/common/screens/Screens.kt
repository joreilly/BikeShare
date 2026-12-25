package dev.johnoreilly.common.screens

import com.slack.circuit.runtime.CircuitUiEvent
import com.slack.circuit.runtime.CircuitUiState
import com.slack.circuit.runtime.screen.ParcelableScreen
import dev.johnoreilly.common.model.Network
import dev.johnoreilly.common.remote.Station
import dev.johnoreilly.common.viewmodel.Country


@Target(AnnotationTarget.CLASS)
@Retention(AnnotationRetention.BINARY)
annotation class Parcelize


@Parcelize
data object CountryListScreen : ParcelableScreen {
    data class State(
        val countryList: List<Country>,
        val loadError: String? = null,
        val eventSink: (Event) -> Unit
    ) : CircuitUiState

    sealed class Event : CircuitUiEvent {
        data class CountryClicked(val countryCode: String) : Event()
        data object Retry : Event()
    }
}

@Parcelize
data class NetworkListScreen(val countryCode: String) : ParcelableScreen {
    data class State(
        val countryCode: String,
        val countryName: String,
        val networkList: List<Network>,
        val selectedNetworkId: String? = null,
        val stationListState: StationListScreen.State?,
        val eventSink: (Event) -> Unit
    ) : CircuitUiState

    sealed class Event : CircuitUiEvent {
        data class NetworkClicked(val networkId: String) : Event()
        data class SelectNetwork(val networkId: String) : Event()
        data object BackClicked : Event()
    }
}

@Parcelize
data class StationListScreen(val networkId: String) : ParcelableScreen {
    data class State(
        val networkId: String,
        /** Null until the network list has loaded */
        val network: Network?,
        val stationList: List<Station>,
        val isLoadingStations: Boolean,
        /** Set only when there are no stations to show because they couldn't be loaded */
        val loadError: String? = null,
        val eventSink: (Event) -> Unit
    ) : CircuitUiState

    sealed class Event : CircuitUiEvent {
        data object BackClicked : Event()
        data object Retry : Event()
    }
}