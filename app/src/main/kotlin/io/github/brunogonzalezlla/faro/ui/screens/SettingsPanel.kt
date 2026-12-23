package io.github.brunogonzalezlla.faro.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ChevronLeft
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import io.github.brunogonzalezlla.faro.Prefs
import io.github.brunogonzalezlla.faro.R
import io.github.brunogonzalezlla.faro.ui.components.GlassPanel
import io.github.brunogonzalezlla.faro.ui.components.faroClickable
import io.github.brunogonzalezlla.faro.ui.components.faroFocus
import io.github.brunogonzalezlla.faro.ui.requestFocusUntilLanded
import io.github.brunogonzalezlla.faro.ui.theme.FaroType
import io.github.brunogonzalezlla.faro.ui.theme.LocalFaroColors

@Immutable
data class SettingsUiState(
    val name: String,
    val bootStart: Boolean,
    val showBootRow: Boolean,
    val language: String,
    val version: String,
    val advanced: AdvancedUiState,
)

/** The seven engine settings a person can reason about; the rest stay ADB-only (see README). */
@Immutable
data class AdvancedUiState(
    val fitToScreen: Boolean,
    val audioDelayMs: Int,
    val phoneVolume: Boolean,
    val mirroringCodec: String,
    val videoDuringMusic: Boolean,
    val openOnSend: Boolean,
    val allowTakeover: Boolean,
)

/**
 * Settings: a glass panel on the right with three rows, an "Advanced" page and a version footer.
 * Back leaves the advanced page first, then closes the panel.
 */
