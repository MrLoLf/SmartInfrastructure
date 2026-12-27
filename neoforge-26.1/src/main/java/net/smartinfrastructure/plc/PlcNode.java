package net.smartinfrastructure.plc;

import java.util.ArrayList;
import java.util.List;

/** Immutable node definition. inputs[i] = source node id, or -1 for unconnected. */
public record PlcNode(int id, PlcNodeType type, int param, List<Integer> inputs) {
    public PlcNode {
        inputs = List.copyOf(inputs);
        if (inputs.size() < type.inputCount()) {
            List<Integer> padded = new ArrayList<>(inputs);
            while (padded.size() < type.inputCount()) padded.add(-1);
            inputs = List.copyOf(padded);
        }
    }

    public PlcNode(int id, PlcNodeType type, int param) {
        this(id, type, param, List.of());
    }

    public static PlcNode of(int id, PlcNodeType type, int param, int... inputs) {
        List<Integer> list = new ArrayList<>();
        for (int i : inputs) list.add(i);
        return new PlcNode(id, type, param, list);
    }

    public PlcNode withParam(int newParam) {
        return new PlcNode(id, type, newParam, inputs);
    }

    public PlcNode withInput(int index, int sourceId) {
        List<Integer> copy = new ArrayList<>(inputs);
        while (copy.size() <= index) copy.add(-1);
        copy.set(index, sourceId);
        return new PlcNode(id, type, param, copy);
    }
}
