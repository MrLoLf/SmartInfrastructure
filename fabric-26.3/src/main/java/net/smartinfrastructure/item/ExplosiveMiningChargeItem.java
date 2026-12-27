package net.smartinfrastructure.item;

import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.smartinfrastructure.entity.TntEntityHelper;

public class ExplosiveMiningChargeItem extends Item {
    public ExplosiveMiningChargeItem(Properties properties) { super(properties); }

    @Override
    public InteractionResult use(Level level, Player player, InteractionHand hand) {
        if (!level.isClientSide()) {
            TntEntityHelper.spawn(level, player.getOnPos().above(), player);
            if (!player.isCreative()) player.getItemInHand(hand).shrink(1);
        }
        return new InteractionResult.Success(InteractionResult.SwingSource.PREDICTED, InteractionResult.ItemContext.DEFAULT);
    }
}
