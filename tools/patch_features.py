#!/usr/bin/env python3
"""Features 3: drone waypoints + item delivery, wireless load balancing,
blackout-aware smart lights, KubeJS detection."""
import pathlib

ROOT = pathlib.Path(__file__).resolve().parent.parent
TREES = [".", "fabric-1.21.4", "fabric-1.21.5", "fabric-1.21.8", "fabric-1.21.10",
         "fabric-1.21.11", "fabric-26.1.2", "fabric-26.2", "fabric-26.3", "fabric-26.4.1",
         "neoforge", "neoforge-21.4", "neoforge-21.5", "neoforge-21.8", "neoforge-21.10",
         "neoforge-21.11", "neoforge-26.1", "neoforge-26.2", "neoforge-26.3", "neoforge26"]

def base(d):
    return ROOT if d == "." else ROOT / d

def is_mojang(path):
    return "net.minecraft.world.level" in pathlib.Path(path).read_text()

# ---------------------------------------------------------------- waypoints
def patch_station_be(d):
    p = base(d) / "src/main/java/net/smartinfrastructure/blockentity/DroneStationBlockEntity.java"
    t = p.read_text()
    if "waypoints" in t:
        print("station BE already", d); return
    dirty = "markDirty()" if "markDirty" in t else "setChanged()"
    t = t.replace("    private int upgradeTier;",
                  "    private int upgradeTier;\n    private final java.util.List<BlockPos> waypoints = new java.util.ArrayList<>();\n\n"
                  "    public java.util.List<BlockPos> waypoints() {\n"
                  "        return java.util.Collections.unmodifiableList(waypoints);\n    }\n\n"
                  "    /** Add a patrol waypoint (max 8). */\n"
                  "    public void addWaypoint(BlockPos pos) {\n"
                  "        if (pos != null && waypoints.size() < 8 && !waypoints.contains(pos)) {\n"
                  "            waypoints.add(pos.immutable());\n"
                  f"            {dirty};\n        }}\n    }}\n\n"
                  "    public void clearWaypoints() {\n"
                  f"        if (!waypoints.isEmpty()) {{ waypoints.clear(); {dirty}; }}\n    }}", 1)
    # Persistence: Yarn NbtCompound / Mojang CompoundTag, both support putLongArray.
    if "NbtCompound" in t:
        t = t.replace(
            '        nbt.putInt("upgrade_tier", upgradeTier);',
            '        nbt.putInt("upgrade_tier", upgradeTier);\n'
            '        long[] waypointData = new long[waypoints.size()];\n'
            '        for (int i = 0; i < waypoints.size(); i++) waypointData[i] = waypoints.get(i).asLong();\n'
            '        nbt.putLongArray("waypoints", waypointData);', 1)
        t = t.replace(
            '        upgradeTier = net.smartinfrastructure.UpgradeTiers.clamp(nbt.getInt("upgrade_tier"));',
            '        upgradeTier = net.smartinfrastructure.UpgradeTiers.clamp(nbt.getInt("upgrade_tier"));\n'
            '        waypoints.clear();\n'
            '        for (long packed : nbt.getLongArray("waypoints")) waypoints.add(BlockPos.fromLong(packed));', 1)
    else:
        t = t.replace(
            '        tag.putInt("upgrade_tier", upgradeTier);',
            '        tag.putInt("upgrade_tier", upgradeTier);\n'
            '        long[] waypointData = new long[waypoints.size()];\n'
            '        for (int i = 0; i < waypoints.size(); i++) waypointData[i] = waypoints.get(i).asLong();\n'
            '        tag.putLongArray("waypoints", waypointData);', 1)
        t = t.replace(
            '        upgradeTier = net.smartinfrastructure.UpgradeTiers.clamp(tag.getInt("upgrade_tier"));',
            '        upgradeTier = net.smartinfrastructure.UpgradeTiers.clamp(tag.getInt("upgrade_tier"));\n'
            '        waypoints.clear();\n'
            '        for (long packed : tag.getLongArray("waypoints")) waypoints.add(BlockPos.fromLong(packed));', 1)
    p.write_text(t)
    print("station BE patched", d)

