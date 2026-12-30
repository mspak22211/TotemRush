package com.totemrush.client.screen;

import com.totemrush.client.TotemRushClient;
import com.totemrush.core.InventoryLayout;
import com.totemrush.core.PracticeSession;
import com.totemrush.core.SessionResults;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;

import java.util.Locale;

/** Results, drawn in a panel with exactly the practice inventory's position and size. */
public final class ResultsScreen extends TotemRushScreen {
    private static final int LIGHT_BLUE = 0xFF7FD4FF;
    private static final int DARK_BLUE = 0xFF00003C;

    private final SessionResults results;

    ResultsScreen(Screen parent, SessionResults results) {
        super(parent, Text.literal("Totem Rush Results"));
        this.results = results;
    }

    @Override
    public void renderBackground(DrawContext context, int mouseX, int mouseY, float deltaTicks) {
        renderInGameBackground(context);
    }

    @Override
    protected void draw(DrawContext context, double mouseX, double mouseY) {
        int left = (localWidth - InventoryLayout.WIDTH) / 2;
        int top = (localHeight - InventoryLayout.HEIGHT) / 2;
        VanillaDraw.blankPanel(context, left, top, InventoryLayout.WIDTH, InventoryLayout.HEIGHT);
        VanillaDraw.centered(context, textRenderer, "Totem Rush Results", left + 88, top + 8, VanillaDraw.TEXT);

        row(context, left, top + 24, "Final Score", Integer.toString(results.score()));
        row(context, left, top + 36, "Accuracy", String.format(Locale.ROOT, "%.1f%%", results.accuracy()));
        row(context, left, top + 48, "Completed Pairs", Integer.toString(results.completedPairs()));
        row(context, left, top + 60, "Total Misses", Integer.toString(results.misses()));
        row(context, left, top + 72, "Duration",
                String.format(Locale.ROOT, "%.1fs", results.durationTicks() / 20.0));

        // Each pair time gets a background that suits its text colour.
        pairBox(context, left + 10, top + 90, 0xFF2B2B2B, LIGHT_BLUE, "Fastest Pair", results.fastestPairTicks());
        pairBox(context, left + 90, top + 90, 0xFFF4F4F4, DARK_BLUE, "Slowest Pair", results.slowestPairTicks());

        VanillaDraw.centered(context, textRenderer,
                "Press " + TotemRushClient.toggleKey().getBoundKeyLocalizedText().getString() + " to close",
                left + 88, top + 146, VanillaDraw.TEXT);
    }

    private void row(DrawContext context, int left, int y, String label, String value) {
        context.drawText(textRenderer, label, left + 10, y, VanillaDraw.TEXT, false);
        context.drawText(textRenderer, value, left + 166 - textRenderer.getWidth(value), y, VanillaDraw.TEXT, false);
    }

    private void pairBox(DrawContext context, int x, int y, int background, int color, String label, int ticks) {
        context.fill(x, y, x + 76, y + 34, 0xFF555555);
        context.fill(x + 1, y + 1, x + 75, y + 33, background);
        String value = ticks == PracticeSession.NONE ? "-" : ticks + (ticks == 1 ? " tick" : " ticks");
        VanillaDraw.centered(context, textRenderer, label, x + 38, y + 6, color);
        VanillaDraw.centered(context, textRenderer, value, x + 38, y + 20, color);
    }

    @Override
    protected void onToggle() {
        TotemRushClient.close(client, parent);
    }
}
