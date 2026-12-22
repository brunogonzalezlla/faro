package io.github.brunogonzalezlla.faro.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Density
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

/** Faro's palette: dark only, one warm accent. */
@Immutable
data class FaroColors(
    val background: Color,
    val text: Color,
    val secondaryText: Color,
    val accent: Color,
    val pulse: Color,
    val buttonFill: Color,
    val buttonFocusedFill: Color,
    val glassFill: Color,
    val glassEdge: Color,
    val glassSheen: Color,
    /** dims the screen behind an open panel so it stands out */
    val scrim: Color,
)

val DarkFaroColors = FaroColors(
    background = Color(0xFF000000),
    text = Color(0xFFF5F5F7),
    secondaryText = Color(0xFFF5F5F7).copy(alpha = 0.55f),
    accent = Color(0xFFFFD27A),
    pulse = Color(0xFF30D158),
    buttonFill = Color.White.copy(alpha = 0.08f),
    buttonFocusedFill = Color.White.copy(alpha = 0.22f),
    glassFill = Color(0x6628282E),
    glassEdge = Color.White.copy(alpha = 0.10f),
    glassSheen = Color.White.copy(alpha = 0.06f),
    scrim = Color.Black.copy(alpha = 0.45f),
)

/** Night sky behind the home screens; the launcher icon and banner use the same colours. */
val FaroNightTop = Color(0xFF0B1222)
val FaroNightBottom = Color(0xFF1B2740)
val FaroNightBrush = Brush.verticalGradient(listOf(FaroNightTop, FaroNightBottom))

object FaroType {
    val name = TextStyle(fontSize = 44.sp, fontWeight = FontWeight.SemiBold, letterSpacing = (-0.5).sp)
    val title = TextStyle(fontSize = 28.sp, fontWeight = FontWeight.SemiBold)
    val body = TextStyle(fontSize = 17.sp, fontWeight = FontWeight.Normal)
    val row = TextStyle(fontSize = 19.sp, fontWeight = FontWeight.Medium)
    val hint = TextStyle(fontSize = 15.sp, fontWeight = FontWeight.Normal)
    val caption = TextStyle(fontSize = 13.sp, fontWeight = FontWeight.Normal)
}

val LocalFaroColors = staticCompositionLocalOf { DarkFaroColors }

/**
 * Overall UI scale. TVs report a phone-like density, which makes dp/sp sizes look
 * oversized from the sofa; one factor keeps every size in proportion.
 */
const val FARO_UI_SCALE = 0.75f

@Composable
fun FaroTheme(content: @Composable () -> Unit) {
    val colors = DarkFaroColors
    // Material components (text field, dialogs) follow the same palette
    val scheme = darkColorScheme(background = colors.background, surface = colors.background,
        onBackground = colors.text, onSurface = colors.text, primary = colors.accent)
    val density = LocalDensity.current
    CompositionLocalProvider(
        LocalFaroColors provides colors,
        LocalDensity provides Density(density.density * FARO_UI_SCALE, density.fontScale),
    ) {
        MaterialTheme(colorScheme = scheme, content = content)
    }
}
