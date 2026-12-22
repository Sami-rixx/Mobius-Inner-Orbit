# Recorded CI evidence — M0/M1

Evidence categories are intentionally separate: GitHub CI, source inspection,
and physical-device acceptance. No local Android build or device test was run in
the agent workspace (it has no JDK/SDK/ADB toolchain).

## Incremental delivery history

| Commit | Purpose | Actions run | Result |
|---|---|---|---|
| `25a528bfd516d8092a71fac9c1c1d5df515d18f2` | M0 scaffold, wrapper, CI, docs | [47162526455](https://github.com/Sami-rixx/Mobius-Inner-Orbit/actions/runs/47162526455) | Failed at SDK setup before Gradle; no APK delivery |
| `4e353c8` | Scaffold-only hosted-SDK correction | [47162780048](https://github.com/Sami-rixx/Mobius-Inner-Orbit/actions/runs/47162780048) | Success; M0 APK uploaded; job duration 2m24s |
| `b4e8de7` | M1 permissions, service, notification, bounded static pill | [47163788333](https://github.com/Sami-rixx/Mobius-Inner-Orbit/actions/runs/47163788333) | Success; first M1 APK uploaded; job duration 1m35s |

M0 passed before M1 source was introduced. Each commit above was pushed separately.
M0's unit-test Gradle task had no focused test sources yet; do not treat that task's
success as evidence of executed tests. The verification commit adds 16 JVM tests
and requires parsed JUnit XML with no failures/errors/skips before building.

M1 commit `b4e8de7` APK SHA-256, exposed by the job's check annotation:

```text
bcef4d998a5322fb71591e46738a6066f821b7714ed510f006c653a277f85b5f  app-debug.apk
```

For the latest verification commit, use its successful run on this branch, the
`APK SHA-256` check annotation, and the artifact's `SHA256SUMS`. Its source commit,
actual Java/Gradle versions, APK metadata/signing certificate, assembly timing and
runner resource observations are included in `build-evidence.txt` and
`assemble-metrics.txt`. Do not infer a new APK checksum from an older run.

## What a successful workflow establishes

- JDK 17 / Gradle 8.9 / AGP 8.7.2 / Kotlin 2.1.20 resolved and built.
- compileSdk 35, targetSdk 33, minSdk 26, build-tools 35.0.0.
- Official Gradle distribution SHA-256 matched the pinned value; wrapper validation
  passed. `gradle/wrapper/gradle-wrapper.jar` is committed, not ignored.
- Kotlin fallback 2.0.21 has not been needed; AGP has not been changed.
- APK non-empty, ZIP-integrity check passed, `classes.dex` found, signature verified.
- Upload using actions/upload-artifact@v4 completed under stable artifact name
  `mobius-inner-orbit-debug-apk`.
- Lint ran with abortOnError=false and a non-blocking workflow step. A successful
  lint step is NOT an assertion of zero lint findings. Compilation/tests remain
  blocking. Actual lint findings remain in the run's lint task output.
- Verification runs additionally parse real JVM test results and inspect packaged
  APK permissions (exactly overlay, foreground-service, notification).

## Artifact location and retention

Run page → **Artifacts → mobius-inner-orbit-debug-apk**. Extract `app-debug.apk`.
Artifact includes checksum, toolchain/source/signature evidence and assembly
metrics; verification runs also include JUnit XML, a test summary and packaged
permission declarations. None of those are device-test evidence.

M0 artifact metadata: ID `15754718443`, created `2026-12-03T17:30:32Z`, expires
`2027-01-02T17:30:30Z`, confirming roughly 30-day retention for that artifact.
The workflow requests 30 days on every upload. Repository-wide policy endpoints
returned HTTP 403 to the integration; founder must verify Settings → Actions →
General, including allowed actions and artifact/log retention. Successful runs
prove Actions was enabled/usable for these runs, not that admin settings were read.

GitHub reports non-blocking Node-20/deprecation warnings for some v4 action majors;
they ran successfully on this hosted runner. upload-artifact@v4 is retained as
explicitly required. No switch to upload-artifact@v3.

## Source inspection versus device evidence

Source defines the bounded window, permissions, static rendering and cleanup
paths. JVM tests check pure placement and process-local bookkeeping only.
See [the device checklist](M0-M1-device-checklist.md): installation, logs, actual
permission screens, input pass-through, navigation bounds, notifications, service
survival, performance and battery remain **NOT RUN** on the itel RS4.
