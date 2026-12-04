"""Fail closed, without echoing secrets. Private signing material stays outside the checkout."""
import base64
import binascii
import os
from pathlib import Path
import re

required = (
    "ANDROID_DEV_KEYSTORE_BASE64", "ANDROID_DEV_STORE_PASSWORD", "ANDROID_DEV_KEY_ALIAS",
    "ANDROID_DEV_KEY_PASSWORD", "ANDROID_DEV_KEYSTORE_PATH", "ANDROID_DEV_CERT_SHA256",
)
for name in required:
    if not os.environ.get(name, "").strip():
        raise SystemExit(f"Missing required development signing input: {name}")
fingerprint = re.sub(r"[:\s]", "", os.environ["ANDROID_DEV_CERT_SHA256"]).lower()
if not re.fullmatch(r"[0-9a-f]{64}", fingerprint):
    raise SystemExit("ANDROID_DEV_CERT_SHA256 must identify one SHA-256 certificate")
try:
    data = base64.b64decode("".join(os.environ["ANDROID_DEV_KEYSTORE_BASE64"].split()), validate=True)
except (ValueError, binascii.Error):
    raise SystemExit("Invalid development keystore encoding") from None
if not data:
    raise SystemExit("Empty development keystore")
path = Path(os.environ["ANDROID_DEV_KEYSTORE_PATH"])
runner_temp = Path(os.environ["RUNNER_TEMP"]).resolve()
if path.resolve().parent != runner_temp:
    raise SystemExit("Development keystore must stay in runner temporary storage")
fd = os.open(path, os.O_WRONLY | os.O_CREAT | os.O_TRUNC, 0o600)
with os.fdopen(fd, "wb") as stream:
    stream.write(data)
os.chmod(path, 0o600)
print("Required development keystore restored to restricted temporary storage.")
