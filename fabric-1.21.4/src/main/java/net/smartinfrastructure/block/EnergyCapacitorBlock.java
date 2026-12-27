package net.smartinfrastructure.block;

import net.minecraft.block.BlockRenderType;

import net.minecraft.block.*;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.util.math.BlockPos;
import net.smartinfrastructure.blockentity.EnergyCapacitorBlockEntity;

public class EnergyCapacitorBlock extends BlockWithEntity {

    @Override
    protected BlockRenderType getRenderType(BlockState state) {
        return BlockRenderType.MODEL;
    }
    public static final com.mojang.serialization.MapCodec<EnergyCapacitorBlock> CODEC = createCodec(settings -> new EnergyCapacitorBlock(settings));

    public EnergyCapacitorBlock() { this(Settings.create().registryKey(net.minecraft.registry.RegistryKey.<Block>of(net.minecraft.registry.RegistryKey.ofRegistry(net.minecraft.util.Identifier.of("minecraft", "block")), net.minecraft.util.Identifier.of("smartinfrastructure", "energy_capacitor"))).hardness(5.0f).resistance(10.0f)); }
    public EnergyCapacitorBlock(AbstractBlock.Settings settings) { super(settings); }
    @Override protected com.mojang.serialization.MapCodec<? extends EnergyCapacitorBlock> getCodec() { return CODEC; }
    @Override public BlockEntity createBlockEntity(BlockPos pos, BlockState state) { return new EnergyCapacitorBlockEntity(pos, state); }
}
