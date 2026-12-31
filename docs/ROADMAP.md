# VexDex implementation roadmap

This roadmap records the work required to turn the current documentation scaffold into a distributable Android launcher.

## Phase 1: establish the upstream base

- Pin a reviewed commit of MocLG/horizon-android.
- Preserve upstream copyright, LGPL-3.0-or-later terms, legacy MIT notices, and dependency notices.
- Record the exact upstream revision in this repository.
- Keep Minecraft proprietary files and user credentials out of the repository.

## Phase 2: VexDex identity

- Set a distinct Android application ID and display name.
- Add VexDex icon, splash screen, colours, and launcher presentation.
- Keep upstream runtime and game functionality intact.
- Add a clear About and open-source notices screen.

## Phase 3: Android integration and performance

- Build for Android ARM64 with Vulkan.
- Verify the app on supported Android versions and actual devices.
- Add only settings supported by the runtime: conservative graphics defaults, sensible render distance, and optional frame limiting where available.
- Test stability, thermals, memory use, touch input, and gamepad support.

## Phase 4: automated builds

- Add a GitHub Actions workflow after the upstream source and build prerequisites are integrated.
- Produce debug artifacts for testing.
- Publish release APKs only after reproducible build and signing configuration is established.
- Never commit signing keys, passwords, Microsoft tokens, or other secrets.

## Current limitation

The repository currently contains project documentation and notices only. The upstream Android source tree has not yet been imported, and no APK or build workflow exists. The next implementation step is to bring in the complete, license-compliant Android source tree at a pinned revision; a thin launcher mock-up would not run Minecraft.
