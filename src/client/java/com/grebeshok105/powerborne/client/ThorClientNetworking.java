package com.grebeshok105.powerborne.client;

import com.grebeshok105.powerborne.network.PowerborneNetworking;
import com.grebeshok105.powerborne.thor.ThorAbility;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;

public final class ThorClientNetworking {
    private ThorClientNetworking() {
    }

    public static void initialize() {
    }

    public static void sendAbility(ThorAbility ability) {
        ClientPlayNetworking.send(new PowerborneNetworking.UseThorAbilityPayload(ability.ordinal()));
    }
}
