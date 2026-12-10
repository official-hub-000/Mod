import importlib.util
from pathlib import Path
import tempfile
import unittest
from zipfile import ZipFile

spec = importlib.util.spec_from_file_location('resources', Path(__file__).with_name('verify-branding-resources.py'))
resources = importlib.util.module_from_spec(spec)
spec.loader.exec_module(resources)


def write_apk(path, res=b'image', manifest=b'manifest', extra=False):
    with ZipFile(path, 'w') as z:
        z.writestr('AndroidManifest.xml', manifest)
        z.writestr('resources.arsc', b'resources')
        z.writestr('res/drawable/icon.png', res)
        z.writestr('classes.dex', b'code')
        if extra:
            z.writestr('res/values/extra.xml', b'extra')


class ResourceTest(unittest.TestCase):
    def test_equal_and_changes_fail(self):
        with tempfile.TemporaryDirectory() as d:
            first, second = Path(d) / 'a.apk', Path(d) / 'b.apk'
            write_apk(first)
            write_apk(second)
            self.assertEqual(resources.verify(first, second), 3)
            for values in ({'res': b'changed'}, {'manifest': b'changed'}, {'extra': True}):
                write_apk(second, **values)
                with self.assertRaises(ValueError):
                    resources.verify(first, second)


if __name__ == '__main__':
    unittest.main()
