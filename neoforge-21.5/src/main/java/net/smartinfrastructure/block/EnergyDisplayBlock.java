package net.smartinfrastructure.block;

import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.neoforged.neoforge.network.PacketDistributor;
import net.smartinfrastructure.blockentity.EnergyStorageBlockEntity;
import net.smartinfrastructure.network.Payloads;

public class EnergyDisplayBlock extends Block {
    public EnergyDisplayBlock() {
        this(net.minecraft.world.level.block.state.BlockBehaviour.Properties.of().setId(net.minecraft.resources.ResourceKey.create(net.minecraft.core.registries.Registries.BLOCK, net.minecraft.resources.ResourceLocation.fromNamespaceAndPath("smartinfrastructure", "energy_display"))).strength(1.0f, 3.0f).noCollission());
    }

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
            PacketDistributor.sendToPlayer(serverPlayer, new Payloads.OpenEnergyGuiPayload(energy, capacity));
        }
        return InteractionResult.SUCCESS;
    }
}
