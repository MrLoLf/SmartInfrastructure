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

20 jars: `smartinfrastructure-1.5.0-{fabric,neoforge}-minecraft-<version>.jar`
for Fabric/NeoForge × 1.21.1, 1.21.4, 1.21.5, 1.21.8, 1.21.10, 1.21.11,
26.1.2, 26.2, 26.3, 26.4.1 (NeoForge 21.4/21.5/21.8/21.10/21.11 use the
NeoForge version tag in the filename, e.g. `...-neoforge-minecraft-21.4.jar`).

## CurseForge

Project creation and icon upload are web-UI only (no API):
https://authors.curseforge.com/#/projects/create/choose-game

1. Create project: name **SmartInfrastructure**, slug `smartinfrastructure`.
   Summary: "Wireless Redstone 2.0, node-based PLC editor, sensors, smart home,
   mining drones and energy grid SCADA."
   Main category: **Technology** (id 412). Additional: Redstone, Energy, Fluid,
   and Item Transport, Processing. Description: `publish/curseforge-description.html`
   (HTML/WYSIWYG).
2. Upload `publish/icons/curseforge-icon.png` (128×128) as project icon.
3. Upload each jar from `~/builds/` with `tools/publish_curseforge.py`
   (see `curseforge.json` for game versions/loaders).
4. Media/screenshots: upload from `publish/media/` in `manifest.json` order
   (first 5 featured). No API exists — authors web UI (Media tab) only,
   requires a logged-in browser session.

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
