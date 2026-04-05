package com.ombremoon.playingcards.util;

import com.ombremoon.playingcards.item.ItemCardCovered;
import com.ombremoon.playingcards.network.ModNetworking;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

public class ItemHelper {

    public static CompoundTag getNBT(ItemStack stack) {
        return stack.getOrCreateTag();
    }

    public static void addCard(Player player, ItemStack stack) {
        boolean addedNow = addStackOrSpawn(player.level(), player, stack);
        if (!player.level().isClientSide() && addedNow) {
            ModNetworking.syncCardCountOf(player);
        }
    }

    public static void removeCard(Player player, ItemStack stack) {
        stack.shrink(1);
        if (!player.level().isClientSide()) {
            ModNetworking.syncCardCountOf(player);
        }
    }

    public static boolean addStackOrSpawn(Level level, Player player, ItemStack stack) {
        ItemStack mainHandItem = player.getMainHandItem();
        int slot = mainHandItem.isEmpty() ? player.getInventory().selected : -1;
        boolean added = player.getInventory().add(slot, stack);
        if (!added)
            ItemHelper.spawnStackAtEntity(level, player, stack);
        return added;
    }

    public static ItemEntity spawnStackAtEntity(Level world, Entity entity, ItemStack stack) {
        ItemEntity item = new ItemEntity(world, entity.getX(), entity.getY(), entity.getZ(), stack);
        item.setTarget(entity.getUUID());
        item.setNoPickUpDelay();
        item.setDeltaMovement(0, 0, 0);
        world.addFreshEntity(item);
        return item;
    }

    public static int getPlayerCardCount(Player player) {
        return player.getInventory().clearOrCountMatchingItems(
                i -> i.getItem() instanceof ItemCardCovered, 0, player.inventoryMenu.getCraftSlots());
    }
}
