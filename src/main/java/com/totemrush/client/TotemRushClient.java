package com.totemrush.client;

import com.totemrush.client.config.ModConfig;
import com.totemrush.client.screen.HeldKeys;
import com.totemrush.client.screen.MainMenuScreen;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.util.Identifier;
import org.lwjgl.glfw.GLFW;

public final class TotemRushClient implements ClientModInitializer {
    public static final String MOD_ID = "totemrush";

    private static KeyBinding toggleKey;
    private static ModConfig config;
    private static boolean swallowToggle;

    @Override
    public void onInitializeClient() {
        config = ModConfig.load(FabricLoader.getInstance().getConfigDir().resolve(MOD_ID + ".json"));
        toggleKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.totemrush.open",
                InputUtil.Type.KEYSYM,
                GLFW.GLFW_KEY_O,
                KeyBinding.Category.create(Identifier.of(MOD_ID, "main"))));
        ClientTickEvents.END_CLIENT_TICK.register(TotemRushClient::onEndTick);
    }

    private static void onEndTick(MinecraftClient client) {
        boolean pressed = false;
        while (toggleKey.wasPressed()) pressed = true;
        if (swallowToggle) {
            // A press that just closed one of our screens must not reopen the menu.
            swallowToggle = false;
            return;
        }
        if (pressed && client.currentScreen == null && client.player != null) {
            HeldKeys.clear();
            HeldKeys.holdBoundKey(toggleKey);
            client.setScreen(new MainMenuScreen(null));
        }
    }

    /** Leaves Totem Rush and returns to whatever was open before it. */
    public static void close(MinecraftClient client, Screen parent) {
        swallowToggle = true;
        HeldKeys.clear();
        client.setScreen(parent);
    }

    public static KeyBinding toggleKey() {
        return toggleKey;
    }

    public static ModConfig config() {
        return config;
    }
}
