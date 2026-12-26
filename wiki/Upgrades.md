# Upgrades

Five upgrade tiers (0 = base, 1–5) are applied with **Upgrade Cards I–V**.
Cards set the absolute tier of a supported block and only apply if their tier
is higher than the block's current tier. Blocks drop themselves when mined, so
upgrades can be applied in place — no need to rebuild.

## Multipliers

| Tier | Generation | Capacity | Speed | Range | Damage |
|---|---|---|---|---|---|
| 0 (base) | ×1.0 | ×1 | ×1.00 | ×1.00 | ×1.0 |
| 1 | ×1.5 | ×2 | ×1.25 | ×1.25 | ×1.5 |
| 2 | ×2.0 | ×4 | ×1.50 | ×1.50 | ×2.0 |
| 3 | ×3.0 | ×8 | ×1.75 | ×1.75 | ×2.5 |
| 4 | ×4.5 | ×16 | ×2.00 | ×2.00 | ×3.0 |
| 5 | ×7.0 | ×32 | ×2.25 | ×2.25 | ×3.5 |

Generation: energy generators. Capacity: Energy Storage / Energy Capacitor.
Speed: mining laser, mining drill, drones. Range: drone scan radius, ore
detection. Damage: combat drone attacks.

## Supported blocks

Energy Storage, Energy Capacitor, Solar Panel, Fusion Reactor, Coal Reactor,
Lava Reactor, Wind Turbine, Water Turbine, Kinetic Wheel, Mining Laser,
Mining Drill, Drone Station, Combat Drone Station.

## Alloy chain & cards

| Tier | Alloy | Card recipe |
|---|---|---|
| I | Reinforced Alloy (9 iron ingots) | 8× alloy + redstone, shaped |
| II | Advanced Alloy | Reinforced Alloy ×8 + gold ingot |
| III | Nano Alloy | Advanced Alloy ×8 + diamond |
| IV | Quantum Alloy | Nano Alloy ×8 + netherite scrap |
| V | Singularity Alloy | Quantum Alloy ×8 + ancient debris + nether star |

Card pattern for all tiers: `AAA / ARA / AAA` (A = tier alloy, R = redstone).

![Upgrade Cards I–V](images/upgrade-cards.png)

See [[Crafting]] for full recipe tables.
