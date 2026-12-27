package net.smartinfrastructure.blockentity;

import net.minecraft.block.BlockState;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.World;
import net.smartinfrastructure.SmartInfrastructure;

public class SolarPanelBlockEntity extends BlockEntity implements TickableBlockEntity, Upgradeable {
    private int upgradeTier;
    public SolarPanelBlockEntity(BlockPos pos, BlockState state) {
        super(SmartInfrastructure.SOLAR_PANEL_BE, pos, state);
    }

    @Override
    public void tick(World world, BlockPos pos, BlockState state) {
        if (world.isClient || world.getTime() % 20 != 0) return;
        // Generate only when sky is visible (daylight approximation).
        if (!world.isSkyVisible(pos.up())) return;
        for (Direction dir : Direction.values()) {
            BlockPos neighbour = pos.offset(dir);
            if (world.getBlockEntity(neighbour) instanceof EnergyStorageBlockEntity storage) {
                storage.addEnergy((int) (20 * net.smartinfrastructure.UpgradeTiers.generationMultiplier(upgradeTier)));
            }
        }
    }
    @Override public int upgradeTier() { return upgradeTier; }
    @Override public void setUpgradeTier(int tier) { upgradeTier = net.smartinfrastructure.UpgradeTiers.clamp(tier); markDirty(); }
    @Override public void writeNbt(net.minecraft.nbt.NbtCompound nbt, net.minecraft.registry.RegistryWrapper.WrapperLookup registryLookup) {
        super.writeNbt(nbt, registryLookup);
        nbt.putInt("upgrade_tier", upgradeTier);
    }
    @Override public void readNbt(net.minecraft.nbt.NbtCompound nbt, net.minecraft.registry.RegistryWrapper.WrapperLookup registryLookup) {
        super.readNbt(nbt, registryLookup);
        upgradeTier = net.smartinfrastructure.UpgradeTiers.clamp(nbt.getInt("upgrade_tier").orElse(0));
    }
}
