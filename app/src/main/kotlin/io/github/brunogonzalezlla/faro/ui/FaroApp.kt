package io.github.brunogonzalezlla.faro.ui

import androidx.compose.foundation.background
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.runtime.withFrameNanos
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.layer.drawLayer
import androidx.compose.ui.graphics.rememberGraphicsLayer
import io.github.brunogonzalezlla.faro.ui.screens.IdleScreen
import io.github.brunogonzalezlla.faro.ui.screens.AdvancedUiState
import io.github.brunogonzalezlla.faro.ui.screens.SettingsPanel
import io.github.brunogonzalezlla.faro.ui.screens.SettingsUiState
import kotlinx.coroutines.launch
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import io.github.brunogonzalezlla.faro.NameRules
import io.github.brunogonzalezlla.faro.Prefs
import io.github.brunogonzalezlla.faro.nextLanguage
import io.github.brunogonzalezlla.faro.ui.screens.FirstRunOverlayScreen
import io.github.brunogonzalezlla.faro.ui.screens.MirrorScreen
import io.github.brunogonzalezlla.faro.ui.screens.NamePicker
import io.github.brunogonzalezlla.faro.ui.screens.NowPlayingScreen
import io.github.brunogonzalezlla.faro.ui.screens.VideoPlayerScreen
import io.github.brunogonzalezlla.faro.ui.theme.FaroNightBrush
import io.github.brunogonzalezlla.faro.ui.theme.FaroTheme
import io.github.brunogonzalezlla.faro.ui.theme.LocalFaroColors
import io.github.brunogonzalezlla.faro.viewmodel.MainViewModel

/** Root of the UI: picks the screen with [resolveScreen] and applies the chosen theme. */
@Composable
fun FaroApp(
    viewModel: MainViewModel,
    overlayGranted: Boolean,
    onExit: () -> Unit,
) {
    val context = LocalContext.current
    val nameChosen by viewModel.pref(Prefs.NAME_CHOSEN).collectAsState()
    val name by viewModel.pref(Prefs.SERVER_NAME).collectAsState()
    val videoActive by viewModel.videoPlaybackActive.collectAsState()
    val videoPending by viewModel.videoSessionPending.collectAsState()
    val mirroring by viewModel.mirroringActive.collectAsState()
    val audioOnly by viewModel.audioOnly.collectAsState()
    val musicDismissed by viewModel.musicDismissed.collectAsState()
    var overlayStepDone by rememberSaveable { mutableStateOf(false) }

    val screen = resolveScreen(
        nameChosen = nameChosen,
        overlayGranted = overlayGranted,
        overlayStepDone = overlayStepDone,
        videoActive = videoActive || videoPending,
        mirroring = mirroring,
        audioOnly = audioOnly,
        musicDismissed = musicDismissed,
    )

    // the screens around the name and the waiting state sit on the night sky; playback stays black
    val night = screen == FaroScreen.FIRST_RUN_NAME || screen == FaroScreen.FIRST_RUN_OVERLAY
    FaroTheme {
        Box(Modifier.fillMaxSize().background(LocalFaroColors.current.background).then(if (night) Modifier.background(FaroNightBrush) else Modifier)) {
            when (screen) {
                FaroScreen.FIRST_RUN_NAME -> NamePicker(
                    current = null,
                    onPicked = { picked ->
                        NameRules.sanitize(picked)?.let {
                            viewModel.set(Prefs.SERVER_NAME, it)
                            viewModel.set(Prefs.NAME_CHOSEN, true)
                        }
                    },
                    onBack = onExit,
                )
                FaroScreen.FIRST_RUN_OVERLAY -> FirstRunOverlayScreen(
                    onAllow = { overlayStepDone = true; openOverlayPermissionSettings(context) },
                    onSkip = { overlayStepDone = true },
                )
                FaroScreen.IDLE -> IdleHost(viewModel, name, showOverlayHint = !overlayGranted)
                FaroScreen.VIDEO -> VideoPlayerScreen(viewModel)
                FaroScreen.MIRROR -> MirrorScreen(viewModel)
                FaroScreen.MUSIC -> NowPlayingScreen(viewModel)
            }
        }
    }
}

