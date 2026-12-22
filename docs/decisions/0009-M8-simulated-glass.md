# 0009 — M8 static glass, small-text typography and restrained motion

Status: implemented for founder RS4 visual verification, not physically accepted.
M7 founder acceptance includes installation, explicit recovery intent, Previous/Next,
screen-off/expanded pauses and successful BOOT_COMPLETED restoration. M9 deferred.

## Material

GlassMaterial owns cached Paint/Path/RectF and geometry-keyed linear/radial shaders.
Deep Muse Blue#0A2463 remains the base, with a modest lighter blue top/darker#071A4D
bottom, diffuse upper bloom, restrained bottom inner shadow, thin inset rim, soft
top lip and a fixed very-low-alpha specular oval. Every layer clips inside actual
surface bounds. No exterior halo/window padding, real blur, RenderEffect, bitmap
backdrop/capture, network, continuous animation or redraw scheduler. Shaders change
only for actual geometry changes, including the existing short bounds transition.
Settings/service/gestures/position/rotation/recovery ownership are unchanged.

Whole-surface opacity continues20–100%; text remains opaque at rest. White text over
an arbitrary bright background cannot be guaranteed with a fully20%-opaque backing.
Therefore a localized dark reading plane, inset2dp and rounded inside the surface,
adds only enough alpha to keep effective reading opacity at least80%. The perimeter
still exposes the selected translucency. This is an explicit readability tradeoff,
not a silent clamp of the entire material or a claim of true transparent glass.
A conservative compositing/luminance model checks >=4.5:1 white-ink contrast across
RGB cube samples and opacity range; native Canvas pixel tests cover white/black/
photo at20/50/80/100%. They exclude intentional nonreading rim pixels. Anti-aliasing,
OLED/display brightness, real photographs/video and outdoor conditions still need
RS4 review. Do not claim perfect device legibility solely from a contrast number.

## Typography and packaging

Unmodified bundled Source Serif4 SmText Regular (small-text optical cut), static OTF,
245204 bytes, SIL OFL1.1 with complete license in APK assets. Pinned source/checksums
and test photograph provenance are in docs/assets/FONTS-AND-VISUAL-FIXTURES.md.
Loaded once from Android resources, no downloadable-font provider or runtime font
library. Thought/expanded affirmation use serif; collection/actions stay native sans.
Default preview13sp retains M6 bounds/fit; use actual font ascent/descent for final
height fit and the same font for editor preview measurement. System fallback covers
missing glyphs; no universal script-coverage claim. Native controls use mixed case
and measured text, quiet inset surfaces and a bounded user-triggered native ripple.
No idle elevation/state animator. Artwork/palette/theme settings are not expanded.

## Transition

Keep270ms and actual-window-bound interpolation, never scale content within a large
invisible overlay. One ValueAnimator has a tested monotonic quintic smootherstep
curve: zero endpoint velocity, no overshoot/bounce/spring. Corner radius caps at
half actual dimensions, including tiny safe areas. Preview and card text have
nonoverlapping eased fade phases to avoid ghosting; motion reverses from actual
bounds and interruptions still use accepted cleanup. Skip identical reveal-state
invalidation; onDraw never posts an animation/frame. Dynamic rotation pause gates
continue to cover both expanding/collapsing states.

## Visual verification

Robolectric4.14.1 is test-only, added to render the actual Android View/Canvas,
resource font and material on API33 native graphics without a physical device in
the build agent. No runtime dependency added. All previous JVM suites remain; tests
also assert native pixel contrast, exact font load/default13sp fit, repeated static
pixel identity and bounds at size/font extremes. PNG evidence:12 static scenes
(white/black/photo × collapsed/expanded ×20/100% opacity) plus5 actual-bounds motion
frames at0/25/50/75/100% elapsed time. Saved under build/distribution/visuals and
uploaded with APK, not checked into Git. These are off-device previews, not RS4
screenshots, approved goldens or measured frame-rate/CPU tests. Native screenshot
rendering does not exercise WindowManager/SurfaceFlinger/OEM interaction or a real
display. Production font/license bytes are separately verified inside the APK;
test photograph/resources are excluded from APK.

Toolchain/signing pin/package/permissions remain unchanged, version23→24→25 for
M8 increments, final0.8.0-m8 above accepted M7 code22. Existing guarded signing and
APK checks remain blocking; lint nonblocking. No M9 beta-hardening work introduced.
