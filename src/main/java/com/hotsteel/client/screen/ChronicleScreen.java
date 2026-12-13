package com.hotsteel.client.screen;

import java.util.List;

import com.hotsteel.lore.Chronicle;

import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.util.FormattedCharSequence;

/**
 * 「热钢手册」阅读界面 — a gilded dark-obsidian tome viewer for the ten-volume
 * Chronicle of the Molten Age, featuring chapter epigraphs, a scrollbar, and
 * prev/next chapter navigation.
 */
public class ChronicleScreen extends Screen {

    private static final int OUTER_MARGIN = 18;
    private static final int LIST_WIDTH = 148;
    private static final int LINE_HEIGHT = 13;
    private static final int ITEM_STEP = 18;

    private static final int TITLE_COLOR = 0xFFC84A;
    private static final int SELECTED_COLOR = 0xFFE07A;
    private static final int SUBTITLE_COLOR = 0xD48A46;
    private static final int IDLE_COLOR = 0xA89E92;
    private static final int BODY_COLOR = 0xE6DFD5;
    private static final int PANEL_BG = 0xDC120A05;
    private static final int HEADER_BG = 0x60381604;
    private static final int PANEL_BORDER = 0xFFB87020;
    private static final int INNER_BORDER = 0x60E09A38;
    private static final int SELECTED_BG = 0x45D07820;

    private int selected = 0;
    private double scroll = 0.0;

    public ChronicleScreen() {
        super(Component.translatable("gui.hotsteel.codex.title"));
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }

    private int panelTop() {
        return OUTER_MARGIN + 22;
    }

    private int panelBottom() {
        return this.height - OUTER_MARGIN;
    }

    private boolean compactLayout() {
        return this.width < 360 || this.height < 180;
    }

    private int firstVisible() {
        int available = Math.max(1, (panelBottom() - panelTop() - 30) / ITEM_STEP);
        return Math.max(0, this.selected - available + 1);
    }

    private int bodyLeft() {
        return compactLayout() ? OUTER_MARGIN + 8 : OUTER_MARGIN + LIST_WIDTH + 14;
    }

    private int bodyRight() {
        return this.width - OUTER_MARGIN - 16;
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        this.renderBackground(graphics, mouseX, mouseY, partialTick);
        Font font = this.font;
        int top = panelTop();
        int bottom = panelBottom();

        // Top title banner
        graphics.drawCenteredString(font, this.title, this.width / 2, OUTER_MARGIN + 2, TITLE_COLOR);

        // --- Left pane: chapter index ---
        if (!compactLayout()) drawFramedPanel(graphics, OUTER_MARGIN, top, OUTER_MARGIN + LIST_WIDTH, bottom);

        List<Chronicle.Chapter> chapters = Chronicle.CHAPTERS;
        for (int i = firstVisible(); !compactLayout() && i < chapters.size(); i++) {
            int y = top + 10 + (i - firstVisible()) * ITEM_STEP;
            if (y + ITEM_STEP > bottom - 22) {
                break;
            }
            boolean hovered = mouseX >= OUTER_MARGIN + 4 && mouseX <= OUTER_MARGIN + LIST_WIDTH - 4
                && mouseY >= y - 3 && mouseY <= y + 11;
            if (i == this.selected) {
                graphics.fill(OUTER_MARGIN + 4, y - 3, OUTER_MARGIN + LIST_WIDTH - 4, y + 12, SELECTED_BG);
            }
            int color = i == this.selected ? SELECTED_COLOR : (hovered ? 0xFFFFFF : IDLE_COLOR);
            String prefix = i == this.selected ? "◆ " : "  ";
            String label = prefix + Component.translatable(chapters.get(i).titleKey()).getString();
            graphics.drawString(font, font.plainSubstrByWidth(label, LIST_WIDTH - 14),
                OUTER_MARGIN + 8, y, color, false);
        }

        // Left pane footer: volume counter
        String counter = Component.translatable("gui.hotsteel.codex.volume_counter",
            this.selected + 1, chapters.size()).getString();
        if (!compactLayout()) graphics.drawCenteredString(font, counter, OUTER_MARGIN + LIST_WIDTH / 2, bottom - 15, SUBTITLE_COLOR);

        // --- Right pane: prose ---
        int paneLeft = bodyLeft() - 8;
        int paneRight = bodyRight() + 10;
        drawFramedPanel(graphics, paneLeft, top, paneRight, bottom);

        Chronicle.Chapter chapter = chapters.get(this.selected);
        // Header strip
        graphics.fill(paneLeft + 2, top + 2, paneRight - 2, top + 36, HEADER_BG);
        graphics.drawString(font, Component.translatable(chapter.titleKey()).withStyle(ChatFormatting.BOLD),
            bodyLeft(), top + 8, SELECTED_COLOR, false);
        graphics.drawString(font, Component.translatable(chapter.subtitleKey()).withStyle(ChatFormatting.ITALIC),
            bodyLeft(), top + 22, SUBTITLE_COLOR, false);
        graphics.fill(paneLeft + 6, top + 37, paneRight - 6, top + 38, INNER_BORDER);

        int textTop = top + 44;
        int textBottom = Math.max(textTop + 1, bottom - 22);
        int textWidth = Math.max(1, bodyRight() - bodyLeft() - 6);
        List<FormattedCharSequence> lines = font.split(Component.translatable(chapter.bodyKey()), textWidth);
        int visibleHeight = Math.max(20, textBottom - textTop);
        int totalHeight = lines.size() * LINE_HEIGHT;
        double maxScroll = Math.max(0, totalHeight - visibleHeight);
        this.scroll = Math.max(0.0, Math.min(this.scroll, maxScroll));

        graphics.enableScissor(bodyLeft() - 4, textTop - 2, bodyRight() + 2, textBottom + 2);
        int offset = (int) this.scroll;
        for (int i = 0; i < lines.size(); i++) {
            int y = textTop + i * LINE_HEIGHT - offset;
            if (y < textTop - LINE_HEIGHT || y > textBottom) {
                continue;
            }
            graphics.drawString(font, lines.get(i), bodyLeft(), y, BODY_COLOR, false);
        }
        graphics.disableScissor();

        // Scrollbar indicator
        if (maxScroll > 0) {
            int barX = paneRight - 6;
            int barHeight = Math.max(18, (int) ((double) visibleHeight / totalHeight * visibleHeight));
            int barY = textTop + (int) ((this.scroll / maxScroll) * (visibleHeight - barHeight));
            graphics.fill(barX, textTop, barX + 2, textBottom, 0x40FFFFFF);
            graphics.fill(barX, barY, barX + 2, barY + barHeight, TITLE_COLOR);
        }

        // Bottom navigation bar
        int navY = bottom - 15;
        if (this.selected > 0) {
            boolean hoverPrev = mouseX >= bodyLeft() && mouseX <= bodyLeft() + 68 && mouseY >= navY - 2 && mouseY <= navY + 10;
            graphics.drawString(font, Component.translatable("gui.hotsteel.codex.prev"),
                bodyLeft(), navY, hoverPrev ? 0xFFFFFF : TITLE_COLOR, false);
        }
        if (this.selected < chapters.size() - 1) {
            Component nextTxt = Component.translatable("gui.hotsteel.codex.next");
            int nw = font.width(nextTxt);
            int nx = bodyRight() - nw;
            boolean hoverNext = mouseX >= nx && mouseX <= bodyRight() && mouseY >= navY - 2 && mouseY <= navY + 10;
            graphics.drawString(font, nextTxt, nx, navY, hoverNext ? 0xFFFFFF : TITLE_COLOR, false);
        } else if (maxScroll > 0) {
            String hint = Component.translatable("gui.hotsteel.codex.scroll_hint").getString();
            graphics.drawCenteredString(font, hint, (bodyLeft() + bodyRight()) / 2, navY, IDLE_COLOR);
        }
    }

