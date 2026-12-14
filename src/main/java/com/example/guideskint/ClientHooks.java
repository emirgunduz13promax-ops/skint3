package com.example.guideskint;

import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;

import java.util.List;

/** Вызывается только на клиенте (через DistExecutor). */
public final class ClientHooks {
    private ClientHooks() {}

    public static void openNameScreen(String dim, BlockPos pos, String defaultName) {
        SkintUi.enter();
        Minecraft.getInstance().setScreen(new SkintNameScreen(dim, pos, defaultName));
    }

    public static void openMenuScreen(String name) {
        SkintUi.enter();
        Minecraft.getInstance().setScreen(new SkintMenuScreen(name));
    }

    public static void fade(boolean out) {
        ClientEvents.startFade(out);
    }

    public static void openListScreen(List<NetworkHandler.Info> list, int current) {
        SkintUi.enter();
        Minecraft.getInstance().setScreen(new SkintListScreen(list, current));
    }
}
