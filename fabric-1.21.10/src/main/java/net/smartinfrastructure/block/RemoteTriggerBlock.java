package net.smartinfrastructure.block;

import net.minecraft.block.BlockRenderType;

import net.minecraft.block.*;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.entity.BlockEntityType;
import net.minecraft.state.StateManager;
import net.minecraft.state.property.IntProperty;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.smartinfrastructure.blockentity.RemoteTriggerBlockEntity;
import net.smartinfrastructure.blockentity.TickableBlockEntity;

public class RemoteTriggerBlock extends BlockWithEntity {

    @Override
    protected BlockRenderType getRenderType(BlockState state) {
        return BlockRenderType.MODEL;
    }
    public static final IntProperty SIGNAL = IntProperty.of("signal", 0, 15);
    public static final com.mojang.serialization.MapCodec<RemoteTriggerBlock> CODEC = createCodec(settings -> new RemoteTriggerBlock(settings));

    public RemoteTriggerBlock() { this(Settings.create().registryKey(net.minecraft.registry.RegistryKey.<Block>of(net.minecraft.registry.RegistryKey.ofRegistry(net.minecraft.util.Identifier.of("minecraft", "block")), net.minecraft.util.Identifier.of("smartinfrastructure", "remote_trigger"))).hardness(2.0f).resistance(4.0f).nonOpaque()); }
    public RemoteTriggerBlock(AbstractBlock.Settings settings) {
        super(settings);
        setDefaultState(getStateManager().getDefaultState().with(SIGNAL, 0));
    }
    @Override protected com.mojang.serialization.MapCodec<? extends RemoteTriggerBlock> getCodec() { return CODEC; }
    @Override protected void appendProperties(StateManager.Builder<Block, BlockState> builder) { builder.add(SIGNAL); }
    @Override protected int getWeakRedstonePower(BlockState state, net.minecraft.world.BlockView world, BlockPos pos, net.minecraft.util.math.Direction direction) { return state.get(SIGNAL); }
    @Override protected int getStrongRedstonePower(BlockState state, net.minecraft.world.BlockView world, BlockPos pos, net.minecraft.util.math.Direction direction) { return state.get(SIGNAL); }
    @Override protected boolean emitsRedstonePower(BlockState state) { return true; }
    @Override public BlockEntity createBlockEntity(BlockPos pos, BlockState state) { return new RemoteTriggerBlockEntity(pos, state); }
    @Override public <T extends BlockEntity> net.minecraft.block.entity.BlockEntityTicker<T> getTicker(World world, BlockState state, BlockEntityType<T> type) {
        return (w, pos, s, be) -> { if (be instanceof TickableBlockEntity t) t.tick(w, pos, s); };
    }
    @Override public net.minecraft.util.ActionResult onUse(BlockState state, World world, BlockPos pos, net.minecraft.entity.player.PlayerEntity player, net.minecraft.util.hit.BlockHitResult hit) {
        if (!world.isClient()) {
            world.setBlockState(pos, state.with(SIGNAL, 15), 3);
            if (world.getBlockEntity(pos) instanceof RemoteTriggerBlockEntity be) be.pulse();
        }
        return net.minecraft.util.ActionResult.SUCCESS;
    }
}
