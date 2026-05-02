package com.grebeshok105.powerborne.item;

import com.grebeshok105.powerborne.entity.MjolnirProjectileEntity;
import com.grebeshok105.powerborne.sound.PowerborneSounds;
import com.grebeshok105.powerborne.thor.ThorStateManager;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.sound.SoundCategory;
import net.minecraft.util.Hand;
import net.minecraft.util.TypedActionResult;
import net.minecraft.world.World;

public final class MjolnirItem extends Item {
    public MjolnirItem(Settings settings) {
        super(settings);
    }

    @Override
    public TypedActionResult<ItemStack> use(World world, PlayerEntity player, Hand hand) {
        ItemStack stack = player.getStackInHand(hand);
        if (world.isClient()) {
            return TypedActionResult.success(stack);
        }

        if (player instanceof ServerPlayerEntity serverPlayer && hand == Hand.MAIN_HAND) {
            MjolnirProjectileEntity projectile = MjolnirProjectileEntity.createThrown(serverPlayer, stack.copyWithCount(1));
            world.spawnEntity(projectile);
            stack.decrement(1);
            ThorStateManager.get(serverPlayer).setMjolnir(projectile.getUuid());
            world.playSound(null, player.getX(), player.getY(), player.getZ(), PowerborneSounds.MJOLNIR_THROW, SoundCategory.PLAYERS, 1.0F, 1.0F);
        }

        return TypedActionResult.success(stack);
    }
}
