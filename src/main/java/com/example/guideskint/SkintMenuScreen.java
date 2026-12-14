package com.example.guideskint;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

/** Меню, которое открывается, когда садишься на скинт: заголовок + «Встать» и «Переместиться». */
public class SkintMenuScreen extends Screen {
    private final String name;
    private int ticks = 0;

    public SkintMenuScreen(String name) {
        super(Component.literal(name));
        this.name = name;
    }

    @Override
    protected void init() {
        int x = 24;
        addRenderableWidget(new SkintButton(x, 90, 180, 26, Component.translatable("gui.guideskint.stand"), b -> {
            NetworkHandler.CHANNEL.sendToServer(new NetworkHandler.StandPacket());
            onClose();
        }));
        addRenderableWidget(new SkintButton(x, 122, 180, 26, Component.translatable("gui.guideskint.teleport"),
                b -> NetworkHandler.CHANNEL.sendToServer(new NetworkHandler.RequestListPacket())));
    }

    @Override
    public void tick() {
        ticks++;
        if (ticks > 10 && minecraft != null
                && (minecraft.player == null || !(minecraft.player.getVehicle() instanceof SeatEntity))) {
            onClose();
        }
    }

    /** Без затемнения: мир виден целиком, как на скриншоте. */
    @Override
    public void renderBackground(GuiGraphics g) {}

    @Override
    public void render(GuiGraphics g, int mx, int my, float partial) {
        float t = Math.min(1.0F, (ticks + partial) / 6.0F);
        SkintButton.appear = t;
        SkintButton.drawTitle(g, font, name, 24, 24, 2.4F, t);
        super.render(g, mx, my, partial);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
