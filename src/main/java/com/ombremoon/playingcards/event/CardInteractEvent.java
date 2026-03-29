package com.ombremoon.playingcards.event;

import com.mojang.blaze3d.platform.InputConstants;
import com.ombremoon.playingcards.item.ItemCardCovered;
import com.ombremoon.playingcards.network.ModNetworking;
import com.ombremoon.playingcards.util.CardHelper;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.client.event.InputEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;

public class CardInteractEvent {
    @SubscribeEvent
    @OnlyIn(Dist.CLIENT)
    public void onClick(InputEvent.MouseButton event) {
        Minecraft mc = Minecraft.getInstance();
        boolean inInventory = mc.screen != null && event.getButton() == InputConstants.MOUSE_BUTTON_RIGHT;
        boolean shouldFlip = event.getAction() == InputConstants.PRESS
                && ((mc.screen == null && event.getButton() == InputConstants.MOUSE_BUTTON_LEFT) || inInventory);
        Player player = mc.player;
        if (shouldFlip && player != null) {
            if (inInventory) {
                AbstractContainerScreen<?> s = (AbstractContainerScreen<?>) mc.screen;
                Slot slot = s.getSlotUnderMouse();
                if (slot != null
                        && slot.getItem().getItem() instanceof ItemCardCovered) {
                    CardHelper.flipCard(slot.getSlotIndex(), player);
                    ModNetworking.cardInteract(slot.getSlotIndex());
                    if (event.isCancelable()) {
                        event.setCanceled(true);
                    }
                }
            } else {
                ItemStack heldStack = player.getMainHandItem();
                if (heldStack.getItem() instanceof ItemCardCovered) {
                    CardHelper.flipCardInMainHand(player);
                    ModNetworking.cardInteract(player.getInventory().selected);
                    if (event.isCancelable()) {
                        event.setCanceled(true);
                    }
                }
            }
        }
    }
}
