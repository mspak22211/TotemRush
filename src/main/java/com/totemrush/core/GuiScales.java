package com.totemrush.core;

/**
 * The mod's own GUI scale. A "pixel scale" is the number of screen pixels per GUI unit,
 * the same thing Minecraft's GUI Scale option controls.
 */
public final class GuiScales {
    public static final int MIN_LEVEL = 1;
    public static final int MAX_LEVEL = 5;
    /** Smallest screen (in GUI units) that fits the inventory with the info box beside it. */
    static final int SIDE_LAYOUT_WIDTH = 376;
    static final int SIDE_LAYOUT_HEIGHT = 200;

    /** level is what the button shows; offset is non-zero only if Minecraft's scale was above 5. */
    public record Selection(int level, int offset) {
        public int pixelScale() {
            return level + offset;
        }

        public Selection next() {
            return new Selection(level >= MAX_LEVEL ? MIN_LEVEL : level + 1, offset);
        }
    }

    private GuiScales() {}

    public static Selection matching(int minecraftScaleFactor) {
        int current = Math.max(1, minecraftScaleFactor);
        int level = Math.min(MAX_LEVEL, current);
        return new Selection(level, current - level);
    }

    /**
     * The scale actually drawn. Any scale Minecraft itself would allow for this window is
     * always honoured; larger ones only while everything still fits.
     */
    public static int effective(int requested, int framebufferWidth, int framebufferHeight, int minecraftMaxScale) {
        for (int scale = requested; scale > 1; scale--) {
            boolean fits = framebufferWidth / scale >= SIDE_LAYOUT_WIDTH
                    && framebufferHeight / scale >= SIDE_LAYOUT_HEIGHT;
            if (scale <= minecraftMaxScale || fits) return scale;
        }
        return 1;
    }

    public static String levelName(int level) {
        return switch (level) {
            case 1 -> "Smallest";
            case 2 -> "Small";
            case 3 -> "Medium";
            case 4 -> "Large";
            default -> "Largest";
        };
    }
}
