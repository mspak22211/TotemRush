package com.totemrush.core;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/**
 * Spawn positions on the 9x3 main grid. Indices are 0-based (slot number minus 1),
 * so index = row * 9 + column.
 */
public final class SpawnRules {
    public static final int COLUMNS = 9;
    public static final int ROWS = 3;
    /** Slots 2-8 and 11-17: rows 0-1, columns 1-7. */
    public static final List<Integer> ELIGIBLE = buildEligible();

    public record Pair(int first, int second) {}

    private SpawnRules() {}

    private static List<Integer> buildEligible() {
        List<Integer> slots = new ArrayList<>();
        for (int row = 0; row <= 1; row++) {
            for (int column = 1; column <= 7; column++) {
                slots.add(row * COLUMNS + column);
            }
        }
        return List.copyOf(slots);
    }

    public static List<Integer> validSecondPositions(int first, Difficulty difficulty) {
        if (!ELIGIBLE.contains(first)) {
            throw new IllegalArgumentException("Not a spawn position: " + first);
        }
        List<Integer> result = new ArrayList<>();
        for (int candidate : ELIGIBLE) {
            int columns = Math.abs(candidate % COLUMNS - first % COLUMNS);
            // Range is symmetric: a totem in row 2 may have its partner in row 1.
            int rows = Math.abs(candidate / COLUMNS - first / COLUMNS);
            if (candidate != first && columns <= difficulty.columnRange && rows <= difficulty.rowRange) {
                result.add(candidate);
            }
        }
        return result;
    }

    public static Pair roll(Random random, Difficulty difficulty) {
        int first = ELIGIBLE.get(random.nextInt(ELIGIBLE.size()));
        List<Integer> options = validSecondPositions(first, difficulty);
        return new Pair(first, options.get(random.nextInt(options.size())));
    }
}
