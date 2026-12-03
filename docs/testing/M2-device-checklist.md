# M2 physical-device checklist

## Acceptance update

M2 accepted by founder report before M3: APK installed on RS4; smooth dragging,
correct slop/tap distinction, nearest-edge snap, safe status/navigation bounds,
position persistence across app restarts and rotation without drift/loss; adjacent
floating-keyboard keys still work and M1 permission/notification flows remain intact.
This is founder-reported physical evidence, not agent-run instrumentation. The
historical boxes below were not individually reported; do not infer extra results
(e.g. every multitouch/force-stop/performance subcase) from milestone acceptance.

## Prerequisite evidence (founder report)

M1 accepted: GitHub artifact delivery, installation, permission flow, foreground
service and floating island behavior verified on the itel RS4. The founder also
selected **Passed** for the final adjacent floating-keyboard-key test before M2
implementation: a key immediately outside the rectangular window registers.
Keys under the island are expected to be intercepted; transparent rounded corners
can still be inside its rectangular bounds. The agent did not perform these tests.

## M2 commit (a) — NOT device accepted

Record APK source commit, run URL/checksum, firmware, navigation mode, font/display
scale, orientation and observations. Test in Chrome, WhatsApp and Termux.

- [ ] Short taps and sub-touch-slop jitter do not move the island or expand it.
- [ ] Stationary long press has no action; subsequent deliberate drag works.
- [ ] Slow, fast and diagonal drags follow the finger without feedback/jumps.
- [ ] Release snaps to the nearest horizontal edge with a small safe margin.
- [ ] Top/bottom drags remain clear of status/cutout and system navigation.
- [ ] Cancelled/interrupted and two-finger touches do not leave a stuck drag.
- [ ] Portrait/landscape changes during a drag leave a safely bounded island.
- [ ] Adjacent floating-keyboard keys still register outside the rectangle after
      moving the island; keys directly underneath remain intercepted.
- [ ] Window has no invisible padding, extra controls or new screen occupation.
- [ ] App and notification Disable still remove the window/service cleanly.
- [ ] Disable during drag leaves no ghost window or queued update crash.
- [ ] Repeated enable does not duplicate windows. Screen off/on remains safe.

The intermediate commit (a) had no disk persistence. Use the latest verification
APK for the persistence tests below; do not infer them from the drag-only artifact.
M3+ gestures/content/features remain absent.

## M2 commit (b) — persistence/recovery, NOT device accepted

Use the **same installed APK** for these tests: fresh-runner debug certificates can
force uninstall between builds, and uninstall intentionally erases DataStore.

- [ ] Drag/release near left-middle; disable, then enable: same edge/y restored.
- [ ] Repeat near right-bottom and right-top, checking safe margins/navigation.
- [ ] Disable immediately after release, then enable: ordered save/read restores
      the latest settled position; no stale/default flash or duplicate window.
- [ ] Close/reopen Activity and disable/re-enable without losing saved position.
- [ ] Force-stop, manually open and Enable: last durable released position restored.
- [ ] Reboot, manually open and Enable: position restored; no auto-start expected.
- [ ] Portrait → landscape → portrait: retain preferred edge and relative vertical
      anchor; no off-screen coordinates, navigation overlap or rotation drift.
- [ ] Rotate while disabled, then enable: saved old display coordinates recover safely.
- [ ] Change display/font size; enable/configure and check bounded, readable placement.
- [ ] Rotate, cancel a drag or disable during a drag: uncommitted movement is not
      saved; the last completed release remains the anchor.
- [ ] Permission revoke/regrant preserves saved position and M1 recovery behavior.
- [ ] A storage failure in logs is not reported as successful restoration. I/O or
      corrupted data may recover to a safe default; do not infer persistence from CI.

DataStore stores x/y, preferred edge, schema, display dimensions, rotation,
density, safe insets and measured pill size. No content or enabled flag is stored.
Only completed drag releases are saved. Display-only transforms do not overwrite
the canonical release anchor, so repeated rotations do not accumulate rounding.
Application-scoped ordered writes survive service disable, but force-stopping or
power loss before an asynchronous write becomes durable can lose that latest write.


## M2 commit (c) — additional regression/edge cases

- [ ] Rapid tap/release followed by drag: no retained press/long-press timeout.
- [ ] Hold just below/above long-press timeout, then release: no product action.
- [ ] Tap or long press at either rounded corner: no movement unless slop is crossed.
- [ ] Drag out and back to the start before release: treated as drag, not tap.
- [ ] Release near screen midpoint: edge selection is stable (exact tie → right).
- [ ] Multi-touch/cancel, then start a fresh drag: fresh gesture uses its own origin.
- [ ] Repeat rotations without dragging: return to original released edge/y.
- [ ] After changing display size/density or navigation mode, saved position remains
      visible with the same measured pill footprint, not an oversized hit region.
- [ ] Confirm no new sound/haptics, expansion, editing, content/rotation or Workshop.
- [ ] Observe drag responsiveness and idle CPU; record measurements rather than
      inferring smoothness or battery behavior from frame-coalescing source code.

For malformed files/coordinates, JVM tests cover invalid metadata, missing/wrongly
typed keys, extremes, schema versions and corrupt Preferences DataStore recovery.
Do not edit private app files on the phone or grant new permissions just to force
those cases. Real service/input behavior still requires the physical checks above.

### Founder M2 acceptance

- APK source commit / run / SHA-256:
- Drag/tap classification: pending
- Safe-area bounds / adjacent-key regression: pending
- Disable/re-enable / manual restart restoration: pending
- Orientation/display changes: pending
- Bugs/measurements:

M2 is **not device-accepted** until the founder records results. M3 remains blocked.
