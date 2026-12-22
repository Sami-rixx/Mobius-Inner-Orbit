# MÖBIUS MUSE — INNER ORBIT
## Product Definition & Technical Architecture

**Version:** 1.0  
**Status:** Approved architecture baseline for implementation  
**Product:** Möbius Muse — Inner Orbit  
**Platform:** Native Android  
**Primary test device:** itel RS4 · Android 13 · MediaTek Helio G99 · 8 GB RAM + 8 GB extended RAM · 256 GB storage  
**Development constraint:** Phone-first development and testing  
**Design identity:** Deep Muse Blue · `#0A2463`

---

## 1. Executive Definition

Inner Orbit is a private, persistent, floating thought companion for Android.

It displays one personally selected affirmation, principle, intention or reflection inside a small, elegant Deep Muse Blue liquid-glass island. The island remains visible over ordinary applications, allowing the user to keep a chosen thought gently present throughout the day.

Inner Orbit is not a notification application, productivity dashboard, screen-monitoring assistant or conventional floating bubble.

Its defining principle is:

> **A meaningful thought, carried in the smallest possible visual form.**

The product has three experiences:

1. **Collapsed Island:** The primary experience. A very small floating pill displaying one short thought.
2. **Expanded Island:** A compact reveal containing the complete thought and a few essential controls.
3. **Workshop:** The main application, where users create, organise, edit and manage their affirmations and collections.

The collapsed island is the product. Everything else exists to support it.

---

## 2. Product Principles

Every implementation decision must respect these principles.

### 2.1 Minimal screen occupation

The island must occupy the smallest practical screen area.

- No permanent icon.
- No permanent settings button.
- No decorative controls in the collapsed state.
- No unnecessary margins inside the pill.
- No large invisible overlay window.
- No dashboard behaviour.
- No automatic expansion.

The default state is always collapsed.

### 2.2 User-authored meaning

The user must be able to create original thoughts, affirmations and collections.

The seven chakra collection is a built-in starting collection, not the foundation of the data architecture.

### 2.3 Privacy by architecture

Version 1 must operate entirely offline.

- No internet permission.
- No analytics or telemetry.
- No account system.
- No cloud dependency.
- No app inspection.
- No accessibility service.
- No screen capture.

The application must not need to know what another application the user is viewing.

### 2.4 Quiet persistence

The island should be present without demanding attention.

- No continuous animation.
- No pulsing or shimmering.
- No unnecessary vibration.
- No aggressive rotation.
- No sound.
- No promotional notification behaviour.

### 2.5 Brand integrity

The island must feel like a Möbius Muse object rather than a generic Android floating widget.

The visual language is:

- Deep Muse Blue `#0A2463`.
- Layered simulated liquid glass.
- Restrained gold accents.
- Soft reflections and precise edges.
- Elegant typography.
- Excellent contrast and legibility.

---

## 3. Experience Architecture

### 3.1 State A — Collapsed Island

This is the default and most important state.

**Initial visual specification:**

| Property | Initial specification |
|---|---|
| Visual height | 34–36 dp |
| Minimum width | Approximately 88 dp |
| Maximum width | 240 dp, subject to available screen width |
| Text | One line |
| Text size | Approximately 13 sp |
| Horizontal padding | Approximately 12 dp |
| Default position | Top-right, below status bar |
| Background | Simulated Deep Muse Blue glass |
| Controls | None permanently visible |

The island should size itself according to its content, within strict minimum and maximum bounds.

Long affirmations must have a dedicated `shortText` preview. If no preview exists, the application may derive one at a sensible word boundary, but users should be encouraged to provide their own concise version.

Do not display an ellipsis where a carefully authored short version would be more appropriate.

**Examples:**

- `I am becoming.`
- `Discipline creates freedom.`
- `I trust the process.`

The actual window should closely match the visual island's dimensions. Do not use a full-screen transparent window to simplify gestures.

