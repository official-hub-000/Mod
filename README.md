# Mod Studio

**Mod Studio** is an independent Android APK inspection and patching app. The long-term goal is a Morphe-style patcher with adapters for Instagram, Facebook, Threads, X/Twitter, and many games.

This repository currently contains a working **prototype foundation**, not a finished collection of social-media or game mods.

## What works now

- Local APK and split-APK bundle import with the Android system file picker
- Base/split bundle validation, rewriting, signing, and `.apks` output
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

## What is not implemented yet

The following appear in the interface as **Planned** and cannot be applied:

- Instagram, Facebook, Threads, or X/Twitter DEX/resource patches
- Ad removal, feed cleanup, recommendation filters, themes, and media downloading
- Engine-aware game asset packs, localization packs, graphics presets, or controller hints
- Automatic compatibility detection for every app release
- Patch downloads, update channels, or a remote patch catalog

The app deliberately does not pretend these features work. Each one needs a real adapter, version fixtures, and tests.

## Build

Requirements:

- JDK 17
- Android SDK 35
- Gradle wrapper 8.9

```bash
./gradlew :app:assembleDebug
```

Run unit tests:

```bash
./gradlew :app:testDebugUnitTest
```

The debug APK is written to:

```text
app/build/outputs/apk/debug/app-debug.apk
```

> The sandbox used to create this initial repository did not include a JDK or Android SDK, so the first APK build must be run in a configured Android development environment.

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
│   ├── PatchEngine.kt          # Pluggable APK-entry patch modules
│   ├── PatchModuleRegistry.kt  # Module and app-adapter registries
│   ├── ApkPatchRunner.kt       # ZIP rewrite, overlays, provenance, and pipeline
│   ├── SigningIdentityStore.kt # Persistent local signing key
│   └── ApkSigner.kt            # Signing and verification
└── ui/                         # Compose screens and theme
```

See the [changelog](CHANGELOG.md), [architecture](docs/ARCHITECTURE.md), [asset overlays](docs/OVERLAYS.md), [patch authoring](docs/PATCH_AUTHORING.md), [adapter inputs](docs/ADAPTER_INPUTS.md), the [release checklist](docs/RELEASE.md), and the [roadmap](docs/ROADMAP.md).

## Safety and terms

- Modify only apps and APKs you are authorized to modify.
- Review each platform's terms and the law in your jurisdiction.
- A modified APK must be re-signed. It usually cannot update over the original developer-signed app.
- Back up app data before uninstalling an original app to install a patched build.
- Mod Studio is not affiliated with Meta, X, game developers, Morphe, or ReVanced.
- Mod Studio is licensed under GPL-3.0. See [LICENSE](LICENSE).

## Third-party components

The project uses AndroidX, Kotlin, Coroutines, kotlinx.serialization, Gradle, `apksig`, and BouncyCastle. See [NOTICE.md](NOTICE.md) and the dependency declarations in `gradle/libs.versions.toml`.
