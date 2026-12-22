"""Validate the exact bundled font/license and prove both are present unmodified in the APK."""
import os
import sys
from pathlib import Path
import hashlib
import zipfile

def diagnostic(kind, value, tb):
    message = str(value).replace("%", "%25").replace("\n", "%0A").replace("\r", "%0D")
    print(f"::error title=Packaged typography failure::{kind.__name__}: {message}")
    sys.__excepthook__(kind, value, tb)
sys.excepthook = diagnostic

FONT = "app/src/main/res/font/source_serif_4_smtext.otf"
LICENSE = "app/src/main/assets/licenses/source-serif-OFL.txt"
EXPECTED = {
    FONT: "760327b0f9ef55310f11ed5c955693f4841f9b859407e98570d3654422a34d70",
    LICENSE: "c21d7293d87b6d7ab1d0229a2f55b77f33a7613a6a4e66f6693d68d7d8d09464",
}
for path, digest in EXPECTED.items():
    assert hashlib.sha256(Path(path).read_bytes()).hexdigest() == digest, f"Asset mismatch: {path}"
assert Path(FONT).read_bytes()[:4] == b"OTTO", "Expected static OpenType font"
with zipfile.ZipFile(os.environ.get("AUDIT_APK", "app/build/outputs/apk/debug/app-debug.apk")) as apk:
    assert not any("grace_hopper" in name for name in apk.namelist()), "Test photo must not ship in APK"
    # Release AAPT2 may shorten res/font/... paths. Verify exact bytes, not a debug-only ZIP filename.
    font = Path(FONT).read_bytes()
    entries = [entry.filename for entry in apk.infolist() if entry.file_size == len(font) and apk.read(entry) == font]
    assert len(entries) == 1, f"Expected exactly one exact unmodified packaged font, found {entries}"
    assert apk.read("assets/licenses/source-serif-OFL.txt") == Path(LICENSE).read_bytes(), "Packaged full OFL mismatch"
print(f"::notice title=Bundled typography::Source Serif 4 SmText OTF and complete OFL verified in APK; font entry={entries[0]}")
