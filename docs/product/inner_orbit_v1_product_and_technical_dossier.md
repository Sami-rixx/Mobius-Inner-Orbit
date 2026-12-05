# Möbius Muse — Inner Orbit: V1 Product and Technical Dossier

## Document control

| Field | Value |
|---|---|
| Product | Möbius Muse — Inner Orbit |
| Repository | `Sami-rixx/Mobius-Inner-Orbit` |
| Application ID | `com.mobiusmuse.innerorbit` |
| Document | V1 Product and Technical Dossier |
| Recommended path | `docs/product/inner_orbit_v1_product_and_technical_dossier.md` |
| Dossier revision | `dossier-rev-2026-12-05-a062250` |
| Inspection date | `2026-12-05` UTC |
| Inspected HEAD commit | `a0622508185a3d7245d5fee5882f9e61757d2a17` |
| Current branch | `arena/70f67a36-mobius-inner-orbit` |
| Branch base | `a0622508185a3d7245d5fee5882f9e61757d2a17` of `arena/cdc0295c-mobius-inner-orbit` |
| `main` commit observed | `0b18794cd11bdcc8e19581fd46cf6b372a660e22` |
| Commit history observed | 48 commits, from `6ef9eab` to `a062250` |
| Git tags | 0 |
| GitHub Releases | 0 |
| Android version | `versionCode=28`, `versionName="0.9.0-m9-beta"` |
| License | MIT License, `2026 Samuel M. Kariuki` |
| Founder note path | `docs/Founder_note.` — note the trailing dot in the filename |
| Founder note revision | `3dcc14b8c0f99f4b83c65a0c20a87f209b2435de`, `2026-12-03 19:49:16 +0300` |
| Founder note size / hash | 403 bytes; SHA-256 `ea000380b9f1a2413056694da5df5fcd6f5fec26cd7010d5d6787099a7020149` |
| Latest successful CI evidence | Workflow `Android Beta APKs`; run `47392507777` for `02df58d`, check run `145249332569`; run `47393218404` for `a062250`, check run `145251801867` |
| Latest CI artifact | `mobius-inner-orbit-beta-apks`, artifact id `15872066825`, digest `sha256:45024390ce1829c1208ef8422fc95993a297705a7ac0b34be701f4477de3385a` |

This dossier is a documentation and evidence-gathering deliverable. It does not modify application source code, alter the existing architecture, change product behaviour, or begin V2 development. The only repository change made for this assignment is the creation of this dossier file.

## How to read this dossier

### Evidence classifications

Every important claim in this dossier is classified using one of the following labels:

- `SOURCE-VERIFIED` — verified by direct inspection of the repository at the inspected commit, including source code, manifest, Gradle files, resources, tests, docs, or Git objects.
- `CI-VERIFIED` — verified by GitHub Actions workflow/check-run/artifact evidence accessible through the GitHub API at inspection time.
- `FOUNDER-REPORTED` — reported by the founder, commissioning brief, or in-repo founder/device records, but not independently reproduced by the dossier author.
- `HISTORICAL-DOCUMENTATION` — stated in architecture documents, ADRs, checklists, or milestone records; useful as history, but subordinate to current source code where they conflict.
- `NOT-VERIFIED` — not evidenced by the inspected repository, CI evidence, or accessible records; explicitly missing rather than assumed.

### Source-of-truth hierarchy

Where the founder note, architecture documents, milestone records, CI evidence, and source code differ, this dossier uses the following hierarchy:

1. **Current source code at `a062250`** for what V1 actually does.
2. **CI check runs and artifacts** for what was built and tested in CI.
3. **In-repo ADRs, architecture documents, and testing records** for design intent and milestone history.
4. **Founder note** for founding values and intention, not as a technical specification.
5. **Commissioning brief** for assignment framing; it is not treated as repository evidence where it conflicts with the inspected commit.

The founder note, the initial intention, and the delivered implementation are preserved as three distinct but connected perspectives. This dossier does not rewrite history to make the project appear perfectly planned.

## Executive summary

Inner Orbit V1 is an offline-first Android utility that presents a small floating “island” over other apps. The island displays short affirmations or user-authored content, can be dragged and edge-snapped, persists its position, rotates content on a timer, and opens a native-View “Workshop” for content, appearance, behaviour, and rotation settings. The implementation is Kotlin with native Android Views, a single `TYPE_APPLICATION_OVERLAY` window, a foreground `OverlayService`, Preferences DataStore for position/settings, and a versioned local JSON repository for affirmations/collections with atomic writes and corruption quarantine. `SOURCE-VERIFIED`

The repository at the inspected commit is a pre-release M9 beta, not a tagged v1.0 release: `versionName="0.9.0-m9-beta"`, `versionCode=28`, no Git tags, and no GitHub Releases. The commissioning brief refers to “founder-reported v1.0 Beta acceptance,” but the inspected repository does not itself evidence a v1.0 tag, release, or completed M9 physical acceptance; the in-repo M9 status remains “not yet physically accepted.” This dossier therefore treats v1.0 Beta acceptance as `FOUNDER-REPORTED` by the brief and `NOT-VERIFIED` by repository/CI evidence at `a062250`. `SOURCE-VERIFIED` / `CI-VERIFIED` / `NOT-VERIFIED`

The strongest verified facts are: four manifest permissions and no `INTERNET` permission; native Views rather than Compose; schema-2 JSON content storage with atomic writes; dual Preferences DataStores; 351 JVM/Robolectric `@Test` annotations across 32 suites; 20 Python policy/security tests; 20 Robolectric native-Canvas PNG previews; dual debug/release APKs built and signed in CI; and a fail-closed signing/privacy CI pipeline. Physical-device acceptance on the itel RS4 / Android 13 / Transsion OS is `FOUNDER-REPORTED` through in-repo checklists and milestone records, not independently reproduced here. `SOURCE-VERIFIED` / `CI-VERIFIED` / `FOUNDER-REPORTED`

## Product genesis

### Founding intention and values

The founder note is the project’s values anchor. It is preserved verbatim in Appendix A and must not be paraphrased, shortened, reinterpreted, or silently edited. In brief, without substituting for the note itself, it addresses “anyone reading this document, human or AI agent,” identifies the founder of “Mobius,” and records a faith commitment centred on Psalm 23:6 and the statement “I am one with Christ,Cheist is in me and me in Him.” The note’s spellings, punctuation, indentation, and line breaks are part of the preserved artifact. `SOURCE-VERIFIED`

The product intention that can be reconstructed from the founder note, architecture document, ADRs, README, and milestone records is a calm, user-owned, offline affirmation presence: a small floating island that remains available over the phone without requiring an account, cloud sync, analytics, advertising, or network access. The product is framed as “Möbius Muse — Inner Orbit”: an inner, persistent orbit of meaning that accompanies the user rather than interrupting them. `HISTORICAL-DOCUMENTATION` / `SOURCE-VERIFIED`

### Problem statement

The problem Inner Orbit addresses is the absence of a lightweight, private, persistent reminder surface on Android. Many affirmation, habit, or mindfulness tools require opening an app, signing in, syncing, or accepting tracking. Inner Orbit instead uses Android’s overlay capability to keep a compact island visible across apps, while keeping all content local and user-editable in the Workshop. The design problem is therefore not “build another content feed,” but “maintain a quiet, controllable presence with minimal friction and no network dependency.” `HISTORICAL-DOCUMENTATION` / `SOURCE-VERIFIED`

