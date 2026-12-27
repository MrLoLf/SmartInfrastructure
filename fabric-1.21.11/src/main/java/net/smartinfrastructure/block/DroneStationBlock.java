package net.smartinfrastructure.block;

import net.minecraft.block.BlockRenderType;

import net.minecraft.block.*;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.ActionResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.smartinfrastructure.SmartInfrastructure;
import net.smartinfrastructure.blockentity.DroneStationBlockEntity;
import net.smartinfrastructure.entity.MiningDroneEntity;

public class DroneStationBlock extends BlockWithEntity {

    @Override
    protected BlockRenderType getRenderType(BlockState state) {
        return BlockRenderType.MODEL;
    }
    public static final com.mojang.serialization.MapCodec<DroneStationBlock> CODEC = createCodec(settings -> new DroneStationBlock(settings));

    @Override
    protected com.mojang.serialization.MapCodec<? extends DroneStationBlock> getCodec() {
        return CODEC;
    }
    public DroneStationBlock() {
        this(Settings.create().registryKey(net.minecraft.registry.RegistryKey.<Block>of(net.minecraft.registry.RegistryKey.ofRegistry(net.minecraft.util.Identifier.of("minecraft", "block")), net.minecraft.util.Identifier.of("smartinfrastructure", "drone_station"))).hardness(3.5f).resistance(6.0f).nonOpaque());
    }

    public DroneStationBlock(AbstractBlock.Settings settings) {
        super(settings);
    }

    @Override
    public BlockEntity createBlockEntity(BlockPos pos, BlockState state) {
        return new DroneStationBlockEntity(pos, state);
    }

    @Override
    public ActionResult onUse(BlockState state, World world, BlockPos pos, PlayerEntity player, net.minecraft.util.hit.BlockHitResult hit) {
        if (!world.isClient()&& world instanceof ServerWorld serverWorld
                && world.getBlockEntity(pos) instanceof DroneStationBlockEntity be) {
            if (player.isSneaking()) {
                be.addWaypoint(player.getBlockPos());
                player.sendMessage(net.minecraft.text.Text.literal(
                        "Waypoint added (" + be.waypoints().size() + " total)"), false);
                return ActionResult.SUCCESS;
            }
            if (be.droneUuid() != null) {
                Entity droneEntity = serverWorld.getEntity(be.droneUuid());
                if (droneEntity != null) {
                    droneEntity.discard();
                }
                be.setDroneUuid(null);
            } else {
                MiningDroneEntity drone = new MiningDroneEntity(SmartInfrastructure.MINING_DRONE, serverWorld);
                drone.setStationPos(pos);
                drone.refreshPositionAndAngles(pos.getX() + 0.5, pos.getY() + 1.5, pos.getZ() + 0.5, 0, 0);
                serverWorld.spawnEntity(drone);
                be.setDroneUuid(drone.getUuid());
            }
        }
        return ActionResult.SUCCESS;
    }
}
