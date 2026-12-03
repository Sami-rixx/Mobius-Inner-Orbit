# ADR 0003 — M3 compact reveal, dynamic bounds and gesture arbitration

Status: implemented within founder-approved M3 scope; physical-device acceptance
pending. Founder note and architecture document remain unchanged.

## Accepted input and scope boundary

The founder accepted M2 on itel RS4/Android 13: installed APK, smooth dragging,
slop distinction, nearest-edge snap, status/navigation safety, restart/rotation
persistence without drift/loss, adjacent-key pass-through and intact M1 permission/
notification behavior. These are attributed founder results, not agent testing.

This M3 implements only expansion/collapse of the static current thought. The full
text is still `I am becoming.` (no invented longer affirmation). `Inner Orbit ·
Prototype` is a static collection-name display label, not a content pack, seeded
collection, repository or M4 dataset. User has explicitly deferred favorites,
next/previous, content editing and all Workshop actions. Long press remains inert.

## One surface, native content and actual resizing

Keep IslandView as the custom-drawn window surface, now a framework FrameLayout
with native TextViews and a native Collapse Button as expanded-only children.
This keeps built-in text rendering and a real accessible button without Compose
or another UI dependency. No content lookup, extra runtime library or network.

- Collapsed: accepted M1/M2 measurement (36 dp high, content-sized 88–240 dp width).
- Expanded: 280 × 156 dp nominal, width/height constrained to safe available space;
  never more than 180 dp high. Native collection label, full static thought and
  48 dp-high Collapse control, no other permanent controls.
- One TYPE_APPLICATION_OVERLAY window retains NOT_FOCUSABLE/NOT_TOUCH_MODAL and
  the small current footprint. Add WATCH_OUTSIDE_TOUCH for one outside-DOWN signal,
  not a touch interceptor or a screen-sized dismissal layer.
- Surface draws Deep Muse Blue to its current dimensions; native content is clipped
  to the same rounded outline. No elevation/shadow exterior padding added to root.
- Use ValueAnimator (270 ms, DecelerateInterpolator), no bounce/physics or repeated
  idle frame callback. Android animator duration scale, including animations off,
  remains authoritative. Do not claim measured device timing from that constant.
- Update LayoutParams x/y/**width/height** every changed animation frame. This is
  not a scale/fade inside a fixed expanded touch window. Clamp every interpolation
  frame, with exact destination sizing at completion. Card children crossfade/
  clip within that surface; do not enlarge the window to accommodate hidden children.

Presentation state: Collapsed → Expanding → Expanded → Collapsing → Collapsed.
It is process-local and never persisted. The presentation rotation-blocking gate
covers expanded and both transition phases; OverlayRuntime also blocks when the
service is not ON. No rotation timers are implemented. Future rotation must also
check dragging, screen state and other applicable lifecycle constraints.

## Gesture ownership

A single pure IslandGesture classifier owns each raw-coordinate pointer sequence.
The View adapts framework input; native Collapse remains callable by accessibility.
Expanded/body control hit testing uses its actual native button bounds, with no
external hit padding. Native pointer handling is arbitrated by the parent so a
drag beginning over Collapse cannot also click it on UP.

- Collapsed tap/sub-slop jitter expands. A gesture that has crossed touch slop is
  always movement, even when returning to origin, and cannot expand at release.
- Collapsed movement in any direction preserves M2 drag behavior.
- Expanded initial movement beyond slop that is predominantly downward
  (`dy > 1.25 × abs(dx)`) locks to swipe-collapse, not window movement.
- Swipe-collapse requires release with downward travel >= max(32 dp, 3 × Android
  slop), still predominantly downward. Short/returned swipes are inert.
- Expanded other movement locks to drag; changing direction later does not turn
  it into a swipe. Downward dragging from the pill is always still available.
- Tap Collapse requires DOWN and UP over its button without slop crossing or a
  long hold. Expanded-body taps do nothing. Long press has no action/haptics.
- Multitouch, cancellation, detach and configuration interruption cancel the
  sequence, return any uncommitted drag to its origin and clear one-shot callbacks.
- Input during transitions is consumed only within the current small window and
  cannot become a stray new drag/tap at UP. Outside-DOWN may reverse expansion.
- Repeated requests for the same presentation target do not restart animation.
  A reversed transition starts from current bounds/reveal, not stale endpoints.

## Position and cleanup

Expansion stores the pre-reveal collapsed home transiently. Card growth follows
the preferred edge and clamps upward near the bottom. Collapse without a user
drag restores the exact collapsed home, not that temporary upward clamp. Neither
transition writes DataStore. Expanded drag releases compute/persist collapsed-size
coordinates using the existing schema, edge and display frame—never card dimensions
or an expanded flag. Display-only changes still preserve the M2 canonical anchor.

Disable/destruction cancels animator/update listeners, pending drag frames and
input timeouts before detaching. Cancel completion listeners cannot resurrect the
surface. Configuration changes immediately collapse and remeasure in the new safe
frame. Async window errors route to the service's safe-stop path.

## Navigation semantics without app inspection

The requirement to collapse when navigating away is implemented through signals
available without violating the architecture:

1. ACTION_OUTSIDE on the existing nonmodal bounded window: collapse while the
   underlying app receives its own touch gesture; no full-screen interceptor.
2. ACTION_SCREEN_OFF: immediate collapse, no animation left running while asleep.
3. MainActivity.onResume (launcher/notification/control screen): immediate collapse
   through a process-local callback without starting a stopped service.
4. ACTION_CLOSE_SYSTEM_DIALOGS, when delivered by the OS, for Home/Recents/system
   navigation. Register non-exported on API 33+, unregister on service destruction.
5. Configuration changes: immediate collapse/reclamp as above.

A global overlay does not receive another app's Activity lifecycle or universal
Home/Back key events. Foreground-app inspection, usage permission, accessibility
service or keyboard focus interception would violate the design. Therefore an app
switch with none of these signals (hardware/OEM shortcuts, some navigation modes)
cannot be promised to collapse immediately. This limitation is disclosed, not
silently replaced with a privacy-invasive mechanism. Verify actual RS4 navigation
behavior; any additional requirement needs an explicit architecture decision.

## Verification and distribution

No toolchain or signing changes. Stable debug signing remains required before any
persistent user-created content (M4+). Uninstalling differently signed CI builds
clears position; persistence regression tests must use one installed APK.

Keep CI APK existence/ZIP/classes.dex/signature/permission validation, non-blocking
lint, actions/upload-artifact@v4, stable artifact name and requested 30-day retention.
Final suite: 112 JVM tests across eight suites, including existing DataStore
round-trip/corruption checks. They test policies/geometry, not Android rendering,
WindowManager input timing, receiver delivery or real animator scheduling. Device
checklist covers those gaps. M4+ is not implemented and requires explicit approval.
