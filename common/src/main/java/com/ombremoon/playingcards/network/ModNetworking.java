package com.ombremoon.playingcards.network;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

import com.ombremoon.playingcards.data.Costs;
import com.ombremoon.playingcards.gamerules.CardGameRules;
import com.ombremoon.playingcards.main.CommonClass;
import com.ombremoon.playingcards.util.ItemHelper;

import dev.architectury.networking.NetworkChannel;
import dev.architectury.utils.GameInstance;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;

public class ModNetworking {
    public static final NetworkChannel PACKET_CHANNEL = NetworkChannel.create(CommonClass.customLocation("main"));

    public static void cardInteract(int slot) {
        sendToServer(new InteractCardPacket(slot));
    }

    public static void syncCosts(Costs costs) {
        sendToClients(new SyncCostsPacket(costs));
    }

    public static void syncCardCountRule(boolean show) {
        sendToClients(new SyncCardCountPacket(show));
    }

    public static void syncCardCountOf(Player player, int count) {
        if (player.level().getGameRules().getBoolean(CardGameRules.SHOW_PLAYER_CARD_COUNT)) {
            sendToClients(new SyncCardCountPacket(player.getUUID(), count));
        }
    }

    public static void syncCardCountOf(Player player) {
        ModNetworking.syncCardCountOf(player, ItemHelper.getPlayerCardCount(player));
    }

    public static void syncCardCountsAll() {
        Map<UUID, Integer> counts = new HashMap<>();
        MinecraftServer server = GameInstance.getServer();
        for (ServerPlayer p : server.getPlayerList().getPlayers()) {
            counts.put(p.getUUID(), ItemHelper.getPlayerCardCount(p));
        }
        syncCardCounts(counts, server.getGameRules().getBoolean(CardGameRules.SHOW_PLAYER_CARD_COUNT));
    }

    public static void syncCardCountsAllTo(ServerPlayer player) {
        Map<UUID, Integer> counts = new HashMap<>();
        MinecraftServer server = GameInstance.getServer();
        for (ServerPlayer p : server.getPlayerList().getPlayers()) {
            counts.put(p.getUUID(), ItemHelper.getPlayerCardCount(p));
        }
        syncCardCountsTo(counts, server.getGameRules().getBoolean(CardGameRules.SHOW_PLAYER_CARD_COUNT), player);
    }

    public static void syncCardCounts(Map<UUID, Integer> counts, boolean show) {
        sendToClients(new SyncCardCountPacket(counts, show));
    }

    public static void syncCardCountsTo(Map<UUID, Integer> counts, boolean show, ServerPlayer player) {
        sendToPlayer(new SyncCardCountPacket(counts, show), player);
    }

    public static void registerPackets() {
        PACKET_CHANNEL.register(InteractCardPacket.class, InteractCardPacket::encode,
                InteractCardPacket::new, InteractCardPacket::apply);
        PACKET_CHANNEL.register(SyncCardCountPacket.class, SyncCardCountPacket::encode,
                SyncCardCountPacket::new, SyncCardCountPacket::apply);
        PACKET_CHANNEL.register(SyncCostsPacket.class, SyncCostsPacket::encode, SyncCostsPacket::new,
                SyncCostsPacket::apply);
    }

    protected static <MSG> void sendToServer(MSG message) {
        PACKET_CHANNEL.sendToServer(message);
    }

    public static <MSG> void sendToPlayer(MSG message, ServerPlayer serverPlayer) {
        PACKET_CHANNEL.sendToPlayer(serverPlayer, message);
    }

    public static <MSG> void sendToClients(MSG message) {
        PACKET_CHANNEL.sendToPlayers(GameInstance.getServer().getPlayerList().getPlayers(), message);
    }
}
