# VexDex Launcher

VexDex is an independent Android launcher project built around the Horizon Rust Minecraft Java Edition runtime.

## Project status

**Early project scaffold. No APK has been built or released yet.**

The intended Android runtime reference is [MocLG/horizon-android](https://github.com/MocLG/horizon-android), an unofficial Android port of Horizon. VexDex will keep its own identity, package, configuration, and user interface while preserving upstream license and attribution requirements.

## Target platform

- Android 10 or newer
- ARM64 device
- Vulkan-capable graphics hardware
- A legitimately owned copy of Minecraft: Java Edition

Having 8 GB of RAM alone does not guarantee compatibility or high FPS. GPU, Vulkan driver, CPU, thermal limits, and game settings matter.

## Goals

- A clean VexDex-branded Android launcher
- Reliable installation and launch of the supported Horizon runtime
- Touch-friendly controls and configuration
- Performance presets that favour lower-end devices where supported
- Clear diagnostics and crash reporting

## Important

VexDex does not include Minecraft game files, Microsoft accounts, or paid game assets. Users must provide their own legitimate Minecraft: Java Edition entitlement.

VexDex is not an official Minecraft, Mojang, Microsoft, or Horizon product. Minecraft is a trademark of Mojang Synergies AB.

## Licensing and attribution

The Horizon project is licensed under LGPL-3.0-or-later for its original work, with legacy MIT-licensed portions and separately licensed dependencies. See [THIRD_PARTY_NOTICES.md](THIRD_PARTY_NOTICES.md). Any distribution containing or modifying Horizon components must comply with the applicable licenses and provide required notices and source availability.

## Upstream references

- [Horizon Android port](https://github.com/MocLG/horizon-android)
- [Horizon main project](https://github.com/horizon-rust/horizon)
- [Horizon Android releases](https://github.com/MocLG/horizon-android/releases/latest)
