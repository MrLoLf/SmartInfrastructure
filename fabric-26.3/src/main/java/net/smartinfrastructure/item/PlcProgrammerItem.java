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
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.smartinfrastructure.block.PlcControllerBlock;
import net.smartinfrastructure.blockentity.PlcControllerBlockEntity;
import net.smartinfrastructure.network.Payloads;

public class PlcProgrammerItem extends Item {
    public PlcProgrammerItem(Properties properties) { super(properties); }

    @Override
    public InteractionResult use(Level level, Player player, InteractionHand hand) {
        if (!level.isClientSide() && player instanceof net.minecraft.server.level.ServerPlayer serverPlayer) {
            HitResult hit = player.pick(5.0, 0, false);
            if (hit instanceof BlockHitResult blockHit) {
                BlockPos pos = blockHit.getBlockPos();
                if (level.getBlockState(pos).getBlock() instanceof PlcControllerBlock
                        && level.getBlockEntity(pos) instanceof PlcControllerBlockEntity be) {
                    ServerPlayNetworking.send(serverPlayer, Payloads.openPlcGui(pos, be.program()));
                    return new InteractionResult.Success(InteractionResult.SwingSource.PREDICTED, InteractionResult.ItemContext.DEFAULT);
                }
            }
        }
        return new InteractionResult.Pass();
    }
}