def patch_station_block(d):
    p = base(d) / "src/main/java/net/smartinfrastructure/block/DroneStationBlock.java"
    t = p.read_text()
    if "addWaypoint" in t:
        print("station block already", d); return
    if is_mojang(p):
        old = "        if (!level.isClientSide() && level.getBlockEntity(pos) instanceof DroneStationBlockEntity be) {"
        assert old in t, d
        t = t.replace(old, old + """
            if (player.isCrouching()) {
                be.addWaypoint(player.blockPosition());
                player.sendSystemMessage(net.minecraft.network.chat.Component.literal(
                        "Waypoint added (" + be.waypoints().size() + " total)"));
                return InteractionResult.SUCCESS;
            }""", 1)
    else:
        import re as _re
        m = _re.search(r"        if \(!world\.isClient\(\)?\s*&& world instanceof ServerWorld serverWorld\s*\n\s*&& world\.getBlockEntity\(pos\) instanceof DroneStationBlockEntity be\) \{", t)
        assert m, d
        t = t[:m.end()] + """
            if (player.isSneaking()) {
                be.addWaypoint(player.getBlockPos());
                player.sendMessage(net.minecraft.text.Text.literal(
                        "Waypoint added (" + be.waypoints().size() + " total)"));
                return ActionResult.SUCCESS;
            }""" + t[m.end():]
    p.write_text(t)
    print("station block patched", d)

# ---------------------------------------------------------------- drone behaviour
def patch_mining_drone(d):
    p = base(d) / "src/main/java/net/smartinfrastructure/entity/MiningDroneEntity.java"
    t = p.read_text()
    if "pickupTarget" in t:
        print("mining drone already", d); return
    if is_mojang(p):
        _patch_mojang_drone(p, t)
    else:
        _patch_yarn_drone(p, t)

