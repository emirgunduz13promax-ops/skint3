package com.example.guideskint;

import net.minecraft.client.Minecraft;

/** Пока открыто любое окно мода, масштаб интерфейса принудительно 4x; потом возвращается прежний. */
public final class SkintUi {
    public static final int SCALE = 4;
    private static int saved = -1;

    private SkintUi() {}

    /** Вызывать перед открытием окна мода. */
    public static void enter() {
        Minecraft mc = Minecraft.getInstance();
        if (saved < 0) {
            saved = mc.options.guiScale().get();
            if (saved != SCALE) {
                mc.options.guiScale().set(SCALE);
                mc.resizeDisplay();
            }
        }
    }

    /** Каждый тик: если окно мода закрылось, возвращаем прежний масштаб. */
    public static void tick(Minecraft mc) {
        if (saved < 0) return;
        boolean ours = mc.screen instanceof SkintMenuScreen
                || mc.screen instanceof SkintListScreen
                || mc.screen instanceof SkintNameScreen;
        if (ours) return;
        int old = saved;
        saved = -1;
        if (mc.options.guiScale().get() != old) {
            mc.options.guiScale().set(old);
            mc.resizeDisplay();
        }
    }
}
