# M5 Workshop — CI and delivery evidence

M4 physically accepted by founder before this work. M5 physical RS4 results pending.
No M6 or later implementation is included. No new runtime dependencies/permissions.

| Increment | Commit | Hosted run | Result |
|---|---|---|---|
| (a) native shell/routes/lists | `0ebf3bf` | [47279700282](https://github.com/Sami-rixx/Mobius-Inner-Orbit/actions/runs/47279700282) | Success, 178 JVM tests |
| (b) editor/CRUD/schema migration | `b4b606a` | [47280511488](https://github.com/Sami-rixx/Mobius-Inner-Orbit/actions/runs/47280511488) | Success, 202 JVM tests, artifact 15814443174 |
| (c) live observation/selection/entry points | Commit introducing this file | Final successful branch run (recorded below after verification) | Pending CI at commit time |

Final APK versionCode 16 / versionName 0.5.0-m5. Use (c), not intermediate shell/editor.
CI requires all 18 test suites and >=220 tests with zero failures/errors/skips,
plus five synthetic signing-policy tests. Test additions cover CRUD/restart/seed
markers/schema-1 migration/write failures, Workshop routes/draft/errors/retention,
service-shared observable content updates, create/edit/delete selection, empty
favourites/filter/collection handling and island entry-point release routing.
JVM tests do not exercise actual native Views/WindowManager/OEM input/installation.

Stable development public certificate SHA-256:
`1a261bc5a6f730a8aa5fda96f2970ce67658383415c83e426cec7cbff1f23da6`.
Mandatory signing inputs, two pin checks, no generated-key fallback, temporary key
cleanup, test-s/APK ZIP/classes.dex/signature/exact permission checks retained.
Exactly SYSTEM_ALERT_WINDOW, FOREGROUND_SERVICE, POST_NOTIFICATIONS; no INTERNET.

Toolchain remains JDK17/Gradle8.9/AGP8.7.2/Kotlin2.1.20/build-tools35.0.0/SDK35-33-26.
Lint remains visible/nonblocking; green CI does not claim zero lint findings.
Artifact name mobius-inner-orbit-debug-apk; upload-artifact@v4, requested 30 days.
It contains APK/SHA256SUMS/source/toolchain/certificate/permission/test/assembly
reports, not keys or private content. GitHub artifact ZIP digest is not APK SHA256.
Administrative retention/allowlist settings remain founder checks.

Physical acceptance: [M5-device-checklist.md](M5-device-checklist.md), especially
custom create → immediate island, edit/delete fallback, restart/offline, entry points
and accepted M1–M4 touch/position/permission regressions. No device/performance
result is asserted by the agent.
