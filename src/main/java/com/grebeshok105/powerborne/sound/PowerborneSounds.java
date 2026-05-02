package com.grebeshok105.powerborne.sound;

import com.grebeshok105.powerborne.Powerborne;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.sound.SoundEvent;

public final class PowerborneSounds {
    public static final SoundEvent MJOLNIR_THROW = register("mjolnir_throw");
    public static final SoundEvent MJOLNIR_CATCH = register("mjolnir_catch");
    public static final SoundEvent MJOLNIR_GRAB = register("mjolnir_grab");
    public static final SoundEvent MJOLNIR_HIT = register("mjolnir_hit");
    public static final SoundEvent MJOLNIR_FAIL = register("mjolnir_fail");
    public static final SoundEvent MJOLNIR_SPIN = register("mjolnir_spin");
    public static final SoundEvent LIGHTNING_LOOP = register("lightning_loop");
    public static final SoundEvent CHAIN_LIGHTNING_HIT = register("chain_lightning_hit");

    private PowerborneSounds() {
    }

    public static void initialize() {
    }

    private static SoundEvent register(String name) {
        return Registry.register(Registries.SOUND_EVENT, Powerborne.id(name), SoundEvent.of(Powerborne.id(name)));
    }
}
