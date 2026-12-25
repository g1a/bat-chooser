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
    fun wingsBeatUpAndDownWhileTheBodyBobs() {
        val up = batPose(bat(flap = 0f))
        val down = batPose(bat(flap = 0.5f))

        assertTrue(up.wingLift > down.wingLift)
        assertTrue(up.bob > down.bob)
    }

    @Test
    fun aWholeBeatReturnsToTheStart() {
        val start = batPose(bat(0f))
        val end = batPose(bat(1f))

        assertEquals(start.wingLift, end.wingLift, 0.001f)
        assertEquals(start.bob, end.bob, 0.001f)
    }

    @Test
    fun isLevelWhenHeadingStraightDown() {
        assertEquals(0f, batPose(bat(flap = 0.3f)).lean, 0.001f)
    }

    @Test
    fun leansTheWayItIsGoing() {
        assertTrue(batPose(bat(flap = 0.25f, heading = 0f)).lean > 0f)
        assertTrue(batPose(bat(flap = 0.25f, heading = PI.toFloat())).lean < 0f)
    }
}
