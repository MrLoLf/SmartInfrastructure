package net.smartinfrastructure.blockentity;

import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.smartinfrastructure.SmartInfrastructure;

public class SignalAmplifierBlockEntity extends BlockEntity implements TickableBlockEntity {
    public SignalAmplifierBlockEntity(BlockPos pos, BlockState state) {
        super(SmartInfrastructure.SIGNAL_AMPLIFIER_BE.get(), pos, state);
    }

    private int cooldown;

    @Override
    public void tick(Level level, BlockPos pos, BlockState state) {
        if (level.isClientSide()) return;
        if (++cooldown % 4 != 0) return;
        int input = RedstoneHelper.getReceivedRedstonePower(level, pos.below());
        int signal = Math.min(15, input + 4);
        if (signal != state.getValue(net.smartinfrastructure.block.SignalAmplifierBlock.SIGNAL)) {
            level.setBlock(pos, state.setValue(net.smartinfrastructure.block.SignalAmplifierBlock.SIGNAL, signal), 3);
        }
    }
}
