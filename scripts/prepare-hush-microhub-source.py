#!/usr/bin/env python3
"""Prepare a WIP MicroHub-specific Hush patch bundle from the pinned Hush source.

This preserves the service's original messaging and selected service action
names while routing package and permissions to MicroHub. It does not establish
runtime or security compatibility or modify the standard Google build.
"""
from __future__ import annotations
import argparse
import hashlib
import json
from pathlib import Path

PATCH = 'patches/src/main/kotlin/app/morphe/patches/facebook/misc/gmscore/GmsCoreSupportPatch.kt'
EXTENSION = 'extensions/facebook/src/main/java/app/morphe/extension/facebook/misc/GmsCore.java'

# Compiled release audit 48393006497 found these exact client service action
# literals rewritten while the paired MicroHub APK declares their Google names.
# Preserve only these reviewed names, not all Google actions. Declaration alone
# does not prove implementation, permission compatibility, or successful calls.
ORIGINAL_SERVICE_ACTIONS = (
    'com.google.android.gms.auth.api.credentials.service.START',
    'com.google.android.gms.auth.api.identity.service.authorization.START',
    'com.google.android.gms.auth.api.identity.service.signin.START',
    'com.google.android.gms.auth.api.signin.service.START',
    'com.google.android.gms.auth.blockstore.service.START',
    'com.google.android.gms.auth.service.START',
    'com.google.android.gms.location.places.GeoDataApi',
    'com.google.android.gms.location.places.PlaceDetectionApi',
    'com.google.android.gms.safetynet.service.START',
    'com.google.android.gms.signin.service.START',
    'com.google.android.gms.auth.api.phone.service.SmsRetrieverApiService.START',
)


def replace_once(text: str, old: str, new: str, name: str) -> str:
    count = text.count(old)
    if count != 1:
        raise ValueError(f'{name}: expected one matching source anchor, found {count}')
    return text.replace(old, new, 1)


def prepare(root: Path, report: Path) -> None:
    paths = [root / PATCH, root / EXTENSION]
    originals = [p.read_text(encoding='utf-8') for p in paths]
    kotlin = originals[0]
    for action in ORIGINAL_SERVICE_ACTIONS:
        if kotlin.count('"' + action + '"') != 1:
            raise ValueError(f'Expected exactly one pinned service action: {action}')
    for name in ('GMS_CORE_PACKAGE', 'GMS_CORE_VENDOR', 'GMS_CORE_C2DM', 'SPOOFED_SIGNATURE_METADATA'):
        import re
        pattern = r'(internal const val ' + name + r' = ")app\.revanced([^"]*"\s*)'
        kotlin, count = re.subn(pattern, r'\1app.microhub\2', kotlin)
        if count != 1:
            raise ValueError(f'{name}: expected exactly one vendor constant')
    kotlin = replace_once(kotlin, 'internal const val GOOGLE_C2DM = "com.google.android.c2dm."',
        'internal const val GOOGLE_C2DM = "com.google.android.c2dm.permission."', 'Google permission prefix')
    kotlin = replace_once(kotlin, 'internal const val GMS_CORE_C2DM = "app.microhub.android.c2dm."',
        'internal const val GMS_CORE_C2DM = "app.microhub.android.c2dm.permission."', 'MicroHub permission prefix')
    old_loop = 'for (text in GMS_PERMISSIONS + GMS_ACTIONS + GMS_AUTHORITIES) put(text, GMS_CORE_VENDOR + text.removePrefix(GOOGLE_VENDOR))'
    # The first five preserve the messaging actions. The additional narrowly
    # reviewed client service actions are declared under their original names in
    # the compiled paired MicroHub. This does not prove those APIs work.
    action_lines = '\n'.join(f'        "{action}",' for action in ORIGINAL_SERVICE_ACTIONS)
    new_loop = '''// Preserve selected original action names declared by the paired MicroHub APK.
    // Experimental: declarations do not guarantee implementation or security.
    val unchangedActions = setOf(
        "com.google.android.c2dm.intent.RECEIVE", "com.google.android.c2dm.intent.REGISTER",
        "com.google.android.c2dm.intent.UNREGISTER", "com.google.android.gcm.intent.SEND",
        "com.google.iid.TOKEN_REQUEST",
''' + action_lines + '''
    )
    for (text in GMS_PERMISSIONS + GMS_ACTIONS + GMS_AUTHORITIES) {
        if (text !in unchangedActions) put(text, GMS_CORE_VENDOR + text.removePrefix(GOOGLE_VENDOR))
    }'''
    kotlin = replace_once(kotlin, old_loop, new_loop, 'rewrite loop')
    kotlin = replace_once(kotlin, '    val fields = mutableListOf<GmsCoreField>()\n    for (owner in classes)',
        '    val fields = mutableListOf<GmsCoreField>()\n    val seenConstants = mutableSetOf<String>()\n    for (owner in classes)', 'plan constants')
    kotlin = replace_once(kotlin,
        '                if (instruction.opcode != Opcode.CONST_STRING && instruction.opcode != Opcode.CONST_STRING_JUMBO) return@forEachIndexed\n                gmsCoreText(text)?.let',
        '                if (instruction.opcode != Opcode.CONST_STRING && instruction.opcode != Opcode.CONST_STRING_JUMBO) return@forEachIndexed\n                seenConstants += text\n                gmsCoreText(text)?.let', 'collect constants')
    kotlin = replace_once(kotlin,
        '    val rewritten = texts.map { text -> text.method.texts()[text.index] }.toSet()\n    GMS_CORE_REQUIRED_TEXTS.firstOrNull { it !in rewritten }',
        '    GMS_CORE_REQUIRED_TEXTS.firstOrNull { it !in seenConstants }', 'required constants')
    java = replace_once(originals[1], 'static final String PACKAGE = "app.revanced.android.gms";',
        'static final String PACKAGE = "app.microhub.android.gms";', 'extension package')
    changes = []
    for path, old, new in zip(paths, originals, (kotlin, java)):
        changes.append({'file': str(path.relative_to(root)), 'beforeSha256': hashlib.sha256(old.encode()).hexdigest(), 'afterSha256': hashlib.sha256(new.encode()).hexdigest()})
    # Only write after all anchors have passed.
    for path, new in zip(paths, (kotlin, java)):
        path.write_text(new, encoding='utf-8')
    report.parent.mkdir(parents=True, exist_ok=True)
    report.write_text(json.dumps({'upstreamCommit': '9e4596668354b003da0dccfa38da300e21a6f19a',
        'experimental': True, 'apkBuilt': False, 'runtimeVerified': False,
        'notes': 'Experimental service action routing; declared actions are not proof of implementation, security, login, or messaging.',
        'preservedAdditionalServiceActions': list(ORIGINAL_SERVICE_ACTIONS),
        'changes': changes}, indent=2) + '\n', encoding='utf-8')


def main() -> None:
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument('source', type=Path)
    parser.add_argument('report', type=Path)
    args = parser.parse_args()
    prepare(args.source, args.report)


if __name__ == '__main__':
    main()
