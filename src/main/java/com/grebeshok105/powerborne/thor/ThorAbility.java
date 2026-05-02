package com.grebeshok105.powerborne.thor;

import com.grebeshok105.powerborne.Powerborne;
import net.minecraft.util.Identifier;

public enum ThorAbility {
    THROW_MJOLNIR("throw_mjolnir", "ability.powerborne.thor.throw_mjolnir", "textures/gui/abilities/god_of_thunder/throw_mjolnir.png"),
    CALL_MJOLNIR("call_mjolnir", "ability.powerborne.thor.call_mjolnir", "textures/gui/abilities/god_of_thunder/call_mjolnir.png"),
    LIGHTNING_CHARGE("lightning_charge", "ability.powerborne.thor.lightning_charge", "textures/gui/abilities/god_of_thunder/lightning_charge.png"),
    LIGHTNING_BLAST("lightning_blast", "ability.powerborne.thor.lightning_blast", "textures/gui/abilities/god_of_thunder/lightning_blast.png"),
    LIGHTNING_BURST("lightning_burst", "ability.powerborne.thor.lightning_burst", "textures/gui/abilities/god_of_thunder/lightning_burst.png"),
    CHAIN_LIGHTNING("chain_lightning", "ability.powerborne.thor.chain_lightning", "textures/gui/abilities/god_of_thunder/chain_lightning.png"),
    MJOLNIR_VORTEX("mjolnir_vortex", "ability.powerborne.thor.mjolnir_vortex", "textures/gui/abilities/god_of_thunder/mjolnir_vortex.png"),
    THUNDER_JUMP("thunder_jump", "ability.powerborne.thor.thunder_jump", "textures/gui/abilities/god_of_thunder/thunder_jump.png"),
    FLIGHT("flight", "ability.powerborne.thor.flight", "textures/gui/abilities/god_of_thunder/flight.png"),
    GOD_MODE("god_mode", "ability.powerborne.thor.god_mode", "textures/gui/abilities/god_of_thunder/god_mode.png");

    private final String id;
    private final String translationKey;
    private final Identifier icon;

    ThorAbility(String id, String translationKey, String iconPath) {
        this.id = id;
        this.translationKey = translationKey;
        this.icon = Powerborne.id(iconPath);
    }

    public String id() {
        return id;
    }

    public String translationKey() {
        return translationKey;
    }

    public Identifier icon() {
        return icon;
    }

    public static ThorAbility byOrdinal(int ordinal) {
        ThorAbility[] values = values();
        if (ordinal < 0 || ordinal >= values.length) {
            return THROW_MJOLNIR;
        }
        return values[ordinal];
    }
}
