package com.example.volumepoc

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity

/**
 * This screen does nothing functional — the app has no notification and
 * no background logic. It only exists because Android requires at least
 * one launchable Activity for the app to install/appear properly and for
 * the Quick Settings Tile to be discoverable under "Available tiles".
 * All the real work happens in VolumeTileService.
 */
class MainActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)
    }
}