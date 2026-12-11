#!/usr/bin/env python3
"""Fail closed on narrow Google/messaging regressions in a combined HubBook.

Compared manifest declarations and bytecode literals are static checks, not
proof of service accessibility, push delivery, security alerts, or login.
"""
import argparse
import json
from pathlib import Path
import zipfile
from facebook_binary_manifest import BinaryManifest, CONTACT_CALENDAR_PERMISSIONS

COMPONENT_TAGS = {'activity', 'activity-alias', 'service', 'receiver', 'provider'}
PUSH_MARKERS = ('fcm', 'firebase.messaging', 'mqtt', 'com.facebook.push.')


def attr(manifest, node, name):
    index = manifest.pool.index(name)
    item = node.attribute(index, manifest.android_namespace)
    return manifest._attribute_value(item) if item else None


def snapshot(manifest):
    permissions, actions, components, raw_values = set(), set(), {}, set()
    for node in manifest.nodes:
        for value in (manifest._attribute_value(a) for a in node.attributes):
            if isinstance(value, str):
                raw_values.add(value)
        name = attr(manifest, node, 'name')
        if node.tag == 'uses-permission' and isinstance(name, str):
            permissions.add(name)
        if node.tag == 'action' and isinstance(name, str) and name.startswith(('com.google.android.c2dm.', 'com.google.android.gms.', 'com.google.iid.')):
            actions.add(name)
        if node.tag in COMPONENT_TAGS and isinstance(name, str):
            low = name.lower()
            if any(token in low for token in PUSH_MARKERS) and not low.startswith('com.facebook.push.adm.'):
                key = (node.tag, name)
                if key in components:
                    raise ValueError(f'duplicate protected component {key}')
                components[key] = attr(manifest, node, 'enabled')
    return {'permissions': permissions, 'actions': actions, 'components': components, 'values': raw_values}


def compare(original, built):
    if not original['components']:
        raise ValueError('original manifest has no identified push components')
    if not original['actions']:
        raise ValueError('original manifest has no identified Google messaging actions')
    missing = CONTACT_CALENDAR_PERMISSIONS - built['permissions']
    if missing:
        raise ValueError(f'missing contacts/calendar permissions: {sorted(missing)}')
    messaging_permissions = {p for p in original['permissions'] if p.startswith(('com.google.android.c2dm.', 'com.google.android.gms.')) and p != 'com.google.android.gms.permission.AD_ID'}
    missing = messaging_permissions - built['permissions']
    if missing:
        raise ValueError(f'Google permissions changed: {sorted(missing)}')
    missing = original['actions'] - built['actions']
    if missing:
        raise ValueError(f'Google action declarations missing: {sorted(missing)}')
    for key, was_enabled in original['components'].items():
        if key not in built['components'] or built['components'][key] != was_enabled:
            raise ValueError(f'push component missing or enabled state changed: {key}')
    if any(v.startswith(('app.microhub.', 'app.revanced.android.gms')) for v in built['values']):
        raise ValueError('MicroHub or GmsCore manifest routing found in Google variant')
    return {'protectedPushComponents': len(original['components']), 'googleActionsPreserved': sorted(original['actions']),
            'googlePermissionsPreserved': sorted(messaging_permissions),
            'preservedContactsCalendar': sorted(CONTACT_CALENDAR_PERMISSIONS), 'runtimeValidated': False,
            'warning': 'Manifest comparison only: delivery, security, login and runtime behavior are unverified.'}


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument('original_base_apk', type=Path)
    parser.add_argument('decoded', type=Path)
    parser.add_argument('report', type=Path)
    args = parser.parse_args()
    with zipfile.ZipFile(args.original_base_apk) as apk:
        original = snapshot(BinaryManifest(apk.read('AndroidManifest.xml')))
    built = snapshot(BinaryManifest((args.decoded / 'AndroidManifest.xml').read_bytes()))
    result = compare(original, built)
    args.report.write_text(json.dumps(result, indent=2) + '\n', encoding='utf-8')
    print('Google manifest preservation checks passed; device behavior remains unverified')


if __name__ == '__main__':
    main()
