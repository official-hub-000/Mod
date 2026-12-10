import importlib.util
import json
import hashlib
from unittest.mock import patch
from pathlib import Path
import tempfile
import unittest

spec = importlib.util.spec_from_file_location('feature_defaults', Path(__file__).with_name('configure-hubbook-feature-defaults.py'))
mod = importlib.util.module_from_spec(spec)
spec.loader.exec_module(mod)


def fixture():
    settings = 'import static java.lang.Boolean.TRUE;\n' + '\n'.join(
        f'new BooleanSetting("{key}", FALSE);' for key in mod.KEYS) + '\n' + mod.QUALITY_OLD + '\n'
    stories = 'StoriesSetting(String key) { super(key, false, false); }'
    notifications = '\n'.join(f'kinds.put("{k}", Group.{v});' for k, v in mod.NOTIFICATION_MAP.items())
    notifications += '\nif (kind == null) return false;\nboolean block = group != null && Utils.settingsReady()\nreturn false;\n        }\n    }'
    return settings, stories, notifications


class FeatureDefaultTest(unittest.TestCase):
    def setUp(self):
        # The synthetic fixture is intentionally not the real pinned source.
        _, _, notifications = fixture()
        mock = patch.object(mod, 'NOTIFICATIONS_SHA256', hashlib.sha256(notifications.encode()).hexdigest())
        mock.start()
        self.addCleanup(mock.stop)

    def test_exact_settings_changed_and_no_preferences_written(self):
        settings, stories, notifications = fixture()
        updated, updated_stories = mod.transform(settings, stories, notifications)
        for key in mod.KEYS:
            self.assertIn(f'new BooleanSetting("{key}", TRUE)', updated)
            updated = updated.replace(f'new BooleanSetting("{key}", TRUE', f'new BooleanSetting("{key}", FALSE')
        self.assertIn(mod.QUALITY_NEW, updated)
        updated = updated.replace(mod.QUALITY_NEW, mod.QUALITY_OLD)
        self.assertEqual(updated, settings)
        self.assertEqual(updated_stories.replace('super(key, true, false);', 'super(key, false, false);'), stories)

    def test_bad_anchor_notification_mapping_or_protected_kind_fail(self):
        settings, stories, notifications = fixture()
        for bad in (notifications.replace('ONTHISDAY', 'CHANGED'),
                    notifications + '\nkinds.put("SECURITY_ALERT", Group.BIRTHDAYS);',
                    notifications + '\nkinds.put("ACCOUNT_REVIEW", Group.BIRTHDAYS);',
                    notifications + '\nkinds.put("BIRTHDAY_REMINDER", Group.EVENTS);',
                    notifications.replace('if (kind == null) return false;', '')):
            with self.assertRaises(ValueError): mod.transform(settings, stories, bad)
        with self.assertRaises(ValueError): mod.transform(settings.replace(mod.QUALITY_OLD, mod.QUALITY_NEW), stories, notifications)
        with self.assertRaises(ValueError): mod.transform(settings + settings, stories, notifications)
        with self.assertRaises(ValueError): mod.transform(settings, stories.replace('false, false', 'true, false'), notifications)

    def test_application_and_failure_are_atomic(self):
        settings, stories, notifications = fixture()
        with tempfile.TemporaryDirectory() as d:
            root = Path(d)
            for relative, text in ((mod.SETTINGS, settings), (mod.STORIES, stories), (mod.NOTIFICATIONS, notifications)):
                path = root / relative
                path.parent.mkdir(parents=True, exist_ok=True)
                path.write_text(text)
            report = root / 'report.json'
            mod.apply(root, report)
            self.assertFalse(json.loads(report.read_text())['runtimeValidated'])
            modified = (root / mod.SETTINGS).read_text()
            with self.assertRaises(ValueError): mod.apply(root, report)
            self.assertEqual((root / mod.SETTINGS).read_text(), modified)


if __name__ == '__main__': unittest.main()
