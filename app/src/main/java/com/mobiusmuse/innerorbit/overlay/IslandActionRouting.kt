package com.mobiusmuse.innerorbit.overlay

/** Release policy shared by pointer dispatch and JVM tests; drag/swipe always win over controls. */
internal object IslandActionRouting {
    enum class Control { NONE, COLLAPSE, WORKSHOP, PREVIOUS, NEXT }
    enum class Action { NONE, EXPAND, COLLAPSE, WORKSHOP, DRAG, PREVIOUS, NEXT }
    fun resolve(release: IslandGesture.Release, expanded: Boolean, control: Control = Control.NONE): Action = when (release) {
        IslandGesture.Release.DRAG -> Action.DRAG
        IslandGesture.Release.SWIPE_DOWN -> if (expanded) Action.COLLAPSE else Action.NONE
        IslandGesture.Release.TAP -> if (expanded) Action.NONE else Action.EXPAND
        IslandGesture.Release.LONG_PRESS -> if (expanded) Action.NONE else Action.WORKSHOP
        IslandGesture.Release.COLLAPSE_CONTROL -> if (!expanded) Action.NONE else when (control) {
            Control.COLLAPSE -> Action.COLLAPSE
            Control.WORKSHOP -> Action.WORKSHOP
            Control.PREVIOUS -> Action.PREVIOUS
            Control.NEXT -> Action.NEXT
            Control.NONE -> Action.NONE
        }
        IslandGesture.Release.NONE -> Action.NONE
    }
}
