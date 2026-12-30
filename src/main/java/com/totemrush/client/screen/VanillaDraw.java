package com.totemrush.client.screen;

import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gl.RenderPipelines;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.util.Identifier;

/** Drawing with vanilla textures, so resource packs apply. */
final class VanillaDraw {
    static final Identifier INVENTORY = Identifier.ofVanilla("textures/gui/container/inventory.png");
    static final int TEXT = 0xFF404040;
    static final int WHITE = 0xFFFFFFFF;

    private VanillaDraw() {}

    static void sprite(DrawContext context, String name, int x, int y, int width, int height) {
        context.drawGuiTexture(RenderPipelines.GUI_TEXTURED, Identifier.ofVanilla(name), x, y, width, height);
    }

    static void inventory(DrawContext context, int x, int y) {
        context.drawTexture(RenderPipelines.GUI_TEXTURED, INVENTORY, x, y, 0f, 0f, 176, 166, 256, 256);
    }

    /** An empty container panel of inventory size, cut from the inventory texture's border. */
    static void blankPanel(DrawContext context, int x, int y, int width, int height) {
        context.fill(x + 4, y + 4, x + width - 4, y + height - 4, 0xFFC6C6C6);
        // corners
        part(context, x, y, 0, 0, 4, 4, 4, 4);
        part(context, x + width - 4, y, 172, 0, 4, 4, 4, 4);
        part(context, x, y + height - 4, 0, 162, 4, 4, 4, 4);
        part(context, x + width - 4, y + height - 4, 172, 162, 4, 4, 4, 4);
        // edges, stretched from one texel row or column
        part(context, x + 4, y, 4, 0, width - 8, 4, 1, 4);
        part(context, x + 4, y + height - 4, 4, 162, width - 8, 4, 1, 4);
        part(context, x, y + 4, 0, 4, 4, height - 8, 4, 1);
        part(context, x + width - 4, y + 4, 172, 4, 4, height - 8, 4, 1);
    }

    private static void part(DrawContext context, int x, int y, int u, int v,
                             int width, int height, int regionWidth, int regionHeight) {
        context.drawTexture(RenderPipelines.GUI_TEXTURED, INVENTORY, x, y, u, v,
                width, height, regionWidth, regionHeight, 256, 256);
    }

    static void centered(DrawContext context, TextRenderer font, String text, int centerX, int y, int color) {
        context.drawText(font, text, centerX - font.getWidth(text) / 2, y, color, false);
    }
}
