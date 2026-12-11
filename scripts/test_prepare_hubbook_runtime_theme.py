import hashlib
import importlib.util
import json
from pathlib import Path
import tempfile
import unittest
from unittest.mock import patch

spec = importlib.util.spec_from_file_location('theme', Path(__file__).with_name('prepare-hubbook-runtime-theme.py'))
mod = importlib.util.module_from_spec(spec)
spec.loader.exec_module(mod)
PATCH = '''val patch = patch(
    name = "Material You theme",
) {
    dependsOn(materialYouResourcePatch)
}
'''
EXTENSION = '''class MaterialYouTheme {
    void phonePalette() {
        return AccentColor.onWallpaper(TonePalette.of(context), AccentColor.pickedForMaterialYou());
    }
}
'''


class RuntimeThemeTests(unittest.TestCase):
    def setUp(self):
        self.tmp = tempfile.TemporaryDirectory()
        self.addCleanup(self.tmp.cleanup)
        self.root = Path(self.tmp.name)
        for path, text in ((mod.PATCH, PATCH), (mod.EXTENSION, EXTENSION)):
            target = self.root / path
            target.parent.mkdir(parents=True, exist_ok=True)
            target.write_text(text)
        self.report = self.root / 'report.json'
        pins = {mod.PATCH: hashlib.sha256(PATCH.encode()).hexdigest(),
                mod.EXTENSION: hashlib.sha256(EXTENSION.encode()).hexdigest()}
        mock = patch.object(mod, 'PINS', pins)
        mock.start()
        self.addCleanup(mock.stop)

    def test_adapts_only_expected_anchors(self):
        mod.adapt(self.root, self.report)
        patch_text = (self.root / mod.PATCH).read_text()
        extension = (self.root / mod.EXTENSION).read_text()
        self.assertIn('name = "HubBook glass colors (runtime)"', patch_text)
        self.assertNotIn('dependsOn(materialYouResourcePatch)', patch_text)
        self.assertIn('dependsOn(fdsTokenAttributesPatch)', patch_text)
        self.assertIn('TonePalette.fallback()', extension)
        self.assertIn('AccentColor.pickedForMaterialYou()', extension)
        report = json.loads(self.report.read_text())
        self.assertFalse(report['resourcePatchInvoked'])
        self.assertFalse(report['facebookResourceIntegrityVerified'])
        self.assertFalse(report['runtimeVerified'])
        with self.assertRaises(ValueError):
            mod.adapt(self.root, self.report)

    def test_changed_source_or_missing_anchor_fails_before_writing(self):
        path = self.root / mod.EXTENSION
        path.write_text(EXTENSION + '// changed\n')
        with self.assertRaises(ValueError):
            mod.adapt(self.root, self.report)
        self.assertEqual((self.root / mod.PATCH).read_text(), PATCH)
        self.assertFalse(self.report.exists())
        path.write_text(EXTENSION)
        path2 = self.root / mod.PATCH
        path2.write_text(PATCH.replace('dependsOn(materialYouResourcePatch)', 'unexpected()'))
        with self.assertRaises(ValueError):
            mod.adapt(self.root, self.report)
        self.assertEqual(path.read_text(), EXTENSION)

class CandidateSelectionTests(unittest.TestCase):
    """Exercise the exact selection code embedded in the combined builder."""
    def setUp(self):
        import ast
        source = Path(__file__).with_name('build-microhub-hush-candidate.sh').read_text()
        start = source.index("    new_select = '''") + len("    new_select = '''")
        end = source.index("'''", start)
        self.code = source[start:end]
        tree = ast.parse(self.code)
        sets = {}
        for node in tree.body:
            if isinstance(node, ast.Assign) and len(node.targets) == 1 and isinstance(node.targets[0], ast.Name):
                if node.targets[0].id in ('excluded', 'required_glass', 'required_features'):
                    sets[node.targets[0].id] = ast.literal_eval(node.value)
        names = set.union(*sets.values())
        names.remove('HubBook glass colors (runtime)')
        names.update(('Material You theme', 'GmsCore support'))
        names.update(f'Fixture patch {i}' for i in range(132 - len(names)))
        self.catalog = {'patches': [{'name': name} for name in sorted(names)]}

    def select(self, service):
        import os
        with patch.dict(os.environ, {'HUBBOOK_SERVICES_MODE': service}):
            namespace = {'catalog': self.catalog, 'mode': 'all'}
            exec(self.code, namespace)
        return namespace['selected'], namespace['expected']

    def test_upstream_name_is_mapped_in_both_service_modes(self):
        for service in ('google', 'microhub'):
            selected, expected = self.select(service)
            self.assertEqual(selected.count('HubBook glass colors (runtime)'), 1)
            self.assertNotIn('Material You theme', selected)
            self.assertEqual('GmsCore support' in selected, service == 'microhub')
            self.assertEqual(expected, 128 if service == 'google' else 129)
            self.assertEqual(len(selected), expected)

    def test_missing_or_duplicate_upstream_theme_fails_closed(self):
        self.catalog['patches'] = [p for p in self.catalog['patches'] if p['name'] != 'Material You theme']
        with self.assertRaises(SystemExit):
            self.select('google')
        self.catalog['patches'].extend([{'name': 'Material You theme'}] * 2)
        with self.assertRaises(SystemExit):
            self.select('google')


if __name__ == '__main__':
    unittest.main()
