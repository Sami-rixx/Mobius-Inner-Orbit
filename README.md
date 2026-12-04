# Möbius Muse — Inner Orbit

A private, offline native Android thought companion, carried in a very small Deep
Muse Blue island. [Founder note](docs/Founder_note.) and
[approved architecture](docs/architecture/Mobius-Inner-Orbit-Architecture-v1.0.md)
guide implementation; the architecture now includes an M9 implementation/status addendum.

## Milestone status

M1, M2 and M3 are accepted **by founder-reported itel RS4 / Android 13 results**:
permissions/foreground notification, small overlay, smooth slop-classified dragging,
safe snap, position persistence/rotation, expansion/collapse, restrained transition
and adjacent keyboard-key pass-through. These are not agent-run device tests.

M4 is also accepted by founder report: stable-key in-place update, seeded pill/full
text, persistence across restart/Airplane Mode, and intact M1–M3. **M5 Workshop,
editor and live updates are founder-accepted.** M4→M5 installer looped and required
a clean install: that was not update/data-retention proof. Founder subsequently
identified Google Play Protect silently intercepting installation; the trusted-debug
workaround and immediate protection re-enable guidance are in PHONE-INSTALL.md.
**M6 Settings/controls and M7 are founder-accepted.** M7 results include successful
installation, explicit Enable intent, Previous/Next, screen-off/expanded rotation
pauses and BOOT_COMPLETED restoration after reboot. **M8 is founder-accepted:** dimensional glass/highlights/shadows, legible Source Serif4
at13sp, protected low-opacity contrast, smooth270ms transitions and intact M1–M7.
**M9 Beta Readiness is implemented for founder verification, not yet physically accepted.**

## M9 Beta readiness and brand polish

