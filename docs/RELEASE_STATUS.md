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
