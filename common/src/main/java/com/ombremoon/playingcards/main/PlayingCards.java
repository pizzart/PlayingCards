package com.ombremoon.playingcards.main;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

import com.ombremoon.playingcards.client.renderer.*;
import com.ombremoon.playingcards.entity.data.PCDataSerializers;
import com.ombremoon.playingcards.event.ClientEvents;
import com.ombremoon.playingcards.event.CommonEvents;
import com.ombremoon.playingcards.gamerules.CardGameRules;
import com.ombremoon.playingcards.registry.BlockEntityTypes;
import com.ombremoon.playingcards.registry.EntityTypes;
import com.ombremoon.playingcards.registry.MenuTypes;
import com.ombremoon.playingcards.registry.ModelOverrides;

import dev.architectury.event.events.client.ClientLifecycleEvent;
import dev.architectury.event.events.common.LifecycleEvent;

import com.ombremoon.playingcards.network.ModNetworking;
import com.ombremoon.playingcards.client.screens.BetBlockScreen;
import com.ombremoon.playingcards.data.Costs;
import com.ombremoon.playingcards.event.CostsReloadHandler;

import dev.architectury.registry.ReloadListenerRegistry;
import dev.architectury.registry.client.level.entity.EntityRendererRegistry;
import dev.architectury.registry.client.rendering.BlockEntityRendererRegistry;
import dev.architectury.registry.menu.MenuRegistry;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.server.packs.PackType;

public class PlayingCards {
    public static boolean showCardCounts = true;
    public static final Map<UUID, Integer> cardCounts = new HashMap<>();

    public static void init() {
        ClientLifecycleEvent.CLIENT_SETUP.register((mc) -> {
            ModelOverrides.init();
            BlockEntityRendererRegistry.register(BlockEntityTypes.BET_BLOCK.get(), BetBlockRenderer::new);
            EntityRendererRegistry.register(EntityTypes.CARD, RenderEntityCard::new);
            EntityRendererRegistry.register(EntityTypes.CARD_DECK, RenderEntityCardDeck::new);
            EntityRendererRegistry.register(EntityTypes.POKER_CHIP, RenderEntityPokerChip::new);
            EntityRendererRegistry.register(EntityTypes.DICE, RenderEntityDice::new);
            EntityRendererRegistry.register(EntityTypes.SEAT, RenderEntitySeat::new);

            ClientEvents.register();
            MenuRegistry.registerScreenFactory(MenuTypes.BET_MENU.get(), BetBlockScreen::new);
        });
        LifecycleEvent.SETUP.register(() -> {
            ModNetworking.registerPackets();
            CardGameRules.init();
            CommonEvents.register();
        });

        CommonClass.register();
        ReloadListenerRegistry.register(PackType.SERVER_DATA, new CostsReloadHandler(),
                CommonClass.customLocation("costs"));
        EntityDataSerializers.registerSerializer(PCDataSerializers.STACK);

        LifecycleEvent.SERVER_LEVEL_LOAD.register((level) -> {
            Costs.COSTS.addMissingRandom(level.getSeed());
            ModNetworking.syncCosts(Costs.COSTS);
        });
    }
}
