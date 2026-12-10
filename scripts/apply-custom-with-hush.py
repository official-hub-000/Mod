#!/usr/bin/env python3
"""Run the custom patcher, preserving the specifically audited Hush overlap."""
import importlib.util
import json
import os
from pathlib import Path
import sys
from facebook_binary_manifest import BinaryManifest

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

# Hush already renamed two stock shared permissions to app.hushfacebook.*.
# Its SharedPermissions extension detects a clone-prefixed form:
# <running package>_app.hushfacebook.*. The standard manifest patcher refuses
# collisions, and does not know Hush added these names. Temporarily map only
# these exact names beneath the stock package so its existing clone logic moves
# every declaration/reference; then convert those temporary names to the exact
# clone-prefixed form understood by the extension. No protection levels change.
hush_permissions = (
    'app.hushfacebook.permission.prod.FB_APP_COMMUNICATION',
    'app.hushfacebook.receiver.permission.ACCESS',
)
source_to_temp = {name: 'com.facebook.katana.__hub_hush_' + str(i) for i, name in enumerate(hush_permissions)}
temp_to_target = {temp.replace('com.facebook.katana.', 'com.facebook.hub.', 1): 'com.facebook.hub_' + name
                  for name, temp in source_to_temp.items()}
manifest_path = root / 'AndroidManifest.xml'

def rename_values(mapping):
    manifest = BinaryManifest(manifest_path.read_bytes())
    counts = {name: 0 for name in mapping}
    declared = {name: 0 for name in mapping}
    values = {manifest._attribute_value(a) for n in manifest.nodes for a in n.attributes}
    if any(target in values for target in mapping.values()):
        raise ValueError('Temporary/target Hush permission name already present')
    for node in manifest.nodes:
        for attribute in node.attributes:
            value = manifest._attribute_value(attribute)
            if value not in mapping:
                continue
            if attribute.namespace != manifest.android_namespace:
                raise ValueError('Unexpected non-Android Hush permission attribute')
            attribute_name = manifest.pool.strings[attribute.name]
            if attribute_name not in ('name', 'permission', 'readPermission', 'writePermission'):
                raise ValueError('Unexpected Hush permission attribute ' + attribute_name)
            manifest._set_string_attribute(node, attribute_name, mapping[value])
            counts[value] += 1
            if node.tag == 'permission' and attribute_name == 'name':
                declared[value] += 1
    if any(counts[name] < 2 or declared[name] != 1 for name in mapping):
        raise ValueError('Unexpected Hush permission declarations/references: ' + repr((counts, declared)))
    manifest_path.write_bytes(manifest.serialize())
    return counts

before_counts = rename_values(source_to_temp)
sys.argv = ['custom-facebook-patcher.py', str(root), str(out), 'com.facebook.hub', 'HubBook']
custom.main()
after_counts = rename_values(temp_to_target)
if sorted(before_counts.values()) != sorted(after_counts.values()):
    raise ValueError('Hush permission references changed unexpectedly')
p = out / 'custom-patch-report.json'
report = json.loads(p.read_text())
hush_report = json.loads((out / 'hush/patch-report.json').read_text())
report['hushPatchesApplied'] = len(hush_report['appliedPatches'])
report['hushExcluded'] = ['Clone install under another package name (custom clone used instead)',
                          'Material You theme (would change original resource values)',
                          'AMOLED black theme (would change original resource values)',
                          'Disable Play Store updates (max version code prevents normal switching and future updates)']
service_mode = os.environ.get('HUBBOOK_SERVICES_MODE', 'microhub')
if service_mode not in ('microhub', 'google'):
    raise ValueError('Unknown services mode')
report['servicesMode'] = service_mode
if service_mode == 'google':
    report['hushExcluded'].append('GmsCore support (Google Play services retained instead)')
report['customMethodsSkippedToPreserveHush'] = conflicts
report['hushPermissionRenames'] = [{'from': name, 'to': 'com.facebook.hub_' + name, 'references': count}
                                   for name, count in before_counts.items()]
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
      f"- Hush patches reported applied: {report['hushPatchesApplied']}.",
      '- Hush clone excluded in favor of custom clone; Material You and AMOLED excluded to preserve resource values.',
      f'- Services mode: {service_mode}; GmsCore support is excluded for Google mode.',
      '- Runtime and push delivery are untested.',
      '- Custom method replacements skipped to preserve Hush: ' + str(len(conflicts)), '', '## Module status', '']
md += [f"- **{m['number']}. {m['title']}:** `{m['status']}`" for m in report['modules']]
md += ['', 'Detailed evidence and skipped methods are in custom-patch-report.json.', '']
(out / 'custom-patch-report.md').write_text('\n'.join(md))