    private static void drawFramedPanel(GuiGraphics graphics, int left, int top, int right, int bottom) {
        graphics.fill(left, top, right, bottom, PANEL_BG);
        graphics.renderOutline(left, top, right - left, bottom - top, PANEL_BORDER);
        graphics.renderOutline(left + 2, top + 2, right - left - 4, bottom - top - 4, INNER_BORDER);
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        int top = panelTop();
        int bottom = panelBottom();
        List<Chronicle.Chapter> chapters = Chronicle.CHAPTERS;

        if (button != 0) return super.mouseClicked(mouseX, mouseY, button);

        // Chapter index clicks
        if (!compactLayout() && mouseX >= OUTER_MARGIN + 4 && mouseX <= OUTER_MARGIN + LIST_WIDTH - 4) {
            for (int i = firstVisible(); i < chapters.size(); i++) {
                int y = top + 10 + (i - firstVisible()) * ITEM_STEP;
                if (y + ITEM_STEP > bottom - 22) break;
                if (mouseY >= y - 3 && mouseY <= y + 12) {
                    this.selected = i;
                    this.scroll = 0.0;
                    return true;
                }
            }
        }

        // Prev / Next chapter buttons
        int navY = bottom - 15;
        if (mouseY >= navY - 3 && mouseY <= navY + 11) {
            if (this.selected > 0 && mouseX >= bodyLeft() && mouseX <= bodyLeft() + 72) {
                this.selected--;
                this.scroll = 0.0;
                return true;
            }
            if (this.selected < chapters.size() - 1 && mouseX >= bodyRight() - 72 && mouseX <= bodyRight()) {
                this.selected++;
                this.scroll = 0.0;
                return true;
            }
        }

        // Click outside closes the codex
        if (mouseX < OUTER_MARGIN || mouseX > this.width - OUTER_MARGIN
            || mouseY < top || mouseY > bottom) {
            this.onClose();
            return true;
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        switch (keyCode) {
            case org.lwjgl.glfw.GLFW.GLFW_KEY_LEFT -> {
                if (this.selected > 0) { this.selected--; this.scroll = 0.0; }
                return true;
            }
            case org.lwjgl.glfw.GLFW.GLFW_KEY_RIGHT -> {
                if (this.selected < Chronicle.CHAPTERS.size() - 1) { this.selected++; this.scroll = 0.0; }
                return true;
            }
            case org.lwjgl.glfw.GLFW.GLFW_KEY_PAGE_UP -> { this.scroll -= 6 * LINE_HEIGHT; return true; }
            case org.lwjgl.glfw.GLFW.GLFW_KEY_PAGE_DOWN -> { this.scroll += 6 * LINE_HEIGHT; return true; }
            default -> { return super.keyPressed(keyCode, scanCode, modifiers); }
        }
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double scrollX, double scrollY) {
        this.scroll -= scrollY * LINE_HEIGHT * 1.5;
        return true;
    }
}
