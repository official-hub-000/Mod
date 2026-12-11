#!/usr/bin/env python3
"""Inventory potentially relevant compiled UI resources in a HubBook APK."""
import collections
import pathlib
import re
import sys
import zipfile

from loguru import logger
logger.disable('androguard')
from androguard.core.apk import APK

apk = APK(sys.argv[1])
resources = apk.get_android_resources()
for package in resources.get_packages_names():
    resources.get_types(package)
terms = re.compile(r'(?:navigation|nav_|tab_|toolbar|icon|button|feed|color|theme|home|logo|menu|bar_|primary)', re.I)
counts = collections.Counter()
rows = []
for resource_id, configs in sorted(resources.resource_values.items()):
    name = resources.get_resource_xml_name(resource_id) or ''
    typ = (name.split(':', 1)[-1].split('/', 1)[0] if '/' in name else 'unknown')
    counts[typ] += 1
    if terms.search(name) and '(name removed)' not in name:
        values = []
        for config, entry in configs.items():
            if not entry.is_complex():
                value = entry.key.get_data_value()
                values.append(f'{config.get_qualifier() or "default"}: {value}')
        rows.append(f'- `0x{resource_id:08x}` `{name}` — ' + '; '.join(values[:4]))
with zipfile.ZipFile(sys.argv[1]) as z:
    asset_names = [item.filename for item in z.infolist() if item.filename.startswith('assets/') and terms.search(item.filename)]
lines = ['# HubBook visual resource inspection', '',
         'Evidence from the working standalone HubBook APK; presence does not prove a resource is visible in the UI.', '',
         '## Resource counts', '']
lines += [f'- `{key}`: {value}' for key, value in counts.most_common()]
lines += ['', f'## Named UI-related compiled resources ({len(rows)})', ''] + rows[:1000]
lines += ['', f'## Named UI-related assets ({len(asset_names)})', ''] + [f'- `{p}`' for p in asset_names[:500]]
# Inspect likely navigation icons without assuming they are used on every device.
from PIL import Image
import io
lines += ['', '## Bitmap icon samples', '']
with zipfile.ZipFile(sys.argv[1]) as z:
    for name in ('res/s8e.png', 'res/s8f.png', 'res/s79.png', 'res/s8i.png', 'res/s7a.png', 'res/s7c.png', 'res/sgn.png', 'res/sgq.png'):
        import hashlib
        data = z.read(name)
        image = Image.open(io.BytesIO(data))
        colors = image.convert('RGBA').getcolors(maxcolors=100000)
        colors = sorted(colors or [], reverse=True)[:4]
        lines.append(f'- `{name}`: {image.format}, {image.size}, {image.mode}, SHA-256 `{hashlib.sha256(data).hexdigest()}`, common colors {colors}')
pathlib.Path(sys.argv[2]).write_text('\n'.join(lines) + '\n', encoding='utf-8')
print(f'Wrote {len(rows)} named resource candidates and {len(asset_names)} asset candidates')
