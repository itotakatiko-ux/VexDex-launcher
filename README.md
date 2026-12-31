# Snowy Launcher

Snowy Launcher is an independent Android launcher project built around the Horizon Rust Minecraft Java Edition runtime.

## Project status

**Build pipeline added. The first Android build has not yet been verified.**

The Android build workflow checks out the reviewed upstream revision recorded in [UPSTREAM_REVISION.txt](UPSTREAM_REVISION.txt), applies the Snowy Launcher app label and Android application ID, then builds an ARM64 APK. The upstream game and launcher implementation remains the runtime. Its source is not copied into this repository; it is fetched at the pinned revision during CI.

## App identity

- Display name: Snowy Launcher
- Android application ID: `com.snowy.launcher`
- Intended app icon: the snowman image supplied by the project owner

## Target platform

- Android 10 or newer
- ARM64 device
- Vulkan-capable graphics hardware
- A legitimately owned copy of Minecraft: Java Edition

Having 8 GB of RAM alone does not guarantee compatibility or high FPS. GPU, Vulkan driver, CPU, thermal limits, and game settings matter.

## Automated Android build

Every push to `main` starts the GitHub Actions workflow in `.github/workflows/android.yml`. It builds the APK and uploads it with the upstream license notices as a 14-day workflow artifact. The workflow can also be started manually from the Actions tab.

The first run may take a while because it compiles the Rust game and packages the Android Java runtime. A successful workflow is required before calling the APK tested or ready.

## Goals

- A clean Snowy Launcher-branded Android launcher
- Reliable installation and launch of the supported Horizon runtime
- Touch-friendly controls and configuration
- Performance presets that favour lower-end devices where supported
- Clear diagnostics and crash reporting

## Important

Snowy Launcher does not include Minecraft game files, Microsoft accounts, or paid game assets. Users must provide their own legitimate Minecraft: Java Edition entitlement.

Snowy Launcher is not an official Minecraft, Mojang, Microsoft, or Horizon product. Minecraft is a trademark of Mojang Synergies AB.

## Licensing and attribution

The Horizon project is licensed under LGPL-3.0-or-later for its original work, with legacy MIT-licensed portions and separately licensed dependencies. See [THIRD_PARTY_NOTICES.md](THIRD_PARTY_NOTICES.md). Any distribution containing or modifying Horizon components must comply with the applicable licenses and provide required notices and source availability.

## Upstream references

- [Horizon Android port](https://github.com/MocLG/horizon-android)
- [Horizon main project](https://github.com/horizon-rust/horizon)
- [Horizon Android releases](https://github.com/MocLG/horizon-android/releases/latest)
