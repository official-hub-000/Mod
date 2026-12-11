import importlib.util
from pathlib import Path
import tempfile
import unittest

spec = importlib.util.spec_from_file_location('audit', Path(__file__).with_name('audit-microhub-push-routing.py'))
audit = importlib.util.module_from_spec(spec)
spec.loader.exec_module(audit)


class RoutingAuditTest(unittest.TestCase):
    def setUp(self):
        self.tmp = tempfile.TemporaryDirectory()
        self.root = Path(self.tmp.name)
        self.micro = self.root / 'micro'
        self.hush = self.root / 'hush'
        self.put(self.micro, 'play-services-core/src/main/AndroidManifest.xml', '''<manifest xmlns:android="http://schemas.android.com/apk/res/android"><application><service android:name="org.microg.gms.gcm.PushRegisterService"><intent-filter><action android:name="app.microhub.android.c2dm.intent.REGISTER"/><action android:name="app.microhub.android.c2dm.intent.UNREGISTER"/></intent-filter></service></application></manifest>''')
        self.put(self.micro, 'play-services-basement/src/main/java/org/microg/gms/gcm/GcmConstants.java', '\n'.join(f'String ACTION_C2DM_{s} = "app.microhub.android.c2dm.intent.{s}";' for s in ('REGISTER', 'UNREGISTER')))
        self.put(self.micro, 'play-services-core/src/main/kotlin/org/microg/gms/gcm/PushRegisterService.kt', '\n'.join(f'ACTION_C2DM_{s} == intent.action' for s in ('REGISTER', 'UNREGISTER')))
        self.put(self.hush, 'patches/src/main/kotlin/app/morphe/patches/facebook/misc/gmscore/GmsCoreSupportPatch.kt', 'for (text in GMS_PERMISSIONS + GMS_ACTIONS + GMS_AUTHORITIES) put(text, GMS_CORE_VENDOR + text.removePrefix(GOOGLE_VENDOR))\n"com.google.android.c2dm.intent.REGISTER"\n"com.google.android.c2dm.intent.UNREGISTER"')
        self.addCleanup(self.tmp.cleanup)

    def put(self, root, name, text):
        path = root / name
        path.parent.mkdir(parents=True, exist_ok=True)
        path.write_text(text)

    def test_matching_source_passes_narrow_guard(self):
        self.assertEqual([], audit.audit(self.micro, self.hush))

    def test_original_google_actions_fail_closed(self):
        for name in ('play-services-core/src/main/AndroidManifest.xml', 'play-services-basement/src/main/java/org/microg/gms/gcm/GcmConstants.java'):
            path = self.micro / name
            path.write_text(path.read_text().replace('app.microhub.android.c2dm', 'com.google.android.c2dm'))
        errors = audit.audit(self.micro, self.hush)
        self.assertEqual(4, len(errors))
        self.assertTrue(any('does not declare routed action' in e for e in errors))
        self.assertTrue(any('handler constant' in e for e in errors))

    def test_changed_hush_logic_fails_closed(self):
        path = self.hush / 'patches/src/main/kotlin/app/morphe/patches/facebook/misc/gmscore/GmsCoreSupportPatch.kt'
        path.write_text(path.read_text().replace('removePrefix', 'otherOperation'))
        self.assertTrue(any('rewrite logic changed' in e for e in audit.audit(self.micro, self.hush)))


if __name__ == '__main__':
    unittest.main()
