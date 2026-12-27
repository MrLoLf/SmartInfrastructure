package net.smartinfrastructure.blockentity;

import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.smartinfrastructure.SmartInfrastructure;

public class RemoteTriggerBlockEntity extends BlockEntity implements TickableBlockEntity {
    public RemoteTriggerBlockEntity(BlockPos pos, BlockState state) {
        super(SmartInfrastructure.REMOTE_TRIGGER_BE.get(), pos, state);
    }

    private int remaining;

    public void pulse() { remaining = 2; }

    @Override
    public void tick(Level level, BlockPos pos, BlockState state) {
        if (level.isClientSide()) return;
        if (state.getValue(net.smartinfrastructure.block.RemoteTriggerBlock.SIGNAL) != 0 && --remaining <= 0) {
            level.setBlock(pos, state.setValue(net.smartinfrastructure.block.RemoteTriggerBlock.SIGNAL, 0), 3);
        }
    }
}
