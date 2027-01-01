# TURBO Launcher release status

## Implemented in the launcher overlay
- Native TURBO home screen with transparent glass-style panels.
- Adjustable interface scale and glass panel opacity.
- Supplied TURBO icon and silently looping winter video background.
- Animated OpenGL ES 2.0 Minecraft-style 3D player preview on the right.
- Standard 64x64 PNG skin import, stored privately in app storage and applied as the 3D preview texture.
- Offline Guest profile and PLAY entry into the bundled game runtime.
- TURBO user-facing app name and launcher icon.

## Still missing or not verified
- Imported skin is currently applied to the 3D launcher preview, not yet injected into the in-game player profile.
- Ely.by authentication is not integrated.
- Minecraft version installation / selection is not implemented.
- No physical-device screenshot, gameplay test, or performance test has been completed.
- A successful current CI build is required before an APK can be called ready.

## Upstream and licensing
The game runtime uses third-party Horizon Android components. Their technical identifiers and required license/attribution notices are retained where necessary, but the user-facing launcher identity is TURBO. Do not remove required third-party notices.
