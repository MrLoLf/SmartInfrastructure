# Changelog

## 1.5.1 — 2026-12-29

- Modpack integration (Phase 0–2): native energy bridges for Create/Mekanism/AE2
  and 12 other mods, reflection-based JEI plugin, Fabric Transfer API bridge,
  client-side update checker (GitHub Releases).
- KubeJS example scripts, JEI/KubeJS/FTB Quests integration guide, datapack
  recipe overrides, config presets (vanilla-friendly / tech-heavy / hardcore),
  dedicated-server guide, modpack pitch + outreach tracker (`MODPACKS.md`).
- Translations: 20 most spoken languages (18 new) + full GUI/chat localization
  (17 new GUI keys) — all 20 trees, 68 keys per language.
- New in-game screenshots: redstone-wireless, energy-grid, drone combat/mining
  action, auto-farm, mob-grinder, smart-home, mining-tools.
- CurseForge: project approved, 20 files live. Modrinth: submitted, pending review.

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
