package com.totemrush.core;

/** How far the second totem may spawn from the first, in grid cells. */
public enum Difficulty {
    NORMAL("Normal", 1, 1),
    HARD("Hard", 2, 1);

    public final String label;
    public final int columnRange;
    public final int rowRange;

    Difficulty(String label, int columnRange, int rowRange) {
        this.label = label;
        this.columnRange = columnRange;
        this.rowRange = rowRange;
    }

    public Difficulty next() {
        return this == NORMAL ? HARD : NORMAL;
    }
}
