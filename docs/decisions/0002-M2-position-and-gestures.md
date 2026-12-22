# ADR 0002 — M2 drag, edge snap and position persistence

Status: implemented within the founder-approved M2 scope; device acceptance pending.
This extends the M0/M1 snapshot in ADR 0001 only for gestures and position storage.
It does not change the founder note or approved architecture document.

## Entry gate and evidence boundary

The founder reported M1 acceptance on the itel RS4 (Android 13), including GitHub
artifact delivery, installation, permission flow, foreground service and island
behavior. Before M2 code, the agent asked for the exact floating-keyboard test and
the founder selected Passed: an adjacent key immediately outside the rectangular
window registers. A key underneath the window, including visually transparent
rounded-corner pixels, may be intercepted. This is attributed founder evidence,
not an agent-run device test. No M2 device acceptance is claimed.

## State machine and input adapter

`IslandGesture` is Android-independent classification logic:

| Input | Transition/result |
|---|---|
| DOWN | Idle → Pressed, capture raw origin and event time |
| One-shot Android tap-timeout | Pressed → Long-press pending |
| MOVE or final UP exceeds Android touch slop (Euclidean distance) | Pressed/pending → Dragging |
| Movement exactly at/below slop | Remain pressed/pending; no window movement |
| UP, never dragged, duration below Android long-press timeout | Inert tap, reset Idle |
| UP, never dragged, duration at/above long-press timeout | Inert long press, reset Idle |
| UP after dragging | Final delta, edge snap, persist settled position, reset Idle |
| CANCEL, second pointer, detach or configuration interruption | Reset; abandon uncommitted drag |

The View uses ViewConfiguration.scaledTouchSlop/getTapTimeout/getLongPressTimeout,
not hardcoded gesture distances or timeouts. There is one short-lived tap-timeout
callback per touch, removed on release/cancel/detach; no idle timer or long-press
product action. Taps emit only the framework accessibility click event, not M3
expansion. Long presses have no action/haptic. A long hold can subsequently drag.
Returning within slop after crossing it does not turn a drag back into a tap.

Use raw screen coordinates and an immutable window origin captured at DOWN, not
moving View-local coordinates. Multi-touch cancels rather than changing fingers
or accidentally jumping. Non-finite input is ignored/cancelled safely.

## Window motion and safety

Only the existing pill-sized WindowManager window moves. Its measured dimensions,
M1 flags/type, color, text and no-focus behavior are unchanged. No hit padding,
scrim, invisible screen window, automatic expansion or overlay resize for gestures.

Compute bounded drag positions and coalesce updates through a single pending
postOnAnimation callback. It does not repost itself; there is no continuous frame
loop. On release use the latest input even if a frame has not executed, choose the
nearest safe horizontal edge (exact tie → right), clamp y, and snap in one update
without animation/bounce. Cancel drops pending updates and restores the press
origin; interrupted movement is not saved. Detach/removal cancels callbacks before
removing the window. Async window-update failures route to the service safe-stop
path rather than escaping a frame callback.

Use the M1 safe bounds (status/navigation bars and cutout), plus 8 dp margin where
space permits. Very small safe areas reduce margins rather than making dimensions
negative or placing the window outside the safe area. The API 26–29 conservative
fallback is not cross-device certification. All navigation modes and actual RS4
input dispatch must still be physically tested.

## Position-only Preferences DataStore

New runtime dependencies, both required for this approved milestone:

- androidx.datastore:datastore-preferences:1.1.7 — atomic Preferences position storage.
- kotlinx-coroutines-android:1.10.2 — asynchronous DataStore I/O and lifecycle scopes.

AndroidX support is enabled for DataStore; no AndroidX UI, Compose, Room, content
repository, serialization framework, network or analytics is added. JUnit remains
test-only. APK permissions remain exactly the three M1 permissions.

One top-level application-context delegate owns `island_position.preferences_pb`.
Schema 1 stores x/y, preferredEdge, full display width/height, rotation, densityDpi,
safe bounds and measured pill width/height. It does not store an enabled flag,
expanded state, content or a boot-restore request. Nothing starts automatically.

Write once per completed drag release, not per MOVE. Application-scoped coroutine
writes are ordered; stopping/destroying a service does not cancel them. A subsequent
enable waits for its preceding write before reading, avoiding stale rapid-toggle
restoration. Foreground entry happens immediately; attachment waits asynchronously
for position load so there is no intentional default-position flash. Disable and
service destruction cancel the service's pending attachment, not the application
DataStore. Storage errors are logged and can fall back to the safe default/last
durable record; do not claim successful persistence on I/O failure. Abrupt process
kill/power loss before an asynchronous write completes may lose that latest write.

Keep the last user-release snapshot as the canonical anchor across display-only
changes. On the same display/pill size, restore exact y with edge clamping. Across
orientation, insets, density or size changes, retain preferredEdge and map the
clamped relative vertical position into the new safe travel range. Display-only
transforms are not re-saved as new anchors, avoiding repeated-rotation rounding
accumulation. A subsequent user drag creates a new canonical anchor.

Validate metadata before arithmetic; clamp extreme x/y. Missing keys, wrong key
types, unknown schema/edge or invalid display/pill metadata reset to the safe
M1 top-right default. Replace corrupt DataStore protobufs with empty preferences.
An invalid current safe frame rejects attachment for safe service shutdown rather
than constructing an off-screen window.

## Signing and exclusions

Debug signing strategy is unchanged: no new secrets or keys. An uninstall between
differently signed builds erases position; restoration tests must use the same
installed APK. Stable development signing remains mandatory before persistent
user-created content in M4 (or earlier introduction of such content), with founder
approval of any signing Secret. Position-only M2 is not a content milestone.

No expansion, rotation, Workshop, editing, chakra/content features, glass effects,
continuous animation, accessibility service, network or M3+ functionality.

## Verification

The final suite contains 64 JVM tests across five suites, including real temporary-
file DataStore round-trip, reopening and corruption recovery. They do not exercise
Android WindowManager dispatch, framework MotionEvent delivery, service lifetimes,
keyboard hit testing or OEM battery policy. See M2-device-checklist.md and the CI
evidence document. M3 remains blocked until the founder accepts actual M2 testing.
