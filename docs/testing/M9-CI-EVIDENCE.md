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
15-robolectric-12650502-i7 in separate isolated Gradle configurations (so version conflict resolution cannot
evict the API33 jar), copied to ignored
app/build/robolectric-sdks and read by an offline Robolectric resolver. Gradle's
existing action cache retains artifacts. CI permits at most three dependency-stage
attempts with backoff, not test retries. These are test SDKs only, not runtime/APK
or artifact dependencies. Normal product tests remain single-run/fail-closed.

Dialog fixture corrections: f6a39d6 attaches the island to a real View parent for
native long-click; fa669b2 drains the main looper for AlertDialog's posted callback.
These preserve native click behavior, not weaken assertions. e90b5ea separates SDK
configurations after47391522027 exposed Gradle's same-module version eviction;
staging now asserts both local jars exist before running any test.

## Final verified M9 Beta artifact

- **[Download mobius-inner-orbit-beta-apks](https://github.com/Sami-rixx/Mobius-Inner-Orbit/actions/runs/47392507777/artifacts/15870682313)**
- [Successful run47392507777](https://github.com/Sami-rixx/Mobius-Inner-Orbit/actions/runs/47392507777),
  job145249332569,3m1s; artifact15870682313,5,194,996-byte ZIP (GitHub API).
- Exact source **02df58df0d87a05384442b863ff3945ce77ad9c4**; later evidence-doc changes
  do not alter the APK's source identity. Final code28/name0.9.0-m9-beta.
- **351 JVM tests across32 suites;0 failures/errors/skips**. All previous M1–M8
  suites retained.20 Python policy tests passed locally and hosted policy step
  succeeded.20+ native PNGs exported; these have NOT been visually inspected locally
  and are NOT physical RS4 screenshots or TalkBack/performance measurements.
- Preferred **release/app-release.apk** SHA256 (from CI check annotation):
  `ed18a3a087bb01ad0a74fb7462a0cbf6282e12f67c4c4b304c30268047d41fa9`.
- Diagnostic app-debug.apk SHA256 (from CI check annotation):
  `8cac9d4fcdc9f0236f68f7fe76ee6b233d64448cacf6a91217eb2f5dca77f911`.
- Both pinned certificates verified before/after build. Both APK permission sets
  exactly overlay/FGS/notifications/boot, no INTERNET. Source/runtime dependency/
  known-tracker DEX privacy gates passed for BOTH variants. No runtime dependency added.
- Both include exact Source Serif4 OTF and full OFL. Release AAPT maps the font to
  **res/9J.otf**, debug retains res/font/source_serif_4_smtext.otf; exact byte equality
  is checked, not a debug-only ZIP filename. Run47391829098 stopped before publication
  on that old path assumption;02df58d fixes the checker without relaxing byte checks.
- Release manifest/badging verifies non-debuggable/non-testOnly, backup and cleartext
  disabled. Release remains same founder-managed DEVELOPMENT signer/unminified
  shared sources, for trusted direct-beta distribution, NOT a new Play identity.
- Lint step completed but remains nonblocking; artifact includes reports, not a
  claim of zero findings. Node20→24/setup-java-v4 deprecation warnings nonblocking.
- Sandbox has no JDK/SDK/device and external Actions log/artifact-storage redirects
  are inaccessible here. Hashes above are hosted evidence, not locally recomputed
  APK hashes. No local PNG visual review, physical install/TalkBack, ghost-window
  stress, real power-loss, CPU/memory/battery/FPS or Beta acceptance is claimed.

### Source sequence

(a) **ebd8dbb**, corrected native fixture f6a39d6; (b) **6c43d3c**;
(c) **b933622**, polished/validated b47a4c5/2b3e5d3/fa669b2;
cached/offline test SDK staging0c719c0/e90b5ea; final artifact validation **02df58d**.
Founder note remains byte-identical SHA256
`ea000380b9f1a2413056694da5df5fcd6f5fec26cd7010d5d6787099a7020149`;
architecture retains baseline text with authorized M9 status/implementation addendum.
Final RS4 gates: M9-device-checklist.md. Exact APK generation: RELEASE.md.
