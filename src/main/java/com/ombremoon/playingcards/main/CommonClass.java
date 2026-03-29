package com.ombremoon.playingcards.main;

import com.ombremoon.playingcards.registry.*;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.eventbus.api.IEventBus;

public class CommonClass {

    public static void init(IEventBus modEventBus) {
        Items.init(modEventBus);
        MenuTypes.init(modEventBus);
        EntityTypes.init(modEventBus);
        BlockEntityTypes.init(modEventBus);
        // Recipes.init(modEventBus);
    }

    public static ResourceLocation customLocation(String name) {
        return ResourceLocation.fromNamespaceAndPath(PCReference.MOD_ID, name);
    }
}
