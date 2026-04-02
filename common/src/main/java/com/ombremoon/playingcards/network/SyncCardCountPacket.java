package com.ombremoon.playingcards.network;

import net.minecraft.network.FriendlyByteBuf;
import com.ombremoon.playingcards.main.PlayingCards;

import dev.architectury.networking.NetworkManager.PacketContext;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import java.util.function.Supplier;

public class SyncCardCountPacket {
    private final boolean show;
    private final Map<UUID, Integer> cardCounts;

    public SyncCardCountPacket(boolean show) {
        this.show = show;
        this.cardCounts = new HashMap<>();
    }

    public SyncCardCountPacket(UUID playerUUID, int count) {
        this.show = true;
        this.cardCounts = new HashMap<>();
        this.cardCounts.put(playerUUID, count);
    }

    public SyncCardCountPacket(Map<UUID, Integer> counts, boolean show) {
        this.show = show;
        this.cardCounts = counts;
    }

    public SyncCardCountPacket(FriendlyByteBuf buf) {
        this.show = buf.readBoolean();
        this.cardCounts = buf.readMap(FriendlyByteBuf::readUUID, FriendlyByteBuf::readInt);
    }

    public void encode(FriendlyByteBuf buf) {
        buf.writeBoolean(this.show);
        buf.writeMap(this.cardCounts, (b, uuid) -> b.writeUUID(uuid), (b, i) -> b.writeInt(i));
    }

    public void apply(Supplier<PacketContext> ctx) {
        ctx.get().queue(() -> {
            PlayingCards.showCardCounts = this.show;
            PlayingCards.cardCounts.putAll(this.cardCounts);
        });
    }
}
