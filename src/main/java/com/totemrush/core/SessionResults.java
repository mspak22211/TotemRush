package com.totemrush.core;

/** Immutable snapshot of a finished session. Pair times are -1 when no pair was completed. */
public record SessionResults(
        int score,
        int completedPairs,
        int correctActions,
        int misses,
        int fastestPairTicks,
        int slowestPairTicks,
        int durationTicks) {

    public double accuracy() {
        return PracticeSession.accuracy(correctActions, misses);
    }
}