def _patch_yarn_drone(p, t):
    # Fields.
    t = t.replace("    private BlockPos targetPos;",
                  "    private BlockPos targetPos;\n    private BlockPos pickupTarget;\n"
                  "    private net.minecraft.item.ItemStack carried = net.minecraft.item.ItemStack.EMPTY;\n"
                  "    private int waypointIndex;", 1)
    # 1.21.10/1.21.11 renamed getWorld()/getPos() to getEntityWorld()/getEntityPos().
    if "getEntityWorld()" in t:
        _patch_yarn_drone_new_api(p, t)
        return
    # Tick: replace destination + arrival logic.
    old = """        Vec3d dest = targetPos != null
                ? new Vec3d(targetPos.getX() + 0.5, targetPos.getY() + 1.5, targetPos.getZ() + 0.5)
                : new Vec3d(stationPos.getX() + 0.5, stationPos.getY() + 1.5, stationPos.getZ() + 0.5);
        Vec3d to = dest.subtract(getPos()).normalize().multiply(0.35 * net.smartinfrastructure.UpgradeTiers.speedMultiplier(upgradeTier()));
        setVelocity(to.x, to.y, to.z);
        if (targetPos != null && getPos().distanceTo(dest) < 1.2) {
            getWorld().breakBlock(targetPos, true);
            targetPos = null;
        }"""
    assert old in t, p
    new = """        // Ore first, then item pickup (delivery), then carried-item deposit,
        // then waypoint patrol, then hover at the station.
        if (targetPos != null && !net.smartinfrastructure.OreBlocks.isOre(getWorld().getBlockState(targetPos).getBlock())) {
            targetPos = null;
        }
        if (targetPos == null && ++scanCooldown % 20 == 0) {
            targetPos = findOre();
            if (targetPos == null) pickupTarget = findItemPickup();
        }
        if (targetPos != null) pickupTarget = null;
        java.util.List<BlockPos> waypoints = stationWaypoints();
        Vec3d dest;
        if (targetPos != null) {
            dest = new Vec3d(targetPos.getX() + 0.5, targetPos.getY() + 1.5, targetPos.getZ() + 0.5);
        } else if (pickupTarget != null) {
            dest = new Vec3d(pickupTarget.getX() + 0.5, pickupTarget.getY() + 1.0, pickupTarget.getZ() + 0.5);
        } else if (!carried.isEmpty()) {
            dest = new Vec3d(stationPos.getX() + 0.5, stationPos.getY() + 1.5, stationPos.getZ() + 0.5);
        } else if (!waypoints.isEmpty()) {
            BlockPos wp = waypoints.get(waypointIndex % waypoints.size());
            dest = new Vec3d(wp.getX() + 0.5, wp.getY() + 1.5, wp.getZ() + 0.5);
        } else {
            dest = new Vec3d(stationPos.getX() + 0.5, stationPos.getY() + 1.5, stationPos.getZ() + 0.5);
        }
        Vec3d to = dest.subtract(getPos()).normalize().multiply(0.35 * net.smartinfrastructure.UpgradeTiers.speedMultiplier(upgradeTier()));
        setVelocity(to.x, to.y, to.z);
        if (targetPos != null && getPos().distanceTo(dest) < 1.2) {
            getWorld().breakBlock(targetPos, true);
            targetPos = null;
        } else if (pickupTarget != null && getPos().distanceTo(dest) < 1.2) {
            for (net.minecraft.entity.ItemEntity item : getWorld().getEntitiesByType(
                    net.minecraft.util.TypeFilter.instanceOf(net.minecraft.entity.ItemEntity.class),
                    new net.minecraft.util.math.Box(pickupTarget.getX() - 1.5, pickupTarget.getY() - 1.5,
                            pickupTarget.getZ() - 1.5, pickupTarget.getX() + 1.5, pickupTarget.getY() + 1.5,
                            pickupTarget.getZ() + 1.5),
                    e -> !e.getStack().isEmpty())) {
                carried = item.getStack().copy();
                item.discard();
                break;
            }
            pickupTarget = null;
        } else if (!carried.isEmpty() && getPos().distanceTo(dest) < 1.2) {
            depositCarried();
        } else if (!waypoints.isEmpty() && getPos().distanceTo(dest) < 1.2) {
            waypointIndex++;
        }"""
    t = t.replace(old, new)
    # Helpers: append before findOre.
    helpers = """
    private java.util.List<BlockPos> stationWaypoints() {
        return getWorld().getBlockEntity(stationPos) instanceof net.smartinfrastructure.blockentity.DroneStationBlockEntity be
                ? be.waypoints() : java.util.List.of();
    }

    /** Find a dropped item near the station (delivery pickup). */
    private BlockPos findItemPickup() {
        int r = scanRadius();
        net.minecraft.util.math.Box box = new net.minecraft.util.math.Box(
                stationPos.getX() - r - 0.5, stationPos.getY() - 4.0, stationPos.getZ() - r - 0.5,
                stationPos.getX() + r + 1.5, stationPos.getY() + 4.0, stationPos.getZ() + r + 1.5);
        for (net.minecraft.entity.ItemEntity item : getWorld().getEntitiesByType(
                net.minecraft.util.TypeFilter.instanceOf(net.minecraft.entity.ItemEntity.class), box,
                e -> !e.getStack().isEmpty())) {
            return item.getBlockPos();
        }
        return null;
    }

    /** Deposit carried items into an adjacent chest, or drop them at the station. */
    private void depositCarried() {
        for (net.minecraft.util.math.Direction dir : net.minecraft.util.math.Direction.values()) {
            if (getWorld().getBlockEntity(stationPos.offset(dir)) instanceof net.minecraft.inventory.Inventory inv) {
                net.minecraft.item.ItemStack remainder = inv.insertStack(carried.copy());
                if (remainder.isEmpty()) {
                    carried = net.minecraft.item.ItemStack.EMPTY;
                    return;
                }
            }
        }
        net.minecraft.entity.ItemEntity drop = new net.minecraft.entity.ItemEntity(
                getWorld(), stationPos.getX() + 0.5, stationPos.getY() + 1.0, stationPos.getZ() + 0.5, carried.copy());
        getWorld().spawnEntity(drop);
        carried = net.minecraft.item.ItemStack.EMPTY;
    }

"""
    marker = "    private BlockPos findOre() {"
    assert marker in t, p
    t = t.replace(marker, helpers + marker, 1)
    p.write_text(t)
    print("mining drone patched (yarn)", p)

