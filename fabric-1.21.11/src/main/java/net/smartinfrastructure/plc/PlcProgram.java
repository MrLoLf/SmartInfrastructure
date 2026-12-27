package net.smartinfrastructure.plc;

import java.util.ArrayList;
import java.util.List;

/** A PLC program: an ordered list of nodes. Node ids are unique. */
public final class PlcProgram {
    private final List<PlcNode> nodes = new ArrayList<>();

    public List<PlcNode> nodes() {
        return List.copyOf(nodes);
    }

    public void add(PlcNode node) {
        nodes.removeIf(n -> n.id() == node.id());
        nodes.add(node);
    }

    public void remove(int id) {
        nodes.removeIf(n -> n.id() == id);
    }

    public void replace(PlcNode node) {
        add(node);
    }

    public PlcNode get(int id) {
        return nodes.stream().filter(n -> n.id() == id).findFirst().orElse(null);
    }

    public int nextId() {
        return nodes.stream().mapToInt(PlcNode::id).max().orElse(0) + 1;
    }

    public boolean isEmpty() {
        return nodes.isEmpty();
    }

    public PlcProgram copy() {
        PlcProgram p = new PlcProgram();
        p.nodes.addAll(nodes);
        return p;
    }
}
