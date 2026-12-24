package io.g1a.batchooser

import io.g1a.batchooser.ChooserEvent.BatsArrived
import io.g1a.batchooser.ChooserEvent.BatsGone
import io.g1a.batchooser.ChooserEvent.FingerDown
import io.g1a.batchooser.ChooserEvent.FingerUp
import io.g1a.batchooser.ChooserEvent.Reset
import io.g1a.batchooser.ChooserEvent.Tick
import io.g1a.batchooser.ChooserState.Chosen
import io.g1a.batchooser.ChooserState.Countdown
import io.g1a.batchooser.ChooserState.Departing
import io.g1a.batchooser.ChooserState.Idle
import io.g1a.batchooser.ChooserState.Returning
import io.g1a.batchooser.ChooserState.Waxing
import kotlin.random.Random
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ChooserTest {
    private var now = 1_000L
    private val chooser = Chooser(Random(1)) { now }

    private fun send(vararg events: ChooserEvent) = events.forEach { chooser.handle(it) }

    private fun advance(millis: Long) {
        now += millis
        send(Tick)
    }

    private fun toChosen() {
        send(FingerDown(7))
        advance(COUNTDOWN_MILLIS)
    }

    private fun toDeparting() {
        toChosen()
        send(FingerUp(7))
    }

    private fun toWaxing() {
        toDeparting()
        send(BatsGone)
    }

    private fun toReturning() {
        toWaxing()
        advance(COUNTDOWN_MILLIS)
    }

    private fun assertIgnores(vararg events: ChooserEvent) {
        val before = chooser.state
        events.forEach { assertEquals("after $it", before, chooser.handle(it)) }
    }

    @Test
    fun idleIgnoresEverythingButATouch() {
        assertIgnores(Tick, FingerUp(0), BatsGone, BatsArrived, Reset)
        assertEquals(Idle, chooser.state)
    }

    @Test
    fun firstTouchStartsTheCountdown() {
        send(FingerDown(0))
        assertEquals(Countdown(setOf(0), 1_000L), chooser.state)
    }

    @Test
    fun laterTouchesJoinWithoutRestartingTheTimer() {
        send(FingerDown(0))
        now += 3_000
        send(FingerDown(1), FingerDown(1))
        assertEquals(Countdown(setOf(0, 1), 1_000L), chooser.state)
        assertIgnores(BatsGone, BatsArrived)
    }

    @Test
    fun choiceHappensOnlyWhenTheTimeIsUp() {
        send(FingerDown(0))
        advance(COUNTDOWN_MILLIS - 1)
        assertTrue(chooser.state is Countdown)
        advance(1)
        assertEquals(Chosen(0), chooser.state)
    }

    @Test
    fun liftedFingerIsNoLongerACandidate() {
        send(FingerDown(0), FingerDown(1), FingerUp(0))
        assertEquals(Countdown(setOf(1), 1_000L), chooser.state)
        advance(COUNTDOWN_MILLIS)
        assertEquals(Chosen(1), chooser.state)
    }

    @Test
    fun liftingEveryFingerCancelsAndTheNextTouchStartsAfresh() {
        send(FingerDown(0), FingerDown(1), FingerUp(0), FingerUp(1))
        assertEquals(Idle, chooser.state)
        now += 2_000
        send(FingerDown(2))
        assertEquals(Countdown(setOf(2), 3_000L), chooser.state)
    }

    @Test
    fun choiceComesFromTheRandomSource() {
        send(FingerDown(3), FingerDown(5), FingerDown(8))
        advance(COUNTDOWN_MILLIS)
        assertEquals(Chosen(listOf(3, 5, 8).random(Random(1))), chooser.state)
    }

    @Test
    fun everyFingerCanBeChosen() {
        val random = Random(42)
        val picks = List(300) {
            val game = Chooser(random) { now }
            (0..3).forEach { game.handle(FingerDown(it)) }
            now += COUNTDOWN_MILLIS
            (game.handle(Tick) as Chosen).finger
        }
        assertEquals(setOf(0, 1, 2, 3), picks.toSet())
    }

    @Test
    fun onlyLiftingTheChosenFingerStartsTheDeparture() {
        toChosen()
        assertIgnores(Tick, FingerDown(1), FingerUp(1), BatsGone, BatsArrived)
        send(FingerUp(7))
        assertEquals(Departing, chooser.state)
    }

    @Test
    fun departureLastsUntilTheBatsAreGone() {
        toDeparting()
        now += 60_000
        assertIgnores(Tick, FingerDown(0), FingerUp(0), BatsArrived)
        send(BatsGone)
        assertEquals(Waxing(now), chooser.state)
    }

    @Test
    fun waxingTakesAsLongAsTheCountdown() {
        toWaxing()
        assertIgnores(FingerDown(0), FingerUp(0), BatsGone, BatsArrived)
        advance(COUNTDOWN_MILLIS - 1)
        assertTrue(chooser.state is Waxing)
        advance(1)
        assertEquals(Returning, chooser.state)
    }

    @Test
    fun returningEndsIdleWhenTheBatsArrive() {
        toReturning()
        assertIgnores(Tick, FingerDown(0), FingerUp(0), BatsGone)
        send(BatsArrived)
        assertEquals(Idle, chooser.state)
    }

    @Test
    fun resetReturnsToIdleFromEveryState() {
        val routes = listOf<() -> Unit>(
            { send(FingerDown(0)) }, ::toChosen, ::toDeparting, ::toWaxing, ::toReturning,
        )
        routes.forEach { route ->
            route()
            send(Reset)
            assertEquals(Idle, chooser.state)
        }
    }
}
