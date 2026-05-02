package com.grebeshok105.powerborne.entity;

import com.grebeshok105.powerborne.Powerborne;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.SpawnGroup;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;

public final class PowerborneEntities {
    public static final EntityType<MjolnirProjectileEntity> MJOLNIR_PROJECTILE = Registry.register(Registries.ENTITY_TYPE, Powerborne.id("mjolnir_projectile"),
            EntityType.Builder.<MjolnirProjectileEntity>create(MjolnirProjectileEntity::new, SpawnGroup.MISC)
                    .dimensions(0.55F, 0.55F)
                    .maxTrackingRange(64)
                    .trackingTickInterval(1)
                    .build("mjolnir_projectile"));

    private PowerborneEntities() {
    }

    public static void initialize() {
    }
}
