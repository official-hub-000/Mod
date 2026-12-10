#!/usr/bin/env python3
"""Require binary manifest and every resource file to match the input APK."""
from pathlib import Path
import sys
from zipfile import ZipFile


def verify(before: Path, after: Path) -> int:
    with ZipFile(before) as a, ZipFile(after) as b:
        def names(z):
            selected = [n for n in z.namelist() if n == 'AndroidManifest.xml' or n == 'resources.arsc' or (n.startswith('res/') and not n.endswith('/'))]
            if len(selected) != len(set(selected)):
                raise ValueError('Duplicate manifest/resource ZIP entries')
            return set(selected)
        old, new = names(a), names(b)
        if not {'AndroidManifest.xml', 'resources.arsc'}.issubset(old) or not any(n.startswith('res/') for n in old):
            raise ValueError('Input APK is missing manifest or resources')
        if old != new:
            raise ValueError('Manifest/resource paths differ')
        for name in sorted(old):
            if a.read(name) != b.read(name):
                raise ValueError(f'Manifest/resource content differs: {name}')
        return len(old)


if __name__ == '__main__':
    if len(sys.argv) != 3:
        raise SystemExit('Usage: verify-branding-resources.py INPUT.apk OUTPUT.apk')
    count = verify(Path(sys.argv[1]), Path(sys.argv[2]))
    print(f'{count} binary manifest and resource entries are byte-identical to the input APK')
