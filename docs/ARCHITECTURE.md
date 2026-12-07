# Architecture

## Design goals

Mod Studio is designed as a **host application plus patch modules**, not as a hard-coded collection of one-off scripts.

The core constraints are:

1. All user APKs remain on-device.
2. Every output is re-signed and verified.
3. Planned patches are not treated as implemented.
4. App-specific logic lives in adapters, not in UI code.
5. Compatibility is tied to an exact package and version range.

## Pipeline

```text
SAF document Uri
      │
      ▼
Private input copy
      │
      ▼
ApkInspector
  ├─ ZIP validation
  ├─ binary AndroidManifest.xml parsing
  └─ SHA-256
      │
      ▼
Target + patch validation
      │
      ▼
ApkPatchRunner
  ├─ copy entries
  ├─ remove old signature blocks
  ├─ run selected ApkEntryPatch modules
  ├─ merge validated assets/ overlay entries
  ├─ preserve compression methods and align stored entries
  ├─ inject assets/modstudio/applied-patches.json
  └─ write and alignment-check unsigned APK
      │
      ▼
ApkSigner
  ├─ v1 / v2 / v3 signing
  └ ApkVerifier
      │
      ▼
Persistent output + PatchJob history
```

## Layers

### Models

Plain Kotlin data classes describe targets, patches, APK metadata, and jobs. `PatchJob` is serializable so history survives process death.

### Catalog

`BuiltInCatalog` is the source of truth for:

- Supported target package names
- Patch IDs and metadata
- Availability status
- Compatibility warnings

The UI reads the catalog. The repository validates builds against it again so a stale UI cannot request an unimplemented patch.

### Patch modules

`ApkEntryPatch` is the smallest extension point:

```kotlin
interface ApkEntryPatch {
    val id: String
    fun affects(context: PatchContext, entry: ZipEntry): Boolean
    fun transform(context: PatchContext, entry: ZipEntry, bytes: ByteArray): ByteArray?
}
```

A module can replace a ZIP entry, leave it unchanged, or be composed with other modules. `PermissionRemovalEntryPatch` edits the binary manifest. `AssetOverlayEntryPatch` is a registry marker for the overlay pipeline, which merges files directly in `ApkPatchRunner`.

Future DEX/resource adapters should be registered behind the same interface and should expose a compatibility predicate before running.

### Overlay merging and input validation

`OverlayPackage` accepts only safe `assets/` paths and enforces entry-count and expanded-size limits. `ApkPatchRunner` streams unmodified entries, replaces matching APK entries from the overlay, appends new overlay entries, and records overlay counts in provenance and job history.

`ApkInputValidator` checks APK size, ZIP entry count, entry paths, manifest size, total expanded size, and suspicious compression ratios before inspection. Large entry copies use 64 KiB chunks with cancellation checkpoints.

### Repository and jobs

`StudioRepository` owns the coroutine scope, input/output files, validation, free-space preflight, and job transitions. `JobStore` serializes jobs atomically to app-private storage.

Incomplete jobs from a previous process are marked as failed during store initialization. The current prototype does not automatically resume interrupted work.

### UI

Compose screens are intentionally stateless with respect to patching. They call the repository through `StudioViewModel` and render `StateFlow` updates.

## Extension points

- **New target:** add an `AppTarget` and patch metadata to `BuiltInCatalog`.
- **New universal ZIP/manifest patch:** implement `ApkEntryPatch`, register it in `PatchModuleRegistry.default`, and add an available `PatchDefinition`.
- **New app/version adapter:** implement a compatibility-checked module and register it only for known package/version ranges.
- **New remote patch source:** add a signed catalog client later; do not execute downloaded code without a separate trust model.
