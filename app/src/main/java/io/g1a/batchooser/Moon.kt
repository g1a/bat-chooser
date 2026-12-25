package io.g1a.batchooser

import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * How the moon looks. [fraction] is how much of it is lit, from 0 (gone) to 1
 * (full). A waxing moon is lit on the right, a waning one on the left.
 */
data class Moon(val fraction: Float, val waxing: Boolean) {
    companion object {
        val Full = Moon(1f, waxing = false)
    }
}

/** The moon to show at time [now], in the same milliseconds as the game clock. */
fun moonFor(state: ChooserState, now: Long): Moon {
    fun progress(start: Long, duration: Long) =
        ((now - start).toFloat() / duration).coerceIn(0f, 1f)
    return when (state) {
        ChooserState.Idle, ChooserState.Returning -> Moon.Full
        is ChooserState.Countdown -> Moon(1f - progress(state.startMillis, JOIN_MILLIS), waxing = false)
        is ChooserState.Chosen, ChooserState.Departing -> Moon(0f, waxing = false)
        is ChooserState.Waxing -> Moon(progress(state.startMillis, WAX_MILLIS), waxing = true)
    }
}

/**
 * The outline of the lit part of a moon of [radius] centred on (0, 0): down the
 * lit edge of the disc, then back up the shadow line, which is half an ellipse.
 */
fun litOutline(moon: Moon, radius: Float, steps: Int = 48): List<Point> {
    val side = if (moon.waxing) 1f else -1f
    val shadow = 1f - 2f * moon.fraction
    fun point(i: Int, squash: Float): Point {
        val angle = PI * i / steps
        return Point(
            side * squash * radius * sin(angle).toFloat(),
            -radius * cos(angle).toFloat(),
        )
    }
    return List(steps + 1) { point(it, 1f) } + List(steps + 1) { point(steps - it, shadow) }
}
