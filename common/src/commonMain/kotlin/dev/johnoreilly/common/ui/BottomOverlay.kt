package dev.johnoreilly.common.ui

import androidx.compose.runtime.compositionLocalOf
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * Height at the bottom of the screen covered by something the host app draws over the shared UI,
 * such as Android's "Ask" button. Lists leave this much room after their last row, so it can be
 * scrolled clear.
 */
val LocalBottomOverlayHeight = compositionLocalOf<Dp> { 0.dp }
