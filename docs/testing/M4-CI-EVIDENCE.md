# Stable signing and M4 CI evidence

## Prerequisite and incremental commits

| Stage | Commit | Run | Recorded result |
|---|---|---|---|
| Signing foundation | `781cbff` | [47275660573](https://github.com/Sami-rixx/Mobius-Inner-Orbit/actions/runs/47275660573) | Workflow validation failed before any job (runner context placement) |
| Signing workflow correction | `f829a8d` | [47275721592](https://github.com/Sami-rixx/Mobius-Inner-Orbit/actions/runs/47275721592) | Success, certificate pin checked twice, 112 tests, stable APK published |
| M4(a) models/JSON/atomic storage | `8f386d1` | [47276205840](https://github.com/Sami-rixx/Mobius-Inner-Orbit/actions/runs/47276205840) | Success, 132 tests, stable APK published |
| M4(b) seed/settings | `ec24101` | [47276673256](https://github.com/Sami-rixx/Mobius-Inner-Orbit/actions/runs/47276673256) | Success, 146 tests, stable APK published |
| M4(c) navigation/favourites/island | Commit introducing this file | Latest successful run for this branch | Requires all 14 JVM suites, >=172 tests, no failures/errors/skips |

All pushes separate. Signing passed and artifact published before M4 code began.
Stage (a)/(b) still show M3 static display; use final stage (c) for Chakra-island tests.

Verified public development certificate SHA-256 (not a secret/keystore checksum):

```text
1a261bc5a6f730a8aa5fda96f2970ce67658383415c83e426cec7cbff1f23da6
```

Signing foundation APK SHA-256:
`4e3e705165473181056c709fb76cacdcb900d5e96db5797b298b93de2536798e`.
Final APK source/run/checksum are emitted by its workflow; do not substitute this
older APK checksum or GitHub's ZIP artifact digest.

## Contract retained and extended

Ubuntu 24.04 / Temurin JDK 17 (observed 17.0.21.1) / Gradle 8.9 / AGP 8.7.2 /
Kotlin 2.1.20 / build-tools 35.0.0 / compile-target-min SDK 35-33-26. Wrapper JAR
tracked and verified; no fallback toolchain needed. org.json JVM implementation
added test-only; no new runtime dependencies for M4.

Four founder signing secrets and one public fingerprint variable are required.
Restore to RUNNER_TEMP with 0600 mode; verify exported public DER before Gradle.
Require private signing env in Gradle; verify APK signature and exactly one matching
certificate before upload. Missing input/mismatch is fatal, no ephemeral fallback.
No PR signing trigger. Configuration cache disabled; key not in checkout/artifacts.
Temporary key/certificate cleanup always runs. Synthetic policy tests check missing
inputs, invalid base64, file permissions and matching/mismatched/multiple certs;
they do not use real credentials. Real key validation happens in the signing job.

test -s, ZIP integrity, classes.dex, package/signature/permission checks retained.
APK must have exactly SYSTEM_ALERT_WINDOW, FOREGROUND_SERVICE, POST_NOTIFICATIONS;
no INTERNET/usage/accessibility permission. Lint non-blocking/abortOnError=false,
not a zero-findings claim. actions/upload-artifact@v4; artifact
`mobius-inner-orbit-debug-apk`, requested 30-day retention. Includes APK checksum,
source/toolchain/certificate evidence, assembly metrics, permission/signature reports
and JUnit test XML/summary; no private signing material or phone content.

Successful runs prove Actions execution/upload for those runs; founder must still
inspect administrative allowlist/retention policy in Settings → Actions. Existing
Node/action-version deprecation warnings have been non-blocking.

## Final test inventory

112 retained M1–M3 JVM tests plus 60 M4 tests:
13 model/codec integrity; 7 real-file atomic/recovery; 9 seed/upgrade/dedup;
5 real-file DataStore settings; 14 deterministic navigation; 12 repository
cursor/favourite/persistence/concurrency/failure tests. Five additional Python
signing-policy tests use only synthetic fixtures.

What this does NOT prove: actual itel installation/in-place upgrade/data retention,
Android filesystem power-loss behavior, native UI/animation/text fit, input bounds,
service/OEM survival, CPU/battery acceptance. No M4 agent device test performed.
Founder M1–M3 acceptance is recorded separately, not relabelled as M4 acceptance.
See M4-device-checklist.md. M5+ functionality remains absent.
