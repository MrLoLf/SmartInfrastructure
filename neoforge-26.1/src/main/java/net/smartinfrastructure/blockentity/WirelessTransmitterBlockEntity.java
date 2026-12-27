package net.smartinfrastructure.blockentity;

import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.smartinfrastructure.SmartInfrastructure;

public class WirelessTransmitterBlockEntity extends BlockEntity implements TickableBlockEntity {
    public WirelessTransmitterBlockEntity(BlockPos pos, BlockState state) {
        super(SmartInfrastructure.WIRELESS_TRANSMITTER_BE.get(), pos, state);
    }

    @Override
    public void tick(Level level, BlockPos pos, BlockState state) {
        if (level.isClientSide()) return;
        if (!WirelessNetworkState.loaded()) {
            WirelessNetworkState.load(net.neoforged.fml.loading.FMLPaths.CONFIGDIR.get()
                    .resolve("smartinfrastructure_wireless.properties"));
        }
        int signal = RedstoneHelper.getReceivedRedstonePower(level, pos.below());
        WirelessNetworkState.setChannel(state.getValue(net.smartinfrastructure.block.WirelessTransmitterBlock.CHANNEL), signal);

    }
    @Override
    public void setLevel(Level level) {
        super.setLevel(level);
        if (level != null && !level.isClientSide()) {
            BlockState state = level.getBlockState(getBlockPos());
            if (state != null) WirelessNetworkState.registerTransmitter(state.getValue(net.smartinfrastructure.block.WirelessTransmitterBlock.CHANNEL));
        }
    }

    @Override
    public void setRemoved() {
        try {
            BlockState state = getBlockState();
            if (state != null) WirelessNetworkState.unregisterTransmitter(state.getValue(net.smartinfrastructure.block.WirelessTransmitterBlock.CHANNEL));
        } catch (Exception ignored) { }
        super.setRemoved();
    }
}
