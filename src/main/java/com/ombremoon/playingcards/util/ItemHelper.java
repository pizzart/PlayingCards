package com.ombremoon.playingcards.util;


import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

public class ItemHelper {

    public static CompoundTag getNBT(ItemStack stack) {
        return stack.getOrCreateTag();
    }

    public static void spawnStackAtEntity(Level world, Entity entity, ItemStack stack) {
        ItemEntity item = new ItemEntity(world, entity.getX(), entity.getY(), entity.getZ(), stack);
        item.setTarget(entity.getUUID());
        item.setNoPickUpDelay();
        item.setDeltaMovement(0, 0, 0);
        world.addFreshEntity(item);
    }
}