### Original interaction concept

The original interaction concept, as documented in the architecture and milestone records and as delivered in code, is:

- A compact floating island rendered in a single overlay window.
- Drag to reposition; release to snap to the nearest supported edge/position.
- Tap to expand into a larger card; tap again or use Collapse to return to the compact island.
- Previous/next controls to move through affirmations in the active collection.
- Long-press, when collapsed, to open the Workshop.
- Optional timed rotation through affirmations, with pause behaviour and a rotation selector.
- A foreground-service notification that keeps the overlay alive and provides a way back to the Workshop or to disable the island.

The delivered implementation preserves this core loop but with important constraints: expanded card shows only collection text, affirmation text, and four 48dp buttons (`‹`, `›`, `Workshop`, `Collapse`); there is no horizontal swipe-to-navigate, no card favourite toggle, no display of `personalNote` or `attribution`, and long-press opens Workshop only when collapsed. `SOURCE-VERIFIED`

### Brand identity and visual direction

The brand is “Möbius Muse — Inner Orbit.” The visual system is a simulated-glass design: translucent surfaces, soft borders, layered highlights, restrained palettes, and typography based on bundled Source Serif 4. The island is intended to feel like a small glass object floating over the phone, not a full-screen app. The Workshop uses native Views with brand controls for appearance, behaviour, and rotation. The icon is `res/drawable/ic_orbit.xml`; colours, strings, and themes are in `res/values/colors.xml`, `res/values/strings.xml`, and `res/values/themes.xml`. `SOURCE-VERIFIED`

### Intended user experience

The intended experience is low-friction and reversible:

1. Grant overlay permission once.
2. Start the island.
3. Drag it to a comfortable edge.
4. Tap to read, use previous/next to move, long-press to edit in Workshop.
5. Optionally enable rotation and battery-conscious behaviour.
6. Disable from the notification or Workshop when not needed.

The product is designed for personal, local content. The built-in `SevenChakras` collection is treated as a protected seed collection: it is not deletable or renamable, and user changes are represented through seed overrides/deletions rather than destructive edits to the built-in seed. `SOURCE-VERIFIED`

### Original constraints

The original and delivered constraints are unusually strict:

- Offline-first; no internet permission and no network dependency. `SOURCE-VERIFIED`
- No analytics, advertising, tracking, or account system evidenced in manifest or code. `SOURCE-VERIFIED` / `CI-VERIFIED`
- Local-only persistence; no cloud sync, account, or backup service evidenced. `SOURCE-VERIFIED`
- Android overlay permission required; foreground service required for persistence. `SOURCE-VERIFIED`
- Battery-conscious behaviour is a first-class setting, especially for OEM/Transsion OS environments. `SOURCE-VERIFIED` / `FOUNDER-REPORTED`
- Physical-device acceptance on itel RS4 / Android 13 / Transsion OS is part of the project’s definition of done. `FOUNDER-REPORTED` / `HISTORICAL-DOCUMENTATION`
- Play Protect update behaviour must be handled honestly; the project encountered an install/update loop and adopted a workaround rather than hiding it. `FOUNDER-REPORTED` / `HISTORICAL-DOCUMENTATION`

## Delivered V1 architecture

### Application structure

Inner Orbit is a single-module Android app with `applicationId` `com.mobiusmuse.innerorbit`. The language is Kotlin. The UI framework is native Android Views; Compose is not used. The app has one launcher activity, `MainActivity`, plus a foreground `OverlayService`, a non-exported `BootReceiver`, a permission coordinator, a notification builder, position/settings repositories, a content repository, rotation components, and Workshop screens. `SOURCE-VERIFIED`

The manifest declares exactly four permissions:

- `android.permission.SYSTEM_ALERT_WINDOW`
- `android.permission.FOREGROUND_SERVICE`
- `android.permission.POST_NOTIFICATIONS`
- `android.permission.RECEIVE_BOOT_COMPLETED`

It sets `allowBackup="false"` and `usesCleartextTraffic="false"`. `BootReceiver` and `OverlayService` are non-exported; `MainActivity` is exported. No `INTERNET` permission is declared. `SOURCE-VERIFIED`

### Overlay implementation and WindowManager configuration

The overlay uses `WindowManager` with `WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY`. There is a single overlay window hosting `IslandView`. `IslandWindowController` owns window add/update/remove and layout parameters; `OverlayRuntime` coordinates service lifecycle, position restoration, content observation, rotation, and window updates; `OverlayService` is the foreground service entry point. The geometry is split across `IslandGeometry`, `IslandSurfaceGeometry`, `IslandTransitionGeometry`, `IslandSizing`, and `IslandPresentation` so that layout, surface, transition, sizing, and presentation concerns can be tested independently. `SOURCE-VERIFIED`

### Floating island View

`IslandView` is a custom Android `View` that renders the compact island and expanded card. It delegates content to `IslandContent`, gesture handling to `IslandGesture`, motion to `IslandMotion`, action routing to `IslandActionRouting`, typography to `IslandTypography`, and glass rendering to `GlassMaterial`, `GlassPalette`, and `GlassControlBackground`. The expanded card base size is `280×156dp`, scaled within approximately `0.85–1.25` depending on appearance settings and available space. `SOURCE-VERIFIED`

### Gesture handling

`IslandGesture` implements a gesture state machine for tap, long-press, drag, and release. Dragging moves the island; release triggers edge-snap/position persistence through the position repository. Tap toggles expansion/collapse. Previous/next buttons navigate content. Long-press opens Workshop only when the island is collapsed. There is no horizontal swipe-to-navigate in the delivered V1. `SOURCE-VERIFIED`

### Positioning, edge snapping, and persistence

Position is modelled by `IslandPosition` and persisted through `PositionPersistence` and `DataStorePositionRepository` using a Preferences DataStore named `island_position`. The position repository restores the last known position on start, clamps it to the current display, and updates it after drag/snap. Rotation, reboot, and process-death recovery therefore depend on this persisted position plus `RecoveryPolicy`. `SOURCE-VERIFIED`

### Foreground service and notification handling

`OverlayService` runs as a foreground service and posts an ongoing notification built by `OrbitNotification`. The notification provides a tap action into the Workshop and a “Disable island” action. Notification visibility is determined by querying the live `NotificationManager`; there is no separate `notificationEnabled` setting in V1. The service lifecycle is coordinated by `OverlayRuntime` and lifecycle commands in `OverlayCommands`. `SOURCE-VERIFIED`

### Lifecycle and boot recovery

`BootReceiver` is non-exported and listens for boot completion. On boot, recovery policy decides whether the island should be restored based on persisted state and permissions. `RecoveryPolicy` centralises the decision logic; `OverlayCommands` translates lifecycle events into start/stop/refresh commands. This is the mechanism behind reboot recovery on the test device. `SOURCE-VERIFIED` / `FOUNDER-REPORTED`

### Content and collection management

Content is modelled in `ContentModels` and managed through `ContentGraph`, `ContentNavigation`, `ContentObservation`, `ContentEditing`, and `AffirmationRepository`. Collections contain affirmations; affirmations have required `shortText` and optional longer fields. The built-in `SevenChakras` collection is represented by `SevenChakras` with `Origin.BUILT_IN`. Built-in content cannot be deleted or renamed; user modifications are stored as seed overrides/deletions. There is no built-in content restore UI/API evidenced in V1. `SOURCE-VERIFIED`

