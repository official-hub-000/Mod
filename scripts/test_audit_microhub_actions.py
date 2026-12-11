import importlib.util
from collections import Counter
from pathlib import Path
import tempfile
import unittest

spec = importlib.util.spec_from_file_location('audit', Path(__file__).with_name('audit-microhub-actions.py'))
audit = importlib.util.module_from_spec(spec)
spec.loader.exec_module(audit)


class RoutingAuditTests(unittest.TestCase):
    def test_manifest_only_counts_application_components(self):
        tree = '''E: manifest (line=1)
  E: queries (line=2)
    E: intent (line=3)
      E: action (line=4)
        A: android:name(0x01010003)="query.only" (Raw: "query.only")
  E: application (line=5)
    E: service (line=6)
      A: android:name(0x01010003)="service"
      E: intent-filter (line=7)
        E: action (line=8)
          A: android:name(0x01010003)="service.action" (Raw: "service.action")
    E: receiver (line=9)
      E: intent-filter (line=10)
        E: action (line=11)
          A: android:name(0x01010003)="receiver.action"
'''
        self.assertEqual(audit.service_actions(tree), {'service.action', 'receiver.action'})
        self.assertEqual(audit.service_actions(tree, frozenset({'service'})), {'service.action'})
        with self.assertRaises(ValueError):
            audit.service_actions('E: manifest (line=1)')

    def test_skips_hush_classes_and_counts_real_literals(self):
        with tempfile.TemporaryDirectory() as d:
            root = Path(d)
            p = root / 'smali_classes2/com/facebook/Foo.smali'
            p.parent.mkdir(parents=True)
            p.write_text('.class Lcom/facebook/Foo;\nconst-string v0, "app.microhub.test"\n')
            ext = root / 'smali_classes2/app/morphe/Other.smali'
            ext.parent.mkdir(parents=True)
            ext.write_text('.class Lapp/morphe/Other;\nconst-string v0, "app.microhub.test"\n')
            self.assertEqual(audit.candidate_literals(root, {'app.microhub.test'}), Counter({'app.microhub.test': 1}))

    def test_mismatch_is_reported_without_inventing_runtime_failure(self):
        report = audit.audit(['com.google.example.ACTION'], {'com.google.example.ACTION'}, Counter({'app.microhub.example.ACTION': 1}))
        self.assertEqual(report['referencedActionsNotDeclared'], 1)
        self.assertTrue(report['actions'][0]['originalDeclared'])
        self.assertFalse(report['runtimeVerified'])

    def test_requires_a_smali_tree(self):
        with tempfile.TemporaryDirectory() as d:
            with self.assertRaises(ValueError):
                audit.candidate_literals(Path(d), set())


if __name__ == '__main__':
    unittest.main()
