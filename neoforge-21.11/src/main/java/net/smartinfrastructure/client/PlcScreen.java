package net.smartinfrastructure.client;

import net.minecraft.client.gui.GuiGraphics;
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
        super(Component.translatable("gui.smartinfrastructure.plc.title"));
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
            int col = i % 3;
            int row = i / 3;
            addRenderableWidget(Button.builder(Component.translatable("gui.smartinfrastructure.plc.add", type.name()), b -> addNode(type))
                    .bounds(10 + col * 155, 12 + row * 20, 145, 18).build());
        }
        int by = height - 46;
        addRenderableWidget(Button.builder(Component.translatable("gui.smartinfrastructure.plc.param_decrease"), b -> adjustParam(-1)).bounds(10, by, 120, 20).build());
        addRenderableWidget(Button.builder(Component.translatable("gui.smartinfrastructure.plc.param_increase"), b -> adjustParam(1)).bounds(140, by, 120, 20).build());
        addRenderableWidget(Button.builder(Component.translatable("gui.smartinfrastructure.plc.input_next", 0), b -> cycleInput(0)).bounds(270, by, 120, 20).build());
        addRenderableWidget(Button.builder(Component.translatable("gui.smartinfrastructure.plc.input_next", 1), b -> cycleInput(1)).bounds(10, height - 24, 120, 20).build());
        addRenderableWidget(Button.builder(Component.translatable("gui.smartinfrastructure.plc.remove_selected"), b -> removeSelected()).bounds(140, height - 24, 120, 20).build());
        addRenderableWidget(Button.builder(Component.translatable("gui.smartinfrastructure.plc.send_program"), b -> send()).bounds(270, height - 24, 120, 20).build());

        if (width < 520) {
            int lx2 = 10;
            for (Payloads.NodeData n : nodes) {
                addRenderableWidget(Button.builder(Component.translatable("gui.smartinfrastructure.plc.node_button", n.id(), n.type().name()), b -> selectedId = n.id())
                        .bounds(lx2, height - 70, 95, 18).build());
                lx2 += 100;
                if (lx2 > width - 95) break;
            }
        } else {
            int lx = Math.max(10, width - 175), ly = 12;
            for (Payloads.NodeData n : nodes) {
                addRenderableWidget(Button.builder(Component.translatable("gui.smartinfrastructure.plc.node_button", n.id(), n.type().name()), b -> selectedId = n.id())
                        .bounds(lx, ly, 165, 18).build());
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
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        super.render(graphics, mouseX, mouseY, partialTick);
        Payloads.NodeData n = selected();
        if (n != null) {
            graphics.drawString(font, Component.translatable("gui.smartinfrastructure.plc.selected", n.id(), n.type().name(), n.param(), n.inputs()), 430, height - 30, 0xFFFFFF);
        }
        graphics.drawString(font, Component.translatable("gui.smartinfrastructure.plc.footer", pos, nodes.size()), 10, height - 30, 0xAAAAAA);
    }
}
