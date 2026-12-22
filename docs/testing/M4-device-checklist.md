# M4 founder physical-device testing — NOT RUN

M1–M3 are accepted by founder RS4 reports. M3 installed, expanded/collapsed elegantly,
drag did not expand accidentally, dynamic bounds preserved outside pass-through,
and M1/M2 behavior remained intact. These are attributed reports, not agent tests.

Primary device: itel RS4, Android 13, Helio G99. Record source commit, Actions run,
APK SHA-256, firmware, font/display size, navigation mode and observations.

## Installation/signing boundary

- [ ] If still on ephemeral-key M3, uninstall once to adopt stable development key;
      record that this intentionally loses position/grants. Install final M4 APK.
- [ ] If on the stable signing-foundation APK, install final M4 as an UPDATE without
      uninstalling; verify Android accepts it and position/grants remain.
- [ ] Compare public certificate SHA-256 in artifact evidence; pin must match the
      signing-foundation and later builds. No key/password is part of an artifact.
- [ ] Do not clear app data or uninstall during persistence/update tests below.

## Initial seed and repository text (not M3 hardcoded text)

- [ ] Open app and enable using unchanged M1 permission/notification flow.
- [ ] Pill displays **I am grounded.**, not `I am becoming.`.
- [ ] Tap to expand: label **The Seven Chakras**; full text **I am grounded, and I
      meet this moment with steadiness.**; only the existing Collapse control.
- [ ] Full text fits/is legible inside the same compact card at default and chosen
      font/display settings. No ellipsis replacing the authored short preview.
- [ ] Airplane mode/offline launch works. No accounts, network prompts or downloads.
- [ ] Review provisional seven-reflection seed copy in SevenChakras.kt if desired;
      this is reflective starter content, not medical/therapeutic advice.

## Persistence/deduplication (same installation)

- [ ] Disable/re-enable repeatedly: same root content and collection remain.
- [ ] Close/reopen the app, then enable: seeded text remains.
- [ ] Force-stop, manually reopen and enable: same content remains; no automatic
      force-stop recovery promised.
- [ ] Reboot, manually open and enable: content survives, no auto-start expected.
- [ ] Repeat app launches and rotations: no duplicated content/collection symptoms.
- [ ] At a later stably signed APK update, install without uninstall and confirm
      content/position/settings remain (actual update acceptance is not inferred
      solely from a certificate comparison or JVM reopening test).

No new UI exposes next/previous/favourites or settings; their logic/persistence and
seven-row seed counts are tested on JVM. Do not claim all seven were browsed on
phone or favourites physically tested using controls that do not exist.
Optional, only if an existing trusted ADB route is already available: inspect local
debug app `files/content/affirmations.json` via run-as to check schemaVersion=1,
seedVersion=1, one collection and seven unique affirmation IDs after restarts. Do
not grant new privileges, root the phone or share the whole private file; it can
contain private notes in future milestones. No import/export/debug editing UI added.

## M1–M3 regression

- [ ] Chrome, WhatsApp, Termux: short content remains tiny, safe and readable.
- [ ] Drag/tap slop, snap, position persistence, rotation and keyboard focus intact.
- [ ] Tap expansion, Collapse control and downward swipe; long press inert.
- [ ] Adjacent floating-keyboard keys work outside the rectangular window in both
      sizes and after moving/collapsing. Under-window/corner keys may be intercepted.
- [ ] 270 ms transitions remain restrained; no new controls, themes or continuous
      redraws. Observe idle CPU/battery instead of assuming no regression.
- [ ] Expand near screen bottom/cutout, rotate/disable during transitions: no ghost
      windows, stale text, expanded-size saved position or accidental expansion.
- [ ] Permission deny/revoke/regrant and notification denial/Continue behave as M1.
- [ ] Disable from app and notification removes window/service/collector cleanly.

## Error/durability boundary

Atomic rename, interrupted-write fault injection, backup restore, quarantine,
future-schema refusal, dedup/upgrade/favourite preservation and I/O failures have
JVM tests. Actual Android filesystem durability after power loss is not certified.
Do not deliberately corrupt private phone files or force storage exhaustion just
to tick a box. If loading fails, record the user message and relevant redacted logs;
do not clear app data as a supposed repair. Quarantined originals remain private.

## Founder result

- M4 installed / source / run / checksum:
- Seed preview/full text and offline result:
- Restart and in-place-update result:
- M1–M3 regressions:
- Copy review / bugs / performance observations:

M4 physical acceptance is pending. Do not begin M5 without explicit approval.
