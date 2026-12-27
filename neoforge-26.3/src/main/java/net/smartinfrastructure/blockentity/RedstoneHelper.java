package net.smartinfrastructure.blockentity;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

/** Strongest direct redstone signal received at {@code pos} (max over neighbouring blocks). */
public final class RedstoneHelper {
    private RedstoneHelper() { }

    public static int getReceivedRedstonePower(Level level, BlockPos pos) {
        int max = 0;
        for (Direction dir : Direction.values()) {
            BlockPos neighbour = pos.relative(dir);
            BlockState state = level.getBlockState(neighbour);
            max = Math.max(max, state.getDirectSignal(level, neighbour, dir.getOpposite()));
        }
        return max;
    }
}
