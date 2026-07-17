package com.example.volumepoc

import android.app.PendingIntent
import android.content.Intent
import android.graphics.drawable.Icon
import android.media.AudioManager
import android.service.quicksettings.Tile
import android.service.quicksettings.TileService
import android.util.Log

/**
 * Quick Settings Tile that opens the native system volume panel without
 * changing the level. The actual AudioManager call happens inside
 * TransparentVolumeActivity, launched via startActivityAndCollapse(PendingIntent) —
 * NOT plain startActivity(). A plain startActivity() call from a TileService
 * gets blocked by Android's Background Activity Launch (BAL) restrictions
 * (confirmed via "Background activity launch blocked!" in logcat).
 * startActivityAndCollapse(PendingIntent) is the officially sanctioned way
 * for a tile to launch an activity in response to a tap, and is exempted
 * from that block.
 */
class VolumeTileService : TileService() {

    private val audioManager: AudioManager by lazy {
        getSystemService(AUDIO_SERVICE) as AudioManager
    }

    override fun onStartListening() {
        super.onStartListening()
        Log.d("VolumeTile", "onStartListening called - tile is bound")
        refreshTile()
    }

    override fun onClick() {
        super.onClick()
        Log.d("VolumeTile", "onClick fired - launching TransparentVolumeActivity via PendingIntent")

        val intent = Intent(this, TransparentVolumeActivity::class.java).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        val pendingIntent = PendingIntent.getActivity(
            this,
            0,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        startActivityAndCollapse(pendingIntent)

        refreshTile()
    }

    private fun refreshTile() {
        val tile = qsTile ?: return
        val current = audioManager.getStreamVolume(AudioManager.STREAM_MUSIC)

        tile.state = if (current == 0) Tile.STATE_INACTIVE else Tile.STATE_ACTIVE
        tile.label = "Volume"
        tile.icon = Icon.createWithResource(
            this,
            if (current == 0) android.R.drawable.ic_lock_silent_mode
            else android.R.drawable.ic_lock_silent_mode_off
        )
        tile.updateTile()
    }
}