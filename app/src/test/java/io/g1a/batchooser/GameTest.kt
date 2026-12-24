package io.g1a.batchooser

import kotlin.random.Random
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class GameTest {
    private var now = 0L
    private val game = Game(Chooser(Random(1)) { now }, Flock(Random(1)))

    @Test
    fun tracksEachFingerAsItMoves() {
        game.pointer(0, Point(1f, 2f), pressed = true)
        game.pointer(1, Point(3f, 4f), pressed = true)
        game.pointer(0, Point(5f, 6f), pressed = true)

        assertEquals(mapOf(0 to Point(5f, 6f), 1 to Point(3f, 4f)), game.touches)
        assertEquals(ChooserState.Countdown(setOf(0, 1), 0L), game.state)
    }

    @Test
    fun liftingAFingerForgetsIt() {
        game.pointer(0, Point(1f, 2f), pressed = true)
        game.pointer(0, Point(1f, 2f), pressed = false)

        assertTrue(game.touches.isEmpty())
        assertEquals(ChooserState.Idle, game.state)
    }

    @Test
    fun roundsCanBeRepeatedWithoutBats() {
        repeat(2) {
            game.pointer(it, Point(0f, 0f), pressed = true)
            now += COUNTDOWN_MILLIS
            game.tick()
            assertEquals(ChooserState.Chosen(it), game.state)

            game.pointer(it, Point(0f, 0f), pressed = false)
            assertTrue(game.state is ChooserState.Waxing)

            now += COUNTDOWN_MILLIS
            game.tick()
            assertEquals(ChooserState.Idle, game.state)
        }
    }

    @Test
    fun onlyTheChosenFingerStaysACandidate() {
        game.pointer(0, Point(1f, 2f), pressed = true)
        game.pointer(1, Point(3f, 4f), pressed = true)
        assertEquals(setOf(0, 1), game.candidates.keys)

        now += COUNTDOWN_MILLIS
        game.tick()

        val chosen = (game.state as ChooserState.Chosen).finger
        assertEquals(setOf(chosen), game.candidates.keys)
    }

    @Test
    fun theMoonWaitsForTheBatsToLeave() {
        game.resize(1000f, 2000f)
        game.pointer(0, Point(500f, 500f), pressed = true)
        now += COUNTDOWN_MILLIS
        game.tick()
        game.pointer(0, Point(500f, 500f), pressed = false)

        game.tick(1f / 60)
        assertEquals(ChooserState.Departing, game.state)

        repeat(10 * 60) { game.tick(1f / 60) }
        assertTrue(game.state is ChooserState.Waxing)
        assertTrue(game.bats.isEmpty())

        now += COUNTDOWN_MILLIS
        game.tick(1f / 60)
        assertEquals(ChooserState.Returning, game.state)

        // Touches are shut out until the bats are back.
        game.pointer(1, Point(500f, 500f), pressed = true)
        assertTrue(game.candidates.isEmpty())

        repeat(10 * 60) { game.tick(1f / 60) }
        assertEquals(ChooserState.Idle, game.state)
    }

    private fun press(finger: Int, pressed: Boolean = true) =
        game.pointer(finger, Point(500f, 500f), pressed)

    @Test
    fun resetReturnsToTheStartFromEveryState() {
        game.resize(1000f, 2000f)
        val steps = listOf<() -> Unit>(
            { press(0) },
            { now += COUNTDOWN_MILLIS; game.tick(1f / 60) },
            { press(0, pressed = false); game.tick(1f / 60) },
            { repeat(10 * 60) { game.tick(1f / 60) } },
            { now += COUNTDOWN_MILLIS; game.tick(1f / 60) },
        )
        for (reached in 1..steps.size) {
            steps.take(reached).forEach { it() }
            game.reset()

            assertEquals(ChooserState.Idle, game.state)
            assertTrue(game.touches.isEmpty())
            assertEquals(12, game.bats.size)
            game.bats.forEach {
                assertTrue(it.position.x in 0f..1000f)
                assertTrue(it.position.y in 0f..2000f)
            }
        }
    }

    @Test
    fun aCancelledCountdownStartsOver() {
        game.resize(1000f, 2000f)
        press(0)
        press(1)
        // A cancelled gesture lifts every finger.
        press(0, pressed = false)
        press(1, pressed = false)

        assertEquals(ChooserState.Idle, game.state)
    }

    @Test
    fun thereCanBeMoreFingersThanBats() {
        game.resize(1000f, 2000f)
        repeat(20) { press(it) }
        repeat(60) { game.tick(1f / 60) }
        now += COUNTDOWN_MILLIS
        repeat(60) { game.tick(1f / 60) }

        assertTrue(game.state is ChooserState.Chosen)
        assertEquals(1, game.candidates.size)
    }

    @Test
    fun aTouchTakenByAButtonNeverPlays() {
        game.pointer(0, Point(1f, 1f), pressed = true, claimed = true)
        // Sliding off the button does not make it a player.
        game.pointer(0, Point(500f, 500f), pressed = true)

        assertTrue(game.touches.isEmpty())
        assertEquals(ChooserState.Idle, game.state)

        game.pointer(0, Point(500f, 500f), pressed = false)
        press(1)
        assertEquals(setOf(1), game.candidates.keys)
    }
}
