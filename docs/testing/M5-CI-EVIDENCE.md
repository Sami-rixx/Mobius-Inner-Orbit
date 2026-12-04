# M5 Workshop — CI and delivery evidence

M4 physically accepted by founder before this work. M5 Workshop/editor/live island updates are now founder-accepted. Founder reported
M4→M5 installer looped and required clean install; update/data-retention acceptance
is not claimed. M5 clean installation runs with the stable key. M6 rechecks versions
and requires a fresh in-place-update physical gate.
No M6 or later implementation is included. No new runtime dependencies/permissions.

| Increment | Commit | Hosted run | Result |
|---|---|---|---|
| (a) native shell/routes/lists | `0ebf3bf` | [47279700282](https://github.com/Sami-rixx/Mobius-Inner-Orbit/actions/runs/47279700282) | Success, 178 JVM tests |
| (b) editor/CRUD/schema migration | `b4b606a` | [47280511488](https://github.com/Sami-rixx/Mobius-Inner-Orbit/actions/runs/47280511488) | Success, 202 JVM tests, artifact 15814443174 |
| (c) live observation/selection/entry points | `04ed103` | [47281092739](https://github.com/Sami-rixx/Mobius-Inner-Orbit/actions/runs/47281092739) | Success, 221 JVM tests, artifact 15815911302 |

## Final verified delivery

- Source: `04ed10366df80fda0c21095079e891d1a46c8fc7`.
- Successful run: [47281092739](https://github.com/Sami-rixx/Mobius-Inner-Orbit/actions/runs/47281092739),
  job [144866596578](https://github.com/Sami-rixx/Mobius-Inner-Orbit/actions/runs/47281092739/job/144866596578).
- Download: [mobius-inner-orbit-debug-apk](https://github.com/Sami-rixx/Mobius-Inner-Orbit/actions/runs/47281092739/artifacts/15815911302).
  Sign in to GitHub; extract ZIP then install app-debug.apk **over M4, without uninstall**.
- Final APK versionCode **16** / versionName **0.5.0-m5**. Use (c), not intermediate shell/editor.
- APK SHA-256 (workflow validation annotation, not the ZIP digest):
  `a7c5c84be75ad3a1b5183f6688ae2c414f98a82c2c26d6e8cacc434276d3c015`.
- **221 tests / 0 failures / 0 errors / 0 skipped, across 18 suites**;
  five synthetic signing tests also passed. APK assembly, ZIP/classes.dex validation,
  signature/public certificate pin, exact permission check, artifact upload and
  temporary signing-material cleanup all succeeded. Lint step reported success
  under its existing nonblocking configuration (not a zero-findings claim).
- Metadata verified via GitHub job steps and check annotations. Sandbox artifact/log
  download redirects hit blocked external storage hosts, so no local APK rehash or
  device execution is claimed. Downloadable artifact contains SHA256SUMS for checking.
- Public certificate matched the retained pin below. Founder/architecture document
  SHA-256 values remain unchanged from M4.

The following CI contract and limitations apply to this delivery.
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


## Intermediate artifacts (traceability only)

- (a): [15814079593](https://github.com/Sami-rixx/Mobius-Inner-Orbit/actions/runs/47279700282/artifacts/15814079593),
  APK SHA-256 `bb073a214b4817918e56b270178e241020362ce009a28c769b9fe06e88c71d62`.
- (b): [15814443174](https://github.com/Sami-rixx/Mobius-Inner-Orbit/actions/runs/47280511488/artifacts/15814443174),
  APK SHA-256 `aa6048a9f20be9664a4f3d925f03b4cedb7272d6d01ca93fcce8ca8fb1c0d974`.
- These checksums come from the respective successful workflow annotations.
  Neither intermediate artifact is the final M5 acceptance build.
