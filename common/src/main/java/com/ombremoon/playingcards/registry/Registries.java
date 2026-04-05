package com.ombremoon.playingcards.registry;

public class Registries {

    public static void register() {
        Items.BLOCKS.register();
        Items.ITEMS.register();
        Items.TABS.register();
        MenuTypes.MENU_TYPES.register();
        EntityTypes.ENTITY_TYPES.register();
        BlockEntityTypes.BLOCK_ENTITY_TYPES.register();
        Recipes.RECIPE_SERIALIZERS.register();
    }
}
