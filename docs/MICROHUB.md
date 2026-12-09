# MicroHub experimental service

MicroHub is a proposed **fork of ReVanced GmsCore / microG**, not a new independent implementation of Google Play services. Its purpose is to explore a separately installable Play-services alternative for a future HubBook build. The current HubBook APK is not connected to it.

## Source and license

The build uses [ReVanced/GmsCore](https://github.com/ReVanced/GmsCore), pinned to commit `776a8fb7a3887fdee24df854b673dc79df5c9da7`, derived from [microG/GmsCore](https://github.com/microg/GmsCore). Both identify the core project as Apache-2.0; the upstream source also includes component-specific licenses, notices and bundled dependencies. Source and notices must accompany any distribution as applicable. No upstream source is vendored into this repository: the reproducible preparation script fetches the pinned upstream tarball and records the modifications.

## Experimental design

- Build the upstream `mapboxUser` service flavor, retaining upstream service code. Change the application/vendor namespace from `app.revanced` to `app.microhub`, and label the user flavor **MicroHub**.
- Intended app ID: `app.microhub.android.gms`. This is distinct from Google Play services and microG-RE, but actual side-by-side installation and permission/authority collisions require device testing.
- `scripts/prepare-microhub-source.py` verifies all 26 expected files and 78 upstream namespace occurrences before making any changes. The pin and source archive are verified in CI. This is a preliminary namespace migration, not evidence that every service behaves correctly.
- HushFacebook's existing GmsCore patch addresses `app.revanced.android.gms` and `app.revanced` permissions and actions. **It will not discover or communicate with MicroHub as-is.** HubBook needs a separate, carefully tested opt-in routing patch. Do not enable H034 in the regular Google Play services build or change an installed HubBook's notification path automatically.
- A namespace-only adaptation of that patch would also break a known messaging path: its `GMS_ACTIONS` rewrite would target `app.microhub.android.c2dm.intent.REGISTER` and `UNREGISTER`, while MicroHub declares the Google action names for `PushRegisterService`, and its Kotlin handler compares against constants still set to those Google names. The compiled APK's service and receiver declarations are recorded in `docs/MICROHUB_APK_ROUTING_AUDIT.md`. `scripts/audit-microhub-push-routing.py PREPARED_MICROHUB PINNED_HUSH` identifies this specific mismatch in a simple vendor substitution. Its passing result would not prove push works, and it is not integrated into a HubBook build pipeline.
- `scripts/prepare-hush-microhub-source.py` is a separate work-in-progress adaptation: it targets the MicroHub package and permissions but retains the source service's original Google messaging action names. The experimental Hush bundle workflow attempts to compile it. This is not an APK, not yet combined with the custom HubBook pipeline, and not proof that registration, replies, delivery, other service actions, security, or any device behavior works. It must not be enabled in the normal Google build.
- The existing custom Facebook pipeline and Hush all-patches pipeline have not yet been safely combined. A Hush-only build is not a substitute for the requested custom HubBook build. The Hub settings entry and the approved glass interface remain unimplemented in the APK.
- Account login, Google check-in, cloud messaging registration, FCM/MQTT delivery, security alerts, package visibility, permission security, battery optimization, signing identity, and coexistence are all **unverified**. The service may not work at all for Facebook. Google-side behavior and API compatibility are outside this project’s control.
- A build signed with the standard Android debug key is for testing only. It cannot replace a differently signed installation, and should not be used with a real account or relied on for critical notifications. Never ask for or collect a user’s credentials.

## Build

The dedicated `MicroHub experimental build` workflow checks the source archive SHA-256, prepares the fork, builds a debug APK, verifies its signature and basic manifest metadata, and records a report. These are static/build checks, not on-device or push tests. A successful build is not a production release. Nothing in the regular HubBook build is changed by this workflow.

Before any release intended for real use: review all namespace-sensitive services and protected broadcasts, independently review signing and permissions, implement an opt-in HubBook routing variant, then test devices with and without Google Play services, including message and security-alert pushes. Offer a rollback path to the existing confirmed-opening HubBook build.
