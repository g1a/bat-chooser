package io.g1a.batchooser

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.tooling.preview.Preview

class HillColors(val ground: Color, val path: Color, val gravestone: Color)

@Composable
fun rememberHillColors(): HillColors {
    val ground = colorResource(R.color.hill)
    val path = colorResource(R.color.hill_path)
    val gravestone = colorResource(R.color.gravestone)
    return remember(ground, path, gravestone) { HillColors(ground, path, gravestone) }
}

/** Where a gravestone stands and how it leans. Sizes are in screen widths. */
private class Gravestone(
    val x: Float,
    val rise: Float,
    val width: Float,
    val height: Float,
    val lean: Float,
)

private val gravestones = listOf(
    Gravestone(x = 0.35f, rise = 0.115f, width = 0.060f, height = 0.085f, lean = -6f),
    Gravestone(x = 0.64f, rise = 0.140f, width = 0.050f, height = 0.070f, lean = 5f),
)

/** The hill, with its path and gravestones. */
fun DrawScope.drawHill(colors: HillColors) {
    val hill = Hill(size.width, size.height)
    val ground = Path().apply {
        moveTo(0f, size.height)
        val steps = 48
        for (i in 0..steps) {
            val x = i.toFloat() / steps
            lineTo(size.width * x, hill.top(x))
        }
        lineTo(size.width, size.height)
        close()
    }
    drawPath(ground, colors.ground)

    val path = Path().apply {
        hill.path().forEachIndexed { i, point ->
            if (i == 0) moveTo(point.x, point.y) else lineTo(point.x, point.y)
        }
        close()
    }
    drawPath(path, colors.path)

    gravestones.forEach {
        val base = hill.spot(it.x, it.rise)
        drawGravestone(
            colors.gravestone,
            Offset(base.x, base.y),
            Size(size.width * it.width, size.width * it.height),
            it.lean,
        )
    }
}

/** A blank stone with a rounded top, standing on [base]. */
private fun DrawScope.drawGravestone(color: Color, base: Offset, stone: Size, lean: Float) {
    val left = base.x - stone.width / 2
    val right = base.x + stone.width / 2
    val top = base.y - stone.height
    val shape = Path().apply {
        moveTo(left, base.y)
        // The top is a half circle as wide as the stone.
        arcTo(Rect(left, top, right, top + stone.width), 180f, 180f, false)
        lineTo(right, base.y)
        close()
    }
    rotate(lean, base) { drawPath(shape, color) }
}

@Preview(widthDp = 360, heightDp = 120)
@Composable
private fun HillPreview() {
    val colors = rememberHillColors()
    Canvas(Modifier.fillMaxSize().background(colorResource(R.color.night_sky))) {
        drawHill(colors)
    }
}
