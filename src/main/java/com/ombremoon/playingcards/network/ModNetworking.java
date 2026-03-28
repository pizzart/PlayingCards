package com.ombremoon.playingcards.network;

import com.ombremoon.playingcards.main.CommonClass;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.PacketDistributor;
import net.minecraftforge.network.simple.SimpleChannel;

public class ModNetworking {
    private static final String VER = "1";
    public static final SimpleChannel PACKET_CHANNEL = NetworkRegistry
            .newSimpleChannel(CommonClass.customLocation("main"), () -> VER, VER::equals, VER::equals);
    private static int id = 0;

    public static void cardInteract(int slot) {
        sendToServer(new PacketInteractCard(slot));
    }

    public static void registerPackets() {
        PACKET_CHANNEL.registerMessage(id++, PacketInteractCard.class, PacketInteractCard::encode,
                PacketInteractCard::new, PacketInteractCard::handle);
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
