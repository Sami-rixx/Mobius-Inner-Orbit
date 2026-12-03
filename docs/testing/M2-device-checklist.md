# M2 physical-device checklist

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

Commit (a) has no disk persistence: disable/re-enable uses the default position.
Persistence/restoration acceptance must be added with commit (b), not inferred
from a passing drag build. M3+ gestures/content/features remain absent.
