package net.smartinfrastructure.blockentity;

import net.minecraft.block.BlockState;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.smartinfrastructure.SmartInfrastructure;

/** Breaks the block directly below every 40 ticks (except bedrock/air). */
public class MiningLaserBlockEntity extends BlockEntity implements TickableBlockEntity {
    public MiningLaserBlockEntity(BlockPos pos, BlockState state) {
        super(SmartInfrastructure.MINING_LASER_BE, pos, state);
    }

    @Override
    public void tick(World world, BlockPos pos, BlockState state) {
        if (world.isClient || world.getTime() % 40 != 0) return;
        BlockPos target = pos.down();
        var targetState = world.getBlockState(target);
        if (targetState.isAir() || targetState.getBlock() == net.minecraft.block.Blocks.BEDROCK) return;
        world.breakBlock(target, true);
    }
}
