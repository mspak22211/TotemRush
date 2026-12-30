package com.totemrush.core;

public record Rect(int x, int y, int width, int height) {
    public boolean intersects(Rect other) {
        return x < other.x + other.width && other.x < x + width
                && y < other.y + other.height && other.y < y + height;
    }

    public boolean contains(double px, double py) {
        return px >= x && px < x + width && py >= y && py < y + height;
    }
}