### 3.2 State B — Expanded Island

Tapping the collapsed island expands it into a compact card.

Initial target:

- Width: approximately 260–300 dp.
- Maximum height: approximately 180 dp.
- Full affirmation.
- Collection name.
- Optional personal note or attribution.
- Previous and next controls.
- Favourite control.
- Collapse control.

The expanded state must remain a small reveal, not become a miniature application dashboard.

**Interactions:**

- Tap collapsed island: expand.
- Tap collapse control: collapse.
- Swipe left/right: previous/next affirmation.
- Swipe down: collapse.
- Drag: reposition.
- Long press: open Workshop.

The gesture implementation must distinguish taps, drags and long presses using Android touch slop and a deliberate gesture state machine.

Do not introduce a full-screen touch interceptor for outside-tap dismissal.

### 3.3 State C — Workshop

Workshop is the main Android application.

It contains:

1. Home / Orbit overview.
2. Affirmation editor.
3. Collections.
4. Favourites.
5. Appearance settings.
6. Behaviour settings.
7. Permissions and privacy.

The application should prioritise creating and managing thoughts, not displaying unnecessary statistics or productivity metrics.

The editor should allow users to create:

- Full affirmation.
- Short preview.
- Optional personal note.
- Optional attribution.
- Collection assignment.

Changes made in Workshop must update the floating island without requiring a device restart.

---

## 4. Collection Architecture

The first built-in collection is **The Seven Chakras**.

It must be implemented as a normal collection with associated content, not as seven hardcoded application modes.

Future collections may include:

- Discipline.
- Self-worth.
- Courage.
- Gratitude.
- Focus.
- Daily intentions.
- Personal philosophy.
- Original reflections.
- Custom user-created collections.

### Built-in collection behaviour

- Seeded on first launch.
- Available offline.
- Cannot be deleted in v1.
- Its affirmations can be favourited.
- Built-in content must not be duplicated during upgrades.
- Users can restore the original built-in content if necessary.

User-created collections must support creation, renaming and deletion.

---

## 5. Technical Architecture

### 5.1 Platform and stack

**Approved baseline:**

| Layer | Technology |
|---|---|
| Language | Kotlin |
| Platform | Native Android |
| Initial target device | Android 13 |
| Overlay | `WindowManager` |
| Overlay type | `TYPE_APPLICATION_OVERLAY` |
| Island rendering | Custom Android View |
| Background lifecycle | Foreground Service |
| Main application UI | Native Views initially; Compose optional |
| Content storage | Versioned local JSON repository |
| Settings storage | Preferences DataStore |
| Asynchronous operations | Kotlin Coroutines |
| Network | None |
| Accessibility service | None |

The project should not introduce unnecessary frameworks or dependencies.

### 5.2 Why custom View is the correct overlay choice

The island is a tiny, persistent object. It does not require a large declarative UI framework.

A custom View offers:

- Direct drawing control.
- Efficient rendering.
- Precise text measurement.
- Predictable gesture handling.
- Low idle overhead.
- Fewer dependencies in the persistent overlay process.

Compose may be considered for Workshop later, but it must not be a prerequisite for the first working island.

### 5.3 Application components

**MainActivity**
- Hosts Workshop.
- Handles onboarding.
- Manages permission requests.
- Exposes content and settings interfaces.

**OverlayService**
- Hosts the floating island lifecycle.
- Runs as a foreground service.
- Creates and owns the overlay controller.
- Observes repository changes.
- Handles screen-state changes.
- Controls automatic rotation.

**IslandWindowController**
- Creates and removes the overlay window.
- Manages `WindowManager.LayoutParams`.
- Updates position and size.
- Clamps the island to safe screen bounds.
- Handles display configuration changes.

**IslandView**
- Draws the collapsed and expanded states.
- Measures text.
- Renders simulated glass.
- Handles tap, drag, swipe and long-press gestures.
- Exposes appropriate accessibility descriptions.

