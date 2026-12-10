import hashlib
import os
from pathlib import Path
import subprocess
import tempfile
import unittest

SCRIPT = Path(__file__).with_name('sign-hubbook-update.sh')
OLD_CERT = b'fake old certificate'
NEW_CERT = b'fake successor certificate'
OLD_HASH = hashlib.sha256(OLD_CERT).hexdigest()
NEW_HASH = hashlib.sha256(NEW_CERT).hexdigest()

FAKE_KEYTOOL = '''#!/usr/bin/env python3
import os, sys
args = sys.argv[1:]
assert '-storepass:env' in args and 'hubbook' in args
path = args[args.index('-keystore') + 1]
sys.stdout.buffer.write(open(path, 'rb').read())
'''
FAKE_APKSIGNER = '''#!/usr/bin/env python3
import os, pathlib, sys
args = sys.argv[1:]
if args[0] == 'verify':
    target = args[-1]
    if os.environ.get('VERIFY_FAIL') == '1': sys.exit(1)
    digest = os.environ['OLD_HASH'] if target == os.environ['PREVIOUS'] else os.environ['NEW_HASH']
    if os.environ.get('BAD_SIGNED_CERT') == '1' and target != os.environ['PREVIOUS']:
        digest = 'f' * 64
    print('Signer #1 certificate SHA-256 digest: ' + digest)
    if os.environ.get('MULTI_SIGNER') == '1': print('Signer #2 certificate SHA-256 digest: ' + digest)
elif args[0] in ('rotate', 'sign'):
    assert '--ks-pass' in args and 'pass:' not in ' '.join(args)
    target = pathlib.Path(args[args.index('--out') + 1])
    target.write_bytes(b'fake ' + args[0].encode())
else: sys.exit(1)
'''
FAKE_AAPT = '''#!/usr/bin/env python3
import os, sys
previous = sys.argv[-1] == os.environ['PREVIOUS']
name = os.environ.get('OLD_PACKAGE' if previous else 'NEW_PACKAGE', 'com.facebook.hub')
version = os.environ.get('OLD_VERSION' if previous else 'NEW_VERSION', '707827135')
print("package: name='%s' versionCode='%s' versionName='fixture'" % (name, version))
'''
FAKE_ZIPALIGN = '''#!/usr/bin/env bash
[[ "${ALIGN_FAIL:-0}" != 1 ]]
'''


class UpdateSigningTests(unittest.TestCase):
    def setUp(self):
        self.temp = tempfile.TemporaryDirectory()
        self.addCleanup(self.temp.cleanup)
        root = Path(self.temp.name)
        bindir = root / 'bin'
        bindir.mkdir()
        sdk = root / 'sdk/build-tools/35.0.0'
        sdk.mkdir(parents=True)
        for path, text in ((bindir / 'keytool', FAKE_KEYTOOL), (sdk / 'apksigner', FAKE_APKSIGNER),
                           (sdk / 'aapt', FAKE_AAPT), (sdk / 'zipalign', FAKE_ZIPALIGN)):
            path.write_text(text)
            path.chmod(0o755)
        self.previous = root / 'previous.apk'
        self.previous.write_bytes(b'previous')
        self.input = root / 'input.apk'
        self.input.write_bytes(b'input')
        self.old_key = root / 'old.p12'
        self.old_key.write_bytes(OLD_CERT)
        self.new_key = root / 'new.p12'
        self.new_key.write_bytes(NEW_CERT)
        self.output = root / 'out' / 'update.apk'
        self.env = {**os.environ, 'PATH': f'{bindir}:{os.environ["PATH"]}', 'ANDROID_HOME': str(root / 'sdk'),
                    'HUBBOOK_PREVIOUS_KEYSTORE': str(self.old_key), 'HUBBOOK_PREVIOUS_KEYSTORE_PASSWORD': 'old-test-secret',
                    'HUBBOOK_PREVIOUS_SIGNER_SHA256': OLD_HASH, 'HUBBOOK_KEYSTORE': str(self.new_key),
                    'HUBBOOK_KEYSTORE_PASSWORD': 'new-test-secret', 'HUBBOOK_SIGNER_SHA256': NEW_HASH,
                    'OLD_HASH': OLD_HASH, 'NEW_HASH': NEW_HASH, 'PREVIOUS': str(self.previous)}

    def run_sign(self, **changes):
        return subprocess.run(['bash', str(SCRIPT), str(self.previous), str(self.input), str(self.output)],
                              env={**self.env, **changes}, capture_output=True, text=True)

    def test_valid_fixture_and_no_password_in_output(self):
        result = self.run_sign()
        self.assertEqual(result.returncode, 0, result.stderr)
        self.assertEqual(self.output.read_bytes(), b'fake sign')
        self.assertNotIn('old-test-secret', result.stdout + result.stderr)
        self.assertNotIn('new-test-secret', result.stdout + result.stderr)

    def test_fails_closed_without_replacing_output(self):
        self.output.parent.mkdir()
        self.output.write_bytes(b'existing')
        cases = [dict(HUBBOOK_PREVIOUS_SIGNER_SHA256='f' * 64),
                 dict(HUBBOOK_SIGNER_SHA256='f' * 64),
                 dict(OLD_HASH='f' * 64), dict(BAD_SIGNED_CERT='1'), dict(MULTI_SIGNER='1'),
                 dict(NEW_VERSION='707827134'), dict(NEW_VERSION='2147483647'),
                 dict(OLD_VERSION='2147483647'), dict(NEW_PACKAGE='com.facebook.katana'),
                 dict(OLD_PACKAGE='com.facebook.katana'), dict(ALIGN_FAIL='1'), dict(VERIFY_FAIL='1')]
        for changes in cases:
            with self.subTest(changes=changes):
                result = self.run_sign(**changes)
                self.assertNotEqual(result.returncode, 0, result.stdout)
                self.assertEqual(self.output.read_bytes(), b'existing')

    def test_distinct_key_and_output_required(self):
        self.assertNotEqual(self.run_sign(HUBBOOK_SIGNER_SHA256=OLD_HASH).returncode, 0)
        cmd = ['bash', str(SCRIPT), str(self.previous), str(self.input), str(self.old_key)]
        self.assertNotEqual(subprocess.run(cmd, env=self.env, capture_output=True).returncode, 0)
        self.assertEqual(self.old_key.read_bytes(), OLD_CERT)


if __name__ == '__main__':
    unittest.main()
