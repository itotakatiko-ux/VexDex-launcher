# TURBO Launcher release status

## Native TURBO home screen
- The app opens into the TURBO-branded native Android home screen.
- The launcher UI uses TURBO branding and does not display the upstream runtime's name or logo.
- The supplied TURBO rocket image is used as the Android app icon.
- The supplied winter MP4 is copied into the app and played silently in a loop behind the controls.
- Profile, skin, settings, PLAY, and version controls are present.
- Guest/offline selection is saved locally. Ely.by sign-in is not integrated.
- The skin editor imports and exports PNG files; applying the selected skin to the running Minecraft profile is not implemented.

## Still missing or not verified
- Steve is not yet a 3D model.
- Minecraft version installation and selection are not implemented.
- Ely.by authentication and in-game skin application are not implemented.
- No physical-device screenshot or gameplay test has been completed.
- The latest CI build must pass before an APK can be offered as a test build.

## Upstream and licensing
The game runtime uses third-party Horizon Android components. Their technical identifiers and required license/attribution notices are retained where necessary, but the user-facing launcher identity is TURBO. Do not remove required third-party notices.
