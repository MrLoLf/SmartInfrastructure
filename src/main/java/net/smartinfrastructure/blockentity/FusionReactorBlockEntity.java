package net.smartinfrastructure.blockentity;

import net.minecraft.block.BlockState;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.World;
import net.smartinfrastructure.SmartInfrastructure;

public class FusionReactorBlockEntity extends BlockEntity implements TickableBlockEntity {
    public static final int GENERATION_PER_TICK = 500;

    public FusionReactorBlockEntity(BlockPos pos, BlockState state) {
        super(SmartInfrastructure.FUSION_REACTOR_BE, pos, state);
    }

    @Override
    public void tick(World world, BlockPos pos, BlockState state) {
        if (world.isClient) return;
        for (Direction dir : Direction.values()) {
            if (world.getBlockEntity(pos.offset(dir)) instanceof EnergyStorageBlockEntity storage) {
                storage.addEnergy(GENERATION_PER_TICK);
            }
        }
    }
}
