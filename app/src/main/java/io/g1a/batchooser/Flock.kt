package io.g1a.batchooser

import kotlin.math.PI
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

/** The motion is simulated in steps of this length, whatever the frame rate. */
private const val STEP = 1f / 120f

/** A longer gap between frames is treated as a pause, not caught up on. */
private const val MAX_FRAME = 0.1f

// Distances are in screen widths, so that every phone looks alike.
private const val EDGE = 0.12f
private const val MIN_SPEED = 0.18f
private const val MAX_SPEED = 0.38f
private const val MAX_TURN = 3f
private const val TURN_CHANGE = 12f
private const val EDGE_TURN = 5f

/** The bats and how they fly. Nothing happens until [resize] gives it a screen. */
class Flock(private val random: Random, private val count: Int = 12) {
    private class Flyer(
        var x: Float,
        var y: Float,
        var heading: Float,
        var turn: Float,
        val speed: Float,
        val span: Float,
        var flap: Float,
    )

    private val flyers = mutableListOf<Flyer>()
    private var width = 0f
    private var height = 0f
    private var owed = 0f

    /** The bats as they are now. */
    val bats: List<Bat>
        get() = flyers.map { Bat(Point(it.x, it.y), it.span * width, it.heading, it.flap) }

    /** Sets the screen size in pixels. Bats keep their relative places. */
    fun resize(width: Float, height: Float) {
        if (width <= 0f || height <= 0f) return
        if (flyers.isEmpty()) {
            repeat(count) {
                flyers += Flyer(
                    x = between(EDGE, 1f - EDGE) * width,
                    y = between(EDGE * width, height - EDGE * width),
                    heading = between(-PI.toFloat(), PI.toFloat()),
                    turn = 0f,
                    speed = between(MIN_SPEED, MAX_SPEED),
                    span = between(0.08f, 0.13f),
                    flap = random.nextFloat(),
                )
            }
        } else {
            flyers.forEach {
                it.x *= width / this.width
                it.y *= height / this.height
            }
        }
        this.width = width
        this.height = height
    }

    /** Flies on for [seconds]. */
    fun update(seconds: Float) {
        if (flyers.isEmpty()) return
        owed += seconds.coerceIn(0f, MAX_FRAME)
        while (owed >= STEP) {
            flyers.forEach(::step)
            owed -= STEP
        }
    }

    private fun step(bat: Flyer) {
        bat.turn = (bat.turn + between(-TURN_CHANGE, TURN_CHANGE) * STEP * 4f)
            .coerceIn(-MAX_TURN, MAX_TURN)
        var turn = bat.turn
        val margin = EDGE * width
        val nearEdge = bat.x < margin || bat.x > width - margin ||
            bat.y < margin || bat.y > height - margin
        if (nearEdge) {
            val home = atan2(height / 2 - bat.y, width / 2 - bat.x)
            turn = if (sin(home - bat.heading) >= 0f) EDGE_TURN else -EDGE_TURN
        }
        bat.heading = wrap(bat.heading + turn * STEP)
        val distance = bat.speed * width * STEP
        val half = bat.span * width / 2
        bat.x = (bat.x + cos(bat.heading) * distance).coerceIn(half, width - half)
        bat.y = (bat.y + sin(bat.heading) * distance).coerceIn(half, height - half)
        bat.flap = (bat.flap + FLAPS_PER_SECOND * STEP) % 1f
    }

    private fun between(low: Float, high: Float) = low + random.nextFloat() * (high - low)

    private fun wrap(angle: Float): Float {
        val turn = 2 * PI.toFloat()
        return ((angle % turn) + turn + PI.toFloat()) % turn - PI.toFloat()
    }
}
