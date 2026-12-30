package com.totemrush.client.screen;

import com.totemrush.client.TotemRushClient;
import com.totemrush.client.config.ModConfig;
import com.totemrush.core.InventoryLayout;
import com.totemrush.core.PracticeLayout;
import com.totemrush.core.PracticeSession;
import com.totemrush.core.Rect;
import com.totemrush.core.SlotRef;
import net.minecraft.client.gui.Click;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.input.KeyInput;
import net.minecraft.client.option.GameOptions;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.text.Text;

import java.util.Locale;
import java.util.Random;

/** The simulated inventory. A plain Screen: no ScreenHandler, so nothing is synced to a server. */
public final class PracticeScreen extends TotemRushScreen {
    private static final int MISS_TICKS = 20;
    private static final String[] ARMOR_ICONS = {"helmet", "chestplate", "leggings", "boots"};

    private final PracticeSession session;
    /** Display only. It is never placed in any real inventory. */
    private final ItemStack totem = new ItemStack(Items.TOTEM_OF_UNDYING);
    private PracticeLayout layout;
    private int missTicks;
    private boolean dragging;
    private double grabX;
    private double grabY;

    PracticeScreen(Screen parent) {
        super(parent, Text.literal("Totem Rush Practice"));
        session = new PracticeSession(TotemRushClient.config().difficulty(), new Random());
    }

    @Override
    protected void init() {
        super.init();
        layout = PracticeLayout.of(localWidth, localHeight);
    }

    @Override
    public void tick() {
        super.tick();
        if (missTicks > 0) missTicks--;
        session.tick();
        if (session.isFinished()) showResults();
    }

    private void showResults() {
        session.end();
        client.setScreen(new ResultsScreen(parent, session.results()));
    }

    @Override
    protected void onToggle() {
        showResults();
    }

    private SlotRef hoveredSlot(double x, double y) {
        InventoryLayout.Slot slot = InventoryLayout.slotAt(x - layout.panel().x(), y - layout.panel().y());
        return slot == null ? null : slot.ref();
    }

    private void handle(PracticeSession.Outcome outcome) {
        if (outcome == PracticeSession.Outcome.MISS) missTicks = MISS_TICKS;
    }

    @Override
    protected void onKey(KeyInput input) {
        GameOptions options = client.options;
        if (options.swapHandsKey.matchesKey(input)) {
            handle(session.moveToOffhand(hoveredSlot(mouseLocalX(), mouseLocalY())));
            return;
        }
        for (int i = 0; i < 9; i++) {
            if (options.hotbarKeys[i].matchesKey(input)) {
                handle(session.moveToHotbar(hoveredSlot(mouseLocalX(), mouseLocalY()), i));
                return;
            }
        }
    }

    @Override
    protected void onClick(Click click, double x, double y) {
        if (click.button() == 0 && isNoticeVisible()) {
            Rect notice = noticeRect();
            if (notice.contains(x, y)) {
                dragging = true;
                grabX = x - (notice.x() + notice.width() / 2.0);
                grabY = y - (notice.y() + notice.height() / 2.0);
                return;
            }
        }
        // Offhand and hotbar keys may be bound to mouse buttons.
        GameOptions options = client.options;
        if (options.swapHandsKey.matchesMouse(click)) {
            handle(session.moveToOffhand(hoveredSlot(x, y)));
            return;
        }
        for (int i = 0; i < 9; i++) {
            if (options.hotbarKeys[i].matchesMouse(click)) {
                handle(session.moveToHotbar(hoveredSlot(x, y), i));
                return;
            }
        }
    }

    @Override
    public boolean mouseDragged(Click click, double deltaX, double deltaY) {
        if (dragging) {
            Rect notice = noticeRect();
            Rect moved = layout.placeNotice(toLocal(click.x()) - grabX, toLocal(click.y()) - grabY,
                    notice.width(), notice.height());
            TotemRushClient.config().setMissPosition(
                    moved.x() + moved.width() / 2.0 - layout.panel().x(),
                    moved.y() + moved.height() / 2.0 - layout.panel().y());
        }
        return true;
    }

    @Override
    public boolean mouseReleased(Click click) {
        stopDragging();
        return true;
    }

    @Override
    public void removed() {
        stopDragging();
    }