A key delivered constraint is that `shortText` is required, limited to 80 characters, single-line, and pixel-width gated against `min(240dp, displayWidth-16dp)-24dp` at `13sp` Source Serif 4. There is no auto-derivation from longer text and no ellipsis fallback. This is a deliberate product/engineering constraint, not an oversight. `SOURCE-VERIFIED`

### Workshop screens

The Workshop is implemented with native Views, not Compose. `WorkshopScreen` hosts the screens; `WorkshopState` and `WorkshopStore` manage UI state and persistence-facing operations; `AppearanceControls`, `BehaviourControls`, and `RotationControls` provide the settings controls; `WorkshopBrand` holds brand presentation. The Workshop is the editing surface for collections/affirmations, appearance, behaviour, rotation, and permission-related flows. `SOURCE-VERIFIED`

### Local JSON repository, atomic writes, and corruption recovery

Affirmations are stored in `files/affirmations.json` using schema version 2. `JsonAffirmationRepository` implements `AffirmationRepository`; `ContentJson` handles serialization; `AtomicContentFile` performs atomic writes using a `.new` file, backup `.bak`, and quarantine files named `.corrupt-<UUID>` when corruption is detected. A 1 MiB cap is enforced for the content file. This design favours crash safety and recoverability over database querying. `SOURCE-VERIFIED`

### Data models

The core data model includes collections, affirmations, seed overrides/deletions, content settings, island position, appearance settings, behaviour settings, and rotation settings. The content schema is versioned; the JSON repository merges built-in seed content with user overrides/deletions. Settings and position use Preferences DataStore rather than Room. There are two DataStores: `island_position` and `content_settings`. `SOURCE-VERIFIED`

### Rotation behaviour

Rotation is split into `RotationEnvironment`, `RotationSelector`, `RotationSettings`, and `RotationTimer`. The selector chooses the next affirmation; the timer schedules rotation; environment/pause logic prevents rotation when the island is expanded, when the app is not in a suitable state, or when battery-conscious behaviour requires restraint. Rotation settings are persisted through the settings repository. `SOURCE-VERIFIED`

### Settings

Settings are modelled by `IslandAppearance`, `IslandBehaviour`, and `SettingsRepository`, implemented by `DataStoreSettingsRepository` using the `content_settings` Preferences DataStore. Appearance controls island scale/typography/glass presentation; behaviour controls interaction and battery-conscious options; rotation settings control timer/selector behaviour. `SOURCE-VERIFIED`

### Fonts and visual design system

The bundled font is Source Serif 4, stored at `app/src/main/res/font/source_serif_4_smtext.otf`, with OFL license text at `app/src/main/assets/licenses/source-serif-OFL.txt`. The visual fixtures include `grace_hopper.jpg` and its license note under `app/src/test/resources/visual/`. The glass system uses `GlassMaterial`, `GlassPalette`, and `GlassControlBackground` to simulate frosted glass with native Canvas/View drawing rather than blur APIs or Compose effects. `SOURCE-VERIFIED`

### Permissions and privacy boundaries

The permission coordinator is `PermissionCoordinator`. It handles overlay permission and notification permission flows. The privacy boundary is strict: no internet permission, no analytics/tracking SDKs evidenced, no network code evidenced, no account system, no cloud sync, `allowBackup="false"`, and `usesCleartextTraffic="false"`. A static privacy audit script in `.github/scripts/audit-privacy.py` scans the manifest and Kotlin sources; the inspected run was clean. `SOURCE-VERIFIED` / `CI-VERIFIED`

### Build configuration and signing arrangement

The build uses Gradle 8.9, Android Gradle Plugin 8.7.2, Kotlin 2.1.20, JDK 17, compile/target SDK 35, min SDK 26, and test SDKs 33/35. The project uses isolated `robolectricSdk33` and `robolectricSdk35` configurations with `stageRobolectricSdks` and `robolectric.offline=true` so Robolectric runtime dependencies are staged offline in CI. Signing is fail-closed and environment-provided: the JKS keystore and credentials are supplied through CI environment/secrets, not stored in the repository. No keystore contents, passwords, signing secrets, tokens, or private keys are included in this dossier. `SOURCE-VERIFIED` / `CI-VERIFIED`

The stable development signing certificate SHA-256 fingerprint recorded in project documentation is `1a261bc5a6f730a8aa5fda96f2970ce67658383415c83e426cec7cbff1f23da6`. This is a public certificate fingerprint, not a secret. `HISTORICAL-DOCUMENTATION` / `CI-VERIFIED`

### CI/CD pipeline

The workflow is `.github/workflows/android-debug.yml`, named `Android Beta APKs`. It builds debug and release APKs, runs JVM/Robolectric tests, runs Python policy/security checks, enforces privacy/signing gates, stages Robolectric SDKs offline, and uploads `mobius-inner-orbit-beta-apks`. The release APK is built with `isMinifyEnabled=false`; it is signed but not obfuscated/minified. The latest successful runs are `47392507777` for `02df58d` and `47393218404` for `a062250`. `CI-VERIFIED`

### Test architecture

The test architecture has three distinct layers:

1. **JVM/Robolectric tests** under `app/src/test/java/com/mobiusmuse/innerorbit/`: 351 `@Test` annotations across 32 suites, with 0 failures/errors/skipped in the latest successful CI runs. Only 3 of 32 suites run under Robolectric, using SDK 33 `NATIVE` mdpi. There are 0 `androidTest`/Espresso suites. `SOURCE-VERIFIED` / `CI-VERIFIED`
2. **Python policy/security checks** under `.github/scripts/test_*.py`: 20 synthetic tests for workflow, signing, privacy, and repository policy enforcement. These are not app runtime tests. `SOURCE-VERIFIED` / `CI-VERIFIED`
3. **Robolectric visual previews**: 20 native-Canvas PNGs generated in tests — 12 island static, 5 motion, and 3 Workshop. These are not physical-device screenshots. `CI-VERIFIED`

## Repository structure

```text
Mobius-Inner-Orbit/
├── app/
│   ├── build.gradle.kts
│   ├── src/
│   │   ├── main/
│   │   │   ├── AndroidManifest.xml
│   │   │   ├── assets/licenses/source-serif-OFL.txt
│   │   │   ├── java/com/mobiusmuse/innerorbit/
│   │   │   │   ├── MainActivity.kt
│   │   │   │   ├── OrbitApplication.kt
│   │   │   │   ├── content/       (10 files)
│   │   │   │   ├── lifecycle/     (3 files)
│   │   │   │   ├── notification/  (1 file)
│   │   │   │   ├── overlay/       (17 files)
│   │   │   │   ├── permission/    (1 file)
│   │   │   │   ├── position/      (3 files)
│   │   │   │   ├── rotation/      (4 files)
│   │   │   │   ├── settings/      (4 files)
│   │   │   │   └── workshop/      (7 files)
│   │   │   ├── res/
│   │   │   │   ├── drawable/ic_orbit.xml
│   │   │   │   ├── font/source_serif_4_smtext.otf
│   │   │   │   └── values/{colors,strings,themes}.xml
│   │   │   └── test/
│   │   │       ├── java/com/mobiusmuse/innerorbit/ (33 Kotlin files)
│   │   │       └── resources/visual/{grace_hopper.jpg,LICENSE-matplotlib.txt}
├── docs/
│   ├── Founder_note.              (trailing dot; preserved verbatim in Appendix A)
│   ├── architecture/Mobius-Inner-Orbit-Architecture-v1.0.md
│   ├── assets/FONTS-AND-VISUAL-FIXTURES.md
│   ├── decisions/0001..0009-*.md  (9 ADRs; no ADR 0010)
│   ├── product/inner_orbit_v1_product_and_technical_dossier.md (this dossier)
│   └── testing/                   (20 files: CI evidence, device checklists, install/release notes)
├── .github/
│   ├── workflows/android-debug.yml
│   └── scripts/*.py                (8 enforcement scripts + 4 test_*.py suites)
├── build.gradle.kts
├── settings.gradle.kts
├── gradle.properties
└── gradle/wrapper/gradle-wrapper.properties
```

