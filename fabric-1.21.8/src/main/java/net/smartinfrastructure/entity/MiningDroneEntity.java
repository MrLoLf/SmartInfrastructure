package net.smartinfrastructure.entity;

import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

import java.util.Set;

public class MiningDroneEntity extends Entity {
    private static final int SCAN_RADIUS = net.smartinfrastructure.ModConfig.DRONE_SCAN_RADIUS;

    private BlockPos stationPos = BlockPos.ORIGIN;
    private BlockPos targetPos;
    private BlockPos pickupTarget;
    private net.minecraft.item.ItemStack carried = net.minecraft.item.ItemStack.EMPTY;
    private int waypointIndex;
    private int scanCooldown;

    public MiningDroneEntity(EntityType<?> type, World world) {
        super(type, world);
        this.noClip = true;
    }

    public static MiningDroneEntity create(EntityType<MiningDroneEntity> type, World world) {
        return new MiningDroneEntity(type, world);
    }

    public void setStationPos(BlockPos pos) { stationPos = pos; }

    @Override
    public void initDataTracker(net.minecraft.entity.data.DataTracker.Builder builder) {
    }

    public boolean damage(net.minecraft.server.world.ServerWorld world, net.minecraft.entity.damage.DamageSource source, float amount) {
        return false; // drones are invulnerable
    }

    protected void writeCustomData(net.minecraft.storage.WriteView view) {
        view.putLong("station_pos", stationPos.asLong());
        if (targetPos != null) view.putLong("target_pos", targetPos.asLong());
    }

    @Override
    protected void readCustomData(net.minecraft.storage.ReadView view) {
        view.getOptionalLong("station_pos").ifPresent(v -> stationPos = BlockPos.fromLong(v));
        view.getOptionalLong("target_pos").ifPresent(v -> targetPos = BlockPos.fromLong(v));
    }

    @Override
    public void tick() {
        super.tick();
        if (getWorld().isClient) return;
        if (!getWorld().getBlockState(stationPos).isOf(net.smartinfrastructure.SmartInfrastructure.DRONE_STATION)) {
            discard();
            return;
        }
        if (targetPos != null && !net.smartinfrastructure.OreBlocks.isOre(getWorld().getBlockState(targetPos).getBlock())) targetPos = null;
        if (targetPos == null && ++scanCooldown % 20 == 0) {
            targetPos = findOre();
        }
        // Ore first, then item pickup (delivery), then carried-item deposit,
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
        }
    }

    private int upgradeTier() {
        return getWorld().getBlockEntity(stationPos) instanceof net.smartinfrastructure.blockentity.DroneStationBlockEntity be ? be.upgradeTier() : 0;
    }

    private boolean isUpgraded() {
        return getWorld().getBlockEntity(stationPos) instanceof net.smartinfrastructure.blockentity.DroneStationBlockEntity be && be.upgraded();
    }

    private int scanRadius() {
        return (int) (net.smartinfrastructure.ModConfig.DRONE_SCAN_RADIUS * net.smartinfrastructure.UpgradeTiers.rangeMultiplier(upgradeTier()));
    }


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
                getWorld(), stationPos.getX() + 0.5, stationPos.getY() + 1.0, stationPos.getZ() + 0.5, carried.copy());
        getWorld().spawnEntity(drop);
        carried = net.minecraft.item.ItemStack.EMPTY;
    }

    private BlockPos findOre() {
        BlockPos origin = stationPos;
        BlockPos best = null;
        int bestPriority = 0;
        for (int dx = -scanRadius(); dx <= scanRadius(); dx++) {
            for (int dy = -8; dy <= 8; dy++) {
                for (int dz = -scanRadius(); dz <= scanRadius(); dz++) {
                    BlockPos p = origin.add(dx, dy, dz);
                    int priority = orePriority(getWorld().getBlockState(p).getBlock());
                    if (priority > bestPriority) { bestPriority = priority; best = p; }
                }
            }
        }
        return best;
    }

    /** Ore value priority: diamond > debris > gold > emerald > iron > redstone/lapis > coal/quartz. */
    private static int orePriority(net.minecraft.block.Block block) {
        if (block == net.minecraft.block.Blocks.DIAMOND_ORE || block == net.minecraft.block.Blocks.DEEPSLATE_DIAMOND_ORE) return 100;
        if (block == net.minecraft.block.Blocks.ANCIENT_DEBRIS) return 90;
        if (block == net.minecraft.block.Blocks.GOLD_ORE || block == net.minecraft.block.Blocks.DEEPSLATE_GOLD_ORE
                || block == net.minecraft.block.Blocks.NETHER_GOLD_ORE) return 80;
        if (block == net.minecraft.block.Blocks.EMERALD_ORE || block == net.minecraft.block.Blocks.DEEPSLATE_EMERALD_ORE) return 70;
        if (block == net.minecraft.block.Blocks.IRON_ORE || block == net.minecraft.block.Blocks.DEEPSLATE_IRON_ORE) return 40;
        if (block == net.minecraft.block.Blocks.REDSTONE_ORE || block == net.minecraft.block.Blocks.DEEPSLATE_REDSTONE_ORE
                || block == net.minecraft.block.Blocks.LAPIS_ORE || block == net.minecraft.block.Blocks.DEEPSLATE_LAPIS_ORE) return 25;
        if (block == net.minecraft.block.Blocks.COAL_ORE || block == net.minecraft.block.Blocks.DEEPSLATE_COAL_ORE
                || block == net.minecraft.block.Blocks.NETHER_QUARTZ_ORE) return 15;
        return net.smartinfrastructure.OreBlocks.isOre(block) ? 10 : 0;
    }

}
