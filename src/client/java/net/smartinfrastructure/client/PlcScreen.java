package net.smartinfrastructure.client;

import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;
import net.minecraft.util.math.BlockPos;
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
        super(Text.literal("PLC Controller — Node Editor"));
        this.pos = pos;
        nodes.addAll(initial);
    }

    private Payloads.NodeData selected() {
        return nodes.stream().filter(n -> n.id() == selectedId).findFirst().orElse(null);
    }

    @Override
    public void init() {
        // Add-node buttons for every node type, two columns.
        PlcNodeType[] allTypes = PlcNodeType.values();
        for (int i = 0; i < allTypes.length; i++) {
            PlcNodeType type = allTypes[i];
            int col = i / 9;
            int row = i % 9;
            addDrawableChild(ButtonWidget.builder(Text.literal("Add " + type.name()), b -> addNode(type))
                    .dimensions(10 + col * 200, 24 + row * 22, 190, 20).build());
        }
        int by = height - 130;
        addDrawableChild(ButtonWidget.builder(Text.literal("Param -"), b -> adjustParam(-1)).dimensions(10, by, 80, 20).build());
        addDrawableChild(ButtonWidget.builder(Text.literal("Param +"), b -> adjustParam(1)).dimensions(100, by, 80, 20).build());
        addDrawableChild(ButtonWidget.builder(Text.literal("Input 0: next source"), b -> cycleInput(0)).dimensions(10, by + 24, 170, 20).build());
        addDrawableChild(ButtonWidget.builder(Text.literal("Input 1: next source"), b -> cycleInput(1)).dimensions(10, by + 48, 170, 20).build());
        addDrawableChild(ButtonWidget.builder(Text.literal("Remove selected"), b -> removeSelected()).dimensions(10, by + 72, 170, 20).build());
        addDrawableChild(ButtonWidget.builder(Text.literal("Send program"), b -> send()).dimensions(10, by + 96, 170, 20).build());

        // Node list: one button per node, selecting it
        int lx = 430, ly = 24;
        for (Payloads.NodeData n : nodes) {
            addDrawableChild(ButtonWidget.builder(Text.literal("#" + n.id() + " " + n.type().name()), b -> selectedId = n.id())
                    .dimensions(lx, ly, 260, 20).build());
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
        clearAndInit();
    }

    private void adjustParam(int delta) {
        Payloads.NodeData n = selected();
        if (n == null) return;
        int param = Math.max(0, Math.min(100, n.param() + delta));
        replace(n.id(), new Payloads.NodeData(n.id(), n.type(), param, n.inputs()));
        clearAndInit();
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
        clearAndInit();
    }

    private void removeSelected() {
        nodes.removeIf(n -> n.id() == selectedId);
        selectedId = -1;
        clearAndInit();
    }

    private void replace(int id, Payloads.NodeData replacement) {
        for (int i = 0; i < nodes.size(); i++) {
            if (nodes.get(i).id() == id) nodes.set(i, replacement);
        }
    }

    private void send() {
        ClientPlayNetworking.send(new Payloads.PlcUpdatePayload(pos, List.copyOf(nodes)));
        close();
    }

    @Override
    public void render(DrawContext ctx, int mouseX, int mouseY, float delta) {
        super.render(ctx, mouseX, mouseY, delta);
        Payloads.NodeData n = selected();
        if (n != null) {
            ctx.drawText(textRenderer, Text.literal("Selected #" + n.id() + " " + n.type().name()
                    + " param=" + n.param() + " inputs=" + n.inputs()), 220, height - 30, 0xFFFFFF, false);
        }
        ctx.drawText(textRenderer, Text.literal("PLC at " + pos + " — nodes: " + nodes.size()), 10, height - 30, 0xAAAAAA, false);
    }
}
