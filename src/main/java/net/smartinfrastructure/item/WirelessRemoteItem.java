package net.smartinfrastructure.item;

import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.Hand;
import net.minecraft.util.TypedActionResult;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.smartinfrastructure.block.WirelessReceiverBlock;
import net.smartinfrastructure.block.WirelessTransmitterBlock;
import net.smartinfrastructure.block.WirelessEnergyReceiverBlock;
import net.smartinfrastructure.block.WirelessEnergyTransmitterBlock;

/** Cycles the channel of a wireless transmitter/receiver (redstone or energy) on use. */
public class WirelessRemoteItem extends Item {
    public WirelessRemoteItem(Settings settings) {
        super(settings);
    }

    @Override
    public TypedActionResult<ItemStack> use(World world, PlayerEntity user, Hand hand) {
        if (!world.isClient) {
            HitResult hit = user.raycast(5.0, 0, false);
            if (hit instanceof BlockHitResult blockHit) {
                BlockPos pos = blockHit.getBlockPos();
                var state = world.getBlockState(pos);
                if (state.getBlock() instanceof WirelessTransmitterBlock) {
                    world.setBlockState(pos, state.with(WirelessTransmitterBlock.CHANNEL, (state.get(WirelessTransmitterBlock.CHANNEL) + 1) % 16), 3);
                    return TypedActionResult.success(user.getStackInHand(hand));
                }
                if (state.getBlock() instanceof WirelessReceiverBlock) {
                    world.setBlockState(pos, state.with(WirelessReceiverBlock.CHANNEL, (state.get(WirelessReceiverBlock.CHANNEL) + 1) % 16), 3);
                    return TypedActionResult.success(user.getStackInHand(hand));
                }
                if (state.getBlock() instanceof WirelessEnergyTransmitterBlock) {
                    world.setBlockState(pos, state.with(WirelessEnergyTransmitterBlock.CHANNEL, (state.get(WirelessEnergyTransmitterBlock.CHANNEL) + 1) % 16), 3);
                    return TypedActionResult.success(user.getStackInHand(hand));
                }
                if (state.getBlock() instanceof WirelessEnergyReceiverBlock) {
                    world.setBlockState(pos, state.with(WirelessEnergyReceiverBlock.CHANNEL, (state.get(WirelessEnergyReceiverBlock.CHANNEL) + 1) % 16), 3);
                    return TypedActionResult.success(user.getStackInHand(hand));
                }
            }
        }
        return TypedActionResult.pass(user.getStackInHand(hand));
    }
}
