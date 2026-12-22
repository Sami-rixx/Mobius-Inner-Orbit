# M0/M1 founder physical-device acceptance

Status: **NOT RUN**. No boxes below are pre-approved by compilation or JVM tests.
Primary device: itel RS4 / Android 13 / MediaTek Helio G99.

## Record for every session

- Date and duration:
- Device firmware/build, Android version and security patch:
- Git source commit / Actions run URL / APK SHA-256:
- Installation method, fresh install or update:
- Display density, font/display scaling, orientation, navigation mode:
- Overlay permission, app/channel notification settings, battery mode:
- Exact steps / expected result / observed result / relevant redacted logs:

Use [PHONE-INSTALL.md](PHONE-INSTALL.md) for artifact download and log access.
Artifact `SHA256SUMS` identifies the APK; the GitHub artifact digest identifies the
ZIP container and is NOT the APK checksum.

## M0 — device acceptance remains pending

- [ ] Download the intended M1 artifact through GitHub in phone Chrome.
- [ ] Extract and install app-debug.apk; record any Android security prompts.
- [ ] Confirm app opens; verify source commit/checksum from artifact evidence.
- [ ] Verify an actual log-access route on this firmware (bug report or paired ADB).
- [ ] Record CI build duration/assembly memory from artifact metrics. These are
      runner observations, not phone-build or app runtime measurements.
- [ ] If differently signed, uninstall/reinstall and confirm permissions reset.

## Permissions

- [ ] First Enable explains overlay access before opening system settings.
- [ ] Deny overlay access and return: no crash, no window, no running service.
- [ ] Grant overlay access and return: flow rechecks the actual setting.
- [ ] Notification explanation accurately distinguishes drawer visibility from
      permission to run the foreground service.
- [ ] Grant notification permission: silent low-importance notification appears.
- [ ] Deny notification permission, then Cancel: island stays off.
- [ ] Deny notification permission, then Continue: service/island can run; verify
      system foreground-service indicators and use app Disable to stop it.
- [ ] Revoke overlay permission while running: no crash; overlay is removed by
      app or OS, and reopening shows inactive/recovery state.
- [ ] Regrant permission and enable again without duplicate windows.
- [ ] Rotate/background/return during settings or runtime permission prompts:
      no unexpected enable, crash or duplicate windows. If a dialog is dismissed
      by recreation, retry explicitly using Enable.

## Tiny overlay and input — test separately in each application

For **Chrome, WhatsApp and Termux**, record pass/fail and screenshots without
private content:

- [ ] One static Deep Muse Blue pill reads `I am becoming.` near top-right.
- [ ] Status bar/cutout and system navigation remain unobstructed.
- [ ] Taps and scrolling immediately outside the pill's rectangular window work.
- [ ] Keyboard input/focus remains with the ordinary application.
- [ ] The pill has no visible settings icon, permanent controls or extra margins.
- [ ] Touching the pill does not expand, drag, open Workshop or trigger a hidden
      gesture; those milestones are intentionally absent.
- [ ] White, black, colorful, photographic and terminal backgrounds remain legible.
- [ ] Portrait/landscape and supported navigation modes remain safely bounded.
- [ ] Large system font/display scaling does not produce unacceptable clipping;
      record any issue rather than claiming typography acceptance from defaults.

Security-sensitive apps or system permission surfaces may deliberately hide/block
third-party overlays. Do not work around this with accessibility or screen access.
The acceptance requirement concerns ordinary app surfaces, not defeating security.

## Service and clean removal

- [ ] Repeated Enable produces exactly one island and one service notification.
- [ ] App Disable removes the island and foreground notification cleanly.
- [ ] Notification Disable does the same when notifications are allowed.
- [ ] Repeated enable/disable and fast sequences do not leave ghost windows.
- [ ] Closing/reopening the Activity reflects actual service state, not stale UI.
- [ ] Switching apps and screen off/on causes no crash or duplicate island.
- [ ] Removing the app from Recents: record actual firmware behavior, not a promise.
- [ ] Process termination/force-stop leaves no ghost window. Explicit reopen/enable
      restores the island; automatic restoration is not expected.
- [ ] Reboot does not auto-start the island (intentionally not implemented).
- [ ] Battery saver/background restrictions: record itel behavior and any service
      termination. Do not assert generic Transsion settings are verified.

## Initial runtime measurements — not yet collected

- [ ] Record process memory using a repeatable method and timestamp.
- [ ] Observe idle CPU over a defined interval with the island static.
- [ ] Record battery change over a fixed interval with brightness/workload noted.
- [ ] Record screen-off/on survival under normal and battery-saver conditions.

JVM geometry/runtime bookkeeping tests do not execute WindowManager, permission
screens, Service lifecycle, notification UI, input dispatch or OEM battery policy.
No drag/expansion performance tests are applicable to M1.

## Founder acceptance record

- M0 installed/log access verified: pending
- M1 ordinary-app overlay/input/removal verified: pending
- Blocking observations:
- Follow-up limited to M0/M1:

Do not proceed to M2 until the founder approves these actual device results.
