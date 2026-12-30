package com.totemrush.core;

import java.util.ArrayList;
import java.util.List;

/** Where the panel, the info box and the MISS text go on a screen of the given size. */
public record PracticeLayout(int screenWidth, int screenHeight, Rect panel, Rect info, boolean infoBeside) {
    private static final int INFO_WIDTH = 96;
    private static final int GAP = 4;

    public static PracticeLayout of(int screenWidth, int screenHeight) {
        int x = (screenWidth - InventoryLayout.WIDTH) / 2;
        int y = (screenHeight - InventoryLayout.HEIGHT) / 2;
        Rect panel = new Rect(x, y, InventoryLayout.WIDTH, InventoryLayout.HEIGHT);
        boolean beside = x >= INFO_WIDTH + GAP;
        Rect info = beside
                ? new Rect(x - GAP - INFO_WIDTH, y, INFO_WIDTH, 46)
                : new Rect(x, y + InventoryLayout.HEIGHT + GAP, InventoryLayout.WIDTH, 24);
        return new PracticeLayout(screenWidth, screenHeight, panel, info, beside);
    }

    /**
     * Places a box of the given size as close as possible to the wanted centre while staying
     * on screen and off both the inventory and the info box.
     */
    public Rect placeNotice(double centerX, double centerY, int width, int height) {
        Rect wanted = onScreen((int) Math.round(centerX - width / 2.0), (int) Math.round(centerY - height / 2.0),
                width, height);
        if (isFree(wanted)) return wanted;

        List<Integer> xs = new ArrayList<>(List.of(wanted.x()));
        List<Integer> ys = new ArrayList<>(List.of(wanted.y()));
        for (Rect obstacle : List.of(panel, info)) {
            xs.add(obstacle.x() - width);
            xs.add(obstacle.x() + obstacle.width());
            ys.add(obstacle.y() - height);
            ys.add(obstacle.y() + obstacle.height());
        }
        Rect best = wanted;
        long bestDistance = Long.MAX_VALUE;
        for (int x : xs) {
            for (int y : ys) {
                Rect candidate = onScreen(x, y, width, height);
                long dx = candidate.x() - wanted.x();
                long dy = candidate.y() - wanted.y();
                if (isFree(candidate) && dx * dx + dy * dy < bestDistance) {
                    best = candidate;
                    bestDistance = dx * dx + dy * dy;
                }
            }
        }
        return best;
    }

    private boolean isFree(Rect rect) {
        return !rect.intersects(panel) && !rect.intersects(info);
    }

    private Rect onScreen(int x, int y, int width, int height) {
        return new Rect(Math.max(0, Math.min(x, screenWidth - width)),
                Math.max(0, Math.min(y, screenHeight - height)), width, height);
    }
}
