package net.smartinfrastructure.blockentity;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.CropBlock;
import net.minecraft.world.level.block.FarmlandBlock;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.smartinfrastructure.SmartInfrastructure;

import java.util.Set;

public class AutoFarmBlockEntity extends BlockEntity implements TickableBlockEntity {
    private static final Set<Block> CROPS = Set.of(Blocks.WHEAT, Blocks.POTATOES, Blocks.CARROTS);

    public AutoFarmBlockEntity(BlockPos pos, BlockState state) {
        super(SmartInfrastructure.AUTOFARM_BE.get(), pos, state);
    }

    @Override
    public void tick(Level level, BlockPos pos, BlockState state) {
        if (level.isClientSide() || level.getGameTime() % net.smartinfrastructure.ModConfig.AUTOFARM_TICK_INTERVAL != 0) return;
        int r = net.smartinfrastructure.ModConfig.AUTOFARM_RADIUS;
        for (int dx = -r; dx <= r; dx++) {
            for (int dy = -1; dy <= 1; dy++) {
                for (int dz = -r; dz <= r; dz++) {
                    BlockPos p = pos.offset(dx, dy, dz);
                    BlockState below = level.getBlockState(p.below());
                    BlockState at = level.getBlockState(p);
                    if (below.getBlock() instanceof FarmlandBlock && at.isAir()) {
                        level.setBlock(p, Blocks.WHEAT.defaultBlockState(), 3);
                    } else if (at.getBlock() instanceof CropBlock crop && CROPS.contains(at.getBlock())) {
                        if (at.getValue(CropBlock.AGE) >= crop.getMaxAge()) {
                            Block harvested = at.getBlock();
                            level.destroyBlock(p, true);
                            level.setBlock(p, harvested.defaultBlockState(), 3);
                        }
                    }
                }
            }
        }
    }
}
