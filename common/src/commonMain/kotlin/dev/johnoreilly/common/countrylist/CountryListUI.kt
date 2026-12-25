@file:OptIn(ExperimentalMaterial3Api::class)

package dev.johnoreilly.common.countrylist

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import bikeshare.common.generated.resources.Res
import bikeshare.common.generated.resources.allDrawableResources
import com.slack.circuit.codegen.annotations.CircuitInject
import dev.johnoreilly.common.networklist.NetworkView
import dev.johnoreilly.common.screens.CountryListScreen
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
            LazyColumn(
                modifier = Modifier
                    .padding(innerPadding)
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                contentPadding = PaddingValues(bottom = LocalBottomOverlayHeight.current),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                if (state.favouriteNetworks.isNotEmpty()) {
                    item { SectionHeader("Favourites") }
                    items(state.favouriteNetworks) { network ->
                        NetworkView(network) {
                            state.eventSink(CountryListScreen.Event.FavouriteClicked(network, twoPane))
                        }
                    }
                    item { SectionHeader("Countries") }
                }
                items(state.countryList) { country ->
                    CountryView(country) {
                        state.eventSink(CountryListScreen.Event.CountryClicked(country.code))
                    }
                }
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