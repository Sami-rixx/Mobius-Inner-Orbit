# M9 Beta readiness — hosted evidence

M1–M8 founder-accepted. M9 physical Beta acceptance pending; use M9-device-checklist.md.
Permission decision: founder chose **four**, preserving accepted boot recovery.
No new functional features/runtime dependencies; release is direct-distribution beta,
NOT Play certification or a new production signer.

## Incremental source and runs

| Increment | Commit | Evidence |
|---|---|---|
| (a) Workshop brand/accessibility | ebd8dbb | Initial render tests found unattached native long-click fixture issue; corrected f6a39d6 |
| (b) bounded JSON/command stress/privacy | 6c43d3c | [47388910323](https://github.com/Sami-rixx/Mobius-Inner-Orbit/actions/runs/47388910323):349 JVM tests passed; privacy rejected unreviewed Okio transitive group, no published artifact |
| (c) release/config/docs | b933622 | First run had transient Maven native-SDK fetch failure; subsequent b47a4c5 run [47389763160](https://github.com/Sami-rixx/Mobius-Inner-Orbit/actions/runs/47389763160) passed350 tests and assembled both variants; privacy still correctly rejected Okio pending review |

Code26→27→28; final0.9.0-m9-beta, package unchanged and greater than M8 code25.
Required351+ JVM tests including all previous suites plus native Workshop scenes/
labels/targets/editor retention/island accessibility, fault-injected storage/100
concurrent mutations/oversize/malformed/future-schema and rapid command/failure tests.
Python policy gates include signing/version/privacy/release synthetic failures.
Unit tests use Robolectric API33/native Canvas, NOT RS4 TalkBack or OEM windows.
Privacy: exact four permissions in SOURCE AND EACH PACKAGED APK, no INTERNET;
first-party forbidden API scan, resolved runtime dependency inventory/allowlisted
groups, known tracker namespace bytecode scan, no keys in APK. Scope/limits are in
privacy-audit.txt. Existing runtime source/dependencies reviewed: no analytics or
tracking implementation found. Static scans cannot prove absence of every possible
custom/obfuscated implementation. Font/OFL verified exact in both APKs.
Release policy checks badging/manifest tree: no debugger/testOnly, backup and
cleartext disabled. Same pinned founder development identity; release is unminified
shared source, debug tests do not substitute for release physical smoke/upgrade.

Artifact mobius-inner-orbit-beta-apks contains preferred release/app-release.apk,
debug app-debug.apk, separate SHA256SUMS/signature/badging/permissions/dependency/
privacy reports, release manifest-tree/policy, JUnit/Python tests, lint reports,
20+ off-device PNGs (17 island +3 Workshop) with full font/photo notices and README.
Requested30-day retention, repository policy may override. Build toolchain
JDK17/Gradle8.9/AGP8.7.2/Kotlin2.1.20/SDK35-33-26/buildTools35 unchanged.
Stable certificate SHA256:
`1a261bc5a6f730a8aa5fda96f2970ce67658383415c83e426cec7cbff1f23da6`.
Secrets never read into chat/repo/artifacts. Required identity restored to runner temp,
public pin before Gradle and on both APKs, no fresh-key fallback, always-cleanup.
Lint remains nonblocking (not a clean-lint claim). No local JDK/SDK or RS4 execution.
No actual screenshots/FPS/CPU/battery/power-loss acceptance inferred from CI renders.
Founder acceptance checklist and exact generation steps: M9-device-checklist.md,
RELEASE.md. Original founder note retained; architecture baseline with M9 addendum.

## Reviewed transitive storage library

Hosted runtime inventory exposed com.squareup.okio via existing AndroidX DataStore,
not a new M9 runtime dependency. Reviewed AndroidX OkioStorage source uses FileSystem,
Path, buffer and private datastore storage; Okio is an I/O library, not OkHttp or an
analytics SDK. The runtime gate now explicitly permits ONLY okio/okio-jvm artifacts
within that group; synthetic tests still reject other Square/network/tracker SDKs.
This is not a claim that every optional API inside an I/O library is called or that
bytecode contains no generic socket support; first-party source has no networking
and Android's packaged INTERNET permission is absent in BOTH APKs.
Review references (upstream moving source, actual resolved versions in artifact):
https://github.com/androidx/androidx/blob/androidx-main/datastore/datastore-core-okio/src/commonMain/kotlin/androidx/datastore/core/okio/OkioStorage.kt
https://github.com/square/okio

## Test dependency reproducibility

Run47391084857 failed before product assertions on Maven HTTP429 for Robolectric's
Android15 instrumented jar (compile-SDK resources); no failure was waived. API33
and compile-resource API35 test jars are now pinned to13-robolectric-9030017-i7 and
15-robolectric-12650502-i7 in an isolated Gradle configuration, copied to ignored
app/build/robolectric-sdks and read by an offline Robolectric resolver. Gradle's
existing action cache retains artifacts. CI permits at most three dependency-stage
attempts with backoff, not test retries. These are test SDKs only, not runtime/APK
or artifact dependencies. Normal product tests remain single-run/fail-closed.
