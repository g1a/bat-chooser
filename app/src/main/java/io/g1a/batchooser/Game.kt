package io.g1a.batchooser

/** A position on the screen, in pixels. */
data class Point(val x: Float, val y: Float)

/** Turns pointer updates and frames into [Chooser] events. */
class Game(private val chooser: Chooser, private val flock: Flock) {
    private val down = mutableMapOf<Int, Point>()

    /** Fingers that are working a control, not playing. */
    private val ignored = mutableSetOf<Int>()

    /** Where each finger on the screen is now. */
    val touches: Map<Int, Point> get() = down.toMap()

    val state: ChooserState get() = chooser.state

    val bats: List<Bat>
        get() = if (state is ChooserState.Waxing) emptyList() else flock.bats

    /**
     * The fingers still in the running, or just the chosen one. These are the
     * ones to mark, and they draw the bats.
     */
    val candidates: Map<Int, Point>
        get() = when (val now = state) {
            is ChooserState.Countdown -> down.filterKeys { it in now.fingers }
            is ChooserState.Chosen -> down.filterKeys { it == now.finger }
            else -> emptyMap()
        }

    fun resize(width: Float, height: Float) = flock.resize(width, height)

    /**
     * Reports one pointer. [pressed] is false once it lifts, and also when its
     * gesture is cancelled. [claimed] is true when something else, such as a
     * button, took the touch; a finger that lands that way never plays.
     */
    fun pointer(finger: Int, position: Point, pressed: Boolean, claimed: Boolean = false) {
        if (!pressed && ignored.remove(finger)) return
        if (finger in ignored) return
        if (claimed && finger !in down) {
            if (pressed) ignored.add(finger)
            return
        }
        if (pressed) {
            val isNew = down.put(finger, position) == null
            if (isNew) send(ChooserEvent.FingerDown(finger))
        } else if (down.remove(finger) != null) {
            send(ChooserEvent.FingerUp(finger))
        }
    }

    /** Goes back to the initial state, for when the player leaves the app. */
    fun reset() {
        down.clear()
        ignored.clear()
        send(ChooserEvent.Reset)
        flock.reset()
    }

    /** Call once per frame, with the time since the last one. */
    fun tick(seconds: Float = 0f) {
        send(ChooserEvent.Tick)
        when (state) {
            ChooserState.Departing -> {
                flock.depart(seconds)
                if (flock.allGone) send(ChooserEvent.BatsGone)
            }
            // The sky is empty until the moon is full.
            is ChooserState.Waxing -> {}
            ChooserState.Returning -> {
                flock.arrive(seconds)
                if (flock.allArrived) send(ChooserEvent.BatsArrived)
            }
            else -> flock.update(seconds, candidates, swarm = state is ChooserState.Chosen)
        }
    }

    private fun send(event: ChooserEvent) {
        chooser.handle(event)
        // With no screen there are no bats to wait for.
        if (flock.bats.isEmpty()) {
            if (chooser.state == ChooserState.Departing) {
                chooser.handle(ChooserEvent.BatsGone)
            } else if (chooser.state == ChooserState.Returning) {
                chooser.handle(ChooserEvent.BatsArrived)
            }
        }
    }
}
