package net.smartinfrastructure.block;

import net.minecraft.block.BlockRenderType;

import net.minecraft.block.*;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.entity.BlockEntityType;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.smartinfrastructure.blockentity.FusionReactorBlockEntity;
import net.smartinfrastructure.blockentity.TickableBlockEntity;

public class FusionReactorBlock extends BlockWithEntity {

    @Override
    protected BlockRenderType getRenderType(BlockState state) {
        return BlockRenderType.MODEL;
    }
    public static final com.mojang.serialization.MapCodec<FusionReactorBlock> CODEC = createCodec(settings -> new FusionReactorBlock(settings));

    public FusionReactorBlock() { this(Settings.create().registryKey(net.minecraft.registry.RegistryKey.<Block>of(net.minecraft.registry.RegistryKey.ofRegistry(net.minecraft.util.Identifier.of("minecraft", "block")), net.minecraft.util.Identifier.of("smartinfrastructure", "fusion_reactor"))).hardness(4.0f).resistance(8.0f).nonOpaque()); }
    public FusionReactorBlock(AbstractBlock.Settings settings) { super(settings); }
    @Override protected com.mojang.serialization.MapCodec<? extends FusionReactorBlock> getCodec() { return CODEC; }
    @Override public BlockEntity createBlockEntity(BlockPos pos, BlockState state) { return new FusionReactorBlockEntity(pos, state); }
    @Override public <T extends BlockEntity> net.minecraft.block.entity.BlockEntityTicker<T> getTicker(World world, BlockState state, BlockEntityType<T> type) {
        return (w, pos, s, be) -> { if (be instanceof TickableBlockEntity t) t.tick(w, pos, s); };
    }
}
