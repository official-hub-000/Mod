#!/usr/bin/env python3
"""Gather bounded static evidence for the code behind HubBook navigation."""
import collections
import pathlib
import re
import sys

root = pathlib.Path(sys.argv[1])
icons = ('0x7f190de5', '0x7f190de6', '0x7f190dde', '0x7f190de9',
         '0x7f190dba', '0x7f190dbd', '0x7f1909b6', '0x7f1909b9')
terms = re.compile(r'(?:TabBar|Tabbar|tab_bar|tabbar|NavigationBar|BottomNav|bottom_nav|navbar_global|TabTag|navigation/tabbar)', re.I)
class_term = re.compile(r'(?:tabbar|navigationbar|bottomnav|navbar)', re.I)
hits = collections.Counter()
samples = collections.defaultdict(list)
class_samples = []
for path in sorted(root.glob('smali*/**/*.smali')):
    text = path.read_text(encoding='utf-8', errors='replace')
    rel = str(path.relative_to(root))
    lines = text.splitlines()
    for icon in icons:
        matching = [(i + 1, line.strip()) for i, line in enumerate(lines) if icon in line.lower()]
        if matching:
            hits[icon] += len(matching)
            if len(samples[icon]) < 30:
                samples[icon].extend((rel, i, line) for i, line in matching[:3])
    if class_term.search(rel) or ('__redex_internal_original_name' in text and class_term.search(text[:2000])):
        declarations = [line.strip() for line in lines if line.startswith(('.class ', '.field ', '.method '))][:24]
        references = [(i+1, line.strip()) for i, line in enumerate(lines) if terms.search(line)][:12]
        if len(class_samples) < 180:
            class_samples.append((rel, declarations, references))
output = ['# HubBook navigation rendering trace', '',
          'Static evidence from the last reported working HubBook build. It does not identify which UI Facebook enables for a particular account.',
          '', '## Icon resource ID references', '']
for icon in icons:
    output.append(f'- `{icon}`: **{hits[icon]}** literal references')
    for path, line, text in samples[icon][:30]:
        output.append(f'  - `{path}:{line}` `{text}`')
output += ['', '## Navigation-related classes (bounded sample)', '']
for path, declarations, references in class_samples:
    output += [f'### `{path}`', '']
    output += [f'- `{d}`' for d in declarations]
    output += [f'- Line {i}: `{text[:400]}`' for i, text in references]
    output.append('')
pathlib.Path(sys.argv[2]).write_text('\n'.join(output) + '\n', encoding='utf-8')
print('Icon reference counts:', dict(hits), 'navigation classes:', len(class_samples))
