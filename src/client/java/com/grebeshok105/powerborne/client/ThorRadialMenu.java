package com.grebeshok105.powerborne.client;

import net.minecraft.client.MinecraftClient;

public final class ThorRadialMenu {
    private ThorRadialMenu() {
    }

    public static void initialize() {
    }

    public static void open() {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.currentScreen == null) {
            client.setScreen(new ThorRadialMenuScreen());
        }
    }

    public static void release() {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.currentScreen instanceof ThorRadialMenuScreen screen) {
            screen.release();
        }
    }
}
