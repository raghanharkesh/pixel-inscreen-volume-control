# Volume Control Quick Settings Tile

An Android app that adds a **Quick Settings Tile** — the same kind you see for Wi-Fi, Bluetooth, and Flashlight — that opens the native system volume panel with a single tap. Built as a proof of concept for controlling media volume without needing the physical volume buttons.

## What it does

Tap the "Volume" tile in Quick Settings → the system's native volume slider pops up, ready to adjust, without changing the current level itself.

## How it works

- **`VolumeTileService`** — a `TileService` that responds to tile taps. Rather than calling `AudioManager` directly (which newer Android versions silently block from background services — see below), it launches a transparent helper activity.
- **`TransparentVolumeActivity`** — a practically invisible, no-history activity whose only job is to become briefly visible and make the actual `AudioManager.adjustStreamVolume()` call, then close itself immediately.
- **`MainActivity`** — a placeholder screen. Android requires at least one launchable activity for the app to install and for the tile to be discoverable under Quick Settings → Edit → Available tiles; this screen doesn't do anything else.

## A note on Android 17

Android 17 (Beta) introduced **[background audio hardening](https://developer.android.com/about/versions/17/changes/bg-audio)**: volume-changing `AudioManager` calls are now silently ignored unless made from a visible Activity or a proper foreground service. A `TileService` alone doesn't qualify. This is why the tile routes its action through a short-lived transparent Activity, launched via `startActivityAndCollapse(PendingIntent)` — the officially supported way for a tile to open something in response to a tap, which is also exempt from Android's separate Background Activity Launch restrictions.

## Setup

1. Clone the repo and open it in Android Studio.
2. Sync Gradle, then run on a device or emulator (min SDK 24).
3. Pull down Quick Settings → tap the pencil/Edit icon → drag the **Volume** tile into your active tiles → tap Done.
4. Tap the tile to open the volume panel.

## Does the app need to stay running?

No. `TileService` is managed by the Android system — it wakes automatically when the Quick Settings panel opens or the tile is tapped, and goes dormant otherwise. No background process to babysit.

## Problems faced & how they were solved

Building this surfaced a few non-obvious real-device issues, worth documenting since they're easy to hit again:

**1. Worked on the emulator, did nothing on a real Pixel**
The tile's `onClick()` ran without any error (confirmed via `Log.d`), but tapping it produced zero visible effect on the physical device.

**2. Root cause: Android 17 "Background audio hardening"**
Diagnosed via `adb shell dumpsys audio`, which showed:
```
AudioHardening volume control for api 103 ignored for com.example.volumepoc ... level: partial
```
Android 17 (Beta) — which the test Pixel was running — silently ignores `AudioManager` volume calls unless they come from a visible Activity or a proper foreground service. A `TileService` alone doesn't count, so the call was being dropped with no exception and no error message.
[Reference](https://developer.android.com/about/versions/17/changes/bg-audio)

**3. First fix attempt blocked by a second, separate restriction**
The natural fix — launch a transparent Activity from the tile to make the app "visible," then call `AudioManager` from there — hit a second wall: Android's **Background Activity Launch (BAL)** protection blocked a plain `startActivity()` call from a `TileService`, logged as:
```
ActivityTaskManager: E  Background activity launch blocked!
```

**4. Final fix: `startActivityAndCollapse(PendingIntent)`**
`TileService` exposes this method specifically for launching an activity in response to a tap, and it's exempted from the BAL block (unlike plain `startActivity()`). Combined with a short-lived, translucent `TransparentVolumeActivity` that makes the actual `AudioManager.adjustStreamVolume()` call once truly visible (in `onResume()`, with a short delay to ensure the system had registered the app as foreground), this reliably opens the volume panel on both the emulator and the real device.

**5. Smaller issues along the way**
- `collapsePanels()` was unresolved at compile time — caused by `compileSdk` in `build.gradle` not matching the API level the method requires; resolved by bumping `compileSdk`.
- The tile's UI (icon-only vs icon+label) is fully system-controlled based on tile position in Quick Settings — not something the app configures directly.

## More detail

See `BUILD_NOTES.md` for the full build/debugging log, including the app icon setup and version numbering notes.

## License

Personal proof-of-concept project — no license restrictions, use freely.
