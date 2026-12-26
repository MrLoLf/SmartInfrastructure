package net.smartinfrastructure.blockentity;

import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.smartinfrastructure.SmartInfrastructure;

public class ItemSensorBlockEntity extends BlockEntity implements TickableBlockEntity {
    public ItemSensorBlockEntity(BlockPos pos, BlockState state) {
        super(SmartInfrastructure.ITEM_SENSOR_BE.get(), pos, state);
    }

    private int cooldown;

    @Override
    public void tick(Level level, BlockPos pos, BlockState state) {
        if (level.isClientSide()) return;
        if (++cooldown % 4 != 0) return;
        int total = 0;
        for (net.minecraft.core.Direction dir : net.minecraft.core.Direction.values()) {
            if (level.getBlockEntity(pos.relative(dir)) instanceof net.minecraft.world.level.block.entity.ChestBlockEntity chest) {
                for (int slot = 0; slot < chest.getContainerSize(); slot++) {
                    net.minecraft.world.item.ItemStack s = chest.getItem(slot);
                    if (!s.isEmpty()) total += s.getCount();
                }
            }
        }
        int signal = (int) Math.min(15, total / 4);
        if (signal != state.getValue(net.smartinfrastructure.block.ItemSensorBlock.SIGNAL)) {
            level.setBlock(pos, state.setValue(net.smartinfrastructure.block.ItemSensorBlock.SIGNAL, signal), 3);
        }
    }
}
