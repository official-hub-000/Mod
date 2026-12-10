#!/usr/bin/env python3
"""Brand only the visible settings header in a code-only decoded HubBook.

The page and its features come from Hushfacebook; project attribution and
internal preference keys remain unchanged. This is not a whole-app redesign.
"""
import argparse
from pathlib import Path
import re

CLASS_PATH = 'app/morphe/extension/facebook/settings/SettingsHeader.smali'
CLASS = 'Lapp/morphe/extension/facebook/settings/SettingsHeader;'
METHOD = re.compile(r'(?ms)^\.method [^\n]*\baddTo\([^\n]*\n.*?^\.end method$')
SOURCE = '"Hushfacebook"'
TARGET = '"Hub"'


def header_file(root: Path) -> Path:
    files = list(root.glob('smali*/' + CLASS_PATH))
    if len(files) != 1:
        raise ValueError(f'Expected one SettingsHeader class, found {len(files)}')
    return files[0]


def transform(text: str) -> str:
    if not re.search(r'^\.class\s+.*\s+' + re.escape(CLASS) + r'$', text, re.M):
        raise ValueError('Unexpected settings header class')
    methods = list(METHOD.finditer(text))
    if len(methods) != 1:
        raise ValueError('Expected one SettingsHeader.addTo method')
    method = methods[0]
    body = method.group()
    if body.count(SOURCE) != 1 or 'Landroid/widget/TextView;->setText(Ljava/lang/CharSequence;)V' not in body:
        raise ValueError('Unexpected settings header label or text binding')
    pattern = re.compile(r'(?m)^(\s*const-string(?:/jumbo)?\s+\w+,\s*)' + re.escape(SOURCE) + r'(\s*)$')
    updated, count = pattern.subn(lambda m: m.group(1) + TARGET + m.group(2), body)
    if count != 1:
        raise ValueError('Expected one settings header label constant')
    return text[:method.start()] + updated + text[method.end():]


def verify(text: str) -> None:
    methods = list(METHOD.finditer(text))
    if len(methods) != 1 or methods[0].group().count(TARGET) != 1 or SOURCE in methods[0].group():
        raise ValueError('Settings header branding check failed')
    if 'Landroid/widget/TextView;->setText(Ljava/lang/CharSequence;)V' not in methods[0].group():
        raise ValueError('Settings header binding is missing')


def main() -> None:
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument('decoded', type=Path)
    parser.add_argument('--verify', action='store_true')
    args = parser.parse_args()
    path = header_file(args.decoded)
    text = path.read_text(encoding='utf-8')
    if args.verify:
        verify(text)
        print('Settings header contains the Hub label; display on device is unverified')
    else:
        result = transform(text)
        verify(result)
        path.write_text(result, encoding='utf-8')
        print('Changed the settings header label to Hub (not a glass redesign)')


if __name__ == '__main__':
    main()
