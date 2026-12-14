package com.example.guideskint;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.network.chat.Component;

/** Кнопка в стиле меню на скриншоте: тёмная полупрозрачная панель, белый текст, жёлтая полоска при наведении. */
public class SkintButton extends Button {
    /** Прозрачность появления (0..1); экран выставляет её перед отрисовкой. */
    public static float appear = 1.0F;

    public SkintButton(int x, int y, int w, int h, Component msg, OnPress onPress) {
        super(x, y, w, h, msg, onPress, DEFAULT_NARRATION);
    }

    @Override
    public void renderWidget(GuiGraphics g, int mx, int my, float pt) {
        Minecraft mc = Minecraft.getInstance();
        boolean hov = active && isHoveredOrFocused();
        int a = (int) (appear * 255);
        int bgA = (int) (appear * (hov ? 0xB0 : 0x80));
        int bg = (bgA << 24) | (hov ? 0x3A3A3A : 0x202020);
        g.fill(getX(), getY(), getX() + width, getY() + height, bg);
        if (hov) {
            g.fill(getX(), getY(), getX() + 3, getY() + height, (a << 24) | 0xFFB300);
        }
        if (a < 8) return;
        int color = active ? (hov ? 0xFFE08A : 0xFFFFFF) : 0x888888;
        float s = 1.2F;
        g.pose().pushPose();
        g.pose().translate(getX() + 12, getY() + (height - 8 * s) / 2.0F + 0.5F, 0);
        g.pose().scale(s, s, 1.0F);
        g.drawString(mc.font, getMessage(), 0, 0, (a << 24) | color, true);
        g.pose().popPose();
    }

    /** Большой жёлто-оранжевый заголовок на тёмной полупрозрачной плашке. */
    public static void drawTitle(GuiGraphics g, Font font, String text, int x, int y, float scale, float appear) {
        int w = (int) (font.width(text) * scale);
        int a = (int) (appear * 255);
        g.fill(x - 8, y - 6, x + w + 12, y + (int) (8 * scale) + 8, ((int) (appear * 0x70)) << 24);
        if (a < 8) return;
        g.pose().pushPose();
        g.pose().translate(x, y, 0);
        g.pose().scale(scale, scale, 1.0F);
        g.drawString(font, text, 0, 0, (a << 24) | 0xFFA800, true);
        g.pose().popPose();
    }
}
