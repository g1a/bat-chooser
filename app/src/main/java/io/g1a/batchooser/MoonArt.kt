package io.g1a.batchooser

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.Paint
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.res.imageResource

/** Pictures of the same disc, lit and unlit, each filling its square. */
class MoonArt(val full: ImageBitmap, val new: ImageBitmap)

@Composable
fun rememberMoonArt(): MoonArt {
    val full = ImageBitmap.imageResource(R.drawable.moon_full)
    val new = ImageBitmap.imageResource(R.drawable.moon_new)
    return remember(full, new) { MoonArt(full, new) }
}

/** The new moon, with the lit part of the full moon masked over it. */
fun DrawScope.drawMoon(moon: Moon, art: MoonArt, center: Offset, radius: Float) {
    if (moon.fraction >= 1f) {
        drawDisc(art.full, center, radius)
        return
    }
    drawDisc(art.new, center, radius)
    if (moon.fraction <= 0f) return

    val mask = Path()
    litOutline(moon, radius).forEachIndexed { i, point ->
        val x = center.x + point.x
        val y = center.y + point.y
        if (i == 0) mask.moveTo(x, y) else mask.lineTo(x, y)
    }
    mask.close()
    // In a layer of its own, the full moon keeps only what the mask covers.
    drawIntoCanvas { it.saveLayer(Rect(center, radius), Paint()) }
    drawPath(mask, Color.White)
    drawDisc(art.full, center, radius, BlendMode.SrcIn)
    drawIntoCanvas { it.restore() }
}

private fun DrawScope.drawDisc(
    image: ImageBitmap,
    center: Offset,
    radius: Float,
    blendMode: BlendMode = BlendMode.SrcOver,
) {
    // Scaled by a transform, so that the position is not rounded to whole pixels.
    withTransform({
        translate(center.x - radius, center.y - radius)
        scale(2 * radius / image.width, 2 * radius / image.height, Offset.Zero)
    }) {
        drawImage(image, blendMode = blendMode)
    }
}
