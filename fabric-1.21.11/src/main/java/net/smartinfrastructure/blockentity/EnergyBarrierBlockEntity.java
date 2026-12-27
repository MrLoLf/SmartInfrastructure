package net.smartinfrastructure.blockentity;

import net.minecraft.block.BlockState;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.smartinfrastructure.SmartInfrastructure;
import net.smartinfrastructure.block.EnergyBarrierBlock;

public class EnergyBarrierBlockEntity extends BlockEntity implements TickableBlockEntity {
    private int cooldown;

    public EnergyBarrierBlockEntity(BlockPos pos, BlockState state) {
        super(SmartInfrastructure.ENERGY_BARRIER_BE, pos, state);
    }

    @Override
    public void tick(World world, BlockPos pos, BlockState state) {
        if (world.isClient()) return;
        if (++cooldown % 4 != 0) return;
        boolean powered = world.getReceivedRedstonePower(pos.down()) > 0;
        if (powered != state.get(EnergyBarrierBlock.POWERED)) {
            world.setBlockState(pos, state.with(EnergyBarrierBlock.POWERED, powered), 3);
        }
    }
}
