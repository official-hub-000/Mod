# MicroHub experimental service

MicroHub is a proposed **fork of ReVanced GmsCore / microG**, not a new independent implementation of Google Play services. Its purpose is to explore a separately installable Play-services alternative for a future HubBook build. The current HubBook APK is not connected to it.

## Source and license

The build uses [ReVanced/GmsCore](https://github.com/ReVanced/GmsCore), pinned to commit `776a8fb7a3887fdee24df854b673dc79df5c9da7`, derived from [microG/GmsCore](https://github.com/microg/GmsCore). Both identify the core project as Apache-2.0; the upstream source also includes component-specific licenses, notices and bundled dependencies. Source and notices must accompany any distribution as applicable. No upstream source is vendored into this repository: the reproducible preparation script fetches the pinned upstream tarball and records the modifications.

## Experimental design

- Build the upstream `mapboxUser` service flavor, retaining upstream service code. Change the application/vendor namespace from `app.revanced` to `app.microhub`, and label the user flavor **MicroHub**.
- Intended app ID: `app.microhub.android.gms`. This is distinct from Google Play services and microG-RE, but actual side-by-side installation and permission/authority collisions require device testing.
- `scripts/prepare-microhub-source.py` verifies all 26 expected files and 78 upstream namespace occurrences before making any changes. The pin and source archive are verified in CI. This is a preliminary namespace migration, not evidence that every service behaves correctly.
- HushFacebook's existing GmsCore patch addresses `app.revanced.android.gms` and `app.revanced` permissions and actions. **It will not discover or communicate with MicroHub as-is.** HubBook needs a separate, carefully tested opt-in routing patch. Do not enable H034 in the regular Google Play services build or change an installed HubBook's notification path automatically.
- A namespace-only adaptation of that patch would also break a known messaging path: its `GMS_ACTIONS` rewrite would target `app.microhub.android.c2dm.intent.REGISTER` and `UNREGISTER`, while the prepared MicroHub source manifest declares the Google action names for `PushRegisterService`, and its Kotlin handler compares against constants still set to those Google names. `scripts/audit-microhub-push-routing.py PREPARED_MICROHUB PINNED_HUSH` fails on these discrepancies. This is source-level evidence; the built manifests, other actions, reply/delivery paths, permissions and runtime need separate investigation. The guard tests only those two registration actions and its passing result would not prove push works. It is not yet integrated into a HubBook build pipeline, because no connected pipeline exists.
- The existing custom Facebook pipeline and Hush all-patches pipeline have not yet been safely combined. A Hush-only build is not a substitute for the requested custom HubBook build. The Hub settings entry and the approved glass interface remain unimplemented in the APK.
- Account login, Google check-in, cloud messaging registration, FCM/MQTT delivery, security alerts, package visibility, permission security, battery optimization, signing identity, and coexistence are all **unverified**. The service may not work at all for Facebook. Google-side behavior and API compatibility are outside this project’s control.
- A build signed with the standard Android debug key is for testing only. It cannot replace a differently signed installation, and should not be used with a real account or relied on for critical notifications. Never ask for or collect a user’s credentials.

## Build

The dedicated `MicroHub experimental build` workflow checks the source archive SHA-256, prepares the fork, builds a debug APK, verifies its signature and basic manifest metadata, and records a report. These are static/build checks, not on-device or push tests. A successful build is not a production release. Nothing in the regular HubBook build is changed by this workflow.

Before any release intended for real use: review all namespace-sensitive services and protected broadcasts, independently review signing and permissions, implement an opt-in HubBook routing variant, then test devices with and without Google Play services, including message and security-alert pushes. Offer a rollback path to the existing confirmed-opening HubBook build.
