#!/usr/bin/env python3
"""Rename the HushFacebook Menu settings row to Hub in decoded smali.

This is a narrow post-processing step for an APK that *already* has the
HushFacebook v0.27.0 Menu hook. It does not add the hook, build an APK, or
establish that the hook works on a device. It fails closed on unexpected input.
"""
import argparse
import re
import sys
from pathlib import Path

CLASS_PATH = Path('app/morphe/extension/facebook/menu/MenuSettingsRow.smali')
CLASS = 'Lapp/morphe/extension/facebook/menu/MenuSettingsRow;'
HEADER = '.method public static withRow(Ljava/util/List;)Ljava/util/List;'
SOURCE = '"Hushfacebook settings"'
DESTINATION = '"Hub"'
LOCALIZE = 'Lapp/morphe/extension/shared/L10n;->t(Landroid/content/Context;Ljava/lang/String;)Ljava/lang/String;'


def transform(text: str) -> str:
    if not re.search(r'^\.class\s+.*\s+' + re.escape(CLASS) + r'$', text, re.MULTILINE):
        raise ValueError('unexpected MenuSettingsRow class')
    start = text.find(HEADER)
    if start < 0 or text.count(HEADER) != 1:
        raise ValueError('expected exactly one withRow method')
    end = text.find('.end method', start)
    if end < 0:
        raise ValueError('unterminated withRow method')
    body = text[start:end]
    if body.count(SOURCE) != 1 or LOCALIZE not in body:
        raise ValueError('unexpected settings row label or localization call')
    # Only the literal passed by withRow is altered, not settings names,
    # row identifiers, the tap handler, translations, or other features.
    old = re.compile(r'(?m)^(\s*const-string(?:/jumbo)?\s+v\d+,\s*)' + re.escape(SOURCE) + r'(\s*)$')
    updated, count = old.subn(lambda m: m.group(1) + DESTINATION + m.group(2), body)
    if count != 1:
        raise ValueError('expected exactly one const-string for the settings row label')
    return text[:start] + updated + text[end:]


def main() -> int:
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument('decoded_apk', type=Path, help='Code-only Apktool decode containing the HushFacebook extension')
    args = parser.parse_args()
    root = args.decoded_apk
    if not root.is_dir():
        parser.error('decoded APK directory does not exist')
    candidates = sorted(p / CLASS_PATH for p in root.glob('smali*') if p.is_dir() and (p / CLASS_PATH).is_file())
    if len(candidates) != 1:
        print(f'Expected one HushFacebook MenuSettingsRow class, found {len(candidates)}', file=sys.stderr)
        return 1
    target = candidates[0]
    try:
        text = target.read_text(encoding='utf-8')
        updated = transform(text)
        target.write_text(updated, encoding='utf-8')
    except (OSError, UnicodeError, ValueError) as exc:
        print(f'Cannot rename settings row: {exc}', file=sys.stderr)
        return 1
    print(f'Renamed the Menu settings row to Hub: {target}')
    return 0


if __name__ == '__main__':
    sys.exit(main())
