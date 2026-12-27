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
    protected void saveAdditional(net.minecraft.world.level.storage.ValueOutput output) {
        super.saveAdditional(output);
        output.putInt("energy", energy);
        output.putInt("upgrade_tier", upgradeTier);
    }

    @Override
    protected void loadAdditional(net.minecraft.world.level.storage.ValueInput input) {
        super.loadAdditional(input);
        energy = input.getIntOr("energy", 0);
        upgradeTier = net.smartinfrastructure.UpgradeTiers.clamp(input.getIntOr("upgrade_tier", 0));
    }
}
