package com.kuronami.pinboard_anytime.client.screen;

import com.kuronami.pinboard_anytime.Note;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.util.FormattedCharSequence;

import java.time.Instant;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.Collections;
import java.util.List;

/**
 * Two-pane editor for any {@link NotesView}: notes list on the left, selected
 * note's detail on the right, three action buttons along the bottom.
 */
public class PinboardScreen extends Screen {

    private static final int FRAME_W = 320;
    private static final int FRAME_H = 200;
    private static final int LIST_W = 120;
    private static final int LIST_ROW_H = 24;
    private static final int PAD = 8;
    private static final int HEADER_H = 18;
    private static final int FOOTER_H = 28;

    private static final int COLOR_BG = 0xF0181818;
    private static final int COLOR_PANEL = 0xFF222222;
    private static final int COLOR_BORDER = 0xFF3A3A3A;
    private static final int COLOR_ROW = 0xFF2A2A2A;
    private static final int COLOR_ROW_HOVER = 0xFF333333;
    private static final int COLOR_ROW_SELECTED = 0xFF4A6FA5;
    private static final int COLOR_TEXT = 0xFFE6E6E6;
    private static final int COLOR_TEXT_MUTED = 0xFF9A9A9A;

    private static final DateTimeFormatter DATE_FMT =
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm").withZone(ZoneId.systemDefault());

    private final NotesView source;
    private List<Note> notes = Collections.emptyList();
    private int selectedIndex = -1;
    private int scrollOffset = 0;

    private Button deleteButton;

    public PinboardScreen(NotesView source) {
        super(source.title());
        this.source = source;
    }

    public NotesView source() {
        return source;
    }

    @Override
    protected void init() {
        refreshNotes();

        int frameX = (this.width - FRAME_W) / 2;
        int frameY = (this.height - FRAME_H) / 2;
        int footerY = frameY + FRAME_H - FOOTER_H + PAD;
        int btnW = 80;
        int btnH = 20;
        int gap = 8;
        int totalBtnW = btnW * 3 + gap * 2;
        int btnX = frameX + (FRAME_W - totalBtnW) / 2;

        addRenderableWidget(Button.builder(
                Component.translatable("screen.pinboard_anytime.new"),
                b -> openEditor()
        ).bounds(btnX, footerY, btnW, btnH).build());

        deleteButton = addRenderableWidget(Button.builder(
                Component.translatable("screen.pinboard_anytime.delete"),
                b -> deleteSelected()
        ).bounds(btnX + btnW + gap, footerY, btnW, btnH).build());

        addRenderableWidget(Button.builder(
                Component.translatable("screen.pinboard_anytime.close"),
                b -> onClose()
        ).bounds(btnX + (btnW + gap) * 2, footerY, btnW, btnH).build());

        updateButtonState();
    }

    private void updateButtonState() {
        if (deleteButton != null) {
            boolean valid = selectedIndex >= 0 && selectedIndex < notes.size();
            deleteButton.active = valid && source.canDelete(notes.get(selectedIndex));
        }
    }

    public void refreshNotes() {
        this.notes = source.getNotes();
        if (selectedIndex >= notes.size()) {
            selectedIndex = -1;
        }
    }

    private void openEditor() {
        Minecraft.getInstance().setScreen(new NoteEditorScreen(this, source));
    }

    private void deleteSelected() {
        if (selectedIndex < 0 || selectedIndex >= notes.size()) {
            return;
        }
        source.requestDelete(notes.get(selectedIndex).id());
        // Block-entity sync (local) or server push (ender) will refresh us on the next render tick.
        selectedIndex = -1;
        updateButtonState();
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        refreshNotes();
        updateButtonState();
        super.render(g, mouseX, mouseY, partialTick);
    }

    @Override
    public void renderBackground(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        super.renderBackground(g, mouseX, mouseY, partialTick);

        int frameX = (this.width - FRAME_W) / 2;
        int frameY = (this.height - FRAME_H) / 2;
        g.fill(frameX, frameY, frameX + FRAME_W, frameY + FRAME_H, COLOR_BG);
        outline(g, frameX, frameY, FRAME_W, FRAME_H, COLOR_BORDER);

        g.drawString(font, title, frameX + PAD, frameY + (HEADER_H - 8) / 2, COLOR_TEXT, false);
        Component sub = Component.translatable("screen.pinboard_anytime.subtitle",
                notes.size(), source.maxNotes());
        g.drawString(font, sub,
                frameX + FRAME_W - PAD - font.width(sub),
                frameY + (HEADER_H - 8) / 2, COLOR_TEXT_MUTED, false);

        int listX = frameX + PAD;
        int listY = frameY + HEADER_H + PAD;
        int listH = FRAME_H - HEADER_H - FOOTER_H - PAD * 2;
        g.fill(listX, listY, listX + LIST_W, listY + listH, COLOR_PANEL);
        outline(g, listX, listY, LIST_W, listH, COLOR_BORDER);
        renderList(g, mouseX, mouseY, listX, listY, listH);

        int detailX = listX + LIST_W + PAD;
        int detailY = listY;
        int detailW = FRAME_W - PAD - detailX + frameX;
        int detailH = listH;
        g.fill(detailX, detailY, detailX + detailW, detailY + detailH, COLOR_PANEL);
        outline(g, detailX, detailY, detailW, detailH, COLOR_BORDER);
        renderDetail(g, detailX, detailY, detailW, detailH);
    }

