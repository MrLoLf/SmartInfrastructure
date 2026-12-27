package net.smartinfrastructure.blockentity;

import net.minecraft.block.BlockState;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.world.World;
import net.smartinfrastructure.SmartInfrastructure;
import net.smartinfrastructure.block.ProximitySensorBlock;

public class ProximitySensorBlockEntity extends BlockEntity implements TickableBlockEntity {
    private int cooldown;

    public ProximitySensorBlockEntity(BlockPos pos, BlockState state) {
        super(SmartInfrastructure.PROXIMITY_SENSOR_BE, pos, state);
    }

    @Override
    public void tick(World world, BlockPos pos, BlockState state) {
        if (world.isClient()|| !(world instanceof ServerWorld serverWorld)) return;
        if (++cooldown % 4 != 0) return;
        int radius = net.smartinfrastructure.ModConfig.PROXIMITY_RADIUS;
        Box box = new Box(pos).expand(radius);
        long players = serverWorld.getPlayers().stream().filter(p -> box.contains(p.getEntityPos())).count();
        int signal = (int) Math.min(15, players * 5);
        if (signal != state.get(ProximitySensorBlock.SIGNAL)) {
            BlockState updated = state.with(ProximitySensorBlock.SIGNAL, signal);
            world.setBlockState(pos, updated, 3);
        }
    }
}
