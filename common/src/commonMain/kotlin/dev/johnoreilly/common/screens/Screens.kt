package dev.johnoreilly.common.screens

import com.slack.circuit.runtime.CircuitUiEvent
import com.slack.circuit.runtime.CircuitUiState
import com.slack.circuit.runtime.screen.ParcelableScreen
import dev.johnoreilly.common.model.Network
import dev.johnoreilly.common.remote.Station
import dev.johnoreilly.common.search.SearchResults
import dev.johnoreilly.common.viewmodel.Country


@Target(AnnotationTarget.CLASS)
@Retention(AnnotationRetention.BINARY)
annotation class Parcelize


@Parcelize
data object CountryListScreen : ParcelableScreen {
    data class State(
        val countryList: List<Country>,
        val favouriteNetworks: List<Network> = emptyList(),
        val searchQuery: String = "",
        /** Shown instead of the countries and favourites; null when nothing's being searched for */
        val searchResults: SearchResults? = null,
        val loadError: String? = null,
        val eventSink: (Event) -> Unit
    ) : CircuitUiState

    sealed class Event : CircuitUiEvent {
        data class CountryClicked(val countryCode: String) : Event()
        data class SearchChanged(val query: String) : Event()
        /** [twoPane] is whether the window is wide enough to show networks and stations side by side */
        data class NetworkClicked(val network: Network, val twoPane: Boolean) : Event()
        data object Retry : Event()
    }
}

@Parcelize
data class NetworkListScreen(
    val countryCode: String,
    /** The network to start with selected in the two-pane layout */
    val initialNetworkId: String? = null,
) : ParcelableScreen {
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
        val isFavouriteNetwork: Boolean = false,
        val favouriteStationIds: Set<String> = emptySet(),
        /** Set only when there are no stations to show because they couldn't be loaded */
        val loadError: String? = null,
        val eventSink: (Event) -> Unit
    ) : CircuitUiState

    sealed class Event : CircuitUiEvent {
        data object BackClicked : Event()
        data object Retry : Event()
        data object ToggleFavouriteNetwork : Event()
        data class ToggleFavouriteStation(val stationId: String) : Event()
    }
}

/** The screens leading to [network]'s stations, for going straight there from the country list. */
internal fun stationScreensFor(network: Network, twoPane: Boolean): List<ParcelableScreen> =
    if (twoPane) listOf(NetworkListScreen(network.country, initialNetworkId = network.id))
    else listOf(NetworkListScreen(network.country), StationListScreen(network.id))
