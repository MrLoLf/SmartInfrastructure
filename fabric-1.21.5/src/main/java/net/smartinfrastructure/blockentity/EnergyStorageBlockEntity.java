package net.smartinfrastructure.blockentity;

import net.minecraft.block.BlockState;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.util.math.BlockPos;
import net.smartinfrastructure.SmartInfrastructure;
import net.smartinfrastructure.api.SmartInfrastructureAPI;

public class EnergyStorageBlockEntity extends BlockEntity implements Upgradeable, SmartInfrastructureAPI.EnergyHandler {
    protected int upgradeTier;
    private int energy;

    public EnergyStorageBlockEntity(BlockPos pos, BlockState state) {
        super(SmartInfrastructure.ENERGY_STORAGE_BE, pos, state);
    }

    protected EnergyStorageBlockEntity(net.minecraft.block.entity.BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }


    // EnergyHandler / IEnergyStorage (NeoForge 21.x) interop: other mods can
    // read/write this storage via the loader energy API or SmartInfrastructureAPI.
    @Override public int receiveEnergy(int amount, boolean simulate) {
        if (simulate) return Math.min(amount, capacity() - energy);
        int before = energy;
        energy = Math.min(capacity(), energy + amount);
        if (energy != before) markDirty();
        return energy - before;
    }
    @Override public int extractEnergy(int amount, boolean simulate) {
        if (simulate) return Math.min(amount, energy);
        int drained = Math.min(amount, energy);
        if (drained > 0) {
            energy -= drained;
            markDirty();
        }
        return drained;
    }
    @Override public int getEnergyStored() { return energy; }
    @Override public int getMaxEnergyStored() { return capacity(); }
    @Override public boolean canExtract() { return true; }
    @Override public boolean canReceive() { return true; }

    public int energy() { return energy; }

    /** Storage capacity; subclasses (e.g. Energy Capacitor) override this. */
    public int capacity() { return net.smartinfrastructure.ModConfig.ENERGY_STORAGE_CAPACITY; }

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
        energy = nbt.getInt("energy").orElse(0);
        upgradeTier = net.smartinfrastructure.UpgradeTiers.clamp(nbt.getInt("upgrade_tier").orElse(0));
    }
    @Override public int upgradeTier() { return upgradeTier; }
    @Override public void setUpgradeTier(int tier) { upgradeTier = net.smartinfrastructure.UpgradeTiers.clamp(tier); markDirty(); }
}
