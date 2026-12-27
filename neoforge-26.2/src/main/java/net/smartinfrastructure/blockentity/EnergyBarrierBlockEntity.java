package net.smartinfrastructure.blockentity;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.smartinfrastructure.SmartInfrastructure;
import net.smartinfrastructure.block.EnergyBarrierBlock;

public class EnergyBarrierBlockEntity extends BlockEntity implements TickableBlockEntity {
    private int cooldown;

    public EnergyBarrierBlockEntity(BlockPos pos, BlockState state) {
        super(SmartInfrastructure.ENERGY_BARRIER_BE.get(), pos, state);
    }

    @Override
    public void tick(Level level, BlockPos pos, BlockState state) {
        if (level.isClientSide()) return;
        if (++cooldown % 4 != 0) return;
        boolean powered = RedstoneHelper.getReceivedRedstonePower(level, pos.below()) > 0;
        if (powered != state.getValue(EnergyBarrierBlock.POWERED)) {
            level.setBlock(pos, state.setValue(EnergyBarrierBlock.POWERED, powered), 3);
        }
    }
}
