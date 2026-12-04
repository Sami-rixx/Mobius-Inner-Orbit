package com.mobiusmuse.innerorbit.rotation

import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/** Main-thread confined. One sleeping job, no polling/ticks/wake locks. Clock is monotonic. */
internal class RotationTimer(private val scope: CoroutineScope, private val now: () -> Long,
    private val rotate: suspend () -> Unit, private val onError: (Exception) -> Unit = {}) {
    data class Plan(val settings: RotationSettings, val candidateIds: List<String>, val collectionId: String?, val favouritesOnly: Boolean)
    private var plan: Plan? = null
    private var allowed = false
    private var closed = false
    private var firing = false
    private var remaining = 0L
    private var deadline = 0L
    private var sleeper: Job? = null
    val remainingMillis get() = if (sleeper != null) (deadline - now()).coerceAtLeast(0) else remaining
    val waiting get() = sleeper?.isActive == true

    fun update(next: Plan, mayRun: Boolean = true) {
        if (closed) return
        val changed = next != plan
        val savedRemaining = remainingMillis
        sleeper?.cancel(); sleeper = null
        plan = next
        remaining = if (changed) next.settings.intervalMillis else savedRemaining
        allowed = mayRun && next.settings.mode != RotationMode.MANUAL && next.candidateIds.size > 1
        arm()
    }
    fun reset() {
        if (closed) return
        sleeper?.cancel(); sleeper = null
        remaining = plan?.settings?.intervalMillis ?: 0
        arm()
    }
    private fun arm() {
        if (!allowed || closed || firing || sleeper != null) return
        val wait = remaining.coerceAtLeast(1)
        deadline = now() + wait
        sleeper = scope.launch {
            delay(wait)
            sleeper = null
            if (!allowed || closed) return@launch
            firing = true
            try { rotate()
            } catch (cancelled: CancellationException) { throw cancelled
            } catch (error: Exception) { onError(error)
            } finally {
                firing = false
                remaining = plan?.settings?.intervalMillis ?: 0
                arm()
            }
        }
    }
    fun close() { closed = true; allowed = false; sleeper?.cancel(); sleeper = null }
}
