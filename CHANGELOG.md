# Changelog

## 0.1.0 — Foundation

### Added

- Android Compose patcher host with app library, build configuration, build history, and settings
- APK import and binary Android manifest inspection
- Universal permission-declaration removal
- Safe `assets/` overlay ZIP support
- Input size, path, entry-count, expansion, and compression-ratio validation
- Streaming ZIP copies with cancellation checkpoints
- Compression-method preservation and stored-entry alignment
- Local signing identity, APK signing, and signature verification
- Patch provenance metadata and output SHA-256 reporting
- Persistent jobs with interrupted-job recovery
- APK sharing and Android installer hand-off
- Patch module and app-adapter registries
- Unit tests, GPL-3.0 license, notices, CI, and release documentation
- Binary XML structure validation and balanced permission-element removal
- Cancellation and hard size limits during SAF imports, validation, and hashing
- Central-directory-based stored-entry alignment verification
- Split-APK bundle import, validation, patching, signing, and `.apks` output
- Experimental Facebook 589.0.0.103.55 build 707827135 pipeline with all 132 Hushfacebook 0.27.0 modules and upstream defaults
- On-device Superpack store unpacking with integrity checks and store-less APK conversion before Morphe patching (pending device validation)
- Pinned, size-checked Facebook bundle download and GPL-3.0 notices

### Planned

- Version-specific Instagram, Threads, and X/Twitter adapters
- Device validation and release sign-off for Facebook 589.0.0.103.55
- Engine-aware game adapters
- Signed remote patch catalog
- Release keystore workflow and reproducible builds
