package com.ombremoon.playingcards.registry;

import com.ombremoon.playingcards.main.CommonClass;
import com.ombremoon.playingcards.util.ItemHelper;

import dev.architectury.registry.item.ItemPropertiesRegistry;

public class ModelOverrides {
    public static void register() {
        ItemPropertiesRegistry.register(Items.CARD.get(), CommonClass.customLocation("value"),
                (stack, world, player, seed) -> stack.getDamageValue() / 100f);
        ItemPropertiesRegistry.register(Items.CARD_COVERED.get(), CommonClass.customLocation("skin"),
                (stack, world, player, seed) -> ItemHelper.getNBT(stack).getByte("SkinID") / 100f);
        ItemPropertiesRegistry.register(Items.CARD_DECK.get(), CommonClass.customLocation("skin"),
                (stack, world, player, seed) -> ItemHelper.getNBT(stack).getByte("SkinID") / 100f);
    }
}
