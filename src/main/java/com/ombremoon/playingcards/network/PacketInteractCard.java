package com.ombremoon.playingcards.network;

import net.minecraft.network.FriendlyByteBuf;
import com.ombremoon.playingcards.item.ItemCardCovered;
import com.ombremoon.playingcards.util.CardHelper;

import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

public class PacketInteractCard {
    private final int slot;

    public PacketInteractCard(int slot) {
        this.slot = slot;
    }

    public PacketInteractCard(FriendlyByteBuf buf) {
        this.slot = buf.readInt();
    }

    public void encode(FriendlyByteBuf buf) {
        buf.writeInt(this.slot);
    }

    public static void handle(PacketInteractCard packet, Supplier<NetworkEvent.Context> ctx) {
        ctx.get().enqueueWork(() -> {
            ServerPlayer player = ctx.get().getSender();

            if (player != null && player.getInventory().getItem(packet.slot).getItem() instanceof ItemCardCovered) {
                CardHelper.flipCard(packet.slot, player);
            }
        });

        ctx.get().setPacketHandled(true);
    }
}
