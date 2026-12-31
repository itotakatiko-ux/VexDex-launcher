# Snowy Launcher release status

This document is intentionally strict: a feature is not complete merely because a control is visible.

## Current verified state
- Android launcher shell and a WebView home screen are present in the overlay.
- The home screen now references `winter.mp4` for a muted looping video background and `snowman.png` for the launcher mark.
- Account UI exposes Guest and Ely.by choices, but both are currently UI-only.
- PNG skin file selection previews a supported 64x64 or legacy 64x32 texture in the launcher only.
- GitHub Actions contains an ARM64 build pipeline, but a successful build and device test have not yet been verified.

## Required before release
- Add the supplied binary assets at `android-overlay/assets/snowy/winter.mp4`, `background.jpg` (fallback poster), and `snowman.png`. The latest user-provided media is not yet committed to this repository.
- Implement native guest/offline profile creation and pass the selected profile into Horizon's game runtime.
- Implement Ely.by authentication through a supported native Authlib-injector/Yggdrasil flow. Do not collect or store Ely.by passwords in the WebView.
- Connect imported skin files to the active offline profile or supported account profile, and verify the texture in-game. A launcher preview is not an in-game skin update.
- Implement live Minecraft version discovery/installation.
- Run CI, install and test on supported Android devices, configure secure release signing, and satisfy upstream license obligations.

## Skin and account correctness
A selected PNG preview is not a player skin update. Online profile changes require a supported authenticated profile operation. Offline profiles require explicit runtime support. Never expose account tokens to JavaScript, WebView storage, logs, or repository files. The UI must report success only after the target profile or game runtime confirms the change.

## Publishing gate
Do not announce a public release until CI succeeds, installation and gameplay are tested, and account, skin, and version features are verified end to end.
