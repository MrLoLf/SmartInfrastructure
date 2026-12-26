package net.smartinfrastructure.blockentity;

import net.minecraft.block.BlockState;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.fluid.Fluids;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.World;
import net.smartinfrastructure.SmartInfrastructure;

/** Generates 30 FE/t while any neighbour contains water. */
public class WaterTurbineBlockEntity extends BlockEntity implements TickableBlockEntity {
    public static final int GENERATION_PER_TICK = 30;

    public WaterTurbineBlockEntity(BlockPos pos, BlockState state) {
        super(SmartInfrastructure.WATER_TURBINE_BE, pos, state);
    }

    @Override
    public void tick(World world, BlockPos pos, BlockState state) {
        if (world.isClient) return;
        boolean hasWater = false;
        for (Direction dir : Direction.values()) {
            if (world.getFluidState(pos.offset(dir)).getFluid() == Fluids.WATER) {
                hasWater = true;
                break;
            }
        }
        if (!hasWater) return;
        for (Direction dir : Direction.values()) {
            if (world.getBlockEntity(pos.offset(dir)) instanceof EnergyStorageBlockEntity storage) {
                storage.addEnergy(GENERATION_PER_TICK);
            }
        }
    }
}
