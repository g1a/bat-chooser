package io.g1a.batchooser

import kotlin.math.PI
import kotlin.math.cos

/** Wing beats per second. */
const val FLAPS_PER_SECOND = 4f

// In degrees. The wings are drawn raised, so they swing around a lower angle.
private const val MAX_LEAN = 20f
private const val WING_REST = -30f
private const val WING_SWING = 40f

/** How far the body rises and falls, as a fraction of the span. */
private const val BOB = 0.04f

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

/**
 * How to hold the bat's artwork.
 *
 * @param lean how far the whole bat tips over, in degrees clockwise.
 * @param wingLift how far each wing is turned up from how it is drawn, in degrees.
 * @param bob how far the bat sits below [Bat.position], in pixels.
 */
data class BatPose(val lean: Float, val wingLift: Float, val bob: Float)

fun batPose(bat: Bat): BatPose {
    // 1 with the wings fully up, -1 fully down.
    val lift = cos(2 * PI.toFloat() * bat.flap)
    return BatPose(
        lean = MAX_LEAN * cos(bat.heading),
        wingLift = WING_REST + WING_SWING * lift,
        bob = bat.span * BOB * lift,
    )
}
