package io.g1a.batchooser

import kotlin.math.PI
import kotlin.math.abs
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class MoonTest {
    @Test
    fun moonFollowsTheGame() {
        val half = COUNTDOWN_MILLIS / 2
        val countdown = ChooserState.Countdown(setOf(0), 100L)

        assertEquals(Moon.Full, moonFor(ChooserState.Idle, 0L))
        assertEquals(Moon.Full, moonFor(countdown, 100L))
        assertEquals(Moon(0.5f, waxing = false), moonFor(countdown, 100L + half))
        assertEquals(Moon(0f, waxing = false), moonFor(countdown, 100L + 2 * COUNTDOWN_MILLIS))
        assertEquals(Moon(0f, waxing = false), moonFor(ChooserState.Chosen(0), 0L))
        assertEquals(Moon(0f, waxing = false), moonFor(ChooserState.Departing, 0L))
        assertEquals(Moon(0.5f, waxing = true), moonFor(ChooserState.Waxing(100L), 100L + half))
        assertEquals(Moon.Full, moonFor(ChooserState.Returning, 0L))
    }

    @Test
    fun litAreaMatchesTheFraction() {
        for (fraction in listOf(0f, 0.25f, 0.5f, 0.75f, 1f)) {
            for (waxing in listOf(false, true)) {
                val area = area(litOutline(Moon(fraction, waxing), 100f))
                assertEquals(fraction * PI.toFloat() * 10_000f, area, 40f)
            }
        }
    }

    @Test
    fun waxingIsLitOnTheRightAndWaningOnTheLeft() {
        assertTrue(litOutline(Moon(0.25f, waxing = true), 100f).all { it.x >= -0.01f })
        assertTrue(litOutline(Moon(0.25f, waxing = false), 100f).all { it.x <= 0.01f })
    }

    /** The shoelace formula. */
    private fun area(outline: List<Point>): Float {
        var twice = 0f
        outline.indices.forEach {
            val a = outline[it]
            val b = outline[(it + 1) % outline.size]
            twice += a.x * b.y - b.x * a.y
        }
        return abs(twice) / 2
    }
}
