package com.totemrush.core;

import java.util.List;
import java.util.Random;
import java.util.Set;
import java.util.TreeSet;

/** Dependency-free tests for the game rules. Run with: gradlew coreTest */
public final class CoreTests {
    private static int checks;

    public static void main(String[] args) {
        eligiblePositions();
        specExamples();
        everyStartPosition();
        randomRolls();
        eitherOrderCompletesPair();
        invalidActions();
        timer();
        pairTiming();
        accuracyMaths();
        guiScales();
        layout();
        System.out.println("All " + checks + " checks passed.");
    }

    private static void check(boolean condition, String message) {
        checks++;
        if (!condition) throw new AssertionError(message);
    }

    /** Slot numbers as written in the spec (1-based). */
    private static Set<Integer> seconds(int slot, Difficulty difficulty) {
        Set<Integer> out = new TreeSet<>();
        for (int i : SpawnRules.validSecondPositions(slot - 1, difficulty)) out.add(i + 1);
        return out;
    }

    private static void eligiblePositions() {
        Set<Integer> slots = new TreeSet<>();
        for (int i : SpawnRules.ELIGIBLE) slots.add(i + 1);
        check(slots.equals(Set.of(2, 3, 4, 5, 6, 7, 8, 11, 12, 13, 14, 15, 16, 17)), "eligible " + slots);
    }

    private static void specExamples() {
        check(seconds(4, Difficulty.NORMAL).equals(Set.of(3, 5, 12, 13, 14)), "normal 4");
        check(seconds(2, Difficulty.HARD).equals(Set.of(3, 4, 11, 12, 13)), "hard 2");
        check(seconds(15, Difficulty.HARD).equals(Set.of(4, 5, 6, 7, 8, 13, 14, 16, 17)), "hard 15");
        check(seconds(5, Difficulty.HARD).equals(Set.of(3, 4, 6, 7, 12, 13, 14, 15, 16)), "hard 5");
        // Boundaries, including the symmetric "row above" reading.
        check(seconds(2, Difficulty.NORMAL).equals(Set.of(3, 11, 12)), "normal 2");
        check(seconds(8, Difficulty.NORMAL).equals(Set.of(7, 16, 17)), "normal 8");
        check(seconds(11, Difficulty.NORMAL).equals(Set.of(2, 3, 12)), "normal 11");
        check(seconds(17, Difficulty.NORMAL).equals(Set.of(7, 8, 16)), "normal 17");
        check(seconds(8, Difficulty.HARD).equals(Set.of(6, 7, 15, 16, 17)), "hard 8");
        check(seconds(11, Difficulty.HARD).equals(Set.of(2, 3, 4, 12, 13)), "hard 11");
        check(seconds(17, Difficulty.HARD).equals(Set.of(6, 7, 8, 15, 16)), "hard 17");
    }

    private static void everyStartPosition() {
        for (Difficulty difficulty : Difficulty.values()) {
            for (int first : SpawnRules.ELIGIBLE) {
                List<Integer> options = SpawnRules.validSecondPositions(first, difficulty);
                check(!options.isEmpty() && !options.contains(first), "options for " + first);
                for (int second : SpawnRules.ELIGIBLE) {
                    int dc = Math.abs(first % 9 - second % 9);
                    int dr = Math.abs(first / 9 - second / 9);
                    boolean expected = first != second && dr <= 1
                            && dc <= (difficulty == Difficulty.HARD ? 2 : 1);
                    check(options.contains(second) == expected, difficulty + " " + first + "->" + second);
                }
            }
        }
    }

    private static void randomRolls() {
        for (Difficulty difficulty : Difficulty.values()) {
            Random random = new Random(7);
            Set<Integer> firsts = new TreeSet<>();
            Set<String> pairs = new TreeSet<>();
            for (int i = 0; i < 100_000; i++) {
                SpawnRules.Pair pair = SpawnRules.roll(random, difficulty);
                check(pair.first() != pair.second(), "duplicate");
                check(SpawnRules.validSecondPositions(pair.first(), difficulty).contains(pair.second()), "range");
                firsts.add(pair.first());
                pairs.add(pair.first() + "-" + pair.second());
            }
            int possible = 0;
            for (int first : SpawnRules.ELIGIBLE) {
                possible += SpawnRules.validSecondPositions(first, difficulty).size();
            }
            check(firsts.size() == 14, "all first positions reached");
            check(pairs.size() == possible, "all pairs reached");
        }
    }

    private static SlotRef main(int index) {
        return new SlotRef(SlotRef.Area.MAIN, index);
    }

    private static PracticeSession session() {
        return new PracticeSession(Difficulty.NORMAL, new Random(1));
    }

    private static void ticks(PracticeSession s, int count) {
        for (int i = 0; i < count; i++) s.tick();
    }

    private static void eitherOrderCompletesPair() {
        for (int hotbar = 0; hotbar < 9; hotbar++) {
            PracticeSession s = session();
            check(s.moveToOffhand(main(s.firstTotem())) == PracticeSession.Outcome.PLACED, "offhand first");
            check(s.moveToHotbar(main(s.secondTotem()), hotbar) == PracticeSession.Outcome.PAIR_COMPLETED, "then bar");
            check(s.score() == 1000 && s.completedPairs() == 1, "score");
            // Refresh is immediate.
            check(s.firstTotem() >= 0 && s.secondTotem() >= 0, "new pair");
            check(!s.isOffhandFilled() && s.hotbarFilled() == PracticeSession.NONE, "cleared");
            check(s.moveToHotbar(main(s.secondTotem()), hotbar) == PracticeSession.Outcome.PLACED, "bar first");
            check(s.moveToOffhand(main(s.firstTotem())) == PracticeSession.Outcome.PAIR_COMPLETED, "then offhand");
            check(s.score() == 2000, "score 2");
        }
    }