### Package and class responsibilities

| Package | Files | Responsibility |
|---|---:|---|
| root | 2 | `MainActivity` launcher/permissions entry; `OrbitApplication` application setup. |
| `content` | 10 | Affirmation/collection models, JSON schema, atomic file writes, seed merge, CRUD, navigation, observation. Key classes: `AffirmationRepository`, `JsonAffirmationRepository`, `AtomicContentFile`, `ContentJson`, `ContentModels`, `ContentGraph`, `ContentNavigation`, `ContentObservation`, `ContentEditing`, `SevenChakras`. |
| `lifecycle` | 3 | Boot recovery and service commands. Key classes: `BootReceiver`, `OverlayCommands`, `RecoveryPolicy`. |
| `notification` | 1 | Foreground-service notification construction and actions. Key class: `OrbitNotification`. |
| `overlay` | 17 | Overlay window, island rendering, gestures, motion, geometry, glass, typography, runtime, and service. Key classes: `OverlayService`, `OverlayRuntime`, `IslandWindowController`, `IslandView`, `IslandGesture`, `IslandMotion`, `IslandGeometry`, `IslandSurfaceGeometry`, `IslandTransitionGeometry`, `IslandSizing`, `IslandPresentation`, `IslandContent`, `IslandActionRouting`, `IslandTypography`, `GlassMaterial`, `GlassPalette`, `GlassControlBackground`. |
| `permission` | 1 | Overlay/notification permission coordination. Key class: `PermissionCoordinator`. |
| `position` | 3 | Island position model and DataStore persistence. Key classes: `IslandPosition`, `PositionPersistence`, `DataStorePositionRepository`. |
| `rotation` | 4 | Timed affirmation rotation. Key classes: `RotationEnvironment`, `RotationSelector`, `RotationSettings`, `RotationTimer`. |
| `settings` | 4 | Appearance/behaviour settings and DataStore repository. Key classes: `IslandAppearance`, `IslandBehaviour`, `SettingsRepository`, `DataStoreSettingsRepository`. |
| `workshop` | 7 | Native-View Workshop UI and state. Key classes: `WorkshopScreen`, `WorkshopState`, `WorkshopStore`, `AppearanceControls`, `BehaviourControls`, `RotationControls`, `WorkshopBrand`. |

All 52 production Kotlin files were inspected by path and package. The test tree contains 33 Kotlin files: 32 `*Test.kt` suites plus `ContentFixtures.kt`. `SOURCE-VERIFIED`

## Milestone trajectory M0–M9

The project history is recorded in Git, ADRs `0001`–`0009`, architecture documentation, and `docs/testing/` evidence. The architecture document at `docs/architecture/Mobius-Inner-Orbit-Architecture-v1.0.md` is 993 lines: lines 1–929 are byte-identical to the original `0b18794:docs/Mobius-Inner-Orbit-Architecture-v1.0 (2).md` (SHA-256 `56abe4bade84d5e02982260ce32c0447624d5136e0b2b0e8ef18cad3e8ffb7fe`), and lines 930–993 are the `2026-12-03` M9 addendum. There is no ADR `0010`. `SOURCE-VERIFIED` / `HISTORICAL-DOCUMENTATION`

| Milestone | Commit(s) | Version | Delivered / status | Evidence |
|---|---|---|---|---|
| M0 | `4e353c8` | code 1, `0.1.0-m0` | Baseline Android shell, manifest, overlay permission/service skeleton. | `HISTORICAL-DOCUMENTATION` / `SOURCE-VERIFIED` |
| M1 | `b4e8de7`, `21fa188` | code 2–3, `0.1.0-m1` | Minimal island/window, drag/position basics; 16 tests reported. | `HISTORICAL-DOCUMENTATION` / `FOUNDER-REPORTED` |
| M2 | `624f87c` | code 4–6, `0.2.0-m2` | Position persistence, edge snap, lifecycle/recovery foundations; 64 tests reported. | `HISTORICAL-DOCUMENTATION` / `FOUNDER-REPORTED` |
| M3 | `5c1b2e8` | code 7–9, `0.3.0-m3` | Content/collection foundations and Workshop direction; 112 tests reported. | `HISTORICAL-DOCUMENTATION` / `FOUNDER-REPORTED` |
| Signing hardening | `781cbff`, `f829a8d` | code 10 | Stable development signing; cert SHA-256 `1a261bc5a6f730a8aa5fda96f2970ce67658383415c83e426cec7cbff1f23da6`. | `HISTORICAL-DOCUMENTATION` / `CI-VERIFIED` |
| M4 | `000e407` | code 11–13, `0.4.0-m4` | Content CRUD/JSON repository and Workshop expansion; 172 tests + 5 Python checks reported. | `HISTORICAL-DOCUMENTATION` / `FOUNDER-REPORTED` |
| M5 | `04ed103` | code 14–16, `0.5.0-m5` | Rotation/settings/appearance; 221 tests reported. M4→M5 in-place data retention was not cleanly accepted; Play Protect loop required clean-install workaround. | `FOUNDER-REPORTED` / `HISTORICAL-DOCUMENTATION` |
| M6 | `d5596c0` | code 17–19, `0.6.0-m6` | Battery-conscious behaviour, permissions, recovery hardening; 259 tests + 10 Python checks reported. Play Protect scan root cause identified. | `FOUNDER-REPORTED` / `HISTORICAL-DOCUMENTATION` |
| M7 | `d726119` | code 20–22, `0.7.0-m7` | Glass/typography/visual refinement; 310 tests reported. | `FOUNDER-REPORTED` / `HISTORICAL-DOCUMENTATION` |
| M8 | `55ffc43` | code 23–25, `0.8.0-m8` | Simulated-glass system, visual previews, CI hardening; 330 tests reported; 17 PNGs in milestone evidence. | `FOUNDER-REPORTED` / `HISTORICAL-DOCUMENTATION` / `CI-VERIFIED` |
| M9 | `02df58d`, docs `a062250` | code 26–28, `0.9.0-m9-beta` | Beta integrity, offline Robolectric staging, dual APKs; 351 JVM/Robolectric tests + 20 Python tests + 20 PNGs in CI. In-repo status: not yet physically accepted. | `CI-VERIFIED` / `SOURCE-VERIFIED` / `NOT-VERIFIED` for physical acceptance |

### Implemented, modified, deferred, excluded, and incomplete

