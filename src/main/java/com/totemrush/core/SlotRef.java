package com.totemrush.core;

/** A slot of the simulated inventory. Index is 0-based within its area. */
public record SlotRef(Area area, int index) {
    public enum Area { MAIN, HOTBAR, OFFHAND, ARMOR, CRAFTING }
}
