#!/usr/bin/env python3
"""Set default HubBook navigation appearance in pinned Hush source.

Uses Hush's existing bottom-bar, see-through, rounded, glass-animation and
post-menu hooks. Defaults only apply when no setting has been saved; this does
not overwrite existing user preferences, change permissions or modify resources.
Visual appearance and device compatibility must be verified on Android.
"""
import argparse
import hashlib
import json
from pathlib import Path

SETTINGS = 'extensions/facebook/src/main/java/app/morphe/extension/facebook/settings/Settings.java'
DEFAULTS = {
    'hushfacebook_bottom_tab_bar': ('new BooleanSetting("hushfacebook_bottom_tab_bar", FALSE, true);',
                                    'new BooleanSetting("hushfacebook_bottom_tab_bar", TRUE, true);'),
    'hushfacebook_keep_tab_bar': ('new BooleanSetting("hushfacebook_keep_tab_bar", FALSE, true, Setting.parentNot(TAB_BAR_SCROLL_AWAY));',
                                  'new BooleanSetting("hushfacebook_keep_tab_bar", TRUE, true, Setting.parentNot(TAB_BAR_SCROLL_AWAY));'),
    'hushfacebook_keep_top_bar': ('new BooleanSetting("hushfacebook_keep_top_bar", FALSE);',
                                  'new BooleanSetting("hushfacebook_keep_top_bar", TRUE);'),
    'hushfacebook_translucent_bars': ('new BooleanSetting("hushfacebook_translucent_bars", FALSE);',
                                       'new BooleanSetting("hushfacebook_translucent_bars", TRUE);'),
    'hushfacebook_rounded_tab_bar': ('new BooleanSetting("hushfacebook_rounded_tab_bar", FALSE);',
                                      'new BooleanSetting("hushfacebook_rounded_tab_bar", TRUE);'),
    'hushfacebook_glass_tab_bar': ('new BooleanSetting("hushfacebook_glass_tab_bar", FALSE);',
                                    'new BooleanSetting("hushfacebook_glass_tab_bar", TRUE);'),
    'hushfacebook_frosted_post_menu': ('new BooleanSetting("hushfacebook_frosted_post_menu", FALSE);',
                                       'new BooleanSetting("hushfacebook_frosted_post_menu", TRUE);'),
    'hushfacebook_header_text': ('new StringSetting("hushfacebook_header_text", "", true);',
                                  'new StringSetting("hushfacebook_header_text", "HubBook", true);'),
}


def transform(source: str) -> str:
    if 'import static java.lang.Boolean.TRUE;' not in source:
        raise ValueError('Boolean TRUE import is missing')
    updated = source
    for key, (old, new) in DEFAULTS.items():
        if source.count(old) != 1 or source.count(new) != 0:
            raise ValueError(f'{key}: unexpected default or duplicate')
        updated = updated.replace(old, new, 1)
    return updated


def apply(root: Path, report: Path) -> None:
    path = root / SETTINGS
    before = path.read_text(encoding='utf-8')
    after = transform(before)
    result = {'sourceFile': SETTINGS, 'beforeSha256': hashlib.sha256(before.encode()).hexdigest(),
              'afterSha256': hashlib.sha256(after.encode()).hexdigest(), 'modifiedDefaults': list(DEFAULTS),
              'onlyUnsavedPreferences': True, 'resourcesModified': False, 'runtimeValidated': False,
              'notes': 'Actual Hush glass hooks enabled by default, not a whole-app redesign. Existing saved preferences take precedence.'}
    path.write_text(after, encoding='utf-8')
    report.parent.mkdir(parents=True, exist_ok=True)
    report.write_text(json.dumps(result, indent=2) + '\n', encoding='utf-8')


if __name__ == '__main__':
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument('source', type=Path)
    parser.add_argument('report', type=Path)
    args = parser.parse_args()
    apply(args.source, args.report)
