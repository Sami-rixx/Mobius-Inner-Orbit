# M7 RS4 testing — pending

Final build: **0.7.0-m7 / code22**, source `d726119`.
[APK download](https://github.com/Sami-rixx/Mobius-Inner-Orbit/actions/runs/47296744539/artifacts/15822856621)
· [CI evidence/checksum](M7-CI-EVIDENCE.md). All310 JVM tests passed, not physical results.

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

## Sticky/boot recovery and cleanup (c)
- [ ] After upgrading M6, explicitly Enable once: legacy M6 did not persist enabled
      intent. Disable must save OFF, stop timer/window and prevent reboot restoration.
- [ ] Enable and change content/settings/position. Verify non-force-stop process
      death/system kill (record method and old/new PID). Android may recreate via
      START_STICKY; restored island must be single, collapsed, correctly styled and
      positioned, with a fresh interval. No immediate catch-up/burst of rotations.
- [ ] Reboot while enabled with overlay grant: after normal unlocked boot, recovery
      attempts Android's BOOT_COMPLETED foreground-start exemption on RS4/Android13.
      Verify saved thought/position/filter/style. M7 does not guarantee OEM survival.
- [ ] Reboot while explicitly disabled: no island/service restoration. Force stop
      via Android settings: no promised restart/boot bypass; open app and Enable.
- [ ] Revoke overlay grant while enabled; service stops safely. Reboot must not
      attach without permission. Workshop shows guidance; restore permission and
      explicitly Enable. Notification denial must still allow FGS where Android permits.
- [ ] Under OEM/background-restricted settings, blocked recovery does not crash or
      loop. Workshop explains explicit Enable/battery restrictions. On API35+ this
      prototype conservatively defers boot startup pending modern FGS-type review.
- [ ] Repeated Enable/Disable, notification Disable, screen off/on, rotation, activity
      recreation and settings edits: one overlay, one timer, no stale callbacks or
      duplicate receiver registration. Disable and service teardown cancel jobs and
      unregister dynamic screen/power/permission observers. App-scoped settled
      position and explicit intent saves finish independently of Activity destruction.
- [ ] Expanded navigation controls stay readable/functional at min/default/max
      size/font; no changed window footprint, frame-redraw loop or invisible hit padding.
      Preserve drag/slop/swipe/Workshop entry, adjacent-key pass-through and all M1–M6
      content/settings/permission/reset regressions, including offline/restart CRUD.

Record run/source/APK SHA, firmware, navigation/font/display scale, interval and
actual event timestamps. Coroutine delays are not exact alarms: Android may deliver
late under load/suspension. An atomic save already in flight at a pause edge cannot
be rolled back; report any visible thought change during a paused state. CPU/battery,
actual WindowManager, boot delivery and installer are physical gates, not JVM claims.
