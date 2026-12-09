import importlib.util
from pathlib import Path
import tempfile
import unittest

spec = importlib.util.spec_from_file_location('verify', Path(__file__).with_name('verify-preserved-client-actions.py'))
verify = importlib.util.module_from_spec(spec)
spec.loader.exec_module(verify)


class ClientActionTest(unittest.TestCase):
    def make_tree(self, root):
        for action, relative in verify.TARGETS.items():
            path = root / 'smali_classes30' / relative
            path.parent.mkdir(parents=True, exist_ok=True)
            path.write_text('.class public Ltest;\n.method public final A08()Ljava/lang/String;\n    .locals 1\n    const-string v0, "' + action + '"\n    return-object v0\n.end method\n')

    def test_exact_expected_methods(self):
        with tempfile.TemporaryDirectory() as d:
            root = Path(d)
            self.make_tree(root)
            self.assertEqual(verify.verify(root), 11)

    def test_missing_and_wrong_action_fail(self):
        with tempfile.TemporaryDirectory() as d:
            root = Path(d)
            self.make_tree(root)
            action, relative = next(iter(verify.TARGETS.items()))
            path = root / 'smali_classes30' / relative
            path.write_text(path.read_text().replace(action, 'app.microhub' + action.removeprefix('com.google')))
            with self.assertRaises(ValueError):
                verify.verify(root)
            path.unlink()
            with self.assertRaises(ValueError):
                verify.verify(root)


if __name__ == '__main__':
    unittest.main()
