# Patch authoring guide

## Rule zero: prove compatibility

A patch must declare:

- Target package name
- Minimum and maximum supported version code, or an explicit version list
- Required ABI / SDK constraints
- Expected input structures
- Failure behavior

Never apply an app-specific patch merely because the package name matches.

## Universal entry patch

```kotlin
class ExampleEntryPatch : ApkEntryPatch {
    override val id: String = "example.transform"

    override fun affects(context: PatchContext, entry: ZipEntry): Boolean =
        entry.name == "assets/example/config.json"

    override fun transform(
        context: PatchContext,
        entry: ZipEntry,
        bytes: ByteArray,
    ): ByteArray? {
        if (entry.name != "assets/example/config.json") return null
        return bytes
    }
}
```

Implement `affects` so unmodified entries can stream through without being loaded into memory. Register the module in `PatchModuleRegistry.default` and add a matching `PatchDefinition` with `PatchStatus.Available`.

## App/version adapter

Recommended shape:

```kotlin
class ExampleAppAdapter : AppAdapter {
    override val id: String = "example"
    override val packageNames: Set<String> = setOf("com.example.app")

    override fun supports(packageName: String, versionCode: Long): Boolean =
        packageName == "com.example.app" && versionCode in 100L..199L

    override fun entryPatches(): List<ApkEntryPatch> = listOf(ExampleEntryPatch())
}
```

Adapters should fail closed. If an expected class, method, resource, or signature is missing, report a clear compatibility error instead of guessing. Register compatible adapters in `AppAdapterRegistry`; use `entryPatches()` for modules handled by the shared ZIP pipeline.

## Required fixtures

For each supported app version, store only data you are allowed to store:

- Package/version metadata
- Relevant structural signatures or hashes
- Small synthetic fixtures for parser tests
- Expected before/after results
- A manual installation and smoke-test checklist

Do not commit proprietary APKs to this repository.

## Testing checklist

1. Unit-test the transformation on synthetic fixtures.
2. Test unsupported versions fail before writing output.
3. Verify the rewritten ZIP opens and retains required entries.
4. Verify the signed APK with `ApkVerifier`.
5. Install on a clean device/emulator.
6. Test cold start, login state, background restart, and the affected feature.
7. Test uninstall/update behavior and document signature implications.
8. Test that disabling the patch restores stock behavior where possible.

## UI status policy

- `Available`: implemented, validated, and safe to select.
- `Experimental`: implemented for a narrow known range, with a visible warning.
- `Planned`: metadata only. The repository must reject it in a build request.
