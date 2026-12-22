# M3 founder physical-device checklist

Acceptance update: M3 accepted by founder report before M4. The APK installed;
tap-expand/swipe-collapse, restrained 270 ms transition, drag-vs-tap distinction,
dynamic window-bound pass-through and intact M1/M2 behavior were verified on RS4.
This is founder-reported evidence, not agent-run instrumentation. Historical boxes
below were not individually reported (do not infer every accessibility/scaling case).

Historical checklist status before that report: NOT RUN. M2 was accepted by the founder on the Android 13 itel RS4,
including smooth drag, slop classification, snap, safe bounds, persistence across
app restarts/rotation, adjacent-key pass-through and intact M1 permission/notification
flows. That evidence does not automatically accept the new M3 code.

## Incremental delivery

Commit (a) introduces the expanded native text/control layout, transient presentation
state and dynamic WindowManager resize/animation. Gestures are wired in commit (b).
Use the final verification APK, not this intermediate layout-only build, for M3 tests.
No debug expand button or automatic expansion is added to ship this intermediate step.

## Final-APK tests (to be completed on RS4)

Record source commit, run URL, APK checksum, firmware, display/font scale,
orientation, navigation mode and observations. Test over Chrome, WhatsApp and Termux.

- [ ] Tap collapsed island → compact card with full static thought, collection label
      and Collapse control only; long press does nothing.
- [ ] Card width approximately 280 dp and height <=180 dp, safe-area constrained.
- [ ] Expansion/collapse is restrained, around 270 ms at default animation scale;
      no bounce, residual shimmer or idle animation. Check Android animations-off.
- [ ] Window dimensions follow the visual surface during transitions; no retained
      expanded hit region after collapse and no full-screen touch blocker.
- [ ] Collapse control and downward swipe reliably collapse; short jitter does not.
- [ ] A drag never triggers tap-expansion; a long hold never opens Workshop.
- [ ] Adjacent floating-keyboard keys outside the rectangular window work in both
      sizes, after movement, and immediately after collapse. Under-window keys may
      be intercepted; transparent rounded corners belong to rectangular bounds.
- [ ] Expand near each edge/corner and bottom: card clamps clear of status/cutout/
      navigation; collapse returns to the saved collapsed position without drift.
- [ ] Disable during expansion/collapse removes all windows and callbacks cleanly.
- [ ] Repeated transitions, orientation changes and permission revoke/regrant leave
      no duplicate/ghost windows, stuck expanded state or corrupted saved position.

Gesture arbitration/navigation/persistence checks are listed below.
M3 is not device accepted until the founder reports those final-APK results.

## Gesture arbitration and movement

- [ ] Short tap/sub-slop jitter expands the pill; intentional collapsed drag never
      expands on release, even if the finger returns to its starting point.
- [ ] Downward dragging of the collapsed pill still drags (not a collapse gesture).
- [ ] On expanded card, predominantly downward movement is reserved for swipe-down:
      at least max(32 dp, 3 × touch slop) downward travel on release collapses.
- [ ] An incomplete/down-then-returned swipe leaves the card expanded and unmoved.
- [ ] Expanded horizontal/upward/other diagonal drags move and snap; a gesture first
      classified as drag cannot change into a collapse swipe when direction changes.
- [ ] Drag starting on Collapse moves rather than activating the button. Tap needs
      DOWN and UP within the button. Holding it does nothing (no repeat click).
- [ ] Cancel/multi-touch followed by a new tap or drag has no stale action/origin.
- [ ] Touches beginning during the animation cannot become a stray expand/drag at UP.
- [ ] Long-press both surfaces: no menu, Workshop, vibration or content action.

## Lifecycle, navigation and storage

- [ ] Tap outside the expanded rectangular window: underlying key/app receives the
      tap and the island collapses, without an invisible outside-tap interceptor.
- [ ] Home/Recents: verify collapse on this firmware's system-dialog-close broadcast.
- [ ] Screen off/on: return collapsed; no delayed animation callback restores card.
- [ ] Reopen Inner Orbit's control screen (launcher or notification): collapsed.
- [ ] Rotate or change display configuration mid-transition: collapsed safely.
- [ ] Drag expanded card, release, collapse, disable/re-enable: collapsed-size position
      restores. Temporary card dimensions are never written to DataStore.
- [ ] Expand near bottom, then collapse without moving: exact previous pill position
      restored, not the card's temporary upward clamp. Repeat to detect drift.
- [ ] Drag collapsed pill, then screen off/reopen shell: latest saved position remains.
- [ ] Rapid collapse/expand/outside-touch/disable sequences leave one or zero windows
      as expected; service and notification controls remain accepted M1 behavior.
- [ ] Font/display scaling: full thought, label and Collapse button remain readable
      and usable within the compact height; record clipping rather than assuming fit.

Navigation is privacy-preserving: ACTION_OUTSIDE on the existing bounded window,
screen-off, reopening the shell, configuration changes, and system-dialog-close
broadcasts when supplied by Android. There is no app monitoring, usage permission,
accessibility service or full-screen window. If an app is switched without any of
these signals (e.g. a hardware shortcut or OEM-specific navigation), immediate
collapse is not guaranteed. Record actual RS4 behavior; do not work around security
or silently add foreground-app inspection.

Use one installed final APK for persistence tests. Different fresh-runner debug
keys can require uninstalling, which intentionally clears DataStore and grants.
M4+ remains blocked; no rotation timer currently exists to run while expanded.


## Final verification and acceptance record

CI's 112 JVM tests check classifier outcomes, transient presentation state,
transition coordinate/size interpolation and collapsed-only persistence geometry,
alongside the accepted M1/M2 regression suites. They do not simulate Android's
ValueAnimator scheduling, WindowManager timing, native Views, input dispatcher,
receiver delivery, OEM Home/Recents behavior or screen-reader interaction.

- [ ] TalkBack/accessibility click expands the pill and native Collapse button is
      discoverable and activatable; expanded text and collection label are announced.
- [ ] Native Collapse button press state clears after moving, cancellation and
      multitouch. No button click fires after an intentional drag.
- [ ] Default, reduced and disabled animation scales have no stuck input block or
      expanded-sized hit region after the surface looks collapsed.
- [ ] Compare left/right/bottom positioning before expansion and after collapse;
      repeated round trips do not change the saved position without a user drag.
- [ ] Repeat M1 notification denial/Continue and app Disable while expanded; intact
      drawer/system-indicator distinction, no new permissions requested.
- [ ] Idle CPU and background behavior return to baseline after transitions end.

Founder M3 acceptance: **pending**.

- APK source commit / Actions run / SHA-256:
- Transition appearance and timing observations:
- Window-bounds/keyboard pass-through results:
- Gesture conflict/cancellation results:
- Navigation/screen-off/configuration results (include any no-signal case):
- Persistence and M1/M2 regressions:
- Accessibility/scaling results:
- Bugs and measurements:

Do not proceed to M4 or introduce user-created content until explicitly approved.
The stable development-signing decision remains required before persistent
user-created content; no signing secrets were introduced for M3.
