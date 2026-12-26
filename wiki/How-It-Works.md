# How It Works

## Energy grid

Generators do not have cables. A generator feeds **every Energy Storage /
Energy Capacitor directly adjacent** (any of the 6 neighbouring cells) with
energy per tick, scaled by upgrade tier:

| Generator | Base rate | Condition |
|---|---|---|
| Solar Panel | 20 FE/t | Full sky light above (checked every 20 ticks) |
| Fusion Reactor | 500 FE/t | Always |
| Coal Reactor | 10 FE/t | Fuel: coal/charcoal from adjacent chests, 2400 ticks per coal |
| Lava Reactor | 50 FE/t | Lava or lava cauldron adjacent |
| Wind Turbine | 10 / 25 / 40 FE/t | Clear / rain / thunder |
| Water Turbine | 30 FE/t | Water adjacent |
| Kinetic Wheel | 2 FE/t, 15 FE/t next to a turbine | Adjacent wind or water turbine |

Storage capacities: Energy Storage 100,000 FE; Energy Capacitor 1,000,000 FE.
Wireless energy moves energy between sites: the transmitter drains adjacent
storage (up to 1000 FE/t) and broadcasts the rate on its channel; the receiver
feeds adjacent storage with that rate.

![Energy Flow Diagram](images/energy-flow-diagram.png)

## Wireless redstone & energy

Channels are integers **0–15**. A transmitter reads the strongest redstone
signal from the block directly below it and broadcasts that signal on its
channel. A receiver on the same channel outputs the broadcast signal. Energy
transmitters/receivers work the same way, carrying FE/t instead of redstone.

Change a block's channel with the Wireless Remote (aim + use). Match the
channel on both ends.

![Wireless Channels Diagram](images/wireless-channels-diagram.png)

## Sensors

Sensors output an analog redstone signal (0–15):

- **Proximity Sensor** — 5 points per player within 8 blocks (max 15).
- **Light Sensor** — block light level above the sensor.
- **Weather Sensor** — 15 thunder, 8 rain, 0 clear weather.
- **Item Sensor** — items in adjacent chests, divided by 4 (max 15).
- **Ore Detector** — number of ores in a 17×17×17 area (max 15).
- **Signal Amplifier** — boosts the signal from below by +4 (max 15).

Sensor outputs are redstone signals, so they can feed Wireless Transmitters,
PLC Controllers and ordinary redstone.

## PLC

The PLC Controller reads redstone from below and evaluates its node program
each tick. The `OUTPUT` node's value becomes the controller's redstone output.
Programs persist in the block entity. See [[PLC-Guide]].

## Drones

Right-click a Drone Station (or Combat Drone Station) to deploy or recall a
drone. Mining drones scan a radius-16 cube (scaled by tier) for ores, mine
them, and return to the station. Combat drones attack hostile mobs within
radius 16. Drones are tied to their station by UUID and despawn if the station
is removed.

## Smart home

Smart Light, Smart Door and Alarm can be toggled by right-clicking them or by
aiming at them with the Remote Tablet. The tablet's GUI lists all smart
devices within radius 32 of the player.

## Other automation

- **Auto Farm** — plants wheat on farmland and harvests mature wheat, potatoes
  and carrots within radius 3, every 40 ticks.
- **Mob Grinder** — damages hostile mobs within radius 4.
- **Energy Barrier** — redstone from below makes it solid; otherwise it is
  pass-through.
- **TNT Remote** — ignites TNT within radius 8.
- **Day/Night Switch** — toggles world time between day (1000) and night
  (18000).
