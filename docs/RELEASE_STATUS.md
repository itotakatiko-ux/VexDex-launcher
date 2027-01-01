# TURBO Launcher release status

## Native launcher work
- Replaced the WebView home screen with a Java Android Activity. The launcher home no longer loads `file:///android_asset/snowy/index.html`.
- Reworked the home screen into a landscape native layout: top-right profile/skin/settings controls, bottom-left PLAY and version display, glass-style panels, animated snowfall, and a native-drawn winter cabin/Steve scene.
- Kept the existing HorizonActivity as the game runtime handoff.
- The Guest/offline selection is saved locally. Ely.by sign-in is not integrated.
- The skin editor remains a native Android screen and exports an edited PNG; it does not yet apply the skin to the Minecraft runtime/profile.
- The current Android launcher icon is a vector recreation of the rocket mark. The exact full supplied poster image has not been packaged as a binary icon asset.

## Still missing or not verified
- The original user-provided winter background video is not currently packaged. The scene uses native Canvas drawing and animated snow instead of that video.
- Steve is currently a native pixel-art 2D drawing, not a 3D model, and the scene is not yet the requested final art direction.
- Minecraft version installation/selection is not implemented; the version display explicitly reports the Horizon default.
- Ely.by authentication and in-game skin application are not implemented.
- No device screenshot or real-device gameplay test has been completed.
- Latest CI build must pass before an APK can be offered as a test build.

Do not describe this as a complete public release until the missing assets/features are implemented and the APK is installed and tested on a physical device.
