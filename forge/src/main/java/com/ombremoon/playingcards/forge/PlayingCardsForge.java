package com.ombremoon.playingcards.forge;

import com.ombremoon.playingcards.main.PCReference;
import com.ombremoon.playingcards.main.PlayingCards;

import dev.architectury.platform.forge.EventBuses;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;

@Mod(PCReference.MOD_ID)
public class PlayingCardsForge {
    public PlayingCardsForge(FMLJavaModLoadingContext context) {
        EventBuses.registerModEventBus(PCReference.MOD_ID, context.getModEventBus());
        PlayingCards.init();
    }
}
