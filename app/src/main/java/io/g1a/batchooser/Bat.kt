package io.g1a.batchooser

import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/** Wing beats per second. */
const val FLAPS_PER_SECOND = 4f

private const val MAX_LEAN = (PI / 9).toFloat()

/**
 * One bat, always seen face on.
 *
 * @param position the middle of the bat, in pixels.
 * @param span wing tip to wing tip when the wings are level, in pixels.
 * @param heading where it is moving next, in radians clockwise from the right.
 *   The bat only leans towards it.
 * @param flap how far through a wing beat it is, from 0 (wings up) to 1.
 */
data class Bat(val position: Point, val span: Float, val heading: Float, val flap: Float)

/** The placeholder "v": left wing tip, body, right wing tip. */
fun batOutline(bat: Bat): List<Point> {
    // 1 with the wings fully up, -1 fully down.
    val lift = cos(2 * PI.toFloat() * bat.flap)
    val lean = MAX_LEAN * cos(bat.heading)
    // The wings look shorter the further they are from level.
    val reach = bat.span * (0.5f - 0.08f * lift * lift)
    val bodyY = bat.span * 0.08f * (1f + lift)
    val tipY = -bat.span * 0.22f * lift
    return listOf(Point(-reach, tipY), Point(0f, bodyY), Point(reach, tipY)).map {
        Point(
            bat.position.x + it.x * cos(lean) - it.y * sin(lean),
            bat.position.y + it.x * sin(lean) + it.y * cos(lean),
        )
    }
}
