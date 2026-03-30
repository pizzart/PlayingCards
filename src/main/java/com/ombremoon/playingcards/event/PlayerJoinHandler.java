package com.ombremoon.playingcards.event;

import com.ombremoon.playingcards.gamerules.CardGameRules;
import com.ombremoon.playingcards.network.ModNetworking;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.event.entity.player.PlayerEvent.PlayerLoggedInEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;

public class PlayerJoinHandler {

    @SubscribeEvent
    public static void onPlayerJoin(PlayerLoggedInEvent event) {
        Player player = event.getEntity();
        if (player.level().isClientSide())
            return;
        boolean rule = player.level().getGameRules().getBoolean(CardGameRules.SHOW_PLAYER_CARD_COUNT);
        if (rule) {
            ModNetworking.syncCardCount(player);
            ModNetworking.syncCardCountsAll((ServerPlayer) player);
        }
    }
}