**Implemented.** Single-window overlay, custom `IslandView`, drag/edge-snap, position persistence, foreground service, notification actions, boot recovery, content/collection CRUD, Workshop native Views, schema-2 JSON repository, atomic writes, corruption quarantine, rotation timer/selector/pauses, settings DataStore, bundled Source Serif 4, simulated-glass system, permission coordinator, dual APK CI, signing/privacy gates. `SOURCE-VERIFIED` / `CI-VERIFIED`

**Modified from earlier architecture direction.** The delivered implementation uses native programmatic Views rather than Compose; uses `files/affirmations.json` schema 2 plus two Preferences DataStores rather than Room or a single DataStore; queries live `NotificationManager` state rather than storing a `notificationEnabled` setting; requires `shortText` with pixel-width gating rather than auto-deriving or ellipsizing; protects `SevenChakras` as non-deletable/non-renamable seed content with overrides/deletions rather than fully editable built-in content. `SOURCE-VERIFIED`

**Deferred or excluded.** No cloud sync, account system, analytics, advertising, tracking, Compose migration, Room migration, Espresso/instrumented tests, swipe-to-navigate, card favourite toggle, `personalNote`/`attribution` display on the card, built-in content restore UI/API, export/import UI, or v1.0 tag/release process are evidenced in V1. `SOURCE-VERIFIED` / `NOT-VERIFIED` where absence is inferred from inspected source rather than an explicit exclusion record.

**Technically incomplete or constrained.** Four `strings.xml` entries are unused (`app_heading`, `shell_explanation`, `empty`, `start_failed`); only 3 of 32 test suites run Robolectric; there are 0 `androidTest` suites; release APK is signed but not minified/obfuscated; M9 physical acceptance is not completed in the inspected repo; no Git tag or GitHub Release exists; RS4 hardware/battery/TalkBack/OS-build telemetry is not evidenced. `SOURCE-VERIFIED` / `NOT-VERIFIED`

### Challenges, solutions, and lessons

- **Play Protect install/update loop.** The project encountered a Play Protect-related install/update loop, especially around M4→M5 in-place updates. The recorded workaround was clean install rather than in-place update, and the root cause was later identified in M6 records. The lesson is that sideloaded beta distribution on Transsion OS needs explicit install/update testing and honest documentation. `FOUNDER-REPORTED` / `HISTORICAL-DOCUMENTATION`
- **Robolectric runtime dependency fetching.** M8/M9 CI initially failed when Robolectric tried to fetch runtime artifacts from Maven. The solution was separate `robolectricSdk33`/`robolectricSdk35` configurations, `stageRobolectricSdks`, and `robolectric.offline=true`, with commits `0c719c0` and `e90b5ea`. Failed runs included `47326297210`, `47389418863`, and `47391084857`. `CI-VERIFIED`
- **Transitive dependency allowlisting.** An Okio transitive dependency required allowlist handling, fixed in `2b3e5d3`. `CI-VERIFIED` / `HISTORICAL-DOCUMENTATION`
- **Release AAPT path shortening.** Release packaging required path shortening, fixed in `02df58d`. `CI-VERIFIED` / `HISTORICAL-DOCUMENTATION`
- **OEM/Transsion OS behaviour.** Overlay, notification, boot, and battery behaviour on Transsion OS required device-specific acceptance rather than emulator-only confidence. The project’s device checklists are therefore part of the evidence base, but they remain founder-reported rather than independently reproduced here. `FOUNDER-REPORTED` / `NOT-VERIFIED`

## Physical-device testing evidence

The physical test device reported throughout the project records is the itel RS4 running Android 13 with Transsion OS. The dossier author did not test on the physical device. Device findings below are therefore classified as `FOUNDER-REPORTED` or `HISTORICAL-DOCUMENTATION`, not as independently verified facts.

Reported device findings include:

- Overlay displays over other apps using `TYPE_APPLICATION_OVERLAY`. `FOUNDER-REPORTED`
- Touch pass-through outside the island behaves as expected; the island captures touches only on its surface/controls. `FOUNDER-REPORTED`
- Drag and edge snapping work on the RS4; position persists after moving the island. `FOUNDER-REPORTED`
- Persistence survives app restart and, through boot recovery, device reboot. `FOUNDER-REPORTED`
- Rotation advances affirmations according to settings; pause behaviour prevents unwanted rotation in expanded/unsuitable states. `FOUNDER-REPORTED`
- Battery-conscious mode reduces unnecessary work and is acceptable on the test device. `FOUNDER-REPORTED`
- Permission handling for overlay and notifications is usable on Android 13/Transsion OS. `FOUNDER-REPORTED`
- Installation and update behaviour exposed a Play Protect loop; clean install was the recorded workaround, and M4→M5 in-place data retention was not cleanly accepted. `FOUNDER-REPORTED` / `HISTORICAL-DOCUMENTATION`

Missing device evidence is explicit: no physical-device screenshots, logcat captures, battery telemetry, TalkBack/accessibility results, exact Transsion OS build number, RS4 hardware revision, or independent tester identity were found in the inspected repository. The 20 PNG visual previews are Robolectric native-Canvas renders, not device screenshots. `NOT-VERIFIED`

## CI/CD, build variants, signing, and security/privacy checks

### Workflow

The workflow file is `.github/workflows/android-debug.yml`; the workflow name is `Android Beta APKs`. It runs on pushes and pull requests, sets up JDK 17, installs Android SDK components, stages Robolectric SDKs offline, runs JVM/Robolectric tests, runs Python policy/security checks, builds debug and release APKs, verifies signing/privacy gates, and uploads artifacts. The latest successful check runs are `145249332569` for `02df58d` and `145251801867` for `a062250`, with annotations inspected and no blocking annotations reported for the successful runs. `CI-VERIFIED`

### Build variants and artifacts

CI produces two APKs:

- `app-debug.apk` — SHA-256 `8cac9d4fcdc9f0236f68f7fe76ee6b233d64448cacf6a91217eb2f5dca77f911` in both successful runs; font resource path `res/font/source_serif_4_smtext.otf`.
- `app-release.apk` — SHA-256 `ed18a3a087bb01ad0a74fb7462a0cbf6282e12f67c4c4b304c30268047d41fa9` for `02df58d`; SHA-256 `de7db19f1047c4b2a113b4245e15d7a4e2aeccc726669fcd21f941eba7c4a51b` for `a062250` with font resource path `res/9J.otf`.

Both APKs are signed with the stable development certificate whose SHA-256 fingerprint is `1a261bc5a6f730a8aa5fda96f2970ce67658383415c83e426cec7cbff1f23da6`. The release variant has `isMinifyEnabled=false`. The uploaded artifact is `mobius-inner-orbit-beta-apks`, id `15872066825`, digest `sha256:45024390ce1829c1208ef8422fc95993a297705a7ac0b34be701f4477de3385a`. `CI-VERIFIED`

### Signing approach

Signing is fail-closed and environment-provided. The repository contains no keystore, password, token, private key, or signing secret. CI supplies the JKS keystore and credentials through environment/GitHub Actions secrets. The actual secret values are `NOT-VERIFIED` and are not exposed here. The signing certificate fingerprint above is public metadata recorded in project documentation and CI evidence. `SOURCE-VERIFIED` / `CI-VERIFIED` / `NOT-VERIFIED` for secret values

### Permissions verification

