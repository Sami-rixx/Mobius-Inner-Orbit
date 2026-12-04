# M6 settings — CI and delivery evidence

**Subsequent founder result:** M6 is accepted; Settings UI and opacity/size/font/
haptics/reset work correctly. Founder identified Play Protect as the installer-loop
cause and confirmed the temporary scan-toggle workaround. See PHONE-INSTALL.md
for the trusted-build caution and immediate re-enable instruction. Historical CI
and pre-acceptance limitations below are retained as build-time evidence.

M5 functionality founder-accepted; M4→M5 installer loop/clean install recorded, not
accepted as in-place-update proof. M6 physical checks remain pending. No M7 runtime.

| Increment | Source | CI run | Result |
|---|---|---|---|
| (a) Settings shell/permissions | `6a17638` | [47288110257](https://github.com/Sami-rixx/Mobius-Inner-Orbit/actions/runs/47288110257) | Success, 223 JVM tests; version17/0.6.0-m6-shell |
| (b) bounded appearance/live observation | `1aa770d` | [47288415379](https://github.com/Sami-rixx/Mobius-Inner-Orbit/actions/runs/47288415379) | Success, 241 JVM tests; version18/0.6.0-m6-appearance |
| (c) behaviour/reset/version guard | `d5596c0` | [47288975588](https://github.com/Sami-rixx/Mobius-Inner-Orbit/actions/runs/47288975588) | Success, 259 JVM tests; version19/0.6.0-m6 |

## Final verified APK

- Source: `d5596c0fc3a99ef9eb188099a21a5777d3eaceeb`.
- Run: [47288975588](https://github.com/Sami-rixx/Mobius-Inner-Orbit/actions/runs/47288975588);
  job [144892472559](https://github.com/Sami-rixx/Mobius-Inner-Orbit/actions/runs/47288975588/job/144892472559).
- [Download mobius-inner-orbit-debug-apk](https://github.com/Sami-rixx/Mobius-Inner-Orbit/actions/runs/47288975588/artifacts/15818856289).
  GitHub sign-in required; extract and install app-debug.apk **OVER M5, no uninstall/data-clear**.
- Packaged **versionCode19 / versionName0.6.0-m6**, verified by the new CI guard.
  Source increments: M5=16, M6 shell=17, appearance=18, final=19.
- APK SHA-256 (NOT artifact ZIP digest):
  `f1ba6e95073435310c67f4a984faac4008ba795f928a83d231b141206cc01fb2`.
- **259 JVM tests /21 suites /0 failures /0 errors /0 skipped**.
  All10 synthetic signing/version policy tests passed (also run locally).
- Assembly, APK nonempty/ZIP/classes.dex, signature and retained certificate pin,
  exact permission set, packaged version, artifact upload and temporary signing
  cleanup succeeded. Lint step also reported success under its nonblocking contract.
- Values above verified from GitHub check annotations/job metadata; no local APK
  rehash, Android device run or installation test is claimed. Artifact contains
  SHA256SUMS and apk-badging.txt for verification on download.

CI additionally checks packaged
applicationId/version against source, code>accepted M5 floor16 and M6 name. Tests
cover mismatch/downgrade/missing/wrong-package cases. Sequential versioning is
necessary but does not diagnose or prove a fix for the founder's installer loop.

CI contract: all21 JVM suites, >=259 tests, no failures/errors/skips; 10 synthetic
Python signing/version tests. Includes real-file DataStore defaults/reopen/invalid
floats/types/concurrent fields/reset revision compatibility, bounded sizing/font,
landscape policy, haptic/toggle defaults, Workshop state/error/draft tests. These do
not run Android native Views, real WindowManager, vibration hardware or installer.

JDK17/Gradle8.9/AGP8.7.2/Kotlin2.1.20/build-tools35.0.0/SDK35-33-26 unchanged.
Stable development certificate SHA256:
`1a261bc5a6f730a8aa5fda96f2970ce67658383415c83e426cec7cbff1f23da6`.
Mandatory inputs/pin before Gradle and finished APK; no generated-key fallback.
Temporary signing material cleaned; no key in Git/cache/APK/artifacts. Exactly
overlay/FGS/notifications permissions, no INTERNET or VIBRATE. APK nonempty/ZIP/
classes.dex/signature/version/permissions/upload are blocking. Lint nonblocking,
not a zero-findings claim. Artifact name mobius-inner-orbit-debug-apk; v4 upload,
requested30-day retention (admin policy still founder check). Contains APK/checksum,
source/toolchain/badging/signature/permission/test/assembly evidence, not private data.

See [M6 checklist](M6-device-checklist.md): live min/default/max settings, hidden
noninterception/portrait restore, reset enabled/disabled/hidden and no reset replay,
permission status on return, M5→M6 update and accepted M1–M5 regressions. No agent
physical or battery/performance claim. Founder/architecture documents unchanged.


## Intermediate APK checksums (not final acceptance builds)

- Shell run47288110257: `eedf1b8b75a6a56d3dc45f409acf04a0492bf75669b03b1e19410642220f06c3`.
- Appearance run47288415379/artifact15819346371:
  `48f93b7898979f6aaf215f583f37c38f6c90afc53176863442e6a544f5c5882f`.
- Both successful runs matched the retained public certificate pin. Use final
  version19 above for complete behaviour/reset testing, not either intermediate.
