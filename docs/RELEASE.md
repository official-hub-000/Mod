# Release checklist

## Versioning

- Update `versionCode` and `versionName` in `app/build.gradle.kts`.
- Update the displayed version in `SettingsScreen`.
- Add a changelog entry describing user-visible changes.

## Required checks

```bash
./gradlew :app:testDebugUnitTest
./gradlew :app:lintDebug
./gradlew :app:assembleDebug
```

For a release candidate:

```bash
./gradlew :app:assembleRelease
```

The release build is unsigned until a maintainer configures a private release keystore. Never commit signing credentials.

## Device smoke tests

- Fresh install
- APK import from a local file provider
- Invalid APK rejection
- Permission removal with zero, one, and multiple permissions
- Asset overlay replacement and addition
- Large APK streaming
- Build cancellation
- Process death during a build
- Share and install hand-off
- Output signature verification
- Uninstall/update behavior with the original app

## Compatibility policy

- Universal patches must fail safely on unsupported input.
- App/version adapters must declare exact supported versions.
- Planned patches must remain unavailable to build requests.
- Do not commit proprietary APKs or extracted proprietary assets.

## Distribution

- Confirm GPL-3.0 license and notices are included.
- Review the `REQUEST_INSTALL_PACKAGES` permission and Play policy implications before store distribution.
- Confirm no signing keys, Keystore files, tokens, or user APKs are in Git.
- Confirm the release artifact is signed with the intended distribution key.
- Publish checksums and release notes.
- State clearly that the app is not affiliated with target app developers.
