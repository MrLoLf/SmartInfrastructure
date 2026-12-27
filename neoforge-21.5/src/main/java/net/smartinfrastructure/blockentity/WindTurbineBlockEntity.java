package net.smartinfrastructure.blockentity;

import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.smartinfrastructure.SmartInfrastructure;

public class WindTurbineBlockEntity extends BlockEntity implements TickableBlockEntity, Upgradeable {
    private int upgradeTier;

    public WindTurbineBlockEntity(BlockPos pos, BlockState state) {
        super(SmartInfrastructure.WIND_TURBINE_BE.get(), pos, state);
    }

    @Override
    public void tick(Level level, BlockPos pos, BlockState state) {
        if (level.isClientSide()) return;
        int rate = level.isThundering() ? 40 : (level.isRaining() ? 25 : 10);
        int scaled = (int) (rate * net.smartinfrastructure.UpgradeTiers.generationMultiplier(upgradeTier));
        for (net.minecraft.core.Direction dir : net.minecraft.core.Direction.values()) {
            if (level.getBlockEntity(pos.relative(dir)) instanceof EnergyStorageBlockEntity storage) {
                storage.addEnergy(scaled);
            }
        }
    }

    @Override public int upgradeTier() { return upgradeTier; }
    @Override public void setUpgradeTier(int tier) { upgradeTier = net.smartinfrastructure.UpgradeTiers.clamp(tier); setChanged(); }

    @Override
    public void saveAdditional(CompoundTag tag, net.minecraft.core.HolderLookup.Provider provider) {
        super.saveAdditional(tag, provider);
        tag.putInt("upgrade_tier", upgradeTier);
    }

    @Override
    public void loadAdditional(CompoundTag tag, net.minecraft.core.HolderLookup.Provider provider) {
        super.loadAdditional(tag, provider);
        upgradeTier = net.smartinfrastructure.UpgradeTiers.clamp(tag.getInt("upgrade_tier").orElse(0));
    }
}
