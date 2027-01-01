# TURBO Launcher

TURBO Launcher is an Android launcher with its own orange-and-navy identity and a custom native home screen for Minecraft: Java Edition.

## Project status

The Android build workflow applies the TURBO app identity, packages the supplied logo and winter background video, and builds an ARM64 APK. A successful CI run is required before calling the APK ready to test.

## App identity

- Display name: TURBO Launcher
- Android application ID: `com.turbo.launcher`
- App icon: the supplied TURBO rocket logo
- Home background: the supplied winter video, played silently in a loop

## Target platform

- Android 10 or newer
- ARM64 device
- Vulkan-capable graphics hardware
- A legitimately owned copy of Minecraft: Java Edition

Having 8 GB of RAM alone does not guarantee compatibility or high FPS. GPU, Vulkan driver, CPU, thermal limits, and game settings matter.

## Automated Android build

Every push to `main` starts the GitHub Actions workflow in `.github/workflows/android.yml`. It builds the APK and uploads it with the required third-party license notices as a 14-day workflow artifact. The workflow can also be started manually from the Actions tab.

## Planned features

- TURBO-branded native launcher interface
- Custom winter video background
- Guest and Ely.by account options
- Skin import and preview
- Minecraft version selection and runtime configuration

## Important

TURBO Launcher does not include Minecraft game files, Microsoft accounts, or paid game assets. Users must provide their own legitimate Minecraft: Java Edition entitlement.

TURBO Launcher is not an official Minecraft, Mojang, or Microsoft product. Minecraft is a trademark of Mojang Synergies AB.

## Third-party software and licensing

The game runtime is based on the Horizon Android project and includes components distributed under their respective open-source licenses. Required notices and license obligations are preserved in [THIRD_PARTY_NOTICES.md](THIRD_PARTY_NOTICES.md). TURBO branding and the launcher home interface are separate from the upstream project's branding.
