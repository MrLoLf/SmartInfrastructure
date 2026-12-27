package net.smartinfrastructure.blockentity;

import net.minecraft.block.BlockState;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.smartinfrastructure.SmartInfrastructure;
import net.smartinfrastructure.block.WeatherSensorBlock;

public class WeatherSensorBlockEntity extends BlockEntity implements TickableBlockEntity {
    private int cooldown;

    public WeatherSensorBlockEntity(BlockPos pos, BlockState state) {
        super(SmartInfrastructure.WEATHER_SENSOR_BE, pos, state);
    }

    @Override
    public void tick(World world, BlockPos pos, BlockState state) {
        if (world.isClient()) return;
        if (++cooldown % 20 != 0) return;
        int signal = world.isThundering() ? 15 : (world.isRaining() ? 8 : 0);
        if (signal != state.get(WeatherSensorBlock.SIGNAL)) {
            BlockState updated = state.with(WeatherSensorBlock.SIGNAL, signal);
            world.setBlockState(pos, updated, 3);
        }
    }
}
