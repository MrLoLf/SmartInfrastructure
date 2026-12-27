package net.smartinfrastructure.blockentity;

import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.World;
import net.smartinfrastructure.SmartInfrastructure;
import net.smartinfrastructure.block.MiningDrillBlock;

/** Breaks the block in facing direction every 20 ticks, then moves into it. */
public class MiningDrillBlockEntity extends BlockEntity implements TickableBlockEntity, Upgradeable {
    private int upgradeTier;
    public MiningDrillBlockEntity(BlockPos pos, BlockState state) {
        super(SmartInfrastructure.MINING_DRILL_BE, pos, state);
    }

    @Override
    public void tick(World world, BlockPos pos, BlockState state) {
        if (world.isClient || world.getTime() % Math.max(4, (int) (20 / net.smartinfrastructure.UpgradeTiers.speedMultiplier(upgradeTier))) != 0) return;
        Direction dir = state.get(MiningDrillBlock.FACING);
        BlockPos target = pos.offset(dir);
        var targetState = world.getBlockState(target);
        if (targetState.isAir() || targetState.getBlock() == Blocks.BEDROCK) return;
        world.breakBlock(target, true);
        world.setBlockState(target, state, 3);
        world.setBlockState(pos, Blocks.AIR.getDefaultState(), 3);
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
