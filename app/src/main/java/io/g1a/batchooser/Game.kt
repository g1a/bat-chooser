package io.g1a.batchooser

/** A position on the screen, in pixels. */
data class Point(val x: Float, val y: Float)

/** Turns pointer updates and frames into [Chooser] events. */
class Game(private val chooser: Chooser) {
    private val down = mutableMapOf<Int, Point>()

    /** Where each finger on the screen is now. */
    val touches: Map<Int, Point> get() = down.toMap()

    val state: ChooserState get() = chooser.state

    /**
     * Reports one pointer. [pressed] is false once it lifts, and also when its
     * gesture is cancelled.
     */
    fun pointer(finger: Int, position: Point, pressed: Boolean) {
        if (pressed) {
            val isNew = down.put(finger, position) == null
            if (isNew) send(ChooserEvent.FingerDown(finger))
        } else if (down.remove(finger) != null) {
            send(ChooserEvent.FingerUp(finger))
        }
    }

    /** Call once per frame. */
    fun tick() = send(ChooserEvent.Tick)

    private fun send(event: ChooserEvent) {
        chooser.handle(event)
        // There are no flying bats yet, so they leave and arrive at once.
        // Plan steps 1.10 and 1.11 replace this.
        when (chooser.state) {
            ChooserState.Departing -> chooser.handle(ChooserEvent.BatsGone)
            ChooserState.Returning -> chooser.handle(ChooserEvent.BatsArrived)
            else -> {}
        }
    }
}
