package net.smartinfrastructure.item;

import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.Hand;
import net.minecraft.util.TypedActionResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.smartinfrastructure.entity.TntEntityHelper;

/** Explosive mining charge: use to ignite a TNT charge above the player. */
public class ExplosiveMiningChargeItem extends Item {
    public ExplosiveMiningChargeItem(Settings settings) {
        super(settings);
    }

    @Override
    public TypedActionResult<ItemStack> use(World world, PlayerEntity user, Hand hand) {
        if (!world.isClient) {
            BlockPos pos = user.getBlockPos();
            TntEntityHelper.spawn(world, pos.up(), user);
            if (!user.isCreative()) {
                user.getStackInHand(hand).decrement(1);
            }
        }
        return TypedActionResult.success(user.getStackInHand(hand));
    }
}
