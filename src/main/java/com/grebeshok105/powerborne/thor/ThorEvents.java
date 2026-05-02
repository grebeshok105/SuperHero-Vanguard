package com.grebeshok105.powerborne.thor;

import com.grebeshok105.powerborne.item.PowerborneItems;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerEntityEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.event.player.AttackEntityCallback;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.LivingEntity;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.util.ActionResult;

public final class ThorEvents {
    private ThorEvents() {
    }

    public static void initialize() {
        ServerTickEvents.END_SERVER_TICK.register(server -> server.getPlayerManager().getPlayerList().forEach(ThorEvents::tickPlayer));
        AttackEntityCallback.EVENT.register((player, world, hand, entity, hitResult) -> {
            if (!world.isClient() && player instanceof ServerPlayerEntity serverPlayer && entity instanceof LivingEntity target) {
                ThorState state = ThorStateManager.get(serverPlayer);
                if (state.godModeTicks() > 0 && serverPlayer.getMainHandStack().isOf(PowerborneItems.MJOLNIR)) {
                    target.damage(world.getDamageSources().lightningBolt(), 6.0F);
                    target.getWorld().addParticle(ParticleTypes.ELECTRIC_SPARK, target.getX(), target.getBodyY(0.5D), target.getZ(), 0.0D, 0.1D, 0.0D);
                }
            }
            return ActionResult.PASS;
        });
        ServerEntityEvents.EQUIPMENT_CHANGE.register((livingEntity, equipmentSlot, previousStack, currentStack) -> {
            if (livingEntity instanceof ServerPlayerEntity player && equipmentSlot == EquipmentSlot.CHEST && previousStack.isOf(PowerborneItems.THOR_SUIT) && !currentStack.isOf(PowerborneItems.THOR_SUIT)) {
                disableFlight(player);
            }
        });
    }

    private static void tickPlayer(ServerPlayerEntity player) {
        ThorState state = ThorStateManager.get(player);
        state.tick();
        if (!player.getEquippedStack(EquipmentSlot.CHEST).isOf(PowerborneItems.THOR_SUIT)) {
            if (state.flightEnabled()) {
                state.setFlightEnabled(false);
                disableFlight(player);
            }
            return;
        }
        if (state.godModeTicks() > 0 && player.age % 4 == 0) {
            player.getServerWorld().spawnParticles(ParticleTypes.ELECTRIC_SPARK, player.getX(), player.getBodyY(0.7D), player.getZ(), 2, 0.4D, 0.8D, 0.4D, 0.02D);
        }
    }

    private static void disableFlight(ServerPlayerEntity player) {
        if (!player.getAbilities().creativeMode) {
            player.getAbilities().allowFlying = false;
            player.getAbilities().flying = false;
            player.sendAbilitiesUpdate();
        }
    }
}
