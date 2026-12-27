package net.smartinfrastructure.blockentity;

import net.minecraft.block.BlockState;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.smartinfrastructure.SmartInfrastructure;

/** Breaks the block directly below every 40 ticks (except bedrock/air). */
public class MiningLaserBlockEntity extends BlockEntity implements TickableBlockEntity, Upgradeable {
    private int upgradeTier;
    public MiningLaserBlockEntity(BlockPos pos, BlockState state) {
        super(SmartInfrastructure.MINING_LASER_BE, pos, state);
    }

    @Override
    public void tick(World world, BlockPos pos, BlockState state) {
        if (world.isClient()|| world.getTime() % Math.max(5, (int) (40 / net.smartinfrastructure.UpgradeTiers.speedMultiplier(upgradeTier))) != 0) return;
        BlockPos target = pos.down();
        var targetState = world.getBlockState(target);
        if (targetState.isAir() || targetState.getBlock() == net.minecraft.block.Blocks.BEDROCK) return;
        world.breakBlock(target, true);
    }
    @Override public int upgradeTier() { return upgradeTier; }
    @Override public void setUpgradeTier(int tier) { upgradeTier = net.smartinfrastructure.UpgradeTiers.clamp(tier); markDirty(); }
    @Override protected void writeData(net.minecraft.storage.WriteView view) {
        super.writeData(view);
        view.putInt("upgrade_tier", upgradeTier);
    }
    @Override protected void readData(net.minecraft.storage.ReadView view) {
        super.readData(view);
        upgradeTier = net.smartinfrastructure.UpgradeTiers.clamp(view.getInt("upgrade_tier", 0));
    }
}
