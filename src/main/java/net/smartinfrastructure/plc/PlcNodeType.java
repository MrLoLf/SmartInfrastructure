package net.smartinfrastructure.plc;

public enum PlcNodeType {
    INPUT_REDSTONE,
    CONSTANT,
    AND,
    OR,
    NOT,
    XOR,
    TIMER,
    COUNTER,
    DELAY,
    COMPARATOR,
    BUFFER,
    RANDOM,
    PULSE,
    ADD,
    SUBTRACT,
    SR_LATCH,
    NAND,
    NOR,
    XNOR,
    THRESHOLD,
    OUTPUT;

    public int defaultParam() {
        return switch (this) {
            case CONSTANT -> 15;
            case TIMER -> 20;
            case COUNTER -> 5;
            case DELAY -> 10;
            default -> 0;
        };
    }

    public int inputCount() {
        return switch (this) {
            case INPUT_REDSTONE, CONSTANT, TIMER, RANDOM -> 0;
            case NOT, DELAY, BUFFER, PULSE -> 1;
            case NAND, NOR, XNOR, COMPARATOR, ADD, SUBTRACT, SR_LATCH -> 2;
            case THRESHOLD -> 1;
            default -> 2; // AND, OR, XOR, COUNTER (COUNTER uses input 0), OUTPUT
        };
    }
}