    private void renderList(GuiGraphics g, int mouseX, int mouseY, int x, int y, int h) {
        int visibleRows = h / LIST_ROW_H;
        if (notes.isEmpty()) {
            Component empty = Component.translatable("screen.pinboard_anytime.empty");
            g.drawString(font, empty,
                    x + (LIST_W - font.width(empty)) / 2,
                    y + h / 2 - 4, COLOR_TEXT_MUTED, false);
            return;
        }
        for (int row = 0; row < visibleRows; row++) {
            int idx = scrollOffset + row;
            if (idx >= notes.size()) break;
            Note n = notes.get(idx);
            int rowY = y + row * LIST_ROW_H;
            boolean hover = mouseX >= x && mouseX < x + LIST_W
                    && mouseY >= rowY && mouseY < rowY + LIST_ROW_H;
            int bg;
            if (idx == selectedIndex) bg = COLOR_ROW_SELECTED;
            else if (hover) bg = COLOR_ROW_HOVER;
            else bg = COLOR_ROW;
            g.fill(x + 1, rowY + 1, x + LIST_W - 1, rowY + LIST_ROW_H - 1, bg);

            String title = n.title().isEmpty()
                    ? "(" + Component.translatable("screen.pinboard_anytime.untitled").getString() + ")"
                    : n.title();
            g.drawString(font, ellipsize(title, LIST_W - 8),
                    x + 4, rowY + 4, COLOR_TEXT, false);
            g.drawString(font, ellipsize(n.author(), LIST_W - 8),
                    x + 4, rowY + 13, COLOR_TEXT_MUTED, false);
        }
    }

    private void renderDetail(GuiGraphics g, int x, int y, int w, int h) {
        int innerX = x + PAD;
        int innerY = y + PAD;
        int innerW = w - PAD * 2;

        if (selectedIndex < 0 || selectedIndex >= notes.size()) {
            Component hint = Component.translatable("screen.pinboard_anytime.no_selection");
            g.drawString(font, hint,
                    x + (w - font.width(hint)) / 2,
                    y + h / 2 - 4, COLOR_TEXT_MUTED, false);
            return;
        }
        Note n = notes.get(selectedIndex);
        String title = n.title().isEmpty()
                ? "(" + Component.translatable("screen.pinboard_anytime.untitled").getString() + ")"
                : n.title();
        g.drawString(font, title, innerX, innerY, COLOR_TEXT, false);

        String meta = n.author() + "  ·  " + DATE_FMT.format(Instant.ofEpochMilli(n.timestamp()));
        g.drawString(font, meta, innerX, innerY + 12, COLOR_TEXT_MUTED, false);

        int bodyY = innerY + 28;
        if (n.location().isPresent()) {
            var gp = n.location().get();
            var p = gp.pos();
            Component locLine = Component.translatable("screen.pinboard_anytime.location",
                    p.getX(), p.getY(), p.getZ(), gp.dimension().location().getPath());
            g.drawString(font, locLine, innerX, innerY + 22, COLOR_TEXT_MUTED, false);
            bodyY = innerY + 36;
        }
        List<FormattedCharSequence> lines = font.split(Component.literal(n.body()), innerW);
        int maxLines = (y + h - PAD - bodyY) / 10;
        for (int i = 0; i < Math.min(lines.size(), maxLines); i++) {
            g.drawString(font, lines.get(i), innerX, bodyY + i * 10, COLOR_TEXT, false);
        }
    }

    private String ellipsize(String s, int maxWidth) {
        if (font.width(s) <= maxWidth) return s;
        while (s.length() > 0 && font.width(s + "...") > maxWidth) {
            s = s.substring(0, s.length() - 1);
        }
        return s + "...";
    }

    private void outline(GuiGraphics g, int x, int y, int w, int h, int color) {
        g.fill(x, y, x + w, y + 1, color);
        g.fill(x, y + h - 1, x + w, y + h, color);
        g.fill(x, y, x + 1, y + h, color);
        g.fill(x + w - 1, y, x + w, y + h, color);
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (button == 0) {
            int frameX = (this.width - FRAME_W) / 2;
            int frameY = (this.height - FRAME_H) / 2;
            int listX = frameX + PAD;
            int listY = frameY + HEADER_H + PAD;
            int listH = FRAME_H - HEADER_H - FOOTER_H - PAD * 2;
            if (mouseX >= listX && mouseX < listX + LIST_W
                    && mouseY >= listY && mouseY < listY + listH) {
                int row = (int) ((mouseY - listY) / LIST_ROW_H);
                int idx = scrollOffset + row;
                if (idx >= 0 && idx < notes.size()) {
                    selectedIndex = idx;
                    updateButtonState();
                    return true;
                }
            }
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double scrollX, double scrollY) {
        int frameX = (this.width - FRAME_W) / 2;
        int frameY = (this.height - FRAME_H) / 2;
        int listX = frameX + PAD;
        int listY = frameY + HEADER_H + PAD;
        int listH = FRAME_H - HEADER_H - FOOTER_H - PAD * 2;
        if (mouseX >= listX && mouseX < listX + LIST_W
                && mouseY >= listY && mouseY < listY + listH) {
            int visibleRows = listH / LIST_ROW_H;
            int maxScroll = Math.max(0, notes.size() - visibleRows);
            scrollOffset = Math.max(0, Math.min(maxScroll, scrollOffset - (int) scrollY));
            return true;
        }
        return super.mouseScrolled(mouseX, mouseY, scrollX, scrollY);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
