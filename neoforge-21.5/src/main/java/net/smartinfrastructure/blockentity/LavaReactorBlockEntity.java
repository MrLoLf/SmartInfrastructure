package net.smartinfrastructure.blockentity;

import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.smartinfrastructure.SmartInfrastructure;

public class LavaReactorBlockEntity extends BlockEntity implements TickableBlockEntity, Upgradeable {
    public static final int GENERATION_PER_TICK = 50;
    private int upgradeTier;

    public LavaReactorBlockEntity(BlockPos pos, BlockState state) {
        super(SmartInfrastructure.LAVA_REACTOR_BE.get(), pos, state);
    }

    @Override
    public void tick(Level level, BlockPos pos, BlockState state) {
        if (level.isClientSide()) return;
        boolean hasLava = false;
        for (net.minecraft.core.Direction dir : net.minecraft.core.Direction.values()) {
            var block = level.getBlockState(pos.relative(dir)).getBlock();
            if (block == net.minecraft.world.level.block.Blocks.LAVA || block == net.minecraft.world.level.block.Blocks.LAVA_CAULDRON) {
                hasLava = true;
                break;
            }
        }
        if (!hasLava) return;
        int scaled = (int) (GENERATION_PER_TICK * net.smartinfrastructure.UpgradeTiers.generationMultiplier(upgradeTier));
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
