# M6 settings — CI and delivery evidence

M5 functionality founder-accepted; M4→M5 installer loop/clean install recorded, not
accepted as in-place-update proof. M6 physical checks remain pending. No M7 runtime.

| Increment | Source | CI run | Result |
|---|---|---|---|
| (a) Settings shell/permissions | `6a17638` | [47288110257](https://github.com/Sami-rixx/Mobius-Inner-Orbit/actions/runs/47288110257) | Success, 223 JVM tests; version17/0.6.0-m6-shell |
| (b) bounded appearance/live observation | `1aa770d` | [47288415379](https://github.com/Sami-rixx/Mobius-Inner-Orbit/actions/runs/47288415379) | Success, 241 JVM tests; version18/0.6.0-m6-appearance |
| (c) behaviour/reset/version guard | Commit introducing this file | Final branch run recorded after CI | Pending verification at commit time |

Final M6 versionCode19 / versionName0.6.0-m6. CI additionally checks packaged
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