**[Download M9 Beta APKs](https://github.com/Sami-rixx/Mobius-Inner-Orbit/actions/runs/47392507777/artifacts/15870682313)**
— install **release/app-release.apk** over accepted M8 without uninstall/data clear.
[Verified CI](https://github.com/Sami-rixx/Mobius-Inner-Orbit/actions/runs/47392507777):351 JVM tests,
20 Python policy checks; source02df58d. Physical Beta acceptance pending.

- Workshop: Deep Muse Blue dark native theme, warm white/gold text, Source Serif4
  headings, sans body, inset gold-outlined/ripple buttons and consistent spacing.
  Existing routes/forms/live updates retained. No new functional features/dependencies.
- Native Workshop buttons/sliders/toggles/fields/spinners have48dp minimum heights,
  headings/field labels/live feedback and contextual row action names. Expanded
  Previous/Next now48×48dp at default bounds. Collapsed34–36dp and very small safe
  areas remain a documented target-size exception: no enlarged invisible window.
- JSON uses bounded5MiB reads/writes, backup-before-primary fsync+atomic rename,
  serialized transactions, corruption/backup recovery, future-schema refusal and
  disk-before-publication. Fault/concurrency tests, not a power-loss durability claim.
- Rapid-command tests verify serialized durable Enable/Disable, failure handling
  and no restart loop. Service rechecks latest enabled intent before attaching.
  Actual OEM windows/service lifecycle stress remains a physical Beta gate.
- Founder confirmed exactly **four** approved permissions (boot needed for accepted
  M7 recovery): overlay, foreground service, notifications, RECEIVE_BOOT_COMPLETED.
  CI audits source+both packaged APKs; absolutely no INTERNET. No analytics/tracking
  or network runtime API/SDK found; scoped source/dependency/known-tracker DEX gates
  and reports explain limits. No accessibility service/capture/wakelock/app inspection.
- Final code28/name0.9.0-m9-beta, above accepted M8 code25. Both diagnostic debug and
  **non-debuggable release** APKs use the established founder-managed development
  certificate for in-place direct-beta upgrades, NOT a new production/Play identity.
- [Release generation](docs/testing/RELEASE.md) · [Beta checklist](docs/testing/M9-device-checklist.md)
  · [CI evidence](docs/testing/M9-CI-EVIDENCE.md). Artifact **mobius-inner-orbit-beta-apks**:
  preferred **release/app-release.apk**, debug APK, per-variant hashes/signatures/
  permissions/runtime/privacy reports, JUnit XML, lint reports and20+ off-device PNGs.
  Build evidence is not actual RS4 TalkBack/FPS/CPU/battery evidence.

## M8 Visual refinement

- Static simulated glass: Deep Muse Blue layered gradients, quiet reflection,
  upper inner highlight, lower shadow and thin inset edge lighting. No real-time
  blur, extra window bounds or idle animation/redraw loop.
- Opacity remains live; a localized reading plane protects text at low opacity
  while edges remain translucent. Contrast tested mathematically and with native
  Canvas pixels over white/black/photo, not a guarantee of RS4 legibility.
- Bundled Source Serif4 SmText Regular for preview/full affirmation, default13sp;
  font bytes and full OFL license verified in APK. Controls remain compact sans.
- Actual-bounds270ms smooth monotonic transition, no bounce/spring; staggered ink
  fades avoid double-text ghosting. M1–M7 behaviour paths remain unchanged.
- Test-only Robolectric native graphics exports17 PNG previews into the APK artifact
  under visuals/ (12 background/opacity/state scenes plus5 motion frames). These
  are NOT RS4 screenshots, approved goldens or measured animation/idle CPU results.
- Final code25/name0.8.0-m8, stable certificate retained; install OVER M7 code22.
  [M8 physical checklist](docs/testing/M8-device-checklist.md),
  [material/type/motion decision](docs/decisions/0009-M8-simulated-glass.md).

## M7 Rotation and recovery

- Manual/Sequential/Shuffle with default25-minute interval (bounded1–1440 minutes).
  M6 automatic switch ON migrates to Sequential; fresh/off defaults Manual.
- Expanded Previous/Next reset a full interval; shuffle excludes immediate repeats
  and respects active collection/favourites. Empty/single pools have no rotation job.
- One cancellable coroutine delay, no polling/alarm/wake lock. Remaining time pauses
  screen-off, expanded/transitions, pressed/dragging, hidden landscape and (when
  Battery Conscious Mode is ON) Battery Saver. Resume without catchup bursts.
- START_STICKY restores persisted enabled intent/content/style/position, collapsed,
  fresh timer. Explicit Disable prevents restoration. Legacy M6 requires Enable once.
- Boot receiver attempts permitted Android13 foreground recovery only when previously
  enabled/granted and not background-restricted; blocked/deferred recovery shows
  Workshop guidance. API35+ boot defers pending modern FGS policy review. No OEM or
  force-stop survival promise. Adds only RECEIVE_BOOT_COMPLETED, no network permission.
- M7 code22/name0.7.0-m7, above M6 code19; stable certificate pin retained. Install
  OVER M6, don't clear data. [M7 checklist](docs/testing/M7-device-checklist.md),
  [decision](docs/decisions/0008-M7-rotation-lifecycle.md).

## M6 Settings

Workshop → Settings provides actual Overlay/Notification permission status and
system recovery links; existing Enable/Disable and notification-denial flow remain.
DataStore observes and applies background opacity20–100%, size85–125%, font85–120%,
haptics and hide-in-landscape live. Size/font are bounded and windows safe-clamped.
Reset position works enabled/hidden/disabled, invalidates stale saved positions and
preserves content/appearance. Quiet defaults retain baseline. Battery Conscious Mode
and automatic rotation, stored-only in M6, are activated by M7 as described above.
M6 itself added no runtime dependency/permission. See [M6 decision](docs/decisions/0007-M6-settings.md)
and [M6 physical checklist](docs/testing/M6-device-checklist.md).

Final M6 versionCode19 / versionName0.6.0-m6, above accepted clean-installed M5 code16.
CI checks packaged/source version equality and the M5 floor, not installer behavior.
Install OVER M5 without uninstall/data-clear; report any loop rather than assume fixed.

## M5 Workshop

- Native Views home with actual active collection/thought and service/permission
  status; built-in/user collection lists and an independent all-favourites view.
- Create/rename/delete user collections (built-in collection protected); create,
  edit, move, favourite and delete thoughts with full text, concise pill preview,
  optional personal note and attribution. Dirty draft confirmation and saved-state
  restoration; errors retain input and durable writes precede reported success.
- Save shows that thought on the running island immediately. Explicit Show on
  island selects any row/collection and clears favourites-only. Separate collection
  activation retains the filter; empty results stay explicitly empty.
- Expanded Workshop button and collapsed stationary long press (on release) open
  Workshop, collapsing first. Existing drafts are retained. Drag/slop/swipe/snap,
  position persistence, tight bounds and 270ms transitions remain unchanged.
- Schema 1 → 2 migration retains content. Seed edit/deletion markers prevent
  intentional edits/deletions being overwritten/recreated on restart/seed upgrade.
  Domain model fields remain unchanged. Do not install old M4 over schema-2 data.
- Focused JVM tests cover routing/drafts, CRUD/migration/failure/restart and the
  observable selection path used by the service. M5 UI/live-update acceptance is
  founder-reported; M6 controls are also founder-accepted; M7 has since been founder-accepted; M8 is now founder-accepted; M9 physical verification remains pending.
  [M5 checklist](docs/testing/M5-device-checklist.md),
  [decision](docs/decisions/0006-M5-workshop.md).

## M4 local content

- Architecture Collection/Affirmation fields; versioned local JSON under private
  `files/content/affirmations.json`, last-valid backup and quarantine recovery.
- Atomic fsynced temp + rename, coroutine mutex/IO, publish only after successful
  writes. Unknown newer schema refuses downgrade; I/O errors never masquerade as
  a successful save. Android filesystem durability still needs device testing.
- One normal built-in **The Seven Chakras** collection and seven stable-ID thoughts.
  Seed on first app launch; repeat initialization is idempotent; merge upgrades
  preserve favourites/notes and timestamps. No seven-mode application architecture.
- Root preview **I am grounded.**, full text **I am grounded, and I meet this moment
  with steadiness.** Seed copy is provisional reflective content for founder review,
  not medical guidance or an in-app AI-generation feature.
- Storage-independent AffirmationRepository exposes current/next/previous/favourite
  operations. Navigation is deterministic, wraps within the active collection and
  respects the favourites filter. M5 exposes favourite/selection controls; next/previous remain APIs only.
- SettingsRepository persists activeCollectionId/favouritesOnly in Preferences
  DataStore, separately from accepted M2 position data.
- Island reads shortText; expanded view reads full text/collection name. Flow changes
  update content without restart, deferring during gestures/transitions. Empty
  filtered collections show an explicit empty message, not unfiltered content.

## Accepted island mechanics retained

One TYPE_APPLICATION_OVERLAY window, no full-screen touch interceptor or outside
hit padding. Collapsed height 36 dp, content-measured width 88–240 dp. Expanded
nominal 280 × 156 dp, safe-area constrained. Actual window dimensions animate over
270 ms; M5 collapsed long press opens Workshop. Drag/snap and collapsed-home DataStore persistence
remain independent of content. Outside touches, screen off, reopening the shell,
configuration changes and delivered system-navigation broadcasts collapse the card.
No foreground-app inspection; switches without those signals cannot universally
be detected. M7 adds best-effort sticky/boot recovery, never a force-stop/OEM survival promise.

## Build and delivery

- Kotlin 2.1.20, AGP 8.7.2, Gradle wrapper 8.9, JDK 17; build-tools 35.0.0.
- compileSdk 35 / targetSdk 33 / minSdk 26. RS4 Android 13 remains the acceptance target.
- GitHub-hosted Ubuntu 24.04 builds, no phone compilation needed.
- Stable founder-managed development signing is mandatory, verified before Gradle
  and on the finished APK. Missing secrets/fingerprint mismatch fail closed.
- No key in Git/cache/artifacts, no new production keystore or fresh debug-key fallback. M9 release uses the same pinned development identity.
  Trusted branch pushes/manual runs only; no signing untrusted PR code.
- Every successful delivery uses actions/upload-artifact@v4 with stable name
  **mobius-inner-orbit-beta-apks** for M9, requesting30-day retention (older milestones
  used mobius-inner-orbit-debug-apk).
- Artifact: preferred release/app-release.apk with release/SHA256SUMS and policy/
  privacy evidence; diagnostic app-debug.apk with root SHA256SUMS, source/toolchain/
  signature/certificate, runner metrics, lint and JUnit/Python summaries. No private content or keys.
- Compile/tests/APK existence/ZIP/classes.dex/signature/pin/permissions/upload block.
  Lint stays visible/non-blocking, abortOnError=false (not a zero-findings claim).
- Kotlin resolution fallback remains 2.0.21 manually, never change AGP 8.7.2 silently.

Local builds require SDK/JDK and private signing inputs ANDROID_DEV_KEYSTORE_PATH,
ANDROID_DEV_STORE_PASSWORD, ANDROID_DEV_KEY_ALIAS, ANDROID_DEV_KEY_PASSWORD. Do not
put them in Git. Equivalent command: `./gradlew --no-daemon :app:testDebugUnitTest
:app:assembleDebug`. Normal delivery is through Actions, not local phone builds.

Runtime dependencies: DataStore 1.1.7/coroutines-android 1.10.2 (already present).
JSON uses Android's platform org.json; org.json:json:20240303 and JUnit are test-only.
coroutines-test1.10.2 is JVM-test-only for M7 virtual-time tests. Robolectric4.14.1
is test-only for M8 native resource/Canvas renders, not packaged. Bundled OTF/license
provenance is recorded in docs/assets/FONTS-AND-VISUAL-FIXTURES.md.
No Room, Compose, networking, analytics, accessibility or screen capture.

## Evidence and guides

M4 baseline: 172 JVM tests across 14 suites. M5 expands this with Workshop/CRUD/
action-routing suites: final M5 run passed 221 tests across 18 suites (CI gate
>=220), plus five synthetic signing-policy tests. Exact source/APK are in M5 CI
evidence. Final M6 passed259 JVM tests across21 suites plus10 Python signing/version
policy tests. Final M7 passed310 JVM tests across26 suites plus10 Python policy tests;
exact source/APK/checksum are in M7 CI evidence.
M8/M9 additionally exercise native Views/resource/Canvas rendering in Robolectric;
they do not prove physical WindowManager/permission UI/installer/OEM policy.
Do not equate a green build with M9 physical accessibility/lifecycle/upgrade/performance acceptance.

- [Phone installation and logs](docs/testing/PHONE-INSTALL.md)
- [M9 device checklist](docs/testing/M9-device-checklist.md)
- [M9 release generation](docs/testing/RELEASE.md)
- [M9 CI evidence](docs/testing/M9-CI-EVIDENCE.md)
- [M8 device checklist](docs/testing/M8-device-checklist.md)
- [M8 CI evidence](docs/testing/M8-CI-EVIDENCE.md)
- [M7 device checklist](docs/testing/M7-device-checklist.md)
- [M7 CI evidence](docs/testing/M7-CI-EVIDENCE.md)
- [M6 device checklist](docs/testing/M6-device-checklist.md)
- [M6 CI evidence](docs/testing/M6-CI-EVIDENCE.md)
- [M5 device checklist](docs/testing/M5-device-checklist.md)
- [M5 CI evidence](docs/testing/M5-CI-EVIDENCE.md)
- [M4 device checklist](docs/testing/M4-device-checklist.md)
- [M4 CI evidence](docs/testing/M4-CI-EVIDENCE.md)
- [Stable-signing ADR](docs/decisions/0004-stable-development-signing.md)
- [M4 data/seed/settings ADR](docs/decisions/0005-M4-local-content.md)
- Historical evidence/checklists for M0–M3 remain under docs/testing.

Repository-wide Actions allowlists/retention remain for the founder to inspect in
Settings → Actions; successful runs prove delivery for those runs, not admin access.
