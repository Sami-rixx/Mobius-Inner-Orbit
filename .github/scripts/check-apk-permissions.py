"""Check packaged permission declarations, not just the source manifest."""
import os
from pathlib import Path
import re

permissions = Path(os.environ.get("AUDIT_DIR", "build/distribution")) .joinpath("apk-permissions.txt").read_text(encoding="utf-8")
actual = set(re.findall(r"uses-permission(?:-sdk-\d+)?: name='([^']+)'", permissions))
expected = {
    "android.permission.SYSTEM_ALERT_WINDOW",
    "android.permission.FOREGROUND_SERVICE",
    "android.permission.POST_NOTIFICATIONS",
    "android.permission.RECEIVE_BOOT_COMPLETED",
}
assert actual == expected, f"Unexpected packaged permissions: {actual ^ expected}"
print("::notice title=APK permissions::Exactly overlay, foreground-service, notification and boot permissions; no INTERNET permission")
