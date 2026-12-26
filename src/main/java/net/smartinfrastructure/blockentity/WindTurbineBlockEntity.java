package net.smartinfrastructure.blockentity;

import net.minecraft.block.BlockState;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.World;
import net.smartinfrastructure.SmartInfrastructure;

/** Weather-dependent generation: 40 FE/t thunder, 25 rain, 10 clear. */
public class WindTurbineBlockEntity extends BlockEntity implements TickableBlockEntity {
    public WindTurbineBlockEntity(BlockPos pos, BlockState state) {
        super(SmartInfrastructure.WIND_TURBINE_BE, pos, state);
    }

    @Override
    public void tick(World world, BlockPos pos, BlockState state) {
        if (world.isClient) return;
        int rate = world.isThundering() ? 40 : (world.isRaining() ? 25 : 10);
        for (Direction dir : Direction.values()) {
            if (world.getBlockEntity(pos.offset(dir)) instanceof EnergyStorageBlockEntity storage) {
                storage.addEnergy(rate);
            }
        }
    }
}
