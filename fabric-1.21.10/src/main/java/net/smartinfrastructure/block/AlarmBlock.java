package net.smartinfrastructure.block;

import net.minecraft.state.StateManager;

import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.ActionResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

public class AlarmBlock extends Block {
    public static final net.minecraft.state.property.BooleanProperty POWERED =
            net.minecraft.state.property.BooleanProperty.of("powered");

    public AlarmBlock() {
        super(Settings.create().registryKey(net.minecraft.registry.RegistryKey.<net.minecraft.block.Block>of(net.minecraft.registry.RegistryKey.ofRegistry(net.minecraft.util.Identifier.of("minecraft", "block")), net.minecraft.util.Identifier.of("smartinfrastructure", "alarm"))).hardness(1.0f).resistance(3.0f).nonOpaque());
        setDefaultState(getStateManager().getDefaultState().with(POWERED, false));
    }

    @Override
    protected void appendProperties(StateManager.Builder<Block, BlockState> builder) {
        builder.add(POWERED);
    }

    @Override
    public ActionResult onUse(BlockState state, World world, BlockPos pos, PlayerEntity player, net.minecraft.util.hit.BlockHitResult hit) {
        if (!world.isClient()) {
            BlockState updated = state.with(POWERED, !state.get(POWERED));
            world.setBlockState(pos, updated, 3);
            if (updated.get(POWERED)) {
                world.playSound(null, pos, SoundEvents.BLOCK_NOTE_BLOCK_BASS.value(), SoundCategory.BLOCKS, 1.0f, 1.0f);
            }
        }
        return ActionResult.SUCCESS;
    }
}
