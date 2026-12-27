package net.smartinfrastructure.plc;

import java.util.HashMap;
import java.util.Map;

/**
 * Stateful evaluator for {@link PlcProgram}. Minecraft-independent so it can be unit-tested.
 * Analog signals 0-15. AND=min, OR=max, NOT=15-x, XOR=15 if exactly one input >0 else 0.
 */
public final class PlcLogicEngine {
    private PlcProgram program;
    private final Map<Integer, Integer> inputValues = new HashMap<>();
    private final Map<Integer, Integer> timerPhase = new HashMap<>();
    private final Map<Integer, int[]> counterState = new HashMap<>(); // [count, prevInput]
    private final Map<Integer, java.util.ArrayDeque<Integer>> delayBuffers = new HashMap<>();
    private final Map<Integer, Integer> pulsePrev = new HashMap<>();
    private final Map<Integer, Integer> latchState = new HashMap<>();
    private final java.util.Random random = new java.util.Random(1337L);
    private long tick;

    public PlcLogicEngine(PlcProgram program) {
        this.program = program;
    }

    public void setProgram(PlcProgram program) {
        this.program = program;
        timerPhase.clear();
        counterState.clear();
        delayBuffers.clear();
        pulsePrev.clear();
        latchState.clear();
    }

    public void setInput(int nodeId, int value) {
        inputValues.put(nodeId, clamp(value));
    }

    private static int clamp(int v) {
        return Math.max(0, Math.min(15, v));
    }

    private int inputOf(Map<Integer, Integer> computed, PlcNode node, int index) {
        if (index >= node.inputs().size()) return 0;
        int src = node.inputs().get(index);
        if (src < 0) return 0;
        return computed.getOrDefault(src, 0);
    }

    /** Evaluate one tick. Returns the output signal 0-15 (max of all OUTPUT nodes). */
    public int evaluate() {
        tick++;
        Map<Integer, Integer> computed = new HashMap<>();
        // Iterate until fixpoint (handles nodes defined before their sources).
        for (int pass = 0; pass < program.nodes().size() + 1 && computed.size() < program.nodes().size(); pass++) {
            for (PlcNode node : program.nodes()) {
                if (computed.containsKey(node.id())) continue;
                boolean ready = true;
                for (int src : node.inputs()) {
                    if (src >= 0 && !computed.containsKey(src)) { ready = false; break; }
                }
                if (!ready) continue;
                computed.put(node.id(), evalNode(node, computed));
            }
        }
        int out = 0;
        for (PlcNode node : program.nodes()) {
            if (node.type() == PlcNodeType.OUTPUT) {
                out = Math.max(out, computed.getOrDefault(node.id(), 0));
            }
        }
        return out;
    }

    private int evalNode(PlcNode node, Map<Integer, Integer> computed) {
        return switch (node.type()) {
            case INPUT_REDSTONE -> clamp(inputValues.getOrDefault(node.id(), 0));
            case CONSTANT -> clamp(node.param());
            case AND -> Math.min(inputOf(computed, node, 0), inputOf(computed, node, 1));
            case OR -> Math.max(inputOf(computed, node, 0), inputOf(computed, node, 1));
            case NOT -> 15 - inputOf(computed, node, 0);
            case XOR -> ((inputOf(computed, node, 0) > 0) ^ (inputOf(computed, node, 1) > 0)) ? 15 : 0;
            case TIMER -> {
                int period = Math.max(1, node.param());
                int phase = timerPhase.getOrDefault(node.id(), 0) + 1;
                timerPhase.put(node.id(), phase % period);
                yield phase % period == 1 ? 15 : 0;
            }
            case COUNTER -> {
                int[] st = counterState.computeIfAbsent(node.id(), k -> new int[]{0, 0});
                int in = inputOf(computed, node, 0) > 0 ? 1 : 0;
                if (in == 1 && st[1] == 0) st[0]++;
                st[1] = in;
                if (st[0] >= Math.max(1, node.param())) {
                    st[0] = 0;
                    yield 15;
                }
                yield 0;
            }
            case COMPARATOR -> inputOf(computed, node, 0) > inputOf(computed, node, 1) ? 15 : 0;
            case BUFFER -> inputOf(computed, node, 0);
            case DELAY -> {
                java.util.ArrayDeque<Integer> queue =
                        delayBuffers.computeIfAbsent(node.id(), k -> new java.util.ArrayDeque<>());
                queue.addLast(inputOf(computed, node, 0));
                while (queue.size() > Math.max(1, node.param())) queue.removeFirst();
                yield queue.peekFirst() == null ? 0 : queue.peekFirst();
            }
            case RANDOM -> random.nextInt(16);
            case PULSE -> {
                int in = inputOf(computed, node, 0) > 0 ? 1 : 0;
                int prev = pulsePrev.getOrDefault(node.id(), 0);
                pulsePrev.put(node.id(), in);
                yield (in == 1 && prev == 0) ? 15 : 0;
            }
            case NAND -> (inputOf(computed, node, 0) > 0 && inputOf(computed, node, 1) > 0) ? 0 : 15;
            case NOR -> (inputOf(computed, node, 0) > 0 || inputOf(computed, node, 1) > 0) ? 0 : 15;
            case XNOR -> ((inputOf(computed, node, 0) > 0) == (inputOf(computed, node, 1) > 0)) ? 15 : 0;
            case THRESHOLD -> inputOf(computed, node, 0) >= node.param() ? 15 : 0;
            case ADD -> clamp(inputOf(computed, node, 0) + inputOf(computed, node, 1));
            case SUBTRACT -> clamp(inputOf(computed, node, 0) - inputOf(computed, node, 1));
            case SR_LATCH -> {
                // input 0 = set, input 1 = reset; reset has priority.
                if (inputOf(computed, node, 1) > 0) latchState.put(node.id(), 0);
                else if (inputOf(computed, node, 0) > 0) latchState.put(node.id(), 1);
                yield latchState.getOrDefault(node.id(), 0) == 1 ? 15 : 0;
            }
            case OUTPUT -> inputOf(computed, node, 0);
        };
    }
}
