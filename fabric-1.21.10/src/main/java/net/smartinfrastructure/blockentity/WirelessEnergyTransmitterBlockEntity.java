package net.smartinfrastructure.blockentity;

import net.minecraft.block.BlockState;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.World;
import net.smartinfrastructure.ModConfig;
import net.smartinfrastructure.SmartInfrastructure;
import net.smartinfrastructure.api.SmartInfrastructureAPI;
import net.smartinfrastructure.block.WirelessEnergyTransmitterBlock;

public class WirelessEnergyTransmitterBlockEntity extends BlockEntity implements TickableBlockEntity {
    public WirelessEnergyTransmitterBlockEntity(BlockPos pos, BlockState state) {
        super(SmartInfrastructure.WIRELESS_ENERGY_TRANSMITTER_BE, pos, state);
    }

    @Override
    public void tick(World world, BlockPos pos, BlockState state) {
        if (world.isClient()) return;
        int drained = 0;
        for (Direction dir : Direction.values()) {
            if (world.getBlockEntity(pos.offset(dir)) instanceof SmartInfrastructureAPI.EnergyHandler handler) {
                drained += handler.extractEnergy(ModConfig.WIRELESS_ENERGY_RATE, false);
            }
        }
        drained += net.smartinfrastructure.EnergyBridge.drainFromProviders(net.smartinfrastructure.ModConfig.WIRELESS_ENERGY_RATE);
        WirelessEnergyState.setChannel(state.get(WirelessEnergyTransmitterBlock.CHANNEL), drained);
    }
}
