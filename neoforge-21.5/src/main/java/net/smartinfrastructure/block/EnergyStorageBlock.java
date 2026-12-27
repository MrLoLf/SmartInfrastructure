package net.smartinfrastructure.block;

import net.minecraft.world.level.block.RenderShape;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.smartinfrastructure.blockentity.EnergyStorageBlockEntity;
import net.smartinfrastructure.blockentity.TickableBlockEntity;

public class EnergyStorageBlock extends BaseEntityBlock {

    @Override
    protected RenderShape getRenderShape(BlockState state) {
        return RenderShape.MODEL;
    }
    public static final com.mojang.serialization.MapCodec<EnergyStorageBlock> CODEC = simpleCodec(EnergyStorageBlock::new);

    public EnergyStorageBlock() {
        this(net.minecraft.world.level.block.state.BlockBehaviour.Properties.of().setId(net.minecraft.resources.ResourceKey.create(net.minecraft.core.registries.Registries.BLOCK, net.minecraft.resources.ResourceLocation.fromNamespaceAndPath("smartinfrastructure", "energy_storage")))
            .strength(4.0f, 6.0f).noCollission());
    }

    public EnergyStorageBlock(net.minecraft.world.level.block.state.BlockBehaviour.Properties properties) {
        super(properties);
    }

    @Override
    protected com.mojang.serialization.MapCodec<? extends EnergyStorageBlock> codec() {
        return CODEC;
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new EnergyStorageBlockEntity(pos, state);
    }

    @Override
    public <T extends BlockEntity> net.minecraft.world.level.block.entity.BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
        return (w, pos, s, be) -> { if (be instanceof TickableBlockEntity t) t.tick(w, pos, s); };
    }
}
