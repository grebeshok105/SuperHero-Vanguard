package com.grebeshok105.powerborne.client;

import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;

public final class ThorKeybindings {
    private static KeyBinding radialMenu;
    private static boolean wasDown;

    private ThorKeybindings() {
    }

    public static void initialize() {
        radialMenu = KeyBindingHelper.registerKeyBinding(new KeyBinding("key.powerborne.thor_radial_menu", InputUtil.Type.KEYSYM, InputUtil.GLFW_KEY_R, "key.categories.powerborne"));
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            boolean down = radialMenu.isPressed();
            if (down && !wasDown) {
                ThorRadialMenu.open();
            } else if (!down && wasDown) {
                ThorRadialMenu.release();
            }
            wasDown = down;
        });
    }
}
