package net.smartinfrastructure.blockentity;

import net.minecraft.block.BlockState;
import net.minecraft.util.math.BlockPos;
import net.smartinfrastructure.SmartInfrastructure;

/** Large energy storage (1M FE). Adjacent generators feed it like regular Energy Storage. */
public class EnergyCapacitorBlockEntity extends EnergyStorageBlockEntity {
    public EnergyCapacitorBlockEntity(BlockPos pos, BlockState state) {
        super(SmartInfrastructure.ENERGY_CAPACITOR_BE, pos, state);
    }

    @Override
    public int capacity() {
        return (int) (net.smartinfrastructure.ModConfig.ENERGY_CAPACITOR_CAPACITY * net.smartinfrastructure.UpgradeTiers.capacityMultiplier(upgradeTier));
    }
}
