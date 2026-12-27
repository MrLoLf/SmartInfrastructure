package net.smartinfrastructure.network;

import net.minecraft.core.BlockPos;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.smartinfrastructure.SmartInfrastructure;
import net.smartinfrastructure.block.SmartDoorBlock;
import net.smartinfrastructure.block.SmartLightBlock;
import net.smartinfrastructure.blockentity.PlcControllerBlockEntity;
import net.smartinfrastructure.plc.PlcNode;
import net.smartinfrastructure.plc.PlcNodeType;
import net.smartinfrastructure.plc.PlcProgram;

import java.util.ArrayList;
import java.util.List;

public final class Payloads {
    private Payloads() { }

    public record NodeData(int id, PlcNodeType type, int param, List<Integer> inputs) {
        public static PlcNode toNode(NodeData d) { return new PlcNode(d.id(), d.type(), d.param(), d.inputs()); }
        public static NodeData fromNode(PlcNode n) { return new NodeData(n.id(), n.type(), n.param(), n.inputs()); }
    }

    private static final StreamCodec<RegistryFriendlyByteBuf, NodeData> NODE_DATA_CODEC = StreamCodec.of(
            (buf, d) -> {
                buf.writeInt(d.id()).writeInt(d.type().ordinal()).writeInt(d.param());
                buf.writeInt(d.inputs().size());
                for (int i : d.inputs()) buf.writeInt(i);
            },
            buf -> {
                int id = buf.readInt();
                PlcNodeType type = PlcNodeType.values()[buf.readInt()];
                int param = buf.readInt();
                int count = buf.readInt();
                List<Integer> inputs = new ArrayList<>();
                for (int i = 0; i < count; i++) inputs.add(buf.readInt());
                return new NodeData(id, type, param, inputs);
            });

    private static final StreamCodec<RegistryFriendlyByteBuf, BlockPos> BLOCK_POS_CODEC = StreamCodec.of(
            (buf, pos) -> buf.writeLong(pos.asLong()),
            buf -> BlockPos.of(buf.readLong()));

    public record OpenPlcGuiPayload(BlockPos pos, List<NodeData> nodes) implements CustomPacketPayload {
        public static final CustomPacketPayload.Type<OpenPlcGuiPayload> TYPE =
                new CustomPacketPayload.Type<>(Identifier.fromNamespaceAndPath(SmartInfrastructure.MOD_ID, "open_plc_gui"));
        public static final StreamCodec<RegistryFriendlyByteBuf, OpenPlcGuiPayload> CODEC = StreamCodec.of(
                (buf, p) -> {
                    BLOCK_POS_CODEC.encode(buf, p.pos());
                    buf.writeInt(p.nodes().size());
                    for (NodeData d : p.nodes()) NODE_DATA_CODEC.encode(buf, d);
                },
                buf -> {
                    BlockPos pos = BLOCK_POS_CODEC.decode(buf);
                    int count = buf.readInt();
                    List<NodeData> nodes = new ArrayList<>();
                    for (int i = 0; i < count; i++) nodes.add(NODE_DATA_CODEC.decode(buf));
                    return new OpenPlcGuiPayload(pos, nodes);
                });

        @Override
        public CustomPacketPayload.Type<? extends CustomPacketPayload> type() { return TYPE; }
    }

    public record PlcUpdatePayload(BlockPos pos, List<NodeData> nodes) implements CustomPacketPayload {
        public static final CustomPacketPayload.Type<PlcUpdatePayload> TYPE =
                new CustomPacketPayload.Type<>(Identifier.fromNamespaceAndPath(SmartInfrastructure.MOD_ID, "plc_update"));
        public static final StreamCodec<RegistryFriendlyByteBuf, PlcUpdatePayload> CODEC = StreamCodec.of(
                (buf, p) -> {
                    BLOCK_POS_CODEC.encode(buf, p.pos());
                    buf.writeInt(p.nodes().size());
                    for (NodeData d : p.nodes()) NODE_DATA_CODEC.encode(buf, d);
                },
                buf -> {
                    BlockPos pos = BLOCK_POS_CODEC.decode(buf);
                    int count = buf.readInt();
                    List<NodeData> nodes = new ArrayList<>();
                    for (int i = 0; i < count; i++) nodes.add(NODE_DATA_CODEC.decode(buf));
                    return new PlcUpdatePayload(pos, nodes);
                });

        @Override
        public CustomPacketPayload.Type<? extends CustomPacketPayload> type() { return TYPE; }
    }

