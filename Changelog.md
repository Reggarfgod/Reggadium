ChangeLog 
# [NEW] [Version:1.4-beta]

Minecraft Version: 1.20.1, 1.21.1 ( NeoForge, Forge and Fabric )
Date: Dec 30, 2026

The Update will be live soon :- https://www.curseforge.com/minecraft/mc-mods/reggadium
checkout full changelogs with image on discord :- https://discord.gg/JBFNW3wdTm

## Fixed

- **Create Aeronautics Rope Coupling Frustum Culling**: Fixed an issue on 1.21.1 NeoForge where rope couplings (`RopeConnectorBlockEntity` and `RopeWinchBlockEntity`) disappeared when looking away from their origin connector, when moving beyond 48 blocks from the origin, or when a winch was stationary. Off-screen block entity renderers now respect `shouldRenderOffScreen()`, dynamic render bounding boxes are no longer frozen to the initial `BlockState` box, non-finite bounding boxes are preserved, `IBlockEntityRendererExtension` is recognized properly, and frustum checks use the current frame's `cullingFrustum` ([#2](https://github.com/Reggarfgod/Reggadium/issues/2)).

## Added / Improved

- **Optional Create Aeronautics Compatibility Metadata**: Added `aeronautics`, `simulated`, and `sable` as optional compile-only dependencies in `1.21.1/neoforge/build.gradle` and optional `AFTER`-ordered dependencies in `neoforge.mods.toml`.

------------------------------------------------------------------------------------------------------------
# [OLD] [Version:1.3-beta]

Minecraft Version: 1.20.1, 1.21.1 ( NeoForge, Forge and Fabric )
Date: Nov 2, 2026

The Update will be live soon :- https://www.curseforge.com/minecraft/mc-mods/reggadium
checkout full changelogs with image on discord :- https://discord.gg/JBFNW3wdTm

## Fixed

- **Create Contraption & Aeronautics Ship Culling**: Stopped culling block entities mounted on Create contraptions and Aeronautics/Valkyrien Skies ships ([#1](https://github.com/Reggarfgod/Reggadium/issues/1)).
- **Link & Filtering Distance Checks**: Bypassed Create's `LinkRenderer` and `FilteringRenderer` distance checks on contraptions and ships.
- **1.20.1 Compatibility Fix**: Removed the Create 6.x `VirtualRenderWorld` reference in `ContraptionEntityRendererMixin` on 1.20.1.

## Added / Improved

- Added Forge and Fabric loader options to the bug report issue template.
- Configured automatic copying of built release jars to the root `output/` directory during `assemble`.

------------------------------------------------------------------------------------------------------------
# [OLD] [Version:1.2-beta]

Minecraft Version: 1.20.1, 1.21.1 ( NeoForge, Forge and Fabric )
Date: Oct 30, 2026

The Update will be live soon :- https://www.curseforge.com/minecraft/mc-mods/reggadium
checkout full changelogs with image on discord :- https://discord.gg/JBFNW3wdTm

## Added / Improved

- **Multi-Version Support**: Expanded Reggadium to support Minecraft **1.20.1** (Forge & Fabric) and **1.21.1** (NeoForge) with Sodium and Embeddium settings integration.

------------------------------------------------------------------------------------------------------------
# [OLD] [Version:1.1-beta]

Minecraft Version: 1.21.1 ( NeoForge )
Date: Oct 29, 2026

The Update will be live soon :- https://www.curseforge.com/minecraft/mc-mods/reggadium
checkout full changelogs with image on discord :- https://discord.gg/JBFNW3wdTm

## Added / Improved

- **Create & Rendering Optimizations**: Native vertex acceleration, Sodium/Embeddium dual compatibility, kinetic culling, zero-allocation block entity culling, quad diffuse memoization, UV coordinate hoisting, distant tick throttling, and reduced GPU staging uploads for large factories (20k–30k kinetic blocks).
- **Performance HUD**: Customizable Extra HUD overlay with CPU usage and OpenGL TimerQuery GPU utilization metrics, plus a decoupled master switch.
- **Memory Leak Mitigation**: Added a dedicated Memory Leaks tab with a master switch, quick enable/disable controls, and memory leak fixes inspired by AllTheLeaks and ModernFix.
- **Project Setup & Licensing**: Switched license to LGPL-3.0, added mod logo, updated documentation with real in-game benchmark screenshots, and added `.github` issue templates and release workflow.

## Fixed

- **Startup Freeze**: Fixed a startup freeze caused by Mixin `ClassInfo` cache invalidation.
- **Config Gating**: Fixed config gating for `optimizeEntityRendering`, Extra HUD GPU timer, and Sodium defaults.
