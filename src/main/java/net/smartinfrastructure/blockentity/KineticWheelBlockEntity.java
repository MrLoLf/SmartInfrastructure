package net.smartinfrastructure.blockentity;

import net.minecraft.block.BlockState;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.World;
import net.smartinfrastructure.SmartInfrastructure;

/** Kinetic wheel: 15 FE/t next to a wind/water turbine, otherwise 2 FE/t. */
public class KineticWheelBlockEntity extends BlockEntity implements TickableBlockEntity {
    public KineticWheelBlockEntity(BlockPos pos, BlockState state) {
        super(SmartInfrastructure.KINETIC_WHEEL_BE, pos, state);
    }

    @Override
    public void tick(World world, BlockPos pos, BlockState state) {
        if (world.isClient) return;
        boolean nearTurbine = false;
        for (Direction dir : Direction.values()) {
            var block = world.getBlockState(pos.offset(dir)).getBlock();
            if (block == SmartInfrastructure.WIND_TURBINE || block == SmartInfrastructure.WATER_TURBINE) {
                nearTurbine = true;
                break;
            }
        }
        int rate = nearTurbine ? 15 : 2;
        for (Direction dir : Direction.values()) {
            if (world.getBlockEntity(pos.offset(dir)) instanceof EnergyStorageBlockEntity storage) {
                storage.addEnergy(rate);
            }
        }
    }
}
