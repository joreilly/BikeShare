package dev.johnoreilly.common.stationlist

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.repeatOnLifecycle
import com.slack.circuit.codegen.annotations.CircuitInject
import com.slack.circuit.runtime.Navigator
import com.slack.circuit.runtime.presenter.Presenter
import dev.johnoreilly.common.remote.Station
import dev.johnoreilly.common.repository.CityBikesRepository
import dev.johnoreilly.common.screens.StationListScreen
import me.tatarka.inject.annotations.Assisted
import me.tatarka.inject.annotations.Inject
import software.amazon.lastmile.kotlin.inject.anvil.AppScope

@CircuitInject(StationListScreen::class, AppScope::class)
@Inject
class StationListPresenter(
    @Assisted private val screen: StationListScreen,
    @Assisted private val navigator: Navigator,
    private val cityBikesRepository: CityBikesRepository
) : Presenter<StationListScreen.State> {
    @Composable
    override fun present(): StationListScreen.State {
        val groupedNetworkList by cityBikesRepository.groupedNetworkList.collectAsState()
        val network = remember(screen, groupedNetworkList) {
            groupedNetworkList.values.firstNotNullOfOrNull { networks ->
                networks.firstOrNull { it.id == screen.networkId }
            }
        }

        val favouriteNetworks by remember { cityBikesRepository.favouriteNetworks }.collectAsState(emptyList())
        val isFavouriteNetwork = favouriteNetworks.any { it.id == screen.networkId }
        // Not collectAsState, which would briefly keep the previous network's when the screen changes
        var favouriteStationIds by remember(screen) { mutableStateOf(emptySet<String>()) }
        LaunchedEffect(screen) {
            cityBikesRepository.favouriteStationIds(screen.networkId).collect { favouriteStationIds = it }
        }

        LaunchedEffect(screen) { cityBikesRepository.setLastNetwork(screen.networkId) }

        // Keyed on the screen: in the two-pane layout this presenter is reused when another network
        // is selected, and mustn't carry on showing the previous one's stations.
        // Null until the first successful load; later failures keep the last known stations.
        var stations by remember(screen) { mutableStateOf<List<Station>?>(null) }
        var loadFailed by remember(screen) { mutableStateOf(false) }
        var retryCount by remember(screen) { mutableIntStateOf(0) }

        val lifecycleOwner = LocalLifecycleOwner.current
        LaunchedEffect(screen, retryCount, lifecycleOwner) {
            lifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                cityBikesRepository.pollStations(screen.networkId).collect { result ->
                    result.onSuccess { stations = it }
                    loadFailed = result.isFailure
                }
            }
        }

        return StationListScreen.State(
            networkId = screen.networkId,
            network = network,
            stationList = stations.orEmpty(),
            isLoadingStations = stations == null && !loadFailed,
            isFavouriteNetwork = isFavouriteNetwork,
            favouriteStationIds = favouriteStationIds,
            loadError = if (stations == null && loadFailed) "Could not load stations" else null,
        ) { event ->
            when (event) {
                StationListScreen.Event.BackClicked -> navigator.pop()
                StationListScreen.Event.ToggleFavouriteNetwork ->
                    cityBikesRepository.setFavouriteNetwork(screen.networkId, !isFavouriteNetwork)
                is StationListScreen.Event.ToggleFavouriteStation ->
                    cityBikesRepository.setFavouriteStation(
                        screen.networkId, event.stationId, event.stationId !in favouriteStationIds
                    )
                StationListScreen.Event.Retry -> {
                    loadFailed = false
                    retryCount++
                }
            }
        }
    }
}
