package com.example.volumepoc

import android.app.Activity
import android.media.AudioManager
import android.os.Bundle

/**
 * A transparent activity that acts as a foreground context to bypass
 * "Background audio hardening" restrictions on modern Android versions.
 */
class VolumeActivity : Activity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        val audioManager = getSystemService(AUDIO_SERVICE) as AudioManager
        
        // Trigger the system volume panel
        audioManager.adjustStreamVolume(
            AudioManager.STREAM_MUSIC,
            AudioManager.ADJUST_SAME,
            AudioManager.FLAG_SHOW_UI
        )
        
        // Close immediately
        finish()
    }
}
