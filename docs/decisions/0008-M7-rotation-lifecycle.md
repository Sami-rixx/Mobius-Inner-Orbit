# 0008 — M7 rotation and lifecycle hardening

Status: implemented for founder RS4 verification; M7 not yet device-accepted.
M6 Settings/opacity/size/font/haptics/reset founder-accepted. Founder identified
Play Protect interception as the installer loop; trusted-debug workaround and
immediate security-setting re-enable instructions are in PHONE-INSTALL.md.
No M8 visual refinement or M9 beta readiness work.

## Rotation and manual navigation

DataStore adds rotationMode (Manual/Sequential/Shuffle) and intervalMinutes1–1440,
default25. M6 automaticRotationEnabled remains the master switch: legacy ON maps
to Sequential, OFF to Manual. Mode selection atomically updates the master switch;
turning the switch back ON recalls saved Sequential/Shuffle. Invalid mode/type uses
safe Manual/Sequential defaults, interval clamps without overflow. No content JSON
schema/domain-field change. Settings use native Views and retain editor behaviour.

Selection is a pure filtered active-collection projection; Sequential wraps stable
order, Shuffle uniformly chooses a different current candidate when possible.
Empty/single candidate pools have no sleeping timer. Repository mutex + commit-
before-publish persists cursor atomically and protects favourites/seed overrides.
Expanded native Previous/Next keep the same card bounds and gesture arbitration,
reset the timer even while paused, and navigate durably. Text-fit measurement uses
a separate Paint so fitting controls does not mutate TextView paint then endlessly
request layout at smaller size settings. No visual-material/glass refinements.

RotationTimer is main-thread-confined, one coroutine delay using elapsedRealtime,
no ticks, alarms, wake locks or periodic screen/battery polling. Pause cancels the
sleep and retains remaining monotonic duration; resume continues it, with no catchup
burst. Mode/interval/eligible pool/collection/filter changes start a full interval;
appearance-only emissions preserve deadline. Manual navigation resets full interval.
After process recreation, restart a fresh interval rather than persist deadlines or
replay missed changes. Failed cursor save logs and retries at next full interval,
not in a tight loop. One test-only coroutines-test dependency provides virtual-clock
coverage; no runtime dependency added.

## Pause gates

Screen-off/on and power-save broadcasts update event-driven state initialized from
PowerManager. Any expanded/expanding/collapsing state, active press/drag, hidden
landscape or unavailable service pauses. Battery Conscious Mode additionally pauses
in Battery Saver. All gates must clear before resuming; disabling conscious mode
while in saver resumes remaining time. At expiry actual screen/power/permission
state is rechecked before attempting a save. No automatic haptics or expansion.
Already-in-flight atomic writes cannot be retroactively rolled back at a pause edge.
Real device scheduling is not exact-alarm precision and may run late under load.

## Explicit intent and recovery

islandEnabled defaults false on legacy installation and is persisted before explicit
start/stop through application-owned serialized commands. MainActivity destruction
does not cancel these writes. Notification Disable uses the same path. A sticky
null-intent restart enters foreground promptly, then checks durable intent/overlay
grant before loading/attaching. Repeat starts cannot duplicate attachment. System
service destruction cleans resources but does not erase enabled intent; explicit
Disable does. Storage-write failures are reported; no false durable-success claim.

Normal unlocked BOOT_COMPLETED uses a non-exported receiver and RECEIVE_BOOT_COMPLETED
(the only added permission). goAsync finishes within8 seconds with no retries.
Restore only prior enabled intent + overlay grant; background-restricted devices
receive persisted Workshop guidance rather than a forced start. On Android26–34
attempt the BOOT_COMPLETED FGS-start exemption and catch actual start restrictions.
On API35+ conservatively defer automatic boot startup pending modern FGS type/boot
policy review for this target33 prototype. No specialUse/distribution eligibility
claim. No runtime notification prompt/activity launch from boot. Notification denial
does not itself block FGS under Android13's accepted flow. Rejected start records
open-Workshop/Enable guidance. No retries, alarms, foreground-app inspection or
force-stop bypass. OEM/autostart/battery restrictions may delay or suppress delivery.
This is best-effort recovery, not a service-survival guarantee.

Timer/attachment/manual jobs, frames/animations, receiver/AppOps observation and
window are cleaned on stop/destroy. Ordered app-scoped position persistence remains
separate and retains M6 reset revisions. Newly enabled service restores content,
filter, style and position, always collapsed. Persisted recovery messages clear only
on successful attachment or explicit Disable. Corrupt/missing enabled intent fails
closed, not an accidental boot enable. No full-screen touch interceptor added.

## Verification limits

JVM tests: virtual25-minute delay/reset/remainder/cancel/recreation/error paths,
all pause gates, selection/filter/shuffle/wrap, actual-file cursor failure/reopen,
settings migration/reopen and recovery-policy decisions. These do not execute an
Android boot receiver, native control/window, OEM kill/installer or physical battery
measurement. Use M7-device-checklist.md for actual results. Stable signing, version
floor above M6 code19, APK content checks and exact permission allowlist retained.
