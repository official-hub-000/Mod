import importlib.util
from pathlib import Path
import tempfile
import unittest

spec = importlib.util.spec_from_file_location('branding', Path(__file__).with_name('brand-hub-settings-header.py'))
branding = importlib.util.module_from_spec(spec)
spec.loader.exec_module(branding)

SMALI = '''.class final Lapp/morphe/extension/facebook/settings/SettingsHeader;
.super Ljava/lang/Object;
.method static addTo(Landroid/widget/LinearLayout;)Landroid/widget/TextView;
    .locals 2
    const-string v1, "Hushfacebook"
    invoke-virtual {v0, v1}, Landroid/widget/TextView;->setText(Ljava/lang/CharSequence;)V
    return-object v0
.end method
.method static attribution()Ljava/lang/String;
    const-string v0, "Hushfacebook"
    return-object v0
.end method
'''


class BrandingTest(unittest.TestCase):
    def test_only_header_text_changes_and_attribution_remains(self):
        result = branding.transform(SMALI)
        branding.verify(result)
        self.assertEqual(result.count('"Hub"'), 1)
        self.assertEqual(result.count('"Hushfacebook"'), 1)
        self.assertEqual(result.replace('"Hub"', '"Hushfacebook"', 1), SMALI)

    def test_unexpected_header_fails_closed(self):
        for text in (SMALI.replace('"Hushfacebook"', '"Other"', 1), SMALI.replace('->setText(', '->other(', 1), SMALI.replace('addTo(', 'other(', 1)):
            with self.assertRaises(ValueError):
                branding.transform(text)
        with self.assertRaises(ValueError):
            branding.transform(branding.transform(SMALI))

    def test_jumbo_supported(self):
        result = branding.transform(SMALI.replace('const-string v1', 'const-string/jumbo v1'))
        branding.verify(result)

    def test_exactly_one_class(self):
        with tempfile.TemporaryDirectory() as d:
            root = Path(d)
            with self.assertRaises(ValueError):
                branding.header_file(root)
            for folder in ('smali', 'smali_classes2'):
                path = root / folder / branding.CLASS_PATH
                path.parent.mkdir(parents=True)
                path.write_text(SMALI)
            with self.assertRaises(ValueError):
                branding.header_file(root)


if __name__ == '__main__':
    unittest.main()
