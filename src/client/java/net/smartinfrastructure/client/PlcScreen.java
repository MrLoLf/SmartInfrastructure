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
        super(Text.translatable("gui.smartinfrastructure.plc.title"));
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
            int col = i % 3;
            int row = i / 3;
            addDrawableChild(ButtonWidget.builder(Text.translatable("gui.smartinfrastructure.plc.add", type.name()), b -> addNode(type))
                    .dimensions(10 + col * 155, 12 + row * 20, 145, 18).build());
        }
        int by = height - 46;
        addDrawableChild(ButtonWidget.builder(Text.translatable("gui.smartinfrastructure.plc.param_decrease"), b -> adjustParam(-1)).dimensions(10, by, 120, 20).build());
        addDrawableChild(ButtonWidget.builder(Text.translatable("gui.smartinfrastructure.plc.param_increase"), b -> adjustParam(1)).dimensions(140, by, 120, 20).build());
        addDrawableChild(ButtonWidget.builder(Text.translatable("gui.smartinfrastructure.plc.input_next", 0), b -> cycleInput(0)).dimensions(270, by, 120, 20).build());
        addDrawableChild(ButtonWidget.builder(Text.translatable("gui.smartinfrastructure.plc.input_next", 1), b -> cycleInput(1)).dimensions(10, height - 24, 120, 20).build());
        addDrawableChild(ButtonWidget.builder(Text.translatable("gui.smartinfrastructure.plc.remove_selected"), b -> removeSelected()).dimensions(140, height - 24, 120, 20).build());
        addDrawableChild(ButtonWidget.builder(Text.translatable("gui.smartinfrastructure.plc.send_program"), b -> send()).dimensions(270, height - 24, 120, 20).build());

        // Node list: one button per node, selecting it. Horizontal row
        // above the bottom controls on narrow screens, right column otherwise.
        if (width < 520) {
            int lx2 = 10;
            for (Payloads.NodeData n : nodes) {
                addDrawableChild(ButtonWidget.builder(Text.translatable("gui.smartinfrastructure.plc.node_button", n.id(), n.type().name()), b -> selectedId = n.id())
                        .dimensions(lx2, height - 70, 95, 18).build());
                lx2 += 100;
                if (lx2 > width - 95) break;
            }
        } else {
            int lx = Math.max(10, width - 175), ly = 12;
            for (Payloads.NodeData n : nodes) {
                addDrawableChild(ButtonWidget.builder(Text.translatable("gui.smartinfrastructure.plc.node_button", n.id(), n.type().name()), b -> selectedId = n.id())
                        .dimensions(lx, ly, 165, 18).build());
                ly += 20;
                if (ly > height - 52) break;
            }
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
            ctx.drawText(textRenderer, Text.translatable("gui.smartinfrastructure.plc.selected",
                    n.id(), n.type().name(), n.param(), n.inputs()), 220, height - 30, 0xFFFFFF, false);
        }
        ctx.drawText(textRenderer, Text.translatable("gui.smartinfrastructure.plc.footer", pos, nodes.size()), 10, height - 30, 0xAAAAAA, false);
    }
}
