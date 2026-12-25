package io.g1a.batchooser

import kotlin.math.PI
import kotlin.math.sin

/**
 * The shape of the hill along the bottom of a screen [width] by [height].
 * It scales with the width, so it looks the same on any length of screen.
 */
class Hill(private val width: Float, private val height: Float) {
    /** The height on screen of the hill's surface, [x] of the way across. */
    fun top(x: Float): Float {
        val bulge = sin(PI.toFloat() * x)
        return above(EDGE_RISE + (CREST_RISE - EDGE_RISE) * bulge * bulge)
    }

    /** A spot [x] of the way across, [rise] widths above the bottom. */
    fun spot(x: Float, rise: Float) = Point(width * x, above(rise))

    /** The outline of the path: up its left side, then back down its right. */
    fun path(): List<Point> {
        val steps = 32
        val sides = (0..steps).map {
            val t = it.toFloat() / steps
            // One bend each way, starting and ending in the middle.
            val x = width * (0.5f + PATH_SWAY * sin(2 * PI.toFloat() * t))
            val y = height + (top(0.5f) - height) * t
            // Narrowing into the distance.
            val half = width * (PATH_FOOT + (PATH_HEAD - PATH_FOOT) * t) / 2
            Point(x - half, y) to Point(x + half, y)
        }
        return sides.map { it.first } + sides.map { it.second }.asReversed()
    }

    private fun above(rise: Float) = height - width * rise

    private companion object {
        // All in widths of the screen.
        const val EDGE_RISE = 0.09f
        const val CREST_RISE = 0.23f
        const val PATH_SWAY = 0.07f
        const val PATH_FOOT = 0.13f
        const val PATH_HEAD = 0.025f
    }
}