    public record OpenTabletGuiPayload() implements CustomPacketPayload {
        public static final CustomPacketPayload.Type<OpenTabletGuiPayload> TYPE =
                new CustomPacketPayload.Type<>(Identifier.fromNamespaceAndPath(SmartInfrastructure.MOD_ID, "open_tablet_gui"));
        public static final StreamCodec<RegistryFriendlyByteBuf, OpenTabletGuiPayload> CODEC =
                StreamCodec.unit(new OpenTabletGuiPayload());

        @Override
        public CustomPacketPayload.Type<? extends CustomPacketPayload> type() { return TYPE; }
    }

    public record ToggleDevicePayload(BlockPos pos) implements CustomPacketPayload {
        public static final CustomPacketPayload.Type<ToggleDevicePayload> TYPE =
                new CustomPacketPayload.Type<>(Identifier.fromNamespaceAndPath(SmartInfrastructure.MOD_ID, "toggle_device"));
        public static final StreamCodec<RegistryFriendlyByteBuf, ToggleDevicePayload> CODEC = StreamCodec.of(
                (buf, p) -> BLOCK_POS_CODEC.encode(buf, p.pos()),
                buf -> new ToggleDevicePayload(BLOCK_POS_CODEC.decode(buf)));

        @Override
        public CustomPacketPayload.Type<? extends CustomPacketPayload> type() { return TYPE; }
    }

    public record OpenEnergyGuiPayload(int energy, int capacity) implements CustomPacketPayload {
        public static final CustomPacketPayload.Type<OpenEnergyGuiPayload> TYPE =
                new CustomPacketPayload.Type<>(Identifier.fromNamespaceAndPath(SmartInfrastructure.MOD_ID, "open_energy_gui"));
        public static final StreamCodec<RegistryFriendlyByteBuf, OpenEnergyGuiPayload> CODEC = StreamCodec.of(
                (buf, p) -> buf.writeInt(p.energy).writeInt(p.capacity),
                buf -> new OpenEnergyGuiPayload(buf.readInt(), buf.readInt()));

        @Override
        public CustomPacketPayload.Type<? extends CustomPacketPayload> type() { return TYPE; }
    }

    public static OpenPlcGuiPayload openPlcGui(BlockPos pos, PlcProgram program) {
        List<NodeData> nodes = new ArrayList<>();
        for (PlcNode n : program.nodes()) nodes.add(NodeData.fromNode(n));
        return new OpenPlcGuiPayload(pos, nodes);
    }

    public static void registerServer() {
        PayloadTypeRegistry.serverboundPlay().register(PlcUpdatePayload.TYPE, PlcUpdatePayload.CODEC);
        PayloadTypeRegistry.serverboundPlay().register(ToggleDevicePayload.TYPE, ToggleDevicePayload.CODEC);
        PayloadTypeRegistry.clientboundPlay().register(OpenPlcGuiPayload.TYPE, OpenPlcGuiPayload.CODEC);
        PayloadTypeRegistry.clientboundPlay().register(OpenTabletGuiPayload.TYPE, OpenTabletGuiPayload.CODEC);
        PayloadTypeRegistry.clientboundPlay().register(OpenEnergyGuiPayload.TYPE, OpenEnergyGuiPayload.CODEC);
        PayloadTypeRegistry.serverboundPlay().register(OpenPlcGuiPayload.TYPE, OpenPlcGuiPayload.CODEC);
        PayloadTypeRegistry.serverboundPlay().register(OpenTabletGuiPayload.TYPE, OpenTabletGuiPayload.CODEC);
        PayloadTypeRegistry.serverboundPlay().register(OpenEnergyGuiPayload.TYPE, OpenEnergyGuiPayload.CODEC);

        ServerPlayNetworking.registerGlobalReceiver(PlcUpdatePayload.TYPE, (payload, context) -> {
            context.server().execute(() -> {
                if (context.player().level().getBlockEntity(payload.pos()) instanceof PlcControllerBlockEntity be) {
                    PlcProgram program = new PlcProgram();
                    for (NodeData d : payload.nodes()) program.add(NodeData.toNode(d));
                    be.setProgram(program);
                }
            });
        });
        ServerPlayNetworking.registerGlobalReceiver(ToggleDevicePayload.TYPE, (payload, context) -> {
            context.server().execute(() -> {
                var level = context.player().level();
                if (level.getBlockState(payload.pos()).getBlock() instanceof SmartLightBlock) {
                    SmartLightBlock.toggle(level, payload.pos());
                } else if (level.getBlockState(payload.pos()).getBlock() instanceof SmartDoorBlock) {
                    SmartDoorBlock.toggle(level, payload.pos());
                }
            });
        });
    }

}
