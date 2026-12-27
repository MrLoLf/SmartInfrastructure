package net.smartinfrastructure.blockentity;

import net.minecraft.block.BlockState;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.entity.ChestBlockEntity;
import net.minecraft.item.Items;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.World;
import net.smartinfrastructure.SmartInfrastructure;

/** Burns coal/charcoal from adjacent chests: one coal = 2400 ticks of 10 FE/t. */
public class CoalReactorBlockEntity extends BlockEntity implements TickableBlockEntity, Upgradeable {
    public static final int FUEL_PER_COAL = 2400;
    public static final int GENERATION_PER_TICK = 10;
    private int fuel;
    private int upgradeTier;

    public CoalReactorBlockEntity(BlockPos pos, BlockState state) {
        super(SmartInfrastructure.COAL_REACTOR_BE, pos, state);
    }

    @Override
    public void tick(World world, BlockPos pos, BlockState state) {
        if (world.isClient()) return;
        if (fuel <= 0) {
            for (Direction dir : Direction.values()) {
                if (world.getBlockEntity(pos.offset(dir)) instanceof ChestBlockEntity chest) {
                    for (int slot = 0; slot < chest.size(); slot++) {
                        if (chest.getStack(slot).getItem() == Items.COAL || chest.getStack(slot).getItem() == Items.CHARCOAL) {
                            chest.removeStack(slot, 1);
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
            for (Direction dir : Direction.values()) {
                if (world.getBlockEntity(pos.offset(dir)) instanceof EnergyStorageBlockEntity storage) {
                    storage.addEnergy((int) (GENERATION_PER_TICK * net.smartinfrastructure.UpgradeTiers.generationMultiplier(upgradeTier)));
                }
            }
        }
    }

    @Override
    protected void writeData(net.minecraft.storage.WriteView view) {
        super.writeData(view);
        view.putInt("fuel", fuel);
        view.putInt("upgrade_tier", upgradeTier);
    }

    @Override
    protected void readData(net.minecraft.storage.ReadView view) {
        super.readData(view);
        fuel = view.getInt("fuel", 0);
        upgradeTier = net.smartinfrastructure.UpgradeTiers.clamp(view.getInt("upgrade_tier", 0));
    }
    @Override public int upgradeTier() { return upgradeTier; }
    @Override public void setUpgradeTier(int tier) { upgradeTier = net.smartinfrastructure.UpgradeTiers.clamp(tier); markDirty(); }
}
