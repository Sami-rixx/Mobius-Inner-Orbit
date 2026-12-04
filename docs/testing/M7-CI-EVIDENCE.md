# M7 rotation and lifecycle CI evidence

M1–M6 founder-accepted. M7 physical RS4 gates pending, no agent device/performance
claim. M8/M9 unimplemented. Founder-confirmed Play Protect installer interception
and cautious temporary workaround are documented in PHONE-INSTALL.md.

| Increment | Commit | Run | Result |
|---|---|---|---|
| (a) rotation/timer/manual navigation | `4e95dc8` | [47295665423](https://github.com/Sami-rixx/Mobius-Inner-Orbit/actions/runs/47295665423) | Success,277 JVM tests; code20 |
| (b) screen/interaction/battery pause | `ac02901` | [47296004559](https://github.com/Sami-rixx/Mobius-Inner-Orbit/actions/runs/47296004559) | Success,293 JVM tests; code21 |
| (c) sticky/boot/cleanup | Commit introducing this file | Recorded after final verification | Pending at commit time |

Final code22/name0.7.0-m7; CI verifies packaged/source identity/version and code>19.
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
