package io.g1a.batchooser

import kotlin.math.PI
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class BatTest {
    private val up = (PI / 2).toFloat()

    private fun bat(flap: Float, heading: Float = up) =
        Bat(Point(100f, 200f), span = 50f, heading = heading, flap = flap)

    @Test
    fun wingsBeatAboveAndBelowTheBody() {
        val (leftUp, bodyUp, _) = batOutline(bat(flap = 0f))
        val (leftDown, bodyDown, _) = batOutline(bat(flap = 0.5f))

        assertTrue(leftUp.y < bodyUp.y)
        assertTrue(leftDown.y > bodyDown.y)
    }

    @Test
    fun aWholeBeatReturnsToTheStart() {
        batOutline(bat(0f)).zip(batOutline(bat(1f))).forEach { (a, b) ->
            assertEquals(a.x, b.x, 0.001f)
            assertEquals(a.y, b.y, 0.001f)
        }
    }

    @Test
    fun isLevelAndSymmetricWhenHeadingStraightDown() {
        val (left, body, right) = batOutline(bat(flap = 0.3f))

        assertEquals(left.y, right.y, 0.001f)
        assertEquals(100f - left.x, right.x - 100f, 0.001f)
        assertEquals(100f, body.x, 0.001f)
    }

    @Test
    fun leansTheWayItIsGoing() {
        val (left, _, right) = batOutline(bat(flap = 0.25f, heading = 0f))
        assertTrue(right.y > left.y)

        val (otherLeft, _, otherRight) = batOutline(bat(flap = 0.25f, heading = PI.toFloat()))
        assertTrue(otherRight.y < otherLeft.y)
    }
}
