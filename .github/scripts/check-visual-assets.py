"""Validate the exact bundled font/license and prove both are present unmodified in the APK."""
import os
from pathlib import Path
import hashlib
import zipfile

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
    for source, entry in [(FONT, "res/font/source_serif_4_smtext.otf"), (LICENSE, "assets/licenses/source-serif-OFL.txt")]:
        assert apk.read(entry) == Path(source).read_bytes(), f"Packaged font/license mismatch: {entry}"
print("::notice title=Bundled typography::Source Serif 4 SmText OTF and complete OFL verified in APK")
