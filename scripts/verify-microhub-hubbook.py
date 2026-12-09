#!/usr/bin/env python3
"""Narrow static checks on a signed, code-only decoded experimental HubBook."""
import json
from pathlib import Path
import sys

from facebook_binary_manifest import BinaryManifest, CONTACT_CALENDAR_PERMISSIONS

root, report = Path(sys.argv[1]), Path(sys.argv[2])
manifest = BinaryManifest((root / 'AndroidManifest.xml').read_bytes())

def attr(node, name):
    try:
        index = manifest.pool.index(name)
    except ValueError:
        return None
    item = node.attribute(index, manifest.android_namespace)
    return manifest._attribute_value(item) if item else None

permissions = {attr(node, 'name') for node in manifest.nodes if node.tag == 'uses-permission'}
missing = CONTACT_CALENDAR_PERMISSIONS - permissions
if missing:
    raise SystemExit('Missing contact/calendar permissions: ' + repr(sorted(missing)))
if 'app.microhub.android.c2dm.permission.RECEIVE' not in permissions:
    raise SystemExit('MicroHub C2DM receive permission is missing')
for suffix in ('permission.prod.FB_APP_COMMUNICATION', 'receiver.permission.ACCESS'):
    old = 'app.hushfacebook.' + suffix
    expected = 'com.facebook.hub_' + old
    declared = [n for n in manifest.nodes if n.tag == 'permission' and attr(n, 'name') == expected]
    if len(declared) != 1 or any(manifest._attribute_value(a) == old for n in manifest.nodes for a in n.attributes):
        raise SystemExit('Hush clone permission not uniquely rewritten: ' + old)
query = [n for n in manifest.nodes if n.tag == 'package' and attr(n, 'name') == 'app.microhub.android.gms']
if not query:
    raise SystemExit('MicroHub package visibility query is missing')
metadata = [n for n in manifest.nodes if n.tag == 'meta-data' and attr(n, 'name') == 'app.microhub.android.gms.SPOOFED_PACKAGE_SIGNATURE']
if not metadata:
    raise SystemExit('MicroHub signature metadata is missing')
providers = [attr(n, 'authorities') for n in manifest.nodes if n.tag == 'provider']
if not any(isinstance(v, str) and 'com.facebook.hub.ClientMessagePushDedupInfoProvider' in v for v in providers):
    raise SystemExit('Cloned push dedup provider is missing')

def one(relative):
    files = list(root.glob('smali*/' + relative))
    if len(files) != 1:
        raise SystemExit(f'Expected one {relative}; found {len(files)}')
    return files[0].read_text(encoding='utf-8')

extension = one('app/morphe/extension/facebook/misc/GmsCore.smali')
if '"app.microhub.android.gms"' not in extension:
    raise SystemExit('Hush extension does not identify MicroHub')
row = one('app/morphe/extension/facebook/menu/MenuSettingsRow.smali')
if '"Hub"' not in row:
    raise SystemExit('Hub settings row literal is missing')
for relative, expected in [('X/085T.smali', 2), ('com/facebook/messaging/push/dedup/provider/ClientMessagePushDedupInfoProvider$Impl.smali', 1)]:
    text = one(relative)
    if 'com.facebook.katana.ClientMessagePushDedupInfoProvider' in text or text.count('com.facebook.hub.ClientMessagePushDedupInfoProvider') != expected:
        raise SystemExit('Unexpected cloned push dedup route: ' + relative)
report.write_text(json.dumps({'microhubPackageQuery': True, 'microhubExtensionPackage': True,
    'microhubReceivePermission': True, 'spoofedSignatureMetadata': True,
    'preservedContactsCalendar': sorted(CONTACT_CALENDAR_PERMISSIONS), 'hubRowLiteral': True,
    'dedupProviderRoute': True, 'runtimeValidated': False,
    'warning': 'Static checks only: registration, message delivery, security and login are not established.'}, indent=2) + '\n')
print('Passed narrow compiled manifest and smali checks; device behavior remains unverified')
