# 0007 — M6 appearance and behaviour settings

Status: implemented for physical RS4 verification, not yet device accepted.
M5 Workshop/editor/live content is founder-accepted. Founder reported M4→M5 package
installer looping and used a clean install. Root cause is unknown: M4 code13 and M5
code16 were already sequential, so we do not claim versioning caused/fixes that loop.
M6 increments 17(shell)→18(appearance)→19(final), name 0.6.0-m6. Package ID/signing
pin stay unchanged. CI checks packaged/source version equality and code>16. Only
physical M5→M6 update testing can establish installer/data-retention acceptance.

## Settings ownership

Reuse the singleton Preferences DataStore backing SettingsRepository, adding typed
appearance/behaviour groups to ContentSettings. No JSON/domain-field migration,
new runtime dependency or permission. Per-field atomic edits avoid lost updates
between content, appearance and behaviour. Invalid types use defaults; finite values
are clamped. NaN/infinities use default1.0. UI reports write failures, not success.

Bounds: opacity .20–1.0 (background only), size .85–1.25, font .85–1.20. Defaults1.0
preserve baseline. Actual measured width/height scale and clamp to safe bounds,
never a fullscreen touch surface. Text uses bounded requested10–20 density pixels
per base scale; collapsed fit may reduce to8–20 density pixels for authored preview
width/height. This also limits extreme system-font scaling; physical typography
checks remain mandatory. No ellipsis/derived preview introduced. Expanded content
keeps the compact existing card, scaled with the island and safe-area constrained.
Appearance changes defer during gesture/270ms transition, then apply latest values.
Sliders keep their Views while DataStore emits; cancellable per-field writes plus
unconditional final-release write avoid an earlier busy event dropping the final
thumb value. Writes occur only on user events, not background refresh timers.

## Behaviour

Haptics default OFF to preserve quiet baseline, ON uses View.performHapticFeedback
with no bypass flags/permission; Android system preferences/hardware determine
actual feedback. No MOVE vibration. Hide in Landscape observes configuration and
settings, collapses before hiding, and makes the bounded window INVISIBLE plus
FLAG_NOT_TOUCHABLE. Unhide removes that flag; no screen/app inspection. Position
and current content remain intact. Battery Conscious Mode and automatic rotation
(default OFF) are stored/UI only, clearly labelled; no timer, scheduler, thought
rotation, boot logic or additional M7 lifecycle hardening is included.

## Position reset

DataStore increments a reset revision on explicit button press. The running service
observes it, cancels drag/animation, clears anchor, rebuilds safe default top-right,
then queues the collapsed settled position save with that revision. Position storage
retains its version1 schema with an optional revision key (legacy defaults0).
Loading rejects stale/nonmatching revisions. Therefore reset while disabled also
works, without launching a service or racing a clear against queued drag writes.
Subsequent drags save the current revision, preventing reset replay on every enable.
Application-scoped serialized position saves outlive disable, as before. These are
separate durable files, not a cross-file transaction: if a position save fails, old
revision is ignored on next load, yielding safe default. Reset counter refuses
negative/overflow revisions. No user content/appearance is erased.

## Permissions and evidence

Settings includes real Android overlay/notification state, refreshed on resume,
with explicit system settings/recovery buttons and app-details fallback. Fixing a
permission does not implicitly enable the service. Existing denied-notification
Continue/Cancel and foreground-service/system-indicator explanation remain intact.
No new VIBRATE/INTERNET/etc permission. Stable-key fail-closed signing, upload v4,
wrapper/toolchain, APK ZIP/classes.dex/signature/exact-permission checks retained.
Focused JVM/real-file tests are not native window/input/installer/OEM tests. Record
physical M6 results separately using the checklist; no performance claim.
