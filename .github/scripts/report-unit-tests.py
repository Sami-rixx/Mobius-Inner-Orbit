"""Record actual JUnit XML outcomes; never describe JVM tests as device tests."""
from pathlib import Path
import shutil
import xml.etree.ElementTree as ET

reports = sorted(Path("app/build/test-results/testDebugUnitTest").glob("TEST-*.xml"))
assert reports, "No JVM test reports found"
expected_suites = {
    "IslandGeometryTest", "IslandGestureTest", "OverlayRuntimeTest",
    "PositionRestorationTest", "DataStorePositionRepositoryTest",
    "IslandPresentationTest", "IslandTransitionGeometryTest", "IslandSurfaceGeometryTest",
    "ContentIntegrityTest", "AtomicContentFileTest", "SeedMergerTest", "DataStoreSettingsRepositoryTest",
    "ContentNavigationTest", "JsonAffirmationRepositoryTest",
    "IslandMotionTest", "GlassPaletteTest", "IslandVisualRenderTest",
    "BetaIntegrityTest", "OverlayCommandsTest", "RecoveryPolicyTest", "RotationRepositoryTest",
    "RotationSelectorTest", "RotationTimerTest", "RotationEnvironmentTest",
    "IslandAppearanceTest", "IslandSizingTest", "IslandBehaviourTest",
    "ContentCrudTest", "WorkshopVisualTest", "WorkshopRoutingTest", "WorkshopStoreTest", "IslandActionRoutingTest",
}
actual_suites = {ET.parse(report).getroot().get("name", "").rsplit(".", 1)[-1] for report in reports}
assert expected_suites <= actual_suites, f"Missing JVM suites: {expected_suites - actual_suites}"
totals = {key: 0 for key in ("tests", "failures", "errors", "skipped")}
output = Path("build/distribution/unit-tests")
output.mkdir(parents=True, exist_ok=True)
for report in reports:
    root = ET.parse(report).getroot()
    for key in totals:
        totals[key] += int(root.get(key, "0"))
    shutil.copy2(report, output / report.name)
assert totals["tests"] >= 350, f"Missing expected focused tests: {totals}"
assert totals["failures"] == totals["errors"] == totals["skipped"] == 0, totals
summary = "; ".join(f"{key}={value}" for key, value in totals.items())
Path("build/distribution/unit-tests.txt").write_text(summary + "\n", encoding="utf-8")
print(f"::notice title=JVM test results::{summary}; NOT physical-device acceptance")

visuals = Path("build/distribution/visuals")
assert len(list(visuals.glob("*.png"))) >= 20, "Missing M8 native Canvas visual/motion evidence"
assert (visuals / "README.txt").is_file(), "Visual evidence limitations missing"
# Render recipients also receive the upstream fixture/font notices, not only repo references.
shutil.copy2("app/src/test/resources/visual/LICENSE-matplotlib.txt", visuals / "LICENSE-matplotlib.txt")
shutil.copy2("app/src/main/assets/licenses/source-serif-OFL.txt", visuals / "FONT-OFL.txt")
print("::notice title=M8 visuals::20+ native Robolectric render PNGs exported; NOT RS4 screenshots")
