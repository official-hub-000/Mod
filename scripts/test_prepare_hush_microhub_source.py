import importlib.util
import json
from pathlib import Path
import tempfile
import unittest

spec = importlib.util.spec_from_file_location('prepare_hush', Path(__file__).with_name('prepare-hush-microhub-source.py'))
mod = importlib.util.module_from_spec(spec)
spec.loader.exec_module(mod)

KOTLIN = '''internal const val GMS_CORE_PACKAGE = "app.revanced.android.gms"
internal const val GMS_CORE_VENDOR = "app.revanced"
internal const val GOOGLE_C2DM = "com.google.android.c2dm."
internal const val GMS_CORE_C2DM = "app.revanced.android.c2dm."
internal const val SPOOFED_SIGNATURE_METADATA = "app.revanced.android.gms.SPOOFED_PACKAGE_SIGNATURE"
for (text in GMS_PERMISSIONS + GMS_ACTIONS + GMS_AUTHORITIES) put(text, GMS_CORE_VENDOR + text.removePrefix(GOOGLE_VENDOR))
    val fields = mutableListOf<GmsCoreField>()
    for (owner in classes)
                if (instruction.opcode != Opcode.CONST_STRING && instruction.opcode != Opcode.CONST_STRING_JUMBO) return@forEachIndexed
                gmsCoreText(text)?.let
    val rewritten = texts.map { text -> text.method.texts()[text.index] }.toSet()
    GMS_CORE_REQUIRED_TEXTS.firstOrNull { it !in rewritten }
''' + '\n'.join('"' + action + '"' for action in mod.ORIGINAL_SERVICE_ACTIONS)
JAVA = 'static final String PACKAGE = "app.revanced.android.gms";'

class PrepareTest(unittest.TestCase):
    def setUp(self):
        self.temp = tempfile.TemporaryDirectory()
        self.addCleanup(self.temp.cleanup)
        self.root = Path(self.temp.name)
        for name, content in ((mod.PATCH, KOTLIN), (mod.EXTENSION, JAVA)):
            p = self.root / name
            p.parent.mkdir(parents=True, exist_ok=True)
            p.write_text(content)
        self.report = self.root / 'report.json'

    def test_prepare(self):
        mod.prepare(self.root, self.report)
        kotlin = (self.root / mod.PATCH).read_text()
        self.assertIn('GMS_CORE_PACKAGE = "app.microhub.android.gms"', kotlin)
        self.assertIn('GMS_CORE_C2DM = "app.microhub.android.c2dm.permission."', kotlin)
        self.assertIn('if (text !in unchangedActions)', kotlin)
        self.assertIn('com.google.iid.TOKEN_REQUEST', kotlin)
        for action in mod.ORIGINAL_SERVICE_ACTIONS:
            self.assertIn('"' + action + '"', kotlin)
        # Keep local SignInHubActivity action and unmatched identity credentials
        # on their existing route; do not silently enable telemetry services.
        self.assertNotIn('"com.google.android.gms.auth.GOOGLE_SIGN_IN"', kotlin)
        self.assertNotIn('"com.google.android.gms.identitycredentials.service.START"', kotlin)
        self.assertNotIn('"com.google.android.gms.clearcut.service.START"', kotlin)
        self.assertNotIn('"com.google.android.gms.common.telemetry.service.START"', kotlin)
        self.assertNotIn('"com.google.android.gms.auth.account.authapi.START"', kotlin)
        self.assertNotIn('"com.google.android.gms.auth.api.identity.service.credentialsaving.START"', kotlin)
        self.assertNotIn('"com.google.android.gms.fido.fido2.regular.START"', kotlin)
        self.assertIn('!in seenConstants', kotlin)
        self.assertIn('app.microhub.android.gms', (self.root / mod.EXTENSION).read_text())
        self.assertFalse(json.loads(self.report.read_text())['runtimeVerified'])

    def test_modified_anchor_writes_nothing(self):
        p = self.root / mod.EXTENSION
        p.write_text(JAVA.replace('app.revanced', 'unexpected'))
        with self.assertRaises(ValueError):
            mod.prepare(self.root, self.report)
        self.assertEqual(KOTLIN, (self.root / mod.PATCH).read_text())
        self.assertFalse(self.report.exists())

    def test_refuses_second_application(self):
        mod.prepare(self.root, self.report)
        with self.assertRaises(ValueError):
            mod.prepare(self.root, self.report)

if __name__ == '__main__':
    unittest.main()
