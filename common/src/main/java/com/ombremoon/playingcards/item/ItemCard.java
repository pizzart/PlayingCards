package com.ombremoon.playingcards.item;

import com.ombremoon.playingcards.util.CardHelper;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;

public class ItemCard extends ItemCardCovered {

    public ItemCard() {
        // covered = false;
    }

    @Override
    public Component getName(ItemStack stack) {
        return CardHelper.getCardNameColored(stack.getDamageValue());
    }
}
