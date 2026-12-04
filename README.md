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

M2 is accepted based on founder RS4 results: smooth/slop-classified drag, safe snap,
persistence/restart/rotation, adjacent-key pass-through and intact M1 flows. Preferences
DataStore stores settled collapsed position and display configuration. No M3 device
acceptance is claimed.

The bounded `TYPE_APPLICATION_OVERLAY` window remains pill-sized, never a full-screen
touch layer, with no extra hit padding or keyboard focus. Service startup/disable
and notification behavior remain M1. `START_NOT_STICKY` still requires manual
re-enable after process loss. M3 adds expansion only; no content engine, rotation or Workshop.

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

The suite contains 112 JVM tests across eight suites: M1/M2 regression checks plus
M3 gesture arbitration, transient presentation/rotation gate, transition geometry
and saved collapsed-home policy. They are not Android instrumentation or device
tests. CI requires all eight suites and at least 112 tests with no failures,
errors or skips. The 270 ms Android animator, actual window/input timing and native
text/button rendering still require RS4 verification. M4+ is not implemented.

## M2 dependencies

Preferences DataStore 1.1.7 and Kotlin Coroutines Android 1.10.2 implement only the
approved M2 position persistence/asynchronous I/O. There is no content repository,
rotation timer, network permission or extra UI framework. Writes happen on release,
not per drag frame. The existing fresh-runner debug signing limitation means an
uninstall between APK builds erases the saved position; test restoration within
the same installation. Stable signing remains required before user-created content.

## M3 — expand/collapse prototype

Tap the collapsed pill to expand; tap Collapse or swipe down on the expanded card
to collapse. Native text/control children show the full static `I am becoming.` and
`Inner Orbit · Prototype`, a display-only collection label, not an M4 repository.
The card is normally 280 × 156 dp, safe-area constrained, never over 180 dp tall.
The same window resizes over 270 ms with restrained easing and no overshoot; there
is no preallocated full-screen or expanded-size collapsed touch window.

Collapsed dragging remains M2. In expanded mode, predominantly downward initial
movement selects swipe-collapse; other movement selects drag. Long press does
nothing. Presentation is process-local, never persisted. Outside-touch observation
on this small window collapses without consuming the underlying app's gesture;
screen off, reopening the shell, configuration changes and system-dialog-close
broadcasts also reset to collapsed. App switches without an observable navigation
signal cannot be universally detected without violating the offline/privacy design.
Test the actual RS4 navigation cases; no foreground-app inspection is introduced.

Only completed drag releases persist collapsed-size position. Expansion/temporary
card clamping never overwrites it. There is a future rotation-blocked presentation
gate, but no content rotation timer or M4+ functionality is implemented.

See [M3 physical-device checklist](docs/testing/M3-device-checklist.md).

M3 documentation:
- [Decision record](docs/decisions/0003-M3-expand-collapse.md)
- [CI evidence](docs/testing/M3-CI-EVIDENCE.md)
- [Device checklist](docs/testing/M3-device-checklist.md)

## Stable development signing (pre-M4)

Debug builds now require the founder-managed signing environment. CI restores the
private keystore only to runner temporary storage and checks the expected public
certificate before Gradle and after APK signing; absent inputs/mismatch fail closed.
No ephemeral fallback, release signing, key artifact or secret in Git. Signing runs
only on trusted branch pushes/manual dispatch, not pull-request events. See
[ADR 0004](docs/decisions/0004-stable-development-signing.md). Historical ephemeral
signing notes above apply only to older artifacts.
