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
import net.smartinfrastructure.block.DroneStationBlock;
import net.smartinfrastructure.blockentity.DroneStationBlockEntity;

/** Toggles the upgraded state of a Drone Station (faster drone, larger scan radius). */
public class MiningDroneUpgradeItem extends Item {
    public MiningDroneUpgradeItem(Settings settings) {
        super(settings);
    }

    @Override
    public TypedActionResult<ItemStack> use(World world, PlayerEntity user, Hand hand) {
        if (!world.isClient) {
            HitResult hit = user.raycast(5.0, 0, false);
            if (hit instanceof BlockHitResult blockHit) {
                BlockPos pos = blockHit.getBlockPos();
                if (world.getBlockState(pos).getBlock() instanceof DroneStationBlock
                        && world.getBlockEntity(pos) instanceof DroneStationBlockEntity be) {
                    be.setUpgraded(!be.upgraded());
                    return TypedActionResult.success(user.getStackInHand(hand));
                }
            }
        }
        return TypedActionResult.pass(user.getStackInHand(hand));
    }
}
