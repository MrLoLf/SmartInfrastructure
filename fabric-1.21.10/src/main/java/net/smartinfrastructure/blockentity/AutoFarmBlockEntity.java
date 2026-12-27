package net.smartinfrastructure.blockentity;

import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.CropBlock;
import net.minecraft.block.FarmlandBlock;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.smartinfrastructure.ModConfig;
import net.smartinfrastructure.SmartInfrastructure;

import java.util.Set;

/** Plants seeds on farmland and harvests mature crops within a radius. */
public class AutoFarmBlockEntity extends BlockEntity implements TickableBlockEntity {
        public AutoFarmBlockEntity(BlockPos pos, BlockState state) {
        super(SmartInfrastructure.AUTOFARM_BE, pos, state);
    }

    @Override
    public void tick(World world, BlockPos pos, BlockState state) {
        if (world.isClient()|| world.getTime() % ModConfig.AUTOFARM_TICK_INTERVAL != 0) return;
        int r = ModConfig.AUTOFARM_RADIUS;
        for (int dx = -r; dx <= r; dx++) {
            for (int dy = -1; dy <= 1; dy++) {
                for (int dz = -r; dz <= r; dz++) {
                    BlockPos p = pos.add(dx, dy, dz);
                    BlockState below = world.getBlockState(p.down());
                    BlockState at = world.getBlockState(p);
                    if (below.getBlock() instanceof FarmlandBlock && at.isAir()) {
                        world.setBlockState(p, net.minecraft.block.Blocks.WHEAT.getDefaultState(), 3);
                    } else if (at.getBlock() instanceof CropBlock crop) {
                        if (at.get(CropBlock.AGE) >= crop.getMaxAge()) {
                            Block harvested = at.getBlock();
                            world.breakBlock(p, true);
                            world.setBlockState(p, harvested.getDefaultState(), 3);
                        }
                    }
                }
            }
        }
    }
}
