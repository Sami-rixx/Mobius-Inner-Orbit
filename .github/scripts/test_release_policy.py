import importlib.util
from pathlib import Path
import unittest
spec = importlib.util.spec_from_file_location("release", Path(__file__).with_name("check-release.py"))
m = importlib.util.module_from_spec(spec); spec.loader.exec_module(m)
class ReleasePolicyTest(unittest.TestCase):
    tree = 'A: android:allowBackup(0x01010280)=(type 0x12)0x0\nA: android:usesCleartextTraffic(0x010104ec)=(type 0x12)0x0'
    def test_release_policy(self): m.verify('package:', self.tree)
    def test_debuggable_and_unsafe_flags_refused(self):
        with self.assertRaises(AssertionError): m.verify('application-debuggable', self.tree)
        for name in ('debuggable', 'testOnly', 'allowBackup', 'usesCleartextTraffic'):
            with self.assertRaises(AssertionError): m.verify('', self.tree + f'\nA: android:{name}(0x123)=(type 0x12)0xffffffff')
    def test_missing_explicit_policy_refused(self):
        with self.assertRaises(AssertionError): m.verify('', '')
