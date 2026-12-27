# Blocks

35 blocks. All blocks drop themselves when mined and can be upgraded in place
where supported (see [[Upgrades]]).

## Energy generation

Generators only feed **Energy Storage / Energy Capacitor placed directly adjacent**
(6 neighbours). Generation is scaled by upgrade tier.

| Block | Output | Condition |
|---|---|---|
| Solar Panel | 20 FE/t | Only when exposed to full sky light; checks every 20 ticks |
| Fusion Reactor | 500 FE/t | Always |
| Coal Reactor | 10 FE/t | Burns coal/charcoal from adjacent chests; one coal = 2400 ticks |
| Lava Reactor | 50 FE/t | Lava (or lava cauldron) adjacent |
| Wind Turbine | 10 FE/t clear, 25 rain, 40 thunder | Weather-dependent |
| Water Turbine | 30 FE/t | Water adjacent |
| Kinetic Wheel | 15 FE/t in flowing water, else 2 FE/t | Water adjacent (water wheel) |

![Fusion Reactor](images/fusion-reactor.png)

![Wind Turbine](images/wind-turbine.png)

![Water Turbine](images/water-turbine.png)

![Solar Panels (in-game)](images/ingame/solar-panel.png)

![Kinetic Wheel and Water Turbine (in-game)](images/ingame/kinetic-wheel-water-turbine.png)

![Coal and Lava Reactor](images/coal-lava-reactor.png)

## Energy storage & display

| Block | Capacity | Notes |
|---|---|---|
| Energy Storage | 100,000 FE | Receives from generators and wireless energy |
| Energy Capacitor | 1,000,000 FE | Same, larger |

![Energy Storage and Capacitor](images/energy-storage.png)

- **Energy Display** — right-click to open the SCADA dashboard showing stored
  energy of an adjacent Energy Storage.

![Energy Display SCADA](images/energy-scada.png)

- **Energy Cell** (item) — use on Energy Storage to add 5000 FE.

## Wireless redstone & energy

| Block | Behaviour |
|---|---|
| Wireless Transmitter | Reads the strongest redstone signal from the block below and broadcasts it on its channel (0–15). Use Wireless Remote to cycle the channel. |
| Wireless Receiver | Outputs the signal currently broadcast on its channel (0–15). |
| Wireless Energy Transmitter | Drains adjacent Energy Storage (up to 1000 FE/t) and broadcasts the rate on its channel. |
| Wireless Energy Receiver | Feeds adjacent Energy Storage with the rate broadcast on its channel. |

![Wireless Transmitter and Receiver](images/wireless-network.png)

See [[How-It-Works]] for the channel model.

## PLC

- **PLC Controller** — right-click to open the node-based program editor. The
  controller reads redstone from below, evaluates the program, and outputs the
  `OUTPUT` node value as a redstone signal. Programs persist in the block entity.

![PLC Controller](images/plc-controller.png)

See [[PLC-Guide]].

## Sensors

All sensors output an analog redstone signal (0–15) and update every few ticks.

| Block | Signal |
|---|---|
| Proximity Sensor | Players within 8 blocks: signal = min(15, 5 × player count) |
| Light Sensor | Block light level of the block above |
| Weather Sensor | 15 thunder, 8 rain, 0 clear |
| Item Sensor | Items in adjacent chests: signal = min(15, total items / 4) |
| Ore Detector | Ores in a 17×17×17 area: signal = min(15, ore count) |

- **Signal Amplifier** — takes the redstone signal from below and boosts it by +4 (max 15).

## Smart home

| Block | Behaviour |
|---|---|
| Smart Light | Right-click toggles light emission (15 when on). No collision. |
| Smart Door | Right-click toggles open/closed. No collision when open. |
| Alarm | Right-click toggles powered state and plays a note-block sound. |

![Smart home](images/smart-home.png)

Devices can also be toggled with the **Remote Tablet** (see [[Items]]).

## Mining

| Block | Behaviour |
|---|---|
| Mining Laser | Destroys the block directly below, periodically (speed scaled by tier). |
| Mining Drill | Mines the block in the direction it faces, then moves into the space. |
| Ore Detector | See Sensors. |
| TNT Remote | Right-click ignites all TNT within radius 8. |
| Explosive Mining Charge (item) | Spawns primed TNT at your feet. |

![Mining Laser and Drill](images/mining-tools.png)

## Drones

| Block | Behaviour |
|---|---|
| Drone Station | Right-click to deploy / recall a Mining Drone. Drone scans for ores (radius 16, scaled by tier), mines them, returns to the station. |
| Combat Drone Station | Right-click to deploy / recall a Combat Drone. Attacks hostile mobs within radius 16. |

![Mining Drone](images/mining-drone.png)

![Combat Drone](images/combat-drone.png)

![Drones (in-game)](images/ingame/drones.png)

## Automation & misc

| Block | Behaviour |
|---|---|
| Auto Farm | Radius 3, every 40 ticks: plants wheat on farmland and harvests mature wheat, potatoes and carrots. |
| Mob Grinder | Damages hostile mobs within radius 4 (2.0 damage, every 10 ticks). |
| Energy Barrier | Redstone from below makes it solid (collision); otherwise pass-through. |
| Day/Night Switch | Right-click toggles world time between day (1000) and night (18000). |
| Remote Trigger | Outputs a short redstone pulse. |

## Upgradeable blocks

Energy Storage, Energy Capacitor, Solar Panel, Fusion Reactor, Coal Reactor,
Lava Reactor, Wind Turbine, Water Turbine, Kinetic Wheel, Mining Laser,
Mining Drill, Drone Station, Combat Drone Station. See [[Upgrades]].
