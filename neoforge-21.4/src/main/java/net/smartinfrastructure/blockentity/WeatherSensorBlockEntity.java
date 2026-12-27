package net.smartinfrastructure.blockentity;

import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.smartinfrastructure.SmartInfrastructure;

public class WeatherSensorBlockEntity extends BlockEntity implements TickableBlockEntity {
    public WeatherSensorBlockEntity(BlockPos pos, BlockState state) {
        super(SmartInfrastructure.WEATHER_SENSOR_BE.get(), pos, state);
    }

    private int cooldown;

    @Override
    public void tick(Level level, BlockPos pos, BlockState state) {
        if (level.isClientSide()) return;
        if (++cooldown % 20 != 0) return;
        int signal = level.isThundering() ? 15 : (level.isRaining() ? 8 : 0);
        if (signal != state.getValue(net.smartinfrastructure.block.WeatherSensorBlock.SIGNAL)) {
            level.setBlock(pos, state.setValue(net.smartinfrastructure.block.WeatherSensorBlock.SIGNAL, signal), 3);
        }
    }
}