/** Idle screen plus its overlays (settings panel, rename), sharing one backdrop snapshot. */
@Composable
private fun IdleHost(viewModel: MainViewModel, name: String, showOverlayHint: Boolean) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val layer = rememberGraphicsLayer()
    val bootStart by viewModel.pref(Prefs.BOOT_AUTO_START).collectAsState()
    val advanced = AdvancedUiState(
        fitToScreen = viewModel.pref(Prefs.OVERSCANNED).collectAsState().value,
        audioDelayMs = viewModel.pref(Prefs.AUDIO_LATENCY_MS).collectAsState().value,
        phoneVolume = viewModel.pref(Prefs.SYNC_CLIENT_VOLUME).collectAsState().value,
        mirroringCodec = viewModel.pref(Prefs.H265).collectAsState().value,
        videoDuringMusic = viewModel.pref(Prefs.VIDEO_DURING_MUSIC).collectAsState().value,
        openOnSend = viewModel.pref(Prefs.LAUNCH_ON_CONNECT).collectAsState().value,
        allowTakeover = viewModel.pref(Prefs.ALLOW_NEW_CONN).collectAsState().value,
    )
    var backdrop by remember { mutableStateOf<ImageBitmap?>(null) }
    var settingsOpen by rememberSaveable { mutableStateOf(false) }
    val language by viewModel.pref(Prefs.LANGUAGE).collectAsState()
    // set when the language row is used: the activity is rebuilt and the panel reopens on that row
    var focusLanguage by rememberSaveable { mutableStateOf(false) }
    var renaming by rememberSaveable { mutableStateOf(false) }
    val version = remember {
        runCatching { context.packageManager.getPackageInfo(context.packageName, 0).versionName }.getOrNull() ?: ""
    }

    // after a rebuild (language change) the panel is open again but its blurred backdrop is gone
    LaunchedEffect(Unit) {
        if (settingsOpen && backdrop == null) { withFrameNanos { }; backdrop = layer.toImageBitmap() }
    }

    if (renaming) {
        NamePicker(
            current = name,
            onPicked = { picked -> NameRules.sanitize(picked)?.let { viewModel.set(Prefs.SERVER_NAME, it) }; renaming = false },
            onBack = { renaming = false },
        )
        return
    }

    Box(Modifier.fillMaxSize()) {
        // the night background is inside the recorded layer so the glass panels blur it too
        Box(Modifier.fillMaxSize().drawWithContent {
            layer.record { this@drawWithContent.drawContent() }
            drawLayer(layer)
        }.background(FaroNightBrush)) {
            IdleScreen(
                name = name,
                showOverlayHint = showOverlayHint,
                buttonsFocusable = !settingsOpen,
                onOpenSettings = { scope.launch { backdrop = layer.toImageBitmap(); settingsOpen = true } },
            )
        }
        AnimatedVisibility(visible = settingsOpen, enter = fadeIn(), exit = fadeOut()) {
            Box(Modifier.fillMaxSize().background(LocalFaroColors.current.scrim))
        }
        AnimatedVisibility(
            visible = settingsOpen,
            enter = slideInHorizontally { it / 3 } + fadeIn(),
            exit = slideOutHorizontally { it / 3 } + fadeOut(),
            modifier = Modifier.align(Alignment.CenterEnd),
        ) {
            SettingsPanel(
                backdrop = backdrop,
                state = SettingsUiState(name = name, bootStart = bootStart, showBootRow = true, language = language, version = version, advanced = advanced),
                onRename = { renaming = true },
                onToggleBoot = { viewModel.set(Prefs.BOOT_AUTO_START, !bootStart) },
                onCycleLanguage = { focusLanguage = true; viewModel.set(Prefs.LANGUAGE, nextLanguage(language)) },
                focusLanguage = focusLanguage,
                onAdvancedChange = { new ->
                    // write only what changed: several of these restart the receiver
                    if (new.fitToScreen != advanced.fitToScreen) viewModel.set(Prefs.OVERSCANNED, new.fitToScreen)
                    if (new.audioDelayMs != advanced.audioDelayMs) viewModel.set(Prefs.AUDIO_LATENCY_MS, new.audioDelayMs)
                    if (new.phoneVolume != advanced.phoneVolume) viewModel.set(Prefs.SYNC_CLIENT_VOLUME, new.phoneVolume)
                    if (new.mirroringCodec != advanced.mirroringCodec) viewModel.set(Prefs.H265, new.mirroringCodec)
                    if (new.videoDuringMusic != advanced.videoDuringMusic) viewModel.set(Prefs.VIDEO_DURING_MUSIC, new.videoDuringMusic)
                    if (new.openOnSend != advanced.openOnSend) viewModel.set(Prefs.LAUNCH_ON_CONNECT, new.openOnSend)
                    if (new.allowTakeover != advanced.allowTakeover) viewModel.set(Prefs.ALLOW_NEW_CONN, new.allowTakeover)
                },
                onClose = { settingsOpen = false; focusLanguage = false },
            )
        }
    }
}
