package net.smartinfrastructure.block;

import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.smartinfrastructure.blockentity.EnergyStorageBlockEntity;
import net.smartinfrastructure.network.Payloads;

public class EnergyDisplayBlock extends Block {

    public EnergyDisplayBlock(net.minecraft.world.level.block.state.BlockBehaviour.Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (!level.isClientSide() && player instanceof net.minecraft.server.level.ServerPlayer serverPlayer) {
            int energy = 0;
            int capacity = net.smartinfrastructure.ModConfig.ENERGY_STORAGE_CAPACITY;
            for (net.minecraft.core.Direction dir : net.minecraft.core.Direction.values()) {
                if (level.getBlockEntity(pos.relative(dir)) instanceof EnergyStorageBlockEntity storage) {
                    energy = storage.energy();
                    capacity = storage.capacity();
                    break;
                }
            }
            ServerPlayNetworking.send(serverPlayer, new Payloads.OpenEnergyGuiPayload(energy, capacity));
        }
        return new InteractionResult.Success(InteractionResult.SwingSource.PREDICTED, InteractionResult.ItemContext.DEFAULT);
    }
}
