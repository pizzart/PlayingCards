package com.ombremoon.playingcards.event;

import com.google.gson.JsonElement;
import com.ombremoon.playingcards.data.Costs;
import com.ombremoon.playingcards.network.ModNetworking;

import dev.architectury.utils.GameInstance;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.packs.resources.SimpleJsonResourceReloadListener;
import net.minecraft.util.profiling.ProfilerFiller;

import java.util.Map;

public class CostsReloadHandler extends SimpleJsonResourceReloadListener {
    public CostsReloadHandler() {
        super(new com.google.gson.Gson(), "costs");
    }

    @Override
    protected void apply(Map<ResourceLocation, JsonElement> objects, ResourceManager resourceManager,
            ProfilerFiller profiler) {
        Costs.COSTS.clear();
        objects.forEach((id, json) -> Costs.COSTS.merge(Costs.load(json)));

        MinecraftServer server = GameInstance.getServer();
        if (server != null) {
            long seed = server.overworld().getSeed();
            Costs.COSTS.addMissingRandom(seed);
            ModNetworking.syncCosts(Costs.COSTS);
        }
    }
}
