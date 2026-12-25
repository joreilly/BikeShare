package dev.johnoreilly.common.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalWindowInfo
import com.slack.circuit.backstack.rememberSaveableBackStack
import com.slack.circuit.foundation.Circuit
import com.slack.circuit.foundation.CircuitCompositionLocals
import com.slack.circuit.foundation.NavigableCircuitContent
import com.slack.circuit.foundation.rememberCircuitNavigator
import com.slack.circuit.runtime.screen.Screen
import dev.johnoreilly.common.repository.CityBikesRepository
import dev.johnoreilly.common.screens.CountryListScreen
import dev.johnoreilly.common.screens.stationScreensFor
import dev.johnoreilly.common.ui.map.LocalHttpClient
import dev.johnoreilly.common.ui.theme.BikeShareTheme
import io.ktor.client.HttpClient
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.first
import me.tatarka.inject.annotations.Inject

typealias BikeShareApp = @Composable () -> Unit

@Inject
@Composable
fun BikeShareApp(circuit: Circuit, httpClient: HttpClient, cityBikesRepository: CityBikesRepository) {
    BikeShareTheme {
        CompositionLocalProvider(LocalHttpClient provides httpClient) {
            CircuitCompositionLocals(circuit) {
                // Nothing is shown until this is read from the database, which takes a moment
                val startScreens = rememberStartScreens(cityBikesRepository) ?: return@CircuitCompositionLocals

                // Must be inside CircuitCompositionLocals: rememberSaveableBackStack reads
                // LocalCircuitSaver, which CircuitCompositionLocals provides.
                val backStack = rememberSaveableBackStack(initialScreens = startScreens)
                val navigator = rememberCircuitNavigator(
                    backStack = backStack,
                    onRootPop = {},
                    enableBackHandler = true,
                )

                NavigableCircuitContent(navigator = navigator, backStack = backStack)
            }
        }
    }
}

/**
 * The back stack to start the app with: the country list and, if a network has been opened before,
 * the way back to its stations. Null while that's being looked up.
 */
@Composable
private fun rememberStartScreens(cityBikesRepository: CityBikesRepository): List<Screen>? {
    val windowInfo = LocalWindowInfo.current
    val density = LocalDensity.current
    // Once started, the saved back stack is restored instead (after a rotation, say), so there's
    // no need to look the network up again
    var started by rememberSaveable { mutableStateOf(false) }
    var screens by remember {
        mutableStateOf<List<Screen>?>(if (started) listOf(CountryListScreen) else null)
    }
    LaunchedEffect(Unit) {
        if (screens == null) {
            val lastNetwork = try {
                cityBikesRepository.getLastNetwork()
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                println("Couldn't read the last network: $e")
                null
            }
            // On desktop the window has no size yet when this is first composed
            val windowWidth = snapshotFlow { windowInfo.containerSize.width }.first { it > 0 }
            val twoPane = with(density) { windowWidth.toDp() }.isTwoPaneWidth()
            screens = listOf(CountryListScreen) + lastNetwork?.let { stationScreensFor(it, twoPane) }.orEmpty()
        }
        started = true
    }
    return screens
}
