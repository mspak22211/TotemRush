package com.totemrush.client.screen;

import com.totemrush.client.TotemRushClient;
import com.totemrush.client.config.ModConfig;
import com.totemrush.core.Difficulty;
import com.totemrush.core.GuiScales;
import com.totemrush.core.Rect;
import net.minecraft.client.gui.Click;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ClickableWidget;
import net.minecraft.text.MutableText;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;

public final class MainMenuScreen extends TotemRushScreen {
    public MainMenuScreen(Screen parent) {
        super(parent, Text.literal("Totem Rush"));
    }

    private Rect button(int row) {
        return new Rect(localWidth / 2 - 100, localHeight / 2 - 34 + row * 24, 200, 20);
    }

    @Override
    protected void draw(DrawContext context, double mouseX, double mouseY) {
        context.drawCenteredTextWithShadow(textRenderer, title, localWidth / 2, localHeight / 2 - 56,
                VanillaDraw.WHITE);
        drawButton(context, button(0), scaleLabel(), mouseX, mouseY);
        drawButton(context, button(1), Text.literal("Start Totem Practice"), mouseX, mouseY);
        drawButton(context, button(2), difficultyLabel(), mouseX, mouseY);
    }

    private Text scaleLabel() {
        String label = "GUI Scale: " + selection.level() + " - " + GuiScales.levelName(selection.level());
        if (pixelScale < selection.pixelScale()) label += " (capped)";
        return Text.literal(label);
    }

    private Text difficultyLabel() {
        Difficulty difficulty = TotemRushClient.config().difficulty();
        MutableText word = Text.literal(difficulty.label);
        if (difficulty == Difficulty.HARD) word.formatted(Formatting.RED);
        return Text.literal("Difficulty: ").append(word);
    }

    private void drawButton(DrawContext context, Rect r, Text label, double mouseX, double mouseY) {
        String sprite = r.contains(mouseX, mouseY) ? "widget/button_highlighted" : "widget/button";
        VanillaDraw.sprite(context, sprite, r.x(), r.y(), r.width(), r.height());
        context.drawCenteredTextWithShadow(textRenderer, label, r.x() + r.width() / 2, r.y() + 6, VanillaDraw.WHITE);
    }

    @Override
    protected void onClick(Click click, double x, double y) {
        if (click.button() != 0) return;
        ModConfig config = TotemRushClient.config();
        if (button(0).contains(x, y)) {
            clickSound();
            config.setGuiScale(selection.next());
            updateScale();
        } else if (button(1).contains(x, y)) {
            clickSound();
            client.setScreen(new PracticeScreen(parent));
        } else if (button(2).contains(x, y)) {
            clickSound();
            config.setDifficulty(config.difficulty().next());
        }
    }

    private void clickSound() {
        ClickableWidget.playClickSound(client.getSoundManager());
    }

    @Override
    protected void onToggle() {
        TotemRushClient.close(client, parent);
    }
}
