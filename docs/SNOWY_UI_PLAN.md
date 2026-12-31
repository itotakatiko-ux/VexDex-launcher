# Snowy Launcher implementation roadmap

This roadmap tracks the work required to turn the Horizon Android runtime into Snowy Launcher.

## Phase 1: upstream base and licensing

- Pin a reviewed commit of MocLG/horizon-android.
- Preserve upstream copyright, LGPL-3.0-or-later terms, legacy MIT notices, and dependency notices.
- Record the exact upstream revision in this repository.
- Keep Minecraft proprietary files and user credentials out of the repository.

## Phase 2: Snowy identity and Android home screen

- Set the Snowy Launcher application ID and display name.
- Integrate the supplied snowman icon.
- Replace the direct-to-game launch flow with a Snowy home activity.
- Add the supplied winter video as a muted, looping background.
- Add the requested top-right Settings, Account, and Skin controls.
- Add the lower-left Play control, version selector, and version editor.
- Preserve a direct route from Play into the Horizon game activity.

## Phase 3: player and account integration

- Add a player preview that renders the signed-in Minecraft profile skin.
- Support importing or selecting a skin, with validation and safe local storage.
- Connect account controls to a supported Microsoft/Minecraft sign-in flow.
- Connect version selection and editing to a real installation/version backend.
- Do not show placeholder controls as working features.

## Phase 4: Android integration and performance

- Build for Android ARM64 with Vulkan.
- Verify on supported Android versions and actual devices.
- Test stability, thermals, memory use, touch input, and gamepad support.
- Add performance presets only where the runtime exposes reliable settings.

## Phase 5: automated builds and release

- Keep GitHub Actions builds reproducible and pinned to the reviewed upstream source.
- Produce debug artifacts for testing.
- Publish release APKs only after reproducible build and signing configuration is established.
- Never commit signing keys, passwords, Microsoft tokens, or other secrets.

## Architecture finding

The pinned Android source currently launches `.HorizonActivity` directly. It is an Android `NativeActivity` hosting the game, not a home-screen launcher. The Android build script compiles `horizon-client` and the Java runtime helper; it does not compile the separate desktop `launcher` crate. That desktop crate contains account, wardrobe, and version-management code, but those screens are not currently part of the Android APK.

A real Snowy home screen therefore needs an Android entry activity plus explicit integration with the game runtime and account/version services. Merely changing labels or adding decorative buttons would not implement the requested features.
