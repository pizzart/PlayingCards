package com.ombremoon.playingcards.event;

import com.google.gson.JsonElement;
import com.ombremoon.playingcards.data.Costs;

import net.minecraft.resources.ResourceLocation;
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
    }
}
