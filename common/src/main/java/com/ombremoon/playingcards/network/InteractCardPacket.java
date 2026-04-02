package com.ombremoon.playingcards.network;

import net.minecraft.network.FriendlyByteBuf;

import java.util.function.Supplier;

import com.ombremoon.playingcards.item.ItemCardCovered;
import com.ombremoon.playingcards.util.CardHelper;

import dev.architectury.networking.NetworkManager.PacketContext;
import net.minecraft.server.level.ServerPlayer;

public class InteractCardPacket {
    private final int slot;

    public InteractCardPacket(int slot) {
        this.slot = slot;
    }

    public InteractCardPacket(FriendlyByteBuf buf) {
        this.slot = buf.readInt();
    }

    public void encode(FriendlyByteBuf buf) {
        buf.writeInt(this.slot);
    }

    public void apply(Supplier<PacketContext> ctx) {
        ctx.get().queue(() -> {
            ServerPlayer player = (ServerPlayer) ctx.get().getPlayer();

            if (player != null && player.getInventory().getItem(this.slot).getItem() instanceof ItemCardCovered) {
                CardHelper.flipCard(this.slot, player);
            }
        });
    }
}
