# Changelog

## 1.8.1-dh3.4.1-backport.8-alpha — candidate

- Allow DH 3.4 patch releases without a new Oculus build for each update.
  Keep DH 3.3.3 available and exclude DH 3.5.
- Check the official DH 3.4.1 JAR against the existing 3.4 renderer hooks
  and verify Forge's dependency range against all three locked JARs.

## 1.8.1-dh3.4.0-backport.7-alpha — candidate

- Accept DH 3.4.0 alongside DH 3.3.3, fixing Forge's dependency rejection after
  updating the Vault Hunters Remastered instance.
- Select a separate render-pass mixin for DH 3.4's public `DhApiRenderParam`
  argument. DH 3.3.3 retains its internal `RenderParams` handler. Removing the
  version restriction alone would leave the old mixin targeting a missing type.
- Lock the official DH 3.4.0 test dependency by checksum. Check mixin signatures
  and framebuffer-clear call sites in both supported DH JARs, and validate every
  dependency fixture instead of silently overwriting duplicate mod IDs.
- Unsupported future DH versions remain excluded pending compatibility checks.

## 1.8.1-dh3.3.3-backport.6-alpha — 2026-10-26

- Isolate the vanilla block-selection outline from global shader-color state
  left by earlier batched render layers. Save the incoming color, use neutral
  modulation for the shader outline draw, and restore the saved color afterward.
- Fix Complementary Unbound's rainbow outline appearing only in third person
  in the tested Vault Hunters pack. Botania's Astrolabe layer left global alpha
  at 0.4; multiplying it by the outline's own 0.4 alpha produced 0.16 and failed
  the shader's outline recognition. No shader-pack edit is required.
- Validated first/third person, empty hand and a held book, and the main
  instance's ACT settings with Unbound r5.9.3, Euphoria 1.10.5 and DH 3.3.3.
  See docs/TESTING.md for scope and remaining acceptance work.

## 1.8.1-dh3.3.3-backport.5-alpha — 2026-10-25

- Correct terrain light coordinates to match Embeddium 0.3.18's 1.18.2 vertex
  binding. The newer donor renderer declared an integer shader attribute while
  this target supplies float-converted unsigned shorts. This mismatch corrupted
  block-light values and was exposed by the nighttime Euphoria lighting test.
- Keep core-profile `vaUV2` semantics through an explicit integer conversion
  after reading the float attribute. Add a regression check for both paths.
- Forward the resolved shader feature macros into GLSL preprocessing. A stale
  snapshot omitted `IRIS_FEATURE_CUSTOM_IMAGES`, stripping ACT's sampler and
  color declarations and causing `shadowcomp.csh` compilation to fail.
- Tested Euphoria screen-space colored lighting, ACT at four chunks and their
  combined mode with Complementary Unbound r5.9.3, Euphoria 1.10.5 and DH 3.3.3
  in the copied Vault Hunters instance. Colored illumination, distant terrain
  and normal save/shutdown passed. Larger ACT grids and modded lights remain
  unverified; ACT does not trace lighting across the full DH view distance.

## 1.8.1-dh3.3.3-backport.4-alpha — 2026-10-25

- Fix shader-properties preprocessing that erased identifiers inside `defined`,
  `ifdef` and `ifndef` before conditional evaluation. With Complementary Unbound
  r5.9.3 + Euphoria 1.10.5 this leaked inactive Photonics configuration, threw
  `NumberFormatException: PHOTONICS_RENDER_SCALE` and prevented shader settings.
- Evaluate conditional branches before expanding environment constants, matching
  whole identifiers so names such as BIOME_FOREST_HILLS are not partially replaced.
- Add regression checks for empty defines, nested inactive branches and constants.
- Tested settings edits, apply/reload, in-world Euphoria + DH rendering and normal
  save/shutdown in the copied Vault Hunters instance. Advanced optional shader
  features, Vault gameplay and multiplayer remain unverified.

## 1.8.1-dh3.3.3-backport.3-alpha — 2026-10-25

- Fix startup rejection of the intended Embeddium build: Forge compares its full
  version `0.3.18+mc1.18.2`, which did not match alpha 2's exact `[0.3.18]` pin.
- Validate dependency ranges from the actual remapped release JAR against the
  downloaded mods' metadata using Maven's version-range implementation in CI.
- Retain the narrow tested-version requirement; no renderer changes.

## 1.8.1-dh3.3.3-backport.2-alpha — 2026-10-25

- Public alpha packaging of the locally tested Forge 1.18.2 / DH 3.3.3 bridge.
- Complete source/build scripts, pinned build inputs, projection checks and CI.
- Corrected combined-distribution license labeling and embedded third-party notices.
- Added repository links, explicit dependency metadata, issue forms and testing guide.
- No intended rendering behavior changes from the private backport.1 prototype.

The private prototype passed a local Complementary Reimagined r5.3 test. The
packaged alpha still requires tester acceptance; see docs/TESTING.md.
