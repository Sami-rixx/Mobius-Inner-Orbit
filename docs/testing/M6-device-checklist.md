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
