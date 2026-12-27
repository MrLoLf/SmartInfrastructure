package net.smartinfrastructure.blockentity;

import net.minecraft.block.BlockState;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.World;
import net.smartinfrastructure.SmartInfrastructure;

/** Generates 50 FE/t while any neighbour is lava (block or cauldron). */
public class LavaReactorBlockEntity extends BlockEntity implements TickableBlockEntity, Upgradeable {
    private int upgradeTier;
    public static final int GENERATION_PER_TICK = 50;

    public LavaReactorBlockEntity(BlockPos pos, BlockState state) {
        super(SmartInfrastructure.LAVA_REACTOR_BE, pos, state);
    }

    @Override
    public void tick(World world, BlockPos pos, BlockState state) {
        if (world.isClient) return;
        boolean hasLava = false;
        for (Direction dir : Direction.values()) {
            var block = world.getBlockState(pos.offset(dir)).getBlock();
            if (block == net.minecraft.block.Blocks.LAVA || block == net.minecraft.block.Blocks.LAVA_CAULDRON) {
                hasLava = true;
                break;
            }
        }
        if (!hasLava) return;
        for (Direction dir : Direction.values()) {
            if (world.getBlockEntity(pos.offset(dir)) instanceof EnergyStorageBlockEntity storage) {
                storage.addEnergy((int) (GENERATION_PER_TICK * net.smartinfrastructure.UpgradeTiers.generationMultiplier(upgradeTier)));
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
