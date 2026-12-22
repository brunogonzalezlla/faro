package io.github.brunogonzalezlla.faro.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import io.github.brunogonzalezlla.faro.ui.VideoSurfaceView
import io.github.brunogonzalezlla.faro.viewmodel.MainViewModel

/** Screen mirroring: just the iPhone's screen, letterboxed on black. */
@Composable
fun MirrorScreen(viewModel: MainViewModel) {
    val aspect by viewModel.videoAspect.collectAsState()
    Box(Modifier.fillMaxSize().background(Color.Black), contentAlignment = Alignment.Center) {
        VideoSurfaceView(
            onSurfaceAvailable = { viewModel.onSurfaceAvailable(it) },
            onSurfaceDestroyed = { viewModel.onSurfaceDestroyed(it) },
            aspectRatio = aspect,
        )
    }
}