**AffirmationRepository**
- Loads and saves collections.
- Provides current, next and previous affirmations.
- Manages favourites.
- Seeds built-in content.
- Handles versioned data migrations.

**SettingsRepository**
- Stores appearance and behaviour settings.
- Stores overlay position.
- Stores rotation preferences.
- Exposes observable configuration changes.

**PermissionCoordinator**
- Checks overlay permission.
- Requests notification permission.
- Explains required system settings.
- Detects revoked permissions and guides recovery.

### 5.4 Overlay configuration

Use:

`WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY`

Initial flags:

- `FLAG_NOT_FOCUSABLE`
- `FLAG_NOT_TOUCH_MODAL`

The window must be sized to the island itself.

Outside touches should pass through to the underlying application. The island should receive touches only within its own actual bounds.

The overlay must not take keyboard focus or attempt to provide text editing.

Do not implement tap-outside dismissal through a full-screen transparent window.

### 5.5 Foreground service and Android lifecycle

The island requires a foreground service to support its persistent behaviour.

The service must:

- Enter foreground promptly after being started.
- Display a low-importance notification.
- Maintain only the minimum necessary work.
- Avoid wake locks.
- Pause automatic rotation when the screen is off.
- Recover its state from local storage.
- Remove the overlay cleanly when disabled.
- Handle permission revocation without crashing.

The notification should be silent and clearly labelled:

**Inner Orbit active**

Optional actions:

- Open Workshop.
- Hide island.

The notification is a system requirement, not a second product interface.

On Android 13, notification permission should be explained and requested before enabling the island. If denied, the service's foreground notification may not appear in the notification drawer, although Android still exposes foreground-service information through system interfaces.

For Android 14 and later, the foreground-service type and associated permissions must be reviewed against the actual use case and current Android requirements. `specialUse` may be relevant, but must not be assumed automatically approved for distribution.

The application must never promise that a foreground service guarantees survival against OEM battery management or user force-stop.

### 5.6 Boot and recovery

Boot restoration is a later hardening task, not a prerequisite for the first prototype.

When implemented:

1. Check that the island was previously enabled.
2. Check overlay permission.
3. Restore saved position and configuration.
4. Respect Android background-start restrictions.
5. Start the service only when legally and technically permitted.

If restoration is blocked, the application should explain how to re-enable the island.

On the itel RS4, test Transsion battery optimisation, background activity restrictions and autostart behaviour directly. Do not assume that generic Android guidance describes the exact device settings.

---

## 6. Positioning and Gesture Behaviour

### Positioning

The island should initially appear near the top-right corner, below the status bar.

The user can drag it anywhere within the safe display area.

On release:

- Snap gently to the nearest horizontal edge.
- Preserve a small safe margin.
- Clamp vertically to prevent obstruction of system navigation.
- Save the resulting position.

The position must survive application restarts and configuration changes.

### Gesture state machine

The gesture controller must distinguish:

- Idle.
- Pressed.
- Dragging.
- Long-press pending.
- Expanded.

Movement beyond touch slop transitions to dragging.

A stationary long press opens Workshop.

A tap expands or collapses according to the current state.

Do not add bounce, excessive spring effects or gesture behaviours that make the island feel playful rather than precise.

### Position persistence

Persist:

- Horizontal position.
- Vertical position.
- Preferred horizontal edge.
- Collapsed/expanded preference, if appropriate.
- Display dimensions or sufficient information to reclamp after configuration changes.

Always validate saved coordinates against the current display bounds.

---

## 7. Visual Architecture — Simulated Liquid Glass

True real-time background blur is not a v1 requirement.

A third-party overlay is a separate Android window and cannot reliably access the pixels behind it. Cross-window blur is conditional on system support and device configuration.

The product must therefore be visually convincing without depending on actual background blur.

### Material construction

