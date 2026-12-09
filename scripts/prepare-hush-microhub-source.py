#!/usr/bin/env python3
"""Prepare a WIP MicroHub-specific Hush patch bundle from the pinned Hush source.

This preserves the service's original messaging action names while routing
package and permissions to MicroHub. It does not establish push compatibility,
combine Hush with the custom pipeline, or modify the standard Google build.
"""
from __future__ import annotations
import argparse
import hashlib
import json
from pathlib import Path

PATCH = 'patches/src/main/kotlin/app/morphe/patches/facebook/misc/gmscore/GmsCoreSupportPatch.kt'
EXTENSION = 'extensions/facebook/src/main/java/app/morphe/extension/facebook/misc/GmsCore.java'


def replace_once(text: str, old: str, new: str, name: str) -> str:
    count = text.count(old)
    if count != 1:
        raise ValueError(f'{name}: expected one matching source anchor, found {count}')
    return text.replace(old, new, 1)


def prepare(root: Path, report: Path) -> None:
    paths = [root / PATCH, root / EXTENSION]
    originals = [p.read_text(encoding='utf-8') for p in paths]
    kotlin = originals[0]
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
    new_loop = '''// MicroHub's service declares and handles these original Google action names.
    // Keep them unchanged in Facebook; this is an experimental source adaptation.
    val unchangedMessagingActions = setOf(
        "com.google.android.c2dm.intent.RECEIVE", "com.google.android.c2dm.intent.REGISTER",
        "com.google.android.c2dm.intent.UNREGISTER", "com.google.android.gcm.intent.SEND",
        "com.google.iid.TOKEN_REQUEST",
    )
    for (text in GMS_PERMISSIONS + GMS_ACTIONS + GMS_AUTHORITIES) {
        if (text !in unchangedMessagingActions) put(text, GMS_CORE_VENDOR + text.removePrefix(GOOGLE_VENDOR))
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
        'notes': 'WIP Hush source adaptation; custom HubBook integration and messaging are not validated.',
        'changes': changes}, indent=2) + '\n', encoding='utf-8')


def main() -> None:
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument('source', type=Path)
    parser.add_argument('report', type=Path)
    args = parser.parse_args()
    prepare(args.source, args.report)


if __name__ == '__main__':
    main()
