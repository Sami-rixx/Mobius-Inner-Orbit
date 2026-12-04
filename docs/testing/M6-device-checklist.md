# M6 RS4 acceptance — pending

M5 was accepted by founder: Workshop/editor/live updates work flawlessly. However,
M4 → M5 in-place installation looped; founder clean-installed M5. M5 functionality
is accepted, **M4 → M5 update/data retention is not**. Cause remains unverified.

Final APK: versionCode **19**, versionName **0.6.0-m6**, source `d5596c0`.
[Download](https://github.com/Sami-rixx/Mobius-Inner-Orbit/actions/runs/47288975588/artifacts/15818856289)
· [CI evidence/checksum](M6-CI-EVIDENCE.md). All259 JVM tests passed; not device results.

M6 only: native Settings, permissions, appearance, behaviour, reset. No M7 timers,
rotation execution or lifecycle hardening. Record source/run/SHA/firmware/font scale.

## Update and permissions (a)
- [ ] Install final M6 over clean-installed stable-key M5 (versionCode16), WITHOUT
      uninstall or clearing data. Version code must be >16; name 0.6.0-m6.
      Check retained content/favourites/grants/position. If installer loops again,
      stop and record package-installer error/log/time; don't call update accepted.
- [ ] Workshop → Settings; Back returns Home; rotation/process-saved route restores.
- [ ] Permission Status accurately shows Overlay and Notifications on entry/resume.
      Open each system settings button, revoke/regrant and return: status refreshed.
      Permission fix buttons must not silently start the island.
- [ ] Overlay denial/revocation safe; regrant then explicitly enable. Notification
      denial still permits FGS with existing Continue/Cancel and system-indicator copy.

## Live appearance (b)
- [ ] Opacity slider (20–100%) changes only island background, not text; expanded
      controls match. Defaults reproduce M5. Test white/black/colour backgrounds.
- [ ] Size (85–125%) changes actual width/height, not invisible touch padding. Move
      near all safe edges, resize collapsed/expanded and rotate; bounds stay safe.
- [ ] Font (85–120%) applies live with finite pixel-fit limits, no giant/zero text.
      Test shortest/longest authored previews and RS4 accessibility font/display scales.
- [ ] Rapid slider changes and final release persist the final value, no thumb reset
      during drag. No Disable/Enable/app restart required. Restart/offline retains values.
- [ ] Adjust during island expansion/drag: apply after gesture/270ms transition,
      with no jump during the active gesture and no invalid window size/crash.

## Behaviour and position reset (c)
- [ ] Haptics defaults OFF. Turn ON; tap to expand, Collapse, Workshop/long press:
      subtle system-respecting feedback. Turn OFF: no island haptic feedback. System
      haptics OFF should remain respected. No vibration-per-MOVE or looping vibration.
- [ ] Battery Conscious Mode persists across reopen/restart; label says preference
      only, no new runtime optimization claim. Automatic rotation toggle also saves
      only: ON must NOT start timers/change the thought in M6 (M7 deferred).
- [ ] Hide in Landscape ON: rotate -> island invisible AND no hidden touch blocker.
      Return portrait -> same content/appearance, safely clamped/collapsed. Turn OFF
      while in landscape -> island immediately visible. Service stays controllable.
- [ ] Drag to bottom-left; reset while enabled -> immediate default safe top-right,
      collapsed. Appearance/content/favourites unchanged. Restart -> top-right retained.
- [ ] Disable, request reset, enable -> top-right (old saved drag must not return).
      Drag again -> restart retains NEW drag; reset is not replayed at every enable.
- [ ] Reset while hidden in landscape; return portrait -> top-right, not old location.
      Reset during/after expansion or drag cancels safely; no stale snap/save afterward.
- [ ] Rapid settings/reset input handles errors without crash or false success. If a
      settings write fails, report error and keep last durable value; retry safely.
- [ ] M1–M5 regressions: editor/drafts/CRUD/favourites/live content, seeded edit/delete
      persistence, Workshop entry points, slop/snap/saved position/rotation, 270ms
      expansion/collapse, outside-touch/adjacent keyboard-key pass-through, notification
      controls and Android13 denial Continue/Cancel. Test at min/default/max settings.

No agent device or battery/performance result is implied by CI. Do not accept M6
until the physical gates pass. Never uninstall as a routine workaround for update testing.
