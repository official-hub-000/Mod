# Notices

## Independence

Mod Studio is an independent project. It is not affiliated with, endorsed by, or sponsored by:

- Meta Platforms or Instagram/Facebook/Threads
- X Corp or Twitter
- Any game developer or publisher
- MorpheApp
- ReVanced

All product names and trademarks belong to their respective owners.

## Source provenance

The initial project structure and implementation were written for this repository. The Superpack adapter files under `com/facebook/superpack/` and `hushfacebook/superpack/` are adapted from Hush Unpacker 0.27.0, which is GPL-3.0. Its upstream copyright and license notices are preserved in `app/src/main/resources/facebook-patches-NOTICE.txt`. The exact source version is recorded there. No proprietary Facebook APK content is committed to this repository.

## Third-party software

This project depends on third-party open-source components, including:

- AndroidX — Apache License 2.0
- Kotlin and Kotlin Coroutines — Apache License 2.0
- kotlinx.serialization — Apache License 2.0
- Gradle wrapper — Apache License 2.0
- Android `apksig` — Apache License 2.0
- Bouncy Castle — Bouncy Castle license
- [Rhino](https://github.com/mozilla/rhino) 1.7.15 — Mozilla Public License 2.0
- [Morphe Patcher](https://github.com/MorpheApp/morphe-patcher) 2.8.2 — GPL-3.0 with additional Section 7 branding conditions; built from the pinned public tag by `scripts/build-morphe-patcher.sh`, with notices in `app/src/main/resources/morphe-patcher-NOTICE.txt`
- [Hushfacebook](https://github.com/SysAdminDoc/HushFacebook) 0.27.0 — GPL-3.0; its patch bundle and extension resources are packaged at build time, and its upstream notices are in `app/src/main/resources/facebook-patches-NOTICE.txt`

Refer to each dependency's published license and source repository for complete terms. Dependency versions are declared in `gradle/libs.versions.toml` and the pinned Facebook bundle version is declared in `app/build.gradle.kts`.

## Repository license

Mod Studio itself is licensed under the GNU General Public License v3.0. See [LICENSE](LICENSE).
