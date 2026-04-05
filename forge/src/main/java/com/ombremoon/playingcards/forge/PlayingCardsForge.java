package com.ombremoon.playingcards.forge;

import com.ombremoon.playingcards.main.PCReference;
import com.ombremoon.playingcards.registry.BlockEntityTypes;
import com.ombremoon.playingcards.registry.EntityTypes;
import com.ombremoon.playingcards.registry.MenuTypes;
import com.ombremoon.playingcards.registry.ModelOverrides;
import com.ombremoon.playingcards.PlayingCards;
import com.ombremoon.playingcards.client.renderer.BettingLineBlockRenderer;
import com.ombremoon.playingcards.client.renderer.EntityCardDeckRenderer;
import com.ombremoon.playingcards.client.renderer.EntityCardRenderer;
import com.ombremoon.playingcards.client.renderer.EntityDiceRenderer;
import com.ombremoon.playingcards.client.renderer.EntityPokerChipRenderer;
import com.ombremoon.playingcards.client.renderer.EntitySeatRenderer;
import com.ombremoon.playingcards.client.screen.BettingLineScreen;
import com.ombremoon.playingcards.event.ClientEvents;

import dev.architectury.platform.forge.EventBuses;
import net.minecraft.client.gui.screens.MenuScreens;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;

@Mod(PCReference.MOD_ID)
public class PlayingCardsForge {
    public PlayingCardsForge(FMLJavaModLoadingContext context) {
        IEventBus modBus = context.getModEventBus();
        EventBuses.registerModEventBus(PCReference.MOD_ID, modBus);
        PlayingCards.init();
        modBus.addListener(this::onClientSetup);
        modBus.addListener(this::registerEntityRenderers);
    }

    public void onClientSetup(FMLClientSetupEvent event) {
        event.enqueueWork(() -> {
            ClientEvents.register();
            MenuScreens.register(MenuTypes.BET_MENU.get(), BettingLineScreen::new);
            ModelOverrides.register();
        });
    }

    public void registerEntityRenderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerEntityRenderer(EntityTypes.CARD.get(), EntityCardRenderer::new);
        event.registerEntityRenderer(EntityTypes.CARD_DECK.get(), EntityCardDeckRenderer::new);
        event.registerEntityRenderer(EntityTypes.POKER_CHIP.get(), EntityPokerChipRenderer::new);
        event.registerEntityRenderer(EntityTypes.DICE.get(), EntityDiceRenderer::new);
        event.registerEntityRenderer(EntityTypes.SEAT.get(), EntitySeatRenderer::new);
        event.registerBlockEntityRenderer(BlockEntityTypes.BET_BLOCK.get(), BettingLineBlockRenderer::new);
    }
}
