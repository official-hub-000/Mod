#!/usr/bin/env python3
import importlib.util
import pathlib
import tempfile
import unittest
from unittest.mock import patch

script = pathlib.Path(__file__).with_name('rename-hush-menu-entry.py')
spec = importlib.util.spec_from_file_location('hub_menu', script)
module = importlib.util.module_from_spec(spec)
spec.loader.exec_module(module)

EXAMPLE = '''.class public final Lapp/morphe/extension/facebook/menu/MenuSettingsRow;
.super Ljava/lang/Object;

.method public static withRow(Ljava/util/List;)Ljava/util/List;
    .locals 3
    const-string v1, "Hushfacebook settings"
    invoke-static {v0, v1}, Lapp/morphe/extension/shared/L10n;->t(Landroid/content/Context;Ljava/lang/String;)Ljava/lang/String;
    return-object p0
.end method

.method public static onTap(Landroid/view/View;J)Z
    .locals 1
    const-string v0, "Hushfacebook settings"
    return v0
.end method
'''

class RenameTest(unittest.TestCase):
    def test_changes_only_menu_label(self):
        result = module.transform(EXAMPLE)
        self.assertIn('const-string v1, "Hub"', result)
        self.assertEqual(result.count('"Hushfacebook settings"'), 1)
        self.assertIn('onTap', result)

    def test_jumbo_is_supported(self):
        self.assertIn('const-string/jumbo v1, "Hub"', module.transform(EXAMPLE.replace('const-string v1', 'const-string/jumbo v1')))

    def test_unexpected_input_fails_closed(self):
        for bad in [EXAMPLE.replace('withRow', 'other'), EXAMPLE.replace(module.LOCALIZE, 'other'),
                    EXAMPLE.replace('const-string v1', 'sget-object v1'), EXAMPLE + EXAMPLE,
                    EXAMPLE.replace(module.CLASS, 'Lother/Class;')]:
            with self.subTest(bad=bad), self.assertRaises(ValueError):
                module.transform(bad)
        with self.assertRaises(ValueError):
            module.transform(module.transform(EXAMPLE))

    def test_command_requires_exactly_one_target(self):
        with tempfile.TemporaryDirectory() as tmp:
            root = pathlib.Path(tmp)
            with patch('sys.argv', ['rename', str(root)]):
                self.assertEqual(module.main(), 1)
            target = root / 'smali_classes4' / module.CLASS_PATH
            target.parent.mkdir(parents=True)
            target.write_text(EXAMPLE)
            with patch('sys.argv', ['rename', str(root)]):
                self.assertEqual(module.main(), 0)
            self.assertIn('"Hub"', target.read_text())
            second = root / 'smali_classes5' / module.CLASS_PATH
            second.parent.mkdir(parents=True)
            second.write_text(EXAMPLE)
            before = target.read_bytes()
            with patch('sys.argv', ['rename', str(root)]):
                self.assertEqual(module.main(), 1)
            self.assertEqual(target.read_bytes(), before)

if __name__ == '__main__':
    unittest.main()