def _patch_yarn_drone_new_api(p, t):
    old = """        if (targetPos != null && !net.smartinfrastructure.OreBlocks.isOre(getEntityWorld().getBlockState(targetPos).getBlock())) targetPos = null;
        if (targetPos == null && ++scanCooldown % 20 == 0) {
            targetPos = findOre();
        }
        Vec3d dest = targetPos != null
                ? new Vec3d(targetPos.getX() + 0.5, targetPos.getY() + 1.5, targetPos.getZ() + 0.5)
                : new Vec3d(stationPos.getX() + 0.5, stationPos.getY() + 1.5, stationPos.getZ() + 0.5);
        Vec3d to = dest.subtract(getEntityPos()).normalize().multiply(0.35 * net.smartinfrastructure.UpgradeTiers.speedMultiplier(upgradeTier()));
        setVelocity(to.x, to.y, to.z);
        if (targetPos != null && getEntityPos().distanceTo(dest) < 1.2) {
            getEntityWorld().breakBlock(targetPos, true);
            targetPos = null;
        }"""
    assert old in t, p
    new = """        // Ore first, then item pickup (delivery), then carried-item deposit,
        // then waypoint patrol, then hover at the station.
        if (targetPos != null && !net.smartinfrastructure.OreBlocks.isOre(getEntityWorld().getBlockState(targetPos).getBlock())) {
            targetPos = null;
        }
        if (targetPos == null && ++scanCooldown % 20 == 0) {
            targetPos = findOre();
            if (targetPos == null) pickupTarget = findItemPickup();
        }
        if (targetPos != null) pickupTarget = null;
        java.util.List<BlockPos> waypoints = stationWaypoints();
        Vec3d dest;
        if (targetPos != null) {
            dest = new Vec3d(targetPos.getX() + 0.5, targetPos.getY() + 1.5, targetPos.getZ() + 0.5);
        } else if (pickupTarget != null) {
            dest = new Vec3d(pickupTarget.getX() + 0.5, pickupTarget.getY() + 1.0, pickupTarget.getZ() + 0.5);
        } else if (!carried.isEmpty()) {
            dest = new Vec3d(stationPos.getX() + 0.5, stationPos.getY() + 1.5, stationPos.getZ() + 0.5);
        } else if (!waypoints.isEmpty()) {
            BlockPos wp = waypoints.get(waypointIndex % waypoints.size());
            dest = new Vec3d(wp.getX() + 0.5, wp.getY() + 1.5, wp.getZ() + 0.5);
        } else {
            dest = new Vec3d(stationPos.getX() + 0.5, stationPos.getY() + 1.5, stationPos.getZ() + 0.5);
        }
        Vec3d to = dest.subtract(getEntityPos()).normalize().multiply(0.35 * net.smartinfrastructure.UpgradeTiers.speedMultiplier(upgradeTier()));
        setVelocity(to.x, to.y, to.z);
        if (targetPos != null && getEntityPos().distanceTo(dest) < 1.2) {
            getEntityWorld().breakBlock(targetPos, true);
            targetPos = null;
        } else if (pickupTarget != null && getEntityPos().distanceTo(dest) < 1.2) {
            for (net.minecraft.entity.ItemEntity item : getEntityWorld().getEntitiesByType(
                    net.minecraft.util.TypeFilter.instanceOf(net.minecraft.entity.ItemEntity.class),
                    new net.minecraft.util.math.Box(pickupTarget.getX() - 1.5, pickupTarget.getY() - 1.5,
                            pickupTarget.getZ() - 1.5, pickupTarget.getX() + 1.5, pickupTarget.getY() + 1.5,
                            pickupTarget.getZ() + 1.5),
                    e -> !e.getStack().isEmpty())) {
                carried = item.getStack().copy();
                item.discard();
                break;
            }
            pickupTarget = null;
        } else if (!carried.isEmpty() && getEntityPos().distanceTo(dest) < 1.2) {
            depositCarried();
        } else if (!waypoints.isEmpty() && getEntityPos().distanceTo(dest) < 1.2) {
            waypointIndex++;
        }"""
    t = t.replace(old, new)
    helpers = """
    private java.util.List<BlockPos> stationWaypoints() {
        return getEntityWorld().getBlockEntity(stationPos) instanceof net.smartinfrastructure.blockentity.DroneStationBlockEntity be
                ? be.waypoints() : java.util.List.of();
    }

    /** Find a dropped item near the station (delivery pickup). */
    private BlockPos findItemPickup() {
        int r = scanRadius();
        net.minecraft.util.math.Box box = new net.minecraft.util.math.Box(
                stationPos.getX() - r - 0.5, stationPos.getY() - 4.0, stationPos.getZ() - r - 0.5,
                stationPos.getX() + r + 1.5, stationPos.getY() + 4.0, stationPos.getZ() + r + 1.5);
        for (net.minecraft.entity.ItemEntity item : getEntityWorld().getEntitiesByType(
                net.minecraft.util.TypeFilter.instanceOf(net.minecraft.entity.ItemEntity.class), box,
                e -> !e.getStack().isEmpty())) {
            return item.getBlockPos();
        }
        return null;
    }

    /** Deposit carried items into an adjacent chest, or drop them at the station. */
    private void depositCarried() {
        for (net.minecraft.util.math.Direction dir : net.minecraft.util.math.Direction.values()) {
            if (getEntityWorld().getBlockEntity(stationPos.offset(dir)) instanceof net.minecraft.inventory.Inventory inv) {
                for (int slot = 0; slot < inv.size(); slot++) {
                    if (inv.getStack(slot).isEmpty()) {
                        inv.setStack(slot, carried.copy());
                        inv.markDirty();
                        carried = net.minecraft.item.ItemStack.EMPTY;
                        return;
                    }
                }
            }
        }
        net.minecraft.entity.ItemEntity drop = new net.minecraft.entity.ItemEntity(
                getEntityWorld(), stationPos.getX() + 0.5, stationPos.getY() + 1.0, stationPos.getZ() + 0.5, carried.copy());
        getEntityWorld().spawnEntity(drop);
        carried = net.minecraft.item.ItemStack.EMPTY;
    }

"""
    marker = "    private BlockPos findOre() {"
    assert marker in t, p
    t = t.replace(marker, helpers + marker, 1)
    p.write_text(t)
    print("mining drone patched (yarn new api)", p)

