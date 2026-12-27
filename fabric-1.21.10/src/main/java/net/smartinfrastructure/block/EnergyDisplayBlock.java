package net.smartinfrastructure.block;

import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.util.ActionResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.World;
import net.smartinfrastructure.blockentity.EnergyStorageBlockEntity;
import net.smartinfrastructure.network.Payloads;

public class EnergyDisplayBlock extends Block {
    public EnergyDisplayBlock() {
        super(Settings.create().registryKey(net.minecraft.registry.RegistryKey.<net.minecraft.block.Block>of(net.minecraft.registry.RegistryKey.ofRegistry(net.minecraft.util.Identifier.of("minecraft", "block")), net.minecraft.util.Identifier.of("smartinfrastructure", "energy_display"))).hardness(1.0f).resistance(3.0f).nonOpaque());
    }

    @Override
    public ActionResult onUse(BlockState state, World world, BlockPos pos, PlayerEntity player, net.minecraft.util.hit.BlockHitResult hit) {
        if (!world.isClient()&& player instanceof ServerPlayerEntity serverPlayer) {
            int energy = 0;
            int capacity = net.smartinfrastructure.ModConfig.ENERGY_STORAGE_CAPACITY;
            for (Direction dir : Direction.values()) {
                if (world.getBlockEntity(pos.offset(dir)) instanceof EnergyStorageBlockEntity storage) {
                    energy = storage.energy();
                    capacity = storage.capacity();
                    break;
                }
            }
            ServerPlayNetworking.send(serverPlayer, new Payloads.OpenEnergyGuiPayload(energy, capacity));
        }
        return ActionResult.SUCCESS;
    }
}
