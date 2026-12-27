package net.smartinfrastructure.blockentity;

import net.minecraft.block.BlockState;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.World;
import net.smartinfrastructure.SmartInfrastructure;

/** Kinetic wheel: 15 FE/t in flowing water, otherwise 2 FE/t. */
public class KineticWheelBlockEntity extends BlockEntity implements TickableBlockEntity, Upgradeable {
    private int upgradeTier;
    public KineticWheelBlockEntity(BlockPos pos, BlockState state) {
        super(SmartInfrastructure.KINETIC_WHEEL_BE, pos, state);
    }

    @Override
    public void tick(World world, BlockPos pos, BlockState state) {
        if (world.isClient()) return;
        boolean hasWater = false;
        for (Direction dir : Direction.values()) {
            if (world.getFluidState(pos.offset(dir)).getFluid()
                    == net.minecraft.fluid.Fluids.WATER) {
                hasWater = true;
                break;
            }
        }
        int rate = hasWater ? 15 : 2;
        for (Direction dir : Direction.values()) {
            if (world.getBlockEntity(pos.offset(dir)) instanceof EnergyStorageBlockEntity storage) {
                storage.addEnergy((int) (rate * net.smartinfrastructure.UpgradeTiers.generationMultiplier(upgradeTier)));
            }
        }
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
