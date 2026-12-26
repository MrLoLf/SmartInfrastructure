package net.smartinfrastructure.entity;

import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

import java.util.Set;

public class MiningDroneEntity extends Entity {
    private static final Set<Block> ORES = Set.of(
            Blocks.DIAMOND_ORE, Blocks.DEEPSLATE_DIAMOND_ORE,
            Blocks.GOLD_ORE, Blocks.DEEPSLATE_GOLD_ORE,
            Blocks.IRON_ORE, Blocks.DEEPSLATE_IRON_ORE,
            Blocks.COAL_ORE, Blocks.DEEPSLATE_COAL_ORE,
            Blocks.REDSTONE_ORE, Blocks.DEEPSLATE_REDSTONE_ORE,
            Blocks.LAPIS_ORE, Blocks.DEEPSLATE_LAPIS_ORE,
            Blocks.EMERALD_ORE, Blocks.DEEPSLATE_EMERALD_ORE);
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

    @Override
    public void writeCustomDataToNbt(NbtCompound nbt) {
        nbt.putLong("station_pos", stationPos.asLong());
        if (targetPos != null) nbt.putLong("target_pos", targetPos.asLong());
    }

    @Override
    public void readCustomDataFromNbt(NbtCompound nbt) {
        if (nbt.contains("station_pos")) stationPos = BlockPos.fromLong(nbt.getLong("station_pos"));
        if (nbt.contains("target_pos")) targetPos = BlockPos.fromLong(nbt.getLong("target_pos"));
    }

    @Override
    public void tick() {
        super.tick();
        if (getWorld().isClient) return;
        if (!getWorld().getBlockState(stationPos).isOf(net.smartinfrastructure.SmartInfrastructure.DRONE_STATION)) {
            discard();
            return;
        }
        if (targetPos != null && !ORES.contains(getWorld().getBlockState(targetPos).getBlock())) targetPos = null;
        if (targetPos == null && ++scanCooldown % 20 == 0) {
            targetPos = findOre();
        }
        Vec3d dest = targetPos != null
                ? new Vec3d(targetPos.getX() + 0.5, targetPos.getY() + 1.5, targetPos.getZ() + 0.5)
                : new Vec3d(stationPos.getX() + 0.5, stationPos.getY() + 1.5, stationPos.getZ() + 0.5);
        Vec3d to = dest.subtract(getPos()).normalize().multiply(0.35);
        setVelocity(to.x, to.y, to.z);
        if (targetPos != null && getPos().distanceTo(dest) < 1.2) {
            getWorld().breakBlock(targetPos, true);
            targetPos = null;
        }
    }

    private BlockPos findOre() {
        BlockPos origin = stationPos;
        for (int dx = -SCAN_RADIUS; dx <= SCAN_RADIUS; dx++) {
            for (int dy = -8; dy <= 8; dy++) {
                for (int dz = -SCAN_RADIUS; dz <= SCAN_RADIUS; dz++) {
                    BlockPos p = origin.add(dx, dy, dz);
                    if (ORES.contains(getWorld().getBlockState(p).getBlock())) return p;
                }
            }
        }
        return null;
    }
}
