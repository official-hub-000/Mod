#!/usr/bin/env python3
"""Replace a small, identified icon set while preserving the resource table.

This does not alter layouts, implement glass surfaces, or animate icons. The
exact original WebP-encoded files are backed up inside the APK. It fails on
any unexpected input so a different Facebook version is not silently changed.
"""
from __future__ import annotations

import hashlib
import io
import json
import pathlib
import shutil
import sys
import zipfile

from PIL import Image, ImageDraw

# Original resource contents of Facebook 589.0.0.103.55's xxhdpi split.
ICONS = {
    'res/s8e.png': ('home-filled', '8981c4ba129ab8bd0cbc534ac400dbd8f7d980568255e48f99f0bd01a788ced6'),
    'res/s8f.png': ('home-outline', '478d30f91d6ed5f78611e6d18a92e1958441fd02c21c31fd345221334d2f00db'),
    'res/s79.png': ('feed-filled', 'de22e0d97438f458b9bbed13979fdda1b1b91d840b5984970adc57e55e61c3b9'),
    'res/s8i.png': ('feed-outline', '90cf3a515e836eb4ffcfe66df4647a5dbc0b1341eaeee3ce6b23b854b790e9f1'),
    'res/s7a.png': ('menu-filled', '201dfc6409a30ba8240fa6f5937e1bbe53c69d87940a49d3cfb322964851d12b'),
    'res/s7c.png': ('menu-outline', 'efb2a87af32a11b25393f12e988386602c1c33b4866539603294f241d565f447'),
    'res/sgn.png': ('feedback-filled', '06039075721ce915c0cfb75b0985f28a6fb365dc0c2cb7273861ef5e3119f4c7'),
    'res/sgq.png': ('feedback-outline', '5f92a0a32b5535222cdd80cb8a237e00329c37e29293e7bc8e5844eeeaabe342'),
}


def icon(kind: str) -> bytes:
    scale = 12
    image = Image.new('RGBA', (24 * scale, 24 * scale), (0, 0, 0, 0))
    draw = ImageDraw.Draw(image)
    black, clear = (0, 0, 0, 255), (0, 0, 0, 0)
    def pts(points):
        return [(round(x * scale), round(y * scale)) for x, y in points]
    def line(points, width=1.8, color=black):
        p = pts(points)
        w = round(width * scale)
        draw.line(p, fill=color, width=w, joint='curve')
        r = w / 2
        for x, y in (p[0], p[-1]):
            draw.ellipse((x-r, y-r, x+r, y+r), fill=color)
    def rounded(box, radius, fill, outline=None, width=1.8):
        draw.rounded_rectangle(tuple(round(x * scale) for x in box), round(radius * scale),
                               fill=fill, outline=outline, width=round(width * scale))
    if kind.startswith('home'):
        filled = kind.endswith('filled')
        points = [(3.2, 10.4), (12, 3.4), (20.8, 10.4), (19.2, 10.4), (19.2, 19.6), (4.8, 19.6), (4.8, 10.4)]
        if filled:
            draw.polygon(pts(points), fill=black)
            rounded((10, 13.1, 14, 19.9), 1.1, clear)
        else:
            line(points + [points[0]])
            line([(10, 19.2), (10, 14), (14, 14), (14, 19.2)], 1.6)
    elif kind.startswith('feed'):
        filled = kind.endswith('filled')
        rounded((3.4, 3.4, 20.6, 20.6), 3.0, black if filled else None, None if filled else black)
        ink = clear if filled else black
        rounded((6.6, 6.7, 10.5, 10.8), 0.7, ink)
        for y, end in ((7.5, 17.3), (10.3, 17.3), (14.2, 17.3), (17.1, 14.6)):
            line([(12.5 if y < 12 else 7, y), (end, y)], 1.35, ink)
    elif kind.startswith('menu'):
        width = 2.2 if kind.endswith('filled') else 1.7
        for y in (6.5, 12, 17.5):
            line([(5, y), (19, y)], width)
    elif kind.startswith('feedback'):
        filled = kind.endswith('filled')
        rounded((3, 3.5, 21, 17.9), 4, black if filled else None, None if filled else black)
        if filled:
            draw.polygon(pts([(7, 16.5), (7, 21), (11, 17.4)]), fill=black)
            for x in (8, 12, 16):
                draw.ellipse((round((x-.8)*scale), round(10.2*scale), round((x+.8)*scale), round(11.8*scale)), fill=clear)
        else:
            line([(7, 17.4), (7, 20.4), (10.5, 17.4)], 1.8)
            for x in (8, 12, 16):
                draw.ellipse((round((x-.7)*scale), round(10.2*scale), round((x+.7)*scale), round(11.6*scale)), fill=black)
    else:
        raise ValueError(kind)
    image = image.resize((72, 72), Image.Resampling.LANCZOS)
    output = io.BytesIO()
    image.save(output, format='WEBP', lossless=True, method=6)
    return output.getvalue()


