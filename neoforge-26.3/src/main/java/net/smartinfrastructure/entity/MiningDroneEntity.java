package net.smartinfrastructure.entity;

import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.smartinfrastructure.OreBlocks;
import net.smartinfrastructure.SmartInfrastructure;

public class MiningDroneEntity extends Entity {
    private BlockPos stationPos = BlockPos.ZERO;
    private BlockPos targetPos;
    private BlockPos pickupTarget;
    private net.minecraft.world.item.ItemStack carried = net.minecraft.world.item.ItemStack.EMPTY;
    private int waypointIndex;
    private int scanCooldown;

    public MiningDroneEntity(EntityType<?> type, Level level) {
        super(type, level);
        this.noPhysics = true;
    }

    public static MiningDroneEntity create(EntityType<MiningDroneEntity> type, Level level) {
        return new MiningDroneEntity(type, level);
    }

    public void setStationPos(BlockPos pos) { stationPos = pos; }

    private int upgradeTier() {
        return level().getBlockEntity(stationPos) instanceof net.smartinfrastructure.blockentity.DroneStationBlockEntity be ? be.upgradeTier() : 0;
    }

    private int scanRadius() {
        return (int) (net.smartinfrastructure.ModConfig.DRONE_SCAN_RADIUS * net.smartinfrastructure.UpgradeTiers.rangeMultiplier(upgradeTier()));
    }

    @Override
    protected void defineSynchedData(net.minecraft.network.syncher.SynchedEntityData.Builder builder) { }

    @Override
    public boolean hurtServer(net.minecraft.server.level.ServerLevel level, net.minecraft.world.damagesource.DamageSource source, float amount) {
        return false; // drones are invulnerable
    }

    @Override
    protected void readAdditionalSaveData(net.minecraft.world.level.storage.ValueInput input) {
        input.getLong("station_pos").ifPresent(v -> stationPos = BlockPos.of(v));
        input.getLong("target_pos").ifPresent(v -> targetPos = BlockPos.of(v));
    }

    @Override
    protected void addAdditionalSaveData(net.minecraft.world.level.storage.ValueOutput output) {
        output.putLong("station_pos", stationPos.asLong());
        if (targetPos != null) output.putLong("target_pos", targetPos.asLong());
    }

    @Override
    public void tick() {
        super.tick();
        if (level().isClientSide()) return;
        if (!level().getBlockState(stationPos).is(SmartInfrastructure.DRONE_STATION)) {
            discard();
            return;
        }
        if (targetPos != null && !OreBlocks.isOre(level().getBlockState(targetPos).getBlock())) targetPos = null;
        if (targetPos == null && ++scanCooldown % 20 == 0) {
            targetPos = findOre();
        }
        // Ore first, then item pickup (delivery), then carried-item deposit,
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
                    net.minecraft.world.level.entity.EntityTypeTest.forClass(net.minecraft.world.entity.item.ItemEntity.class),
                    new net.minecraft.world.phys.AABB(pickupTarget.getX() - 1.5, pickupTarget.getY() - 1.5,
                            pickupTarget.getZ() - 1.5, pickupTarget.getX() + 1.5, pickupTarget.getY() + 1.5,
                            pickupTarget.getZ() + 1.5),
                    e -> !e.getItem().isEmpty())) {
                carried = item.getItem().copy();
                item.discard();
                break;
            }
            pickupTarget = null;
        } else if (!carried.isEmpty() && position().distanceTo(dest) < 1.2) {
            depositCarried();
        } else if (!waypoints.isEmpty() && position().distanceTo(dest) < 1.2) {
            waypointIndex++;
        }
    }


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
                net.minecraft.world.level.entity.EntityTypeTest.forClass(net.minecraft.world.entity.item.ItemEntity.class),
                box, e -> !e.getItem().isEmpty())) {
            return item.blockPosition();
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

    private BlockPos findOre() {
        int r = scanRadius();
        BlockPos best = null;
        int bestPriority = 0;
        for (int dx = -r; dx <= r; dx++) {
            for (int dy = -8; dy <= 8; dy++) {
                for (int dz = -r; dz <= r; dz++) {
                    BlockPos p = stationPos.offset(dx, dy, dz);
                    int priority = orePriority(level().getBlockState(p).getBlock());
                    if (priority > bestPriority) { bestPriority = priority; best = p; }
                }
            }
        }
        return best;
    }

    /** Ore value priority: diamond > debris > gold > emerald > iron > redstone/lapis > coal/quartz. */
    private static int orePriority(net.minecraft.world.level.block.Block block) {
        if (block == net.minecraft.world.level.block.Blocks.DIAMOND_ORE || block == net.minecraft.world.level.block.Blocks.DEEPSLATE_DIAMOND_ORE) return 100;
        if (block == net.minecraft.world.level.block.Blocks.ANCIENT_DEBRIS) return 90;
        if (block == net.minecraft.world.level.block.Blocks.GOLD_ORE || block == net.minecraft.world.level.block.Blocks.DEEPSLATE_GOLD_ORE
                || block == net.minecraft.world.level.block.Blocks.NETHER_GOLD_ORE) return 80;
        if (block == net.minecraft.world.level.block.Blocks.EMERALD_ORE || block == net.minecraft.world.level.block.Blocks.DEEPSLATE_EMERALD_ORE) return 70;
        if (block == net.minecraft.world.level.block.Blocks.IRON_ORE || block == net.minecraft.world.level.block.Blocks.DEEPSLATE_IRON_ORE) return 40;
        if (block == net.minecraft.world.level.block.Blocks.REDSTONE_ORE || block == net.minecraft.world.level.block.Blocks.DEEPSLATE_REDSTONE_ORE
                || block == net.minecraft.world.level.block.Blocks.LAPIS_ORE || block == net.minecraft.world.level.block.Blocks.DEEPSLATE_LAPIS_ORE) return 25;
        if (block == net.minecraft.world.level.block.Blocks.COAL_ORE || block == net.minecraft.world.level.block.Blocks.DEEPSLATE_COAL_ORE
                || block == net.minecraft.world.level.block.Blocks.NETHER_QUARTZ_ORE) return 15;
        return net.smartinfrastructure.OreBlocks.isOre(block) ? 10 : 0;
    }

}
