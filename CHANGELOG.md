# Changelog

Notable changes to Cascade, newest first. Versions follow [semver](https://semver.org): the public API is
stable across 1.x, and a breaking change would come with a 2.0.

## 1.0.0+26.4 - Unreleased

The Minecraft 26.4 port of the 1.0.0 release. The public API is unchanged.

### Changed

- Render passes open against 26.4's render pass layouts, which pipelines now compile per.
- On Fabric, effects draw after the main render pass, since 26.4 moved `END_MAIN` inside it.
- The particle atlas and the soft particle depth copy register through 26.4's texture providers.
- The bloom composite and blur chain use 26.4's fullscreen triangle vertex stage.

### Requirements

- Minecraft 26.4, Java 25, NeoForge or Fabric with Fabric API. Earlier lines continue as `1.0.0+26.3`,
  `1.0.0+26.2`, `1.0.0+26.1` and `1.0.0+1.21.1` on their own branches.

## 1.0.0+26.3 - 2026-10-20

The Minecraft 26.3 port of the 1.0.0 release. The public API is unchanged.

### Changed

- Rendering moved onto 26.3's split render api (`com.mojang.renderpearl`), where draws take the render pass they
  run in, samplers are declared as uniforms, and the output texture overrides are gone.
- Effects now draw once the level's main pass has closed, since the earlier level stages run inside a pass that
  cannot take uploads, depth copies, or passes of its own. The bloom capture draws straight into its own target.
- The core shaders follow 26.3's glsl rules: `#include`, explicit stage locations, and the clip-control depth
  range read from the engine's own macro.

### Fixed

- Hud particles no longer crash the client on Fabric when they are the first effect drawn.

### Requirements

- Minecraft 26.3, Java 25, NeoForge or Fabric with Fabric API. Earlier lines continue as `1.0.0+26.2`,
  `1.0.0+26.1` and `1.0.0+1.21.1` on their own branches.

## 1.0.0+26.2 - 2026-10-20

The Minecraft 26.2 port of the 1.0.0 release. The public API is unchanged.

### Changed

- Draws no longer go through a shared buffer source, which 26.2 removed: Cascade stages each frame's vertices
  per render type in its own buffer, uploads once, and draws every type from it. Item debris now groups by the
  render type of each quad like every other effect.
- Pipelines declare their uniforms and samplers through bind group layouts, and draw with the new primitive
  topology and vertex bindings. The GPU burst vertex format is declared on the new format builder.
- Depth follows 26.2's reversed range: depth-tested pipelines compare greater-or-equal, and the soft particle
  and signed-distance volume shaders read and write depth for both clip-control ranges.
- Render types no longer need rebuilding when the window resizes, since textures are looked up when a draw is
  prepared.

### Requirements

- Minecraft 26.2, Java 25, NeoForge or Fabric with Fabric API. The 26.1 and 1.21.1 lines continue as
  `1.0.0+26.1` and `1.0.0+1.21.1` on their own branches.

## 1.0.0+26.1 - 2026-07-08

The Minecraft 26.1 port of the 1.0.0 release. The public API is unchanged; every 1.0.0 feature renders on
26.1's rewritten GPU pipeline, verified against a side-by-side 1.21.1 build.

### Changed

- The render layer moved from the removed `RenderStateShard`/`ShaderInstance` composite API onto 26.1's
  `RenderPipeline`/`RenderSetup` model, shared by both loaders from the common module.
- The GPU burst backend no longer uses compute shaders: spawn state uploads once as a vertex buffer and the
  vertex shader re-integrates the forces each frame. The old OpenGL 4.3 requirement is gone; the backend now
  runs wherever Minecraft does.
- Bloom rides 26.1's post-effect format; soft particles, lit meshes, and the sprite alpha cutout ship as
  vendored core shader stages, since vanilla dropped or changed theirs.
- HUD particles draw through the retained GUI as batched blits.

### Requirements

- Minecraft 26.1, Java 25, NeoForge or Fabric with Fabric API. The 1.21.1 line continues as `1.0.0+1.21.1` on the
  `1.21.1` branch.

## 1.0.0 - 2026-07-04

First release. Cascade is a code-first visual effects and sequencing library for Minecraft 1.21.1, running on
both NeoForge and Fabric from one shared core. On its own it adds nothing to the game; other mods drive it.

### Particles

- Fluent emitters with configurable shape, count, lifetime, speed, and size/alpha/color curves, including
  multi-stop color gradients.
- Force and steering behaviors: gravity, drag, turbulence, curl noise, point attractors, vortices, and boids
  flocking. Emitters can also carry custom behaviors registered by other mods.
- Velocity modes: radial, inward, orbital, and directional cones.
- Block collision with bounce and friction, and sub-emitters that fire on a particle's death or first impact.
- Trails, camera-facing billboards with optional velocity stretch and world lighting, sprite animation, and
  soft particles that fade against scene geometry instead of clipping through it.
- Mesh particles drawn as tumbling cubes, shards, or real block and item models.
- Optional GPU compute backend for hundred-thousand particle bursts, off by default with a CPU fallback.

### Other effects

- Lightning-style beams, translucent energy domes, camera shake, a soft ground glow to fake cast light, and
  raymarched signed-distance volumes built from fused primitives.

### Authoring

- A fluent builder API rooted at `Vfx`, plus effect sequencing with delays and parallel branches.
- Effects can be authored as datapack JSON under `data/<namespace>/cascade/effects/`.
- Custom particle components register on both the wire and JSON through `Vfx.registerComponent`.

### Engine

- The simulation core is a plain-Java module with no Minecraft dependency, deterministic given a seed, and
  covered by unit tests and a JMH benchmark suite.
