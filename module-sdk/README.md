# Mod Studio code-module SDK

Mod Studio supports two module paths:

- **Declarative modules** are created in the app and exported as `.msmodule` packages. They can remove manifest permissions and merge validated `assets/` overlays. These packages are data-only and safe to import.
- **Code modules** implement `ApkEntryPatch` (and optionally `AppAdapter`) in Kotlin. They are compiled into a trusted Mod Studio build. Mod Studio does not download or execute arbitrary Kotlin/Dex code at runtime.

The code SDK is source-level: copy a module into `app/src/main/java/com/modstudio/app/modules/`, register it in `PatchModuleRegistry.default`, and add a matching `PatchDefinition` to `BuiltInCatalog`.

## Minimal module

See [`ExampleModule.kt`](ExampleModule.kt). The important extension point is:

```kotlin
interface ApkEntryPatch {
    val id: String

    fun affects(context: PatchContext, entry: ZipEntry): Boolean

    fun transform(
        context: PatchContext,
        entry: ZipEntry,
        bytes: ByteArray,
    ): ByteArray?
}
```

Rules:

1. Use a stable namespaced id such as `example.config_transform`.
2. Return `true` from `affects` only for entries the module may change.
3. Return replacement bytes from `transform`, or `null` to leave the entry unchanged.
4. Fail closed when an expected structure is missing.
5. Declare exact package/version compatibility in the catalog and adapter.
6. Add synthetic fixtures and tests under `app/src/test/`.

## Registration

```kotlin
// app/src/main/java/com/modstudio/app/patcher/PatchModuleRegistry.kt
val default: PatchModuleRegistry = PatchModuleRegistry(
    listOf(
        PermissionRemovalEntryPatch(),
        AssetOverlayEntryPatch(),
        ExampleConfigPatch(),
    ),
)
```

Then add an available `PatchDefinition` with the same id to `BuiltInCatalog.patches`.

## Trust boundary

A `.msmodule` package may contain only:

- `module.json`
- `payload/overlay.zip`
- `README.txt`

Executable entries are rejected by `CustomModuleCodec`. If you need deeper DEX/resource behavior, use the code SDK and distribute a trusted Mod Studio build or review the module source before compiling it.
