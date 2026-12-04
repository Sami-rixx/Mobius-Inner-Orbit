"""Verify both the restored keystore's public DER certificate and the signed APK's certificate."""
import argparse
import hashlib
import os
from pathlib import Path
import re

parser = argparse.ArgumentParser()
group = parser.add_mutually_exclusive_group(required=True)
group.add_argument("--der", type=Path)
group.add_argument("--apk-report", type=Path)
args = parser.parse_args()
expected = re.sub(r"[:\s]", "", os.environ.get("ANDROID_DEV_CERT_SHA256", "")).lower()
if not re.fullmatch(r"[0-9a-f]{64}", expected):
    raise SystemExit("Missing or invalid expected development certificate fingerprint")
if args.der:
    actual = hashlib.sha256(args.der.read_bytes()).hexdigest()
else:
    report = args.apk_report.read_text(encoding="utf-8")
    matches = re.findall(r"^Signer #(\d+) certificate SHA-256 digest: ([0-9a-fA-F]+)\s*$", report, re.M)
    if len(matches) != 1 or matches[0][0] != "1":
        raise SystemExit("Expected exactly one APK signing certificate")
    actual = matches[0][1].lower()
if actual != expected:
    raise SystemExit("Development certificate mismatch: APK delivery refused")
print(f"::notice title=Development certificate verified::SHA-256 {actual}")
