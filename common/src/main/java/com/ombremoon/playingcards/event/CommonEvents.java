package com.ombremoon.playingcards.event;

import com.ombremoon.playingcards.gamerules.CardGameRules;
import com.ombremoon.playingcards.item.ItemCardCovered;
import com.ombremoon.playingcards.network.ModNetworking;
import com.ombremoon.playingcards.util.ItemHelper;
import dev.architectury.event.EventResult;
import dev.architectury.event.events.common.PlayerEvent;

public class CommonEvents {

    public static void register() {
        PlayerEvent.PICKUP_ITEM_POST.register((player, entity, stack) -> {
            if (player.level().isClientSide())
                return;

            if (stack.getItem() instanceof ItemCardCovered) {
                ModNetworking.syncCardCountOf(player, 1 + ItemHelper.getPlayerCardCount(player));
            }
        });
        PlayerEvent.DROP_ITEM.register((player, entity) -> {
            if (player.level().isClientSide())
                return EventResult.pass();

            if (entity.getItem().getItem() instanceof ItemCardCovered) {
                ModNetworking.syncCardCountOf(player);
            }
            return EventResult.pass();
        });
        PlayerEvent.PLAYER_JOIN.register((player) -> {
            if (player.level().isClientSide())
                return;

            boolean rule = player.level().getGameRules().getBoolean(CardGameRules.SHOW_PLAYER_CARD_COUNT);
            if (rule) {
                ModNetworking.syncCardCountOf(player);
                ModNetworking.syncCardCountsAllTo(player);
            }
        });
    }
}
