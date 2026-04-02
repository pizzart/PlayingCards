package com.ombremoon.playingcards.event;

import com.ombremoon.playingcards.item.ItemCardCovered;
import com.ombremoon.playingcards.network.ModNetworking;

import net.minecraftforge.event.entity.item.ItemTossEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;

public class CardTossHandler {

    @SubscribeEvent
    public static void onToss(ItemTossEvent event) {
        if (event.getEntity().level().isClientSide())
            return;
        if (event.getEntity().getItem().getItem() instanceof ItemCardCovered) {
            ModNetworking.syncCardCount(event.getPlayer());
        }
    }
}
