package io.github.brunogonzalezlla.faro.ui.components

import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import io.github.brunogonzalezlla.faro.ui.theme.LocalFaroColors

/**
 * "Liquid glass" surface: a blurred copy of what is behind it, a translucent tint, a
 * barely visible edge and a soft top sheen. [backdrop] is a full-screen snapshot of the
 * screen behind the panel (taken when it opens); it is blurred once here.
 */
@Composable
fun GlassPanel(
    modifier: Modifier = Modifier,
    backdrop: ImageBitmap?,
    content: @Composable ColumnScope.() -> Unit,
) {
    val colors = LocalFaroColors.current
    val shape = RoundedCornerShape(26.dp)
    val blurred = remember(backdrop) {
        backdrop?.let { b ->
            val factor = 4
            softwareBlur(b.asAndroidBitmap(), downscale = factor, radius = 6).asImageBitmap() to factor
        }
    }
    var origin by remember { mutableStateOf(Offset.Zero) }
    Column(
        modifier = modifier
            .onGloballyPositioned { origin = it.positionInRoot() }
            .shadow(28.dp, shape, ambientColor = Color.Black.copy(alpha = 0.25f), spotColor = Color.Black.copy(alpha = 0.25f))
            .clip(shape)
            .drawBehind {
                blurred?.let { (img, factor) ->
                    // opaque base: only the blurred copy may show through, never the sharp screen behind
                    drawRect(colors.background)
                    // draw the part of the blurred screen that sits under the panel
                    drawImage(
                        image = img,
                        srcOffset = IntOffset((origin.x / factor).toInt(), (origin.y / factor).toInt()),
                        srcSize = IntSize(
                            (size.width / factor).toInt().coerceAtMost(img.width - (origin.x / factor).toInt()),
                            (size.height / factor).toInt().coerceAtMost(img.height - (origin.y / factor).toInt()),
                        ),
                        dstSize = IntSize(size.width.toInt(), size.height.toInt()),
                    )
                }
                drawRect(colors.glassFill)
                drawRect(Brush.verticalGradient(0f to colors.glassSheen, 0.35f to Color.Transparent))
            }
            .border(1.dp, Brush.verticalGradient(listOf(colors.glassEdge, colors.glassEdge.copy(alpha = colors.glassEdge.alpha * 0.3f))), shape),
        content = content,
    )
}
