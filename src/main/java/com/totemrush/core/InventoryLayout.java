package com.totemrush.core;

import java.util.ArrayList;
import java.util.List;

/** Geometry of the vanilla 176x166 player inventory, relative to its top-left corner. */
public final class InventoryLayout {
    public static final int WIDTH = 176;
    public static final int HEIGHT = 166;

    public record Slot(SlotRef ref, int x, int y) {
        /** Same hit box as vanilla: the 16x16 slot plus a 1 unit border. */
        public boolean contains(double px, double py) {
            return px >= x - 1 && px < x + 17 && py >= y - 1 && py < y + 17;
        }
    }

    public static final List<Slot> SLOTS = build();

    private InventoryLayout() {}

    private static List<Slot> build() {
        List<Slot> slots = new ArrayList<>();
        for (int i = 0; i < 27; i++) {
            slots.add(slot(SlotRef.Area.MAIN, i, 8 + (i % 9) * 18, 84 + (i / 9) * 18));
        }
        for (int i = 0; i < 9; i++) {
            slots.add(slot(SlotRef.Area.HOTBAR, i, 8 + i * 18, 142));
        }
        slots.add(slot(SlotRef.Area.OFFHAND, 0, 77, 62));
        for (int i = 0; i < 4; i++) {
            slots.add(slot(SlotRef.Area.ARMOR, i, 8, 8 + i * 18));
        }
        for (int i = 0; i < 4; i++) {
            slots.add(slot(SlotRef.Area.CRAFTING, i, 98 + (i % 2) * 18, 18 + (i / 2) * 18));
        }
        slots.add(slot(SlotRef.Area.CRAFTING, 4, 154, 28));
        return List.copyOf(slots);
    }

    private static Slot slot(SlotRef.Area area, int index, int x, int y) {
        return new Slot(new SlotRef(area, index), x, y);
    }

    /** @return the slot at a point relative to the panel, or null. */
    public static Slot slotAt(double x, double y) {
        for (Slot slot : SLOTS) {
            if (slot.contains(x, y)) return slot;
        }
        return null;
    }

    public static Slot find(SlotRef.Area area, int index) {
        for (Slot slot : SLOTS) {
            if (slot.ref().area() == area && slot.ref().index() == index) return slot;
        }
        throw new IllegalArgumentException(area + " " + index);
    }
}
