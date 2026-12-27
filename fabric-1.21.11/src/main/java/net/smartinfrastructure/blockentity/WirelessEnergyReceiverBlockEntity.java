package net.smartinfrastructure.blockentity;

import net.minecraft.block.BlockState;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.World;
import net.smartinfrastructure.SmartInfrastructure;
import net.smartinfrastructure.api.SmartInfrastructureAPI;
import net.smartinfrastructure.block.WirelessEnergyReceiverBlock;

public class WirelessEnergyReceiverBlockEntity extends BlockEntity implements TickableBlockEntity {
    public WirelessEnergyReceiverBlockEntity(BlockPos pos, BlockState state) {
        super(SmartInfrastructure.WIRELESS_ENERGY_RECEIVER_BE, pos, state);
    }

    @Override
    public void tick(World world, BlockPos pos, BlockState state) {
        if (world.isClient()) return;
        int rate = WirelessEnergyState.getChannel(state.get(WirelessEnergyReceiverBlock.CHANNEL));
        if (rate <= 0) return;
        // Load balancing: split the channel rate evenly among adjacent storage.
        java.util.List<SmartInfrastructureAPI.EnergyHandler> targets = new java.util.ArrayList<>();
        for (Direction dir : Direction.values()) {
            if (world.getBlockEntity(pos.offset(dir)) instanceof SmartInfrastructureAPI.EnergyHandler handler) {
                targets.add(handler);
            }
        }
        if (targets.isEmpty()) return;
        int per = rate / targets.size();
        int remainder = rate % targets.size();
        for (int i = 0; i < targets.size(); i++) {
            targets.get(i).receiveEnergy(per + (i < remainder ? 1 : 0), false);
        }
    }
}
