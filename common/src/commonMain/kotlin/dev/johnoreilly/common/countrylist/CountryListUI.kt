@file:OptIn(ExperimentalMaterial3Api::class)

package dev.johnoreilly.common.countrylist

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.*
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import bikeshare.common.generated.resources.Res
import bikeshare.common.generated.resources.allDrawableResources
import com.slack.circuit.codegen.annotations.CircuitInject
import dev.johnoreilly.common.model.Network
import dev.johnoreilly.common.networklist.NetworkView
import dev.johnoreilly.common.screens.CountryListScreen
import dev.johnoreilly.common.search.SearchResults
import dev.johnoreilly.common.ui.LocalBottomOverlayHeight
import dev.johnoreilly.common.ui.isTwoPaneWindow
import dev.johnoreilly.common.ui.theme.LocalBikeShareColors
import dev.johnoreilly.common.viewmodel.Country
import org.jetbrains.compose.resources.ExperimentalResourceApi
import org.jetbrains.compose.resources.painterResource
import software.amazon.lastmile.kotlin.inject.anvil.AppScope


@CircuitInject(CountryListScreen::class, AppScope::class)
@Composable
fun CountryListUi(state: CountryListScreen.State, modifier: Modifier = Modifier) {
    val twoPane = isTwoPaneWindow()
    Scaffold(
        modifier = modifier, 
        topBar = { 
            TopAppBar(
                title = { Text("Choose a Country", style = MaterialTheme.typography.titleLarge) },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = LocalBikeShareColors.current.appBar,
                    titleContentColor = LocalBikeShareColors.current.onAppBar
                )
            ) 
        }
    ) { innerPadding ->
        if (state.countryList.isEmpty()) {
            // Nothing cached yet: show the first load, or why it failed, rather than an empty screen
            Column(
                modifier = Modifier.padding(innerPadding).fillMaxSize(),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                if (state.loadError != null) {
                    Text(state.loadError, style = MaterialTheme.typography.titleMedium)
                    Spacer(Modifier.height(16.dp))
                    Button(onClick = { state.eventSink(CountryListScreen.Event.Retry) }) {
                        Text("Retry")
                    }
                } else {
                    CircularProgressIndicator()
                }
            }
        } else {
            Column(
                modifier = Modifier
                    .padding(innerPadding)
                    .consumeWindowInsets(innerPadding)
                    .imePadding()
                    .padding(horizontal = 12.dp, vertical = 8.dp),
            ) {
                SearchField(
                    query = state.searchQuery,
                    onQueryChange = { state.eventSink(CountryListScreen.Event.SearchChanged(it)) },
                )
                Spacer(Modifier.height(8.dp))

                val onCountryClick = { country: Country ->
                    state.eventSink(CountryListScreen.Event.CountryClicked(country.code))
                }
                val onNetworkClick = { network: Network ->
                    state.eventSink(CountryListScreen.Event.NetworkClicked(network, twoPane))
                }
                if (state.searchResults != null) {
                    SearchResultList(state.searchQuery, state.searchResults, onCountryClick, onNetworkClick)
                } else {
                    CountryList(state.countryList, state.favouriteNetworks, onCountryClick, onNetworkClick)
                }
            }
        }
    }
}

@Composable
private fun SearchField(query: String, onQueryChange: (String) -> Unit) {
    val focusManager = LocalFocusManager.current
    OutlinedTextField(
        value = query,
        onValueChange = onQueryChange,
        modifier = Modifier.fillMaxWidth(),
        placeholder = { Text("Search cities, countries and networks", maxLines = 1, overflow = TextOverflow.Ellipsis) },
        leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
        trailingIcon = {
            if (query.isNotEmpty()) {
                IconButton(onClick = { onQueryChange("") }) {
                    Icon(Icons.Default.Close, contentDescription = "Clear search")
                }
            }
        },
        singleLine = true,
        shape = CircleShape,
        // Results show as you type, so the keyboard's search key only needs to put it away
        keyboardOptions = KeyboardOptions(autoCorrectEnabled = false, imeAction = ImeAction.Search),
        keyboardActions = KeyboardActions(onSearch = { focusManager.clearFocus() }),
        colors = OutlinedTextFieldDefaults.colors(
            focusedContainerColor = LocalBikeShareColors.current.card,
            unfocusedContainerColor = LocalBikeShareColors.current.card,
            unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant,
        ),
    )
}

@Composable
private fun CountryList(
    countries: List<Country>,
    favouriteNetworks: List<Network>,
    onCountryClick: (Country) -> Unit,
    onNetworkClick: (Network) -> Unit,
) {
    LazyColumn(
        contentPadding = PaddingValues(bottom = LocalBottomOverlayHeight.current),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        if (favouriteNetworks.isNotEmpty()) {
            item { SectionHeader("Favourites") }
            items(favouriteNetworks) { network ->
                NetworkView(network) { onNetworkClick(network) }
            }
            item { SectionHeader("Countries") }
        }
        items(countries) { country ->
            CountryView(country, onCountryClick)
        }
    }
}

@Composable
private fun SearchResultList(
    query: String,
    results: SearchResults,
    onCountryClick: (Country) -> Unit,
    onNetworkClick: (Network) -> Unit,
) {
    if (results.isEmpty) {
        Text(
            text = "No cities, countries or networks match \"${query.trim()}\"",
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth().padding(24.dp),
        )
        return
    }

    val listState = rememberLazyListState()
    // The best matches are at the top, so go back there when the results change
    LaunchedEffect(query) { listState.scrollToItem(0) }
    LazyColumn(
        state = listState,
        contentPadding = PaddingValues(bottom = LocalBottomOverlayHeight.current),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        if (results.countries.isNotEmpty()) {
            item { SectionHeader("Countries") }
            items(results.countries) { country ->
                CountryView(country, onCountryClick)
            }
        }
        if (results.networks.isNotEmpty()) {
            item { SectionHeader("Networks") }
            items(results.networks) { (network, countryName) ->
                NetworkView(network, countryName = countryName) { onNetworkClick(network) }
            }
        }
    }
}


@Composable
private fun SectionHeader(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.titleSmall,
        color = MaterialTheme.colorScheme.primary,
        modifier = Modifier.padding(start = 4.dp, top = 8.dp).semantics { heading() }
    )
}

@OptIn(ExperimentalResourceApi::class)
@Composable
fun CountryView(country: Country, countrySelected: (country: Country) -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = { countrySelected(country) }),
        shape = RoundedCornerShape(8.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        colors = CardDefaults.cardColors(
            containerColor = LocalBikeShareColors.current.card
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            val flagDrawable = Res.allDrawableResources["flag_${country.code.lowercase()}"]
            if (flagDrawable != null) {
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(RoundedCornerShape(4.dp))
                        .background(MaterialTheme.colorScheme.surfaceVariant)
                        .padding(4.dp)
                ) {
                    Image(
                        painterResource(flagDrawable),
                        modifier = Modifier.size(40.dp),
                        contentDescription = country.displayName
                    )
                }
            }

            Spacer(modifier = Modifier.width(16.dp))
            Text(
                text = country.displayName, 
                style = MaterialTheme.typography.bodyLarge,
                fontWeight = FontWeight.Medium
            )
        }
    }
}