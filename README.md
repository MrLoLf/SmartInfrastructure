# SmartInfrastructure

Wireless Redstone 2.0, node-based PLC editor, sensors, smart home, mining drones
and an energy-grid SCADA dashboard.

**Minecraft 1.21.1–1.21.11 and 26.1.2–26.4.1, Fabric + NeoForge (20 builds).**

Target: beat **OpenComputers** (53.4M CurseForge downloads).

## Features

- **Wireless Redstone 2.0** — Wireless Transmitter / Receiver, channels 0–15,
  analog signal strength. Right-click to cycle the channel.
- **PLC Controller** — node-based visual editor (INPUT_REDSTONE, CONSTANT,
  AND/OR/NOT/XOR, TIMER, COUNTER, OUTPUT). Programs are saved in the block
  entity and drive redstone output. Logic engine is Minecraft-independent and
  unit-tested.
- **Sensors** — Proximity Sensor (players within 8 blocks) and Light Sensor
  (block light level), both output analog redstone signals.
- **Smart Home** — Smart Light (light emission toggle), Smart Door (collision
  toggle), Alarm (sound). Remote Tablet item toggles nearby devices / opens
  a device list GUI.
- **Drones** — Drone Station spawns a mining drone that scans for ores
  (radius 16), mines them and returns to the station.
- **Energy Grid / SCADA** — Solar Panel feeds adjacent Energy Storage
  (100k FE). Energy Display shows stored energy in a dashboard GUI.
- **Mod compatibility** — Soft (no compile-time dependency) detection of
  21 mods: Create, AE2, Mekanism, IC2, Extreme Reactors, NuclearCraft,
  GregTech, Thermal Expansion, Ender IO, Immersive Engineering, Industrial
  Foregoing, OpenComputers, CC:Tweaked, Railcraft, RFTools, Tinkers',
  Quark, Applied Mekanistics, SecurityCraft. Energy storage interop via
  the public API (`SmartInfrastructureAPI.EnergyHandler`, plus NeoForge
  21.x `IEnergyStorage` capability): wireless energy transmitters and
  receivers charge/drain any adjacent energy-storage BlockEntity, not
  only SmartInfrastructure storage. AutoFarm harvests any `CropBlock`
  (including other mods' crops); mining drones and the ore detector find
  other mods' ores registered via `SmartInfrastructureAPI.registerOre`.
  Fully standalone.

## Install

1. Install Minecraft 1.21.x (1.21.1–1.21.11) or 26.x (26.1.2–26.4.1) + matching
   Fabric Loader/Fabric API or NeoForge.
2. Drop the matching jar from `~/builds/` (named
   `smartinfrastructure-1.5.0-{fabric,neoforge}-minecraft-<version>.jar`)
   into `mods/`.

## Build / Test

```sh
export JAVA_HOME=/usr/lib/jvm/java-21-openjdk
./gradlew build   # compiles, runs 14 PLC unit tests, produces build/libs/*.jar
./gradlew runServer  # headless runtime test
tools/test_server.sh  # build + server smoke test (root tree)
```

- **PLC extensions** — DELAY, COMPARATOR, BUFFER, RANDOM, PULSE nodes
  (14 node types total, all unit-tested).
- **Weather Sensor** — signal 15 thunder / 8 rain / 0 clear.
- **Wireless Energy** — transmitter drains adjacent Energy Storage and
  broadcasts FE/tick on a channel; receiver feeds adjacent storage.
- **Auto Farm** — plants seeds on farmland and harvests mature wheat /
  potatoes / carrots within radius 3.
- **Energy Cell** item — use on Energy Storage to add 5000 FE.
- **ModConfig** central tuning constants; **integration detection** for
  Create / AE2 / Mekanism / CC:Tweaked at startup.

## Wiki

Documentation, crafting recipes, screenshots and how-it-works guides live in
[`wiki/`](wiki/Home.md) (Home, Blocks, Items, Crafting, How-It-Works,
PLC-Guide, Upgrades). Screenshots are rendered from the mod's real textures
via [`wiki/render_screenshots.py`](wiki/render_screenshots.py).

## License

MIT — see [LICENSE](LICENSE). Copyright (c) 2026 Fabian Roscher.

## Status

- v1.5.0 (current): 20 builds (Fabric 1.21.1–1.21.11 + 26.1.2–26.4.1;
  NeoForge 1.21.1, 21.4/21.5/21.8/21.10/21.11, 26.1.2–26.4.1), one branch per
  (loader, MC version). All server-verified. Upgrade system (Upgrade Cards
  I–V), drones, PLC (21 node types), wireless redstone/energy, energy SCADA.
- Modpack-ready: KubeJS/JEI/FTB Quests integration, native Create/Mekanism/AE2
  energy bridges, config presets, datapack overrides, en/de localization.
  See `MODPACKS.md` and `wiki/MODPACK-INTEGRATION.md`.
- CurseForge: approved, 20 files live. Modrinth: submitted, pending review.
- Branches: `main` (all) + 20 version branches.
