"""Synthetic fixtures only; never read real signing credentials during policy tests."""
import base64
import hashlib
import os
from pathlib import Path
import subprocess
import sys
import tempfile
import unittest

SCRIPTS = Path(__file__).resolve().parent

class SigningPolicyTests(unittest.TestCase):
    def run_script(self, name, env, *args):
        return subprocess.run([sys.executable, str(SCRIPTS / name), *map(str, args)],
                              env=env, capture_output=True, text=True)

    def test_missing_signing_input_fails_without_secret_echo(self):
        env = {"PATH": os.environ["PATH"], "ANDROID_DEV_STORE_PASSWORD": "synthetic-private-value"}
        result = self.run_script("restore-development-keystore.py", env)
        self.assertNotEqual(result.returncode, 0)
        self.assertNotIn("synthetic-private-value", result.stdout + result.stderr)

    def test_invalid_base64_fails_closed(self):
        with tempfile.TemporaryDirectory() as directory:
            env = self.fixture_env(directory)
            env["ANDROID_DEV_KEYSTORE_BASE64"] = "not base64!"
            self.assertNotEqual(self.run_script("restore-development-keystore.py", env).returncode, 0)
            self.assertFalse(Path(env["ANDROID_DEV_KEYSTORE_PATH"]).exists())

    def fixture_env(self, directory):
        return {"PATH": os.environ["PATH"], "RUNNER_TEMP": directory,
                "ANDROID_DEV_KEYSTORE_PATH": str(Path(directory) / "development.jks"),
                "ANDROID_DEV_KEYSTORE_BASE64": base64.b64encode(b"synthetic fixture, not a key").decode(),
                "ANDROID_DEV_STORE_PASSWORD": "fixture", "ANDROID_DEV_KEY_PASSWORD": "fixture",
                "ANDROID_DEV_KEY_ALIAS": "fixture", "ANDROID_DEV_CERT_SHA256": "a" * 64}

    def test_temporary_keystore_permissions_are_restricted(self):
        with tempfile.TemporaryDirectory() as directory:
            env = self.fixture_env(directory)
            self.assertEqual(self.run_script("restore-development-keystore.py", env).returncode, 0)
            self.assertEqual(Path(env["ANDROID_DEV_KEYSTORE_PATH"]).stat().st_mode & 0o777, 0o600)

    def test_certificate_match_accepted_and_mismatch_rejected(self):
        with tempfile.TemporaryDirectory() as directory:
            cert = Path(directory) / "public.der"
            cert.write_bytes(b"public synthetic certificate fixture")
            env = {"PATH": os.environ["PATH"], "ANDROID_DEV_CERT_SHA256": hashlib.sha256(cert.read_bytes()).hexdigest()}
            self.assertEqual(self.run_script("verify-development-certificate.py", env, "--der", cert).returncode, 0)
            env["ANDROID_DEV_CERT_SHA256"] = "a" * 64
            self.assertNotEqual(self.run_script("verify-development-certificate.py", env, "--der", cert).returncode, 0)

    def test_single_pinned_apk_certificate_required(self):
        with tempfile.TemporaryDirectory() as directory:
            report = Path(directory) / "report.txt"
            env = {"PATH": os.environ["PATH"], "ANDROID_DEV_CERT_SHA256": "a" * 64}
            report.write_text("Signer #1 certificate SHA-256 digest: " + "a" * 64 + "\n")
            self.assertEqual(self.run_script("verify-development-certificate.py", env, "--apk-report", report).returncode, 0)
            report.write_text(report.read_text() + "Signer #2 certificate SHA-256 digest: " + "a" * 64 + "\n")
            self.assertNotEqual(self.run_script("verify-development-certificate.py", env, "--apk-report", report).returncode, 0)

if __name__ == "__main__":
    unittest.main()
