package net.smartinfrastructure.blockentity;

import net.minecraft.block.BlockState;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.util.math.BlockPos;
import net.smartinfrastructure.SmartInfrastructure;

public class EnergyStorageBlockEntity extends BlockEntity implements Upgradeable {
    protected int upgradeTier;
    public static final int CAPACITY = net.smartinfrastructure.ModConfig.ENERGY_STORAGE_CAPACITY;
    private int energy;

    public EnergyStorageBlockEntity(BlockPos pos, BlockState state) {
        super(SmartInfrastructure.ENERGY_STORAGE_BE, pos, state);
    }

    protected EnergyStorageBlockEntity(net.minecraft.block.entity.BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    public int energy() { return energy; }

    /** Storage capacity; subclasses (e.g. Energy Capacitor) override this. */
    public int capacity() { return CAPACITY; }

    public void addEnergy(int amount) {
        int before = energy;
        energy = Math.min(capacity(), energy + amount);
        if (energy != before) markDirty();
    }

    /** Drains up to {@code amount} FE and returns the amount actually drained. */
    public int drainEnergy(int amount) {
        int drained = Math.min(amount, energy);
        if (drained > 0) {
            energy -= drained;
            markDirty();
        }
        return drained;
    }

    @Override
    public void writeNbt(NbtCompound nbt, net.minecraft.registry.RegistryWrapper.WrapperLookup registryLookup) {
        super.writeNbt(nbt, registryLookup);
        nbt.putInt("energy", energy);
        nbt.putInt("upgrade_tier", upgradeTier);
    }

    @Override
    public void readNbt(NbtCompound nbt, net.minecraft.registry.RegistryWrapper.WrapperLookup registryLookup) {
        super.readNbt(nbt, registryLookup);
        energy = nbt.getInt("energy");
        upgradeTier = net.smartinfrastructure.UpgradeTiers.clamp(nbt.getInt("upgrade_tier"));
    }
    @Override public int upgradeTier() { return upgradeTier; }
    @Override public void setUpgradeTier(int tier) { upgradeTier = net.smartinfrastructure.UpgradeTiers.clamp(tier); markDirty(); }
}
