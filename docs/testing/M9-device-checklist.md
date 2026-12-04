# M9 Beta Readiness — physical acceptance pending

M1–M8 founder-accepted. M8 founder verified dimensional glass/highlights/shadows,
Source Serif4 at13sp, contrast at low opacity, smooth270ms and preserved M1–M7.
M9 is polish/testing/release readiness only. No new functional screens/features.
Founder chose to retain **four** permissions including boot recovery; not three.

## Verified build to install

[Download final Beta artifact](https://github.com/Sami-rixx/Mobius-Inner-Orbit/actions/runs/47392507777/artifacts/15870682313).
Preferred **release/app-release.apk**, code28/name0.9.0-m9-beta,
source02df58df0d87a05384442b863ff3945ce77ad9c4.
Release SHA256: `ed18a3a087bb01ad0a74fb7462a0cbf6282e12f67c4c4b304c30268047d41fa9`.
Same accepted public cert: `1a261bc5a6f730a8aa5fda96f2970ce67658383415c83e426cec7cbff1f23da6`.
[CI evidence](M9-CI-EVIDENCE.md) · [Release generation](RELEASE.md).
Hosted351 JVM +20 Python checks passed;20 off-device visual previews in artifact,
NOT device screenshots or a physical Beta acceptance result. Check all boxes below
on RS4 and report firmware/scales/source/observations; do not infer unreported results.

## Workshop / accessibility (a)
- [ ] Install M9 over M8 code25 without uninstall/data clear. Confirm retained
      collections, edited seeds, favourites, current thought, position and settings.
- [ ] Home, collections, favourites, editor, settings and confirmation dialogs feel
      consistently Deep Muse Blue with white/gold text, Source Serif4 headings,
      clean sans body, outlined controls and generous spacing; no grey debug buttons.
- [ ] Review white/gold contrast, disabled/focused/pressed controls, dropdowns,
      cursor/errors and keyboard; no clipped labels at RS4 font/display scales.
- [ ] TalkBack: swipe through headings, state/status feedback, collections, contextual
      row actions, labelled form fields, sliders (values), toggles and spinners.
      Double tap island to expand and accessible long-click to Workshop; expanded
      Previous/Next/Workshop/Collapse work without gestures. No duplicate speech.
- [ ] Workshop native controls >=48dp minimum height; expanded Previous/Next now48dp
      wide and48dp high at default safe area. Other actions >=48dp at normal bounds.
      **Known exception:** collapsed island stays34–36dp tall and narrow/small safe
      areas may constrain expanded targets. Never add an invisible enlarged window.
      Verify TalkBack activation; Workshop provides equivalent content/settings paths.
- [ ] Full create/edit/rename/delete/favourite/filter/selection round trip, discard
      dialog, preview validation and live changes; typing/focus not reset by updates.

## Data, lifecycle and privacy (b)
- [ ] Rapid Enable/Disable20 times, including while starting, rotating, expanded,
      dragging and returning from permission UI. Final Disable leaves no window or
      foreground notification; final Enable gives exactly one working island.
- [ ] Screen-off/on, rotation/landscape, process kill, permission revoke/regrant,
      denied notifications, Battery Saver, explicit Disable then reboot; no ghosts,
      duplicate windows or unintended restart. Force-stop never promised to recover.
- [ ] Saved JSON recovery checks in CI are reviewed; optional destructive corruption/
      disk-full tests only on a disposable test install/copy, never founder real data.
- [ ] Confirm Android permissions and CI packaged-manifest audit: exactly overlay,
      foreground service, notifications, RECEIVE_BOOT_COMPLETED; no INTERNET,
      analytics/tracking, capture, accessibility service, wake lock or app inspection.

## Release and measured readiness (c)
- [ ] Verify final source/version/APK SHA/certificate and both debug/release evidence.
      Install release APK over debug M9; data retained, debugger disabled, no key files.
- [ ] Repeat M1–M8 checklist over Chrome/WhatsApp/Termux/photo/video, light/dark,
      keyboard and orientation. Idle island has no animated reflection/redraw loop.
- [ ] Record RS4 OS/firmware/font/display/animation scales, CPU idle5min, memory,
      battery over fixed interval, drag/expand smoothness and overnight recovery.
      CI/off-device PNGs are not device TalkBack, FPS, power-loss or battery evidence.
- [ ] Privacy/release instructions read, known platform/OEM limits understood; founder
      explicitly accepts Beta. Do not label M9 accepted merely because CI is green.
