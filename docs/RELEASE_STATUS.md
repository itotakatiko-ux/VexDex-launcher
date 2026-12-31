# Snowy Launcher release status

This document is intentionally strict: a feature is not complete merely because a control is visible.

## Current verified state
- Repository identity and upstream Horizon revision are documented.
- GitHub Actions contains an ARM64 build pipeline.
- The launcher shell integration is being staged separately from the Horizon game activity.

## Not yet release-ready
- The complete supplied design bundle, including the MP4 background and snowman icon, must be committed as binary assets.
- The native home activity and assets must be integrated and compiled in CI.
- Microsoft account authentication and the actual Minecraft Java profile skin update flow are not implemented or verified.
- Live Minecraft version discovery/installation is not verified.
- No signed public APK or on-device test result is available.

## Skin correctness requirement
A selected PNG preview is not a player skin update. For an online account, the launcher must use a supported official Minecraft profile skin operation after secure authentication. It must never expose Microsoft/Xbox/Minecraft access tokens to JavaScript, WebView storage, logs, or repository files. Offline/local profiles need a separately supported runtime implementation. The UI must report success only after the target profile or game runtime confirms the change.

## Publishing gate
Do not announce a public release until CI succeeds, installation and gameplay are tested on supported devices, the signing process is configured securely, all upstream license obligations are met, and account/skin/version features are accurately represented.
