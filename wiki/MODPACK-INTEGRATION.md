# Modpack Integration

SmartInfrastructure is standalone: no hard dependencies, works on Fabric and
NeoForge, Minecraft 1.21.1–1.21.11 and 26.1.2–26.4.1.

## Energy interop

- `SmartInfrastructureAPI.EnergyHandler` — any adjacent BlockEntity implementing
  it is charged/drained by wireless energy transmitters/receivers.
- NeoForge 21.x: `EnergyStorage` also exposes `IEnergyStorage` via
  `Capabilities.EnergyStorage.BLOCK`.
- Fabric: the Transfer API has no energy storage type, so Fabric uses the same
  `EnergyHandler` contract (see `integration/FabricTransferBridge.java`).
- Native bridges (`integration/NativeBridges.java`) activate for Create,
  Mekanism, AE2, Thermal, Ender IO, Industrial Foregoing, Immersive
  Engineering, GregTech, IC2, Extreme Reactors, NuclearCraft, Railcraft,
  RFTools and Applied Mekanistics when present.
- Third-party providers: `EnergyBridge.register(EnergyProvider)` for
  Wireless Energy Transmitters.

## Ore registration

`SmartInfrastructureAPI.registerOre(block)` — mining drones and the ore
detector will target other mods' ores. Mining drones pick the highest-value
ore first.

## KubeJS

All items/blocks are vanilla registry entries by id — no mod-specific KubeJS
API needed. Example: `docs/kubejs/server_scripts/smartinfrastructure.js`
(removes/re-adds a recipe, bulk energy cell recipe).

## JEI / REI

All recipes are vanilla crafting recipes, so JEI/REI index them natively.
The mod also registers a best-effort JEI plugin (`integration/JeiIntegration.java`,
reflection-based, no compile-time JEI dependency) adding a SmartInfrastructure
info category. JEI presence is detected at startup (`ModIntegration.JEI_PRESENT`).

## Config presets

`docs/config-presets/`: vanilla-friendly, tech-heavy, hardcore. Copy one to
`config/smartinfrastructure.properties` and restart.

## FTB Quests

FTB Quests is detected at startup (`ModIntegration.FTB_QUESTS_PRESENT`).
Example chapter: `docs/ftbquests/chapter_smartinfrastructure.snbt`.

## Datapack overrides

Recipe overrides work via datapacks: `docs/datapacks/smartinfrastructure-overrides/`
makes solar panels yield 2 per craft. Same namespace, same recipe ids.

## Localization

`en_us` + `de_de` complete (50 keys each). Add `<lang>.json` under
`assets/smartinfrastructure/lang/` to localize.

## Update checker

Client-side, checks GitHub Releases on startup and logs a warning when a
newer release exists. Best-effort, never blocks startup.
