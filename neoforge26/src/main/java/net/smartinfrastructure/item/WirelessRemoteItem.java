package net.smartinfrastructure.item;

import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.smartinfrastructure.block.WirelessReceiverBlock;
import net.smartinfrastructure.block.WirelessTransmitterBlock;
import net.smartinfrastructure.block.WirelessEnergyReceiverBlock;
import net.smartinfrastructure.block.WirelessEnergyTransmitterBlock;

public class WirelessRemoteItem extends Item {
    public WirelessRemoteItem(Properties properties) { super(properties); }

    @Override
    public InteractionResult use(Level level, Player player, InteractionHand hand) {
        if (!level.isClientSide()) {
            HitResult hit = player.pick(5.0, 0, false);
            if (hit instanceof BlockHitResult blockHit) {
                BlockPos pos = blockHit.getBlockPos();
                var state = level.getBlockState(pos);
                if (state.getBlock() instanceof WirelessTransmitterBlock) {
                    level.setBlock(pos, state.setValue(WirelessTransmitterBlock.CHANNEL, (state.getValue(WirelessTransmitterBlock.CHANNEL) + 1) % 16), 3);
                    return new InteractionResult.Success(InteractionResult.SwingSource.PREDICTED, InteractionResult.ItemContext.DEFAULT);
                }
                if (state.getBlock() instanceof WirelessReceiverBlock) {
                    level.setBlock(pos, state.setValue(WirelessReceiverBlock.CHANNEL, (state.getValue(WirelessReceiverBlock.CHANNEL) + 1) % 16), 3);
                    return new InteractionResult.Success(InteractionResult.SwingSource.PREDICTED, InteractionResult.ItemContext.DEFAULT);
                }
                if (state.getBlock() instanceof WirelessEnergyTransmitterBlock) {
                    level.setBlock(pos, state.setValue(WirelessEnergyTransmitterBlock.CHANNEL, (state.getValue(WirelessEnergyTransmitterBlock.CHANNEL) + 1) % 16), 3);
                    return new InteractionResult.Success(InteractionResult.SwingSource.PREDICTED, InteractionResult.ItemContext.DEFAULT);
                }
                if (state.getBlock() instanceof WirelessEnergyReceiverBlock) {
                    level.setBlock(pos, state.setValue(WirelessEnergyReceiverBlock.CHANNEL, (state.getValue(WirelessEnergyReceiverBlock.CHANNEL) + 1) % 16), 3);
                    return new InteractionResult.Success(InteractionResult.SwingSource.PREDICTED, InteractionResult.ItemContext.DEFAULT);
                }
            }
        }
        return new InteractionResult.Pass();
    }
}