    private static void invalidActions() {
        PracticeSession s = session();
        int empty = 26;
        check(s.moveToOffhand(main(empty)) == PracticeSession.Outcome.MISS, "empty slot");
        check(s.moveToHotbar(null, 0) == PracticeSession.Outcome.MISS, "no slot");
        check(s.moveToHotbar(new SlotRef(SlotRef.Area.HOTBAR, 0), 1) == PracticeSession.Outcome.MISS, "hotbar slot");
        ticks(s, 100);
        check(!s.isStarted() && s.remainingTicks() == 1200, "misses do not start the timer");
        check(s.accuracy() == 0.0, "all misses");

        s.moveToOffhand(main(s.firstTotem()));
        check(s.moveToOffhand(main(s.secondTotem())) == PracticeSession.Outcome.MISS, "offhand occupied");
        s = session();
        s.moveToHotbar(main(s.firstTotem()), 2);
        check(s.moveToHotbar(main(s.secondTotem()), 2) == PracticeSession.Outcome.MISS, "same hotbar slot");
        check(s.moveToHotbar(main(s.secondTotem()), 3) == PracticeSession.Outcome.MISS, "second hotbar slot");
        check(s.score() == 0 && s.misses() == 2, "no points, two misses");
    }

    private static void timer() {
        PracticeSession s = session();
        s.moveToOffhand(main(s.firstTotem()));
        ticks(s, 1199);
        check(!s.isFinished() && s.remainingTicks() == 1, "one tick left");
        s.tick();
        check(s.isFinished() && s.results().durationTicks() == 1200, "ends at 1200");
        check(s.moveToHotbar(main(s.secondTotem()), 0) == PracticeSession.Outcome.IGNORED, "closed");
        check(s.results().score() == 0 && s.results().misses() == 0, "unchanged");

        s = session();
        s.moveToOffhand(main(s.firstTotem()));
        ticks(s, 200);
        s.end();
        ticks(s, 50);
        check(s.results().durationTicks() == 200, "early exit after 10 s");

        s = session();
        s.end();
        check(s.results().durationTicks() == 0, "exit before start");
        check(s.results().fastestPairTicks() == -1 && s.results().slowestPairTicks() == -1, "no pairs");
    }

    private static void pairTiming() {
        PracticeSession s = session();
        s.moveToOffhand(main(s.firstTotem()));
        ticks(s, 12);
        s.moveToHotbar(main(s.secondTotem()), 0);
        ticks(s, 100); // waiting before the next pair does not count
        s.moveToHotbar(main(s.firstTotem()), 4);
        ticks(s, 31);
        s.moveToOffhand(main(s.secondTotem()));
        ticks(s, 7);
        s.moveToOffhand(main(s.firstTotem()));
        ticks(s, 5);
        s.moveToHotbar(main(s.secondTotem()), 8);
        SessionResults r = s.results();
        check(r.fastestPairTicks() == 5 && r.slowestPairTicks() == 31, "fastest/slowest " + r);
        check(r.completedPairs() == 3 && r.score() == 3000, "three pairs");
    }

    private static void accuracyMaths() {
        check(PracticeSession.accuracy(0, 0) == 100.0, "start");
        check(PracticeSession.accuracy(9, 1) == 90.0, "90");
        check(Math.abs(PracticeSession.accuracy(2, 1) - 66.6667) < 0.001, "two thirds");
        PracticeSession s = session();
        s.moveToOffhand(null);
        s.moveToOffhand(main(s.firstTotem()));
        s.moveToHotbar(main(s.secondTotem()), 0);
        check(Math.abs(s.accuracy() - 66.6667) < 0.001, "pre-start miss counts");
    }

    private static void guiScales() {
        for (int current = 1; current <= 9; current++) {
            check(GuiScales.matching(current).pixelScale() == current, "default matches " + current);
        }
        GuiScales.Selection s = GuiScales.matching(3);
        for (int i = 0; i < 5; i++) s = s.next();
        check(s.level() == 3, "cycles through five levels");
        check(GuiScales.effective(4, 1920, 1080, 4) == 4, "vanilla scale honoured");
        check(GuiScales.effective(5, 1920, 1080, 4) == 5, "largest fits at 1080p");
        check(GuiScales.effective(5, 1280, 720, 3) == 3, "capped at 720p");
        check(GuiScales.effective(4, 1280, 960, 4) == 4, "never below what vanilla allows");
    }

    private static void layout() {
        for (int[] size : new int[][] {{320, 240}, {384, 216}, {427, 240}, {480, 270}, {960, 540}, {1920, 1080}}) {
            PracticeLayout l = PracticeLayout.of(size[0], size[1]);
            check(!l.info().intersects(l.panel()), "info off panel");
            check(l.info().x() >= 0 && l.info().y() + l.info().height() <= size[1], "info on screen");
            for (int x = -50; x <= size[0] + 50; x += 7) {
                for (int y = -50; y <= size[1] + 50; y += 7) {
                    Rect n = l.placeNotice(x, y, 30, 11);
                    check(!n.intersects(l.panel()) && !n.intersects(l.info()), "notice clear " + x + "," + y);
                    check(n.x() >= 0 && n.y() >= 0 && n.x() + 30 <= size[0] && n.y() + 11 <= size[1], "on screen");
                }
            }
        }
        check(InventoryLayout.slotAt(8, 84).ref().equals(main(0)), "slot 1");
        check(InventoryLayout.slotAt(77, 62).ref().area() == SlotRef.Area.OFFHAND, "offhand");
        check(InventoryLayout.slotAt(1, 1) == null, "border");
    }
}
