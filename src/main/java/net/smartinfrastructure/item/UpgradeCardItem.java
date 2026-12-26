package net.smartinfrastructure.item;

import net.minecraft.block.entity.BlockEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.Hand;
import net.minecraft.util.TypedActionResult;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.smartinfrastructure.blockentity.Upgradeable;
import net.smartinfrastructure.UpgradeTiers;

/**
 * Upgrade Card (tier 1..5): use on a supported block to raise it to this tier.
 * Supported: energy generators/storage, mining laser/drill, drone stations.
 */
public class UpgradeCardItem extends Item {
    private final int tier;

    public UpgradeCardItem(Settings settings, int tier) {
        super(settings);
        this.tier = UpgradeTiers.clamp(tier);
    }

    public int tier() { return tier; }

    @Override
    public TypedActionResult<ItemStack> use(World world, PlayerEntity user, Hand hand) {
        if (!world.isClient) {
            HitResult hit = user.raycast(5.0, 0, false);
            if (hit instanceof BlockHitResult blockHit) {
                BlockPos pos = blockHit.getBlockPos();
                BlockEntity be = world.getBlockEntity(pos);
                if (be instanceof Upgradeable upgradeable && tier > upgradeable.upgradeTier()) {
                    upgradeable.setUpgradeTier(tier);
                    if (!user.isCreative()) {
                        user.getStackInHand(hand).decrement(1);
                    }
                    return TypedActionResult.success(user.getStackInHand(hand));
                }
            }
        }
        return TypedActionResult.pass(user.getStackInHand(hand));
    }
}
