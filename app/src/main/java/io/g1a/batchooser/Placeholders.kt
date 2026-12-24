package io.g1a.batchooser

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope

// Simple stand-ins until the real artwork is drawn.

/** A plain disc, used for both the full and the new moon. */
fun DrawScope.drawMoonDisc(color: Color, center: Offset, radius: Float) {
    drawCircle(color, radius, center)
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
