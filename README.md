# TURBO Launcher

TURBO Launcher is an Android launcher with its own orange-and-navy identity and a custom native home screen for Minecraft: Java Edition.

## Current launcher interface
- User-facing app name and icon use TURBO branding.
- The supplied winter video plays silently in a continuous loop behind the interface.
- Transparent glass-style panels and adjustable interface scale / panel opacity.
- Animated OpenGL ES 3D Minecraft-style player preview on the right.
- Import a standard 64x64 PNG skin to update the 3D preview.
- Offline Guest profile is available without sign-in.
- PLAY opens the bundled Android game runtime.

## Target platform
- Android 10 or newer
- ARM64 device
- Vulkan-capable graphics hardware
- A legitimately owned copy of Minecraft: Java Edition

Having 8 GB of RAM alone does not guarantee compatibility or high FPS. GPU, Vulkan driver, CPU, thermal limits, and game settings matter.

## Automated Android build
Every push to `main` starts the GitHub Actions workflow in `.github/workflows/android.yml`. It builds the APK and uploads it with the required third-party license notices as a 14-day workflow artifact. The workflow can also be started manually from the Actions tab.

## Not yet implemented
- Ely.by authentication.
- Applying the imported PNG skin to the in-game player profile. The PNG currently updates the 3D launcher preview.
- Minecraft version installation / selection.
- Device testing and performance verification.

## Legal and third-party notices
TURBO Launcher does not include Minecraft game files, Microsoft accounts, or paid game assets. Users must provide their own legitimate Minecraft: Java Edition entitlement.

TURBO Launcher is not an official Minecraft, Mojang, or Microsoft product. Minecraft is a trademark of Mojang Synergies AB.

The game runtime is based on third-party Horizon Android components and includes components distributed under their respective open-source licenses. Required notices and license obligations are preserved in [THIRD_PARTY_NOTICES.md](THIRD_PARTY_NOTICES.md). Their technical identifiers remain where needed by the runtime; the user-facing launcher identity is TURBO.
