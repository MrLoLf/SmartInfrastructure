package net.smartinfrastructure.blockentity;

import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.smartinfrastructure.SmartInfrastructure;

public class OreDetectorBlockEntity extends BlockEntity implements TickableBlockEntity {
    public OreDetectorBlockEntity(BlockPos pos, BlockState state) {
        super(SmartInfrastructure.ORE_DETECTOR_BE.get(), pos, state);
    }

    private int cooldown;

    @Override
    public void tick(Level level, BlockPos pos, BlockState state) {
        if (level.isClientSide()) return;
        if (++cooldown % 20 != 0) return;
        int count = 0;
        for (int dx = -8; dx <= 8; dx++) {
            for (int dy = -8; dy <= 8; dy++) {
                for (int dz = -8; dz <= 8; dz++) {
                    if (net.smartinfrastructure.OreBlocks.isOre(level.getBlockState(pos.offset(dx, dy, dz)).getBlock())) count++;
                }
            }
        }
        int signal = (int) Math.min(15, count);
        if (signal != state.getValue(net.smartinfrastructure.block.OreDetectorBlock.SIGNAL)) {
            level.setBlock(pos, state.setValue(net.smartinfrastructure.block.OreDetectorBlock.SIGNAL, signal), 3);
        }
    }
}
