#!/usr/bin/env python3
"""Adapt the pinned Hush settings UI with a glass-inspired palette.

Only Hush's programmatic settings screen is changed. No Facebook resource
values are modified, and this is NOT a whole-app redesign or real backdrop blur.
The source version is anchored and unexpected changes fail before writing.
"""
import argparse
import hashlib
import json
from pathlib import Path

ROOT = 'extensions/facebook/src/main/java/app/morphe/extension/facebook/settings/'
COLORS = ROOT + 'ScreenColors.java'
DIALOG = ROOT + 'SettingsDialog.java'

# Opaque, high-contrast colours: no transparency over arbitrary content.
LIGHT = dict(background='E2EBF3', dialog='F4F8FC', title='17283E', summary='455B71', hint='4B6074',
             heading='1E5790', accent='2365A1', switchOff='6B7E91', card='EAF1F7', outline='AFC2D1',
             iconSurface='D7E7F4', onAccent='FFFFFF', error='9F252B')
DARK = dict(background='142339', dialog='25374B', title='EAF2FA', summary='B8C9DA', hint='9EAFC2',
            heading='92C9FB', accent='92C9FB', switchOff='8497A9', card='25374B', outline='506B82',
            iconSurface='314A63', onAccent='142339', error='FFB4AB')


def replace_once(text, old, new, label):
    if text.count(old) != 1:
        raise ValueError(f'{label}: expected exactly one anchor')
    return text.replace(old, new, 1)


def constructor():
    lines = ['    // HubBook experimental settings palette; opaque colours preserve contrast.',
             '    private ScreenColors(boolean glassLight) {', '        light = glassLight;']
    for name in LIGHT:
        lines.append(f'        {name} = glassLight ? 0xFF{LIGHT[name]} : 0xFF{DARK[name]};')
    return '\n'.join(lines + ['    }', ''])


def adapt(root: Path, report: Path):
    paths = [root / COLORS, root / DIALOG]
    before = [p.read_text(encoding='utf-8') for p in paths]
    colors = replace_once(before[0], '    private ScreenColors(TonePalette palette, boolean light) {',
                          constructor() + '\n    private ScreenColors(TonePalette palette, boolean light) {', 'palette constructor')
    old = '''        if (!materialYou()) return light ? fixedLight() : null;
        return new ScreenColors(MaterialYouTheme.phonePalette(context), light);'''
    colors = replace_once(colors, old, '        return new ScreenColors(light);', 'settings palette selection')
    colors = replace_once(colors, '    static final int CARD_RADIUS_DP = 14;',
                          '    static final int CARD_RADIUS_DP = 20;', 'card radius')
    old = '''        GradientDrawable surface = new GradientDrawable();
        surface.setColor(card);
        surface.setStroke(dp(row, 1), preference.isSelectable() ? interactionOutline(outline)'''
    new = '''        GradientDrawable surface = new GradientDrawable(GradientDrawable.Orientation.TOP_BOTTOM,
                new int[] {card, light ? 0xFFDDEAF4 : 0xFF20344A});
        surface.setStroke(dp(row, 1), preference.isSelectable() ? interactionOutline(outline)'''
    colors = replace_once(colors, old, new, 'preference surface')
    old = '        root.setBackgroundColor(background());'
    new = '''        // A soft opaque gradient, not a live backdrop blur. Keeps text readable.
        root.setBackground(new android.graphics.drawable.GradientDrawable(
                android.graphics.drawable.GradientDrawable.Orientation.TOP_BOTTOM,
                palette.light ? new int[] {0xFFEEF5FA, 0xFFCDDFED} : new int[] {0xFF1D344A, 0xFF101D2F}));'''
    dialog = replace_once(before[1], old, new, 'settings background')
    dialog = replace_once(dialog, '        surface.setCornerRadius(dp(10));',
                          '        surface.setCornerRadius(dp(18));', 'search radius')
    changes = []
    for path, old, new in zip(paths, before, (colors, dialog)):
        changes.append({'file': str(path.relative_to(root)), 'beforeSha256': hashlib.sha256(old.encode()).hexdigest(),
                        'afterSha256': hashlib.sha256(new.encode()).hexdigest()})
    for path, text in zip(paths, (colors, dialog)):
        path.write_text(text, encoding='utf-8')
    report.parent.mkdir(parents=True, exist_ok=True)
    report.write_text(json.dumps({'scope': 'Hub settings screen only; opaque gradients, not live blur',
        'facebookResourcesModified': False, 'runtimeVerified': False, 'changes': changes}, indent=2) + '\n', encoding='utf-8')


if __name__ == '__main__':
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument('source', type=Path)
    parser.add_argument('report', type=Path)
    args = parser.parse_args()
    adapt(args.source, args.report)
