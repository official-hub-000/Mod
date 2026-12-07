# Mod Studio

**Mod Studio** is an independent Android APK inspection and patching app. The long-term goal is a Morphe-style patcher with adapters for Instagram, Facebook, Threads, X/Twitter, and many games.

This repository contains a working **prototype foundation** with experimental Facebook modules, not a finished collection of social-media or game mods.

## What works now

- Local APK and split-APK bundle import with the Android system file picker
- Base/split bundle validation, rewriting, signing, and `.apks` output
- Experimental Facebook `589.0.0.103.55` build `707827135` support with all 132 Hushfacebook 0.27.0 modules individually selectable
- On-device Superpack DEX-store decoding and SHA-1/DEX-header verification using the native library shipped in the Facebook APK
- Upstream Facebook module defaults (127 selected, 5 opt-in)
- Binary `AndroidManifest.xml` parsing
- Package, version, SDK, activity, permission, and SHA-256 inspection
- Universal permission-declaration removal, including `uses-permission-sdk-23`
- Safe `assets/` overlay ZIPs for replacing or adding game/app assets
- Old APK signature-block stripping
- Compression-method preservation and stored-entry ZIP alignment
- Patch provenance metadata injection
- Local APK re-signing with a persistent app-private identity
- APK signature verification after every build
- Provider-size preflight, input path/ZIP-bomb validation, and cancellation checkpoints during large copies
- Persistent build history with progress, cancellation, deletion, sharing, and install hand-off
- Jetpack Compose interface for the app library, patch configuration, builds, and settings
- In-app module studio for any APK: permission removal, `assets/` overlays, and sandboxed JavaScript that rewrites DEX, resources, manifests, native libraries, and other APK entries
- In-app script editor with templates, syntax checks, APK dry runs, `.js` import/export, and portable `.msmodule` packages
- Optional source-level Kotlin SDK and example for trusted code-based APK-entry modules

## Facebook support status

Facebook modules are **experimental and not yet device-validated**. They target exactly version `589.0.0.103.55`, build `707827135`, on an ARM64 device, and require an original Meta-signed APK. The module list and default selection come from the reviewed Hushfacebook 0.27.0 release. Module-specific runtime switches use upstream defaults; preferences are controlled from the injected Hushfacebook settings screen.

The pinned bundle's formal compatibility metadata declares builds `707827137` and `707827136`, while upstream usage documentation describes build `707827135` after Superpack unpacking. Mod Studio targets `707827135` because that is the inspected input; this mismatch is a reason the integration remains experimental until an on-device patch-and-install test confirms it.

The Android 9+ Facebook build stores secondary DEX files in a Superpack archive. Mod Studio extracts `libsuperpack-jni.so` from the APK, loads it locally to decode the store, checks every decoded file against `metadata.txt` (SHA-1 plus DEX header), and writes a store-less base APK before applying the selected modules. Split APKs and universal permission/overlay patches remain supported. Nothing is uploaded.

Patching this large Facebook build needs several hundred MiB of free workspace storage and can take significant time. The app uses `largeHeap` for Morphe's DEX processing. A cancellation can happen during a native decode; if the native library aborts the process, Android will report the crash rather than a normal job cancellation.

Other DEX/resource adapters and update mechanisms are **Planned**:

- Instagram, Threads, or X/Twitter DEX/resource patches
- Engine-aware game asset packs, localization packs, graphics presets, or controller hints
- Automatic compatibility detection for every app release
- Patch downloads, update channels, or a remote patch catalog

Each adapter still needs a real implementation, version fixtures, tests, and device smoke tests.

## Build

Requirements:

- JDK 17
- Android SDK 35
- Gradle wrapper 8.9

Morphe Patcher 2.8.2 is built from its pinned upstream tag with its own Gradle 9.9.2 wrapper and published to Maven Local. The bootstrap applies `scripts/morphe-patcher-unsigned.patch` to remove only the release GPG-signing block; Patcher source code is unchanged. This avoids requiring GitHub Packages credentials or a GPG key and uses only public source repositories. Run this once per machine (CI does it automatically):

