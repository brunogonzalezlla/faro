package io.github.brunogonzalezlla.faro.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.foundation.focusable
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import io.github.brunogonzalezlla.faro.R
import io.github.brunogonzalezlla.faro.ui.components.softwareBlur
import io.github.brunogonzalezlla.faro.ui.requestFocusUntilLanded
import io.github.brunogonzalezlla.faro.ui.theme.FaroType
import io.github.brunogonzalezlla.faro.viewmodel.MainViewModel
import kotlinx.coroutines.delay
import androidx.compose.foundation.layout.Arrangement

/** Audio from the iPhone: artwork, title, artist and a thin progress line over the blurred artwork. */
@Composable
fun NowPlayingScreen(viewModel: MainViewModel) {
    val track by viewModel.trackInfo.collectAsState()
    val positionMs by viewModel.musicPositionMs.collectAsState()
    val durationMs by viewModel.musicDurationMs.collectAsState()
    val playing by viewModel.musicPlaying.collectAsState()
    val remote by viewModel.musicRemote.collectAsState()
    val art = track.coverArt
    val artImage = remember(art) { art?.asImageBitmap() }
    val blurredArt = remember(art) { art?.let { softwareBlur(it, downscale = 8, radius = 10).asImageBitmap() } }

    val focus = remember { FocusRequester() }
    // music can start behind the screensaver: take focus again once the window has it back
    val windowFocused = LocalWindowInfo.current.isWindowFocused
    LaunchedEffect(windowFocused) { if (windowFocused) focus.requestFocusUntilLanded() }

    // the button of the last key lights up for a moment; the count restarts it on every press
    var flashed by remember { mutableStateOf<MusicKeyAction?>(null) }
    var presses by remember { mutableIntStateOf(0) }
    LaunchedEffect(presses) {
        if (presses == 0) return@LaunchedEffect
        delay(MUSIC_FLASH_MS)
        flashed = null
    }
    // Back pauses the music on the iPhone and goes home
    BackHandler { viewModel.dismissMusic() }

    BoxWithConstraints(
        Modifier
            .fillMaxSize()
            .background(Color(0xFF0B0B0D))
            .focusRequester(focus)
            .onPreviewKeyEvent { event ->
                if (event.type != KeyEventType.KeyDown) return@onPreviewKeyEvent false
                val action = musicKeyAction(event.nativeKeyEvent.keyCode)
                when (action) {
                    MusicKeyAction.TOGGLE -> viewModel.toggleMusicPlayPause()
                    MusicKeyAction.NEXT -> viewModel.nextTrack()
                    MusicKeyAction.PREVIOUS -> viewModel.previousTrack()
                    MusicKeyAction.PASS -> return@onPreviewKeyEvent false
                }
                // without the remote the keys do nothing: no button lights up
                if (remote) {
                    flashed = action
                    presses++
                }
                true
            }
            .focusable(),
        contentAlignment = Alignment.Center,
    ) {
        if (blurredArt != null) {
            Image(blurredArt, contentDescription = null, modifier = Modifier.fillMaxSize(), contentScale = ContentScale.Crop)
            Box(Modifier.fillMaxSize().background(Color.Black.copy(alpha = 0.45f)))
        }
        val artSize = maxHeight * 0.4f
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Box(
                modifier = Modifier
                    .size(artSize)
                    .shadow(24.dp, RoundedCornerShape(14.dp))
                    .clip(RoundedCornerShape(14.dp))
                    .background(Color.White.copy(alpha = 0.08f)),
                contentAlignment = Alignment.Center,
            ) {
                if (artImage != null) {
                    Image(artImage, stringResource(R.string.cd_cover_art), Modifier.fillMaxSize(), contentScale = ContentScale.Crop)
                } else {
                    Icon(Icons.Rounded.MusicNote, null, Modifier.size(artSize * 0.3f), tint = Color.White.copy(alpha = 0.35f))
                }
            }
            Spacer(Modifier.height(28.dp))
            Text(
                track.title.ifEmpty { stringResource(R.string.unknown_track) },
                style = FaroType.title, color = Color.White, maxLines = 1, overflow = TextOverflow.Ellipsis,
                textAlign = TextAlign.Center, modifier = Modifier.width(560.dp),
            )
            if (track.artist.isNotEmpty()) {
                Spacer(Modifier.height(6.dp))
                Text(
                    track.artist, style = FaroType.body, color = Color.White.copy(alpha = 0.7f), maxLines = 1,
                    overflow = TextOverflow.Ellipsis, textAlign = TextAlign.Center, modifier = Modifier.width(560.dp),
                )
            }
            // kept in place, unseen, until the length is known: the buttons below don't jump when it comes
            run {
                Spacer(Modifier.height(24.dp))
                Column(Modifier.width(420.dp).alpha(if (durationMs > 0) 1f else 0f)) {
                    ProgressLine(fraction = if (durationMs > 0) positionMs.toFloat() / durationMs else 0f)
                    Spacer(Modifier.height(8.dp))
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text(formatPlaybackTime(positionMs), style = FaroType.caption, color = Color.White.copy(alpha = 0.6f))
                        Text(formatRemaining(positionMs.wholeSeconds(), durationMs.wholeSeconds()), style = FaroType.caption, color = Color.White.copy(alpha = 0.6f))
                    }
                }
            }
            Spacer(Modifier.height(8.dp))
            MusicControls(playing = playing, flashed = flashed, enabled = remote)
        }
    }
}
