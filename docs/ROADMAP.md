# Snowy Launcher roadmap

## 1. Upstream base and licensing
- Pin a reviewed MocLG/horizon-android commit.
- Preserve LGPL-3.0-or-later, legacy MIT, and dependency notices.
- Keep Minecraft proprietary files and user credentials out of the repository.

## 2. Snowy identity and home screen
- Set the Snowy Launcher application ID and display name.
- Integrate the supplied snowman icon.
- Replace direct-to-game launch with a Snowy home activity.
- Add the supplied winter video as a muted, looping background.
- Add Settings, Account, and Skin controls at the top-right.
- Add Play, version selection, and version editing at the lower-left.
- Keep Play connected to the Horizon game activity.

## 3. Account, skin, and version integration
- Render the signed-in Minecraft profile skin on a player preview.
- Support safe skin import and selection.
- Connect Microsoft/Minecraft sign-in.
- Connect version selection and editing to a real installation backend.
- Do not present placeholder controls as working features.

## 4. Device testing
- Build Android ARM64 with Vulkan.
- Test supported Android versions and real devices.
- Check stability, thermals, memory use, touch input, and gamepad support.

## 5. Release
- Keep CI builds reproducible and pinned.
- Publish release APKs only after signing and device verification.
- Never commit signing keys, passwords, or account tokens.

## Architecture finding

The current Android entry point is `.HorizonActivity`, an Android `NativeActivity` that hosts the game directly. The Android build script compiles `horizon-client` and the Java runtime helper; it does not compile the separate desktop `launcher` crate. The desktop crate has account, wardrobe, and version-management screens, but those are not currently included in the Android APK.

A real Snowy home screen therefore needs an Android entry activity and explicit integration with game, account, skin, and version services. Changing labels or adding decorative buttons alone would not implement those features. See [SNOWY_UI_PLAN.md](SNOWY_UI_PLAN.md) for the detailed design.
