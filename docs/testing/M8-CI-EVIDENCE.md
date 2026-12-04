# M8 visual refinement — CI evidence

M1–M7 founder-accepted. M8 physical RS4 visual gates pending; M9 unimplemented.

| Increment | Commit | CI run | Result |
|---|---|---|---|
| (a) layered Canvas glass | `983e450` | [47324274569](https://github.com/Sami-rixx/Mobius-Inner-Orbit/actions/runs/47324274569) | Success;316 JVM tests; code23 |
| (b) font/contrast/native renders | `62235aa` | [47324629090](https://github.com/Sami-rixx/Mobius-Inner-Orbit/actions/runs/47324629090) | Failed test compilation (Robolectric getApplication generic API mismatch), no APK |
| Failure diagnostics | `daca008` | [47324945986](https://github.com/Sami-rixx/Mobius-Inner-Orbit/actions/runs/47324945986) | Reproduced same compile error; check annotations exposed exact cause |
| Native test API correction | `a478e26` | [47325265203](https://github.com/Sami-rixx/Mobius-Inner-Orbit/actions/runs/47325265203) | Success;321 JVM tests,12 native PNGs, font/license verified; code24 |
| (c) motion/final polish | Commit introducing this file | Recorded after final verification | Pending at commit time |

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
