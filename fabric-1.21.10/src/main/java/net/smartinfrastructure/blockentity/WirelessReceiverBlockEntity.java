package net.smartinfrastructure.blockentity;

import net.minecraft.block.BlockState;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.smartinfrastructure.SmartInfrastructure;
import net.smartinfrastructure.block.WirelessReceiverBlock;

public class WirelessReceiverBlockEntity extends BlockEntity implements TickableBlockEntity {
    private int cooldown;

    public WirelessReceiverBlockEntity(BlockPos pos, BlockState state) {
        super(SmartInfrastructure.WIRELESS_RECEIVER_BE, pos, state);
    }

    @Override
    public void tick(World world, BlockPos pos, BlockState state) {
        if (world.isClient()|| !(world instanceof ServerWorld)) return;
        if (++cooldown % 4 != 0) return;
        int signal = WirelessNetworkState.getChannel(state.get(WirelessReceiverBlock.CHANNEL));
        if (signal != state.get(WirelessReceiverBlock.POWER)) {
            BlockState updated = state.with(WirelessReceiverBlock.POWER, signal);
            world.setBlockState(pos, updated, 3);
        }
    }
}
