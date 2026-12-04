import importlib.util
from pathlib import Path
import unittest

spec = importlib.util.spec_from_file_location("apk_version", Path(__file__).with_name("check-apk-version.py"))
module = importlib.util.module_from_spec(spec)
spec.loader.exec_module(module)


class ApkVersionTest(unittest.TestCase):
    source = 'versionCode = 22\nversionName = "0.7.0-m7"'
    badge = "package: name='com.mobiusmuse.innerorbit' versionCode='22' versionName='0.7.0-m7'"

    def test_valid_sequential_version(self):
        self.assertIn("versionCode=22", module.verify(self.badge, self.source))

    def test_m6_or_lower_refused(self):
        with self.assertRaises(AssertionError):
            module.verify(self.badge.replace("'22'", "'19'"), self.source.replace("22", "19"))

    def test_packaged_source_mismatch_refused(self):
        with self.assertRaises(AssertionError):
            module.verify(self.badge.replace("'22'", "'21'"), self.source)

    def test_wrong_package_refused(self):
        with self.assertRaises(AssertionError):
            module.verify(self.badge.replace("innerorbit", "wrong"), self.source)

    def test_missing_metadata_refused(self):
        with self.assertRaises(AssertionError):
            module.verify("", self.source)
