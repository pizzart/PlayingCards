package com.ombremoon.playingcards.main;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

import com.ombremoon.playingcards.client.renderer.*;
import com.ombremoon.playingcards.entity.data.PCDataSerializers;
import com.ombremoon.playingcards.event.CardInteractEvent;
import com.ombremoon.playingcards.event.CardPickupHandler;
import com.ombremoon.playingcards.event.CardTossHandler;
import com.ombremoon.playingcards.event.RenderPlayerHandler;
import com.ombremoon.playingcards.gamerules.CardGameRules;
import com.ombremoon.playingcards.network.SyncCostsPacket;
import com.ombremoon.playingcards.registry.BlockEntityTypes;
import com.ombremoon.playingcards.registry.EntityTypes;
import com.ombremoon.playingcards.registry.MenuTypes;
import com.ombremoon.playingcards.registry.ModelOverrides;
import com.ombremoon.playingcards.network.ModNetworking;
import com.ombremoon.playingcards.client.screens.BetBlockScreen;
import com.ombremoon.playingcards.data.Costs;
import com.ombremoon.playingcards.event.CostsReloadHandler;
import com.ombremoon.playingcards.event.PlayerJoinHandler;

import net.minecraft.client.gui.screens.MenuScreens;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.AddReloadListenerEvent;
import net.minecraftforge.event.OnDatapackSyncEvent;
import net.minecraftforge.event.server.ServerStartedEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;
import net.minecraftforge.fml.event.lifecycle.FMLDedicatedServerSetupEvent;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.server.ServerLifecycleHooks;

@Mod(PCReference.MOD_ID)
@Mod.EventBusSubscriber(bus = Mod.EventBusSubscriber.Bus.MOD)
public class PlayingCards {
    public static boolean showCardCounts = true;
    public static final Map<UUID, Integer> cardCounts = new HashMap<>();

    public PlayingCards(FMLJavaModLoadingContext context) {
        IEventBus modEventBus = context.getModEventBus();
        CommonClass.init(modEventBus);
        modEventBus.addListener(this::onCommonSetup);
        modEventBus.addListener(this::onServerSetup);
        modEventBus.addListener(this::onClientSetup);
        modEventBus.addListener(this::addEntityRenderers);
        MinecraftForge.EVENT_BUS.addListener(this::onServerStarted);
        MinecraftForge.EVENT_BUS.addListener(this::onDatapackSync);
        MinecraftForge.EVENT_BUS.addListener(this::addReloadListeners);
        MinecraftForge.EVENT_BUS.register(this);
        EntityDataSerializers.registerSerializer(PCDataSerializers.STACK);
    }

    private void addReloadListeners(AddReloadListenerEvent event) {
        event.addListener(new CostsReloadHandler());
    }

    private void addEntityRenderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerBlockEntityRenderer(BlockEntityTypes.BET_BLOCK.get(), BetBlockRenderer::new);
        event.registerEntityRenderer(EntityTypes.CARD.get(), RenderEntityCard::new);
        event.registerEntityRenderer(EntityTypes.CARD_DECK.get(), RenderEntityCardDeck::new);
        event.registerEntityRenderer(EntityTypes.POKER_CHIP.get(), RenderEntityPokerChip::new);
        event.registerEntityRenderer(EntityTypes.DICE.get(), RenderEntityDice::new);
        event.registerEntityRenderer(EntityTypes.SEAT.get(), RenderEntitySeat::new);
    }

    private void onCommonSetup(final FMLCommonSetupEvent event) {
        ModNetworking.registerPackets();
        CardGameRules.init();
        MinecraftForge.EVENT_BUS.register(PlayerJoinHandler.class);
        MinecraftForge.EVENT_BUS.register(CardPickupHandler.class);
        MinecraftForge.EVENT_BUS.register(CardTossHandler.class);
    }

    private void onServerSetup(final FMLDedicatedServerSetupEvent event) {
    }

    private void onServerStarted(ServerStartedEvent event) {
        MinecraftServer server = event.getServer();
        Costs.COSTS.addMissingRandom(server.getWorldData().worldGenOptions().seed());
        ModNetworking.syncCosts(Costs.COSTS);
    }

    private void onDatapackSync(OnDatapackSyncEvent event) {
        if (event.getPlayer() == null) {
            MinecraftServer server = ServerLifecycleHooks.getCurrentServer();
            if (server != null) {
                long seed = server.overworld().getSeed();
                Costs.COSTS.addMissingRandom(seed);
            }
        }

        for (ServerPlayer player : event.getPlayers()) {
            ModNetworking.sendToPlayer(new SyncCostsPacket(Costs.COSTS), player);
        }
    }

    private void onClientSetup(final FMLClientSetupEvent event) {
        ModelOverrides.init();

        MinecraftForge.EVENT_BUS.register(CardInteractEvent.class);
        MinecraftForge.EVENT_BUS.register(RenderPlayerHandler.class);
        event.enqueueWork(
                () -> MenuScreens.register(MenuTypes.BET_MENU.get(), BetBlockScreen::new));
    }
}
