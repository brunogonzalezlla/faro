package io.github.brunogonzalezlla.faro.ui.components

import androidx.compose.foundation.Image
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import io.github.brunogonzalezlla.faro.R

/** Faro's mark: a frame open at the bottom holding a gold sparkle with a soft halo. Decorative. */
@Composable
fun FaroGlyph(modifier: Modifier = Modifier) {
    Image(
        painter = painterResource(R.drawable.ic_faro_glyph),
        contentDescription = null,
        modifier = modifier,
    )
}
