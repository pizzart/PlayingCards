package com.ombremoon.playingcards.main;

import com.google.gson.JsonElement;
import com.mojang.serialization.JsonOps;
import com.ombremoon.playingcards.network.ModNetworking;
import com.ombremoon.playingcards.network.SyncCostsPacket;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.packs.resources.SimpleJsonResourceReloadListener;
import net.minecraft.util.profiling.ProfilerFiller;
import net.minecraftforge.fml.util.thread.SidedThreadGroups;
import net.minecraftforge.server.ServerLifecycleHooks;

import java.util.HashMap;
import java.util.Map;

public class CostsReloadListener extends SimpleJsonResourceReloadListener {
    public CostsReloadListener() {
        super(new com.google.gson.Gson(), "costs");
    }

    @Override
    protected void apply(Map<ResourceLocation, JsonElement> objects, ResourceManager resourceManager, ProfilerFiller profiler) {
        Costs.COSTS.clear();
        objects.forEach((id, json) -> Costs.COSTS.merge(Costs.load(json)));

//        MinecraftServer server = ServerLifecycleHooks.getCurrentServer();

//        if (server != null) {
//            System.out.println("adding random");
//            Costs.COSTS.addMissingRandom(server.getWorldData().worldGenOptions().seed());
//            ModNetworking.sendToClients(new SyncCostsPacket(Costs.COSTS));
//        }
    }
}