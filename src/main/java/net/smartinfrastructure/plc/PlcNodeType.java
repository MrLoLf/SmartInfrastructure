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
    OUTPUT;

    public int defaultParam() {
        return switch (this) {
            case CONSTANT -> 15;
            case TIMER -> 20;
            case COUNTER -> 5;
            default -> 0;
        };
    }

    public int inputCount() {
        return switch (this) {
            case INPUT_REDSTONE, CONSTANT -> 0;
            case NOT -> 1;
            case TIMER -> 0;
            default -> 2; // AND, OR, XOR, COUNTER (COUNTER uses input 0), OUTPUT
        };
    }
}
