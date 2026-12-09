#!/usr/bin/env python3
import importlib.util
import json
import pathlib
import tempfile
import unittest

spec = importlib.util.spec_from_file_location('microhub', pathlib.Path(__file__).with_name('prepare-microhub-source.py'))
module = importlib.util.module_from_spec(spec)
spec.loader.exec_module(module)


class PrepareTest(unittest.TestCase):
    def setUp(self):
        self.tmp = tempfile.TemporaryDirectory()
        self.root = pathlib.Path(self.tmp.name) / 'source'
        self.root.mkdir()
        self.report = pathlib.Path(self.tmp.name) / 'report.json'
        for name, count in module.EXPECTED.items():
            path = self.root / name
            path.parent.mkdir(parents=True, exist_ok=True)
            contents = '\n'.join('"app.revanced.android.gms"' for _ in range(count)) + '\n'
            if name == 'play-services-core/build.gradle':
                contents += 'manifestPlaceholders = [appLabel: "@string/limited_services_app_name"]\n'
            path.write_text(contents)

    def tearDown(self):
        self.tmp.cleanup()

    def test_prepare_and_report(self):
        module.prepare(self.root, self.report)
        data = json.loads(self.report.read_text())
        self.assertEqual(data['applicationId'], 'app.microhub.android.gms')
        self.assertFalse(data['runtimeVerified'])
        self.assertEqual(len(data['files']), 26)
        self.assertEqual(sum(item['replacements'] for item in data['files']), 78)
        gradle = (self.root / 'play-services-core/build.gradle').read_text()
        self.assertIn('appLabel: "MicroHub"', gradle)
        self.assertNotIn('app.revanced', gradle)
        with self.assertRaises(ValueError):
            module.prepare(self.root, self.report)

    def test_new_vendor_reference_fails_before_editing(self):
        extra = self.root / 'unreviewed.txt'
        extra.write_text('app.revanced.android.new\n')
        first = self.root / next(iter(module.EXPECTED))
        before = first.read_bytes()
        with self.assertRaises(ValueError):
            module.prepare(self.root, self.report)
        self.assertEqual(first.read_bytes(), before)
        self.assertFalse(self.report.exists())

    def test_missing_label_fails_before_editing(self):
        gradle = self.root / 'play-services-core/build.gradle'
        before = gradle.read_text().replace('limited_services_app_name', 'changed')
        gradle.write_text(before)
        with self.assertRaises(ValueError):
            module.prepare(self.root, self.report)
        self.assertEqual(gradle.read_text(), before)

if __name__ == '__main__':
    unittest.main()
