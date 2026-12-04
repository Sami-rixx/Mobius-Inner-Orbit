# M6 RS4 acceptance — pending

M5 was accepted by founder: Workshop/editor/live updates work flawlessly. However,
M4 → M5 in-place installation looped; founder clean-installed M5. M5 functionality
is accepted, **M4 → M5 update/data retention is not**. Cause remains unverified.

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