def _patch_mojang_drone(p, t):
    t = t.replace("    private BlockPos targetPos;",
                  "    private BlockPos targetPos;\n    private BlockPos pickupTarget;\n"
                  "    private net.minecraft.world.item.ItemStack carried = net.minecraft.world.item.ItemStack.EMPTY;\n"
                  "    private int waypointIndex;", 1)
    old = """        Vec3 dest = targetPos != null
                ? new Vec3(targetPos.getX() + 0.5, targetPos.getY() + 1.5, targetPos.getZ() + 0.5)
                : new Vec3(stationPos.getX() + 0.5, stationPos.getY() + 1.5, stationPos.getZ() + 0.5);
        Vec3 to = dest.subtract(position()).normalize().scale(0.35 * net.smartinfrastructure.UpgradeTiers.speedMultiplier(upgradeTier()));
        setDeltaMovement(to.x, to.y, to.z);
        if (targetPos != null && position().distanceTo(dest) < 1.2) {
            level().destroyBlock(targetPos, true);
            targetPos = null;
        }"""
    assert old in t, p
    new = """        // Ore first, then item pickup (delivery), then carried-item deposit,
        // then waypoint patrol, then hover at the station.
        if (targetPos != null && !net.smartinfrastructure.OreBlocks.isOre(level().getBlockState(targetPos).getBlock())) {
            targetPos = null;
        }
        if (targetPos == null && ++scanCooldown % 20 == 0) {
            targetPos = findOre();
            if (targetPos == null) pickupTarget = findItemPickup();
        }
        if (targetPos != null) pickupTarget = null;
        java.util.List<BlockPos> waypoints = stationWaypoints();
        Vec3 dest;
        if (targetPos != null) {
            dest = new Vec3(targetPos.getX() + 0.5, targetPos.getY() + 1.5, targetPos.getZ() + 0.5);
        } else if (pickupTarget != null) {
            dest = new Vec3(pickupTarget.getX() + 0.5, pickupTarget.getY() + 1.0, pickupTarget.getZ() + 0.5);
        } else if (!carried.isEmpty()) {
            dest = new Vec3(stationPos.getX() + 0.5, stationPos.getY() + 1.5, stationPos.getZ() + 0.5);
        } else if (!waypoints.isEmpty()) {
            BlockPos wp = waypoints.get(waypointIndex % waypoints.size());
            dest = new Vec3(wp.getX() + 0.5, wp.getY() + 1.5, wp.getZ() + 0.5);
        } else {
            dest = new Vec3(stationPos.getX() + 0.5, stationPos.getY() + 1.5, stationPos.getZ() + 0.5);
        }
        Vec3 to = dest.subtract(position()).normalize().scale(0.35 * net.smartinfrastructure.UpgradeTiers.speedMultiplier(upgradeTier()));
        setDeltaMovement(to.x, to.y, to.z);
        if (targetPos != null && position().distanceTo(dest) < 1.2) {
            level().destroyBlock(targetPos, true);
            targetPos = null;
        } else if (pickupTarget != null && position().distanceTo(dest) < 1.2) {
            for (net.minecraft.world.entity.item.ItemEntity item : level().getEntities(
                    net.minecraft.world.entity.EntityTypeTest.forClass(net.minecraft.world.entity.item.ItemEntity.class),
                    new net.minecraft.world.phys.AABB(pickupTarget.getX() - 1.5, pickupTarget.getY() - 1.5,
                            pickupTarget.getZ() - 1.5, pickupTarget.getX() + 1.5, pickupTarget.getY() + 1.5,
                            pickupTarget.getZ() + 1.5),
                    e -> !e.getItem().isEmpty())) {
                carried = e.getItem().copy();
                item.discard();
                break;
            }
            pickupTarget = null;
        } else if (!carried.isEmpty() && position().distanceTo(dest) < 1.2) {
            depositCarried();
        } else if (!waypoints.isEmpty() && position().distanceTo(dest) < 1.2) {
            waypointIndex++;
        }"""
    t = t.replace(old, new)
    helpers = """
    private java.util.List<BlockPos> stationWaypoints() {
        return level().getBlockEntity(stationPos) instanceof net.smartinfrastructure.blockentity.DroneStationBlockEntity be
                ? be.waypoints() : java.util.List.of();
    }

    /** Find a dropped item near the station (delivery pickup). */
    private BlockPos findItemPickup() {
        int r = scanRadius();
        net.minecraft.world.phys.AABB box = new net.minecraft.world.phys.AABB(
                stationPos.getX() - r - 0.5, stationPos.getY() - 4.0, stationPos.getZ() - r - 0.5,
                stationPos.getX() + r + 1.5, stationPos.getY() + 4.0, stationPos.getZ() + r + 1.5);
        for (net.minecraft.world.entity.item.ItemEntity item : level().getEntities(
                net.minecraft.world.entity.EntityTypeTest.forClass(net.minecraft.world.entity.item.ItemEntity.class),
                box, e -> !e.getItem().isEmpty())) {
            return item.getBlockPos();
        }
        return null;
    }

    /** Deposit carried items into an adjacent chest, or drop them at the station. */
    private void depositCarried() {
        for (net.minecraft.core.Direction dir : net.minecraft.core.Direction.values()) {
            if (level().getBlockEntity(stationPos.relative(dir)) instanceof net.minecraft.world.Container container) {
                for (int slot = 0; slot < container.getContainerSize(); slot++) {
                    if (container.getItem(slot).isEmpty()) {
                        container.setItem(slot, carried.copy());
                        carried = net.minecraft.world.item.ItemStack.EMPTY;
                        return;
                    }
                }
            }
        }
        net.minecraft.world.entity.item.ItemEntity drop = new net.minecraft.world.entity.item.ItemEntity(
                level(), stationPos.getX() + 0.5, stationPos.getY() + 1.0, stationPos.getZ() + 0.5, carried.copy());
        level().addFreshEntity(drop);
        carried = net.minecraft.world.item.ItemStack.EMPTY;
    }

"""
    marker = "    private BlockPos findOre() {"
    assert marker in t, p
    t = t.replace(marker, helpers + marker, 1)
    p.write_text(t)
    print("mining drone patched (mojang)", p)

