package net.smartinfrastructure.block;

import net.minecraft.block.BlockRenderType;

import net.minecraft.block.*;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.entity.BlockEntityType;
import net.minecraft.state.StateManager;
import net.minecraft.state.property.IntProperty;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.smartinfrastructure.blockentity.TickableBlockEntity;
import net.smartinfrastructure.blockentity.WirelessEnergyTransmitterBlockEntity;

public class WirelessEnergyTransmitterBlock extends BlockWithEntity {

    @Override
    protected BlockRenderType getRenderType(BlockState state) {
        return BlockRenderType.MODEL;
    }
    public static final IntProperty CHANNEL = IntProperty.of("channel", 0, 15);

    public static final com.mojang.serialization.MapCodec<WirelessEnergyTransmitterBlock> CODEC = createCodec(settings -> new WirelessEnergyTransmitterBlock(settings));

    public WirelessEnergyTransmitterBlock() {
        this(Settings.create().registryKey(net.minecraft.registry.RegistryKey.<Block>of(net.minecraft.registry.RegistryKey.ofRegistry(net.minecraft.util.Identifier.of("minecraft", "block")), net.minecraft.util.Identifier.of("smartinfrastructure", "wireless_energy_transmitter"))).hardness(3.5f).resistance(6.0f).nonOpaque());
    }

    public WirelessEnergyTransmitterBlock(AbstractBlock.Settings settings) {
        super(settings);
        setDefaultState(getStateManager().getDefaultState().with(CHANNEL, 0));
    }

    @Override
    protected com.mojang.serialization.MapCodec<? extends WirelessEnergyTransmitterBlock> getCodec() {
        return CODEC;
    }

    @Override
    protected void appendProperties(StateManager.Builder<Block, BlockState> builder) {
        builder.add(CHANNEL);
    }

    @Override
    public BlockEntity createBlockEntity(BlockPos pos, BlockState state) {
        return new WirelessEnergyTransmitterBlockEntity(pos, state);
    }

    @Override
    public <T extends BlockEntity> net.minecraft.block.entity.BlockEntityTicker<T> getTicker(World world, BlockState state, BlockEntityType<T> type) {
        return (w, pos, s, be) -> { if (be instanceof TickableBlockEntity t) t.tick(w, pos, s); };
    }

    @Override
    public net.minecraft.util.ActionResult onUse(BlockState state, World world, BlockPos pos, net.minecraft.entity.player.PlayerEntity player, net.minecraft.util.hit.BlockHitResult hit) {
        if (!world.isClient()) {
            world.setBlockState(pos, state.with(CHANNEL, (state.get(CHANNEL) + 1) % 16), 3);
        }
        return net.minecraft.util.ActionResult.SUCCESS;
    }
}
