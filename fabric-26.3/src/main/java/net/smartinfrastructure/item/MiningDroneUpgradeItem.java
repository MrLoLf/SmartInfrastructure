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
import net.smartinfrastructure.block.DroneStationBlock;
import net.smartinfrastructure.blockentity.DroneStationBlockEntity;

public class MiningDroneUpgradeItem extends Item {
    public MiningDroneUpgradeItem(Properties properties) { super(properties); }

    @Override
    public InteractionResult use(Level level, Player player, InteractionHand hand) {
        if (!level.isClientSide()) {
            HitResult hit = player.pick(5.0, 0, false);
            if (hit instanceof BlockHitResult blockHit) {
                BlockPos pos = blockHit.getBlockPos();
                if (level.getBlockState(pos).getBlock() instanceof DroneStationBlock
                        && level.getBlockEntity(pos) instanceof DroneStationBlockEntity be) {
                    be.setUpgraded(!be.upgraded());
                    return new InteractionResult.Success(InteractionResult.SwingSource.PREDICTED, InteractionResult.ItemContext.DEFAULT);
                }
            }
        }
        return new InteractionResult.Pass();
    }
}