# ---------------------------------------------------------------- receiver load balancing
def patch_receiver(d):
    p = base(d) / "src/main/java/net/smartinfrastructure/blockentity/WirelessEnergyReceiverBlockEntity.java"
    t = p.read_text()
    if "Load balancing" in t:
        print("receiver already", d); return
    if is_mojang(p):
        old = """        for (net.minecraft.core.Direction dir : net.minecraft.core.Direction.values()) {
            if (level.getBlockEntity(pos.relative(dir)) instanceof SmartInfrastructureAPI.EnergyHandler handler) {
                handler.receiveEnergy(rate, false);
            }
        }"""
        assert old in t, d
        new = """        // Load balancing: split the channel rate evenly among adjacent storage.
        java.util.List<SmartInfrastructureAPI.EnergyHandler> targets = new java.util.ArrayList<>();
        for (net.minecraft.core.Direction dir : net.minecraft.core.Direction.values()) {
            if (level.getBlockEntity(pos.relative(dir)) instanceof SmartInfrastructureAPI.EnergyHandler handler) {
                targets.add(handler);
            }
        }
        if (targets.isEmpty()) return;
        int per = rate / targets.size();
        int remainder = rate % targets.size();
        for (int i = 0; i < targets.size(); i++) {
            targets.get(i).receiveEnergy(per + (i < remainder ? 1 : 0), false);
        }"""
    else:
        old = """        for (Direction dir : Direction.values()) {
            if (world.getBlockEntity(pos.offset(dir)) instanceof SmartInfrastructureAPI.EnergyHandler handler) {
                handler.receiveEnergy(rate, false);
            }
        }"""
        assert old in t, d
        new = """        // Load balancing: split the channel rate evenly among adjacent storage.
        java.util.List<SmartInfrastructureAPI.EnergyHandler> targets = new java.util.ArrayList<>();
        for (Direction dir : Direction.values()) {
            if (world.getBlockEntity(pos.offset(dir)) instanceof SmartInfrastructureAPI.EnergyHandler handler) {
                targets.add(handler);
            }
        }
        if (targets.isEmpty()) return;
        int per = rate / targets.size();
        int remainder = rate % targets.size();
        for (int i = 0; i < targets.size(); i++) {
            targets.get(i).receiveEnergy(per + (i < remainder ? 1 : 0), false);
        }"""
    p.write_text(t.replace(old, new))
    print("receiver patched", d)

