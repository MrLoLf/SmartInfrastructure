package net.smartinfrastructure.blockentity;

import net.minecraft.block.BlockState;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.smartinfrastructure.SmartInfrastructure;
import net.smartinfrastructure.block.RemoteTriggerBlock;

/** Pulse block: right-click sets signal 15, decays to 0 after 2 ticks. */
public class RemoteTriggerBlockEntity extends BlockEntity implements TickableBlockEntity {
    private int remaining;

    public RemoteTriggerBlockEntity(BlockPos pos, BlockState state) {
        super(SmartInfrastructure.REMOTE_TRIGGER_BE, pos, state);
    }

    public void pulse() {
        remaining = 2;
    }

    @Override
    public void tick(World world, BlockPos pos, BlockState state) {
        if (world.isClient()) return;
        if (state.get(RemoteTriggerBlock.SIGNAL) != 0 && --remaining <= 0) {
            world.setBlockState(pos, state.with(RemoteTriggerBlock.SIGNAL, 0), 3);
        }
    }
}
