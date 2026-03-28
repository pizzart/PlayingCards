package com.ombremoon.playingcards.network;

import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.network.FriendlyByteBuf;
import com.ombremoon.playingcards.item.ItemCardCovered;
import com.ombremoon.playingcards.util.CardHelper;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.inventory.Slot;
import net.minecraftforge.network.NetworkEvent;

import java.util.Random;
import java.util.function.Supplier;

public class PacketInteractCard {
    private final int slot;
    private static final Random random = new Random();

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

            if (player != null && player.inventoryMenu.getSlot(packet.slot) != null) {
                Slot slot = player.inventoryMenu.getSlot(packet.slot);
                if (player.getInventory().getItem(packet.slot).getItem() instanceof ItemCardCovered) {
                    Minecraft.getInstance().getSoundManager()
                            .play(new SimpleSoundInstance(SoundEvents.BOOK_PAGE_TURN, SoundSource.PLAYERS, 0.1f,
                                    random.nextFloat(0.9f, 1.1f),
                                    SoundInstance.createUnseededRandom(), player.getX(), player.getY(), player.getZ()));
                    CardHelper.flipCard(slot, player);
                }
            }
        });

        ctx.get().setPacketHandled(true);
    }
}
