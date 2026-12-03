package com.mobiusmuse.innerorbit

import android.app.Activity
import android.os.Bundle
import android.widget.TextView

/** M0 build-validation shell; not the M1 island experience. */
class MainActivity : Activity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(TextView(this).apply {
            text = getString(R.string.scaffold_message)
            textSize = 18f
            val padding = (24 * resources.displayMetrics.density).toInt()
            setPadding(padding, padding, padding, padding)
        })
    }
}