The four permissions were verified directly from `app/src/main/AndroidManifest.xml`, not from an executive summary. No `INTERNET`, `ACCESS_NETWORK_STATE`, analytics, advertising, billing, location, camera, microphone, contacts, storage, or broad media permissions are declared. `SOURCE-VERIFIED`

### Internet, analytics, and tracking verification

The manifest declares no `INTERNET` permission. The Kotlin source was inspected for network/analytics/tracking patterns; the static privacy audit script `.github/scripts/audit-privacy.py` was run against the inspected tree and reported a clean result for the manifest and 52 production Kotlin files. No analytics SDK, advertising SDK, crash-reporting network dependency, account SDK, or tracking dependency was evidenced in Gradle files, manifest, or source. This is strong static evidence, but it is not a runtime network capture; runtime packet-level proof is `NOT-VERIFIED`. `SOURCE-VERIFIED` / `CI-VERIFIED`

### Security and privacy gates

The CI pipeline includes Python enforcement scripts under `.github/scripts/` for workflow integrity, signing configuration, privacy audit, dependency allowlisting, and repository policy. The four `test_*.py` suites contain 20 passing synthetic tests. These tests verify that the project’s own gates are wired correctly; they are not substitutes for app runtime tests or device testing. `SOURCE-VERIFIED` / `CI-VERIFIED`

## Test counts and evidence quality

Test counts are reported only from accessible source and CI evidence:

- **351 JVM/Robolectric `@Test` annotations** across **32** `*Test.kt` suites. Count method: source inspection of `app/src/test/java/com/mobiusmuse/innerorbit/`. Latest CI runs report 0 failures/errors/skipped. `SOURCE-VERIFIED` / `CI-VERIFIED`
- **20 Python policy/security tests** across four `test_*.py` suites in `.github/scripts/`. These are synthetic gate tests, not Android app tests. `SOURCE-VERIFIED` / `CI-VERIFIED`
- **20 Robolectric visual preview PNGs**: 12 island static, 5 motion, 3 Workshop. These are native-Canvas renders from tests, not physical-device screenshots. `CI-VERIFIED`
- **0 `androidTest`/Espresso suites** were found. Instrumented device testing is therefore not evidenced by the test tree. `SOURCE-VERIFIED`
- Only **3 of 32** JVM suites run under Robolectric, using SDK 33 `NATIVE` mdpi. Most tests are pure JVM/unit tests. `SOURCE-VERIFIED`

Test reports are not committed to the repository; the counts above are supported by source annotations and CI check-run evidence, not by checked-in HTML/XML reports. `NOT-VERIFIED` for committed test-report artifacts

## Discrepancies and current source of truth

The following discrepancies are documented explicitly:

1. **v1.0 Beta acceptance vs inspected commit.** The commissioning brief frames the endpoint as founder-reported v1.0 Beta acceptance. The inspected commit `a062250` records `versionName="0.9.0-m9-beta"`, no Git tags, no GitHub Releases, and M9 “not yet physically accepted.” Current source of truth: the inspected commit. v1.0 acceptance is `FOUNDER-REPORTED` by the brief and `NOT-VERIFIED` in the repository. `SOURCE-VERIFIED` / `NOT-VERIFIED`
2. **Architecture document vs delivered code.** The architecture document is historically valuable, but the delivered code uses native Views, dual DataStores, schema-2 JSON, live `NotificationManager` queries, required pixel-gated `shortText`, protected `SevenChakras` seed content, and a narrower expanded card than some earlier descriptions imply. Current source of truth: source code at `a062250`. `SOURCE-VERIFIED`
3. **Founder note vs technical specification.** The founder note is a values/intention artifact. It must not be used as a technical specification or edited to match product language. Current source of truth for values: the verbatim note. Current source of truth for behaviour: code. `SOURCE-VERIFIED`
4. **Device acceptance vs CI evidence.** CI verifies build/test/signing/privacy gates. Device acceptance on itel RS4/Transsion OS is founder-reported through checklists and milestone records. These are complementary, not interchangeable. `CI-VERIFIED` / `FOUNDER-REPORTED`
5. **Visual previews vs device screenshots.** The 20 PNGs are Robolectric native-Canvas renders. They verify rendering logic under test conditions, not Transsion OS device rendering. `CI-VERIFIED` / `NOT-VERIFIED` for device rendering
6. **Unused strings.** Four `strings.xml` entries (`app_heading`, `shell_explanation`, `empty`, `start_failed`) are not referenced by production code. `shell_explanation` says “Long presses have no action,” which is stale relative to the delivered long-press-to-Workshop behaviour when collapsed. Current source of truth: code and resources at `a062250`. `SOURCE-VERIFIED`

## V1 baseline

### What V2 must treat as existing functionality

V2 research must treat the following as existing V1 functionality and must not recommend rebuilding them without a demonstrated reason:

- Single-window `TYPE_APPLICATION_OVERLAY` island with custom `IslandView`. `SOURCE-VERIFIED`
- Gesture state machine for tap, long-press, drag, release, edge snap, expand/collapse, previous/next. `SOURCE-VERIFIED`
- Foreground `OverlayService` with notification actions and boot recovery through `BootReceiver`/`RecoveryPolicy`. `SOURCE-VERIFIED`
- Position persistence in `island_position` DataStore and settings persistence in `content_settings` DataStore. `SOURCE-VERIFIED`
- Schema-2 `files/affirmations.json` repository with atomic writes, `.new`/`.bak` handling, `.corrupt-<UUID>` quarantine, 1 MiB cap, seed overrides/deletions, and protected `SevenChakras` built-in collection. `SOURCE-VERIFIED`
- Required, single-line, pixel-width-gated `shortText` at 80 characters max. `SOURCE-VERIFIED`
- Rotation selector/timer with environment/pause logic and persisted rotation settings. `SOURCE-VERIFIED`
- Native-View Workshop with appearance, behaviour, rotation, content, and permission flows. `SOURCE-VERIFIED`
- Simulated-glass visual system and bundled Source Serif 4 typography. `SOURCE-VERIFIED`
- Offline/no-internet/no-analytics/no-tracking privacy boundary with four manifest permissions. `SOURCE-VERIFIED` / `CI-VERIFIED`
- Fail-closed CI signing, dual APK builds, Python policy/security gates, 351 JVM/Robolectric tests, 20 Python gate tests, and 20 Robolectric PNG previews. `CI-VERIFIED`

### Known limitations and technical debt

- Native Views rather than Compose; UI is programmatic and testable but not declarative. `SOURCE-VERIFIED`
- Two Preferences DataStores and a JSON file repository rather than Room; no SQL querying, migrations, or relational integrity. `SOURCE-VERIFIED`
- No `notificationEnabled` setting; notification state is derived from live `NotificationManager`. `SOURCE-VERIFIED`
- Expanded card does not display `personalNote` or `attribution`, has no favourite toggle, and has no swipe-to-navigate. `SOURCE-VERIFIED`
- Long-press opens Workshop only when collapsed. `SOURCE-VERIFIED`
- `shortText` cannot be auto-derived and cannot ellipsize; authors must fit text to the pixel-width gate. `SOURCE-VERIFIED`
- `SevenChakras` cannot be deleted/renamed; no built-in restore UI/API for built-in content. `SOURCE-VERIFIED`
- Four unused string resources, including one stale long-press explanation. `SOURCE-VERIFIED`
- Only 3 of 32 test suites use Robolectric; no instrumented tests; no committed test reports. `SOURCE-VERIFIED` / `NOT-VERIFIED`
- Release APK is signed but not minified/obfuscated. `CI-VERIFIED`
- No Git tag, GitHub Release, or v1.0 release process evidenced. `SOURCE-VERIFIED` / `NOT-VERIFIED`
- Play Protect update loop and M4→M5 in-place retention issue remain distribution risks for sideloaded betas. `FOUNDER-REPORTED` / `HISTORICAL-DOCUMENTATION`
- Transsion OS-specific behaviour is founder-reported, not independently reproduced; battery/TalkBack/OS-build telemetry is missing. `FOUNDER-REPORTED` / `NOT-VERIFIED`

