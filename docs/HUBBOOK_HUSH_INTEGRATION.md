# HubBook + HushFacebook integration status

The user selected all 132 HushFacebook v0.27.0 patches as **features to include**, with a settings entry named **Hub**. The experimental combined MicroHub HubBook build reports 129 Hush patches applied, with the Hush clone replaced by the custom clone and Material You and AMOLED excluded to preserve original resource values. It also includes the existing custom modifications and a Hub row literal. These are static build results, not proof of runtime behavior; see `MICROHUB_COMBINED_SUMMARY.md` and `MICROHUB_HUBBOOK_BUILD_RESULT.md`. The regular Google Play services build is unchanged.

## Non-negotiable existing requirements

- Keep the custom Facebook checklist and its existing patches; never substitute a Hush-only build for them.
- Keep contacts and calendar permissions (custom items 49–50 remain skipped).
- Preserve FCM/MQTT message delivery and security-alert pushes; use package `com.facebook.hub`, label `HubBook`, and support coexistence with stock Facebook.
- Keep original Facebook resource configurations and bytes except explicitly verified changes; avoid Apktool resource recompilation. A standalone signed APK must include the required density resources.
- The glass iOS-inspired UI remains a mockup, not a completed redesign.

## Known integration conflicts

1. H034 **GmsCore support** changes push registration from Google Play services to microG-RE. Upstream explicitly warns that push stops when microG-RE is absent. This conflicts with the existing push-preservation requirement and cannot simply be included for everyone. Investigate an opt-in device-specific build or a safe runtime choice; do not silently disable normal FCM delivery.
2. H016 **Clone install** defaults to `com.facebook.katana.hush` and `Facebook Clone`, not the required HubBook values. H072 may also change the app name. Patch options and provider/permission routing must be reconciled with the existing clone and validated; do not apply two independent clone systems blindly.
3. H021 **Disable Play Store updates** changes the version code and can prevent other builds from updating it. The signing key must be the same as the installed HubBook to update without uninstalling; otherwise an uninstall may remove app data. Verify identity before distributing a purported update.
4. H082 **Material You theme** changes colors immediately; H001 AMOLED and other appearance choices can also conflict with the approved glass design. Installable patch vs. enabled runtime switch are different things; mutually exclusive options need clear defaults and controls.
5. Upstream declares version name `589.0.0.103.55` but architecture codes `707827137` and `707827136`, whereas the source APKM is `707827135`. An earlier force-patched Hush-only output was not a validated replacement for HubBook. A successful patch report does not prove runtime compatibility.
6. Merging a Hush-patched APK with the custom pipeline could change resource tables or invalidate existing code anchors. Resource comparisons, exact patch reports, signatures and on-device testing are required before publishing.

## Hub settings entry

Upstream's `MenuSettingsRow.withRow` supplies the localized text for a Settings and privacy row; `onTap` identifies the row by ID, not its label. `scripts/rename-hush-menu-entry.py` is a narrow, fail-closed **prototype** that renames that one literal to `Hub` in an Apktool code-only decode already containing this Hush hook. It does not create the Hush settings UI, patch an APK, alter click routing, or guarantee runtime success. It has been tested against synthetic smali only, not an actual Hush-patched APK. The launcher shortcut and other upstream branding are intentionally not renamed. Upstream retains its copyright and GPL-3.0 licensing obligations.

## Required verification before a release

1. Produce a combined candidate, with explicitly recorded patch names, options and any exclusions. Stop on failed patches or mismatched anchors.
2. Verify the merged APK's manifest, resource configurations, split resources, signatures, package, label, permissions, provider routing and compatibility with the current signer.
3. Confirm the Hub row appears and opens the settings on a device. Check startup and stock-app coexistence, notifications and security alerts, plus message delivery over FCM/MQTT. Test representative feature switches and conflicting visual settings.
4. Report each patch as applied, excluded, failed, or unverified; do not call an untested feature operational.
