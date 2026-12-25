package dev.johnoreilly.common.ui

import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * Window size classes for adaptive layouts
 */
enum class WindowWidthSizeClass {
    Compact,
    Medium,
    Expanded
}

/**
 * Remembers the [WindowWidthSizeClass] based on the window width
 */
@Composable
fun rememberWindowWidthSizeClass(windowWidth: Dp): WindowWidthSizeClass {
    return remember(windowWidth) { widthSizeClass(windowWidth) }
}

private fun widthSizeClass(windowWidth: Dp): WindowWidthSizeClass = when {
    windowWidth < 600.dp -> WindowWidthSizeClass.Compact
    windowWidth < 840.dp -> WindowWidthSizeClass.Medium
    else -> WindowWidthSizeClass.Expanded
}

/**
 * Remembers the [WindowWidthSizeClass] based on the window width in pixels
 */
@Composable
fun rememberWindowWidthSizeClass(windowWidthPx: Int): WindowWidthSizeClass {
    val density = LocalDensity.current
    val windowWidth = with(density) { windowWidthPx.toDp() }
    return rememberWindowWidthSizeClass(windowWidth)
}

/**
 * Whether the window is wide enough for [AdaptiveLayout] to show its expanded content
 */
@Composable
fun isTwoPaneWindow(): Boolean {
    val windowWidthPx = LocalWindowInfo.current.containerSize.width
    return with(LocalDensity.current) { windowWidthPx.toDp() }.isTwoPaneWidth()
}

internal fun Dp.isTwoPaneWidth(): Boolean = widthSizeClass(this) != WindowWidthSizeClass.Compact

/**
 * A composable that adapts its content based on the available width
 */
@Composable
fun AdaptiveLayout(
    modifier: Modifier = Modifier,
    compactContent: @Composable () -> Unit,
    expandedContent: @Composable () -> Unit
) {
    BoxWithConstraints(modifier = modifier) {
        val windowWidthSizeClass = rememberWindowWidthSizeClass(maxWidth)
        
        when (windowWidthSizeClass) {
            WindowWidthSizeClass.Compact -> compactContent()
            WindowWidthSizeClass.Medium, WindowWidthSizeClass.Expanded -> expandedContent()
        }
    }
}