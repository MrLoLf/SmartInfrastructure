package net.smartinfrastructure.blockentity;

import net.minecraft.block.BlockState;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.smartinfrastructure.OreBlocks;
import net.smartinfrastructure.SmartInfrastructure;
import net.smartinfrastructure.block.OreDetectorBlock;

public class OreDetectorBlockEntity extends BlockEntity implements TickableBlockEntity {
    private int cooldown;

    public OreDetectorBlockEntity(BlockPos pos, BlockState state) {
        super(SmartInfrastructure.ORE_DETECTOR_BE, pos, state);
    }

    @Override
    public void tick(World world, BlockPos pos, BlockState state) {
        if (world.isClient()) return;
        if (++cooldown % 20 != 0) return;
        int count = 0;
        for (int dx = -8; dx <= 8; dx++) {
            for (int dy = -8; dy <= 8; dy++) {
                for (int dz = -8; dz <= 8; dz++) {
                    if (OreBlocks.isOre(world.getBlockState(pos.add(dx, dy, dz)).getBlock())) count++;
                }
            }
        }
        int signal = (int) Math.min(15, count);
        if (signal != state.get(OreDetectorBlock.SIGNAL)) {
            world.setBlockState(pos, state.with(OreDetectorBlock.SIGNAL, signal), 3);
        }
    }
}
