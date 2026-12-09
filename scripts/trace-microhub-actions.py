#!/usr/bin/env python3
"""Extract bounded smali context for action literals found by the action audit."""
import argparse
import json
from pathlib import Path

p = argparse.ArgumentParser(description=__doc__)
p.add_argument('report', type=Path)
p.add_argument('decoded', type=Path)
p.add_argument('output', type=Path)
args = p.parse_args()
audit = json.loads(args.report.read_text())
need = {r['hubbookLiteral'] for r in audit['actions'] if not r['targetDeclared']}
found = {s: [] for s in need}
for path in args.decoded.glob('smali*/**/*.smali'):
    if '/app/morphe/' in path.as_posix():
        continue
    text = path.read_text(encoding='utf-8')
    matches = [s for s in need if '"' + s + '"' in text]
    if not matches:
        continue
    lines = text.splitlines()
    for i, line in enumerate(lines):
        for action in matches:
            if '"' + action + '"' in line:
                method = next((lines[j].strip() for j in range(i, -1, -1) if lines[j].startswith('.method ') or lines[j].startswith('.end method')), '')
                found[action].append({'file': str(path.relative_to(args.decoded)), 'method': method,
                                      'line': i + 1, 'context': '\n'.join(lines[max(0, i-8):min(len(lines), i+16)])})
if any(not matches for matches in found.values()):
    raise SystemExit('Some audited literals were not found')
args.output.write_text(json.dumps(found, indent=2) + '\n', encoding='utf-8')
