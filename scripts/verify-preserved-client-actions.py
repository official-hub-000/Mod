#!/usr/bin/env python3
"""Check 11 version-specific client methods in a decoded experimental HubBook.

This checks literal selection, not package scoping, security or runtime behavior.
"""
import importlib.util
from pathlib import Path
import re
import sys

TARGETS = {
    'com.google.android.gms.auth.api.credentials.service.START': 'X/13xM.smali',
    'com.google.android.gms.auth.api.identity.service.authorization.START': 'X/13xS.smali',
    'com.google.android.gms.auth.api.identity.service.signin.START': 'X/13xR.smali',
    'com.google.android.gms.auth.api.signin.service.START': 'X/13xO.smali',
    'com.google.android.gms.auth.blockstore.service.START': 'X/06eb.smali',
    'com.google.android.gms.auth.service.START': 'X/13xQ.smali',
    'com.google.android.gms.location.places.GeoDataApi': 'X/13xL.smali',
    'com.google.android.gms.location.places.PlaceDetectionApi': 'X/13xK.smali',
    'com.google.android.gms.safetynet.service.START': 'X/13xN.smali',
    'com.google.android.gms.signin.service.START': 'X/13xU.smali',
    'com.google.android.gms.auth.api.phone.service.SmsRetrieverApiService.START': 'X/13xE.smali',
}
METHOD = re.compile(r'^\.method public final A08\(\)Ljava/lang/String;\n(.*?)^\.end method$', re.M | re.S)


def verify(root: Path) -> int:
    for action, relative in TARGETS.items():
        files = list(root.glob('smali*/' + relative))
        if len(files) != 1:
            raise ValueError(f'Expected one {relative}, found {len(files)}')
        text = files[0].read_text(encoding='utf-8')
        methods = METHOD.findall(text)
        if len(methods) != 1 or methods[0].count('"' + action + '"') != 1:
            raise ValueError(f'Unexpected client action in {relative}: expected {action}')
        rewritten = 'app.microhub' + action.removeprefix('com.google')
        if '"' + rewritten + '"' in text:
            raise ValueError(f'Stale rewritten action in {relative}: {rewritten}')
    return len(TARGETS)


def main() -> None:
    if len(sys.argv) != 2:
        raise SystemExit('Usage: verify-preserved-client-actions.py DECODED_HUBBOOK')
    spec = importlib.util.spec_from_file_location('prepare', Path(__file__).with_name('prepare-hush-microhub-source.py'))
    prepare = importlib.util.module_from_spec(spec)
    spec.loader.exec_module(prepare)
    if set(TARGETS) != set(prepare.ORIGINAL_SERVICE_ACTIONS):
        raise SystemExit('Adaptation and compiled client targets differ')
    count = verify(Path(sys.argv[1]))
    print(f'Checked {count} client literals; actual routing, security and runtime behavior unverified')


if __name__ == '__main__':
    main()
