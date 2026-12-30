package com.totemrush.client.screen;

import com.totemrush.client.TotemRushClient;
import com.totemrush.core.GuiScales;
import net.minecraft.client.gui.Click;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.input.KeyInput;
import net.minecraft.client.util.Window;
import net.minecraft.text.Text;
import org.lwjgl.glfw.GLFW;

/**
 * Base for all Totem Rush screens. Subclasses lay out and draw in "local" units at the mod's
 * own GUI scale; this class converts to Minecraft's units. Minecraft's options are never changed.
 */
abstract class TotemRushScreen extends Screen {
    protected final Screen parent;
    protected int localWidth;
    protected int localHeight;
    /** Local units to Minecraft GUI units. */
    private float factor = 1;
    protected GuiScales.Selection selection;
    protected int pixelScale;

    protected TotemRushScreen(Screen parent, Text title) {
        super(title);
        this.parent = parent;
    }

    @Override
    protected void init() {
        updateScale();
    }

    protected void updateScale() {
        Window window = client.getWindow();
        selection = TotemRushClient.config().guiScale(window.getScaleFactor());
        pixelScale = GuiScales.effective(selection.pixelScale(),
                window.getFramebufferWidth(), window.getFramebufferHeight(),
                window.calculateScaleFactor(0, false));
        factor = (float) pixelScale / window.getScaleFactor();
        localWidth = window.getFramebufferWidth() / pixelScale;
        localHeight = window.getFramebufferHeight() / pixelScale;
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float deltaTicks) {
        context.getMatrices().pushMatrix();
        context.getMatrices().scale(factor, factor);
        draw(context, mouseX / factor, mouseY / factor);
        context.getMatrices().popMatrix();
    }

    protected abstract void draw(DrawContext context, double mouseX, double mouseY);

    protected double toLocal(double minecraftCoordinate) {
        return minecraftCoordinate / factor;
    }

    protected double mouseLocalX() {
        return toLocal(client.mouse.getScaledX(client.getWindow()));
    }

    protected double mouseLocalY() {
        return toLocal(client.mouse.getScaledY(client.getWindow()));
    }

    /** The Totem Rush key was pressed while this screen is open. */
    protected abstract void onToggle();

    protected void onEscape() {
        onToggle();
    }

    protected void onKey(KeyInput input) {}

    protected void onClick(Click click, double x, double y) {}

    // Every key and click is consumed here, so none of them reaches gameplay.

    @Override
    public boolean keyPressed(KeyInput input) {
        if (!HeldKeys.press(input.key())) return true;
        if (TotemRushClient.toggleKey().matchesKey(input)) {
            onToggle();
        } else if (input.key() == GLFW.GLFW_KEY_ESCAPE) {
            onEscape();
        } else {
            onKey(input);
        }
        return true;
    }

    @Override
    public boolean keyReleased(KeyInput input) {
        HeldKeys.release(input.key());
        return true;
    }

    @Override
    public boolean mouseClicked(Click click, boolean doubled) {
        if (TotemRushClient.toggleKey().matchesMouse(click)) {
            onToggle();
        } else {
            onClick(click, toLocal(click.x()), toLocal(click.y()));
        }
        return true;
    }

    @Override
    public void tick() {
        HeldKeys.prune(client.getWindow());
    }

    @Override
    public boolean shouldPause() {
        return false;
    }
}
