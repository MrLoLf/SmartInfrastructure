package net.smartinfrastructure.item;

import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.util.Hand;
import net.minecraft.util.TypedActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.smartinfrastructure.SmartInfrastructure;
import net.smartinfrastructure.block.SmartDoorBlock;
import net.smartinfrastructure.block.SmartLightBlock;
import net.smartinfrastructure.network.Payloads;

public class RemoteTabletItem extends Item {
    public RemoteTabletItem(Settings settings) {
        super(settings);
    }

    @Override
    public TypedActionResult<ItemStack> use(World world, PlayerEntity user, Hand hand) {
        if (!world.isClient && user instanceof ServerPlayerEntity serverPlayer) {
            HitResult hit = user.raycast(6.0, 0, false);
            if (hit instanceof BlockHitResult blockHit) {
                BlockPos pos = blockHit.getBlockPos();
                if (world.getBlockState(pos).getBlock() instanceof SmartLightBlock) {
                    SmartLightBlock.toggle(world, pos);
                    return TypedActionResult.success(user.getStackInHand(hand));
                }
                if (world.getBlockState(pos).getBlock() instanceof SmartDoorBlock) {
                    SmartDoorBlock.toggle(world, pos);
                    return TypedActionResult.success(user.getStackInHand(hand));
                }
            }
            ServerPlayNetworking.send(serverPlayer, new Payloads.OpenTabletGuiPayload());
        }
        return TypedActionResult.success(user.getStackInHand(hand));
    }
}
