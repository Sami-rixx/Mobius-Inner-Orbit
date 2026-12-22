package com.mobiusmuse.innerorbit.overlay

/** Process-local service truth, not persisted intent. All access is on the main thread. */
object OverlayRuntime {
    enum class Phase { OFF, STARTING, ON }

    var phase = Phase.OFF
        private set
    var error: String? = null
        private set
    internal var presentationState = IslandPresentation.State.COLLAPSED
        private set
    internal val rotationBlocked get() = phase != Phase.ON || presentationState != IslandPresentation.State.COLLAPSED
    internal var collapseForNavigation: (() -> Unit)? = null

    internal fun publishPresentation(state: IslandPresentation.State) {
        presentationState = state
    }

    private val listeners = mutableSetOf<() -> Unit>()

    fun observe(listener: () -> Unit) { listeners.add(listener) }
    fun removeObserver(listener: () -> Unit) { listeners.remove(listener) }

    fun publish(phase: Phase, error: String? = null) {
        this.phase = phase
        this.error = error
        if (phase == Phase.OFF) presentationState = IslandPresentation.State.COLLAPSED
        listeners.toList().forEach { it() }
    }
}
