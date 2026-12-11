package com.example.volumepoc

import android.annotation.SuppressLint
import android.app.PendingIntent
import android.content.Intent
import android.graphics.drawable.Icon
import android.media.AudioManager
import android.os.Build
import android.service.quicksettings.Tile
import android.service.quicksettings.TileService
import android.util.Log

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
        // A click can still reach the service before SystemUI receives the updated tile.
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
            startActivityAndCollapse(volumePanelPendingIntent())
        } else {
            openLegacyVolumePopup()
        }
    }

    // The PendingIntent overload is unavailable on API 24–33.
    @SuppressLint("StartActivityAndCollapseDeprecated")
    @Suppress("DEPRECATION")
    private fun openLegacyVolumePopup() {
        startActivityAndCollapse(volumePopupIntent())
    }

    private fun volumePopupIntent() = Intent(this, TransparentVolumeActivity::class.java)
        .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_NO_ANIMATION)

    private fun volumePanelPendingIntent(): PendingIntent = PendingIntent.getActivity(
        this,
        0,
        volumePopupIntent(),
        PendingIntent.FLAG_IMMUTABLE
    )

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
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
            tile.setActivityLaunchForClick(volumePanelPendingIntent())
        }
        tile.updateTile()
    }
}
