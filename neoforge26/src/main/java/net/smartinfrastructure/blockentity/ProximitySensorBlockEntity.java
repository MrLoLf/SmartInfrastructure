package net.smartinfrastructure.blockentity;

import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.smartinfrastructure.SmartInfrastructure;

public class ProximitySensorBlockEntity extends BlockEntity implements TickableBlockEntity {
    public ProximitySensorBlockEntity(BlockPos pos, BlockState state) {
        super(SmartInfrastructure.PROXIMITY_SENSOR_BE.get(), pos, state);
    }

    private int cooldown;

    @Override
    public void tick(Level level, BlockPos pos, BlockState state) {
        if (level.isClientSide()) return;
        if (++cooldown % 4 != 0) return;
        int radius = net.smartinfrastructure.ModConfig.PROXIMITY_RADIUS;
        net.minecraft.world.phys.AABB box = new net.minecraft.world.phys.AABB(pos).inflate(radius);
        long players = 0;
        if (level instanceof net.minecraft.server.level.ServerLevel serverLevel) {
            players = serverLevel.getPlayers(p -> box.contains(p.getPosition(0))).size();
        }
        int signal = (int) Math.min(15, players * 5);
        if (signal != state.getValue(net.smartinfrastructure.block.ProximitySensorBlock.SIGNAL)) {
            level.setBlock(pos, state.setValue(net.smartinfrastructure.block.ProximitySensorBlock.SIGNAL, signal), 3);
        }
    }
}
