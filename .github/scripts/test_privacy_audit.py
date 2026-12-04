import importlib.util
from pathlib import Path
import unittest
spec = importlib.util.spec_from_file_location("privacy", Path(__file__).with_name("audit-privacy.py"))
m = importlib.util.module_from_spec(spec)
spec.loader.exec_module(m)
class PrivacyAuditTest(unittest.TestCase):
    manifest = Path("app/src/main/AndroidManifest.xml").read_text()
    def test_exact_approved_manifest(self):
        self.assertEqual(4, len(m.verify_manifest(self.manifest)))
    def test_network_permission_refused(self):
        with self.assertRaises(AssertionError): m.verify_manifest(self.manifest.replace("<application", '<uses-permission android:name="android.permission.INTERNET"/><application'))
    def test_boot_removal_refused(self):
        with self.assertRaises(AssertionError): m.verify_manifest(self.manifest.replace('<uses-permission android:name="android.permission.RECEIVE_BOOT_COMPLETED" />', ""))
    def test_backup_and_exported_service_refused(self):
        for text in (self.manifest.replace('allowBackup="false"', 'allowBackup="true"'), self.manifest.replace('android:exported="false"', 'android:exported="true"')):
            with self.assertRaises(AssertionError): m.verify_manifest(text)
    def test_tracker_and_network_source_refused(self):
        for text in ('import com.google.firebase.Analytics', 'java.net.URL("x")', 'android.webkit.WebView', 'com.mixpanel.Client'):
            with self.assertRaises(AssertionError): m.verify_code(text)
    def test_dependency_inventory_and_unreviewed_group_refused(self):
        m.verify_dependencies('+--- androidx.datastore:datastore:1.1.7\n\\--- org.jetbrains.kotlin:kotlin-stdlib:2.1.20')
        for text in ('', '+--- com.unknown:tracker:1.0', '+--- androidx.datastore:datastore:1.1.7 FAILED'):
            with self.assertRaises(AssertionError): m.verify_dependencies(text)

    def test_datastore_okio_io_allowed_but_not_other_square_sdk(self):
        m.verify_dependencies('+--- com.squareup.okio:okio-jvm:3.4.0')
        for text in ('+--- com.squareup.okio:telemetry:1.0', '+--- com.squareup.okhttp3:okhttp:4.0'):
            with self.assertRaises(AssertionError): m.verify_dependencies(text)
