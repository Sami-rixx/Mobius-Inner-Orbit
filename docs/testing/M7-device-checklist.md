# M7 RS4 testing — pending

M6 settings/controls founder-accepted. Founder identified Play Protect interception
as the installer-loop cause; see PHONE-INSTALL.md for the limited temporary workaround
and immediate re-enable instruction. M7 only, no M8 visual refinement/M9 beta work.

## Rotation (a)
- [ ] Install final M7 OVER M6 (code19), retaining content/settings/position/grants.
      Manual defaults unless the M6 automatic-rotation preference was already ON;
      that migrates to Sequential. Verify Play Protect is re-enabled after installation.
- [ ] Manual mode: no automatic advance. Sequential: stable collection order/wrap.
      Shuffle: active collection/favourites only, no immediate repeat when >=2 rows.
      Empty/single matching pool: no crash, leak of unfiltered rows or unnecessary timer.
- [ ] Default25-minute interval accurate to normal Android scheduling tolerance;
      repeat with1-minute setting. Changing interval/mode/collection/filter/pool starts
      a full interval. Appearance-only changes do not postpone an existing deadline.
- [ ] Expanded Previous/Next select and wrap immediately, preserve the compact card
      and reset the interval. No accidental control click on drag/swipe/cancel.

## Pauses and Battery Conscious Mode (b)
- [ ] With1-minute interval, spend20 seconds collapsed, then screen OFF for2 minutes.
      No change off-screen. After wake, next advance after ~40 ACTIVE seconds, not
      immediately/two catch-up changes. No wake lock/alarm is installed.
- [ ] Repeat with expansion/transition, sustained press/drag and hidden landscape.
      No automatic advance in those states; remaining time resumes after all gates clear.
- [ ] Expanded Previous/Next after50 elapsed seconds: collapse and verify a full
      new60-second interval (not the old10-second remainder).
- [ ] Battery Conscious Mode ON + Android Battery Saver ON pauses remaining time.
      Exit Battery Saver -> resume remainder. With conscious mode OFF, saver alone
      does not intentionally pause (Android scheduling restrictions still apply).
- [ ] Combine screen-off + saver + expanded: clearing just one must not resume.
      Rapid toggles/rotations/input must not spawn duplicate timers or late callbacks.
- [ ] Record idle CPU/memory/battery over a repeatable interval; green JVM tests do
      not establish near-zero device CPU or OEM scheduling accuracy.
