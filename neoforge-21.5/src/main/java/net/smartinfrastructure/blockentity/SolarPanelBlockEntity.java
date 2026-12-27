package net.smartinfrastructure.blockentity;

import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.smartinfrastructure.SmartInfrastructure;

public class SolarPanelBlockEntity extends BlockEntity implements TickableBlockEntity, Upgradeable {
    private int upgradeTier;
    public SolarPanelBlockEntity(BlockPos pos, BlockState state) {
        super(SmartInfrastructure.SOLAR_PANEL_BE.get(), pos, state);
    }

    @Override
    public void tick(Level level, BlockPos pos, BlockState state) {
        if (level.isClientSide() || level.getGameTime() % 20 != 0) return;
        if (level.getLightEngine().getRawBrightness(pos.above(), net.minecraft.world.level.LightLayer.SKY.ordinal()) < 15) return;
        for (net.minecraft.core.Direction dir : net.minecraft.core.Direction.values()) {
            if (level.getBlockEntity(pos.relative(dir)) instanceof EnergyStorageBlockEntity storage) {
                storage.addEnergy((int) (20 * net.smartinfrastructure.UpgradeTiers.generationMultiplier(upgradeTier)));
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

// Sky check handled in tick override below
