# TURBO Update Center

The launcher checks `updates/stable.json` on the main branch.

## Content package format

Publish a ZIP file as a GitHub Release asset (or another HTTPS location), then update the channel manifest:

- Increment `version` (integer).
- Set `notes` to a short changelog.
- Set `package_url` to the direct HTTPS ZIP asset URL.
- Set `sha256` to the ZIP's lowercase SHA-256 digest.

The ZIP may contain files only beneath an `assets/` directory, for example:

```
assets/
  turbo_background.mp4
  themes/
    winter.json
  sounds/
    click.ogg
```

The app downloads only the ZIP, verifies SHA-256, rejects paths outside `assets/`, and extracts into its private `files/turbo_updates/assets/` directory. Do not include executable code, APKs, scripts, or native libraries in content packs.

## Important limitation

This first channel is for content assets only. Java, native runtime, account, or launcher logic changes require a newly built APK and Android's normal user-approved installation flow. The initial manifest is version 0 and intentionally has no package URL until the first real content ZIP is published.