1. Deep Muse Blue base.
2. Subtle vertical/radial gradient.
3. Soft top inner highlight.
4. Restrained bottom inner shadow.
5. Thin edge lighting.
6. Very subtle specular reflection.
7. Carefully controlled translucency.
8. High-contrast typography.

The glass should look layered and dimensional, not like a generic dark rounded rectangle.

### Colour direction

- Primary: `#0A2463`
- Supporting dark blue: `#071A4D`
- Light reflection: soft blue-white.
- Text: white or near-white.
- Gold: reserved for rare meaningful accents.

Gold must not dominate the island. It may be used for a favourite indicator or a very subtle detail in the expanded state.

### Typography

Use a refined, highly legible serif-leaning typeface where licensing and Android packaging permit.

Potential candidates include Newsreader, Lora or Source Serif 4.

Typography must be tested on the physical device at the intended small size. A beautiful typeface that becomes difficult to read is not acceptable.

### Performance rules

- Render static material layers efficiently.
- Cache reusable drawing resources.
- Avoid continuous animations.
- Avoid `RenderEffect` in the initial implementation.
- Invalidate only when content or state changes.
- Do not use large image assets for a small pill.

The visual material must be tested against white, black, colourful and photographic backgrounds.

---

## 8. Data Architecture

### Storage decision

Use a versioned JSON document for the small affirmation and collection dataset, with an atomic write strategy and a repository abstraction.

Use Preferences DataStore for application settings.

This avoids introducing Room, KSP and database migration complexity before the application needs a relational database.

The repository interface must be designed so that Room can replace the JSON implementation later without rewriting the UI or overlay lifecycle.

### Collection model

- `id`
- `name`
- `slug`
- `description`
- `origin` — BUILT_IN or USER
- `sortOrder`
- `createdAt`
- `updatedAt`

### Affirmation model

- `id`
- `collectionId`
- `text`
- `shortText`
- `attribution`
- `personalNote`
- `isFavourite`
- `sortOrder`
- `createdAt`
- `updatedAt`

### Application settings

- `islandEnabled`
- `activeCollectionId`
- `opacity`
- `sizeScale`
- `fontScale`
- `rotationMode`
- `rotationIntervalMinutes`
- `favouritesOnly`
- `batteryConsciousMode`
- `hapticsEnabled`
- `hideInLandscape`
- `notificationEnabled`

### Position state

- `x`
- `y`
- `preferredEdge`
- `displayConfiguration`

### Rotation modes

- Manual.
- Sequential.
- Shuffle.

Automatic rotation must be optional and disabled by default.

Initial default interval, if enabled: 25 minutes.

Rotation must pause when:

- The screen is off.
- The island is expanded.
- The user is actively dragging.
- The application is otherwise in a state where changing the thought would be disruptive.

Manual navigation should reset the next rotation interval.

### Data integrity

- Stable identifiers.
- Versioned schema.
- Safe atomic writes.
- Built-in seed deduplication.
- Graceful recovery from invalid or incomplete data.
- JSON export and import deferred until a later release.

---

## 9. Performance Requirements

The itel RS4 is the primary acceptance device.

The application must not mistake available RAM or extended RAM for permission to waste resources.

### Requirements

- Near-zero idle CPU while the island is visible and static.
- No continuous animation.
- No screen polling.
- No unnecessary background timers.
- No network activity.
- No wake locks.
- No unnecessary bitmap allocation.
- Smooth drag and expansion.
- No duplicate overlay windows.
- No unexpected battery drain.

Performance must be measured, not assumed.

Record:

- Process memory.
- Idle CPU.
- Battery consumption over a fixed test period.
- Drag responsiveness.
- Expansion/collapse responsiveness.
- Service survival.
- Recovery after screen-off and screen-on cycles.

Suggested initial engineering targets:

