package net.smartinfrastructure.item;

import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.smartinfrastructure.UpgradeTiers;
import net.smartinfrastructure.blockentity.Upgradeable;

/** Upgrade Card (tier 1..5): use on a supported block to raise it to this tier. */
public class UpgradeCardItem extends Item {
    private final int tier;

    public UpgradeCardItem(Properties properties, int tier) {
        super(properties);
        this.tier = UpgradeTiers.clamp(tier);
    }

    public int tier() { return tier; }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        if (!level.isClientSide()) {
            HitResult hit = player.pick(5.0, 0, false);
            if (hit instanceof BlockHitResult blockHit) {
                BlockPos pos = blockHit.getBlockPos();
                if (level.getBlockEntity(pos) instanceof Upgradeable upgradeable && tier > upgradeable.upgradeTier()) {
                    upgradeable.setUpgradeTier(tier);
                    if (!player.isCreative()) player.getItemInHand(hand).shrink(1);
                    return InteractionResultHolder.success(player.getItemInHand(hand));
                }
            }
        }
        return InteractionResultHolder.pass(player.getItemInHand(hand));
    }
}
