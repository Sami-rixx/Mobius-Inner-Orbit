# Möbius Muse — Inner Orbit

A private, offline, native Android thought companion. The product is a very small
Deep Muse Blue island, not a dashboard. The founder's intent and approved baseline
are preserved in [the founder note](docs/Founder_note.) and the
[architecture](docs/architecture/Mobius-Inner-Orbit-Architecture-v1.0.md).

## Current stage

M1 implementation: one static Deep Muse Blue custom-View pill, an overlay permission
flow, a foreground service with a silent notification, and enable/disable controls.
No physical-device acceptance is claimed. Earlier M0 scaffold artifacts are only
pipeline validation; use the latest successful M1 run for island testing.

The bounded window uses `TYPE_APPLICATION_OVERLAY`, does not take keyboard focus,
and never creates a full-screen touch layer. It starts only by user action and
returns `START_NOT_STICKY`: reopening and re-enabling after process loss is expected.
No drag, expansion, position persistence, content engine, rotation, or Workshop is
implemented. Runtime state is process-local; no user data or settings are stored.

## Build and delivery

- Kotlin 2.1.20, AGP 8.7.2, Gradle wrapper 8.9, JDK 17.
- compileSdk 35, targetSdk 33, minSdk 26, build tools 35.0.0.
- GitHub-hosted Ubuntu 24.04 builds; the phone need not compile anything.
- Every successful workflow uploads `mobius-inner-orbit-debug-apk` using
  `actions/upload-artifact@v4`, requesting 30-day retention.
- The artifact includes `app-debug.apk`, `SHA256SUMS`, source/toolchain/signature
  evidence, and assembly timing/resource observations.
- No signing secrets or release keystore. Fresh-runner debug keys can differ;
  uninstall the previous prototype if Android rejects an update.
- Lint is non-blocking for M0/M1; compile, tests, APK validation and upload block.
- If Kotlin 2.1.20 fails to resolve, the approved fallback is Kotlin 2.0.21;
  **do not change AGP 8.7.2**. Do not change versions automatically in CI.

With JDK 17 and the SDK installed, the equivalent build is:

```sh
./gradlew --no-daemon :app:testDebugUnitTest :app:assembleDebug
```

Local Android toolchain availability is not required for phone-first delivery.
See [phone installation and log access](docs/testing/PHONE-INSTALL.md).
Repository Actions policy must be checked by the founder under **Settings →
Actions**; the integration cannot inspect its administrative settings.

## Verification and decisions

- [M0/M1 decision record](docs/decisions/0001-M0-M1-baseline.md)
- [Recorded CI evidence](docs/testing/CI-EVIDENCE.md)
- [Founder physical-device checklist — not yet run](docs/testing/M0-M1-device-checklist.md)

Verification adds 16 JVM tests for safe placement and process-local runtime state,
not instrumentation or physical-device tests. Packaged permissions are checked
in CI. M2+ work is deliberately not implemented.