- Expansion/collapse animation: approximately 250–300 ms.
- Drag updates: coalesced to display frames.
- Static island: no continuous redraw loop.
- APK size: keep dependencies and bundled assets lean.

These are engineering targets, not claims of measured performance.

---

## 10. Development Roadmap

Implementation must be milestone-driven.

Do not begin the full application before the smallest working overlay has been validated.

### M0 — Environment and build validation

**Objective:** Prove that the development environment can build and install a minimal native Android application.

Tasks:
- Establish Kotlin/Gradle project.
- Verify Android SDK availability.
- Build a minimal debug APK.
- Install on the itel RS4.
- Verify log access.
- Record build time and memory constraints.

Acceptance:
- A repeatable build and installation process exists.

### M1 — Smallest working island

**Objective:** Display a static Deep Muse Blue pill over other applications.

Tasks:
- MainActivity.
- Overlay permission flow.
- Foreground service.
- Notification.
- WindowManager controller.
- Static custom View.
- Enable/disable behaviour.

Acceptance:
- Appears over Chrome, WhatsApp and Termux.
- Does not cover system navigation.
- Outside touches pass through.
- Disabling removes it.
- Missing permission causes no crash.
- No full-screen transparent overlay.

**This is the most important milestone.**

### M2 — Drag and position persistence

Tasks:
- Touch slop.
- Drag handling.
- Edge snapping.
- Safe-area clamping.
- Position persistence.

Acceptance:
- Reliable movement.
- Tap does not accidentally drag.
- Position survives application restart.
- No duplicate windows.

### M3 — Expand and collapse

Tasks:
- Expanded card.
- Full affirmation.
- Previous/next controls.
- Favourite control.
- Long-press Workshop access.
- Restrained transitions.

Acceptance:
- Small expanded footprint.
- Reliable gestures.
- Legible content.
- No accidental interaction with underlying apps.

### M4 — Local content engine

Tasks:
- Repository.
- JSON storage.
- Settings DataStore.
- Chakra collection seeding.
- Current/next/previous logic.
- Favourites.

Acceptance:
- Content persists offline.
- Built-in content is not duplicated.
- Collection changes update the island.

### M5 — Workshop

Tasks:
- Collection management.
- Affirmation editor.
- Create/edit/delete operations.
- Active collection selection.
- Favourite management.

Acceptance:
- Users can manage their own thoughts without editing the overlay directly.
- Changes appear on the island immediately.

### M6 — Appearance and behaviour settings

Tasks:
- Opacity.
- Island size.
- Font size.
- Position reset.
- Rotation settings.
- Battery-conscious mode.
- Permission status.

Acceptance:
- Settings update the actual overlay.
- Defaults remain minimal.

### M7 — Rotation and lifecycle hardening

Tasks:
- Manual/sequential/shuffle modes.
- Screen-off pause.
- Expanded-state pause.
- Service recovery.
- Permission revocation handling.
- OEM battery behaviour testing.

Acceptance:
- No unnecessary background work.
- Predictable rotation.
- Graceful recovery.

### M8 — Visual refinement

Tasks:
- Final glass material.
- Typography.
- Edge lighting.
- Subtle reflections.
- Contrast tuning.
- Animation refinement.

Acceptance:
- Premium appearance on the actual device.
- No dependence on real background blur.
- No excessive visual effects.

### M9 — Beta readiness

Tasks:
- Extended real-device testing.
- Data integrity testing.
- Lifecycle testing.
- Accessibility review.
- Permission and privacy review.
- Release APK generation.

Acceptance:
- Reliable, understandable and visually consistent v1.

---

## 11. Testing Strategy

All major milestones must be tested on the physical itel RS4.

### Permission testing

- Grant overlay permission.
- Deny permission.
- Revoke permission while running.
- Regrant permission.
- Deny notification permission.
- Re-enable the island.

### Overlay testing

- Chrome.
- WhatsApp.
- Termux.
- File manager.
- Settings.
- Video playback.
- Light and dark applications.
- Portrait and landscape.

