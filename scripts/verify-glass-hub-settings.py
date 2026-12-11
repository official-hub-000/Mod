#!/usr/bin/env python3
"""Check selected compiled constants for the experimental settings-only style.

Static evidence only: not visual, functional, runtime, or whole-app validation.
"""
import argparse
from pathlib import Path
import re

COLORS = 'app/morphe/extension/facebook/settings/ScreenColors.smali'
DIALOG = 'app/morphe/extension/facebook/settings/SettingsDialog.smali'
LITERAL = re.compile(r'^\s*const(?:/4|/16|/high16|/wide|/wide16|/wide32|/wide/high16)?\s+\w+,\s*(-?0x[0-9a-fA-F]+)\b', re.M)
ARRAY_LITERAL = re.compile(r'^\s*(-?0x[0-9a-fA-F]+)(?:[tTsSlL])?\s*$', re.M)


def find_one(root: Path, relative: str) -> str:
    files = list(root.glob('smali*/' + relative))
    if len(files) != 1:
        raise ValueError(f'Expected exactly one {relative}; got {len(files)}')
    return files[0].read_text(encoding='utf-8')


def values(text: str) -> set[int]:
    return {int(value, 16) & 0xffffffff for value in LITERAL.findall(text) + ARRAY_LITERAL.findall(text)}


def verify(root: Path) -> None:
    colors = find_one(root, COLORS)
    dialog = find_one(root, DIALOG)
    required = {
        'settings palette': (colors, {0xffe2ebf3, 0xff142339, 0xffeaf1f7, 0xff25374b, 0xffddeaf4, 0xff20344a}),
        'settings background': (dialog, {0xffeef5fa, 0xffcddfed, 0xff1d344a, 0xff101d2f}),
    }
    for label, (text, expected) in required.items():
        missing = expected - values(text)
        if missing or 'Landroid/graphics/drawable/GradientDrawable;' not in text:
            raise ValueError(f'{label}: expected gradient constants are missing: {sorted(missing)}')


if __name__ == '__main__':
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument('decoded', type=Path)
    args = parser.parse_args()
    verify(args.decoded)
    print('Settings gradient constants present; visual appearance and runtime unverified')
