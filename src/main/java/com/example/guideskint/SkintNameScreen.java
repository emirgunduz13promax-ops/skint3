package com.example.guideskint;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;

/** Окно «Назови путеводный скинт» после установки. */
public class SkintNameScreen extends Screen {
    private final String dim;
    private final BlockPos pos;
    private final String defaultName;
    private EditBox box;
    private int ticks = 0;

    public SkintNameScreen(String dim, BlockPos pos, String defaultName) {
        super(Component.translatable("gui.guideskint.name_title"));
        this.dim = dim;
        this.pos = pos;
        this.defaultName = defaultName;
    }

    @Override
    protected void init() {
        box = new EditBox(font, 36, 99, 216, 12, Component.empty());
        box.setBordered(false);
        box.setMaxLength(24);
        box.setValue(defaultName);
        addRenderableWidget(box);
        setInitialFocus(box);
        addRenderableWidget(new SkintButton(24, 126, 180, 26, Component.translatable("gui.guideskint.done"), b -> confirm()));
    }

    private void confirm() {
        NetworkHandler.CHANNEL.sendToServer(new NetworkHandler.RenamePacket(dim, pos, box.getValue()));
        onClose();
    }

    @Override
    public boolean keyPressed(int key, int scan, int mods) {
        if (key == 257 || key == 335) { // Enter
            confirm();
            return true;
        }
        return super.keyPressed(key, scan, mods);
    }

    @Override
    public void tick() {
        ticks++;
    }

    @Override
    public void renderBackground(GuiGraphics g) {}

    @Override
    public void render(GuiGraphics g, int mx, int my, float partial) {
        float t = Math.min(1.0F, (ticks + partial) / 6.0F);
        SkintButton.appear = t;
        SkintButton.drawTitle(g, font, title.getString(), 24, 24, 2.0F, t);
        // тёмная панель под полем ввода + жёлтая линия снизу
        g.fill(24, 90, 264, 116, ((int) (t * 0x90)) << 24);
        g.fill(24, 114, 264, 116, ((int) (t * 255) << 24) | 0xFFB300);
        super.render(g, mx, my, partial);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
