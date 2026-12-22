package com.mobiusmuse.innerorbit.overlay

/** Transient UI truth only. Never persisted and never an automatic content-rotation scheduler. */
internal class IslandPresentation {
    enum class State { COLLAPSED, EXPANDING, EXPANDED, COLLAPSING }
    var state = State.COLLAPSED
        private set
    val isTransitioning get() = state == State.EXPANDING || state == State.COLLAPSING
    val isExpanded get() = state == State.EXPANDED
    // Future rotation must consult this gate as well as dragging/screen/service state.
    val blocksRotation get() = state != State.COLLAPSED

    fun begin(expand: Boolean): Boolean {
        if (expand && (state == State.EXPANDED || state == State.EXPANDING) ||
            !expand && (state == State.COLLAPSED || state == State.COLLAPSING)) return false
        state = if (expand) State.EXPANDING else State.COLLAPSING
        return true
    }

    fun finish(expand: Boolean) {
        state = if (expand) State.EXPANDED else State.COLLAPSED
    }

    fun reset() { state = State.COLLAPSED }
}
