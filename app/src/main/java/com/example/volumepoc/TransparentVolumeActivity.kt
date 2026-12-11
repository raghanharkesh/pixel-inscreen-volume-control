package com.example.volumepoc

import android.app.Activity
import android.media.AudioManager
import android.os.Build
import android.os.Bundle
import android.util.Log

/** Requests the system volume popup once this window is visible and focused. */
class TransparentVolumeActivity : Activity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
            overrideActivityTransition(OVERRIDE_TRANSITION_OPEN, 0, 0)
            overrideActivityTransition(OVERRIDE_TRANSITION_CLOSE, 0, 0)
        }
    }

    override fun onWindowFocusChanged(hasFocus: Boolean) {
        super.onWindowFocusChanged(hasFocus)
        // Focus arrives after the window becomes visible, so no extra frame is needed.
        if (hasFocus && !isFinishing && !isDestroyed) {
            showVolumePopup()
        }
    }

    @Suppress("DEPRECATION")
    private fun showVolumePopup() {
        val audioManager = getSystemService(AudioManager::class.java)
        Log.d("VolumeTile", "Requesting the system volume popup from the focused window")
        audioManager.adjustVolume(AudioManager.ADJUST_SAME, AudioManager.FLAG_SHOW_UI)
        finish()
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
            overridePendingTransition(0, 0)
        }
    }
}
