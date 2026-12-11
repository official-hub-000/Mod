import hashlib
import importlib.util
import json
from pathlib import Path
import tempfile
import unittest
from unittest.mock import patch

spec = importlib.util.spec_from_file_location('glass_feed', Path(__file__).with_name('prepare-glass-feed.py'))
mod = importlib.util.module_from_spec(spec)
spec.loader.exec_module(mod)

SOURCE = 'class HomeFeedPicture {\n' + mod.ANCHOR + '\n}\n'


class FeedBackdropTests(unittest.TestCase):
    def setUp(self):
        self.tmp = tempfile.TemporaryDirectory()
        self.addCleanup(self.tmp.cleanup)
        self.root = Path(self.tmp.name)
        path = self.root / mod.PAINTER
        path.parent.mkdir(parents=True)
        path.write_text(SOURCE)
        self.report = self.root / 'report.json'
        mock = patch.object(mod, 'PINNED', hashlib.sha256(SOURCE.encode()).hexdigest())
        mock.start()
        self.addCleanup(mock.stop)

    def test_adds_fallback_without_overwriting_user_picture_branch(self):
        mod.adapt(self.root, self.report)
        text = (self.root / mod.PAINTER).read_text()
        self.assertIn('if (Settings.HOME_FEED_PICTURE.get().isEmpty()) return HubGlassFeed.wanted();', text)
        self.assertIn('if (context == null || !Utils.settingsReady()) return null;', text)
        java = (self.root / mod.ADDITION).read_text()
        self.assertIn('!Settings.TRANSLUCENT_BARS.get() || !DarkMode.hasAnswered()', java)
        self.assertIn('catch (Throwable ignored)', java)
        report = json.loads(self.report.read_text())
        self.assertFalse(report['resourcesModified'])
        self.assertFalse(report['runtimeVerified'])
        with self.assertRaises(ValueError):
            mod.adapt(self.root, self.report)

    def test_unknown_upstream_or_existing_extension_refuses_without_changes(self):
        path = self.root / mod.PAINTER
        path.write_text(SOURCE + '// changed\n')
        with self.assertRaises(ValueError):
            mod.adapt(self.root, self.report)
        self.assertFalse((self.root / mod.ADDITION).exists())
        path.write_text(SOURCE)
        target = self.root / mod.ADDITION
        target.write_text('existing')
        with self.assertRaises(ValueError):
            mod.adapt(self.root, self.report)
        self.assertEqual(path.read_text(), SOURCE)
        self.assertEqual(target.read_text(), 'existing')
        self.assertFalse(self.report.exists())


if __name__ == '__main__':
    unittest.main()
