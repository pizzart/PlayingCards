package com.ombremoon.playingcards.gamerules;

import com.ombremoon.playingcards.network.ModNetworking;

import net.minecraft.world.level.GameRules;

public class CardGameRules {

    public static GameRules.Key<GameRules.BooleanValue> SHOW_PLAYER_CARD_COUNT = GameRules
            .register("showPlayerCardCount", GameRules.Category.PLAYER,
                    GameRules.BooleanValue.create(true, (server, rule) -> ModNetworking.syncCardCountsAll()));

    public static void init() {
    }
}
