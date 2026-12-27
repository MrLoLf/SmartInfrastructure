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
        if (!WirelessNetworkState.loaded()) {
            WirelessNetworkState.load(net.fabricmc.loader.api.FabricLoader.getInstance().getConfigDir()
                    .resolve("smartinfrastructure_wireless.properties"));
        }
        int signal = world.getReceivedRedstonePower(pos.down());
        WirelessNetworkState.setChannel(state.get(WirelessTransmitterBlock.CHANNEL), signal);

    }
    @Override
    public void setWorld(World world) {
        super.setWorld(world);
        if (world != null && !world.isClient()) {
            BlockState state = world.getBlockState(getPos());
            if (state != null) WirelessNetworkState.registerTransmitter(state.get(WirelessTransmitterBlock.CHANNEL));
        }
    }

    @Override
    public void markRemoved() {
        try {
            BlockState state = getCachedState();
            if (state != null) WirelessNetworkState.unregisterTransmitter(state.get(WirelessTransmitterBlock.CHANNEL));
        } catch (Exception ignored) { }
        super.markRemoved();
    }
}
