@file:OptIn(ExperimentalMaterial3Api::class)

package dev.johnoreilly.common.stationlist

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.DirectionsBike
import androidx.compose.material.icons.filled.LocalParking
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ProgressIndicatorDefaults
import androidx.compose.material3.ProvideTextStyle
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import bikeshare.common.generated.resources.Res
import bikeshare.common.generated.resources.ic_bike
import com.slack.circuit.codegen.annotations.CircuitInject
import dev.johnoreilly.common.remote.Station
import dev.johnoreilly.common.remote.freeBikes
import dev.johnoreilly.common.remote.stableId
import dev.johnoreilly.common.screens.StationListScreen
import dev.johnoreilly.common.ui.FavouriteButton
import dev.johnoreilly.common.ui.LocalBottomOverlayHeight
import dev.johnoreilly.common.ui.theme.LocalAvailabilityColors
import dev.johnoreilly.common.ui.theme.LocalBikeShareColors
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.ui.tooling.preview.Preview
import software.amazon.lastmile.kotlin.inject.anvil.AppScope



/** Some networks don't report empty slots, which isn't the same as having none. */
fun Station.emptySlotsText(): String = empty_slots?.toString() ?: "–"

/** Fraction of this station's docks that currently hold a bike. */
fun Station.bikeAvailability(): Float {
    val totalSlots = freeBikes() + (empty_slots ?: 0)
    return if (totalSlots > 0) freeBikes().toFloat() / totalSlots else 0f
}

/**
 * The colour standing for how well stocked a station is. Shared by the list rows and the map
 * markers, so a station reads the same way whichever view it is being looked at in.
 */
@Composable
@ReadOnlyComposable
fun Station.availabilityColor(): Color {
    val colors = LocalAvailabilityColors.current
    val availability = bikeAvailability()
    return when {
        availability < 0.2f -> colors.low
        availability < 0.5f -> colors.medium
        else -> colors.high
    }
}


@CircuitInject(StationListScreen::class, AppScope::class)
@Composable
fun StationListUI(state: StationListScreen.State, modifier: Modifier = Modifier) {
    Scaffold(
        modifier = modifier,
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            state.network?.city ?: state.networkId,
                            style = MaterialTheme.typography.titleLarge,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        state.network?.let {
                            Text(
                                it.name,
                                style = MaterialTheme.typography.bodySmall,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                },
                actions = {
                    FavouriteButton(
                        name = state.network?.city ?: state.networkId,
                        isFavourite = state.isFavouriteNetwork,
                        onToggle = { state.eventSink(StationListScreen.Event.ToggleFavouriteNetwork) },
                        tint = LocalBikeShareColors.current.onAppBar,
                    )
                },
                navigationIcon = {
                    IconButton(onClick = { state.eventSink(StationListScreen.Event.BackClicked) }) {
                        Icon(
                            Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back",
                            tint = LocalBikeShareColors.current.onAppBar
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = LocalBikeShareColors.current.appBar,
                    titleContentColor = LocalBikeShareColors.current.onAppBar
                )
            )
        }
    ) { paddingValues ->
        StationsPane(
            state = state,
            modifier = Modifier
                .padding(paddingValues)
                .padding(horizontal = 12.dp, vertical = 8.dp)
                .fillMaxSize()
        )
    }
}


@Composable
fun StationListContent(
    stationList: List<Station>,
    favouriteStationIds: Set<String> = emptySet(),
    onToggleFavourite: (Station) -> Unit = {},
) {
    val sortedStations = remember(stationList, favouriteStationIds) {
        // Favourites first (false sorts before true)
        stationList.sortedWith(compareBy({ it.stableId() !in favouriteStationIds }, { it.name }))
    }
    LazyColumn(
        contentPadding = PaddingValues(bottom = LocalBottomOverlayHeight.current),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        items(sortedStations) { station ->
            StationView(
                station = station,
                isFavourite = station.stableId() in favouriteStationIds,
                onToggleFavourite = { onToggleFavourite(station) },
            )
        }
    }
}


@Preview
@Composable
fun StationViewPreview() {
    StationView(
        Station("1", "Test Bike Station", 5, 20, 0.0, 0.0)
    )
}


@Composable
fun StationView(station: Station, isFavourite: Boolean = false, onToggleFavourite: () -> Unit = {}) {
    val bikePercentage = station.bikeAvailability()
    val availabilityColor = station.availabilityColor()

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(8.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        colors = CardDefaults.cardColors(
            containerColor = LocalBikeShareColors.current.card
        )
    ) {
        Column(
            // Less at the top, where the star button brings its own padding
            modifier = Modifier.padding(start = 16.dp, top = 4.dp, end = 16.dp, bottom = 16.dp)
        ) {
            // Station name
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = station.name,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                FavouriteButton(
                    name = station.name,
                    isFavourite = isFavourite,
                    onToggle = onToggleFavourite,
                    tint = MaterialTheme.colorScheme.primary,
                )
            }

            Spacer(modifier = Modifier.height(4.dp))

            // Availability progress indicator
            LinearProgressIndicator(
                progress = { bikePercentage },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(8.dp)
                    .clip(RoundedCornerShape(4.dp)),
                color = availabilityColor,
                trackColor = MaterialTheme.colorScheme.surfaceVariant,
                strokeCap = ProgressIndicatorDefaults.LinearStrokeCap,
            )

            Spacer(modifier = Modifier.height(12.dp))

            // Availability details
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                // Bikes available
                Row(
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(32.dp)
                            .clip(CircleShape)
                            .background(availabilityColor.copy(alpha = 0.15f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            Icons.Default.DirectionsBike,
                            contentDescription = "Available bikes",
                            tint = availabilityColor,
                            modifier = Modifier.size(20.dp)
                        )
                    }

                    Spacer(modifier = Modifier.width(8.dp))

                    Column {
                        Text(
                            "Available Bikes",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
                        )
                        Text(
                            station.freeBikes().toString(),
                            style = MaterialTheme.typography.bodyLarge,
                            fontWeight = FontWeight.Bold,
                        )
                    }
                }

                // Empty slots
                Row(
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(32.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.secondary.copy(alpha = 0.15f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            Icons.Default.LocalParking,
                            contentDescription = "Empty slots",
                            tint = MaterialTheme.colorScheme.secondary,
                            modifier = Modifier.size(20.dp)
                        )
                    }

                    Spacer(modifier = Modifier.width(8.dp))

                    Column {
                        Text(
                            "Empty Slots",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
                        )
                        Text(
                            station.emptySlotsText(),
                            style = MaterialTheme.typography.bodyLarge,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.secondary
                        )
                    }
                }
            }
        }
    }
}


