# Snowy Android overlay

This directory is the Android home-screen integration layer for the pinned Horizon Android runtime.

## Status and boundaries
The checked-in launcher shell can provide the Snowy home screen and hand off to Horizon. A skin image preview is not the same as changing the authenticated Minecraft Java profile. The latter requires a secure Microsoft/Xbox/Minecraft authentication flow and a supported Minecraft profile skin update operation. Do not report a skin upload as successful until the profile API confirms it.

The winter MP4 and the owner-provided snowman icon must be added as binary repository assets. They are not embedded in this text-only integration commit.

## Build
The GitHub Actions workflow checks out the pinned upstream runtime, runs the integration script, and builds an ARM64 APK. A successful CI build is not a substitute for device testing or release signing.
