# Publishing SmartInfrastructure

## Icons

| File | Size | Use |
|---|---|---|
| `publish/icons/icon-64.png` | 64×64 | In-jar mod icon (also `assets/smartinfrastructure/icon.png` in every tree) |
| `publish/icons/curseforge-icon.png` | 128×128 | CurseForge project icon |
| `publish/icons/modrinth-icon.png` | 256×256 | Modrinth project icon |
| `publish/icons/icon-512.png` | 512×512 | Social / banner use |

Regenerate with `python3 tools/make_icon.py`.

## Build artifacts

All release jars live in `~/builds/` with the Minecraft version range in the
name:

| File | Loader | Minecraft |
|---|---|---|
| `smartinfrastructure-1.5.0-fabric-minecraft-1.21.1.jar` | Fabric | 1.21.1 |
| `smartinfrastructure-1.5.0-neoforge-minecraft-1.21.1.jar` | NeoForge | 1.21.1 |
| `smartinfrastructure-1.5.0-neoforge-minecraft-26.4.1.jar` | NeoForge | 26.4.1 |

## CurseForge

1. Create project: name **SmartInfrastructure**, slug `smartinfrastructure`,
   categories from `publish/curseforge.json`.
2. Upload each jar from `~/builds/`; set game version + loader per file
   (see `curseforge.json`).
3. Upload `publish/icons/curseforge-icon.png` as project icon.
4. Add gallery images from `publish/gallery/`.

## Modrinth

1. Create project: slug `smartinfrastructure`, metadata from
   `publish/modrinth.json` (categories, license MIT, client/server required).
2. Upload each jar; create one version per loader/Minecraft combination with
   the `version_number` from `modrinth.json`.
3. Upload `publish/icons/modrinth-icon.png` as project icon.
4. Add gallery images from `publish/gallery/`.

## Gallery

`publish/gallery/` contains screenshots rendered from the mod's real textures
(also in `wiki/images/`) plus real in-game screenshots (`solar-panel.png`,
`kinetic-wheel-water-turbine.png`, `drones.png`, also in `wiki/images/ingame/`).
Regenerate rendered images with `python3 wiki/render_screenshots.py`.