# ---------------------------------------------------------------- blackout smart light
def patch_smart_light(d):
    p = base(d) / "src/main/java/net/smartinfrastructure/block/SmartLightBlock.java"
    t = p.read_text()
    if "hasPower" in t:
        print("smart light already", d); return
    if is_mojang(p):
        old = """    public InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (!level.isClientSide()) {
            level.setBlock(pos, state.setValue(POWERED, !state.getValue(POWERED)), 3);
        }
        return InteractionResult.SUCCESS;
    }"""
        if old not in t:
            old = """    public InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (!level.isClientSide()) {
            level.setBlock(pos, state.setValue(POWERED, !state.getValue(POWERED)), 3);
        }
        return new InteractionResult.Success(InteractionResult.SwingSource.PREDICTED, InteractionResult.ItemContext.DEFAULT);
    }"""
        assert old in t, d
        ret = "        return new InteractionResult.Success(InteractionResult.SwingSource.PREDICTED, InteractionResult.ItemContext.DEFAULT);" if "new InteractionResult.Success" in old else "        return InteractionResult.SUCCESS;"
        new = f"""    public InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {{
        if (!level.isClientSide()) {{
            boolean next = !state.getValue(POWERED);
            if (next && !hasPower(level, pos)) return InteractionResult.FAIL; // blackout: grid empty
            level.setBlock(pos, state.setValue(POWERED, next), 3);
        }}
{ret}
    }}

    /** Blackout check: lights stay off while adjacent energy storage is empty. */
    private static boolean hasPower(Level level, BlockPos pos) {{
        boolean foundStorage = false;
        for (net.minecraft.core.Direction dir : net.minecraft.core.Direction.values()) {{
            if (level.getBlockEntity(pos.relative(dir)) instanceof net.smartinfrastructure.blockentity.EnergyStorageBlockEntity storage) {{
                foundStorage = true;
                if (storage.energy() > 0) return true;
            }}
        }}
        return !foundStorage; // no storage adjacent: standalone toggle
    }}"""
        p.write_text(t.replace(old, new))
    else:
        old = """    public ActionResult onUse(BlockState state, World world, BlockPos pos, PlayerEntity player, net.minecraft.util.hit.BlockHitResult hit) {
        if (!world.isClient) {
            BlockState updated = state.with(POWERED, !state.get(POWERED));
            world.setBlockState(pos, updated, 3);
        }
        return ActionResult.SUCCESS;
    }"""
        if old not in t:
            old = """    public ActionResult onUse(BlockState state, World world, BlockPos pos, PlayerEntity player, net.minecraft.util.hit.BlockHitResult hit) {
        if (!world.isClient()) {
            BlockState updated = state.with(POWERED, !state.get(POWERED));
            world.setBlockState(pos, updated, 3);
        }
        return ActionResult.SUCCESS;
    }"""
        assert old in t, d
        guard = "if (!world.isClient())" if "if (!world.isClient())" in old else "if (!world.isClient)"
        new = f"""    public ActionResult onUse(BlockState state, World world, BlockPos pos, PlayerEntity player, net.minecraft.util.hit.BlockHitResult hit) {{
        {guard} {{
            boolean next = !state.get(POWERED);
            if (next && !hasPower(world, pos)) return ActionResult.FAIL; // blackout: grid empty
            world.setBlockState(pos, state.with(POWERED, next), 3);
        }}
        return ActionResult.SUCCESS;
    }}

    /** Blackout check: lights stay off while adjacent energy storage is empty. */
    private static boolean hasPower(World world, BlockPos pos) {{
        boolean foundStorage = false;
        for (net.minecraft.util.math.Direction dir : net.minecraft.util.math.Direction.values()) {{
            if (world.getBlockEntity(pos.offset(dir)) instanceof net.smartinfrastructure.blockentity.EnergyStorageBlockEntity storage) {{
                foundStorage = true;
                if (storage.energy() > 0) return true;
            }}
        }}
        return !foundStorage; // no storage adjacent: standalone toggle
    }}"""
        p.write_text(t.replace(old, new))
    print("smart light patched", d)

# ---------------------------------------------------------------- KubeJS detection
def patch_kubejs(d):
    p = base(d) / "src/main/java/net/smartinfrastructure/ModIntegration.java"
    t = p.read_text()
    if "KUBEJS_PRESENT" in t:
        print("kubejs already", d); return
    t = t.replace("    public static boolean JEI_PRESENT;",
                  "    public static boolean JEI_PRESENT;\n    public static boolean KUBEJS_PRESENT;", 1)
    t = t.replace('            {"jei",',
                  '            {"kubejs", "KubeJS (scripting via vanilla registries by id)"},\n            {"jei",', 1)
    t = t.replace('                    case "jei" -> JEI_PRESENT = true;',
                  '                    case "kubejs" -> KUBEJS_PRESENT = true;\n                    case "jei" -> JEI_PRESENT = true;', 1)
    p.write_text(t)
    print("kubejs patched", d)

def main():
    for d in TREES:
        patch_station_be(d)
        patch_station_block(d)
        patch_mining_drone(d)
        patch_receiver(d)
        patch_smart_light(d)
        patch_kubejs(d)

if __name__ == "__main__":
    main()
