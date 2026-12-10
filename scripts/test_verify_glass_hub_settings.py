import importlib.util
from pathlib import Path
import tempfile
import unittest

spec = importlib.util.spec_from_file_location('verify', Path(__file__).with_name('verify-glass-hub-settings.py'))
verify = importlib.util.module_from_spec(spec)
spec.loader.exec_module(verify)


class GlassVerificationTest(unittest.TestCase):
    def test_present_and_missing_fail_closed(self):
        with tempfile.TemporaryDirectory() as d:
            root = Path(d)
            colors = root / 'smali_classes9' / verify.COLORS
            dialog = root / 'smali_classes9' / verify.DIALOG
            colors.parent.mkdir(parents=True)
            values = [0xffe2ebf3, 0xff142339, 0xffeaf1f7, 0xff25374b, 0xffddeaf4, 0xff20344a]
            backgrounds = [0xffeef5fa, 0xffcddfed, 0xff1d344a, 0xff101d2f]
            def render(v):
                # Smali commonly prints signed constants and array payloads.
                return 'Landroid/graphics/drawable/GradientDrawable;\n' + '\n'.join('    ' + hex(x - 2**32) for x in v)
            colors.write_text(render(values))
            dialog.write_text(render(backgrounds))
            verify.verify(root)
            dialog.write_text(render(backgrounds[:-1]))
            with self.assertRaises(ValueError):
                verify.verify(root)
            dialog.unlink()
            with self.assertRaises(ValueError):
                verify.verify(root)


if __name__ == '__main__':
    unittest.main()