```bash
./scripts/build-morphe-patcher.sh
```

The app build then downloads the pinned Hushfacebook `patches-0.27.0.mpp` release asset (11,372,884 bytes, SHA-256 `4ada487d8d55480592fe2bfca601638f9bf953a02feee23cc4a394fe11e4ca99`) from GitHub on a clean build, checks both, and packages it with the two `.mpe` extension resources. GitHub network access is therefore required.

```bash
./gradlew :app:assembleDebug
```

Run unit tests (also downloads and verifies the pinned module bundle):

```bash
./gradlew :app:testDebugUnitTest
```

The debug APK is written to:

```text
app/build/outputs/apk/debug/app-debug.apk
```

> The development sandbox does not include a JDK or Android SDK, so compilation and on-device verification run in CI or a configured Android development environment.

## Project layout

```text
app/src/main/java/com/modstudio/app/
├── data/
│   ├── BuiltInCatalog.kt       # App targets and patch metadata
│   ├── JobStore.kt             # Persistent JSON job history
│   └── StudioRepository.kt     # Import, validation, and build orchestration
├── model/                      # App, patch, APK, and job models
├── patcher/
│   ├── ApkInspector.kt         # APK, bundle, and binary manifest inspection
│   ├── ApkBundle.kt            # Split-APK bundle extraction and validation
│   ├── ApkInputValidator.kt    # Size, path, entry-count, and ZIP-bomb checks
│   ├── BinaryXml.kt            # Binary XML parser and chunk-preserving editor
│   ├── OverlayPackage.kt       # Validated assets/ overlay ZIPs
│   ├── ScriptApkState.kt      # Mutable APK-entry view for code modules
│   ├── ScriptRuntime.kt       # Restricted Rhino JavaScript runtime
│   ├── PatchEngine.kt          # Pluggable APK-entry patch modules
│   ├── PatchModuleRegistry.kt  # Module and app-adapter registries
│   ├── ApkPatchRunner.kt       # ZIP rewrite, overlays, provenance, and pipeline
│   ├── FacebookPatchRunner.kt  # Morphe runner for pinned Hushfacebook modules
│   ├── FacebookSuperpackUnpacker.kt # Native Superpack store decoding and verification
│   ├── SigningIdentityStore.kt # Persistent local signing key
│   └── ApkSigner.kt            # Signing and verification
└── ui/                         # Compose screens and theme
```

See the [changelog](CHANGELOG.md), [architecture](docs/ARCHITECTURE.md), [custom modules](docs/CUSTOM_MODULES.md), [asset overlays](docs/OVERLAYS.md), [patch authoring](docs/PATCH_AUTHORING.md), [adapter inputs](docs/ADAPTER_INPUTS.md), the [release checklist](docs/RELEASE.md), and the [roadmap](docs/ROADMAP.md).

## Safety and terms

- Modify only apps and APKs you are authorized to modify.
- Review each platform's terms and the law in your jurisdiction.
- A modified APK must be re-signed. It usually cannot update over the original developer-signed app.
- Back up app data before uninstalling an original app to install a patched build.
- Mod Studio is not affiliated with Meta, X, game developers, Morphe, or ReVanced.
- Mod Studio is licensed under GPL-3.0. See [LICENSE](LICENSE). The adapted Superpack decoder, Morphe Patcher, and Hushfacebook bundle are also GPL-3.0; their notices are retained in app resources.

## Third-party components

The project uses AndroidX, Kotlin, Coroutines, kotlinx.serialization, Gradle, `apksig`, BouncyCastle, Rhino, Morphe Patcher, and the Hushfacebook patch bundle. See [NOTICE.md](NOTICE.md) and the dependency declarations in `gradle/libs.versions.toml`.
