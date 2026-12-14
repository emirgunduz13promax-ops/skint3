package com.example.guideskint;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

import java.util.List;

/** Список всех скинтов в том же стиле, что и меню: выбираешь, куда переместиться. */
public class SkintListScreen extends Screen {
    private static final int WIDTH = 280;

    private final List<NetworkHandler.Info> list;
    private final int current;
    private int page;
    private int perPage = 6;
    private boolean firstInit = true;
    private int ticks = 0;

    public SkintListScreen(List<NetworkHandler.Info> list, int current) {
        super(Component.translatable("gui.guideskint.teleport"));
        this.list = list;
        this.current = current;
    }

    private int pages() {
        return Math.max(1, (list.size() + perPage - 1) / perPage);
    }

    private static String dimName(String dim) {
        return switch (dim) {
            case "minecraft:overworld" -> "Верхний мир";
            case "minecraft:the_nether" -> "Незер";
            case "minecraft:the_end" -> "Энд";
            default -> dim;
        };
    }

    @Override
    protected void init() {
        perPage = Math.max(2, Math.min(6, (height - 78 - 44) / 28));
        if (firstInit) {
            page = Math.max(0, current) / perPage;
            firstInit = false;
        }
        page = Math.max(0, Math.min(page, pages() - 1));
        int x = 24;
        int top = 78;
        int start = page * perPage;
        for (int i = 0; i < perPage && start + i < list.size(); i++) {
            int idx = start + i;
            NetworkHandler.Info info = list.get(idx);
            String label = info.name() + "  (" + dimName(info.dim()) + ", "
                    + info.pos().getX() + " " + info.pos().getY() + " " + info.pos().getZ() + ")";
            if (idx == current) {
                label = info.name() + "  - " + Component.translatable("gui.guideskint.here").getString();
            }
            label = font.plainSubstrByWidth(label, (int) ((WIDTH - 20) / 1.2F));
            SkintButton b = new SkintButton(x, top + i * 28, WIDTH, 24, Component.literal(label), btn -> {
                NetworkHandler.CHANNEL.sendToServer(new NetworkHandler.TeleportToPacket(info.dim(), info.pos()));
                onClose();
            });
            b.active = idx != current;
            addRenderableWidget(b);
        }
        int by = top + perPage * 28 + 4;
        SkintButton prev = new SkintButton(x, by, 60, 24, Component.literal("<"), b -> { page--; rebuildWidgets(); });
        prev.active = page > 0;
        addRenderableWidget(prev);
        SkintButton next = new SkintButton(x + 70, by, 60, 24, Component.literal(">"), b -> { page++; rebuildWidgets(); });
        next.active = page < pages() - 1;
        addRenderableWidget(next);
        String backName = list.get(Math.min(Math.max(current, 0), list.size() - 1)).name();
        addRenderableWidget(new SkintButton(x + 140, by, WIDTH - 140, 24, Component.translatable("gui.guideskint.back"),
                b -> Minecraft.getInstance().setScreen(new SkintMenuScreen(backName))));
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
        super.render(g, mx, my, partial);
        g.drawString(font, (page + 1) + " / " + pages(), 24 + 280 - font.width((page + 1) + " / " + pages()),
                78 + perPage * 28 + 32, 0xCCCCCC, true);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
