package com.grebeshok105.powerborne.client.render;

import com.grebeshok105.powerborne.entity.PowerborneEntities;
import net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry;
import net.minecraft.client.render.entity.FlyingItemEntityRenderer;

public final class PowerborneEntityRenderers {
    private PowerborneEntityRenderers() {
    }

    public static void initialize() {
        EntityRendererRegistry.register(PowerborneEntities.MJOLNIR_PROJECTILE, FlyingItemEntityRenderer::new);
    }
}
