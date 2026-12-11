# Custom modules

Mod Studio can create, test, save, import, and export reusable modules for **any APK**, entirely inside the app.

A module can combine three independent operation types:

- **Permission removal** — fully qualified manifest permission names. Permissions not declared by a target APK are skipped, so a module can be reused across apps.
- **Asset overlay** — a ZIP containing replacement or new files under `assets/`. Paths, expanded size, entry count, duplicates, and reserved Mod Studio metadata are validated before saving.
- **Code module** — a JavaScript program that can inspect, replace, add, rename, copy, or delete arbitrary APK entries, including `classes*.dex`, `resources.arsc`, `AndroidManifest.xml`, native libraries, and assets.

Custom modules appear in every target's patch list with a **Yours** badge. Select them like built-in modules and build normally. The output is signed and verified by the existing pipeline.

## Creating a module

Open **Modules** and choose **Create module**. The editor has four tabs:

1. **Details** — name, description, and a summary of enabled operations.
2. **Permissions** — enter permission names manually or choose them from an APK.
3. **Assets** — enable, replace, or remove a stored `assets/` overlay. Turning the overlay off removes it on save.
4. **Code** — enable a script, import or export `module.js`, insert a template, check syntax, and test against an APK.

All operation types can be enabled in the same module. Saving requires at least one operation.

## Code module API

Every code module defines:

```javascript
function apply(api) {
  // Runs locally while Mod Studio builds a patched APK.
}
```

The script receives a versioned APK-entry API. It does **not** receive Android APIs, Java classes, reflection, filesystem access, or network access.

### Inspect entries

```javascript
var names = api.list();                 // Array of entry names
var exists = api.has("classes.dex");
var text = api.readText("assets/config.json");
var base64 = api.readBase64("assets/image.png");
var info = api.info("classes.dex");     // size, compressedSize, method, crc
var hash = api.sha256("classes.dex");
var version = api.apiVersion();         // 1
```

### Replace, add, rename, copy, and delete

```javascript
api.writeText("assets/config.json", '{"debug":true}');
api.writeBase64("assets/image.png", base64);
api.addText("assets/new-file.txt", "new");   // Same create/replace behavior as writeText
api.rename("assets/old.txt", "assets/new.txt");
api.copy("assets/source.bin", "assets/copy.bin");
api.delete("assets/unwanted.bin");
```

`write*` and `add*` both create a missing entry or replace an existing one. Directory entries may be created with a trailing `/`. Entry names must be safe relative ZIP paths. `assets/modstudio/applied-patches.json` and APK signature files are reserved because Mod Studio writes provenance and regenerates signatures.

### Search and binary patching

```javascript
// UTF-8 byte search; replaceAll is optional and defaults to false.
api.replaceText("assets/config.json", '"debug":false', '"debug":true', true);
var offsets = api.findHex("classes.dex", api.textToHex("old.string"));

// Raw bytes, useful for DEX, resources.arsc, native libraries, and binary assets.
api.replaceHex("classes.dex", "6f6c642e737472696e67", "6e65772e737472696e67", true);
```

Hex strings may contain spaces. Conversion helpers are available:

```javascript
api.textToHex("text")
api.hexToText(hex)
api.hexToBase64(hex)
api.base64ToHex(base64)
```

A raw byte replacement does not update enclosing formats. For example, replacing a DEX string with a different UTF-8 byte length also requires updating its ULEB128 string-data length prefix and any affected offsets. The DEX template deliberately uses equal-length strings.

## Test before building

In the **Code** tab:

1. Choose **Check** to compile the script without running it.
2. Choose **Test on APK** and select a single APK.
3. Mod Studio runs the script against a temporary copy and reports modified, added, and removed entries.

The test is non-destructive and does not sign or install anything. It is the quickest way to catch missing entries, bad paths, search strings that do not match, and runtime errors. `.apks` bundles must be tested with their base APK or tested through a full build.

## Execution order and bundle behavior

For a normal APK build:

1. Existing universal patches, including permission removal, process the APK.
2. Code modules run in selection order against the resulting entry view.
3. `assets/` overlays are applied last and win over script changes to the same path.
4. Mod Studio writes provenance, aligns stored entries, signs, and verifies the output.

For an `.apks` bundle, scripts run on the base APK by default. Enable **Also run on every split in an .apks bundle** to run the script on each split as well. Use this only when the script handles entries that may be absent from a split.

Code modules are **build-time APK rewriters**, not injected runtime plugins. They change the APK before signing; they do not attach a debugger or execute inside the installed app.

## Sandbox and limits

Scripts run in Rhino with safe standard objects, Java class access disabled, interpreted execution, and an instruction observer. The current limits are:

- 256 KiB of UTF-8 script source
- 250,000 JavaScript instructions per module
- 256 MiB per entry read
- 256 MiB total retained script replacements/additions per APK
- Normal APK input, ZIP, overlay, storage, and cancellation limits still apply

These controls prevent accidental runaway edits and common sandbox escapes, but they are not a guarantee that every hostile script is harmless. Review code from sources you trust and test it on a non-critical APK first. A malformed DEX or resource edit can produce an APK that will not install or launch.

## Import and export

Use **Export .js** in the code editor for a standalone script, or **Export** on a module card for a complete `.msmodule` package.

Package layout:

```text
module.json
module.js               # only when the module has a code script
payload/overlay.zip     # only when the module has an overlay
README.txt
```

Imports reject unexpected entries, unsafe paths, duplicate entries, stale overlay metadata, malformed permission names, oversized scripts, and invalid JavaScript syntax. A script is not executed during import; it runs only when its module is selected for a build or explicitly tested.

## Reuse semantics

- Permission modules are tolerant: they remove matching declarations and ignore permissions absent from the target.
- Overlay modules are strict: every path must be under `assets/`, and two selected overlays cannot provide the same path.
- Code modules are APK-dependent: guard optional entries with `api.has(name)` when reusing a script across app versions.
- A declarative-only module that would make no change fails before building. A code module is allowed to run without entry changes; the dry-run report will say so.

## Testing checklist

1. Test the script against the exact APK version you intend to modify.
2. Review the dry-run entry list.
3. Confirm the selected module appears in build provenance.
4. Verify the output signature in the build result.
5. Install and smoke-test the affected feature.
6. Export the module only after reviewing its script and payload.
