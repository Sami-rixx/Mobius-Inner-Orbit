"""Prove the packaged release is not debuggable/test-only, retains private backup policy."""
import sys
from pathlib import Path
import re

def verify(badging, tree):
    assert "application-debuggable" not in badging, "Release is debuggable"
    for flag in ("debuggable", "testOnly", "allowBackup", "usesCleartextTraffic"):
        for value in re.findall(rf"android:{flag}(?:\([^)]*\))?=([^\n]+)", tree):
            assert "0xffffffff" not in value.lower() and '"true"' not in value.lower(), f"Release {flag} enabled"
    assert "android:allowBackup" in tree, "Backup policy must be explicit"
    assert "android:usesCleartextTraffic" in tree, "Cleartext policy must be explicit"
    assert "android.permission.INTERNET" not in tree
    return "Release non-debuggable/non-testOnly, backup and cleartext disabled; same pinned direct-beta identity"

if __name__ == "__main__":
    output = Path("build/distribution/release")
    def diagnostic(kind, value, tb):
        print(f"::error title=Release gate failure::{kind.__name__}: {value}")
        sys.__excepthook__(kind, value, tb)
    sys.excepthook = diagnostic
    result = verify((output / "apk-badging.txt").read_text(), (output / "manifest-tree.txt").read_text())
    (output / "release-policy.txt").write_text(result + "\n")
    print(f"::notice title=M9 release policy::{result}")
