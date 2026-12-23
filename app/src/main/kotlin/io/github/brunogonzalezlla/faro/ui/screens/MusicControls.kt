package io.github.brunogonzalezlla.faro.ui.screens

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material.icons.rounded.SkipPrevious
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import io.github.brunogonzalezlla.faro.R

/** How long a button stays lit after its remote key. */
const val MUSIC_FLASH_MS = 300L

/**
 * What the remote does on the music screen, always on show: left, OK and right act at once (they are
 * not focusable buttons), and the one just pressed lights up for a moment. Dimmed while the sender's
 * remote control isn't found, when the keys can do nothing.
 */
@Composable
fun MusicControls(playing: Boolean, flashed: MusicKeyAction?, enabled: Boolean, modifier: Modifier = Modifier) {
    Row(modifier, horizontalArrangement = Arrangement.spacedBy(48.dp), verticalAlignment = Alignment.CenterVertically) {
        ControlIcon(Icons.Rounded.SkipPrevious, stringResource(R.string.cd_previous), 40.dp, flashed == MusicKeyAction.PREVIOUS, enabled)
        ControlIcon(
            if (playing) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
            stringResource(if (playing) R.string.cd_pause else R.string.cd_play),
            56.dp, flashed == MusicKeyAction.TOGGLE, enabled,
        )
        ControlIcon(Icons.Rounded.SkipNext, stringResource(R.string.cd_next), 40.dp, flashed == MusicKeyAction.NEXT, enabled)
    }
}

@Composable
private fun ControlIcon(icon: ImageVector, description: String, size: Dp, lit: Boolean, enabled: Boolean) {
    val alpha by animateFloatAsState(if (lit) 1f else if (enabled) 0.6f else 0.25f, tween(120), label = "alpha")
    val scale by animateFloatAsState(if (lit) 1.2f else 1f, tween(120), label = "scale")
    Icon(icon, description, Modifier.size(size).scale(scale), tint = Color.White.copy(alpha = alpha))
}
