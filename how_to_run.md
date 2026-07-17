# How to Run This Project (After Cloning)

Follow these steps in order. Written for someone who has never opened this project before.

## 1. Prerequisites

- **Android Studio** — download from [developer.android.com/studio](https://developer.android.com/studio) if you don't have it. Any recent stable version works.
- **JDK** — Android Studio bundles its own JDK automatically, so you don't need to install one separately in most cases.
- An **Android device** (with USB debugging enabled) or an **emulator** set up through Android Studio. Minimum Android version: **API 24 (Android 7.0)**.

## 2. Clone the repo

```
git clone <your-repo-url>
```

Or in Android Studio directly: **File → New → Project from Version Control** → paste the repo URL → Clone.

## 3. Open the project

If you cloned via command line: open Android Studio → **File → Open** → select the cloned folder (the one containing `build.gradle`, `settings.gradle`, `app/`, etc.) → Open.

## 4. Let Gradle sync

Android Studio will automatically start a Gradle sync — you'll see a progress bar at the bottom of the window. **Wait for this to finish** before doing anything else; it downloads the correct Gradle version and dependencies. First sync can take a few minutes depending on connection speed.

If it doesn't start automatically: **File → Sync Project with Gradle Files**.

If sync fails asking for a missing SDK platform: open the **Build** or **Sync** tab at the bottom for the exact error, then go to **Tools → SDK Manager** and install whatever API level it's asking for (check the SDK Platforms tab).

## 5. Connect a device or start an emulator

**Real device:**
- On the phone: Settings → About phone → tap "Build number" 7 times → enables Developer Options.
- Settings → System → Developer options → enable **USB debugging**.
- Plug in via USB, tap "Allow" on the phone when prompted.

**Emulator instead:**
- **Tools → Device Manager → Create Device** → pick any phone profile → choose a system image (API 24+, ideally with Google Play) → Finish → click ▶ to launch it.

## 6. Run the app

Select your device/emulator from the dropdown in the toolbar, then click the green **Run ▶** button (or Shift+F10). The app will build, install, and launch.

## 7. Add the Quick Settings tile

This is a one-time manual step — the app cannot add itself to Quick Settings automatically (this is how Android's `TileService` system works for every app, not specific to this project):

1. On the device/emulator, pull down the notification shade twice (or swipe down with two fingers) to open **Quick Settings**.
2. Tap the **pencil/Edit** icon.
3. Find **"Volume"** under Available Tiles / From installed apps.
4. Drag it up into your active tiles.
5. Tap **Done**.

## 8. Test it

Play some audio (music, video, anything), then tap the **Volume** tile in Quick Settings — the system's native volume panel should pop up.

## Troubleshooting

- **Tile doesn't appear at all in Edit screen** → make sure the app installed successfully (check it's listed under phone Settings → Apps). Try uninstalling and reinstalling.
- **Tile appears but tapping does nothing, especially on Android 17+** → this project already works around a known Android 17 Beta restriction (see main `README.md` → "Problems faced" section, and `BUILD_NOTES.md` for the full debug log). If you hit something new, capturing `adb logcat` while tapping the tile, filtered for `VolumeTile`, is the fastest way to see what's happening.
- **Build fails on `compileDebugKotlin`** → check `app/build.gradle` for the `compileSdk` value; make sure it's high enough (35+) for the Android APIs this project uses, and that the matching SDK Platform is installed via Tools → SDK Manager.
