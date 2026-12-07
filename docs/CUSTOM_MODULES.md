# Custom modules

Mod Studio can create and reuse user-authored modules for any APK.

## Declarative modules (in the app)

Open **Modules** from the bottom navigation and choose **Create module**.

A declarative module can combine:

- **Permission removal** — fully qualified manifest permission names. Permissions not declared by a target APK are skipped, so one module can be reused across apps.
- **Asset overlay** — a ZIP containing replacement or new files under `assets/`. Paths, expanded size, entry count, duplicates, and reserved Mod Studio metadata are validated before the module is saved.

Custom modules appear in every target's patch list with a **Yours** badge. Select them like built-in modules and build normally. The output is signed and verified by the existing pipeline.

### Import and export

Use **Export** to create a `.msmodule` ZIP and **Import .msmodule** to load it on another device.

Package layout:

```text
module.json
payload/overlay.zip   # only when the module has an overlay
README.txt
```

The format is declarative and versioned. It cannot contain executable code. Imports reject unexpected entries, unsafe paths, duplicate entries, stale overlay metadata, and malformed permission names.

### Reuse semantics

- Permission modules are tolerant: they remove matching declarations and ignore permissions absent from the target.
- Overlay modules are strict: every path must be under `assets/`, and two selected overlays cannot provide the same path.
- A custom module that would make no change to the selected APK fails before building instead of silently producing a re-signed stock app.

## Code modules

For DEX, resources, or other transformations that cannot be expressed safely as data, use the [source-level SDK](../module-sdk/README.md).

Code modules implement `ApkEntryPatch`, are registered in `PatchModuleRegistry.default`, and have matching catalog metadata. They are compiled into a trusted app build. Mod Studio intentionally does not execute downloaded code.

## Testing a new module

1. Try it on a synthetic or non-critical APK first.
2. Confirm the selected module appears in build provenance.
3. Verify the output signature in the build result.
4. Install and smoke-test the affected feature.
5. Export the module only after reviewing its operations and payload.
