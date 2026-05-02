package com.grebeshok105.powerborne.client;

import com.grebeshok105.powerborne.client.render.PowerborneEntityRenderers;
import net.fabricmc.api.ClientModInitializer;

public final class PowerborneClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        PowerborneEntityRenderers.initialize();
        ThorClientNetworking.initialize();
        ThorKeybindings.initialize();
        ThorRadialMenu.initialize();
    }
}
