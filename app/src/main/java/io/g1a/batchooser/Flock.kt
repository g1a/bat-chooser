package io.g1a.batchooser

import kotlin.math.PI
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.min
import kotlin.math.sin
import kotlin.random.Random

/** The motion is simulated in steps of this length, whatever the frame rate. */
private const val STEP = 1f / 120f

/** A longer gap between frames is treated as a pause, not caught up on. */
private const val MAX_FRAME = 0.1f

// Distances are in screen widths, so that every phone looks alike.
private const val EDGE = 0.12f

// Wing spans. Idle bats vary between the first two. While fingers are down, the
// bats hovering around them are a little bigger than that, the rest a little
// smaller. Each change is eased, at this rate per second.
private const val MIN_SPAN = 0.08f
private const val MAX_SPAN = 0.13f
private const val HOVER_SPAN = 0.145f
private const val ROAM_SPAN = 0.07f
private const val RESIZE_RATE = 6f
private const val MIN_SPEED = 0.18f
private const val MAX_SPEED = 0.38f
private const val MAX_TURN = 3f
private const val TURN_CHANGE = 12f
private const val EDGE_TURN = 5f

// Hovering. The inner orbit is wide enough to clear a fingertip.
private const val MIN_ORBIT = 0.17f
private const val MAX_ORBIT = 0.26f
private const val ORBIT_TURN = 2.5f
private const val CHASE_SPEED = 1.4f
private const val CHASE_GAIN = 8f

/** How many bats one finger draws, and how many are left to roam if possible. */
private const val PER_FINGER = 4
private const val ROAMERS = 3

// Leaving: faster and bigger all the time, as if coming towards the viewer.
private const val EXIT_SPEED = 0.5f
private const val EXIT_ACCELERATION = 1f
private const val EXIT_GROWTH = 1f