@Composable
fun SettingsPanel(
    backdrop: ImageBitmap?,
    state: SettingsUiState,
    onRename: () -> Unit,
    onToggleBoot: () -> Unit,
    onCycleLanguage: () -> Unit,
    focusLanguage: Boolean,
    onAdvancedChange: (AdvancedUiState) -> Unit,
    onClose: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = LocalFaroColors.current
    val first = remember { FocusRequester() }
    val languageRow = remember { FocusRequester() }
    val advancedRow = remember { FocusRequester() }
    val firstAdvanced = remember { FocusRequester() }
    var advancedOpen by rememberSaveable { mutableStateOf(false) }
    // not saved: true on the first composition, including the one after a rebuild
    var opening by remember { mutableStateOf(true) }
    BackHandler { if (advancedOpen) advancedOpen = false else onClose() }
    LaunchedEffect(advancedOpen) {
        when {
            advancedOpen -> firstAdvanced
            // leaving the advanced page lands back on its row
            !opening -> advancedRow
            // after a language change the screen is rebuilt: keep the owner on the row they were using
            focusLanguage -> languageRow
            else -> first
        }.requestFocusUntilLanded()
        opening = false
    }

    GlassPanel(
        backdrop = backdrop,
        modifier = modifier.fillMaxHeight().width(520.dp).padding(vertical = 28.dp).padding(end = 28.dp),
    ) {
        Column(Modifier.fillMaxHeight().padding(horizontal = 22.dp, vertical = 26.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            if (advancedOpen) {
                AdvancedPage(state.advanced, onAdvancedChange, firstAdvanced)
                return@Column
            }
            Text(stringResource(R.string.settings_title), style = FaroType.title, color = colors.text,
                modifier = Modifier.padding(start = 14.dp, bottom = 14.dp))
            SettingsRow(stringResource(R.string.settings_name), state.name, onRename, Modifier.focusRequester(first))
            if (state.showBootRow) {
                SettingsRow(
                    stringResource(R.string.settings_boot),
                    stringResource(if (state.bootStart) R.string.settings_on else R.string.settings_off),
                    onToggleBoot,
                )
            }
            SettingsRow(
                stringResource(R.string.settings_language),
                languageLabel(state.language),
                onCycleLanguage,
                Modifier.focusRequester(languageRow),
            )
            SettingsRow(stringResource(R.string.settings_advanced), null, { advancedOpen = true }, Modifier.focusRequester(advancedRow))
            Spacer(Modifier.weight(1f))
            Text(
                stringResource(R.string.settings_footer, state.version),
                style = FaroType.caption,
                color = colors.secondaryText,
                modifier = Modifier.padding(start = 14.dp),
            )
        }
    }
}

/** Language names are written in their own language, so they are never translated. */
@Composable
private fun languageLabel(pref: String): String = when (pref) {
    Prefs.LANG_ES -> "Español"
    Prefs.LANG_EN -> "English"
    else -> stringResource(R.string.language_auto)
}

@Composable
private fun AdvancedPage(state: AdvancedUiState, onChange: (AdvancedUiState) -> Unit, first: FocusRequester) {
    val colors = LocalFaroColors.current
    @Composable fun onOff(v: Boolean) = stringResource(if (v) R.string.settings_on else R.string.settings_off)
    Text(stringResource(R.string.settings_advanced), style = FaroType.title, color = colors.text,
        modifier = Modifier.padding(start = 14.dp, bottom = 14.dp))
    SettingsRow(
        stringResource(R.string.adv_fit), onOff(state.fitToScreen),
        { onChange(state.copy(fitToScreen = !state.fitToScreen)) },
        Modifier.focusRequester(first), hint = stringResource(R.string.adv_fit_hint),
    )
    SettingsRow(
        stringResource(R.string.adv_audio_sync),
        if (state.audioDelayMs < 0) stringResource(R.string.language_auto) else stringResource(R.string.adv_audio_ms, state.audioDelayMs),
        { onChange(state.copy(audioDelayMs = cycleAudioDelay(state.audioDelayMs))) },
        // left/right adjust in place instead of moving focus
        Modifier.onPreviewKeyEvent {
            val dir = when (it.key) { Key.DirectionLeft -> -1; Key.DirectionRight -> 1; else -> return@onPreviewKeyEvent false }
            if (it.type == KeyEventType.KeyDown) onChange(state.copy(audioDelayMs = stepAudioDelay(state.audioDelayMs, dir)))
            true
        },
        hint = stringResource(R.string.adv_audio_sync_hint), adjustable = true,
    )
    SettingsRow(
        stringResource(R.string.adv_phone_volume), onOff(state.phoneVolume),
        { onChange(state.copy(phoneVolume = !state.phoneVolume)) },
        hint = stringResource(R.string.adv_phone_volume_hint),
    )
    SettingsRow(
        stringResource(R.string.adv_mirroring),
        stringResource(if (state.mirroringCodec == Prefs.OFF) R.string.adv_mirroring_compatible else R.string.language_auto),
        { onChange(state.copy(mirroringCodec = nextMirroringCodec(state.mirroringCodec))) },
        hint = stringResource(R.string.adv_mirroring_hint),
    )
    SettingsRow(
        stringResource(R.string.adv_video_during_music), onOff(state.videoDuringMusic),
        { onChange(state.copy(videoDuringMusic = !state.videoDuringMusic)) },
        hint = stringResource(R.string.adv_video_during_music_hint),
    )
    SettingsRow(
        stringResource(R.string.adv_open_on_send), onOff(state.openOnSend),
        { onChange(state.copy(openOnSend = !state.openOnSend)) },
        hint = stringResource(R.string.adv_open_on_send_hint),
    )
    SettingsRow(
        stringResource(R.string.adv_takeover), onOff(state.allowTakeover),
        { onChange(state.copy(allowTakeover = !state.allowTakeover)) },
        hint = stringResource(R.string.adv_takeover_hint),
    )
}

@Composable
private fun SettingsRow(
    label: String,
    value: String?,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    hint: String? = null,
    adjustable: Boolean = false,
) {
    val colors = LocalFaroColors.current
    Row(
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = 54.dp)
            .faroFocus(RoundedCornerShape(14.dp), fill = colors.buttonFill.copy(alpha = 0f), focusedFill = colors.buttonFocusedFill, scale = 1.03f)
            .faroClickable(onClick)
            .padding(horizontal = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(Modifier.weight(1f).padding(vertical = 8.dp)) {
            Text(label, style = FaroType.row, color = colors.text, maxLines = 1, overflow = TextOverflow.Ellipsis)
            if (hint != null) {
                Text(hint, style = FaroType.caption, color = colors.secondaryText, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
        }
        if (adjustable) {
            Icon(Icons.Rounded.ChevronLeft, contentDescription = null, tint = colors.secondaryText, modifier = Modifier.size(22.dp))
        }
        if (value != null) {
            Text(value, style = FaroType.hint, color = colors.secondaryText, maxLines = 1, overflow = TextOverflow.Ellipsis,
                modifier = Modifier.padding(start = if (adjustable) 4.dp else 12.dp).widthIn(max = 160.dp))
        }
        Icon(Icons.Rounded.ChevronRight, contentDescription = null, tint = colors.secondaryText, modifier = Modifier.size(22.dp))
    }
}
