package com.ombremoon.playingcards.fabric;

import com.ombremoon.playingcards.main.PlayingCards;

import net.fabricmc.api.ModInitializer;

public class PlayingCardsFabric implements ModInitializer {

    @Override
    public void onInitialize() {
        PlayingCards.init();
    }
}
