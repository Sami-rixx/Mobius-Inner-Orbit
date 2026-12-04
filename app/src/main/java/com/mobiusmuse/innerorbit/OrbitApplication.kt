package com.mobiusmuse.innerorbit

import android.app.Application
import android.util.Log
import com.mobiusmuse.innerorbit.content.ContentGraph
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

class OrbitApplication : Application() {
    internal val content by lazy { ContentGraph(this) }
    internal val overlays by lazy { com.mobiusmuse.innerorbit.lifecycle.OverlayCommands(this, content.settings) }
    private val contentScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    override fun onCreate() {
        super.onCreate()
        contentScope.launch {
            try {
                content.settings.initialize()
                content.affirmations.initialize()
                Log.i("InnerOrbit", "Local content initialized")
            } catch (cancelled: CancellationException) { throw cancelled
            } catch (error: Exception) {
                // Keep the control/permission screen usable; service attachment can report a safe failure.
                Log.e("InnerOrbit", "Local content initialization failed; existing data retained", error)
            }
        }
    }
}