    private void stopDragging() {
        if (dragging) {
            dragging = false;
            TotemRushClient.config().save();
        }
    }

    /** Before the first placement a grey placeholder is shown so it can be positioned. */
    private boolean isNoticeVisible() {
        return missTicks > 0 || dragging || !session.isStarted();
    }

    private String noticeText() {
        return missTicks == 0 && !session.isStarted() ? "MISS (drag)" : "MISS";
    }

    private Rect noticeRect() {
        ModConfig config = TotemRushClient.config();
        return layout.placeNotice(layout.panel().x() + config.missX(), layout.panel().y() + config.missY(),
                textRenderer.getWidth(noticeText()) + 4, 11);
    }

    @Override
    public void renderBackground(DrawContext context, int mouseX, int mouseY, float deltaTicks) {
        renderInGameBackground(context);
    }

    @Override
    protected void draw(DrawContext context, double mouseX, double mouseY) {
        int left = layout.panel().x();
        int top = layout.panel().y();
        VanillaDraw.inventory(context, left, top);
        context.drawText(textRenderer, Text.translatable("container.crafting"), left + 97, top + 6,
                VanillaDraw.TEXT, false);
        for (int i = 0; i < 4; i++) {
            VanillaDraw.sprite(context, "container/slot/" + ARMOR_ICONS[i], left + 8, top + 8 + i * 18, 16, 16);
        }
        if (!session.isOffhandFilled()) {
            VanillaDraw.sprite(context, "container/slot/shield", left + 77, top + 62, 16, 16);
        }

        InventoryLayout.Slot hovered = InventoryLayout.slotAt(mouseX - left, mouseY - top);
        if (hovered != null) {
            VanillaDraw.sprite(context, "container/slot_highlight_back",
                    left + hovered.x() - 4, top + hovered.y() - 4, 24, 24);
        }
        drawTotem(context, SlotRef.Area.MAIN, session.firstTotem());
        drawTotem(context, SlotRef.Area.MAIN, session.secondTotem());
        drawTotem(context, SlotRef.Area.HOTBAR, session.hotbarFilled());
        if (session.isOffhandFilled()) drawTotem(context, SlotRef.Area.OFFHAND, 0);
        if (hovered != null) {
            VanillaDraw.sprite(context, "container/slot_highlight_front",
                    left + hovered.x() - 4, top + hovered.y() - 4, 24, 24);
        }

        drawInfo(context);
        if (isNoticeVisible()) {
            Rect notice = noticeRect();
            int color = noticeText().equals("MISS") ? 0xFFFF5555 : 0xFFA0A0A0;
            context.drawTextWithShadow(textRenderer, noticeText(), notice.x() + 2, notice.y() + 2, color);
        }
    }

    private void drawTotem(DrawContext context, SlotRef.Area area, int index) {
        if (index == PracticeSession.NONE) return;
        InventoryLayout.Slot slot = InventoryLayout.find(area, index);
        context.drawItem(totem, layout.panel().x() + slot.x(), layout.panel().y() + slot.y());
    }

    private void drawInfo(DrawContext context) {
        Rect info = layout.info();
        context.fill(info.x(), info.y(), info.x() + info.width(), info.y() + info.height(), 0x80000000);
        String time = String.format(Locale.ROOT, "Time: %.1fs", session.remainingTicks() / 20.0);
        String score = "Score: " + session.score();
        String accuracy = String.format(Locale.ROOT, "Accuracy: %.1f%%", session.accuracy());
        String pairs = "Pairs: " + session.completedPairs();
        int x = info.x() + 4;
        int y = info.y() + 3;
        if (layout.infoBeside()) {
            String[] lines = {time, score, accuracy, pairs};
            for (int i = 0; i < lines.length; i++) {
                context.drawTextWithShadow(textRenderer, lines[i], x, y + i * 10, VanillaDraw.WHITE);
            }
        } else {
            context.drawTextWithShadow(textRenderer, time, x, y, VanillaDraw.WHITE);
            context.drawTextWithShadow(textRenderer, score, x + 86, y, VanillaDraw.WHITE);
            context.drawTextWithShadow(textRenderer, accuracy, x, y + 10, VanillaDraw.WHITE);
            context.drawTextWithShadow(textRenderer, pairs, x + 108, y + 10, VanillaDraw.WHITE);
        }
    }
}
