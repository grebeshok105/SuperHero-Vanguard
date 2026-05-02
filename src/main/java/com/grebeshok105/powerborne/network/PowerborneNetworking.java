package com.grebeshok105.powerborne.network;

import com.grebeshok105.powerborne.Powerborne;
import com.grebeshok105.powerborne.thor.ThorAbility;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.codec.PacketCodecs;
import net.minecraft.network.packet.CustomPayload;

public final class PowerborneNetworking {
    private PowerborneNetworking() {
    }

    public static void initialize() {
        PayloadTypeRegistry.playC2S().register(UseThorAbilityPayload.ID, UseThorAbilityPayload.CODEC);
        ServerPlayNetworking.registerGlobalReceiver(UseThorAbilityPayload.ID, (payload, context) -> context.server().execute(() -> ThorAbilityHandler.use(context.player(), payload.ability())));
    }

    public record UseThorAbilityPayload(int abilityOrdinal) implements CustomPayload {
        public static final CustomPayload.Id<UseThorAbilityPayload> ID = new CustomPayload.Id<>(Powerborne.id("use_thor_ability"));
        public static final PacketCodec<RegistryByteBuf, UseThorAbilityPayload> CODEC = PacketCodec.tuple(PacketCodecs.VAR_INT, UseThorAbilityPayload::abilityOrdinal, UseThorAbilityPayload::new);

        @Override
        public Id<? extends CustomPayload> getId() {
            return ID;
        }

        public ThorAbility ability() {
            return ThorAbility.byOrdinal(abilityOrdinal);
        }
    }
}
