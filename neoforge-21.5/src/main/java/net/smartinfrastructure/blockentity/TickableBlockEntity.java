package net.smartinfrastructure.blockentity;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

public interface TickableBlockEntity {
    void tick(Level level, BlockPos pos, BlockState state);
}
