package com.ombremoon.playingcards;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

import com.ombremoon.playingcards.data.DataSerializers;
import com.ombremoon.playingcards.event.CommonEvents;
import com.ombremoon.playingcards.gamerules.CardGameRules;
import com.ombremoon.playingcards.main.CommonClass;
import com.ombremoon.playingcards.registry.Registries;

import dev.architectury.event.events.common.LifecycleEvent;

import com.ombremoon.playingcards.network.ModNetworking;
import com.ombremoon.playingcards.data.Costs;
import com.ombremoon.playingcards.event.CostsReloadHandler;

import dev.architectury.registry.ReloadListenerRegistry;
import net.minecraft.server.packs.PackType;

public class PlayingCards {
    public static boolean showCardCounts = true;
    public static final Map<UUID, Integer> cardCounts = new HashMap<>();

    public static void init() {
        Registries.register();
        DataSerializers.register();
        ModNetworking.registerPackets();
        CardGameRules.init();
        CommonEvents.register();

        ReloadListenerRegistry.register(PackType.SERVER_DATA, new CostsReloadHandler(),
                CommonClass.customLocation("costs"));
        LifecycleEvent.SERVER_LEVEL_LOAD.register((level) -> {
            Costs.COSTS.addMissingRandom(level.getSeed());
            ModNetworking.syncCosts(Costs.COSTS);
        });
    }
}
