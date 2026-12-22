package io.github.brunogonzalezlla.faro.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.focusable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.draw.scale
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusProperties
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import io.github.brunogonzalezlla.faro.R
import io.github.brunogonzalezlla.faro.ui.components.FaroGlyph
import io.github.brunogonzalezlla.faro.ui.components.faroClickable
import io.github.brunogonzalezlla.faro.ui.requestFocusUntilLanded
import io.github.brunogonzalezlla.faro.ui.theme.FaroType
import io.github.brunogonzalezlla.faro.ui.theme.LocalFaroColors

/**
 * The waiting screen: glyph, TV name, a pulsing dot, and the settings gear at the bottom.
 * Nothing is selected when it opens; the first key from the remote selects the gear.
 */
@Composable
fun IdleScreen(
    name: String,
    showOverlayHint: Boolean,
    buttonsFocusable: Boolean,
    onOpenSettings: () -> Unit,
) {
    val colors = LocalFaroColors.current
    val screen = remember { FocusRequester() }
    val gear = remember { FocusRequester() }
    var gearFocused by remember { mutableStateOf(false) }
    // survives the rebuild after a language change, so closing Settings still lands on the gear
    var opened by rememberSaveable { mutableStateOf(false) }
    LaunchedEffect(buttonsFocusable) {
        if (!buttonsFocusable) return@LaunchedEffect
        // back from Settings: the owner came from the gear, so it stays selected
        if (opened) gear.requestFocusUntilLanded() else screen.requestFocusUntilLanded()
        opened = true
    }
    BackHandler(enabled = buttonsFocusable && gearFocused) { screen.requestFocus() }

    Box(
        Modifier
            .fillMaxSize()
            .focusRequester(screen)
            .focusProperties { canFocus = buttonsFocusable }
            .onPreviewKeyEvent { event ->
                if (event.type != KeyEventType.KeyDown) return@onPreviewKeyEvent false
                when (idleKeyAction(event.nativeKeyEvent.keyCode, gearFocused)) {
                    IdleKeyAction.FOCUS_GEAR -> { gear.requestFocus(); true }
                    // Back is left to the BackHandler above, which runs after this pass
                    IdleKeyAction.UNFOCUS_GEAR, IdleKeyAction.PASS -> false
                }
            }
            .focusable(),
    ) {
        Column(Modifier.align(Alignment.Center), horizontalAlignment = Alignment.CenterHorizontally) {
            FaroGlyph(modifier = Modifier.size(96.dp))
            Spacer(Modifier.height(22.dp))
            Text(name, style = FaroType.name, color = colors.text)
            Spacer(Modifier.height(14.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                PulseDot()
                Spacer(Modifier.width(10.dp))
                Text(stringResource(R.string.idle_waiting), style = FaroType.hint, color = colors.secondaryText)
            }
            if (showOverlayHint) {
                Spacer(Modifier.height(10.dp))
                Text(stringResource(R.string.overlay_missing_hint), style = FaroType.caption, color = colors.secondaryText)
            }
        }
        GearButton(
            description = stringResource(R.string.cd_settings),
            focusable = buttonsFocusable,
            focused = gearFocused,
            onClick = onOpenSettings,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 40.dp)
                .focusRequester(gear)
                .onFocusChanged { gearFocused = it.isFocused },
        )
    }
}

@Composable
private fun PulseDot() {
    val colors = LocalFaroColors.current
    val pulse by rememberInfiniteTransition(label = "pulse").animateFloat(
        initialValue = 1f, targetValue = 0.35f,
        animationSpec = infiniteRepeatable(tween(1100), RepeatMode.Reverse), label = "pulseAlpha",
    )
    Box(Modifier.size(9.dp).alpha(pulse).background(colors.pulse, CircleShape))
}

/** The player's button style: a bare glyph, faint when idle, brighter and a little larger when selected. */
@Composable
private fun GearButton(
    description: String,
    focusable: Boolean,
    focused: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val scale by animateFloatAsState(if (focused) GEAR_FOCUSED_SCALE else 1f, label = "gearScale")
    val alpha by animateFloatAsState(if (focused) 1f else GEAR_IDLE_ALPHA, label = "gearAlpha")
    Box(
        modifier = modifier
            .focusProperties { canFocus = focusable }
            .size(52.dp)
            .scale(scale)
            .faroClickable(onClick),
        contentAlignment = Alignment.Center,
    ) {
        Icon(Icons.Rounded.Settings, contentDescription = description, tint = Color.White.copy(alpha = alpha), modifier = Modifier.size(32.dp))
    }
}

private const val GEAR_IDLE_ALPHA = 0.55f
private const val GEAR_FOCUSED_SCALE = 1.12f
