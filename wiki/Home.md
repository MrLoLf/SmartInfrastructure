# SmartInfrastructure

Wireless Redstone 2.0, a node-based PLC editor, sensors, smart home automation,
mining drones and an energy-grid SCADA dashboard for **Minecraft 1.21.1**.

Loaders: **Fabric** (Loader 0.16.14, Fabric API 0.116.19) and **NeoForge**
(21.1.268). Java 21.

## Install

1. Install Minecraft 1.21.1 + Fabric Loader 0.16.14 + Fabric API 0.116.19
   (or NeoForge 21.1.268).
2. Drop `smart-infrastructure-1.5.0.jar` into `mods/`.
3. Start the game. The mod is fully standalone — no other mods required.

## What it does

| Area | Highlights |
|---|---|
| Wireless Redstone | Transmitter / Receiver, channels 0–15, analog signals |
| PLC | Node-based visual editor, 21 node types, drives redstone output |
| Energy | Solar, fusion, coal, lava, wind, water, kinetic generation; storage up to 1M FE; wireless energy |
| Sensors | Proximity, light, weather, item, ore detector |
| Smart home | Smart Light, Smart Door, Alarm, Remote Tablet |
| Mining | Drones, laser, drill, ore detector, TNT remote, explosive charge |
| Automation | Auto Farm, Mob Grinder, Energy Barrier, Day/Night Switch |
| Upgrades | 5 tiers via Upgrade Cards I–V, generation up to ×7, capacity up to ×32 |

## Screenshots

![PLC Node Editor](images/plc-editor.png)

![Energy Grid SCADA](images/energy-scada.png)

![Mining Drone](images/mining-drone.png)

![Upgrade Cards I–V](images/upgrade-cards.png)

## In-game screenshots

![Solar Panels](images/ingame/solar-panel.png)

![Kinetic Wheel and Water Turbine](images/ingame/kinetic-wheel-water-turbine.png)

![Drones](images/ingame/drones.png)

## Wiki

- [[Blocks]] — every block: behaviour, signals, interaction
- [[Items]] — every item: use and effect
- [[Crafting]] — all recipes, including the alloy chain
- [[How-It-Works]] — energy grid, wireless channels, sensors, drones
- [[PLC-Guide]] — node editor, node types, example program
- [[Upgrades]] — tiers, multipliers, which blocks can be upgraded

## License

MIT — see [LICENSE](../LICENSE). Copyright (c) 2026 Fabian Roscher.

## Status

- v1.0.0–v1.5.0: Fabric 1.21.1, all features above, server-tested.
- NeoForge 1.21.1 port delivered (same feature set).
- Next: port to latest Minecraft (26.x).
