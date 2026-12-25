package dev.johnoreilly.common.countrylist

import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import com.slack.circuit.codegen.annotations.CircuitInject
import com.slack.circuit.retained.rememberRetained
import com.slack.circuit.runtime.Navigator
import com.slack.circuit.runtime.presenter.Presenter
import dev.johnoreilly.common.getCountryName
import dev.johnoreilly.common.repository.CityBikesRepository
import dev.johnoreilly.common.screens.CountryListScreen
import dev.johnoreilly.common.screens.NetworkListScreen
import dev.johnoreilly.common.screens.stationScreensFor
import dev.johnoreilly.common.search.searchNetworks
import dev.johnoreilly.common.viewmodel.Country
import me.tatarka.inject.annotations.Assisted
import me.tatarka.inject.annotations.Inject
import software.amazon.lastmile.kotlin.inject.anvil.AppScope

@CircuitInject(CountryListScreen::class, AppScope::class)
@Inject
class CountryListPresenter(
    @Assisted private val navigator: Navigator,
    private val cityBikesRepository: CityBikesRepository
) : Presenter<CountryListScreen.State> {
    @Composable
    override fun present(): CountryListScreen.State {
        val groupedNetworkList by cityBikesRepository.groupedNetworkList.collectAsState()
        val loadError by cityBikesRepository.networkListLoadError.collectAsState()
        val favouriteNetworks by remember { cityBikesRepository.favouriteNetworks }.collectAsState(emptyList())
        val countryList = remember(groupedNetworkList) {
            groupedNetworkList.keys.map { countryCode -> Country(countryCode, getCountryName(countryCode)) }
                .sortedBy { it.displayName }
        }
        var searchQuery by rememberRetained { mutableStateOf("") }
        val searchResults = remember(searchQuery, countryList, groupedNetworkList) {
            searchNetworks(searchQuery, countryList, groupedNetworkList.values.flatten())
        }
        return CountryListScreen.State(
            countryList = countryList,
            favouriteNetworks = favouriteNetworks,
            searchQuery = searchQuery,
            searchResults = searchResults,
            loadError = loadError,
        ) { event ->
            when (event) {
                is CountryListScreen.Event.CountryClicked -> navigator.goTo(NetworkListScreen(event.countryCode))
                is CountryListScreen.Event.NetworkClicked ->
                    // Only the stations themselves, so that Back returns here
                    navigator.goTo(stationScreensFor(event.network, event.twoPane).last())
                is CountryListScreen.Event.SearchChanged -> searchQuery = event.query
                CountryListScreen.Event.Retry -> cityBikesRepository.refreshNetworkList()
            }
        }
    }
}
