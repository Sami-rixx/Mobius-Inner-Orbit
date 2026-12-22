import importlib.util
from pathlib import Path
import unittest

spec = importlib.util.spec_from_file_location("apk_version", Path(__file__).with_name("check-apk-version.py"))
module = importlib.util.module_from_spec(spec)
spec.loader.exec_module(module)


class ApkVersionTest(unittest.TestCase):
    source = 'versionCode = 26\nversionName = "0.9.0-m9-workshop"'
    badge = "package: name='com.mobiusmuse.innerorbit' versionCode='26' versionName='0.9.0-m9-workshop'"

    def test_valid_sequential_version(self):
        self.assertIn("versionCode=26", module.verify(self.badge, self.source))

    def test_m8_or_lower_refused(self):
        with self.assertRaises(AssertionError):
            module.verify(self.badge.replace("'26'", "'25'"), self.source.replace("26", "25"))

    def test_packaged_source_mismatch_refused(self):
        with self.assertRaises(AssertionError):
            module.verify(self.badge.replace("'26'", "'24'"), self.source)

    def test_wrong_package_refused(self):
        with self.assertRaises(AssertionError):
            module.verify(self.badge.replace("innerorbit", "wrong"), self.source)

    def test_missing_metadata_refused(self):
        with self.assertRaises(AssertionError):
            module.verify("", self.source)
