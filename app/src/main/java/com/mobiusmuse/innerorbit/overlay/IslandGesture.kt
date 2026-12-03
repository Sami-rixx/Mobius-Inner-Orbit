package com.mobiusmuse.innerorbit.overlay

/** Pure single-pointer classifier. Raw screen coordinates avoid feedback as the window moves. */
internal class IslandGesture(private val touchSlop: Float, private val longPressMillis: Long) {
    enum class State { IDLE, PRESSED, LONG_PRESS_PENDING, DRAGGING }
    enum class Release { TAP, LONG_PRESS, DRAG, NONE }
    data class Delta(val x: Float, val y: Float)

    var state = State.IDLE
        private set
    private var downX = 0f
    private var downY = 0f
    private var downTime = 0L

    init {
        require(touchSlop.isFinite() && touchSlop >= 0f)
        require(longPressMillis > 0)
    }

    fun down(x: Float, y: Float, time: Long) {
        cancel()
        if (!x.isFinite() || !y.isFinite()) return
        downX = x
        downY = y
        downTime = time
        state = State.PRESSED
    }

    /** The View arms this once after Android's tap timeout; there is no repeating timer. */
    fun awaitLongPress() {
        if (state == State.PRESSED) state = State.LONG_PRESS_PENDING
    }

    fun move(x: Float, y: Float): Delta? {
        if (state == State.IDLE || !x.isFinite() || !y.isFinite()) return null
        val dx = x - downX
        val dy = y - downY
        if (!dx.isFinite() || !dy.isFinite()) return null
        if (state != State.DRAGGING &&
            dx.toDouble() * dx + dy.toDouble() * dy > touchSlop.toDouble() * touchSlop
        ) state = State.DRAGGING
        return if (state == State.DRAGGING) Delta(dx, dy) else null
    }

    fun up(x: Float, y: Float, time: Long): Release {
        if (state == State.IDLE) return Release.NONE
        if (!x.isFinite() || !y.isFinite()) { cancel(); return Release.NONE }
        move(x, y) // Include final movement if Android delivers no last MOVE.
        val result = when {
            state == State.DRAGGING -> Release.DRAG
            time - downTime >= longPressMillis -> Release.LONG_PRESS
            else -> Release.TAP
        }
        cancel()
        return result
    }

    fun cancel(): Boolean {
        val wasDragging = state == State.DRAGGING
        state = State.IDLE
        return wasDragging
    }
}
