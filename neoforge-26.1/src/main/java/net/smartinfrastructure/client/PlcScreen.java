package net.smartinfrastructure.client;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.neoforged.neoforge.client.network.ClientPacketDistributor;
import net.smartinfrastructure.network.Payloads;
import net.smartinfrastructure.plc.PlcNodeType;

import java.util.ArrayList;
import java.util.List;

/** Node-based PLC editor. Changes are sent to the server on "Send". */
public class PlcScreen extends Screen {
    private final BlockPos pos;
    private final List<Payloads.NodeData> nodes = new ArrayList<>();
    private int selectedId = -1;

    public PlcScreen(BlockPos pos, List<Payloads.NodeData> initial) {
        super(Component.literal("PLC Controller — Node Editor"));
        this.pos = pos;
        nodes.addAll(initial);
    }

    private Payloads.NodeData selected() {
        return nodes.stream().filter(n -> n.id() == selectedId).findFirst().orElse(null);
    }

    @Override
    protected void init() {
        PlcNodeType[] allTypes = PlcNodeType.values();
        for (int i = 0; i < allTypes.length; i++) {
            PlcNodeType type = allTypes[i];
            int col = i / 9;
            int row = i % 9;
            addRenderableWidget(Button.builder(Component.literal("Add " + type.name()), b -> addNode(type))
                    .bounds(10 + col * 200, 24 + row * 22, 190, 20).build());
        }
        int by = height - 130;
        addRenderableWidget(Button.builder(Component.literal("Param -"), b -> adjustParam(-1)).bounds(10, by, 80, 20).build());
        addRenderableWidget(Button.builder(Component.literal("Param +"), b -> adjustParam(1)).bounds(100, by, 80, 20).build());
        addRenderableWidget(Button.builder(Component.literal("Input 0: next source"), b -> cycleInput(0)).bounds(10, by + 24, 170, 20).build());
        addRenderableWidget(Button.builder(Component.literal("Input 1: next source"), b -> cycleInput(1)).bounds(10, by + 48, 170, 20).build());
        addRenderableWidget(Button.builder(Component.literal("Remove selected"), b -> removeSelected()).bounds(10, by + 72, 170, 20).build());
        addRenderableWidget(Button.builder(Component.literal("Send program"), b -> send()).bounds(10, by + 96, 170, 20).build());

        int lx = 430, ly = 24;
        for (Payloads.NodeData n : nodes) {
            addRenderableWidget(Button.builder(Component.literal("#" + n.id() + " " + n.type().name()), b -> selectedId = n.id())
                    .bounds(lx, ly, 260, 20).build());
            ly += 22;
            if (ly > height - 40) break;
        }
    }

    private void addNode(PlcNodeType type) {
        int id = nodes.stream().mapToInt(Payloads.NodeData::id).max().orElse(0) + 1;
        List<Integer> inputs = new ArrayList<>();
        for (int i = 0; i < type.inputCount(); i++) inputs.add(-1);
        nodes.add(new Payloads.NodeData(id, type, type.defaultParam(), inputs));
        selectedId = id;
        this.init();
    }

    private void adjustParam(int delta) {
        Payloads.NodeData n = selected();
        if (n == null) return;
        int param = Math.max(0, Math.min(100, n.param() + delta));
        replace(n.id(), new Payloads.NodeData(n.id(), n.type(), param, n.inputs()));
        this.init();
    }

    private void cycleInput(int index) {
        Payloads.NodeData n = selected();
        if (n == null || index >= n.inputs().size()) return;
        List<Integer> candidates = new ArrayList<>();
        candidates.add(-1);
        for (Payloads.NodeData o : nodes) if (o.id() != n.id()) candidates.add(o.id());
        int cur = n.inputs().get(index);
        int next = candidates.get((candidates.indexOf(cur) + 1) % candidates.size());
        List<Integer> inputs = new ArrayList<>(n.inputs());
        inputs.set(index, next);
        replace(n.id(), new Payloads.NodeData(n.id(), n.type(), n.param(), inputs));
        this.init();
    }

    private void removeSelected() {
        nodes.removeIf(n -> n.id() == selectedId);
        selectedId = -1;
        this.init();
    }

    private void replace(int id, Payloads.NodeData replacement) {
        for (int i = 0; i < nodes.size(); i++) {
            if (nodes.get(i).id() == id) nodes.set(i, replacement);
        }
    }

    private void send() {
        ClientPacketDistributor.sendToServer(new Payloads.PlcUpdatePayload(pos, List.copyOf(nodes)));
        onClose();
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
        super.extractRenderState(graphics, mouseX, mouseY, partialTick);
        Payloads.NodeData n = selected();
        if (n != null) {
            graphics.text(font, "# " + n.id() + " " + n.type().name() + " param=" + n.param() + " inputs=" + n.inputs(), 430, height - 30, 0xFFFFFF);
        }
        graphics.text(font, "PLC at " + pos + " — nodes: " + nodes.size(), 10, height - 30, 0xAAAAAA);
    }
}
