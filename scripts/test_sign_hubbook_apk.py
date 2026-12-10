import os
from pathlib import Path
import subprocess
import tempfile
import unittest

SCRIPT = Path(__file__).with_name('sign-hubbook-apk.sh')
DIGEST = 'a' * 64
FAKE_SIGNER = '''#!/usr/bin/env bash
set -eu
if [[ "$1" == sign ]]; then
  shift
  while [[ $# -gt 0 ]]; do
    if [[ "$1" == --out ]]; then shift; out=$1; fi
    shift
  done
  test -n "${HUBBOOK_KEYSTORE_PASSWORD:-}"
  echo signed > "$out"
else
  echo "Signer #1 certificate SHA-256 digest: ${FAKE_DIGEST}"
  if [[ ${FAKE_SECOND:-0} == 1 ]]; then echo "Signer #2 certificate SHA-256 digest: ${FAKE_DIGEST}"; fi
fi
'''


class SigningTest(unittest.TestCase):
    def setUp(self):
        self.temp = tempfile.TemporaryDirectory()
        self.addCleanup(self.temp.cleanup)
        root = Path(self.temp.name)
        signer = root / 'sdk/build-tools/35.0.0/apksigner'
        signer.parent.mkdir(parents=True)
        signer.write_text(FAKE_SIGNER)
        signer.chmod(0o755)
        self.input = root / 'input.apk'
        self.input.write_bytes(b'input')
        self.output = root / 'out/output.apk'
        keystore = root / 'key.p12'
        keystore.write_bytes(b'fake')
        self.env = {**os.environ, 'ANDROID_HOME': str(root / 'sdk'), 'HUBBOOK_KEYSTORE': str(keystore),
                    'HUBBOOK_KEYSTORE_PASSWORD': 'not-a-real-password', 'HUBBOOK_SIGNER_SHA256': DIGEST,
                    'FAKE_DIGEST': DIGEST}

    def run_sign(self):
        return subprocess.run(['bash', str(SCRIPT), str(self.input), str(self.output)], env=self.env, capture_output=True, text=True)

    def test_same_identity_succeeds(self):
        self.assertEqual(self.run_sign().returncode, 0)
        self.assertEqual(self.output.read_text(), 'signed\n')

    def test_wrong_signer_or_multiple_signers_cannot_replace_existing_output(self):
        self.output.parent.mkdir()
        self.output.write_text('previous')
        for changes in ({'FAKE_DIGEST': 'b' * 64}, {'FAKE_SECOND': '1'}):
            env = self.env.copy()
            self.env.update(changes)
            self.assertNotEqual(self.run_sign().returncode, 0)
            self.assertEqual(self.output.read_text(), 'previous')
            self.env = env

    def test_no_default_key_or_invalid_digest(self):
        del self.env['HUBBOOK_KEYSTORE']
        self.assertNotEqual(self.run_sign().returncode, 0)
        self.assertFalse(self.output.exists())
        self.env['HUBBOOK_KEYSTORE'] = str(self.input)
        self.env['HUBBOOK_SIGNER_SHA256'] = 'bad'
        self.assertNotEqual(self.run_sign().returncode, 0)
        self.assertFalse(self.output.exists())


if __name__ == '__main__':
    unittest.main()
