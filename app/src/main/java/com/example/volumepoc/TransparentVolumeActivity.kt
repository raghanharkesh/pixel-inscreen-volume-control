package com.example.volumepoc

import android.app.Activity
import android.media.AudioManager
import android.os.Bundle
import android.util.Log

/**
 * Android 17 (Beta) introduced "Background audio hardening": volume-changing
 * AudioManager calls are now silently ignored unless the app has a visible
 * Activity or a proper foreground service at the moment of the call. A
 * TileService alone does NOT count as visible, so calling AudioManager
 * directly from VolumeTileService gets silently dropped on Android 17+
 * (confirmed via `adb dumpsys audio` showing "AudioHardening ... ignored").
 *
 * Fix: launch this practically-invisible Activity from the tile. The instant
 * it's created it counts as "visible", so the AudioManager call goes through,
 * then it immediately finishes itself — the user never sees more than a
 * flicker, if that.
 *
 * Reference: https://developer.android.com/about/versions/17/changes/bg-audio
 */
class TransparentVolumeActivity : Activity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val audioManager = getSystemService(AUDIO_SERVICE) as AudioManager
        Log.d("VolumeTile", "TransparentVolumeActivity visible - calling adjustStreamVolume")

        audioManager.adjustStreamVolume(
            AudioManager.STREAM_MUSIC,
            AudioManager.ADJUST_SAME, // opens the panel without changing the level
            AudioManager.FLAG_SHOW_UI
        )

        finish()
        overridePendingTransition(0, 0) // no fade/slide animation
    }
}