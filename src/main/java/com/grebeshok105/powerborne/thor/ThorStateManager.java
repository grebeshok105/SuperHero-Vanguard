package com.grebeshok105.powerborne.thor;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.server.network.ServerPlayerEntity;

public final class ThorStateManager {
    private static final Map<UUID, ThorState> STATES = new ConcurrentHashMap<>();

    private ThorStateManager() {
    }

    public static ThorState get(ServerPlayerEntity player) {
        return STATES.computeIfAbsent(player.getUuid(), uuid -> new ThorState());
    }

    public static void remove(ServerPlayerEntity player) {
        STATES.remove(player.getUuid());
    }
}
