# TURBO Launcher Classic

An independently branded Android build based on the archived PojavLauncher Android source.

- Package name: `com.turbo.launcher.classic`
- Display name: `TURBO Launcher Classic`
- Theme: dark charcoal with orange accents and a custom TURBO vector icon.
- Runtime: retains PojavLauncher's Minecraft Java runtime, version manager, accounts, controls, and renderer integrations where upstream dependencies remain available.

## Source and licensing

Upstream source: https://github.com/PojavLauncherTeam/PojavLauncher  
Pinned upstream commit: `b12ad048157b3aa255d078c235dd4571e1900309`  
License: GNU LGPL-3.0. The upstream license is included with each build artifact. Keep all required notices and source-offer obligations when redistributing.

PojavLauncher was archived in September 2025. Its successor is Amethyst Android: https://github.com/AngelAuraMC/Amethyst-Android. This Classic build deliberately uses the requested Pojav source snapshot, not the successor.

## Build

Run the **TURBO Launcher Classic Android Build** workflow from the Actions tab. It checks out the pinned upstream source, applies the branding overlay, builds the debug APK, and uploads the APK with the upstream license notice.

A successful CI build is not a substitute for installing and testing the APK on a physical Android device.
