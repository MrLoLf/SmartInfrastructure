package net.smartinfrastructure.blockentity;

import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.smartinfrastructure.SmartInfrastructure;

public class EnergyStorageBlockEntity extends BlockEntity implements Upgradeable {
    public EnergyStorageBlockEntity(BlockPos pos, BlockState state) {
        super(SmartInfrastructure.ENERGY_STORAGE_BE.get(), pos, state);
    }

    protected EnergyStorageBlockEntity(net.minecraft.world.level.block.entity.BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    public static final int CAPACITY = net.smartinfrastructure.ModConfig.ENERGY_STORAGE_CAPACITY;
    private int energy;
    private int upgradeTier;

    public int energy() { return energy; }

    public int capacity() {
        return (int) (net.smartinfrastructure.ModConfig.ENERGY_STORAGE_CAPACITY * net.smartinfrastructure.UpgradeTiers.capacityMultiplier(upgradeTier));
    }

    public void addEnergy(int amount) {
        int before = energy;
        energy = Math.min(capacity(), energy + amount);
        if (energy != before) setChanged();
    }

    public int drainEnergy(int amount) {
        int drained = Math.min(amount, energy);
        if (drained > 0) { energy -= drained; setChanged(); }
        return drained;
    }

    @Override public int upgradeTier() { return upgradeTier; }
    @Override public void setUpgradeTier(int tier) { upgradeTier = net.smartinfrastructure.UpgradeTiers.clamp(tier); setChanged(); }

    @Override
    public void saveAdditional(CompoundTag tag, net.minecraft.core.HolderLookup.Provider provider) {
        super.saveAdditional(tag, provider);
        tag.putInt("energy", energy);
        tag.putInt("upgrade_tier", upgradeTier);
    }

    @Override
    public void loadAdditional(CompoundTag tag, net.minecraft.core.HolderLookup.Provider provider) {
        super.loadAdditional(tag, provider);
        energy = tag.getInt("energy");
        upgradeTier = net.smartinfrastructure.UpgradeTiers.clamp(tag.getInt("upgrade_tier"));
    }
}
