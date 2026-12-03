# M3 founder physical-device checklist

Status: NOT RUN. M2 was accepted by the founder on the Android 13 itel RS4,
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

Detailed gesture arbitration/navigation/persistence checks will accompany commit (b).
M3 is not device accepted until the founder reports those final-APK results.
