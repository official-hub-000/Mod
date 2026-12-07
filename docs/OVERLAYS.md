# Asset overlays

Asset overlays are the first game-friendly modding primitive in Mod Studio. They replace or add files under `assets/` without modifying DEX code, `AndroidManifest.xml`, or compiled resources.

## Overlay ZIP layout

```text
overlay.zip
└── assets/
    ├── textures/
    │   └── hero.png
    ├── config/
    │   └── theme.json
    └── audio/
        └── menu.ogg
```

Each file must be under `assets/`. Paths are validated before the overlay is accepted.

## Rules

- Maximum 4,096 files
- Maximum 256 MiB per expanded file
- Maximum 1 GiB total expanded data
- No absolute paths, backslashes, drive letters, `.` segments, or `..` segments
- No duplicate entry names
- `assets/modstudio/applied-patches.json` is reserved
- Directories are ignored
- The overlay ZIP itself must be non-empty

## How matching works

1. If an overlay file has the same path as an APK entry, it replaces that entry.
2. If the path does not exist in the APK, the file is added.
3. Existing compression methods are preserved where possible.
4. Stored entries are aligned before signing.
5. The final APK is re-signed and verified.

## Safety model

Overlays cannot replace:

- `AndroidManifest.xml`
- `classes*.dex`
- `resources.arsc`
- `res/`
- `lib/`
- `META-INF/`

This prevents an overlay from silently turning into a code or manifest patcher. Future engine-aware adapters can validate game-specific asset names and formats on top of this primitive.

## Testing an overlay

1. Start with one small text or JSON asset.
2. Confirm the target app reads it from the expected path.
3. Build and install the APK.
4. Verify the changed asset is actually used.
5. Test cold start and a full app restart.
6. Keep a stock backup and a copy of the overlay ZIP.
