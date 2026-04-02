package com.ombremoon.playingcards.network;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

import com.ombremoon.playingcards.data.Costs;
import com.ombremoon.playingcards.gamerules.CardGameRules;
import com.ombremoon.playingcards.main.CommonClass;
import com.ombremoon.playingcards.util.ItemHelper;

import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.PacketDistributor;
import net.minecraftforge.network.simple.SimpleChannel;
import net.minecraftforge.server.ServerLifecycleHooks;

public class ModNetworking {
    private static final String VER = "1";
    public static final SimpleChannel PACKET_CHANNEL = NetworkRegistry
            .newSimpleChannel(CommonClass.customLocation("main"), () -> VER, VER::equals, VER::equals);
    private static int id = 0;

    public static void cardInteract(int slot) {
        sendToServer(new InteractCardPacket(slot));
    }

    public static void syncCosts(Costs costs) {
        sendToClients(new SyncCostsPacket(costs));
    }

    public static void syncCardCountRule(boolean show) {
        sendToClients(new SyncCardCountPacket(show));
    }

    public static void syncCardCount(Player player, int count) {
        if (player.level().getGameRules().getBoolean(CardGameRules.SHOW_PLAYER_CARD_COUNT)) {
            sendToClients(new SyncCardCountPacket(player.getUUID(), count));
        }
    }

    public static void syncCardCount(Player player) {
        ModNetworking.syncCardCount(player, ItemHelper.getPlayerCardCount(player));
    }

    public static void syncCardCountsAll() {
        Map<UUID, Integer> counts = new HashMap<>();
        MinecraftServer server = ServerLifecycleHooks.getCurrentServer();
        for (ServerPlayer p : server.getPlayerList().getPlayers()) {
            counts.put(p.getUUID(), ItemHelper.getPlayerCardCount(p));
        }
        syncCardCounts(counts, server.getGameRules().getBoolean(CardGameRules.SHOW_PLAYER_CARD_COUNT));
    }

    public static void syncCardCountsAll(ServerPlayer player) {
        Map<UUID, Integer> counts = new HashMap<>();
        MinecraftServer server = ServerLifecycleHooks.getCurrentServer();
        for (ServerPlayer p : server.getPlayerList().getPlayers()) {
            counts.put(p.getUUID(), ItemHelper.getPlayerCardCount(p));
        }
        syncCardCounts(counts, server.getGameRules().getBoolean(CardGameRules.SHOW_PLAYER_CARD_COUNT), player);
    }

    public static void syncCardCounts(Map<UUID, Integer> counts, boolean show) {
        sendToClients(new SyncCardCountPacket(counts, show));
    }

    public static void syncCardCounts(Map<UUID, Integer> counts, boolean show, ServerPlayer player) {
        sendToPlayer(new SyncCardCountPacket(counts, show), player);
    }

    public static void registerPackets() {
        PACKET_CHANNEL.registerMessage(id++, InteractCardPacket.class, InteractCardPacket::encode,
                InteractCardPacket::new, InteractCardPacket::handle);
        PACKET_CHANNEL.registerMessage(id++, SyncCardCountPacket.class, SyncCardCountPacket::encode,
                SyncCardCountPacket::new, SyncCardCountPacket::handle);
        PACKET_CHANNEL.registerMessage(id++, SyncCostsPacket.class, SyncCostsPacket::encode, SyncCostsPacket::decode,
                SyncCostsPacket::handle);
    }

    protected static <MSG> void sendToServer(MSG message) {
        PACKET_CHANNEL.sendToServer(message);
    }

    public static <MSG> void sendToPlayer(MSG message, ServerPlayer serverPlayer) {
        PACKET_CHANNEL.send(PacketDistributor.PLAYER.with(() -> serverPlayer), message);
    }

    public static <MSG> void sendToClients(MSG message) {
        PACKET_CHANNEL.send(PacketDistributor.ALL.noArg(), message);
    }
}
