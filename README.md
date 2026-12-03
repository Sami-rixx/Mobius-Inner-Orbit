# Möbius Muse — Inner Orbit

A private, offline, native Android thought companion. The product is a very small
Deep Muse Blue island, not a dashboard. The founder's intent and approved baseline
are preserved in [the founder note](docs/Founder_note.) and the
[architecture](docs/architecture/Mobius-Inner-Orbit-Architecture-v1.0.md).

## Current stage

M1 is accepted based on the founder's report of RS4 installation, permission,
foreground service and overlay tests. The pre-M2 floating-keyboard adjacent-key
pass-through gate also passed by founder report: immediately outside the rectangular
window registers; keys underneath (including transparent rounded corners inside
that rectangle) can be intercepted. This is founder evidence, not an agent device test.

M2 adds touch-slop-classified dragging, safe-area clamping and horizontal edge snap.
Taps and long presses remain inert. Preferences DataStore stores settled position,
preferred edge and display configuration; display recovery preserves a relative
vertical anchor. Disabling never erases position. No M2 device acceptance is claimed.

The bounded `TYPE_APPLICATION_OVERLAY` window remains pill-sized, never a full-screen
touch layer, with no extra hit padding or keyboard focus. Service startup/disable
and notification behavior remain M1. `START_NOT_STICKY` still requires manual
re-enable after process loss. No expansion, content engine, rotation or Workshop.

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
- Lint remains non-blocking for this prototype; compile, tests, APK validation and upload block.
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
- [Historical M0/M1 checklist](docs/testing/M0-M1-device-checklist.md)
- [M2 device checklist — not yet run](docs/testing/M2-device-checklist.md)
- [M2 decision record](docs/decisions/0002-M2-position-and-gestures.md)
- [M2 CI evidence](docs/testing/M2-CI-EVIDENCE.md)

The suite contains 64 JVM tests for gesture classification, coordinate clamping,
edge selection, display restoration, process-local runtime state and real temporary-
file DataStore round trips/corruption recovery. These are not instrumentation or
physical-device tests. CI checks packaged permissions and requires all five JVM
suites with at least 64 tests, zero failures, errors or skips. M3+ is not implemented.

## M2 dependencies

Preferences DataStore 1.1.7 and Kotlin Coroutines Android 1.10.2 implement only the
approved M2 position persistence/asynchronous I/O. There is no content repository,
rotation timer, network permission or extra UI framework. Writes happen on release,
not per drag frame. The existing fresh-runner debug signing limitation means an
uninstall between APK builds erases the saved position; test restoration within
the same installation. Stable signing remains required before user-created content.

## M3 in progress

M2 is accepted by founder report on the RS4, including smooth drag, tap/slop
classification, safe edge snap, persistence/rotation, adjacent-key pass-through
and intact M1 flows. Commit (a) adds expanded layout and dynamic window resize
infrastructure only; expand/collapse gesture wiring follows in commit (b).
The full static thought remains `I am becoming.`; `Inner Orbit · Prototype` is a
static display label, not an M4 collection/repository. No M3 device acceptance.
