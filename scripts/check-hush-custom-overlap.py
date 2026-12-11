#!/usr/bin/env python3
"""Detect custom method replacements that would remove Hush hooks."""
import importlib.util
import json
from pathlib import Path
import re
import sys

spec = importlib.util.spec_from_file_location('custom', Path(__file__).with_name('custom-facebook-patcher.py'))
custom = importlib.util.module_from_spec(spec)
spec.loader.exec_module(custom)
root, report = Path(sys.argv[1]), Path(sys.argv[2])
conflicts = []
checked = 0
for path in root.glob('smali*/**/*.smali'):
    text = path.read_text(encoding='utf-8', errors='replace')
    first = text.splitlines()[0] if text else ''
    for owner, name, signature in custom.BOOLEAN_FALSE_METHODS + custom.NULL_OBJECT_METHODS:
        if owner not in first:
            continue
        pattern = re.compile(r'(\.method[^\n]*\b' + re.escape(name + signature) + r'[^\n]*\n)(.*?)(\n\.end method)', re.DOTALL)
        for match in pattern.finditer(text):
            checked += 1
            if 'Lapp/morphe/' in match.group(2):
                conflicts.append({'owner': owner, 'method': name, 'signature': signature, 'path': str(path.relative_to(root))})
if not checked:
    raise SystemExit('Could not find any expected custom patch methods')
# Only the independently observed conflict has a documented resolution: keep
# the Hush hook and skip this one custom method replacement. Any new overlap is
# a build blocker, not an automatic exception.
allowed = ('LX/0ZTO;', 'A16', '(LX/01QY;)LX/01Hf;')
for item in conflicts:
    if (item['owner'], item['method'], item['signature']) != allowed:
        raise SystemExit('Unreviewed Hush/custom method conflict: ' + repr(item))
if len(conflicts) > 1:
    raise SystemExit('Duplicate Hush/custom overlap')
report.write_text(json.dumps({'checked': checked, 'conflicts': conflicts,
    'resolution': 'Preserve the Hush hook and skip each listed custom method replacement.'}, indent=2) + '\n')
print(f'Checked {checked} targeted methods; preserving {len(conflicts)} Hush hook(s)')
