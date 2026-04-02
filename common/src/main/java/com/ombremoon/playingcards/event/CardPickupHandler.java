package com.ombremoon.playingcards.event;

import com.ombremoon.playingcards.item.ItemCardCovered;
import com.ombremoon.playingcards.network.ModNetworking;
import com.ombremoon.playingcards.util.ItemHelper;

import net.minecraft.world.entity.player.Player;
import net.minecraftforge.event.entity.player.EntityItemPickupEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;

public class CardPickupHandler {

    @SubscribeEvent
    public static void onPickup(EntityItemPickupEvent event) {
        if (event.getEntity().level().isClientSide())
            return;

        if (event.getItem().getItem().getItem() instanceof ItemCardCovered) {
            Player player = event.getEntity();
            ModNetworking.syncCardCount(player, 1 + ItemHelper.getPlayerCardCount(player));
        }
    }
}
