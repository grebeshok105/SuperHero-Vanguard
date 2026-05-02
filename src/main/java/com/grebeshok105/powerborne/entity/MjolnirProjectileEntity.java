package com.grebeshok105.powerborne.entity;

import com.grebeshok105.powerborne.item.PowerborneItems;
import com.grebeshok105.powerborne.sound.PowerborneSounds;
import com.grebeshok105.powerborne.thor.ThorState;
import com.grebeshok105.powerborne.thor.ThorStateManager;
import java.util.UUID;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.projectile.thrown.ThrownItemEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.sound.SoundCategory;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.hit.EntityHitResult;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

public final class MjolnirProjectileEntity extends ThrownItemEntity {
    private static final String OWNER_UUID_KEY = "OwnerUuid";
    private static final String RETURNING_KEY = "Returning";
    private static final int MAX_AGE_TICKS = 20 * 12;
    private UUID ownerUuid;
    private boolean returning;

    public MjolnirProjectileEntity(EntityType<? extends MjolnirProjectileEntity> entityType, World world) {
        super(entityType, world);
        setNoGravity(true);
    }

    public static MjolnirProjectileEntity createThrown(ServerPlayerEntity player, ItemStack stack) {
        MjolnirProjectileEntity entity = new MjolnirProjectileEntity(PowerborneEntities.MJOLNIR_PROJECTILE, player.getWorld());
        entity.setOwner(player);
        entity.ownerUuid = player.getUuid();
        entity.setItem(stack.copyWithCount(1));
        entity.setPosition(player.getEyePos().add(player.getRotationVec(1.0F).multiply(0.75D)));
        entity.setVelocity(player, player.getPitch(), player.getYaw(), 0.0F, 2.0F, 0.35F);
        return entity;
    }

    public void startReturning() {
        returning = true;
        setNoGravity(true);
    }

    @Override
    public void tick() {
        super.tick();
        if (getWorld().isClient()) {
            return;
        }

        ServerPlayerEntity owner = findOwner();
        if (owner == null || age > MAX_AGE_TICKS) {
            dropMjolnir();
            discard();
            return;
        }

        if (returning || age > 30) {
            returning = true;
            Vec3d target = owner.getEyePos().subtract(getPos());
            if (target.lengthSquared() < 2.25D) {
                returnToOwner(owner);
                return;
            }
            setVelocity(target.normalize().multiply(1.25D));
        }
    }

    @Override
    protected void onEntityHit(EntityHitResult entityHitResult) {
        super.onEntityHit(entityHitResult);
        if (getWorld().isClient()) {
            return;
        }
        Entity hit = entityHitResult.getEntity();
        Entity owner = getOwner();
        if (hit == owner) {
            return;
        }
        hit.damage(getWorld().getDamageSources().thrown(this, owner), 12.0F);
        hit.setVelocity(hit.getVelocity().add(getVelocity().normalize().multiply(0.8D)));
        getWorld().playSound(null, getX(), getY(), getZ(), PowerborneSounds.MJOLNIR_HIT, SoundCategory.PLAYERS, 1.0F, 1.0F);
        startReturning();
    }

    @Override
    protected void onBlockHit(BlockHitResult blockHitResult) {
        super.onBlockHit(blockHitResult);
        if (!getWorld().isClient()) {
            startReturning();
        }
    }

    @Override
    protected Item getDefaultItem() {
        return PowerborneItems.MJOLNIR;
    }

    @Override
    public void writeCustomDataToNbt(NbtCompound nbt) {
        super.writeCustomDataToNbt(nbt);
        if (ownerUuid != null) {
            nbt.putUuid(OWNER_UUID_KEY, ownerUuid);
        }
        nbt.putBoolean(RETURNING_KEY, returning);
    }

    @Override
    public void readCustomDataFromNbt(NbtCompound nbt) {
        super.readCustomDataFromNbt(nbt);
        if (nbt.containsUuid(OWNER_UUID_KEY)) {
            ownerUuid = nbt.getUuid(OWNER_UUID_KEY);
        }
        returning = nbt.getBoolean(RETURNING_KEY);
    }

    private ServerPlayerEntity findOwner() {
        if (getOwner() instanceof ServerPlayerEntity player) {
            return player;
        }
        if (ownerUuid == null || getWorld().getServer() == null) {
            return null;
        }
        return getWorld().getServer().getPlayerManager().getPlayer(ownerUuid);
    }

    private void returnToOwner(ServerPlayerEntity owner) {
        if (!owner.giveItemStack(new ItemStack(PowerborneItems.MJOLNIR))) {
            owner.dropItem(new ItemStack(PowerborneItems.MJOLNIR), false);
        }
        ThorState state = ThorStateManager.get(owner);
        if (getUuid().equals(state.mjolnirUuid())) {
            state.clearMjolnir();
        }
        getWorld().playSound(null, owner.getX(), owner.getY(), owner.getZ(), PowerborneSounds.MJOLNIR_CATCH, SoundCategory.PLAYERS, 1.0F, 1.0F);
        discard();
    }

    private void dropMjolnir() {
        if (!getWorld().isClient()) {
            dropStack(new ItemStack(PowerborneItems.MJOLNIR));
        }
    }
}
