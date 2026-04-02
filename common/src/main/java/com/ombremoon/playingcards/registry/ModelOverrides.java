package com.ombremoon.playingcards.registry;

import com.ombremoon.playingcards.util.ItemHelper;
import net.minecraft.client.renderer.item.ItemProperties;
import net.minecraft.resources.ResourceLocation;

public class ModelOverrides {
    public static void init() {
        ItemProperties.register(Items.CARD.get(), ResourceLocation.tryParse("value"),
                (stack, world, player, seed) -> stack.getDamageValue());
        ItemProperties.register(Items.CARD_COVERED.get(), ResourceLocation.tryParse("skin"),
                (stack, world, player, seed) -> ItemHelper.getNBT(stack).getByte("SkinID"));
        ItemProperties.register(Items.CARD_DECK.get(), ResourceLocation.tryParse("skin"),
                (stack, world, player, seed) -> ItemHelper.getNBT(stack).getByte("SkinID"));
    }
}
