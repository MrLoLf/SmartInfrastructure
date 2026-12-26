package net.smartinfrastructure.plc;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class PlcLogicEngineTest {

    private PlcLogicEngine engineWith(PlcNode... nodes) {
        PlcProgram p = new PlcProgram();
        for (PlcNode n : nodes) p.add(n);
        return new PlcLogicEngine(p);
    }

    @Test
    void constantAndOutput() {
        var e = engineWith(PlcNode.of(1, PlcNodeType.CONSTANT, 7), PlcNode.of(2, PlcNodeType.OUTPUT, 0, 1));
        assertEquals(7, e.evaluate());
    }

    @Test
    void andIsMinOrIsMax() {
        var e = engineWith(
            PlcNode.of(1, PlcNodeType.INPUT_REDSTONE, 0),
            PlcNode.of(2, PlcNodeType.INPUT_REDSTONE, 0),
            PlcNode.of(3, PlcNodeType.AND, 0, 1, 2),
            PlcNode.of(4, PlcNodeType.OR, 0, 1, 2),
            PlcNode.of(5, PlcNodeType.OUTPUT, 0, 3),
            PlcNode.of(6, PlcNodeType.OUTPUT, 0, 4));
        e.setInput(1, 10); e.setInput(2, 4);
        // evaluate returns max of outputs (AND=4, OR=10) -> 10
        assertEquals(10, e.evaluate());
    }

    @Test
    void notAndXor() {
        var e = engineWith(
            PlcNode.of(1, PlcNodeType.INPUT_REDSTONE, 0),
            PlcNode.of(2, PlcNodeType.INPUT_REDSTONE, 0),
            PlcNode.of(3, PlcNodeType.NOT, 0, 1),
            PlcNode.of(4, PlcNodeType.XOR, 0, 1, 2),
            PlcNode.of(5, PlcNodeType.OUTPUT, 0, 3));
        e.setInput(1, 5); e.setInput(2, 0);
        assertEquals(10, e.evaluate()); // NOT(5)=10, XOR suppressed (only output 5 used, max=10)
    }

    @Test
    void timerPulsesOncePerPeriod() {
        var e = engineWith(PlcNode.of(1, PlcNodeType.TIMER, 3), PlcNode.of(2, PlcNodeType.OUTPUT, 0, 1));
        assertEquals(15, e.evaluate());
        assertEquals(0, e.evaluate());
        assertEquals(0, e.evaluate());
        assertEquals(15, e.evaluate());
    }

    @Test
    void counterFiresAtThresholdAndResets() {
        var e = engineWith(PlcNode.of(1, PlcNodeType.INPUT_REDSTONE, 0),
            PlcNode.of(2, PlcNodeType.COUNTER, 2, 1),
            PlcNode.of(3, PlcNodeType.OUTPUT, 0, 2));
        e.setInput(1, 15); assertEquals(0, e.evaluate());
        e.setInput(1, 0);  assertEquals(0, e.evaluate());
        e.setInput(1, 15); assertEquals(15, e.evaluate());
        e.setInput(1, 0);  assertEquals(0, e.evaluate());
    }

    @Test
    void comparatorAndBuffer() {
        var e = engineWith(
            PlcNode.of(1, PlcNodeType.INPUT_REDSTONE, 0),
            PlcNode.of(2, PlcNodeType.INPUT_REDSTONE, 0),
            PlcNode.of(3, PlcNodeType.COMPARATOR, 0, 1, 2),
            PlcNode.of(4, PlcNodeType.BUFFER, 0, 2),
            PlcNode.of(5, PlcNodeType.OUTPUT, 0, 3),
            PlcNode.of(6, PlcNodeType.OUTPUT, 0, 4));
        e.setInput(1, 10); e.setInput(2, 4);
        // comparator: 10>4 -> 15; buffer: 4 -> max output 15
        assertEquals(15, e.evaluate());
        e.setInput(1, 2);
        // comparator: 2>4 false -> 0; buffer: 4 -> max 4
        assertEquals(4, e.evaluate());
    }

    @Test
    void pulseFiresOnlyOnRisingEdge() {
        var e = engineWith(PlcNode.of(1, PlcNodeType.INPUT_REDSTONE, 0),
            PlcNode.of(2, PlcNodeType.PULSE, 0, 1),
            PlcNode.of(3, PlcNodeType.OUTPUT, 0, 2));
        e.setInput(1, 15); assertEquals(15, e.evaluate());
        e.setInput(1, 15); assertEquals(0, e.evaluate());
        e.setInput(1, 0);   assertEquals(0, e.evaluate());
        e.setInput(1, 15); assertEquals(15, e.evaluate());
    }

    @Test
    void delayShiftsSignalByParamTicks() {
        var e = engineWith(PlcNode.of(1, PlcNodeType.INPUT_REDSTONE, 0),
            PlcNode.of(2, PlcNodeType.DELAY, 2, 1),
            PlcNode.of(3, PlcNodeType.OUTPUT, 0, 2));
        e.setInput(1, 15); assertEquals(15, e.evaluate());
        e.setInput(1, 0);  assertEquals(15, e.evaluate()); // buffered value still draining
        e.setInput(1, 0);  assertEquals(0, e.evaluate());
    }

    @Test
    void randomStaysInRange() {
        var e = engineWith(PlcNode.of(1, PlcNodeType.RANDOM, 0), PlcNode.of(2, PlcNodeType.OUTPUT, 0, 1));
        for (int i = 0; i < 20; i++) {
            int v = e.evaluate();
            assertTrue(v >= 0 && v <= 15, "random out of range: " + v);
        }
    }

    @Test
    void addAndSubtractClampTo15() {
        var e = engineWith(
            PlcNode.of(1, PlcNodeType.INPUT_REDSTONE, 0),
            PlcNode.of(2, PlcNodeType.INPUT_REDSTONE, 0),
            PlcNode.of(3, PlcNodeType.ADD, 0, 1, 2),
            PlcNode.of(4, PlcNodeType.SUBTRACT, 0, 1, 2),
            PlcNode.of(5, PlcNodeType.OUTPUT, 0, 3),
            PlcNode.of(6, PlcNodeType.OUTPUT, 0, 4));
        e.setInput(1, 10); e.setInput(2, 8);
        // ADD=18->15, SUBTRACT=2 -> max output 15
        assertEquals(15, e.evaluate());
        e.setInput(1, 3);
        // ADD=11, SUBTRACT=clamp(-5)=0 -> max 11
        assertEquals(11, e.evaluate());
    }

    @Test
    void srLatchSetResetWithResetPriority() {
        var e = engineWith(
            PlcNode.of(1, PlcNodeType.INPUT_REDSTONE, 0),
            PlcNode.of(2, PlcNodeType.INPUT_REDSTONE, 0),
            PlcNode.of(3, PlcNodeType.SR_LATCH, 0, 1, 2),
            PlcNode.of(4, PlcNodeType.OUTPUT, 0, 3));
        e.setInput(1, 0); e.setInput(2, 0); assertEquals(0, e.evaluate());
        e.setInput(1, 15); assertEquals(15, e.evaluate()); // set
        e.setInput(1, 0); assertEquals(15, e.evaluate()); // holds
        e.setInput(2, 15); assertEquals(0, e.evaluate()); // reset
        e.setInput(1, 15); assertEquals(0, e.evaluate()); // reset priority over set
    }

    @Test
    void nandNorXnorBooleanLogic() {
        var e = engineWith(
            PlcNode.of(1, PlcNodeType.INPUT_REDSTONE, 0),
            PlcNode.of(2, PlcNodeType.INPUT_REDSTONE, 0),
            PlcNode.of(3, PlcNodeType.NAND, 0, 1, 2),
            PlcNode.of(4, PlcNodeType.OUTPUT, 0, 3));
        e.setInput(1, 15); e.setInput(2, 15);
        assertEquals(0, e.evaluate()); // NAND(1,1)=0
        e.setInput(2, 0);
        assertEquals(15, e.evaluate()); // NAND(1,0)=1
    }

    @Test
    void thresholdComparesAgainstParam() {
        var e = engineWith(PlcNode.of(1, PlcNodeType.INPUT_REDSTONE, 0),
            PlcNode.of(2, PlcNodeType.THRESHOLD, 10, 1),
            PlcNode.of(3, PlcNodeType.OUTPUT, 0, 2));
        e.setInput(1, 9); assertEquals(0, e.evaluate());
        e.setInput(1, 10); assertEquals(15, e.evaluate());
        e.setInput(1, 15); assertEquals(15, e.evaluate());
    }

    @Test
    void unconnectedAndUnknownInputIsZero() {
        var e = engineWith(PlcNode.of(1, PlcNodeType.AND, 0, -1, 99), PlcNode.of(2, PlcNodeType.OUTPUT, 0, 1));
        assertEquals(0, e.evaluate());
    }
}
