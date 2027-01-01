# TURBO Launcher Android overlay

This overlay installs a native Android launcher home into the pinned Horizon Android runtime.

## Current implementation
- HomeActivity is a Java Android Activity. It does not use WebView or load HTML.
- The home screen is landscape and draws a native winter scene with snowfall, cabin, and a 2D pixel Steve.
- The launcher hands off to HorizonActivity for the Minecraft runtime.
- ClothingStoreActivity imports a 64x64 PNG, applies simple cosmetic pixel overlays, and exports a PNG.

## Not implemented
- The originally requested winter MP4 background and a 3D Steve model.
- Ely.by authentication.
- Minecraft version installation/selection.
- Applying an imported skin to the running game or authenticated profile.
- Full physical-device validation and release signing.

## Build
GitHub Actions checks out the pinned Horizon Android runtime, applies this overlay, and builds an ARM64 APK. CI success alone is not a substitute for device testing.
