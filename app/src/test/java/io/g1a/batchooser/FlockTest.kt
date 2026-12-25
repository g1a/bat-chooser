package io.g1a.batchooser

import kotlin.math.hypot
import kotlin.random.Random
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class FlockTest {
    private fun flock() = Flock(Random(1)).apply { resize(1000f, 2000f) }

    private fun Flock.fly(seconds: Int, fps: Int = 60) =
        repeat(seconds * fps) { update(1f / fps) }

    @Test
    fun hasNoBatsBeforeItHasAScreen() {
        val flock = Flock(Random(1))
        flock.update(1f)

        assertTrue(flock.bats.isEmpty())
    }

    @Test
    fun batsStayOnScreen() {
        val flock = flock()
        repeat(60 * 60) {
            flock.update(1f / 60)
            flock.bats.forEach {
                assertTrue(it.position.x in 0f..1000f)
                assertTrue(it.position.y in 0f..2000f)
            }
        }
    }

    @Test
    fun batsKeepMoving() {
        val flock = flock()
        val before = flock.bats
        flock.fly(seconds = 1)

        before.zip(flock.bats).forEach { (a, b) ->
            val moved = hypot(a.position.x - b.position.x, a.position.y - b.position.y)
            assertTrue(moved > 1f)
        }
    }

    @Test
    fun flightDoesNotDependOnTheFrameRate() {
        val slow = flock().apply { fly(seconds = 3, fps = 30) }
        val fast = flock().apply { fly(seconds = 3, fps = 120) }

        slow.bats.zip(fast.bats).forEach { (a, b) ->
            // Rounding may leave one of them a simulation step behind.
            assertEquals(a.position.x, b.position.x, 5f)
            assertEquals(a.position.y, b.position.y, 5f)
        }
    }

    @Test
    fun aLongPauseIsNotCaughtUpOn() {
        val paused = flock().apply { update(60f) }
        val brief = flock().apply { update(0.1f) }

        assertEquals(brief.bats, paused.bats)
    }

    private fun Flock.hover(fingers: Map<Int, Point>, seconds: Int = 3) =
        repeat(seconds * 60) { update(1f / 60, fingers) }

    /** How many bats are circling close to [at]. */
    private fun Flock.near(at: Point) =
        bats.count { hypot(it.position.x - at.x, it.position.y - at.y) < 300f }

    private val left = Point(250f, 500f)
    private val right = Point(750f, 1500f)

    @Test
    fun aFingerDrawsSomeBatsWithoutCoveringIt() {
        val flock = flock()
        flock.hover(mapOf(0 to left))

        assertTrue(flock.near(left) >= 4)
        val close = flock.bats.count {
            hypot(it.position.x - left.x, it.position.y - left.y) < 100f
        }
        assertEquals(0, close)
    }

    @Test
    fun eachFingerGetsAShare() {
        val flock = flock()
        flock.hover(mapOf(0 to left))
        flock.hover(mapOf(0 to left, 1 to right))

        assertTrue(flock.near(left) >= 4)
        assertTrue(flock.near(right) >= 4)
    }

    @Test
    fun batsFollowAMovingFinger() {
        val flock = flock()
        flock.hover(mapOf(0 to left))
        flock.hover(mapOf(0 to right))

        assertTrue(flock.near(right) >= 4)
    }

    @Test
    fun everyBatJoinsTheSwarm() {
        val flock = flock()
        flock.hover(mapOf(0 to left, 1 to right))
        repeat(5 * 60) { flock.update(1f / 60, mapOf(1 to right), swarm = true) }

        assertEquals(flock.bats.size, flock.near(right))
    }

    @Test
    fun touchesMakeHoveringBatsBiggerAndTheRestSmaller() {
        val flock = flock()
        val idle = flock.bats.map { it.span }
        flock.hover(mapOf(0 to left))

        // Four bats hover around one finger; the rest roam.
        val (big, small) = flock.bats.map { it.span }.partition { it > idle.max() }
        assertEquals(4, big.size)
        // A screen is 1000 wide, and idle spans run from 80 to 130.
        big.forEach { assertTrue(it in 130f..160f) }
        small.forEach { assertTrue(it in 60f..80f) }

        flock.hover(emptyMap())

        flock.bats.zip(idle).forEach { (bat, span) -> assertEquals(span, bat.span, 0.1f) }
    }

    @Test
    fun batsChangeSizeGradually() {
        val flock = flock()
        var last = flock.bats
        repeat(60) {
            flock.update(1f / 60, mapOf(0 to left))
            flock.bats.zip(last).forEach { (now, then) ->
                assertEquals(then.span, now.span, 10f)
            }
            last = flock.bats
        }
    }

    @Test
    fun batsLeaveGrowingAndNeverByTheBottom() {
        val flock = flock()
        flock.hover(mapOf(0 to Point(500f, 1900f)))
        val before = flock.bats
        var last = before
        repeat(10 * 60) {
            flock.depart(1f / 60)
            flock.bats.zip(last).forEach { (now, then) ->
                assertTrue(now.position.y <= then.position.y)
                assertTrue(now.span >= then.span)
            }
            last = flock.bats
        }

        assertTrue(flock.allGone)
        last.zip(before).forEach { (after, start) ->
            assertTrue(after.span > start.span)
            val (x, y) = after.position
            val half = after.span / 2
            assertTrue(x < -half || x > 1000f + half || y < -half)
        }
    }

    @Test
    fun batsComeBackFromTheSidesAtTheirUsualSize() {
        val flock = flock()
        val spans = flock.bats.map { it.span }
        repeat(10 * 60) { flock.depart(1f / 60) }
        assertTrue(!flock.allArrived)

        flock.arrive(0f)

        assertEquals(spans, flock.bats.map { it.span })
        flock.bats.forEach {
            val half = it.span / 2
            assertTrue(it.position.x < -half || it.position.x > 1000f + half)
            assertTrue(it.position.y in 0f..2000f)
        }

        repeat(5 * 60) { flock.arrive(1f / 60) }

        assertTrue(flock.allArrived)
        flock.bats.forEach { assertTrue(it.position.x in 0f..1000f) }
    }

    @Test
    fun survivesChangesOfScreenSize() {
        val flock = flock()
        repeat(60) { flock.depart(1f / 60) }
        flock.resize(2000f, 200f)
        repeat(10 * 60) { flock.depart(1f / 60) }
        assertTrue(flock.allGone)
        repeat(10 * 60) { flock.arrive(1f / 60) }
        assertTrue(flock.allArrived)
        flock.resize(2000f, 100f)
        flock.fly(seconds = 2)

        flock.bats.forEach {
            assertTrue(it.position.x in 0f..2000f)
            assertTrue(it.position.y in 0f..100f)
        }
    }
}
