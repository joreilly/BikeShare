package dev.johnoreilly.common.ui

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.StarBorder
import androidx.compose.material3.Icon
import androidx.compose.material3.IconToggleButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color

/** A star that toggles whether [name], a network or station, is a favourite. */
@Composable
fun FavouriteButton(
    name: String,
    isFavourite: Boolean,
    onToggle: () -> Unit,
    tint: Color,
    modifier: Modifier = Modifier,
) {
    IconToggleButton(checked = isFavourite, onCheckedChange = { onToggle() }, modifier = modifier) {
        Icon(
            if (isFavourite) Icons.Default.Star else Icons.Default.StarBorder,
            // The button itself reports whether it's on
            contentDescription = "Favourite $name",
            tint = tint,
        )
    }
}
