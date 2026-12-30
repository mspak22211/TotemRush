package com.totemrush.client.screen;

import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.client.util.Window;

import java.util.HashSet;
import java.util.Set;

/** Filters out keyboard auto-repeat, so holding a key counts as one press. */
public final class HeldKeys {
    private static final Set<Integer> HELD = new HashSet<>();

    private HeldKeys() {}

    /** @return false if the key was already down (an auto-repeat). */
    static boolean press(int key) {
        return key < 0 || HELD.add(key);
    }

    static void release(int key) {
        HELD.remove(key);
    }

    /** Forgets keys whose release was never delivered to us. */
    static void prune(Window window) {
        HELD.removeIf(key -> !InputUtil.isKeyPressed(window, key));
    }

    public static void clear() {
        HELD.clear();
    }

    public static void holdBoundKey(KeyBinding binding) {
        InputUtil.Key key = KeyBindingHelper.getBoundKeyOf(binding);
        if (key.getCategory() == InputUtil.Type.KEYSYM && key.getCode() >= 0) {
            HELD.add(key.getCode());
        }
    }
}
