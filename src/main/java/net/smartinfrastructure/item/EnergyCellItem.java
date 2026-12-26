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
import net.smartinfrastructure.ModConfig;
import net.smartinfrastructure.blockentity.EnergyStorageBlockEntity;

/** Portable energy cell: use on Energy Storage to add ModConfig.ENERGY_CELL_CHARGE FE. */
public class EnergyCellItem extends Item {
    public EnergyCellItem(Settings settings) {
        super(settings);
    }

    @Override
    public TypedActionResult<ItemStack> use(World world, PlayerEntity user, Hand hand) {
        if (!world.isClient) {
            HitResult hit = user.raycast(5.0, 0, false);
            if (hit instanceof BlockHitResult blockHit) {
                BlockPos pos = blockHit.getBlockPos();
                if (world.getBlockEntity(pos) instanceof EnergyStorageBlockEntity storage) {
                    storage.addEnergy(ModConfig.ENERGY_CELL_CHARGE);
                    if (!user.isCreative()) {
                        ItemStack stack = user.getStackInHand(hand);
                        stack.decrement(1);
                    }
                    return TypedActionResult.success(user.getStackInHand(hand));
                }
            }
        }
        return TypedActionResult.pass(user.getStackInHand(hand));
    }
}
