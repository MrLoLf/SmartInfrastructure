# Dedicated Server

## Setup

- Server jar: `smartinfrastructure-1.5.0-{fabric,neoforge}-minecraft-<version>.jar`
  from `~/builds/`.
- Server config: `config/smartinfrastructure.properties` (see
  `docs/config-presets/`). Defaults are safe; invalid values are ignored.
- Wireless energy/redstone channel state persists in
  `config/smartinfrastructure_wireless*.properties` — back it up with the world.
- Server-side only: no client mod required for gameplay; GUIs (PLC, energy
  display) need the client mod.

## Testing

`tools/test_server.sh` builds and runs the root (Fabric 1.21.1) server,
waits for `Done`, then stops it.

## Multiplayer notes

- Drones are server-authoritative; stations persist via NBT (waypoints,
  drone UUID).
- Wireless channels are refcounted per world load — safe across restarts.
- No server crash risk from JEI/KubeJS absence: all interop is soft-detected.
