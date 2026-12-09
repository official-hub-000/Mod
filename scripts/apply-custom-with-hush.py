#!/usr/bin/env python3
"""Run the custom patcher, preserving the specifically audited Hush overlap."""
import importlib.util
import json
from pathlib import Path
import sys

if len(sys.argv) != 4:
    raise SystemExit('Usage: apply-custom-with-hush.py DECODED_APK OUTPUT_DIR OVERLAP_JSON')
root, out, overlap_path = map(Path, sys.argv[1:])
conflicts = json.loads(overlap_path.read_text())['conflicts']
allowed = ('LX/0ZTO;', 'A16', '(LX/01QY;)LX/01Hf;')
blocked = {(x['owner'], x['method'], x['signature']) for x in conflicts}
if blocked - {allowed} or len(blocked) != len(conflicts):
    raise SystemExit('Unexpected method exception')
spec = importlib.util.spec_from_file_location('custom', Path(__file__).with_name('custom-facebook-patcher.py'))
custom = importlib.util.module_from_spec(spec)
spec.loader.exec_module(custom)
custom.BOOLEAN_FALSE_METHODS = tuple(x for x in custom.BOOLEAN_FALSE_METHODS if x not in blocked)
custom.NULL_OBJECT_METHODS = tuple(x for x in custom.NULL_OBJECT_METHODS if x not in blocked)
sys.argv = ['custom-facebook-patcher.py', str(root), str(out), 'com.facebook.hub', 'HubBook']
custom.main()
p = out / 'custom-patch-report.json'
report = json.loads(p.read_text())
report['hushPatchesApplied'] = 131
report['hushExcluded'] = ['Clone install under another package name (custom clone used instead)']
report['customMethodsSkippedToPreserveHush'] = conflicts
if conflicts:
    module = next(m for m in report['modules'] if m['number'] == 2)
    if module['status'] == 'applied':
        module['status'] = 'partial'
    counts = {}
    for m in report['modules']:
        counts[m['status']] = counts.get(m['status'], 0) + 1
    report['statusCounts'] = counts
p.write_text(json.dumps(report, indent=2) + '\n')
# Regenerate summary rather than retaining the standalone patcher's misleading
# claim of zero Hush patches or its pre-overlap status counts.
md = ['# Experimental combined HubBook custom patch report', '',
      '- Hush patches applied: 131; Hush clone excluded in favor of custom clone.',
      '- Runtime and push delivery are untested.',
      '- Custom method replacements skipped to preserve Hush: ' + str(len(conflicts)), '', '## Module status', '']
md += [f"- **{m['number']}. {m['title']}:** `{m['status']}`" for m in report['modules']]
md += ['', 'Detailed evidence and skipped methods are in custom-patch-report.json.', '']
(out / 'custom-patch-report.md').write_text('\n'.join(md))
