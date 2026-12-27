package net.smartinfrastructure.blockentity;

import net.minecraft.block.BlockState;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.entity.ChestBlockEntity;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.World;
import net.smartinfrastructure.SmartInfrastructure;
import net.smartinfrastructure.block.ItemSensorBlock;

import java.util.List;

/** Outputs signal = min(15, total items in adjacent chests / 4). */
public class ItemSensorBlockEntity extends BlockEntity implements TickableBlockEntity {
    private int cooldown;

    public ItemSensorBlockEntity(BlockPos pos, BlockState state) {
        super(SmartInfrastructure.ITEM_SENSOR_BE, pos, state);
    }

    @Override
    public void tick(World world, BlockPos pos, BlockState state) {
        if (world.isClient()) return;
        if (++cooldown % 4 != 0) return;
        int total = 0;
        for (Direction dir : Direction.values()) {
            if (world.getBlockEntity(pos.offset(dir)) instanceof ChestBlockEntity chest) {
                for (int slot = 0; slot < chest.size(); slot++) {
                    net.minecraft.item.ItemStack s = chest.getStack(slot);
                    if (!s.isEmpty()) total += s.getCount();
                }
            }
        }
        int signal = (int) Math.min(15, total / 4);
        if (signal != state.get(ItemSensorBlock.SIGNAL)) {
            world.setBlockState(pos, state.with(ItemSensorBlock.SIGNAL, signal), 3);
        }
    }
}
