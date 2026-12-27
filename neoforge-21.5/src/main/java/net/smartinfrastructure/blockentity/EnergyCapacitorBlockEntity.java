package net.smartinfrastructure.blockentity;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.smartinfrastructure.SmartInfrastructure;

public class EnergyCapacitorBlockEntity extends EnergyStorageBlockEntity {
    public EnergyCapacitorBlockEntity(BlockPos pos, BlockState state) {
        super(SmartInfrastructure.ENERGY_CAPACITOR_BE.get(), pos, state);
    }

    @Override
    public int capacity() {
        return (int) (net.smartinfrastructure.ModConfig.ENERGY_CAPACITOR_CAPACITY * net.smartinfrastructure.UpgradeTiers.capacityMultiplier(upgradeTier()));
    }
}