def main() -> None:
    if len(sys.argv) != 4:
        raise SystemExit('Usage: apply-hubbook-icon-style.py INPUT.apk OUTPUT.apk REPORT.json')
    source, target, report = map(pathlib.Path, sys.argv[1:])
    changed = []
    with zipfile.ZipFile(source) as src:
        infos = src.infolist()
        names = [entry.filename for entry in infos]
        if len(names) != len(set(names)):
            raise ValueError('Duplicate ZIP entries are not supported')
        original = {}
        for path, (kind, expected) in ICONS.items():
            data = src.read(path)
            if hashlib.sha256(data).hexdigest() != expected:
                raise ValueError(f'Unexpected original icon contents: {path}')
            img = Image.open(io.BytesIO(data))
            if img.format != 'WEBP' or img.size != (72, 72):
                raise ValueError(f'Unexpected original icon format or size: {path}')
            backup = 'assets/hubbook/original-icons/' + pathlib.PurePosixPath(path).name + '.webp'
            if backup in names:
                raise ValueError(f'Backup already exists: {backup}')
            original[path] = (data, icon(kind), backup, kind)
        with zipfile.ZipFile(target, 'w', allowZip64=True) as dst:
            for entry in infos:
                if entry.filename in original:
                    data, replacement, backup, kind = original[entry.filename]
                    dst.writestr(entry, replacement)
                    changed.append({'resourcePath': entry.filename, 'style': kind,
                                    'originalBackup': backup,
                                    'originalSha256': hashlib.sha256(data).hexdigest(),
                                    'replacementSha256': hashlib.sha256(replacement).hexdigest()})
                elif entry.is_dir():
                    dst.writestr(entry, b'')
                else:
                    with src.open(entry) as reader, dst.open(entry, 'w') as writer:
                        shutil.copyfileobj(reader, writer, 1024 * 1024)
            for data, replacement, backup, kind in original.values():
                dst.writestr(backup, data, compress_type=zipfile.ZIP_DEFLATED)
    with zipfile.ZipFile(source) as src, zipfile.ZipFile(target) as dst:
        a = {e.filename: (e.CRC, e.file_size) for e in src.infolist() if e.filename not in ICONS}
        b = {e.filename: (e.CRC, e.file_size) for e in dst.infolist()
             if e.filename not in ICONS and not e.filename.startswith('assets/hubbook/original-icons/')}
        if a != b:
            raise ValueError('Unselected APK entries changed during icon styling')
        for path, (data, replacement, backup, kind) in original.items():
            assert dst.read(backup) == data and dst.read(path) == replacement
    result = {'style': 'rounded iOS-inspired monochrome bitmap icons', 'changed': changed,
              'resourceTableUnchanged': True, 'layoutsChanged': False, 'animationsAdded': False,
              'onDeviceValidated': False}
    report.write_text(json.dumps(result, indent=2) + '\n', encoding='utf-8')
    print(f'Applied {len(changed)} icon variants; original files backed up; all other ZIP entries preserved')


if __name__ == '__main__':
    main()
