package com.mobiusmuse.innerorbit.lifecycle

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.mobiusmuse.innerorbit.OrbitApplication

/** Normal unlocked boot only, not a direct-boot service or a force-stop bypass. */
class BootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action != Intent.ACTION_BOOT_COMPLETED) return
        val pending = goAsync()
        (context.applicationContext as OrbitApplication).overlays.boot { pending.finish() }
    }
}
