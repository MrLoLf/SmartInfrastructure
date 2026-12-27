package net.smartinfrastructure.blockentity;

import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.smartinfrastructure.SmartInfrastructure;
import net.smartinfrastructure.api.SmartInfrastructureAPI;

public class WirelessEnergyTransmitterBlockEntity extends BlockEntity implements TickableBlockEntity {
    public WirelessEnergyTransmitterBlockEntity(BlockPos pos, BlockState state) {
        super(SmartInfrastructure.WIRELESS_ENERGY_TRANSMITTER_BE.get(), pos, state);
    }

    @Override
    public void tick(Level level, BlockPos pos, BlockState state) {
        if (level.isClientSide()) return;
        int drained = 0;
        for (net.minecraft.core.Direction dir : net.minecraft.core.Direction.values()) {
            if (level.getBlockEntity(pos.relative(dir)) instanceof SmartInfrastructureAPI.EnergyHandler handler) {
                drained += handler.extractEnergy(net.smartinfrastructure.ModConfig.WIRELESS_ENERGY_RATE, false);
            }
        }
        drained += net.smartinfrastructure.EnergyBridge.drainFromProviders(net.smartinfrastructure.ModConfig.WIRELESS_ENERGY_RATE);
        WirelessEnergyState.setChannel(state.getValue(net.smartinfrastructure.block.WirelessEnergyTransmitterBlock.CHANNEL), drained);
    }
}
