package com.ombremoon.playingcards.fabric;

import com.ombremoon.playingcards.client.renderer.BettingLineBlockRenderer;
import com.ombremoon.playingcards.client.renderer.EntityCardDeckRenderer;
import com.ombremoon.playingcards.client.renderer.EntityCardRenderer;
import com.ombremoon.playingcards.client.renderer.EntityDiceRenderer;
import com.ombremoon.playingcards.client.renderer.EntityPokerChipRenderer;
import com.ombremoon.playingcards.client.renderer.EntitySeatRenderer;
import com.ombremoon.playingcards.client.screen.BettingLineScreen;
import com.ombremoon.playingcards.event.ClientEvents;
import com.ombremoon.playingcards.registry.BlockEntityTypes;
import com.ombremoon.playingcards.registry.EntityTypes;
import com.ombremoon.playingcards.registry.MenuTypes;
import com.ombremoon.playingcards.registry.ModelOverrides;

import dev.architectury.registry.client.level.entity.EntityRendererRegistry;
import dev.architectury.registry.client.rendering.BlockEntityRendererRegistry;
import dev.architectury.registry.menu.MenuRegistry;
import net.fabricmc.api.ClientModInitializer;

public class PlayingCardsFabricClient implements ClientModInitializer {

    @Override
    public void onInitializeClient() {
        ClientEvents.register();
        MenuRegistry.registerScreenFactory(MenuTypes.BET_MENU.get(), BettingLineScreen::new);
        ModelOverrides.register();

        EntityRendererRegistry.register(EntityTypes.CARD, EntityCardRenderer::new);
        EntityRendererRegistry.register(EntityTypes.CARD_DECK, EntityCardDeckRenderer::new);
        EntityRendererRegistry.register(EntityTypes.POKER_CHIP, EntityPokerChipRenderer::new);
        EntityRendererRegistry.register(EntityTypes.DICE, EntityDiceRenderer::new);
        EntityRendererRegistry.register(EntityTypes.SEAT, EntitySeatRenderer::new);
        BlockEntityRendererRegistry.register(BlockEntityTypes.BET_BLOCK.get(), BettingLineBlockRenderer::new);
    }
}
