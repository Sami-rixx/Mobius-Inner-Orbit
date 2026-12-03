package com.mobiusmuse.innerorbit.overlay

/** Pure single-pointer classifier. Raw screen coordinates avoid feedback as the window moves. */
internal class IslandGesture(
    private val touchSlop: Float,
    private val longPressMillis: Long,
    private val swipeDistance: Float = touchSlop * 3,
) {
    enum class State { IDLE, PRESSED, LONG_PRESS_PENDING, DRAGGING, SWIPING_DOWN }
    enum class Release { TAP, COLLAPSE_CONTROL, SWIPE_DOWN, LONG_PRESS, DRAG, NONE }
    data class Delta(val x: Float, val y: Float)

    var state = State.IDLE
        private set
    private var downX = 0f
    private var downY = 0f
    private var downTime = 0L
    private var expandedAtDown = false
    private var collapseAtDown = false

    init {
        require(touchSlop.isFinite() && touchSlop >= 0f)
        require(longPressMillis > 0)
        require(swipeDistance.isFinite() && swipeDistance >= touchSlop)
    }

    fun down(x: Float, y: Float, time: Long, expanded: Boolean = false, collapseControl: Boolean = false) {
        cancel()
        if (!x.isFinite() || !y.isFinite()) return
        downX = x
        downY = y
        downTime = time
        expandedAtDown = expanded
        collapseAtDown = expanded && collapseControl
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
        if ((state == State.PRESSED || state == State.LONG_PRESS_PENDING) &&
            dx.toDouble() * dx + dy.toDouble() * dy > touchSlop.toDouble() * touchSlop
        ) {
            state = if (expandedAtDown && isDownward(dx, dy)) State.SWIPING_DOWN else State.DRAGGING
        }
        return if (state == State.DRAGGING) Delta(dx, dy) else null
    }

    fun up(x: Float, y: Float, time: Long, collapseControl: Boolean = false): Release {
        if (state == State.IDLE) return Release.NONE
        if (!x.isFinite() || !y.isFinite()) { cancel(); return Release.NONE }
        move(x, y) // Include final movement if Android delivers no last MOVE.
        val result = when {
            state == State.DRAGGING -> Release.DRAG
            state == State.SWIPING_DOWN -> if (y - downY >= swipeDistance && isDownward(x - downX, y - downY))
                Release.SWIPE_DOWN else Release.NONE
            time - downTime >= longPressMillis -> Release.LONG_PRESS
            collapseAtDown && collapseControl -> Release.COLLAPSE_CONTROL
            else -> Release.TAP
        }
        cancel()
        return result
    }

    private fun isDownward(dx: Float, dy: Float) = dy > kotlin.math.abs(dx) * 1.25f

    fun cancel(): Boolean {
        val wasDragging = state == State.DRAGGING
        state = State.IDLE
        expandedAtDown = false
        collapseAtDown = false
        return wasDragging
    }
}
