package io.github.brunogonzalezlla.faro.ui.screens

import io.github.brunogonzalezlla.faro.ui.components.faroClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import io.github.brunogonzalezlla.faro.R
import io.github.brunogonzalezlla.faro.ui.components.FaroGlyph
import io.github.brunogonzalezlla.faro.ui.components.faroFocus
import io.github.brunogonzalezlla.faro.ui.requestFocusUntilLanded
import io.github.brunogonzalezlla.faro.ui.theme.FaroType
import io.github.brunogonzalezlla.faro.ui.theme.LocalFaroColors

/** Second first-run step: explains why Faro wants to "display over other apps". */
@Composable
fun FirstRunOverlayScreen(onAllow: () -> Unit, onSkip: () -> Unit) {
    val colors = LocalFaroColors.current
    val allow = remember { FocusRequester() }
    LaunchedEffect(Unit) { allow.requestFocusUntilLanded() }
    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.widthIn(max = 720.dp)) {
            FaroGlyph(modifier = Modifier.size(72.dp))
            Spacer(Modifier.height(32.dp))
            Text(stringResource(R.string.overlay_title), style = FaroType.title, color = colors.text, textAlign = TextAlign.Center)
            Spacer(Modifier.height(14.dp))
            Text(stringResource(R.string.overlay_body), style = FaroType.body, color = colors.secondaryText, textAlign = TextAlign.Center)
            Spacer(Modifier.height(44.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(20.dp)) {
                PillButton(stringResource(R.string.overlay_allow), onAllow, Modifier.focusRequester(allow))
                PillButton(stringResource(R.string.overlay_skip), onSkip)
            }
        }
    }
}

@Composable
fun PillButton(text: String, onClick: () -> Unit, modifier: Modifier = Modifier) {
    val colors = LocalFaroColors.current
    val shape = RoundedCornerShape(50)
    Box(
        modifier = modifier
            .faroFocus(shape, fill = colors.buttonFill, focusedFill = colors.buttonFocusedFill)
            .faroClickable(onClick)
            .padding(horizontal = 30.dp, vertical = 12.dp),
    ) {
        Text(text, style = FaroType.row, color = colors.text)
    }
}
