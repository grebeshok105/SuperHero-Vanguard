package com.grebeshok105.powerborne.network;

import com.grebeshok105.powerborne.entity.MjolnirProjectileEntity;
import com.grebeshok105.powerborne.item.PowerborneItems;
import com.grebeshok105.powerborne.sound.PowerborneSounds;
import com.grebeshok105.powerborne.thor.ThorAbility;
import com.grebeshok105.powerborne.thor.ThorConstants;
import com.grebeshok105.powerborne.thor.ThorState;
import com.grebeshok105.powerborne.thor.ThorStateManager;
import java.util.List;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.LightningEntity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerAbilities;
import net.minecraft.item.ItemStack;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import net.minecraft.util.Hand;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;

public final class ThorAbilityHandler {
    private ThorAbilityHandler() {
    }

    public static void use(ServerPlayerEntity player, ThorAbility ability) {
        ThorState state = ThorStateManager.get(player);
        state.setSelectedAbility(ability);
        if (!isThor(player)) {
            player.sendMessage(Text.translatable("message.powerborne.thor.required"), true);
            return;
        }

        switch (ability) {
            case THROW_MJOLNIR -> throwMjolnir(player, state);
            case CALL_MJOLNIR -> callMjolnir(player, state);
            case LIGHTNING_CHARGE -> charge(player, state);
            case LIGHTNING_BLAST, CHAIN_LIGHTNING -> lightningBlast(player, state);
            case LIGHTNING_BURST -> lightningBurst(player, state);
            case MJOLNIR_VORTEX -> mjolnirVortex(player, state);
            case THUNDER_JUMP -> thunderJump(player, state);
            case FLIGHT -> toggleFlight(player, state);
            case GOD_MODE -> godMode(player, state);
        }
    }

    public static boolean isThor(ServerPlayerEntity player) {
        return player.getEquippedStack(EquipmentSlot.CHEST).isOf(PowerborneItems.THOR_SUIT);
    }

    private static void throwMjolnir(ServerPlayerEntity player, ThorState state) {
        if (!state.isReady(ThorAbility.THROW_MJOLNIR)) {
            return;
        }
        ItemStack mainHand = player.getStackInHand(Hand.MAIN_HAND);
        if (!mainHand.isOf(PowerborneItems.MJOLNIR)) {
            callMjolnir(player, state);
            return;
        }
        MjolnirProjectileEntity projectile = MjolnirProjectileEntity.createThrown(player, mainHand.copyWithCount(1));
        player.getWorld().spawnEntity(projectile);
        mainHand.decrement(1);
        state.setMjolnir(projectile.getUuid());
        state.setCooldown(ThorAbility.THROW_MJOLNIR, ThorConstants.THROW_COOLDOWN_TICKS);
        player.getWorld().playSound(null, player.getX(), player.getY(), player.getZ(), PowerborneSounds.MJOLNIR_THROW, SoundCategory.PLAYERS, 1.0F, 1.0F);
    }

    private static void callMjolnir(ServerPlayerEntity player, ThorState state) {
        if (state.mjolnirUuid() != null) {
            Entity entity = player.getServerWorld().getEntity(state.mjolnirUuid());
            if (entity instanceof MjolnirProjectileEntity mjolnir) {
                mjolnir.startReturning();
                return;
            }
            state.clearMjolnir();
        }
        if (!player.getInventory().contains(new ItemStack(PowerborneItems.MJOLNIR))) {
            if (!player.giveItemStack(new ItemStack(PowerborneItems.MJOLNIR))) {
                player.dropItem(new ItemStack(PowerborneItems.MJOLNIR), false);
            }
            player.getWorld().playSound(null, player.getX(), player.getY(), player.getZ(), PowerborneSounds.MJOLNIR_GRAB, SoundCategory.PLAYERS, 1.0F, 1.0F);
        }
    }

