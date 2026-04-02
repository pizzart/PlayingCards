package com.ombremoon.playingcards.registry;

import com.ombremoon.playingcards.util.ItemHelper;

import dev.architectury.registry.item.ItemPropertiesRegistry;
import net.minecraft.resources.ResourceLocation;

public class ModelOverrides {
    public static void init() {
        ItemPropertiesRegistry.register(Items.CARD.get(), ResourceLocation.tryParse("value"),
                (stack, world, player, seed) -> stack.getDamageValue());
        ItemPropertiesRegistry.register(Items.CARD_COVERED.get(), ResourceLocation.tryParse("skin"),
                (stack, world, player, seed) -> ItemHelper.getNBT(stack).getByte("SkinID"));
        ItemPropertiesRegistry.register(Items.CARD_DECK.get(), ResourceLocation.tryParse("skin"),
                (stack, world, player, seed) -> ItemHelper.getNBT(stack).getByte("SkinID"));
    }
}
