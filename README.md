# SmartInfrastructure

Wireless Redstone 2.0, node-based PLC editor, sensors, smart home, mining drones
and an energy-grid SCADA dashboard for **Minecraft 1.21.1** (Fabric).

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

1. Install Minecraft 1.21.1 + Fabric Loader 0.16.14 + Fabric API 0.116.19.
2. Drop `smart-infrastructure-1.0.0.jar` into `mods/`.

## Build / Test

```sh
export JAVA_HOME=/usr/lib/jvm/java-21-openjdk
./gradlew build   # compiles, runs 6 PLC unit tests, produces build/libs/*.jar
./gradlew runServer  # headless runtime test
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

- v1.0.0: 1.21.1 Fabric, all features above implemented and server-tested.
- v1.1.0: PLC node extensions, weather sensor, wireless energy, auto farm,
  energy cell — server-tested, 10/10 unit tests.
- v1.2.0: PLC ADD/SUBTRACT/SR_LATCH, item sensor, signal amplifier, fusion
  reactor, remote trigger, combat drone, wireless remote, PLC programmer —
  server-tested, 12/12 unit tests.
- v1.3.0: PLC NAND/NOR/XNOR/THRESHOLD, energy capacitor (1M FE), energy
  barrier, mob grinder, day/night switch, TNT remote — server-tested,
  14/14 unit tests.
- v1.4.0: Energy sources — Coal Reactor (fuel from adjacent chests), Lava
  Reactor, Wind Turbine (weather-dependent), Water Turbine, Kinetic Wheel;
  Mining — Laser, Ore Detector, Drill (moves forward), drone upgrade item,
  explosive mining charge. Server-tested.
- v1.5.0: Upgrade system — 5 tiers via Upgrade Cards I–V (crafted from
  Reinforced/Advanced/Nano/Quantum/Singularity Alloy). Cards raise
  generators, storage/capacitor, mining laser/drill and drone stations:
  generation up to x7, capacity up to x32, speed/range/damage scaled.
  Blocks drop themselves when mined and can be upgraded in place.
- NeoForge 1.21.1 port delivered (same feature set, server- and client-tested).
- Server config (`config/smartinfrastructure.properties`), integration layer
  (Create/AE2/Mekanism/CC:Tweaked soft detection + EnergyBridge), real drone
  models.
- NeoForge 26.4.1 port delivered (Java 25; `neoforge26/`, branch
  `neoforge-26.x`) — server-tested.
- Publish-ready: mod icon + CurseForge/Modrinth metadata in `publish/`;
  release jars in `~/builds/` named with Minecraft version range.
- Branches: `main` (all), `fabric-1.21.1`, `neoforge-1.21.1`, `neoforge-26.x`.
