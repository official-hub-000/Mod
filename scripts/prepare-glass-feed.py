#!/usr/bin/env python3
"""Install a guarded Home feed backdrop into pinned Hush source.

This is an opaque Home-only gradient using Hush's existing feed painter, not
backdrop blur or a whole-app redesign. It preserves a user-selected picture.
"""
import argparse
import hashlib
import json
from pathlib import Path

BASE = Path('extensions/facebook/src/main/java/app/morphe/extension/facebook/navigation')
PAINTER = BASE / 'HomeFeedPicture.java'
ADDITION = BASE / 'HubGlassFeed.java'
PINNED = '702c02fb98a60ad8534bb9bbfc215100db2a0ffbfe514a6675afc874ae8b0eaf'
ANCHOR = '        if (context == null || !Utils.settingsReady() || Settings.HOME_FEED_PICTURE.get().isEmpty()) return null;'
REPLACEMENT = '''        if (context == null || !Utils.settingsReady()) return null;
        // Keep a person's chosen picture; the HubBook gradient is a fallback only.
        if (Settings.HOME_FEED_PICTURE.get().isEmpty()) return HubGlassFeed.wanted();'''
TEMPLATE = Path(__file__).with_name('hubbook-extension') / 'HubGlassFeed.java'


def adapt(root: Path, report: Path) -> None:
    painter_path = root / PAINTER
    target = root / ADDITION
    before = painter_path.read_text(encoding='utf-8')
    if hashlib.sha256(before.encode()).hexdigest() != PINNED:
        raise ValueError('Home feed painter does not match the reviewed upstream source')
    if before.count(ANCHOR) != 1 or target.exists():
        raise ValueError('Feed painter anchor changed or HubGlassFeed already exists')
    extension = TEMPLATE.read_text(encoding='utf-8')
    if extension.count('final class HubGlassFeed {') != 1:
        raise ValueError('Unexpected HubBook feed extension')
    after = before.replace(ANCHOR, REPLACEMENT, 1)
    # All checks happen before changing either file.
    painter_path.write_text(after, encoding='utf-8')
    target.write_text(extension, encoding='utf-8')
    report.parent.mkdir(parents=True, exist_ok=True)
    report.write_text(json.dumps({
        'scope': 'Home feed backdrop only; opaque gradient, not live blur or full redesign',
        'upstreamPainterSha256': PINNED,
        'modifiedPainterSha256': hashlib.sha256(after.encode()).hexdigest(),
        'extensionSha256': hashlib.sha256(extension.encode()).hexdigest(),
        'userPicturePreserved': True, 'resourcesModified': False, 'runtimeVerified': False,
        'notes': 'Uses existing Home feed picture hook when glass bars are enabled and Facebook theme is known.'
    }, indent=2) + '\n', encoding='utf-8')


if __name__ == '__main__':
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument('source', type=Path)
    parser.add_argument('report', type=Path)
    args = parser.parse_args()
    adapt(args.source, args.report)
