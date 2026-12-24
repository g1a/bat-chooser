package io.g1a.batchooser

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.clipPath

// Simple stand-ins until the real artwork is drawn.

/** A plain disc, used for both the full and the new moon. */
fun DrawScope.drawMoonDisc(color: Color, center: Offset, radius: Float) {
    drawCircle(color, radius, center)
}

/** The new moon, with the lit part of the full moon masked over it. */
fun DrawScope.drawMoon(moon: Moon, full: Color, new: Color, center: Offset, radius: Float) {
    drawMoonDisc(new, center, radius)
    if (moon.fraction >= 1f) {
        // Unmasked, so the edge stays smooth.
        drawMoonDisc(full, center, radius)
    } else if (moon.fraction > 0f) {
        val mask = Path()
        litOutline(moon, radius).forEachIndexed { i, point ->
            val x = center.x + point.x
            val y = center.y + point.y
            if (i == 0) mask.moveTo(x, y) else mask.lineTo(x, y)
        }
        mask.close()
        clipPath(mask) { drawMoonDisc(full, center, radius) }
    }
}

/** A "Y" shaped tree standing on [base]. */
fun DrawScope.drawTree(color: Color, base: Offset, height: Float) {
    val fork = base + Offset(0f, -height * 0.5f)
    val width = height * 0.12f
    drawLine(color, base, fork, width, StrokeCap.Round)
    drawLine(color, fork, base + Offset(-height * 0.3f, -height), width, StrokeCap.Round)
    drawLine(color, fork, base + Offset(height * 0.3f, -height), width, StrokeCap.Round)
}

/** A "v" shaped bat centred on [center], [span] wide from wing tip to wing tip. */
fun DrawScope.drawBat(color: Color, center: Offset, span: Float) {
    val body = center + Offset(0f, span * 0.2f)
    val width = span * 0.14f
    drawLine(color, center + Offset(-span * 0.5f, -span * 0.2f), body, width, StrokeCap.Round)
    drawLine(color, body, center + Offset(span * 0.5f, -span * 0.2f), width, StrokeCap.Round)
}
