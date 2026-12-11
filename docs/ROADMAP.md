# Roadmap

## Phase 0 — Foundation (this repository)

- [x] Android Compose host app
- [x] APK import and inspection
- [x] Binary manifest parser
- [x] Universal permission remover
- [x] Safe assets/ overlay ZIPs
- [x] Signature stripping, local signing, and verification
- [x] Compression-method preservation and stored-entry alignment
- [x] Persistent build jobs with interrupted-job recovery
- [x] Catalog, module registry, and app-adapter interface
- [x] In-app custom module studio with permission, asset, and sandboxed-code operations
- [x] JavaScript APK-entry editor, syntax checks, dry runs, and import/export
- [x] Source-level code-module SDK and example
- [x] Install hand-off and APK sharing
- [x] GPL-3.0 license, notices, and Android CI
- [x] Unit tests for binary XML edits, overlays, validation, and catalog invariants

## Phase 1 — Harden the engine

- [x] Mark interrupted jobs as failed after process death
- [x] Cancellation checkpoints inside large ZIP and overlay copies
- [ ] Cancellation checkpoints inside future DEX/resource operations
- [x] Input size, entry-count, path, and ZIP-bomb defenses
- [x] Free-space preflight before large builds
- [ ] Output retention quota and automatic cleanup policy
- [ ] Export/import of the local signing identity with user consent
- [ ] Signed remote patch catalog format
- [ ] Automated device smoke-test matrix
- [x] Release checklist and build documentation
- [ ] Reproducible release builds

## Phase 2 — Social app adapters

Each adapter needs exact package/version support and its own fixture suite. Follow the [adapter input checklist](ADAPTER_INPUTS.md) when supplying app or game fixtures; catalog entries alone are not evidence that a patch works.

### Instagram

- [ ] Feed cleanup
- [ ] Suggested/recommended content controls
- [ ] Sponsored-content filtering
- [ ] Media saving tools
- [ ] Original-quality media controls
- [ ] Appearance and navigation options

### Facebook

- [ ] Feed and reel cleanup
- [ ] Sponsored/suggested content controls
- [ ] Media saving tools
- [ ] Privacy surface controls
- [ ] Appearance options

### Threads

- [ ] Timeline cleanup
- [ ] Recommendation controls
- [ ] Media saving tools
- [ ] Appearance options

### X / Twitter

- [ ] Timeline and recommendation controls
- [ ] Sponsored-content filtering
- [ ] Media saving tools
- [ ] Appearance and navigation options

## Phase 3 — Game adapter framework

Games cannot share one universal DEX patch. The realistic model is:

```text
Game target
  └─ engine/version adapter
       ├─ engine asset pack
       ├─ localization patch
       ├─ graphics configuration patch
       └─ UI/controller patch
```

Priority adapters should be chosen after inventorying the actual games, engines, package names, and versions users need.

Candidate categories:

- Engine-aware asset and texture packs built on the universal overlay
- Localization packs
- Controller hints
- Graphics presets
- UI scale and layout tweaks
- Gameplay-neutral quality-of-life modules

Avoid anti-cheat bypass, account-security bypass, license circumvention, and piracy-related functionality.

## Phase 4 — Ecosystem

- [ ] Desktop companion for large APKs and batch jobs
- [ ] Version compatibility dashboard
- [ ] Patch release channels with signature verification
- [ ] Community adapter submission format
- [ ] Translation pipeline
- [ ] Per-adapter changelogs and rollback guidance
