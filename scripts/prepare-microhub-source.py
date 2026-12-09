#!/usr/bin/env python3
"""Prepare an experimental MicroHub fork from the pinned ReVanced GmsCore tree.

This changes the Android vendor namespace and launcher label, not the underlying
microG service implementations. HubBook must be patched separately to speak the
new namespace. The result is NOT a proven Play services or push replacement.
"""
from __future__ import annotations
import argparse
import hashlib
import json
from pathlib import Path

OLD = 'app.revanced'
NEW = 'app.microhub'
# Inventory verified against upstream 776a8fb7a3887fdee24df854b673dc79df5c9da7.
EXPECTED = {
    'play-services-ads-identifier/core/src/main/kotlin/org/microg/gms/ads/identifier/AdvertisingIdService.kt': 1,
    'play-services-ads-lite/src/main/AndroidManifest.xml': 1,
    'play-services-auth-api-phone/src/main/java/com/google/android/gms/auth/api/phone/SmsRetriever.java': 1,
    'play-services-base/core/src/main/java/org/microg/gms/common/PackageUtils.java': 1,
    'play-services-base/src/main/java/org/microg/gms/common/MultiConnectionKeeper.java': 1,
    'play-services-basement/src/main/java/org/microg/gms/auth/AuthConstants.java': 1,
    'play-services-basement/src/main/java/org/microg/gms/common/Constants.java': 1,
    'play-services-basement/src/main/java/org/microg/gms/gcm/GcmConstants.java': 3,
    'play-services-core/build.gradle': 6,
    'play-services-core/src/main/AndroidManifest.xml': 42,
    'play-services-core/src/main/java/com/google/android/gms/auth/TokenActivity.java': 1,
    'play-services-core/src/main/java/org/microg/gms/auth/login/LoginActivity.java': 2,
    'play-services-core/src/main/java/org/microg/gms/gservices/GServices.java': 3,
    'play-services-core/src/main/java/org/microg/gms/gservices/GServicesProvider.java': 1,
    'play-services-core/src/main/res/xml/authenticator.xml': 1,
    'play-services-core/src/main/res/xml/contact_syncadapter.xml': 1,
    'play-services-gcm/src/main/AndroidManifest.xml': 1,
    'play-services-gcm/src/main/java/com/google/android/gms/gcm/GcmReceiver.java': 1,
    'play-services-iid/src/main/AndroidManifest.xml': 1,
    'play-services-nearby/core/package/src/main/AndroidManifest.xml': 1,
    'play-services-nearby/core/src/main/AndroidManifest.xml': 1,
    'play-services-nearby/core/src/main/kotlin/org/microg/gms/nearby/exposurenotification/Constants.kt': 1,
    'play-services-nearby/src/main/AndroidManifest.xml': 1,
    'play-services-nearby/src/main/java/com/google/android/gms/nearby/exposurenotification/ExposureNotificationClient.java': 1,
    'vending-app/src/main/AndroidManifest.xml': 2,
    'vending-app/src/main/java/org/microg/vending/billing/GServices.kt': 1,
}


def prepare(root: Path, report_path: Path) -> None:
    if not root.is_dir():
        raise ValueError('source root does not exist')
    found, original = {}, {}
    for path in sorted(root.rglob('*')):
        if not path.is_file() or '.git' in path.relative_to(root).parts:
            continue
        try:
            text = path.read_text(encoding='utf-8')
        except UnicodeError:
            continue
        if OLD in text:
            rel = path.relative_to(root).as_posix()
            found[rel] = text.count(OLD)
            original[rel] = text
    if found != EXPECTED:
        raise ValueError('upstream vendor inventory differs; refusing to edit: ' + json.dumps({'expected': EXPECTED, 'found': found}, sort_keys=True))
    gradle = 'play-services-core/build.gradle'
    old_label = 'manifestPlaceholders = [appLabel: "@string/limited_services_app_name"]'
    if original[gradle].count(old_label) != 1:
        raise ValueError('expected exactly one user flavor app label')

    changes = []
    for rel, text in original.items():
        updated = text.replace(OLD, NEW)
        if rel == gradle:
            updated = updated.replace(old_label, 'manifestPlaceholders = [appLabel: "MicroHub"]')
        changes.append({'file': rel, 'replacements': found[rel],
                        'beforeSha256': hashlib.sha256(text.encode()).hexdigest(),
                        'afterSha256': hashlib.sha256(updated.encode()).hexdigest()})
        (root / rel).write_text(updated, encoding='utf-8')
    report = {'upstreamCommit': '776a8fb7a3887fdee24df854b673dc79df5c9da7',
              'applicationId': 'app.microhub.android.gms', 'label': 'MicroHub',
              'oldVendor': OLD, 'newVendor': NEW, 'files': changes,
              'runtimeVerified': False, 'hubbookIntegration': False}
    report_path.parent.mkdir(parents=True, exist_ok=True)
    report_path.write_text(json.dumps(report, indent=2) + '\n', encoding='utf-8')
    print(f'Prepared {len(changes)} files and {sum(found.values())} namespace replacements; HubBook integration remains unverified.')


def main() -> None:
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument('source', type=Path)
    parser.add_argument('report', type=Path)
    args = parser.parse_args()
    prepare(args.source, args.report)

if __name__ == '__main__':
    main()
