package net.smartinfrastructure.blockentity;

import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.smartinfrastructure.SmartInfrastructure;
import net.smartinfrastructure.api.SmartInfrastructureAPI;

public class WirelessEnergyReceiverBlockEntity extends BlockEntity implements TickableBlockEntity {
    public WirelessEnergyReceiverBlockEntity(BlockPos pos, BlockState state) {
        super(SmartInfrastructure.WIRELESS_ENERGY_RECEIVER_BE.get(), pos, state);
    }

    @Override
    public void tick(Level level, BlockPos pos, BlockState state) {
        if (level.isClientSide()) return;
        int rate = WirelessEnergyState.getChannel(state.getValue(net.smartinfrastructure.block.WirelessEnergyReceiverBlock.CHANNEL));
        if (rate <= 0) return;
        for (net.minecraft.core.Direction dir : net.minecraft.core.Direction.values()) {
            if (level.getBlockEntity(pos.relative(dir)) instanceof SmartInfrastructureAPI.EnergyHandler handler) {
                handler.receiveEnergy(rate, false);
            }
        }
    }
}
