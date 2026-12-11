#!/usr/bin/env python3
"""Fail closed on the known Hush/MicroHub C2DM registration mismatch.

This is a source-level guard, not proof of an APK or of notification delivery.
Run against the pinned prepared MicroHub tree and pinned HushFacebook tree.
"""
import argparse
import pathlib
import re
import sys
import xml.etree.ElementTree as ET

ANDROID_NAME = '{http://schemas.android.com/apk/res/android}name'
BASE = 'com.google.android.c2dm.intent.'
MICRO = 'app.microhub.android.c2dm.intent.'


def audit(microhub: pathlib.Path, hush: pathlib.Path) -> list[str]:
    manifest = microhub / 'play-services-core/src/main/AndroidManifest.xml'
    constants = microhub / 'play-services-basement/src/main/java/org/microg/gms/gcm/GcmConstants.java'
    service = microhub / 'play-services-core/src/main/kotlin/org/microg/gms/gcm/PushRegisterService.kt'
    patch = hush / 'patches/src/main/kotlin/app/morphe/patches/facebook/misc/gmscore/GmsCoreSupportPatch.kt'
    m = ET.parse(manifest).getroot()
    source = constants.read_text(encoding='utf-8')
    handler = service.read_text(encoding='utf-8')
    hush_source = patch.read_text(encoding='utf-8')
    errors = []
    if not re.search(r'for \(text in GMS_PERMISSIONS \+ GMS_ACTIONS \+ GMS_AUTHORITIES\) put\(text, GMS_CORE_VENDOR \+ text.removePrefix\(GOOGLE_VENDOR\)\)', hush_source):
        errors.append('Hush rewrite logic changed; re-audit the patch before use')
    app = m.find('application')
    if app is None:
        return errors + ['MicroHub manifest has no application']
    node = next((n for n in app.findall('service') if n.get(ANDROID_NAME) == 'org.microg.gms.gcm.PushRegisterService'), None)
    if node is None:
        return errors + ['MicroHub push registration service is missing']
    actions = {n.get(ANDROID_NAME) for n in node.findall('./intent-filter/action')}
    for suffix in ('REGISTER', 'UNREGISTER'):
        old, new = BASE + suffix, MICRO + suffix
        if f'"{old}"' not in hush_source:
            errors.append(f'Hush no longer lists {old}; review its routing')
        if new not in actions:
            errors.append(f'MicroHub service does not declare routed action {new} in its source manifest')
        match = re.search(r'\bACTION_C2DM_' + suffix + r'\s*=\s*"([^"]+)"', source)
        if not match:
            errors.append(f'Cannot find ACTION_C2DM_{suffix} constant')
        elif match.group(1) != new:
            errors.append(f'MicroHub handler constant ACTION_C2DM_{suffix} is {match.group(1)}, not {new}')
        if f'ACTION_C2DM_{suffix} == intent.action' not in handler:
            errors.append(f'Cannot verify service handling for ACTION_C2DM_{suffix}')
    return errors


def main() -> int:
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument('microhub', type=pathlib.Path)
    parser.add_argument('hush', type=pathlib.Path)
    args = parser.parse_args()
    try:
        errors = audit(args.microhub, args.hush)
    except (OSError, ET.ParseError) as exc:
        print(f'FAIL: could not inspect source: {exc}', file=sys.stderr)
        return 2
    if errors:
        for error in errors:
            print('FAIL:', error)
        print('Do not ship a connected build until routing, resulting manifests, delivery, and security are independently verified.')
        return 1
    print('PASS: these two source-level registration checks match; this does not establish runtime push compatibility.')
    return 0


if __name__ == '__main__':
    sys.exit(main())
