# TURBO Launcher release status

## Verified repository changes
- Android app label and application ID are branded as TURBO Launcher.
- The supplied TURBO logo is installed as the Android launcher icon by the overlay.
- The home screen branding uses the TURBO logo and orange/navy visual identity.
- GitHub Actions names the exported APK `TURBO-Launcher-Android-ARM64.apk`.

## Not yet verified
- The latest commit's Android build has not yet been confirmed successful.
- The current video and poster assets still need to be added separately; the supplied image in this change is the launcher icon.
- Guest/offline and Ely.by authentication remain UI-only until native Horizon authentication integration is implemented.
- PNG skin selection currently previews the texture in the launcher only; in-game skin application is not implemented.
- Minecraft version discovery/installation and device testing remain outstanding.

Do not announce a public release until CI succeeds, installation and gameplay are tested, and account, skin, and version features are verified end to end.


## Third-party feature additions reviewed and integrated

- Added a native TURBO clothing editor activity adapted from the supplied archive.
- The editor imports a standard 64x64 PNG skin, offers six free cosmetic overlays, and exports an edited PNG to Downloads/TURBO.
- Added a Clothing Store entry point in the TURBO home screen and registered the activity through the Android overlay script.
- The editor exports a file only. It does not silently change an online Minecraft profile or claim to apply a skin in-game.

## Deferred from the supplied archive

- Screen/game recording is not integrated yet. Its Kotlin implementation depends on Hyper Launcher-specific classes (SurfaceRecorderHook, HyperUtils, LauncherPreferences, resource IDs, and recording state) that are not part of the Horizon Android runtime. Copying it directly would break compilation. Its audio capture path also requests microphone permission even though it captures app playback; it needs a clean, independently tested integration.
- The supplied background image is reviewed but has not yet been added as a packaged asset.
- The supplied Hyper Launcher manifest and application class are not copied; they belong to a different app architecture and package namespace.
