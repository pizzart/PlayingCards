package com.ombremoon.playingcards.main;

import com.ombremoon.playingcards.entity.data.PCDataSerializers;
import com.ombremoon.playingcards.event.CardInteractEvent;
import com.ombremoon.playingcards.event.PlayerLoginEventHandler;
import com.ombremoon.playingcards.init.EntityTypes;
import com.ombremoon.playingcards.init.MenuTypes;
import com.ombremoon.playingcards.init.ModelOverrides;
import com.ombremoon.playingcards.network.ModNetworking;
import com.ombremoon.playingcards.render.*;
import com.ombremoon.playingcards.screens.BetBlockScreen;
import net.minecraft.client.gui.screens.MenuScreens;
import net.minecraft.client.renderer.entity.EntityRenderers;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.AddReloadListenerEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;
import net.minecraftforge.fml.event.lifecycle.FMLDedicatedServerSetupEvent;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

@Mod(PCReference.MOD_ID)
@Mod.EventBusSubscriber(bus=Mod.EventBusSubscriber.Bus.MOD)
public class PlayingCards {
    public static Logger LOGGER = LogManager.getLogger(PCReference.MOD_ID);
    public PlayingCards() {
        IEventBus modEventBus = FMLJavaModLoadingContext.get().getModEventBus();
//        CommonClass.init(modEventBus);
//        modEventBus.addListener(this::onCommonSetup);
//        modEventBus.addListener(this::onServerSetup);
//        modEventBus.addListener(this::onClientSetup);
//        MinecraftForge.EVENT_BUS.addListener(this::addReloadListeners);
        MinecraftForge.EVENT_BUS.register(this);
        EntityDataSerializers.registerSerializer(PCDataSerializers.STACK);
    }

    private void addReloadListeners(AddReloadListenerEvent event) {
        event.addListener(new CostsReloadListener());
    }

    private void onCommonSetup(final FMLCommonSetupEvent event) {
        ModNetworking.registerPackets();
        MinecraftForge.EVENT_BUS.register(new CardInteractEvent());
        MinecraftForge.EVENT_BUS.register(new PlayerLoginEventHandler());
        LOGGER.debug("common setup!");
    }

    private void onServerSetup(final FMLDedicatedServerSetupEvent event) {
        LOGGER.debug("server setup!");
    }

    private void onClientSetup(final FMLClientSetupEvent event) {
        ModelOverrides.init();

        LOGGER.debug("client setup!");
        EntityRenderers.register(EntityTypes.CARD.get(), RenderEntityCard::new);
        EntityRenderers.register(EntityTypes.CARD_DECK.get(), RenderEntityCardDeck::new);
        EntityRenderers.register(EntityTypes.POKER_CHIP.get(), RenderEntityPokerChip::new);
        EntityRenderers.register(EntityTypes.DICE.get(), RenderEntityDice::new);
        EntityRenderers.register(EntityTypes.SEAT.get(), RenderEntitySeat::new);
//        event.enqueueWork(
//                () -> MenuScreens.register(MenuTypes.BET_MENU.get(), BetBlockScreen::new)
//        );
    }
}