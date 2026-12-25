package io.g1a.batchooser

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class HillTest {
    private val hill = Hill(1000f, 2000f)

    @Test
    fun crestIsInTheMiddle() {
        assertEquals(1770f, hill.top(0.5f), 0.01f)
        assertEquals(1910f, hill.top(0f), 0.01f)
        assertEquals(hill.top(0.2f), hill.top(0.8f), 0.01f)
    }

    @Test
    fun shapeFollowsTheWidthNotTheHeight() {
        val longer = Hill(1000f, 2400f)
        assertEquals(2000f - hill.top(0.3f), 2400f - longer.top(0.3f), 0.01f)
    }

    @Test
    fun pathRunsFromTheBottomToTheCrest() {
        val points = hill.path()
        assertEquals(2000f, points.first().y, 0.01f)
        assertEquals(2000f, points.last().y, 0.01f)
        assertEquals(hill.top(0.5f), points.minOf { it.y }, 0.01f)
        assertTrue(points.all { it.y >= hill.top(it.x / 1000f) - 0.5f })
    }
}
