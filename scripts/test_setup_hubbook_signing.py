import base64
import os
from pathlib import Path
import subprocess
import tempfile
import unittest

SCRIPT = Path(__file__).with_name('setup-hubbook-signing.sh')


class SetupSigningTest(unittest.TestCase):
    def test_requires_secrets_and_never_overwrites_key(self):
        with tempfile.TemporaryDirectory() as d:
            root = Path(d)
            envfile = root / 'env'
            envfile.touch()
            env = {**os.environ, 'RUNNER_TEMP': str(root), 'GITHUB_ENV': str(envfile),
                   'HUBBOOK_KEYSTORE_BASE64': base64.b64encode(b'fake keystore').decode(),
                   'HUBBOOK_KEYSTORE_PASSWORD': 'not-a-real-password', 'HUBBOOK_SIGNER_SHA256': 'a' * 64}
            run = lambda: subprocess.run(['bash', str(SCRIPT)], env=env, capture_output=True)
            env['HUBBOOK_KEYSTORE_BASE64'] = ''
            self.assertNotEqual(run().returncode, 0)
            self.assertFalse((root / 'hubbook-signing.p12').exists())
            env['HUBBOOK_KEYSTORE_BASE64'] = base64.b64encode(b'fake keystore').decode()
            self.assertEqual(run().returncode, 0)
            self.assertEqual((root / 'hubbook-signing.p12').read_bytes(), b'fake keystore')
            self.assertEqual((root / 'hubbook-signing.p12').stat().st_mode & 0o777, 0o600)
            self.assertNotEqual(run().returncode, 0)
            self.assertNotIn('not-a-real-password', envfile.read_text())


if __name__ == '__main__':
    unittest.main()
