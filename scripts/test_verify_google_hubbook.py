import copy
import importlib.util
from pathlib import Path
import sys
import unittest

sys.path.insert(0, str(Path(__file__).parent))
spec = importlib.util.spec_from_file_location('google_verify', Path(__file__).with_name('verify-google-hubbook.py'))
verify = importlib.util.module_from_spec(spec)
spec.loader.exec_module(verify)


def original():
    return {'permissions': set(verify.CONTACT_CALENDAR_PERMISSIONS) | {'com.google.android.c2dm.permission.RECEIVE', 'com.google.android.gms.permission.AD_ID'},
            'actions': {'com.google.android.c2dm.intent.RECEIVE'},
            'components': {('receiver', 'com.facebook.push.fcm.FcmReceiver'): None},
            'values': set()}


class GoogleRouteTest(unittest.TestCase):
    def test_original_push_and_contact_calendar_preserved(self):
        source = original()
        candidate = copy.deepcopy(source)
        candidate['permissions'].remove('com.google.android.gms.permission.AD_ID')
        self.assertFalse(verify.compare(source, candidate)['runtimeValidated'])

    def test_changed_routes_permissions_or_enabled_state_fail(self):
        for mutation in ('action', 'google_permission', 'contact', 'disabled', 'microhub', 'gmscore'):
            with self.subTest(mutation=mutation):
                source = original()
                candidate = copy.deepcopy(source)
                if mutation == 'action': candidate['actions'].clear()
                elif mutation == 'google_permission': candidate['permissions'].remove('com.google.android.c2dm.permission.RECEIVE')
                elif mutation == 'contact': candidate['permissions'].remove(next(iter(verify.CONTACT_CALENDAR_PERMISSIONS)))
                elif mutation == 'disabled': candidate['components'][('receiver', 'com.facebook.push.fcm.FcmReceiver')] = 0
                elif mutation == 'microhub': candidate['values'].add('app.microhub.android.gms')
                elif mutation == 'gmscore': candidate['values'].add('app.revanced.android.gms')
                with self.assertRaises(ValueError): verify.compare(source, candidate)

    def test_no_evidence_is_not_success(self):
        source = original()
        source['components'].clear()
        with self.assertRaises(ValueError): verify.compare(source, copy.deepcopy(source))
        source = original()
        source['actions'].clear()
        with self.assertRaises(ValueError): verify.compare(source, copy.deepcopy(source))


if __name__ == '__main__': unittest.main()
