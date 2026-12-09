#!/usr/bin/env python3
"""Refuse to replace a custom-targeted method that contains a Hush hook."""
import importlib.util
from pathlib import Path
import re
import sys

spec = importlib.util.spec_from_file_location('custom', Path(__file__).with_name('custom-facebook-patcher.py'))
custom = importlib.util.module_from_spec(spec)
spec.loader.exec_module(custom)
root = Path(sys.argv[1])
conflicts = []
checked = 0
for path in root.glob('smali*/**/*.smali'):
    # Most classes are irrelevant. Read each candidate at most once.
    text = path.read_text(encoding='utf-8', errors='replace')
    first = text.splitlines()[0] if text else ''
    for owner, name, signature in custom.BOOLEAN_FALSE_METHODS + custom.NULL_OBJECT_METHODS:
        if owner not in first:
            continue
        pattern = re.compile(r'(\.method[^\n]*\b' + re.escape(name + signature) + r'[^\n]*\n)(.*?)(\n\.end method)', re.DOTALL)
        for match in pattern.finditer(text):
            checked += 1
            if 'Lapp/morphe/' in match.group(2):
                conflicts.append(f'{path}: {owner}->{name}{signature}')
if not checked:
    raise SystemExit('Could not find any expected custom patch methods')
if conflicts:
    raise SystemExit('Custom method replacement would delete Hush hooks:\n' + '\n'.join(conflicts))
print(f'Checked {checked} targeted methods; none contain an app/morphe hook')
