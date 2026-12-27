package net.smartinfrastructure.blockentity;

import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.smartinfrastructure.SmartInfrastructure;

public class WirelessReceiverBlockEntity extends BlockEntity implements TickableBlockEntity {
    public WirelessReceiverBlockEntity(BlockPos pos, BlockState state) {
        super(SmartInfrastructure.WIRELESS_RECEIVER_BE.get(), pos, state);
    }

    private int cooldown;

    @Override
    public void tick(Level level, BlockPos pos, BlockState state) {
        if (level.isClientSide()) return;
        if (++cooldown % 4 != 0) return;
        int signal = WirelessNetworkState.getChannel(state.getValue(net.smartinfrastructure.block.WirelessReceiverBlock.CHANNEL));
        if (signal != state.getValue(net.smartinfrastructure.block.WirelessReceiverBlock.POWER)) {
            level.setBlock(pos, state.setValue(net.smartinfrastructure.block.WirelessReceiverBlock.POWER, signal), 3);
        }
    }
}