// Returning. Bats start at different distances, so they do not arrive in a line.
private const val ENTRY_SPEED = 0.5f
private const val ENTRY_STAGGER = 0.8f
private const val ENTRY_TILT = 0.4f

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
        val orbit: Float,
        val spin: Float,
    ) {
        /** The finger this bat is hovering around, if any. */
        var finger: Int? = null
        var angle = 0f

        /** The wing span now, which eases towards what the touches call for. */
        var size = span

        /** How much bigger than usual, and whether it has left the screen. */
        var scale = 1f
        var gone = false

        /** Whether it is still on its way in from a side. */
        var entering = false
    }

    private val flyers = mutableListOf<Flyer>()
    private var width = 0f
    private var height = 0f
    private var owed = 0f
    private var leaving = false
    private var leavingFor = 0f

    /** How close to the top or bottom bats turn back, even on a very short screen. */
    private val margin get() = min(EDGE * width, height / 4)

    /** The bats as they are now. */
    val bats: List<Bat>
        get() = flyers.map {
            Bat(Point(it.x, it.y), it.size * width * it.scale, it.heading, it.flap)
        }

    /** Whether every bat has flown off the screen, or there are none. */
    val allGone: Boolean get() = flyers.all { it.gone }

    /** Whether every bat that left is back and roaming. */
    val allArrived: Boolean get() = !leaving && flyers.none { it.entering }

    /** Sets the screen size in pixels. Bats keep their relative places. */
    fun resize(width: Float, height: Float) {
        if (width <= 0f || height <= 0f) return
        if (flyers.isEmpty()) {
            repeat(count) {
                flyers += Flyer(
                    x = between(EDGE, 1f - EDGE) * width,
                    y = between(margin, height - margin),
                    heading = between(-PI.toFloat(), PI.toFloat()),
                    turn = 0f,
                    speed = between(MIN_SPEED, MAX_SPEED),
                    span = between(MIN_SPAN, MAX_SPAN),
                    flap = random.nextFloat(),
                    orbit = between(MIN_ORBIT, MAX_ORBIT),
                    spin = if (it % 2 == 0) ORBIT_TURN else -ORBIT_TURN,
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

    /** Forgets the flight so far, and scatters fresh roaming bats. */
    fun reset() {
        flyers.clear()
        owed = 0f
        leaving = false
        resize(width, height)
    }

    /**
     * Flies on for [seconds], with some bats drawn to each of the [fingers], or
     * all of them if [swarm] is set.
     */
    fun update(seconds: Float, fingers: Map<Int, Point> = emptyMap(), swarm: Boolean = false) {
        if (flyers.isEmpty()) return
        if (leaving) comeBack()
        // Anything still on its way in is put on screen by the first move.
        flyers.forEach { it.entering = false }
        share(fingers, swarm)
        inSteps(seconds) {
            flyers.forEach { bat ->
                val target = bat.finger?.let(fingers::getValue)
                grow(bat, fingers.isNotEmpty())
                if (target == null) roam(bat) else hover(bat, target)
                beat(bat)
            }
        }
    }

    /**
     * Flies on for [seconds] towards the viewer, leaving by the left, right or
     * top edge. The next [update] brings the bats back.
     */
    fun depart(seconds: Float) {
        if (!leaving) {
            leaving = true
            leavingFor = 0f
            flyers.forEach {
                it.finger = null
                it.entering = false
                // Never downwards, so never out of the bottom.
                it.heading = between(-PI.toFloat(), 0f)
            }
        }
        inSteps(seconds) {
            leavingFor += STEP
            val speed = (EXIT_SPEED + EXIT_ACCELERATION * leavingFor) * width
            flyers.filterNot { it.gone }.forEach {
                it.x += cos(it.heading) * speed * STEP
                it.y += sin(it.heading) * speed * STEP
                it.scale += EXIT_GROWTH * STEP
                // A little over half the span, to allow for thick wings.
                val reach = it.size * width * it.scale * 0.6f
                it.gone = it.x < -reach || it.x > width + reach || it.y < -reach
                beat(it)
            }
        }
    }

    /**
     * Flies on for [seconds], bringing the bats that left back in from the left
     * and right. Each one roams once it is well inside the screen.
     */
    fun arrive(seconds: Float) {
        if (leaving) enter()
        inSteps(seconds) {
            flyers.forEach {
                if (it.entering) flyIn(it) else roam(it)
                beat(it)
            }
        }
    }

    /** Puts every bat just off one side, heading inwards. */
    private fun enter() {
        leaving = false
        flyers.forEach {
            val fromLeft = random.nextBoolean()
            val away = it.span * width * 0.6f + between(0f, ENTRY_STAGGER) * width
            it.x = if (fromLeft) -away else width + away
            it.y = between(margin, height - margin)
            val tilt = between(-ENTRY_TILT, ENTRY_TILT)
            it.heading = if (fromLeft) tilt else wrap(PI.toFloat() + tilt)
            it.size = it.span
            it.scale = 1f
            it.gone = false
            it.entering = true
        }
    }

    private fun flyIn(bat: Flyer) {
        bat.x += cos(bat.heading) * ENTRY_SPEED * width * STEP
        bat.y = (bat.y + sin(bat.heading) * ENTRY_SPEED * width * STEP)
            .coerceIn(margin, height - margin)
        bat.entering = bat.x < EDGE * width || bat.x > width - EDGE * width
    }

    // For a game that was cut short: bats reappear on screen at their usual size.
    private fun comeBack() {
        leaving = false
        flyers.forEach {
            it.size = it.span
            it.scale = 1f
            it.gone = false
            it.x = between(EDGE, 1f - EDGE) * width
            it.y = between(margin, height - margin)
        }
    }

    private inline fun inSteps(seconds: Float, step: () -> Unit) {
        owed += seconds.coerceIn(0f, MAX_FRAME)
        while (owed >= STEP) {
            step()
            owed -= STEP
        }
    }

    private fun grow(bat: Flyer, touched: Boolean) {
        val wanted = when {
            bat.finger != null -> HOVER_SPAN
            touched -> ROAM_SPAN
            else -> bat.span
        }
        bat.size += (wanted - bat.size) * RESIZE_RATE * STEP
    }

    private fun beat(bat: Flyer) {
        bat.flap = (bat.flap + FLAPS_PER_SECOND * STEP) % 1f
    }

    /** Gives each finger its share of bats, moving as few as possible. */
    private fun share(fingers: Map<Int, Point>, swarm: Boolean) {
        flyers.forEach { if (it.finger !in fingers) it.finger = null }
        if (fingers.isEmpty()) return
        val each = if (swarm) {
            count / fingers.size
        } else {
            ((count - ROAMERS) / fingers.size).coerceIn(1, PER_FINGER)
        }
        fingers.keys.forEach { finger ->
            flyers.filter { it.finger == finger }.drop(each).forEach { it.finger = null }
        }
        fingers.forEach { (finger, at) ->
            repeat(each - flyers.count { it.finger == finger }) {
                val nearest = flyers.filter { it.finger == null }
                    .minByOrNull { hypot(it.x - at.x, it.y - at.y) } ?: return@forEach
                nearest.finger = finger
                // Join the circle on the near side.
                nearest.angle = atan2(nearest.y - at.y, nearest.x - at.x)
            }
        }
    }

    /** Chases a point that circles [target]. */
    private fun hover(bat: Flyer, target: Point) {
        bat.angle = wrap(bat.angle + bat.spin * STEP)
        val dx = target.x + cos(bat.angle) * bat.orbit * width - bat.x
        val dy = target.y + sin(bat.angle) * bat.orbit * width - bat.y
        val distance = hypot(dx, dy)
        if (distance == 0f) return
        bat.heading = atan2(dy, dx)
        val speed = min(distance * CHASE_GAIN, CHASE_SPEED * width)
        move(bat, speed * STEP)
    }

    private fun roam(bat: Flyer) {
        bat.turn = (bat.turn + between(-TURN_CHANGE, TURN_CHANGE) * STEP * 4f)
            .coerceIn(-MAX_TURN, MAX_TURN)
        var turn = bat.turn
        val side = EDGE * width
        val nearEdge = bat.x < side || bat.x > width - side ||
            bat.y < margin || bat.y > height - margin
        if (nearEdge) {
            val home = atan2(height / 2 - bat.y, width / 2 - bat.x)
            turn = if (sin(home - bat.heading) >= 0f) EDGE_TURN else -EDGE_TURN
        }
        bat.heading = wrap(bat.heading + turn * STEP)
        move(bat, bat.speed * width * STEP)
    }

    /** Moves along the heading, without leaving the screen. */
    private fun move(bat: Flyer, distance: Float) {
        val half = bat.size * width / 2
        val halfHeight = min(half, height / 2)
        bat.x = (bat.x + cos(bat.heading) * distance).coerceIn(half, width - half)
        bat.y = (bat.y + sin(bat.heading) * distance).coerceIn(halfHeight, height - halfHeight)
    }

    private fun between(low: Float, high: Float) = low + random.nextFloat() * (high - low)

    private fun wrap(angle: Float): Float {
        val turn = 2 * PI.toFloat()
        return ((angle % turn) + turn + PI.toFloat()) % turn - PI.toFloat()
    }
}
