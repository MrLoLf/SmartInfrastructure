package net.smartinfrastructure.blockentity;

import net.minecraft.block.BlockState;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.smartinfrastructure.SmartInfrastructure;
import net.smartinfrastructure.block.SignalAmplifierBlock;

public class SignalAmplifierBlockEntity extends BlockEntity implements TickableBlockEntity {
    private int cooldown;

    public SignalAmplifierBlockEntity(BlockPos pos, BlockState state) {
        super(SmartInfrastructure.SIGNAL_AMPLIFIER_BE, pos, state);
    }

    @Override
    public void tick(World world, BlockPos pos, BlockState state) {
        if (world.isClient()) return;
        if (++cooldown % 4 != 0) return;
        int input = world.getReceivedRedstonePower(pos.down());
        int signal = Math.min(15, input + 4);
        if (signal != state.get(SignalAmplifierBlock.SIGNAL)) {
            world.setBlockState(pos, state.with(SignalAmplifierBlock.SIGNAL, signal), 3);
        }
    }
}
