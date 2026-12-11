#!/usr/bin/env python3
"""Adapt pinned Hush theme hooks without rewriting Facebook resource values.

The adapted patch retains Hush's runtime colour routes but does not invoke its
resource-recompilation patch. This is a partial colour treatment, not live
blur or the full HubBook redesign. It must be validated against the target APK.
"""
import argparse
import hashlib
import json
from pathlib import Path

PATCH = Path('patches/src/main/kotlin/app/morphe/patches/facebook/layout/theme/MaterialYouThemePatch.kt')
EXTENSION = Path('extensions/facebook/src/main/java/app/morphe/extension/facebook/theme/MaterialYouTheme.java')
PINS = {
    PATCH: '8e9ebe8face56d1e92b578b2c1288e167664d08c6940df958bc4e6024a225793',
    EXTENSION: 'edf5af49c7d06fd148e5b089470854d3cca0cc00a274303de4cdd4bc96f780c6',
}


def replace_one(text: str, old: str, new: str) -> str:
    if text.count(old) != 1:
        raise ValueError('Runtime theme anchor changed or duplicated')
    return text.replace(old, new, 1)


def adapt(root: Path, report: Path) -> None:
    before = {path: (root / path).read_text(encoding='utf-8') for path in PINS}
    for path, text in before.items():
        if hashlib.sha256(text.encode()).hexdigest() != PINS[path]:
            raise ValueError(f'Unreviewed upstream file: {path}')
    patch = replace_one(before[PATCH], '    name = "Material You theme",',
                        '    name = "HubBook glass colors (runtime)",')
    patch = replace_one(patch, '    dependsOn(materialYouResourcePatch)\n',
                        '    // HubBook: runtime hooks only; do not rewrite Facebook resources.\n'
                        '    dependsOn(fdsTokenAttributesPatch)\n')
    extension = replace_one(before[EXTENSION],
        '        return AccentColor.onWallpaper(TonePalette.of(context), AccentColor.pickedForMaterialYou());',
        '        // Keep the cool-blue palette stable while respecting a user-picked accent.\n'
        '        return AccentColor.onWallpaper(TonePalette.fallback(), AccentColor.pickedForMaterialYou());')
    for path, text in ((PATCH, patch), (EXTENSION, extension)):
        (root / path).write_text(text, encoding='utf-8')
    report.parent.mkdir(parents=True, exist_ok=True)
    report.write_text(json.dumps({
        'scope': 'Hush runtime colour hooks only; not a whole-app glass redesign',
        'patchName': 'HubBook glass colors (runtime)', 'resourcePatchInvoked': False,
        'facebookResourceIntegrityVerified': False, 'runtimeVerified': False,
        'changedFiles': [{'file': str(path), 'beforeSha256': PINS[path],
                          'afterSha256': hashlib.sha256(text.encode()).hexdigest()}
                         for path, text in ((PATCH, patch), (EXTENSION, extension))],
        'warning': 'Static source adaptation only. Compatibility, accessibility, appearance and resource integrity require APK and device checks.'
    }, indent=2) + '\n', encoding='utf-8')


if __name__ == '__main__':
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument('source', type=Path)
    parser.add_argument('report', type=Path)
    args = parser.parse_args()
    adapt(args.source, args.report)
