package com.totemrush.core;

import java.util.Random;

/**
 * One practice run. Holds only simulated data: it has no reference to Minecraft,
 * the player or the network.
 */
public final class PracticeSession {
    public static final int SESSION_TICKS = 60 * 20;
    public static final int POINTS_PER_PAIR = 1000;
    public static final int NONE = -1;

    public enum Outcome { PLACED, PAIR_COMPLETED, MISS, IGNORED }

    private final Difficulty difficulty;
    private final Random random;

    private int firstTotem;
    private int secondTotem;
    private boolean offhandFilled;
    private int hotbarFilled = NONE;

    private boolean started;
    private boolean finished;
    private int elapsedTicks;
    private int pairStartTick = NONE;

    private int score;
    private int completedPairs;
    private int correctActions;
    private int misses;
    private int fastest = NONE;
    private int slowest = NONE;

    public PracticeSession(Difficulty difficulty, Random random) {
        this.difficulty = difficulty;
        this.random = random;
        spawnPair();
    }

    private void spawnPair() {
        SpawnRules.Pair pair = SpawnRules.roll(random, difficulty);
        firstTotem = pair.first();
        secondTotem = pair.second();
        offhandFilled = false;
        hotbarFilled = NONE;
        pairStartTick = NONE;
    }

    /** Offhand key pressed while {@code hovered} (may be null) is under the cursor. */
    public Outcome moveToOffhand(SlotRef hovered) {
        if (finished) return Outcome.IGNORED;
        if (!hasTotem(hovered) || offhandFilled) return miss();
        take(hovered.index());
        offhandFilled = true;
        return placed();
    }

    /** Hotbar key {@code hotbarIndex} (0-8) pressed while {@code hovered} is under the cursor. */
    public Outcome moveToHotbar(SlotRef hovered, int hotbarIndex) {
        if (hotbarIndex < 0 || hotbarIndex > 8) {
            throw new IllegalArgumentException("Hotbar index " + hotbarIndex);
        }
        if (finished) return Outcome.IGNORED;
        // Only one totem per round may go to the hotbar.
        if (!hasTotem(hovered) || hotbarFilled != NONE) return miss();
        take(hovered.index());
        hotbarFilled = hotbarIndex;
        return placed();
    }

    private boolean hasTotem(SlotRef slot) {
        return slot != null && slot.area() == SlotRef.Area.MAIN && isTotemAt(slot.index());
    }

    public boolean isTotemAt(int mainIndex) {
        return mainIndex != NONE && (mainIndex == firstTotem || mainIndex == secondTotem);
    }

    private void take(int mainIndex) {
        if (mainIndex == firstTotem) {
            firstTotem = NONE;
        } else {
            secondTotem = NONE;
        }
    }

    private Outcome miss() {
        misses++;
        return Outcome.MISS;
    }

    private Outcome placed() {
        correctActions++;
        started = true;
        if (!offhandFilled || hotbarFilled == NONE) {
            pairStartTick = elapsedTicks;
            return Outcome.PLACED;
        }
        int pairTicks = elapsedTicks - pairStartTick;
        fastest = fastest == NONE ? pairTicks : Math.min(fastest, pairTicks);
        slowest = slowest == NONE ? pairTicks : Math.max(slowest, pairTicks);
        completedPairs++;
        score += POINTS_PER_PAIR;
        spawnPair();
        return Outcome.PAIR_COMPLETED;
    }

    /** Call once per client tick. */
    public void tick() {
        if (finished || !started) return;
        elapsedTicks++;
        if (elapsedTicks >= SESSION_TICKS) finished = true;
    }

    public void end() {
        finished = true;
    }

    public SessionResults results() {
        return new SessionResults(score, completedPairs, correctActions, misses, fastest, slowest, elapsedTicks);
    }

    public static double accuracy(int correct, int misses) {
        int total = correct + misses;
        return total == 0 ? 100.0 : correct * 100.0 / total;
    }

    public double accuracy() { return accuracy(correctActions, misses); }
    public boolean isStarted() { return started; }
    public boolean isFinished() { return finished; }
    public int remainingTicks() { return SESSION_TICKS - elapsedTicks; }
    public int score() { return score; }
    public int completedPairs() { return completedPairs; }
    public int misses() { return misses; }
    public boolean isOffhandFilled() { return offhandFilled; }
    public int hotbarFilled() { return hotbarFilled; }
    public int firstTotem() { return firstTotem; }
    public int secondTotem() { return secondTotem; }
}
