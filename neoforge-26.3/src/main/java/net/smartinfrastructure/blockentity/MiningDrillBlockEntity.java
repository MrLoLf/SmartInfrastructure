package net.smartinfrastructure.blockentity;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.smartinfrastructure.SmartInfrastructure;
import net.smartinfrastructure.block.MiningDrillBlock;

public class MiningDrillBlockEntity extends BlockEntity implements TickableBlockEntity, Upgradeable {
    private int upgradeTier;

    public MiningDrillBlockEntity(BlockPos pos, BlockState state) {
        super(SmartInfrastructure.MINING_DRILL_BE.get(), pos, state);
    }

    @Override
    public void tick(Level level, BlockPos pos, BlockState state) {
        if (level.isClientSide() || level.getGameTime() % Math.max(4, (int) (20 / net.smartinfrastructure.UpgradeTiers.speedMultiplier(upgradeTier))) != 0) return;
        Direction dir = state.getValue(MiningDrillBlock.FACING);
        BlockPos target = pos.relative(dir);
        BlockState targetState = level.getBlockState(target);
        if (targetState.isAir() || targetState.getBlock() == Blocks.BEDROCK) return;
        level.destroyBlock(target, true);
        level.setBlock(target, state, 3);
        level.setBlock(pos, Blocks.AIR.defaultBlockState(), 3);
    }

    @Override public int upgradeTier() { return upgradeTier; }
    @Override public void setUpgradeTier(int tier) { upgradeTier = net.smartinfrastructure.UpgradeTiers.clamp(tier); setChanged(); }

    @Override
    protected void saveAdditional(net.minecraft.world.level.storage.ValueOutput output) {
        super.saveAdditional(output);
        output.putInt("upgrade_tier", upgradeTier);
    }

    @Override
    protected void loadAdditional(net.minecraft.world.level.storage.ValueInput input) {
        super.loadAdditional(input);
        upgradeTier = net.smartinfrastructure.UpgradeTiers.clamp(input.getIntOr("upgrade_tier", 0));
    }
}
