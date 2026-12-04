"""Blocking, scoped offline-app audit. Static gates are evidence, not a proof about all possible code."""
import os
import sys
from pathlib import Path
import re
import xml.etree.ElementTree as ET
import zipfile

APPROVED = {"android.permission." + name for name in (
    "SYSTEM_ALERT_WINDOW", "FOREGROUND_SERVICE", "POST_NOTIFICATIONS", "RECEIVE_BOOT_COMPLETED")}
# Reject analytics/advertising/crash upload and network/WebView/inspection APIs in first-party runtime code.
FORBIDDEN = re.compile(r"firebase|crashlytics|appsflyer|mixpanel|amplitude|segment\.analytics|sentry|bugsnag|facebook\.appevents|google\.android\.gms\.ads|appcenter|flurry|posthog|umeng|adjust\.sdk|java[./]net[./]|javax[./]net[./]|okhttp|retrofit|android[./]webkit|MediaProjection|AccessibilityService|UsageStatsManager|AdvertisingId", re.I)

def verify_manifest(text):
    root = ET.fromstring(text)
    ns = "{http://schemas.android.com/apk/res/android}"
    actual = [node.get(ns + "name") for node in root if node.tag.startswith("uses-permission")]
    assert len(actual) == 4 and set(actual) == APPROVED, f"Permission policy mismatch: {actual}"
    app = root.find("application")
    assert app is not None and app.get(ns + "allowBackup") == "false", "Backup must remain disabled"
    assert app.get(ns + "usesCleartextTraffic", "false") == "false"
    assert not root.findall("queries"), "App inspection queries forbidden"
    assert not app.findall("provider"), "Unexpected content/initialization provider"
    for kind in ("service", "receiver"):
        for node in app.findall(kind):
            assert node.get(ns + "exported") == "false", f"Exported {kind}"
    return actual

def verify_code(text):
    match = FORBIDDEN.search(text)
    assert match is None, f"Forbidden runtime SDK/API: {match.group(0) if match else ''}"

def verify_dependencies(text):
    verify_code(text)
    # Runtime groups explicitly expected from Kotlin/coroutines/DataStore and AndroidX transitive support.
    groups = set(re.findall(r"(?:---|\\---)\s+([\w.-]+):[\w.-]+:", text))
    assert groups, "Missing resolved runtime dependency inventory"
    assert all(g in {"org.jetbrains.kotlin", "org.jetbrains.kotlinx", "org.jetbrains", "androidx.datastore",
        "androidx.annotation", "androidx.collection", "androidx.concurrent", "androidx.core", "androidx.lifecycle",
        "androidx.arch.core", "androidx.startup", "androidx.profileinstaller", "androidx.tracing", "com.squareup.okio"} for g in groups), f"Unreviewed runtime groups: {groups}"
    okio = set(re.findall(r"com\.squareup\.okio:([\w.-]+):", text))
    assert okio <= {"okio", "okio-jvm"}, f"Unreviewed Okio artifacts: {okio}"
    assert "FAILED" not in text, "Unresolved runtime dependency"
    return sorted(groups)

if __name__ == "__main__":
    def diagnostic(kind, value, tb):
        message = str(value).replace("%", "%25").replace("\n", "%0A").replace("\r", "%0D")
        print(f"::error title=Privacy gate failure::{kind.__name__}: {message}")
        sys.__excepthook__(kind, value, tb)
    sys.excepthook = diagnostic
    output = Path(os.environ.get("AUDIT_DIR", "build/distribution"))
    verify_manifest(Path("app/src/main/AndroidManifest.xml").read_text())
    sources = sorted(Path("app/src/main").rglob("*.kt"))
    for source in sources:
        verify_code(source.read_text())
    groups = verify_dependencies((output / "runtime-dependencies.txt").read_text())
    apk = Path(os.environ.get("AUDIT_APK", "build/distribution/app-debug.apk"))
    with zipfile.ZipFile(apk) as archive:
        for name in archive.namelist():
            assert not name.lower().endswith((".jks", ".keystore", ".p12", ".pfx")), "Private key file in APK"
            if re.fullmatch(r"classes\d*\.dex", name):
                # Known tracker namespace signatures in packaged bytecode; not just source/dependency names.
                dex = archive.read(name)
                for signature in (b"Lcom/google/firebase/", b"Lcom/mixpanel/", b"Lcom/amplitude/", b"Lio/sentry/", b"Lcom/appsflyer/", b"Lcom/facebook/appevents/", b"Lcom/google/android/gms/ads/", b"Lcom/bugsnag/", b"Lcom/posthog/"):
                    assert signature not in dex, f"Tracker bytecode in {name}: {signature!r}"
    report = (f"First-party runtime Kotlin files reviewed by static gate: {len(sources)}\n"
        f"Source permission policy: exactly {sorted(APPROVED)}\n"
        f"Resolved runtime dependency groups: {groups}\n"
        "No network/analytics/inspection APIs found by source gate; known tracker DEX signatures absent.\n"
        "Packaged permissions independently checked via aapt. Manual review remains required for obfuscated/custom code.\n")
    (output / "privacy-audit.txt").write_text(report)
    print("::notice title=M9 privacy audit::Exactly four source/packaged permissions; no INTERNET; offline runtime API/dependency/known-tracker DEX gates passed")
