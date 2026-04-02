package com.ombremoon.playingcards.main;

import com.ombremoon.playingcards.registry.*;
import net.minecraft.resources.ResourceLocation;

public class CommonClass {

    public static void register() {
        Items.ITEMS.register();
        Items.BLOCKS.register();
        Items.TABS.register();
        MenuTypes.MENU_TYPES.register();
        EntityTypes.ENTITY_TYPES.register();
        BlockEntityTypes.BLOCK_ENTITY_TYPES.register();
    }

    public static ResourceLocation customLocation(String name) {
        return ResourceLocation.tryBuild(PCReference.MOD_ID, name);
    }
}
