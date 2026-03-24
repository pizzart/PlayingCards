package com.ombremoon.playingcards.event;

import com.ombremoon.playingcards.main.Costs;
import com.ombremoon.playingcards.network.ModNetworking;
import com.ombremoon.playingcards.network.SyncCostsPacket;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;

public class PlayerLoginEventHandler {
    @SubscribeEvent
    public void onPlayerLogin(PlayerEvent.PlayerLoggedInEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) return;

        ModNetworking.sendToPlayer(new SyncCostsPacket(Costs.COSTS), player);
    }
}
