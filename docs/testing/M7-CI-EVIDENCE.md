# M7 rotation and lifecycle CI evidence

Subsequent founder result: **M7 accepted**. Installation succeeded; explicitly
Enabled once to establish recovery intent. Previous/Next works, screen-off and
expanded rotation pauses confirmed, BOOT_COMPLETED restored island after reboot.
These founder reports are separate from the historical CI/agent limitations below.

M1–M6 founder-accepted. M7 physical RS4 gates pending, no agent device/performance
claim. M8/M9 unimplemented. Founder-confirmed Play Protect installer interception
and cautious temporary workaround are documented in PHONE-INSTALL.md.

| Increment | Commit | Run | Result |
|---|---|---|---|
| (a) rotation/timer/manual navigation | `4e95dc8` | [47295665423](https://github.com/Sami-rixx/Mobius-Inner-Orbit/actions/runs/47295665423) | Success,277 JVM tests; code20 |
| (b) screen/interaction/battery pause | `ac02901` | [47296004559](https://github.com/Sami-rixx/Mobius-Inner-Orbit/actions/runs/47296004559) | Success,293 JVM tests; code21 |
| (c) sticky/boot/cleanup | `d726119` | [47296744539](https://github.com/Sami-rixx/Mobius-Inner-Orbit/actions/runs/47296744539) | Success,310 JVM tests; code22 |

## Final verified delivery

- Source: `d726119f2a19e2f2b9f0dfbe262f6c14bb82ea68`.
- Successful run: [47296744539](https://github.com/Sami-rixx/Mobius-Inner-Orbit/actions/runs/47296744539);
  job [144918047124](https://github.com/Sami-rixx/Mobius-Inner-Orbit/actions/runs/47296744539/job/144918047124).
- [Download mobius-inner-orbit-debug-apk](https://github.com/Sami-rixx/Mobius-Inner-Orbit/actions/runs/47296744539/artifacts/15822856621).
  Sign in to GitHub; extract app-debug.apk and install **OVER M6 without uninstall/data-clear**.
- Packaged **versionCode22 / versionName0.7.0-m7**, above M6 code19; source and APK
  version guard passed. Explicitly Enable once after update to establish recovery intent.
- APK SHA-256 (not ZIP digest):
  `004f529809eb61c9cb7993e55f95839a33ce3fc20beb5dd3754974e8684c1ecb`.
- **310 JVM tests /26 suites /0 failures /0 errors /0 skipped**; ten Python
  signing/version policy tests also passed. All blocking assembly/APK/permission/
  signature/pin/version/upload gates and temporary signing cleanup succeeded.
  Lint step reported success under its existing nonblocking configuration.
- Evidence above verified from GitHub job metadata/check annotations. No local APK
  rehash, native boot/device run, recovery/installer or CPU measurement is claimed.
  Artifact includes SHA256SUMS and detailed source/toolchain/badging/test reports.

CI verifies packaged/source identity/version and code>19.
All26 suites and >=310 JVM tests required, zero failures/errors/skips. Ten Python
signing/version policy tests. M7 adds virtual-clock coroutines-test1.10.2 test-only;
no runtime dependency. Tests cover default25-minute delay, reset/remaining-time/
cancellation, all pause conditions, shuffle/filter/order, durable cursor/failure,
legacy settings migration, intent/recovery persistence and recovery-policy gates.
Native boot, FGS/system kill, OEM behaviour, WindowManager controls, installer,
actual CPU/memory/battery and scheduling accuracy still require RS4 testing.

Toolchain unchanged: JDK17/Gradle8.9/AGP8.7.2/Kotlin2.1.20/build-tools35.0.0/SDK35-33-26.
Pinned public development certificate SHA256:
`1a261bc5a6f730a8aa5fda96f2970ce67658383415c83e426cec7cbff1f23da6`.
Mandatory signing inputs and pre/post-build pin checks; no ephemeral-key fallback.
APK nonempty/ZIP/classes.dex/signature/version/exact-permission/upload gates remain.
Final permissions: SYSTEM_ALERT_WINDOW, FOREGROUND_SERVICE, POST_NOTIFICATIONS,
RECEIVE_BOOT_COMPLETED. No INTERNET/VIBRATE/usage/accessibility/wake-lock permission.
Lint stays nonblocking, not zero-findings evidence. upload-artifact@v4, artifact
mobius-inner-orbit-debug-apk, requested30 days. Artifact contains APK, checksum,
source/toolchain/signature/badging/permissions/JUnit/assembly evidence, no secrets.
Admin allowlist/retention remains founder check. Documents/architecture unchanged.

Physical checklist: [M7-device-checklist.md](M7-device-checklist.md). Record timestamps,
PID/recovery method, OEM/background restrictions, notification/overlay grants and
reboot enabled/disabled results. No claim of guaranteed restart after force stop.


## Intermediate APK traceability (not final acceptance builds)

- Rotation-only run47295665423 APK SHA256:
  `3a8f7e12efcd15429d9a9f36bc5be232aec30312402b3584c4dd3ae4b36167fd`.
- Pause increment run47296004559 also passed293 tests and retained signing checks;
  use final artifact above for sticky/boot cleanup and the complete M7 scope.
- Founder/approved architecture SHA256 remain unchanged:
  `ea000380b9f1a2413056694da5df5fcd6f5fec26cd7010d5d6787099a7020149` /
  `56abe4bade84d5e02982260ce32c0447624d5136e0b2b0e8ef18cad3e8ffb7fe`.
