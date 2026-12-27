package net.smartinfrastructure.block;

import net.minecraft.world.level.block.RenderShape;

import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.smartinfrastructure.SmartInfrastructure;
import net.smartinfrastructure.blockentity.DroneStationBlockEntity;
import net.smartinfrastructure.entity.MiningDroneEntity;

public class DroneStationBlock extends BaseEntityBlock {

    @Override
    protected RenderShape getRenderShape(BlockState state) {
        return RenderShape.MODEL;
    }
    public static final com.mojang.serialization.MapCodec<DroneStationBlock> CODEC = simpleCodec(DroneStationBlock::new);

    public DroneStationBlock() {
        this(net.minecraft.world.level.block.state.BlockBehaviour.Properties.of().setId(net.minecraft.resources.ResourceKey.create(net.minecraft.core.registries.Registries.BLOCK, net.minecraft.resources.ResourceLocation.fromNamespaceAndPath("smartinfrastructure", "drone_station"))).strength(3.5f, 5.5f).noCollission());
    }

    public DroneStationBlock(net.minecraft.world.level.block.state.BlockBehaviour.Properties properties) {
        super(properties);
    }

    @Override
    protected com.mojang.serialization.MapCodec<? extends DroneStationBlock> codec() { return CODEC; }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new DroneStationBlockEntity(pos, state);
    }

    @Override
    public InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (!level.isClientSide() && level.getBlockEntity(pos) instanceof DroneStationBlockEntity be) {
            if (player.isCrouching()) {
                be.addWaypoint(player.blockPosition());
                player.displayClientMessage(net.minecraft.network.chat.Component.literal(
                        "Waypoint added (" + be.waypoints().size() + " total)"), false);
                return InteractionResult.SUCCESS;
            }
            if (be.droneUuid() != null) {
                Entity droneEntity = level instanceof net.minecraft.server.level.ServerLevel serverLevel ? serverLevel.getEntity(be.droneUuid()) : null;
                if (droneEntity != null) droneEntity.discard();
                be.setDroneUuid(null);
            } else {
                MiningDroneEntity drone = new MiningDroneEntity(SmartInfrastructure.MINING_DRONE.get(), level);
                drone.setStationPos(pos);
                drone.setPos(pos.getX() + 0.5, pos.getY() + 1.5, pos.getZ() + 0.5);
                level.addFreshEntity(drone);
                be.setDroneUuid(drone.getUUID());
            }
        }
        return InteractionResult.SUCCESS;
    }
}