### Device-specific constraints

The only physical device evidenced is itel RS4 / Android 13 / Transsion OS. V2 must not assume that overlay, notification, boot, battery, permission, or Play Protect behaviour generalizes to Samsung One UI, Pixel, Xiaomi/MIUI/HyperOS, Tecno/Infinix Transsion variants, or Android 14/15 without new device testing. `FOUNDER-REPORTED` / `NOT-VERIFIED`

### Upgrade and data-preservation rules

V2 must preserve or explicitly migrate the following:

- `files/affirmations.json` schema 2, including seed overrides/deletions and protected `SevenChakras` semantics. `SOURCE-VERIFIED`
- Atomic write artefacts and corruption quarantine semantics (`.new`, `.bak`, `.corrupt-<UUID>`). `SOURCE-VERIFIED`
- `island_position` and `content_settings` DataStore names and keys. `SOURCE-VERIFIED`
- Signing certificate continuity; changing the signing key would break updates for existing installs. `CI-VERIFIED` / `HISTORICAL-DOCUMENTATION`
- Monotonic `versionCode` progression; current baseline is 28. `SOURCE-VERIFIED`
- `allowBackup="false"` and `usesCleartextTraffic="false"` unless V2 deliberately changes the privacy/security posture with a new decision record. `SOURCE-VERIFIED`
- No internet/analytics/tracking boundary unless V2 explicitly revises the product constraints. `SOURCE-VERIFIED` / `CI-VERIFIED`

No cloud sync, account, export/import, or backup/restore UI was evidenced in V1 source. V2 must not assume those capabilities exist. `SOURCE-VERIFIED` / `NOT-VERIFIED`

### Architectural extension points

V2 should extend, rather than replace, these seams unless evidence justifies replacement:

- `AffirmationRepository` / `JsonAffirmationRepository` for content storage evolution.
- `AtomicContentFile` / `ContentJson` / `ContentModels` for schema migration and corruption recovery.
- `DataStorePositionRepository` / `PositionPersistence` for position model changes.
- `DataStoreSettingsRepository` / `SettingsRepository` for settings evolution.
- `RotationSelector` / `RotationTimer` / `RotationEnvironment` for rotation policy changes.
- `OverlayRuntime` / `OverlayService` / `IslandWindowController` / `IslandView` for overlay behaviour.
- `WorkshopStore` / `WorkshopScreen` for editing UX.
- `PermissionCoordinator` for permission flows.
- `OrbitNotification` for notification actions.
- `RecoveryPolicy` / `BootReceiver` for lifecycle recovery.
- `.github/scripts/*.py` gates for signing/privacy/workflow policy.

## V2 transition brief

The following are unresolved questions for independent V2 research. They are intentionally not pre-decided.

### Product questions

- Who is the primary V2 user, and what job does the island perform that a widget, lock-screen glance, notification, or home-screen shortcut cannot?
- Should `shortText` remain required and pixel-gated, or should V2 support auto-derivation, multi-line display, or ellipsis?
- Should the expanded card display `personalNote` and `attribution`, and should favourites or swipe navigation be added?
- Should built-in collections remain protected seeds, and should V2 provide restore/reset for built-in content?
- What onboarding, permission rationale, and first-run experience best serve Android 13+ and Transsion OS users?
- Should notifications remain always-on while the island is active, and should users control notification visibility?
- Is local-only storage still the correct boundary, or should V2 investigate export/import, backup, or sync?
- What accessibility, TalkBack, font-scale, contrast, and motor-access requirements must V2 satisfy?
- What content model best supports personal affirmations, collections, attribution, notes, favourites, and future media without breaking schema 2?

### Engineering questions

- Should V2 remain on native Views or migrate to Compose, and what evidence would justify the migration cost?
- Should content storage remain JSON + DataStore, or should V2 investigate Room/SQLite, and how would schema 2 migrate safely?
- How should V2 handle backup, export/import, corruption recovery, and seed-content versioning?
- What device matrix is required beyond itel RS4 / Android 13 / Transsion OS, and what telemetry would count as acceptance?
- How should V2 address Play Protect sideload/update behaviour and release distribution?
- Should release builds enable minification/R8, and what are the testing implications?
- What test strategy should close the gaps: more Robolectric coverage, instrumented tests, device-lab tests, screenshot tests, or accessibility tests?
- How should battery-conscious behaviour be measured rather than only reported?
- What release process should introduce Git tags, GitHub Releases, changelogs, and version naming beyond `0.9.0-m9-beta`?
- What security/privacy posture should V2 keep, and which changes would require a new ADR and explicit user consent?

## Evidence index

