package net.smartinfrastructure.blockentity;

import net.minecraft.block.BlockState;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.smartinfrastructure.SmartInfrastructure;
import net.smartinfrastructure.block.WirelessTransmitterBlock;

public class WirelessTransmitterBlockEntity extends BlockEntity implements TickableBlockEntity {
    public WirelessTransmitterBlockEntity(BlockPos pos, BlockState state) {
        super(SmartInfrastructure.WIRELESS_TRANSMITTER_BE, pos, state);
    }

    @Override
    public void tick(World world, BlockPos pos, BlockState state) {
        if (world.isClient()|| !(world instanceof ServerWorld serverWorld)) return;
        int signal = world.getReceivedRedstonePower(pos.down());
        WirelessNetworkState.setChannel(state.get(WirelessTransmitterBlock.CHANNEL), signal);
    }
}