    private static void charge(ServerPlayerEntity player, ThorState state) {
        state.setLightningCharge(ThorConstants.MAX_CHARGE);
        spawnSparkCircle(player.getServerWorld(), player.getPos(), 28, 1.2D);
        player.getWorld().playSound(null, player.getX(), player.getY(), player.getZ(), PowerborneSounds.LIGHTNING_LOOP, SoundCategory.PLAYERS, 0.7F, 1.4F);
        player.getWorld().playSound(null, player.getX(), player.getY(), player.getZ(), SoundEvents.BLOCK_BEACON_ACTIVATE, SoundCategory.PLAYERS, 0.35F, 1.8F);
    }

    private static void lightningBlast(ServerPlayerEntity player, ThorState state) {
        if (!state.isReady(ThorAbility.LIGHTNING_BLAST) || !state.spendCharge(ThorConstants.LIGHTNING_COST)) {
            return;
        }
        Vec3d start = player.getEyePos();
        Vec3d direction = player.getRotationVec(1.0F).normalize();
        Vec3d end = start.add(direction.multiply(24.0D));
        List<Entity> hits = player.getWorld().getOtherEntities(player, new Box(start, end).expand(1.2D), entity -> entity instanceof LivingEntity && entity.isAlive());
        for (Entity entity : hits) {
            Vec3d toEntity = entity.getPos().add(0.0D, entity.getHeight() * 0.5D, 0.0D).subtract(start);
            if (toEntity.normalize().dotProduct(direction) > 0.965D) {
                entity.damage(player.getWorld().getDamageSources().lightningBolt(), 9.0F);
                entity.setVelocity(entity.getVelocity().add(direction.multiply(0.7D)));
                break;
            }
        }
        spawnLineParticles(player.getServerWorld(), start, end, 28);
        player.getWorld().playSound(null, player.getX(), player.getY(), player.getZ(), PowerborneSounds.CHAIN_LIGHTNING_HIT, SoundCategory.PLAYERS, 1.0F, 1.2F);
        state.setCooldown(ThorAbility.LIGHTNING_BLAST, ThorConstants.LIGHTNING_COOLDOWN_TICKS);
    }

    private static void lightningBurst(ServerPlayerEntity player, ThorState state) {
        if (!state.isReady(ThorAbility.LIGHTNING_BURST) || !state.spendCharge(ThorConstants.BURST_COST)) {
            return;
        }
        for (Entity entity : nearbyLiving(player, 6.0D)) {
            entity.damage(player.getWorld().getDamageSources().lightningBolt(), 7.0F);
            Vec3d push = entity.getPos().subtract(player.getPos()).normalize().multiply(1.1D).add(0.0D, 0.35D, 0.0D);
            entity.setVelocity(entity.getVelocity().add(push));
        }
        spawnSparkCircle(player.getServerWorld(), player.getPos(), 80, 4.0D);
        player.getWorld().playSound(null, player.getX(), player.getY(), player.getZ(), SoundEvents.ENTITY_LIGHTNING_BOLT_THUNDER, SoundCategory.PLAYERS, 0.65F, 1.8F);
        state.setCooldown(ThorAbility.LIGHTNING_BURST, ThorConstants.BURST_COOLDOWN_TICKS);
    }

    private static void mjolnirVortex(ServerPlayerEntity player, ThorState state) {
        if (!state.isReady(ThorAbility.MJOLNIR_VORTEX) || !state.spendCharge(ThorConstants.VORTEX_COST)) {
            return;
        }
        for (Entity entity : nearbyLiving(player, 8.0D)) {
            Vec3d pull = player.getPos().subtract(entity.getPos()).normalize().multiply(0.9D).add(0.0D, 0.25D, 0.0D);
            entity.setVelocity(entity.getVelocity().add(pull));
            entity.damage(player.getWorld().getDamageSources().playerAttack(player), 5.0F);
        }
        spawnSparkCircle(player.getServerWorld(), player.getPos(), 96, 5.0D);
        player.getWorld().playSound(null, player.getX(), player.getY(), player.getZ(), PowerborneSounds.MJOLNIR_SPIN, SoundCategory.PLAYERS, 1.0F, 1.0F);
        state.setCooldown(ThorAbility.MJOLNIR_VORTEX, ThorConstants.VORTEX_COOLDOWN_TICKS);
    }

