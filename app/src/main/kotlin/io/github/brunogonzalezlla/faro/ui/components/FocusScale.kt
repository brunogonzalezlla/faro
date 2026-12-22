package io.github.brunogonzalezlla.faro.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.graphicsLayer

/**
 * Apple TV-style focus: the element grows slightly and brightens, no outline.
 * Put it before `clickable`/`focusable` so it observes their focus.
 */
fun Modifier.faroFocus(
    shape: Shape,
    fill: Color,
    focusedFill: Color,
    scale: Float = 1.06f,
): Modifier = composed {
    var focused by remember { mutableStateOf(false) }
    val s by animateFloatAsState(if (focused) scale else 1f, spring(stiffness = 600f), label = "focusScale")
    val c by animateColorAsState(if (focused) focusedFill else fill, label = "focusFill")
    this
        .onFocusChanged { focused = it.hasFocus }
        .graphicsLayer { scaleX = s; scaleY = s }
        .background(c, shape)
}

/** Clickable without Material's ripple/focus overlay (which dims the content); [faroFocus] shows focus. */
fun Modifier.faroClickable(onClick: () -> Unit): Modifier = composed {
    clickable(interactionSource = remember { MutableInteractionSource() }, indication = null, onClick = onClick)
}
