# Changelog

## 1.5.0 — 2026-12-27

- Version ladder: 20 builds (Fabric 1.21.1–1.21.11, 26.1.2–26.4.1;
  NeoForge 1.21.1, 21.4/21.5/21.8/21.10/21.11, 26.1.2–26.4.1), one
  branch per (loader, MC version), all jars in `~/builds/`.
- Realistic 3D block models for all 34 blocks and realistic textures
  for all blocks and items.
- Animated drones: detailed quadcopter models, spinning propellers,
  hover bobbing, banking.
- Water wheels require flowing water (kinetic wheel 15 FE/t only in
  water; wireless energy channels persisted + refcounted).
- Mod compatibility: `SmartInfrastructureAPI` energy/ore interop,
  NeoForge `IEnergyStorage` exposure, 22 detected mods incl. JEI.
- Mining drones pick highest-value ore first; combat drones target any
  hostile entity.
- CI (GitHub Actions) building 6 representative trees; PLC unit tests
  on all loaders.
- Wiki with in-game screenshots; CurseForge/Modrinth publish assets.

## 1.4.0 — 2026-12-27

- NeoForge 26.4.1 port; mod icon and publish-ready metadata
  (CurseForge/Modrinth).

## 1.3.0 — 2026-12-27

- Server config (`config/smartinfrastructure.properties`), integration
  detection, drone models, client testing.

## 1.2.0 — 2026-12-27

- Wiki (Blocks, Items, Crafting, How-It-Works, PLC-Guide, Upgrades)
  with rendered screenshots.

## 1.1.0 — 2026-12-27

- NeoForge 1.21.1 port (full feature set).

## 1.0.0 — 2026-12-27

- Initial Fabric 1.21.1 release: wireless redstone/energy, node-based
  PLC editor (21 node types), sensors, smart home, drones, mining
  tools, energy generation/storage, upgrade system (Upgrade Cards I–V).
