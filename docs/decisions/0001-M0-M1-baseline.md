# ADR 0001 — M0/M1 build, lifecycle and delivery boundary

Status: accepted from founder audit approval/refinements, implemented for M0/M1.

## Intent and scope

The founder note is preserved verbatim. It establishes the founder's Christian
conviction; it is not replaced or rewritten by this engineering decision.
The approved architecture is the implementation baseline. Its contents were moved
unchanged to `docs/architecture/Mobius-Inner-Orbit-Architecture-v1.0.md`.

Only M0 and M1 are implemented. `I am becoming.` is the approved static thought.
This prototype is not the full product, Workshop, or a content collection.

## Toolchain and SDK

- Single native Kotlin Android application module, framework Activity/Views.
- Temurin JDK 17, Gradle 8.9 wrapper (including the tracked wrapper JAR).
- AGP 8.7.2, Kotlin 2.1.20, build-tools 35.0.0, compileSdk 35.
- minSdk 26 because TYPE_APPLICATION_OVERLAY begins there.
- targetSdk 33 for this Android-13-focused sideload prototype only.
- If Kotlin 2.1.20 cannot resolve, the approved manual fallback is Kotlin 2.0.21.
  AGP remains 8.7.2. CI must not silently substitute versions.

The chosen combination passed M0 and M1 CI without the fallback. The only physical
acceptance target is the Android 13 itel RS4; API 26+ build compatibility is not
cross-version device certification. Newer-target/distribution work requires a
separate review of foreground-service types and permissions; do not assume
`specialUse` is appropriate or distribution-approved.

No Compose, Room, AndroidX UI framework, network, analytics, accessibility service,
or background work framework. Kotlin's standard library is a runtime dependency;
JUnit 4.13.2 is test-only. JSON, DataStore and coroutines remain the approved later
baseline, not replaced by SharedPreferences or an alternative storage system.
There is no M1 persistence.

## Overlay and lifecycle

- One service-owned custom View in one TYPE_APPLICATION_OVERLAY window.
- FLAG_NOT_FOCUSABLE and FLAG_NOT_TOUCH_MODAL, no full-screen invisible container.
- FLAG_LAYOUT_IN_SCREEN establishes display-space coordinates. API 30+ disables
  automatic fit-insets so the controller can apply system-bar/cutout insets once.
- The visual pill has no exterior shadow/elevation padding: its window dimensions
  equal its measured View dimensions. Rounded transparent corner pixels still
  belong to that tiny rectangular touch window; no curved hit-test claim is made.
- Default size is 36 dp high, width measured from 13 sp text plus 12 dp horizontal
  padding, bounded to 88–240 dp and available space. Deep Muse Blue is #0A2463.
- Static top-right placement with an 8 dp margin and safe bounds. Configuration
  changes remeasure and reclamp, without drag, snapping or position persistence.
- API 30+ uses WindowMetrics system-bar/cutout insets. API 26–29 has a conservative
  system-dimension fallback; those devices and their cutouts have not been tested.
- No animation, frame loop, screen polling, timer, wake lock, boot receiver,
  automatic rotation, automatic expansion or application inspection.

Enable is explicit in the visible Activity. Foreground entry precedes overlay
attachment. START_NOT_STICKY deliberately requires manual re-enable after process
loss; neither OEM survival nor force-stop/reboot restoration is promised.
State shown in the shell reflects process-local service state, not saved intent.
Repeated enable requests cannot create duplicate controller windows.

The service rechecks overlay access at start/configuration changes, while the
Activity checks on resume. An AppOps listener also requests cleanup on permission
revocation without polling. Android may kill the process on revocation before any
callback; the OS owns window cleanup in that case. Missing permission, attach
failure, and configuration failure lead to safe stop. Removal tolerates a window
the system already detached. Disable and service destruction remove the window,
foreground notification, listeners and pending permission-observation callbacks.

## Notifications

A silent low-importance channel and an ongoing `Inner Orbit active` notification
support the service. Explicit immutable PendingIntents open the shell or disable.
On Android 13, POST_NOTIFICATIONS denial affects drawer visibility, **not** whether
the foreground service may run. Android still exposes foreground-service state
through its own system indicators. Explain/request permission first; after denial,
let the user continue or cancel. With drawer access denied, the app's Disable
control remains available. System/firmware suppression of overlays remains possible.

## Signing — required decision before persistent content

For M0/M1 use only the automatically generated Android debug key. No signing
secret or release keystore is introduced. Fresh runners may sign with different
keys, so reinstalling can require uninstalling the earlier prototype, which loses
data and permissions. This is acceptable now because there is no persistent user
content.

**Before M4 or any milestone introduces persistent user-created content, a stable
development signing strategy MUST be agreed and implemented.** That will likely
require a GitHub Secret and an explicit relaxation of the original no-signing-
secrets constraint. It is not implemented now. A release signing policy is also
out of scope. Do not cache or commit a private key as an implicit workaround.

## CI and artifacts

Use GitHub-hosted Ubuntu 24.04, JDK 17 and its Android SDK with explicitly installed
platform/build-tools packages. The workspace/phone does not need a local compiler.
Pin Gradle and verify its distribution checksum; validate the tracked wrapper.
The initial SDK setup helper failed before Gradle, and was replaced by explicit
hosted-SDK checks. Full logs could not be downloaded through this workspace's
restricted outbound hosts, so the helper's underlying error is not established.

Tests run before assembly. Lint uses abortOnError=false and a continue-on-error
workflow step for M0/M1. Compilation/tests/validation/upload are blocking. Validate
APK existence, ZIP integrity, classes.dex, debug signature, package metadata and
packaged permissions. Only then upload using actions/upload-artifact@v4 under the
stable name `mobius-inner-orbit-debug-apk`. No successful workflow delivery claim
without a successful upload. Runner/service outages can still interrupt delivery.

Request 30-day retention. Actual artifact metadata can verify expiry per run;
repository-wide Actions/retention/allowlist policy remains for the founder to
inspect in Settings → Actions. The integration cannot read those admin endpoints.
M0 shell artifacts are build validation, not the first user-facing island release.
Only M1 artifacts are proposed for island testing. Nothing has been installed or
device-accepted by the implementation agent.
