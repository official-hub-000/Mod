import importlib.util
import json
from pathlib import Path
import tempfile
import unittest

spec = importlib.util.spec_from_file_location('defaults', Path(__file__).with_name('configure-glass-navigation.py'))
defaults = importlib.util.module_from_spec(spec)
spec.loader.exec_module(defaults)


def fixture():
    return 'import static java.lang.Boolean.TRUE;\n' + '\n'.join(old for old, _ in defaults.DEFAULTS.values()) + '\n'


class GlassDefaultsTest(unittest.TestCase):
    def test_only_the_named_defaults_change(self):
        original = fixture() + 'new BooleanSetting("other", FALSE);\n'
        updated = defaults.transform(original)
        for old, new in defaults.DEFAULTS.values():
            self.assertNotIn(old, updated)
            self.assertEqual(updated.count(new), 1)
            updated = updated.replace(new, old, 1)
        self.assertEqual(updated, original)

    def test_unexpected_or_duplicate_anchor_fails_before_write(self):
        with tempfile.TemporaryDirectory() as d:
            root = Path(d)
            target = root / defaults.SETTINGS
            target.parent.mkdir(parents=True)
            old = fixture().replace('FALSE', 'TRUE', 1)
            target.write_text(old)
            report = root / 'changes.json'
            with self.assertRaises(ValueError):
                defaults.apply(root, report)
            self.assertEqual(target.read_text(), old)
            self.assertFalse(report.exists())
            with self.assertRaises(ValueError):
                defaults.transform(fixture() + next(iter(defaults.DEFAULTS.values()))[0])

    def test_report_and_second_application(self):
        with tempfile.TemporaryDirectory() as d:
            root = Path(d)
            target = root / defaults.SETTINGS
            target.parent.mkdir(parents=True)
            target.write_text(fixture())
            report = root / 'changes.json'
            defaults.apply(root, report)
            data = json.loads(report.read_text())
            self.assertTrue(data['onlyUnsavedPreferences'])
            self.assertFalse(data['resourcesModified'])
            self.assertFalse(data['runtimeValidated'])
            with self.assertRaises(ValueError):
                defaults.apply(root, report)


if __name__ == '__main__':
    unittest.main()
