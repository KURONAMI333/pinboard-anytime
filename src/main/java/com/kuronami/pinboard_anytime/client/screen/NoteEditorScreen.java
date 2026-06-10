package com.kuronami.pinboard_anytime.client.screen;

import com.kuronami.pinboard_anytime.Config;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.Checkbox;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.components.MultiLineEditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

/** Editor for composing a new note. Title field + multi-line body + Save / Cancel. */
public class NoteEditorScreen extends Screen {

    private static final int FRAME_W = 320;
    private static final int FRAME_H = 200;
    private static final int PAD = 12;

    private static final int COLOR_BG = 0xF0181818;
    private static final int COLOR_BORDER = 0xFF3A3A3A;
    private static final int COLOR_TEXT = 0xFFE6E6E6;
    private static final int COLOR_TEXT_MUTED = 0xFF9A9A9A;

    private final PinboardScreen parent;
    private final NotesView target;

    private EditBox titleField;
    private MultiLineEditBox bodyField;
    private Checkbox attachLocation;

    public NoteEditorScreen(PinboardScreen parent, NotesView target) {
        super(Component.translatable("screen.pinboard_anytime.editor"));
        this.parent = parent;
        this.target = target;
    }

    @Override
    protected void init() {
        int frameX = (this.width - FRAME_W) / 2;
        int frameY = (this.height - FRAME_H) / 2;

        int innerX = frameX + PAD;
        int innerW = FRAME_W - PAD * 2;

        int titleY = frameY + PAD + 20;
        titleField = new EditBox(this.font, innerX, titleY, innerW, 18,
                Component.translatable("screen.pinboard_anytime.field.title"));
        titleField.setMaxLength(Config.MAX_TITLE_LENGTH.get());
        titleField.setHint(Component.translatable("screen.pinboard_anytime.field.title.hint"));
        addRenderableWidget(titleField);

        int bodyY = titleY + 32;
        int bodyH = FRAME_H - (bodyY - frameY) - 72;
        bodyField = new MultiLineEditBox(this.font, innerX, bodyY, innerW, bodyH,
                Component.translatable("screen.pinboard_anytime.field.body.hint"),
                Component.translatable("screen.pinboard_anytime.field.body"));
        bodyField.setCharacterLimit(Config.MAX_BODY_LENGTH.get());
        addRenderableWidget(bodyField);

        attachLocation = Checkbox.builder(
                Component.translatable("screen.pinboard_anytime.attach_location"), this.font)
                .pos(innerX, bodyY + bodyH + 4)
                .selected(false)
                .build();
        addRenderableWidget(attachLocation);

        int btnY = frameY + FRAME_H - PAD - 20;
        int btnW = 80;
        int gap = 8;
        int totalBtnW = btnW * 2 + gap;
        int btnX = frameX + (FRAME_W - totalBtnW) / 2;

        addRenderableWidget(Button.builder(
                Component.translatable("screen.pinboard_anytime.save"),
                b -> save()
        ).bounds(btnX, btnY, btnW, 20).build());

        addRenderableWidget(Button.builder(
                Component.translatable("screen.pinboard_anytime.cancel"),
                b -> onClose()
        ).bounds(btnX + btnW + gap, btnY, btnW, 20).build());

        setInitialFocus(titleField);
    }

    private void save() {
        String title = titleField.getValue().trim();
        String body = bodyField.getValue().trim();
        if (title.isEmpty() && body.isEmpty()) {
            return;
        }
        target.requestAdd(title, body, attachLocation.selected());
        Minecraft.getInstance().setScreen(parent);
    }

    @Override
    public void onClose() {
        Minecraft.getInstance().setScreen(parent);
    }

    @Override
    public void renderBackground(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        super.renderBackground(g, mouseX, mouseY, partialTick);

        int frameX = (this.width - FRAME_W) / 2;
        int frameY = (this.height - FRAME_H) / 2;
        g.fill(frameX, frameY, frameX + FRAME_W, frameY + FRAME_H, COLOR_BG);
        outline(g, frameX, frameY, FRAME_W, FRAME_H, COLOR_BORDER);
        g.drawString(font, title, frameX + PAD, frameY + PAD, COLOR_TEXT, false);

        g.drawString(font,
                Component.translatable("screen.pinboard_anytime.field.title"),
                frameX + PAD, frameY + PAD + 10, COLOR_TEXT_MUTED, false);
    }

    private void outline(GuiGraphics g, int x, int y, int w, int h, int color) {
        g.fill(x, y, x + w, y + 1, color);
        g.fill(x, y + h - 1, x + w, y + h, color);
        g.fill(x, y, x + 1, y + h, color);
        g.fill(x + w - 1, y, x + w, y + h, color);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