| Claim | Classification | Evidence |
|---|---|---|
| Repo is `Sami-rixx/Mobius-Inner-Orbit`, app id `com.mobiusmuse.innerorbit` | `SOURCE-VERIFIED` | `settings.gradle.kts`, `app/build.gradle.kts`, Git remote/history at `a062250` |
| HEAD is `a0622508185a3d7245d5fee5882f9e61757d2a17`; branch `arena/70f67a36-mobius-inner-orbit`; 0 tags; 0 releases | `SOURCE-VERIFIED` | `git rev-parse HEAD`, `git branch --show-current`, `git tag --list`, GitHub API at inspection |
| Founder note path/revision/hash | `SOURCE-VERIFIED` | `docs/Founder_note.`, commit `3dcc14b`, 403 bytes, SHA-256 `ea000380...` |
| Founder note text in Appendix A | `SOURCE-VERIFIED` | Byte-for-byte reproduction of `docs/Founder_note.` at `a062250` |
| Four permissions; no `INTERNET`; `allowBackup=false`; `usesCleartextTraffic=false` | `SOURCE-VERIFIED` | `app/src/main/AndroidManifest.xml` |
| Native Views, no Compose; Kotlin; single-module Android app | `SOURCE-VERIFIED` | `app/src/main/java/com/mobiusmuse/innerorbit/**`, Gradle files |
| `TYPE_APPLICATION_OVERLAY`, `IslandView`, gesture state machine, edge snap | `SOURCE-VERIFIED` | `overlay/IslandWindowController.kt`, `overlay/IslandView.kt`, `overlay/IslandGesture.kt`, `overlay/IslandGeometry.kt` |
| Foreground `OverlayService`, notification actions, boot recovery | `SOURCE-VERIFIED` | `overlay/OverlayService.kt`, `notification/OrbitNotification.kt`, `lifecycle/BootReceiver.kt`, `lifecycle/RecoveryPolicy.kt` |
| Schema-2 JSON, atomic writes, quarantine, 1 MiB cap | `SOURCE-VERIFIED` | `content/JsonAffirmationRepository.kt`, `content/AtomicContentFile.kt`, `content/ContentJson.kt` |
| Dual DataStores `island_position` and `content_settings` | `SOURCE-VERIFIED` | `position/DataStorePositionRepository.kt`, `settings/DataStoreSettingsRepository.kt` |
| `shortText` required, ≤80 chars, pixel-width gated | `SOURCE-VERIFIED` | `content/ContentModels.kt`, `content/ContentEditing.kt`, `overlay/IslandTypography.kt`, `overlay/IslandSizing.kt` |
| `SevenChakras` protected built-in collection; seed overrides/deletions | `SOURCE-VERIFIED` | `content/SevenChakras.kt`, `content/ContentGraph.kt`, `content/JsonAffirmationRepository.kt` |
| Expanded card fields/buttons; no swipe/favourite/note/attribution display | `SOURCE-VERIFIED` | `overlay/IslandView.kt`, `overlay/IslandContent.kt`, `overlay/IslandActionRouting.kt` |
| Workshop native Views and controls | `SOURCE-VERIFIED` | `workshop/WorkshopScreen.kt`, `workshop/WorkshopStore.kt`, `workshop/*Controls.kt` |
| Rotation timer/selector/pauses | `SOURCE-VERIFIED` | `rotation/RotationTimer.kt`, `rotation/RotationSelector.kt`, `rotation/RotationEnvironment.kt` |
| Source Serif 4 font and OFL license; visual fixtures | `SOURCE-VERIFIED` | `app/src/main/res/font/source_serif_4_smtext.otf`, `app/src/main/assets/licenses/source-serif-OFL.txt`, `docs/assets/FONTS-AND-VISUAL-FIXTURES.md` |
| Font/license/fixture hashes | `SOURCE-VERIFIED` | SHA-256 values recorded in §Document control and §Fonts; verified against working tree |
| Architecture doc lines 1–929 identical to `0b18794` original; lines 930–993 M9 addendum | `SOURCE-VERIFIED` | `docs/architecture/Mobius-Inner-Orbit-Architecture-v1.0.md`, `git show 0b18794:...`, SHA-256 `56abe4ba...` |
| ADRs `0001`–`0009`; no ADR `0010` | `SOURCE-VERIFIED` | `docs/decisions/` |
| `docs/testing/` contains 20 files | `SOURCE-VERIFIED` | `docs/testing/` listing at `a062250` |
| Gradle 8.9, AGP 8.7.2, Kotlin 2.1.20, JDK 17, SDK 35/33/26, `versionCode=28`, `versionName=0.9.0-m9-beta` | `SOURCE-VERIFIED` / `CI-VERIFIED` | `app/build.gradle.kts`, `build.gradle.kts`, `gradle/wrapper/gradle-wrapper.properties`, CI runs `47392507777`, `47393218404` |
| Fail-closed env JKS signing; no keystore/secrets in repo | `SOURCE-VERIFIED` | `app/build.gradle.kts`, `.github/workflows/android-debug.yml`, `.github/scripts/*.py`; secret values `NOT-VERIFIED` |
| Stable signing cert SHA-256 fingerprint | `HISTORICAL-DOCUMENTATION` / `CI-VERIFIED` | ADR `0004`, CI artifact/APK verification |
| Dual APKs and hashes; artifact id/digest | `CI-VERIFIED` | GitHub Actions runs `47392507777`, `47393218404`; artifact `15872066825` |
| 351 JVM/Robolectric tests, 32 suites, 0 failures in latest CI | `SOURCE-VERIFIED` / `CI-VERIFIED` | `@Test` count in `app/src/test/java/...`; check runs `145249332569`, `145251801867` |
| 20 Python policy/security tests | `SOURCE-VERIFIED` / `CI-VERIFIED` | `.github/scripts/test_*.py`; local `python3 -m unittest` run during inspection |
| 20 Robolectric PNG previews | `CI-VERIFIED` | CI evidence and Robolectric visual tests |
| 0 `androidTest`/Espresso suites; only 3/32 suites Robolectric | `SOURCE-VERIFIED` | `app/src/test/java/...` tree; no `androidTest` tree |
| No internet/analytics/tracking in manifest/code | `SOURCE-VERIFIED` / `CI-VERIFIED` | Manifest, Gradle files, Kotlin source scan, `.github/scripts/audit-privacy.py` |
| Runtime network capture proving no traffic | `NOT-VERIFIED` | No packet capture or device network log in repo |
| itel RS4 / Android 13 / Transsion OS acceptance | `FOUNDER-REPORTED` | `docs/testing/*device-checklist.md`, milestone records |
| Overlay/touch/drag/snap/persistence/reboot/rotation/battery/permissions on device | `FOUNDER-REPORTED` | Device checklists and milestone records; not independently reproduced |
| Play Protect loop and clean-install workaround; M4→M5 retention issue | `FOUNDER-REPORTED` / `HISTORICAL-DOCUMENTATION` | `docs/testing/PHONE-INSTALL.md`, M5/M6 records |
| M0–M9 trajectory and test counts per milestone | `HISTORICAL-DOCUMENTATION` / `FOUNDER-REPORTED` | Git history, ADRs, `docs/testing/M*-CI-EVIDENCE.md` |
| Robolectric offline staging fix; Okio allowlist; AAPT path shortening | `CI-VERIFIED` / `HISTORICAL-DOCUMENTATION` | Commits `0c719c0`, `e90b5ea`, `2b3e5d3`, `02df58d`; failed runs `47326297210`, `47389418863`, `47391084857` |
| v1.0 Beta acceptance | `FOUNDER-REPORTED` by brief; `NOT-VERIFIED` in repo | Brief framing vs `a062250` (`0.9.0-m9-beta`, 0 tags/releases, M9 not yet physically accepted) |
| Battery/TalkBack/OS-build/hardware telemetry | `NOT-VERIFIED` | No such telemetry found in inspected repo |
| Committed test reports | `NOT-VERIFIED` | No HTML/XML test reports committed; CI evidence used instead |

## Appendix A — Founder note, preserved verbatim

Source path: `docs/Founder_note.`  
Repository revision: `a0622508185a3d7245d5fee5882f9e61757d2a17`  
Original commit: `3dcc14b8c0f99f4b83c65a0c20a87f209b2435de` (`2026-12-03 19:49:16 +0300`)  
Size: 403 bytes  
SHA-256: `ea000380b9f1a2413056694da5df5fcd6f5fec26cd7010d5d6787099a7020149`

The following block reproduces the file byte-for-byte, including spelling, punctuation, indentation, and line breaks. It is not paraphrased, shortened, reinterpreted, or edited.

```text
To anyone reading this document,human or AI agent,
The fouder of Mobius,the organization behind the idea behind this project
  firmly decalres, believes, understands and lives. knowing
    "Surely goodness and mercy shall follow me all the days of my life,
    and I will dwell in the house of the Lord forever"
    from the Bible,Psalms 23:6.
     " I am one with Christ,Cheist is in me and me in Him"
```

## Appendix B — Inspection notes

- The dossier author inspected the repository at `a062250` on `2026-12-05` UTC.
- No application source code was modified. The only new file is this dossier.
- No keystore contents, passwords, signing secrets, tokens, private keys, or credentials are included.
- No physical-device test was performed by the dossier author.
- Where evidence is missing, this dossier says so explicitly rather than filling gaps with assumptions.
- If future commits change the code, this dossier should be treated as a historical baseline for `a062250`, not as a living specification.