    private static void thunderJump(ServerPlayerEntity player, ThorState state) {
        if (!state.isReady(ThorAbility.THUNDER_JUMP) || !state.spendCharge(ThorConstants.THUNDER_JUMP_COST)) {
            return;
        }
        Vec3d direction = player.getRotationVec(1.0F).normalize();
        player.setVelocity(direction.multiply(1.4D).add(0.0D, 0.9D, 0.0D));
        player.velocityModified = true;
        spawnSparkCircle(player.getServerWorld(), player.getPos(), 48, 2.0D);
        player.getWorld().playSound(null, player.getX(), player.getY(), player.getZ(), SoundEvents.ITEM_TRIDENT_THUNDER.value(), SoundCategory.PLAYERS, 0.7F, 1.35F);
        state.setCooldown(ThorAbility.THUNDER_JUMP, ThorConstants.THUNDER_JUMP_COOLDOWN_TICKS);
    }

    private static void toggleFlight(ServerPlayerEntity player, ThorState state) {
        state.setFlightEnabled(!state.flightEnabled());
        PlayerAbilities abilities = player.getAbilities();
        if (!abilities.creativeMode) {
            abilities.allowFlying = state.flightEnabled();
            if (!state.flightEnabled()) {
                abilities.flying = false;
            }
            player.sendAbilitiesUpdate();
        }
        player.getWorld().playSound(null, player.getX(), player.getY(), player.getZ(), SoundEvents.BLOCK_BEACON_POWER_SELECT, SoundCategory.PLAYERS, 0.35F, 1.4F);
    }

    private static void godMode(ServerPlayerEntity player, ThorState state) {
        if (!state.spendCharge(ThorConstants.GOD_MODE_COST)) {
            return;
        }
        state.setGodModeTicks(ThorConstants.GOD_MODE_DURATION_TICKS);
        LightningEntity lightning = new LightningEntity(net.minecraft.entity.EntityType.LIGHTNING_BOLT, player.getWorld());
        lightning.setPosition(player.getPos());
        lightning.setCosmetic(true);
        lightning.setChanneler(player);
        player.getWorld().spawnEntity(lightning);
        spawnSparkCircle(player.getServerWorld(), player.getPos(), 120, 4.0D);
        player.getWorld().playSound(null, player.getX(), player.getY(), player.getZ(), SoundEvents.ENTITY_LIGHTNING_BOLT_THUNDER, SoundCategory.PLAYERS, 1.0F, 1.0F);
    }

    private static List<Entity> nearbyLiving(ServerPlayerEntity player, double radius) {
        return player.getWorld().getOtherEntities(player, player.getBoundingBox().expand(radius), entity -> entity instanceof LivingEntity && entity.isAlive());
    }

    private static void spawnSparkCircle(ServerWorld world, Vec3d center, int count, double radius) {
        for (int i = 0; i < count; i++) {
            double angle = (Math.PI * 2.0D * i) / count;
            double x = center.x + Math.cos(angle) * radius;
            double z = center.z + Math.sin(angle) * radius;
            world.spawnParticles(ParticleTypes.ELECTRIC_SPARK, x, center.y + 0.8D, z, 1, 0.05D, 0.2D, 0.05D, 0.02D);
        }
    }

    private static void spawnLineParticles(ServerWorld world, Vec3d start, Vec3d end, int count) {
        Vec3d delta = end.subtract(start);
        for (int i = 0; i < count; i++) {
            Vec3d point = start.add(delta.multiply((double) i / (double) count));
            world.spawnParticles(ParticleTypes.ELECTRIC_SPARK, point.x, point.y, point.z, 1, 0.04D, 0.04D, 0.04D, 0.01D);
        }
    }
}