### Gesture testing

- Tap.
- Slow drag.
- Fast drag.
- Edge snapping.
- Long press.
- Swipe left/right.
- Swipe down.
- Repeated expansion and collapse.

### Lifecycle testing

- Switch between applications.
- Turn screen off and on.
- Restart application.
- Kill the process.
- Force-stop application.
- Reboot device.
- Activate battery saver.
- Revoke permissions.

A force-stopped application must not be represented as guaranteed to restart automatically. Android intentionally restricts this behaviour.

### Visual testing

Test against:
- White backgrounds.
- Black backgrounds.
- Bright colours.
- Photographs.
- Video.
- Dense text.
- Terminal interfaces.

### Performance testing

Measure memory, CPU, battery and interaction smoothness over repeatable intervals.

Do not declare performance acceptable solely because the island appears to work.

---

## 12. Explicit v1 Exclusions

The following are not part of the initial release:

- Real-time background blur dependency.
- Screen capture or MediaProjection.
- Accessibility service.
- Per-application automatic hiding.
- App usage monitoring.
- Cloud synchronisation.
- AI-generated affirmations.
- User accounts.
- Multiple simultaneous islands.
- Editing text directly inside the overlay.
- Full-screen touch interception.
- Animated liquid surfaces.
- Continuous glow or shimmer.
- Streaks, badges and gamification.
- Social sharing.
- Complex chakra-specific visual themes.
- Remote content delivery.

These may be reconsidered only when a clear product need justifies the additional complexity.

---

## 13. Important Engineering Risks

| Risk | Mitigation |
|---|---|
| Transsion firmware kills the service | Physical-device testing, battery guidance, graceful recovery |
| Overlay permission revoked | Permission checks and recovery interface |
| Touch behaviour is inconsistent | Small bounded window and explicit gesture state machine |
| Long affirmations make island too wide | Authored short previews and strict width limit |
| Real blur unavailable | Simulated glass as the permanent visual foundation |
| Drag jank | Frame-coalesced updates and custom View |
| Android foreground-service restrictions | Version-aware lifecycle and permission handling |
| Phone-first build limitations | Minimal dependencies and repeatable build workflow |
| Corrupted local data | Versioned schema, atomic writes and recovery path |
| Notification permission denied | Explain permission before enabling; handle degraded visibility |

---

## 14. Final Product Acceptance Criteria

Inner Orbit v1 is not complete simply because a floating pill appears.

It is ready for beta only when:

1. The collapsed island occupies a genuinely small area.
2. It displays a readable, meaningful thought.
3. It floats above ordinary applications.
4. It can be moved and its position persists.
5. It expands and collapses predictably.
6. It does not interfere with touches outside its bounds.
7. Users can create and organise their own affirmations.
8. The seven chakra collection works as ordinary built-in content.
9. The application functions entirely offline.
10. The island uses the Möbius Muse visual identity.
11. Performance has been measured on the itel RS4.
12. Permission loss and service failure are handled gracefully.

---

## 15. Implementation Directive

Build Inner Orbit in milestone order.

The first deliverable is not the full application. It is a working, minimal, native Android overlay on the itel RS4.

Do not implement future features prematurely.

Do not replace the approved architecture with a web application, PWA, notification widget or accessibility overlay.

Do not add dependencies without explaining their necessity.

Do not claim that a milestone has passed without physical-device evidence.

Keep source code modular, maintainable and suitable for later development by multiple coding agents.

Document architectural decisions and test evidence in the repository.

**The defining quality of Inner Orbit is not how much it can display. It is how little space it needs, how quietly it behaves, and how reliably it carries a meaningful thought.**

*An entire philosophy, distilled into a floating island.*

---

**End of Architecture Document — Möbius Muse / Inner Orbit v1.0**


## M9 implementation and Beta review addendum — 2026-12-03

