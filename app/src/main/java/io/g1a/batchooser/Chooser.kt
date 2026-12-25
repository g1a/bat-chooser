package io.g1a.batchooser

import kotlin.random.Random

/** How long players have to join, while the moon wanes. */
const val JOIN_MILLIS = 5_000L

/** How long the moon takes to wax again, once the bats are gone. */
const val WAX_MILLIS = 2_000L

/** Where the game is. Fingers are identified by their pointer IDs. */
sealed interface ChooserState {
    /** Waiting for the first touch, under a full moon. */
    data object Idle : ChooserState

    /** The moon is waning. [fingers] are the candidates and are never empty. */
    data class Countdown(val fingers: Set<Int>, val startMillis: Long) : ChooserState

    /** [finger] goes first, and has not been lifted yet. */
    data class Chosen(val finger: Int) : ChooserState

    /** The bats are flying off the screen. */
    data object Departing : ChooserState

    /** The moon is filling up again. */
    data class Waxing(val startMillis: Long) : ChooserState

    /** The bats are flying back in. */
    data object Returning : ChooserState
}

sealed interface ChooserEvent {
    data class FingerDown(val finger: Int) : ChooserEvent

    /** Also sent for each finger of a cancelled gesture. */
    data class FingerUp(val finger: Int) : ChooserEvent

    /** Time has passed; sent once per frame. */
    data object Tick : ChooserEvent

    /** Every bat is fully off the screen. */
    data object BatsGone : ChooserEvent

    /** The bats are back and roaming. */
    data object BatsArrived : ChooserEvent

    /** The player left the app. */
    data object Reset : ChooserEvent
}

/**
 * The rules of the game. Events that mean nothing in the current state are
 * ignored, which is how touches are shut out while the game resets.
 *
 * @param clock the current time in milliseconds; it must never go backwards.
 */
class Chooser(private val random: Random, private val clock: () -> Long) {
    var state: ChooserState = ChooserState.Idle
        private set

    fun handle(event: ChooserEvent): ChooserState {
        state = next(state, event)
        return state
    }

    private fun next(state: ChooserState, event: ChooserEvent): ChooserState {
        if (event == ChooserEvent.Reset) return ChooserState.Idle
        return when (state) {
            ChooserState.Idle -> when (event) {
                is ChooserEvent.FingerDown ->
                    ChooserState.Countdown(setOf(event.finger), clock())
                else -> state
            }
            is ChooserState.Countdown -> when (event) {
                is ChooserEvent.FingerDown ->
                    state.copy(fingers = state.fingers + event.finger)
                is ChooserEvent.FingerUp -> {
                    val left = state.fingers - event.finger
                    if (left.isEmpty()) ChooserState.Idle else state.copy(fingers = left)
                }
                ChooserEvent.Tick ->
                    if (hasElapsed(state.startMillis, JOIN_MILLIS)) {
                        ChooserState.Chosen(state.fingers.random(random))
                    } else {
                        state
                    }
                else -> state
            }
            is ChooserState.Chosen ->
                if (event == ChooserEvent.FingerUp(state.finger)) {
                    ChooserState.Departing
                } else {
                    state
                }
            ChooserState.Departing ->
                if (event == ChooserEvent.BatsGone) ChooserState.Waxing(clock()) else state
            is ChooserState.Waxing ->
                if (event == ChooserEvent.Tick && hasElapsed(state.startMillis, WAX_MILLIS)) {
                    ChooserState.Returning
                } else {
                    state
                }
            ChooserState.Returning ->
                if (event == ChooserEvent.BatsArrived) ChooserState.Idle else state
        }
    }

    private fun hasElapsed(startMillis: Long, duration: Long) =
        clock() - startMillis >= duration
}
