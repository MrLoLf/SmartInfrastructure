package net.smartinfrastructure.blockentity;

import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.ChestBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.smartinfrastructure.SmartInfrastructure;

public class CoalReactorBlockEntity extends BlockEntity implements TickableBlockEntity, Upgradeable {
    public static final int FUEL_PER_COAL = 2400;
    public static final int GENERATION_PER_TICK = 10;
    private int fuel;
    private int upgradeTier;

    public CoalReactorBlockEntity(BlockPos pos, BlockState state) {
        super(SmartInfrastructure.COAL_REACTOR_BE.get(), pos, state);
    }

    @Override
    public void tick(Level level, BlockPos pos, BlockState state) {
        if (level.isClientSide()) return;
        if (fuel <= 0) {
            for (net.minecraft.core.Direction dir : net.minecraft.core.Direction.values()) {
                if (level.getBlockEntity(pos.relative(dir)) instanceof ChestBlockEntity chest) {
                    for (int slot = 0; slot < chest.getContainerSize(); slot++) {
                        if (chest.getItem(slot).getItem() == net.minecraft.world.item.Items.COAL
                                || chest.getItem(slot).getItem() == net.minecraft.world.item.Items.CHARCOAL) {
                            chest.removeItem(slot, 1);
                            fuel = FUEL_PER_COAL;
                            break;
                        }
                    }
                    if (fuel > 0) break;
                }
            }
        }
        if (fuel > 0) {
            fuel--;
            int scaled = (int) (GENERATION_PER_TICK * net.smartinfrastructure.UpgradeTiers.generationMultiplier(upgradeTier));
            for (net.minecraft.core.Direction dir : net.minecraft.core.Direction.values()) {
                if (level.getBlockEntity(pos.relative(dir)) instanceof EnergyStorageBlockEntity storage) {
                    storage.addEnergy(scaled);
                }
            }
        }
    }

    @Override public int upgradeTier() { return upgradeTier; }
    @Override public void setUpgradeTier(int tier) { upgradeTier = net.smartinfrastructure.UpgradeTiers.clamp(tier); setChanged(); }

    @Override
    public void saveAdditional(CompoundTag tag, net.minecraft.core.HolderLookup.Provider provider) {
        super.saveAdditional(tag, provider);
        tag.putInt("fuel", fuel);
        tag.putInt("upgrade_tier", upgradeTier);
    }

    @Override
    public void loadAdditional(CompoundTag tag, net.minecraft.core.HolderLookup.Provider provider) {
        super.loadAdditional(tag, provider);
        fuel = tag.getInt("fuel").orElse(0);
        upgradeTier = net.smartinfrastructure.UpgradeTiers.clamp(tag.getInt("upgrade_tier").orElse(0));
    }
}
