# M8 bundled font and test photograph provenance

## Source Serif 4 SmText Regular

Unmodified Adobe Source Serif 4 small-text optical cut; chosen for small13sp reading,
not a guarantee of RS4 legibility before physical review. Used for island preview
and expanded affirmation; labels/controls retain system sans for compact clarity.

- Repository: https://github.com/adobe-fonts/source-serif
- Pinned release-branch commit: `80d3f8894c09c937bebfa9011247d2e1c79fd6f4`.
- Upstream: `OTF/SourceSerif4SmText-Regular.otf`,245204 bytes.
- Resource: `app/src/main/res/font/source_serif_4_smtext.otf` (binary unmodified).
- SHA256: `760327b0f9ef55310f11ed5c955693f4841f9b859407e98570d3654422a34d70`.
- SIL Open Font License1.1, copyright2014–2023 Adobe, reserved name Source;
  complete unmodified license packaged at `assets/licenses/source-serif-OFL.txt`.
- License SHA256: `c21d7293d87b6d7ab1d0229a2f55b77f33a7613a6a4e66f6693d68d7d8d09464`.
- Loaded once via Android font resources (minSdk26); no downloadable-font provider,
  runtime network or custom font engine. System serif fallback only if resource load
  fails, with a log; resource/hash/actual font-loading tests catch packaging failures.
  Android fallback handles glyphs outside the font; no universal script coverage claim.

## Photographic test underlay (not in APK)

- Matplotlib sample photograph `lib/matplotlib/mpl-data/sample_data/grace_hopper.jpg`.
- Repository: https://github.com/matplotlib/matplotlib
- v3.10.0 commit: `8d64f03a1f501ba0019279bf2f8db3930d1fe33f`.
- Unmodified file61306 bytes, SHA256:
  `a8ca6d734765703b09728ab47fe59f473d93ae3967fc24c7c0288c3c7adb7130`.
- Test resource only: `app/src/test/resources/visual/grace_hopper.jpg`.
- Complete upstream Matplotlib license retained beside it as LICENSE-matplotlib.txt,
  including copyright notices (2012– Matplotlib Development Team,2002–2011 John Hunter).
- Only use here: scaled/cropped underlay for native Canvas contrast/visual regression
  artifacts; no person depicted is associated with or endorses this application.
- These off-device renders are not RS4 screenshots or captures of another app.
