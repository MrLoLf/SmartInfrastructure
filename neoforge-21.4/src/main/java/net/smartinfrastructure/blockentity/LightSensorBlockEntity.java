package net.smartinfrastructure.blockentity;

import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.smartinfrastructure.SmartInfrastructure;

public class LightSensorBlockEntity extends BlockEntity implements TickableBlockEntity {
    public LightSensorBlockEntity(BlockPos pos, BlockState state) {
        super(SmartInfrastructure.LIGHT_SENSOR_BE.get(), pos, state);
    }

    private int cooldown;

    @Override
    public void tick(Level level, BlockPos pos, BlockState state) {
        if (level.isClientSide()) return;
        if (++cooldown % 4 != 0) return;
        int light = level.getLightEngine().getRawBrightness(pos.above(), net.minecraft.world.level.LightLayer.BLOCK.ordinal());
        if (light != state.getValue(net.smartinfrastructure.block.LightSensorBlock.SIGNAL)) {
            level.setBlock(pos, state.setValue(net.smartinfrastructure.block.LightSensorBlock.SIGNAL, light), 3);
        }
    }
}
