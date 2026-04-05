package com.ombremoon.playingcards.event;

import com.mojang.blaze3d.platform.InputConstants;
import com.ombremoon.playingcards.item.ItemCardCovered;
import com.ombremoon.playingcards.mixin.AbstractContainerScreenAccessor;
import com.ombremoon.playingcards.network.ModNetworking;
import com.ombremoon.playingcards.util.CardHelper;

import dev.architectury.event.EventResult;
import dev.architectury.event.events.client.ClientRawInputEvent;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.Slot;

public class ClientEvents {

    public static void register() {
        ClientRawInputEvent.MOUSE_CLICKED_PRE.register((mc, button, action, mods) -> {
            boolean inInventory = mc.screen != null && button == InputConstants.MOUSE_BUTTON_RIGHT;
            boolean shouldFlip = action == InputConstants.PRESS
                    && ((mc.screen == null && button == InputConstants.MOUSE_BUTTON_LEFT) || inInventory);
            Player player = mc.player;
            if (shouldFlip && player != null) {
                if (inInventory) {
                    if (mc.screen instanceof AbstractContainerScreen s) {
                        Slot slot = ((AbstractContainerScreenAccessor) s).getHoveredSlot();
                        if (slot != null
                                && slot.getItem().getItem() instanceof ItemCardCovered) {
                            CardHelper.flipCard(slot.getContainerSlot(), player);
                            ModNetworking.cardInteract(slot.getContainerSlot());
                            return EventResult.interruptFalse();
                        }
                    }
                } else if (player.getMainHandItem().getItem() instanceof ItemCardCovered) {
                    CardHelper.flipCardInMainHand(player);
                    ModNetworking.cardInteract(player.getInventory().selected);
                    return EventResult.interruptFalse();
                }
            }
            return EventResult.pass();
        });
    }
}