The preceding approved product/architecture baseline is retained. M1–M8 are now
founder-accepted on itel RS4/Android13; M9 is implemented pending final physical
Beta acceptance. No feature expansion, real-time blur or runtime dependency added.

### Final visual/accessibility implementation

M8 permanent simulated-glass foundation is native Custom View, cached gradients/
paths, restrained top lip/rim/specular/bottom shadow and localized reading-opacity
floor. Bundled unmodified Source Serif4 SmText Regular at13sp default; full SIL OFL
packaged. One270ms monotonic non-spring bounds transition; static idle/no blur.
Founder accepted depth/legibility/contrast/smoothness and preserved M1–M7.
Workshop now shares Deep Muse Blue#0A2463, warm white#F7F5EE and gold#E8CE91,
serif headings, sans body,48dp-minimum native controls, outlined quiet button
surfaces and spacing. Existing navigation/editor/live DataStore behavior retained.
Native names/labelFor/headings/live regions/TalkBack click/long-click routes reviewed.
No accessibility service. Expanded navigation buttons48×48dp at normal bounds.
Collapsed34–36dp is an intentional minimum-target exception required by the tiny
island architecture; constrained safe areas may reduce other targets. Never create
an invisible larger touch region. Physical TalkBack/font/display scaling is a Beta
gate, not asserted from Robolectric or declared universally WCAG-compliant.

### Data/lifecycle and privacy policy

One application-owned JSON repository with Mutex transactions and disk-before-
StateFlow publication.5MiB bounded read/write limit; writes rejected before backup
rotation when oversized. Same-directory temp file, file descriptor fsync, backup
rotation then atomic primary rename, no non-atomic fallback. Corrupt/oversized
primary checks valid backup; invalid pairs quarantined raw before empty reseeding.
Future schema is refused without downgrade; real I/O/permission/restore errors
propagate rather than silently reseed. Failed rename retains old state and temp
cleanup. No directory fsync: do not promise survival of every abrupt power loss or
OEM/filesystem failure. Backup is the last committed snapshot, not an export or
multi-version history. App-private/no OS backup; uninstall clears user data.
Explicit service commands serialize persisted intent; attachment cancellation/
single controller and final enabled-intent check guard rapid toggles. JVM tests
exercise command order/faults, not real OEM WindowManager teardown; physical stress
and upgrade checks remain mandatory.

The founder explicitly resolved M9's initial three-permission wording in favour of
preserving M7 reboot recovery: final exact policy is **four**, SYSTEM_ALERT_WINDOW,
FOREGROUND_SERVICE, POST_NOTIFICATIONS, RECEIVE_BOOT_COMPLETED. No INTERNET,
analytics/telemetry/account, usage/accessibility/capture or wakelock. CI checks both
packaged permission sets, scoped first-party APIs, resolved runtime dependencies
and known tracker DEX signatures; static scans are not an absolute proof against
all possible obfuscated/custom behavior. No runtime network/font-provider path.

### Release boundary and evidence

Code28/name0.9.0-m9-beta builds both debug and non-debuggable release. Release retains
same established development signer/package for in-place direct-beta upgrades;
no new production/Play signing identity or app-store certification claimed.
Minify/resource shrinking disabled to keep release aligned with tested code/font.
CI verifies each APK/cert/version/font/license/privacy/permission set and release
manifest flags; debug JVM/native tests cover sources shared with release. APKs,
checksums/reports and20+ off-device render PNGs are artifacts, not tracked binaries.
See ../testing/RELEASE.md, ../testing/M9-CI-EVIDENCE.md and
../testing/M9-device-checklist.md. M9 acceptance requires founder physical results,
including upgrade/data retention, TalkBack, rapid toggles, measured idle/memory/
battery and overnight/OEM recovery. API35+ boot remains deferred/manual; target33
and primary Android13 support are not a claim of modern Play target compliance.
