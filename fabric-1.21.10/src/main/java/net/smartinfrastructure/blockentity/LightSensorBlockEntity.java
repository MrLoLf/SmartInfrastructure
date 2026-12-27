package net.smartinfrastructure.blockentity;

import net.minecraft.block.BlockState;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.smartinfrastructure.SmartInfrastructure;
import net.smartinfrastructure.block.LightSensorBlock;

public class LightSensorBlockEntity extends BlockEntity implements TickableBlockEntity {
    private int cooldown;

    public LightSensorBlockEntity(BlockPos pos, BlockState state) {
        super(SmartInfrastructure.LIGHT_SENSOR_BE, pos, state);
    }

    @Override
    public void tick(World world, BlockPos pos, BlockState state) {
        if (world.isClient()) return;
        if (++cooldown % 4 != 0) return;
        int light = world.getLightLevel(net.minecraft.world.LightType.BLOCK, pos.up());
        if (light != state.get(LightSensorBlock.SIGNAL)) {
            BlockState updated = state.with(LightSensorBlock.SIGNAL, light);
            world.setBlockState(pos, updated, 3);
        }
    }
}
