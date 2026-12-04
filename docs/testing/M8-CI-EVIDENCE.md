# M8 visual refinement — CI evidence

M1–M8 now founder-accepted. M8 founder confirmed dimensional glass/highlights/
shadows, Source Serif4 at13sp, low-opacity reading contrast, smooth270ms transitions
and intact M1–M7. Historical CI/agent limitations below remain accurate; M9 now
proceeds under separate authorization and evidence.

| Increment | Commit | CI run | Result |
|---|---|---|---|
| (a) layered Canvas glass | `983e450` | [47324274569](https://github.com/Sami-rixx/Mobius-Inner-Orbit/actions/runs/47324274569) | Success;316 JVM tests; code23 |
| (b) font/contrast/native renders | `62235aa` | [47324629090](https://github.com/Sami-rixx/Mobius-Inner-Orbit/actions/runs/47324629090) | Failed test compilation (Robolectric getApplication generic API mismatch), no APK |
| Failure diagnostics | `daca008` | [47324945986](https://github.com/Sami-rixx/Mobius-Inner-Orbit/actions/runs/47324945986) | Reproduced same compile error; check annotations exposed exact cause |
| Native test API correction | `a478e26` | [47325265203](https://github.com/Sami-rixx/Mobius-Inner-Orbit/actions/runs/47325265203) | Success;321 JVM tests,12 native PNGs, font/license verified; code24 |
| (c) motion/final polish | `55906b1` | [47325651477](https://github.com/Sami-rixx/Mobius-Inner-Orbit/actions/runs/47325651477) | Success;330 JVM tests,17 native PNGs; code25 |
| Final artifact with bundled visual notices | `55ffc4386662bc0df544413717312758644fd32a` | [47325732658](https://github.com/Sami-rixx/Mobius-Inner-Orbit/actions/runs/47325732658) | Success,2m37s;330 JVM tests,29 suites,0 failures/errors/skips;10 Python tests |

Final M8 code25/name0.8.0-m8; packaged/source identity/version guard requires code>22.
No toolchain/runtime dependency/permission change. Test-only Robolectric4.14.1 adds
API33 native Canvas/resource/font rendering; existing suites retain M1–M7 coverage.
Required29 suites/>=330 JVM tests, zero failures/errors/skips, plus10 Python signing/
version tests. Glass compositing/contrast, exact packaged OTF/OFL, default13sp font
fit, static pixels, scale bounds, monotonic motion/fades/radius all have focused checks.
Artifact must contain17+ PNGs and explanatory README under visuals/;12 static views
and5 motion frames. They are off-device Robolectric renders, NOT RS4 screenshots,
approved goldens or actual frame-rate/CPU measurements. Test photo is not in APK.

JDK17/Gradle8.9/AGP8.7.2/Kotlin2.1.20/build-tools35.0.0/SDK35-33-26 unchanged.
Stable public development certificate SHA256:
`1a261bc5a6f730a8aa5fda96f2970ce67658383415c83e426cec7cbff1f23da6`.
Fail-closed signing restoration/pin before Gradle and finished APK; no fresh-key
fallback/key in Git/cache/APK/artifacts. Temporary material cleaned after every run.
Blocking checks: tests, APK nonempty/ZIP/classes.dex/signature/version/permissions,
exact OTF/license bytes and upload. Lint nonblocking, not zero-findings evidence.
Permissions remain overlay/FGS/notifications/boot only; no INTERNET/VIBRATE/capture.
Artifact mobius-inner-orbit-debug-apk, upload-artifact@v4, requested30-day retention;
source/toolchain/badging/signature/permissions/JUnit/visual/assembly evidence included.
Repository admin allowlist/retention remains founder check.

See M8-device-checklist.md for material depth, low-opacity reading layer, small-font
legibility on white/black/photo/video, actual smoothness and M1–M7 regressions. No
physical/performance claim. Original founder/approved architecture docs unchanged.

## Final verified download

- [Download artifact15837324491](https://github.com/Sami-rixx/Mobius-Inner-Orbit/actions/runs/47325732658/artifacts/15837324491),
  mobius-inner-orbit-debug-apk,3,199,263-byte archive as reported by GitHub API.
- Source `55ffc4386662bc0df544413717312758644fd32a`, job145016313029.
- `app-debug.apk` SHA256 (CI annotation, not independently rehashed locally):
  `a893f1d5e74611b8c5e76a6605b50c20ba6cfe130e8fb9f00c5470c773670c5f`.
- APK code25/name0.8.0-m8, exact overlay/FGS/notifications/boot permissions,
  font/full OFL bytes validated. Certificate matches pinned identity above.
- 17+ off-device PNGs/README and full font/fixture notices staged under visuals/.
  Agent cannot retrieve external Actions log/artifact-storage redirects in this
  sandbox, so no local APK hash, visual inspection of exported PNGs or RS4 run is
  claimed. Hosted tests/packaging/asset/permission assertions are the evidence.
- Nonblocking warnings: setup-java v4 and Node20→24 migration notices. No permission
  or runtime-dependency change was made to address unrelated toolchain warnings.
