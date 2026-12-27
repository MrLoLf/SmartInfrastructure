package net.smartinfrastructure.network;

import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.packet.CustomPayload;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockPos;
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

    private static final PacketCodec<RegistryByteBuf, NodeData> NODE_DATA_CODEC = PacketCodec.of(
            (d, buf) -> {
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

    private static PacketCodec<RegistryByteBuf, BlockPos> BLOCK_POS_CODEC = PacketCodec.of(
            (pos, buf) -> buf.writeLong(pos.asLong()),
            buf -> BlockPos.fromLong(buf.readLong()));

    public record OpenPlcGuiPayload(BlockPos pos, List<NodeData> nodes) implements CustomPayload {
        public static final CustomPayload.Id<OpenPlcGuiPayload> ID =
                new CustomPayload.Id<>(Identifier.of(SmartInfrastructure.MOD_ID, "open_plc_gui"));
        public static final PacketCodec<RegistryByteBuf, OpenPlcGuiPayload> CODEC = PacketCodec.of(
                (p, buf) -> {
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
        public CustomPayload.Id<? extends CustomPayload> getId() { return ID; }
    }

    public record PlcUpdatePayload(BlockPos pos, List<NodeData> nodes) implements CustomPayload {
        public static final CustomPayload.Id<PlcUpdatePayload> ID =
                new CustomPayload.Id<>(Identifier.of(SmartInfrastructure.MOD_ID, "plc_update"));
        public static final PacketCodec<RegistryByteBuf, PlcUpdatePayload> CODEC = PacketCodec.of(
                (p, buf) -> {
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
        public CustomPayload.Id<? extends CustomPayload> getId() { return ID; }
    }

    public record OpenTabletGuiPayload() implements CustomPayload {
        public static final CustomPayload.Id<OpenTabletGuiPayload> ID =
                new CustomPayload.Id<>(Identifier.of(SmartInfrastructure.MOD_ID, "open_tablet_gui"));
        public static final PacketCodec<RegistryByteBuf, OpenTabletGuiPayload> CODEC =
                PacketCodec.unit(new OpenTabletGuiPayload());

        @Override
        public CustomPayload.Id<? extends CustomPayload> getId() { return ID; }
    }

    public record ToggleDevicePayload(BlockPos pos) implements CustomPayload {
        public static final CustomPayload.Id<ToggleDevicePayload> ID =
                new CustomPayload.Id<>(Identifier.of(SmartInfrastructure.MOD_ID, "toggle_device"));
        public static final PacketCodec<RegistryByteBuf, ToggleDevicePayload> CODEC =
                PacketCodec.of((p, buf) -> BLOCK_POS_CODEC.encode(buf, p.pos()),
                        buf -> new ToggleDevicePayload(BLOCK_POS_CODEC.decode(buf)));

        @Override
        public CustomPayload.Id<? extends CustomPayload> getId() { return ID; }
    }

    public record OpenEnergyGuiPayload(int energy, int capacity) implements CustomPayload {
        public static final CustomPayload.Id<OpenEnergyGuiPayload> ID =
                new CustomPayload.Id<>(Identifier.of(SmartInfrastructure.MOD_ID, "open_energy_gui"));
        public static final PacketCodec<RegistryByteBuf, OpenEnergyGuiPayload> CODEC = PacketCodec.of(
                (p, buf) -> buf.writeInt(p.energy).writeInt(p.capacity),
                buf -> new OpenEnergyGuiPayload(buf.readInt(), buf.readInt()));

        @Override
        public CustomPayload.Id<? extends CustomPayload> getId() { return ID; }
    }

    public static void registerAll() {
        PayloadTypeRegistry.playC2S().register(OpenPlcGuiPayload.ID, OpenPlcGuiPayload.CODEC);
        PayloadTypeRegistry.playC2S().register(PlcUpdatePayload.ID, PlcUpdatePayload.CODEC);
        PayloadTypeRegistry.playC2S().register(OpenTabletGuiPayload.ID, OpenTabletGuiPayload.CODEC);
        PayloadTypeRegistry.playC2S().register(ToggleDevicePayload.ID, ToggleDevicePayload.CODEC);
        PayloadTypeRegistry.playC2S().register(OpenEnergyGuiPayload.ID, OpenEnergyGuiPayload.CODEC);
        PayloadTypeRegistry.playS2C().register(OpenPlcGuiPayload.ID, OpenPlcGuiPayload.CODEC);
        PayloadTypeRegistry.playS2C().register(PlcUpdatePayload.ID, PlcUpdatePayload.CODEC);
        PayloadTypeRegistry.playS2C().register(OpenTabletGuiPayload.ID, OpenTabletGuiPayload.CODEC);
        PayloadTypeRegistry.playS2C().register(ToggleDevicePayload.ID, ToggleDevicePayload.CODEC);
        PayloadTypeRegistry.playS2C().register(OpenEnergyGuiPayload.ID, OpenEnergyGuiPayload.CODEC);
    }

    public static void registerServer() {
        registerAll();
        ServerPlayNetworking.registerGlobalReceiver(PlcUpdatePayload.ID,
                (payload, context) -> context.server().execute(() -> {
                    if (context.player().getEntityWorld().getBlockEntity(payload.pos()) instanceof PlcControllerBlockEntity be) {
                        PlcProgram program = new PlcProgram();
                        for (NodeData d : payload.nodes()) program.add(NodeData.toNode(d));
                        be.setProgram(program);
                    }
                }));
        ServerPlayNetworking.registerGlobalReceiver(ToggleDevicePayload.ID,
                (payload, context) -> context.server().execute(() -> {
                    if (context.player().getEntityWorld().getBlockState(payload.pos()).getBlock() instanceof SmartLightBlock) {
                        SmartLightBlock.toggle(context.player().getEntityWorld(), payload.pos());
                    } else if (context.player().getEntityWorld().getBlockState(payload.pos()).getBlock() instanceof SmartDoorBlock) {
                        SmartDoorBlock.toggle(context.player().getEntityWorld(), payload.pos());
                    }
                }));
    }

    public static OpenPlcGuiPayload openPlcGui(BlockPos pos, PlcProgram program) {
        List<NodeData> nodes = new ArrayList<>();
        for (PlcNode n : program.nodes()) nodes.add(NodeData.fromNode(n));
        return new OpenPlcGuiPayload(pos, nodes);
    }
}
