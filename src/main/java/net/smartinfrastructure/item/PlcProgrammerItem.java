package net.smartinfrastructure.item;

import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.util.Hand;
import net.minecraft.util.TypedActionResult;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.smartinfrastructure.block.PlcControllerBlock;
import net.smartinfrastructure.blockentity.PlcControllerBlockEntity;
import net.smartinfrastructure.network.Payloads;

/** Opens the PLC node editor GUI when used on a PLC Controller. */
public class PlcProgrammerItem extends Item {
    public PlcProgrammerItem(Settings settings) {
        super(settings);
    }

    @Override
    public TypedActionResult<ItemStack> use(World world, PlayerEntity user, Hand hand) {
        if (!world.isClient && user instanceof ServerPlayerEntity serverPlayer) {
            HitResult hit = user.raycast(5.0, 0, false);
            if (hit instanceof BlockHitResult blockHit) {
                BlockPos pos = blockHit.getBlockPos();
                if (world.getBlockState(pos).getBlock() instanceof PlcControllerBlock
                        && world.getBlockEntity(pos) instanceof PlcControllerBlockEntity be) {
                    ServerPlayNetworking.send(serverPlayer, Payloads.openPlcGui(pos, be.program()));
                    return TypedActionResult.success(user.getStackInHand(hand));
                }
            }
        }
        return TypedActionResult.pass(user.getStackInHand(hand));
    }
}
