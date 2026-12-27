package net.smartinfrastructure.block;

import net.minecraft.block.BlockRenderType;

import net.minecraft.block.*;
import net.minecraft.state.StateManager;
import net.minecraft.state.property.IntProperty;
import net.minecraft.block.entity.BlockEntityType;
import net.minecraft.block.entity.BlockEntityTicker;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.ActionResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.smartinfrastructure.blockentity.WirelessReceiverBlockEntity;
import net.smartinfrastructure.blockentity.TickableBlockEntity;

public class WirelessReceiverBlock extends BlockWithEntity {

    @Override
    protected BlockRenderType getRenderType(BlockState state) {
        return BlockRenderType.MODEL;
    }
    public static final com.mojang.serialization.MapCodec<WirelessReceiverBlock> CODEC = createCodec(settings -> new WirelessReceiverBlock(settings));

    @Override
    protected com.mojang.serialization.MapCodec<? extends WirelessReceiverBlock> getCodec() {
        return CODEC;
    }
    public static final IntProperty CHANNEL = IntProperty.of("channel", 0, 15);
    public static final IntProperty POWER = IntProperty.of("power", 0, 15);

    public WirelessReceiverBlock() {
        this(Settings.create().registryKey(net.minecraft.registry.RegistryKey.<Block>of(net.minecraft.registry.RegistryKey.ofRegistry(net.minecraft.util.Identifier.of("minecraft", "block")), net.minecraft.util.Identifier.of("smartinfrastructure", "wireless_receiver"))).hardness(3.5f).resistance(6.0f).nonOpaque());
        setDefaultState(getStateManager().getDefaultState().with(CHANNEL, 0).with(POWER, 0));
    }

    public WirelessReceiverBlock(AbstractBlock.Settings settings) {
        super(settings);
    }

    @Override
    protected void appendProperties(StateManager.Builder<Block, BlockState> builder) {
        builder.add(CHANNEL, POWER);
    }

    @Override
    protected int getWeakRedstonePower(BlockState state, net.minecraft.world.BlockView world, BlockPos pos, net.minecraft.util.math.Direction direction) {
        return state.get(POWER);
    }

    @Override
    protected int getStrongRedstonePower(BlockState state, net.minecraft.world.BlockView world, BlockPos pos, net.minecraft.util.math.Direction direction) {
        return state.get(POWER);
    }

    @Override
    protected boolean emitsRedstonePower(BlockState state) {
        return true;
    }

    @Override
    public BlockEntity createBlockEntity(BlockPos pos, BlockState state) {
        return new WirelessReceiverBlockEntity(pos, state);
    }

    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(World world, BlockState state, BlockEntityType<T> type) {
        return (w, pos, s, be) -> { if (be instanceof TickableBlockEntity t) t.tick(w, pos, s); };
    }

    @Override
    public ActionResult onUse(BlockState state, World world, BlockPos pos, PlayerEntity player, net.minecraft.util.hit.BlockHitResult hit) {
        if (!world.isClient()) {
            BlockState updated = state.with(CHANNEL, (state.get(CHANNEL) + 1) % 16);
            world.setBlockState(pos, updated, 3);
        }
        return ActionResult.SUCCESS;
    }
}
