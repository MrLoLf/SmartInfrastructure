package net.smartinfrastructure.blockentity;

import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.World;
import net.smartinfrastructure.SmartInfrastructure;
import net.smartinfrastructure.block.MiningDrillBlock;

/** Breaks the block in facing direction every 20 ticks, then moves into it. */
public class MiningDrillBlockEntity extends BlockEntity implements TickableBlockEntity {
    public MiningDrillBlockEntity(BlockPos pos, BlockState state) {
        super(SmartInfrastructure.MINING_DRILL_BE, pos, state);
    }

    @Override
    public void tick(World world, BlockPos pos, BlockState state) {
        if (world.isClient || world.getTime() % 20 != 0) return;
        Direction dir = state.get(MiningDrillBlock.FACING);
        BlockPos target = pos.offset(dir);
        var targetState = world.getBlockState(target);
        if (targetState.isAir() || targetState.getBlock() == Blocks.BEDROCK) return;
        world.breakBlock(target, true);
        world.setBlockState(target, state, 3);
        world.setBlockState(pos, Blocks.AIR.getDefaultState(), 3);
    }
}
