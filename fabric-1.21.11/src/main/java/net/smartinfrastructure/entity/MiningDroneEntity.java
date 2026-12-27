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
        if (getEntityWorld().isClient()) return;
        if (!getEntityWorld().getBlockState(stationPos).isOf(net.smartinfrastructure.SmartInfrastructure.DRONE_STATION)) {
            discard();
            return;
        }
        if (targetPos != null && !net.smartinfrastructure.OreBlocks.isOre(getEntityWorld().getBlockState(targetPos).getBlock())) targetPos = null;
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
        }
    }

    private int upgradeTier() {
        return getEntityWorld().getBlockEntity(stationPos) instanceof net.smartinfrastructure.blockentity.DroneStationBlockEntity be ? be.upgradeTier() : 0;
    }

    private boolean isUpgraded() {
        return getEntityWorld().getBlockEntity(stationPos) instanceof net.smartinfrastructure.blockentity.DroneStationBlockEntity be && be.upgraded();
    }

    private int scanRadius() {
        return (int) (net.smartinfrastructure.ModConfig.DRONE_SCAN_RADIUS * net.smartinfrastructure.UpgradeTiers.rangeMultiplier(upgradeTier()));
    }

    private BlockPos findOre() {
        BlockPos origin = stationPos;
        BlockPos best = null;
        int bestPriority = 0;
        for (int dx = -scanRadius(); dx <= scanRadius(); dx++) {
            for (int dy = -8; dy <= 8; dy++) {
                for (int dz = -scanRadius(); dz <= scanRadius(); dz++) {
                    BlockPos p = origin.add(dx, dy, dz);
                    int priority = orePriority(getEntityWorld().getBlockState(p).getBlock());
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
