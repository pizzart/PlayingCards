package com.ombremoon.playingcards.recipes;

import com.ombremoon.playingcards.registry.Items;
import com.ombremoon.playingcards.registry.Recipes;
import com.ombremoon.playingcards.util.ItemHelper;
import net.minecraft.core.RegistryAccess;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.inventory.CraftingContainer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.CraftingBookCategory;
import net.minecraft.world.item.crafting.CustomRecipe;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.level.Level;

public class CardDeckRecipe extends CustomRecipe {
    public CardDeckRecipe(ResourceLocation pId, CraftingBookCategory pCategory) {
        super(pId, pCategory);
    }

    @Override
    public boolean matches(CraftingContainer pContainer, Level pLevel) {

        boolean matches = true;

        for (int i = 0; i < pContainer.getContainerSize(); ++i) {

            ItemStack stackInSlot = pContainer.getItem(i);

            if (i != 4) {

                if (stackInSlot.getItem() != net.minecraft.world.item.Items.PAPER) {
                    matches = false;
                }
            }
        }

        ItemStack middleSlot = pContainer.getItem(4);

        if (middleSlot.getItem() != net.minecraft.world.item.Items.BLUE_DYE && middleSlot.getItem() != net.minecraft.world.item.Items.RED_DYE && middleSlot.getItem() != net.minecraft.world.item.Items.BLACK_DYE && middleSlot.getItem() != net.minecraft.world.item.Items.PINK_DYE) {
            matches = false;
        }

        return matches;
    }

    @Override
    public ItemStack assemble(CraftingContainer pContainer, RegistryAccess pRegistryAccess) {

        ItemStack result = new ItemStack(Items.CARD_DECK.get());
        CompoundTag nbt = ItemHelper.getNBT(result);

        ItemStack middleSlot = pContainer.getItem(4);

        if (middleSlot.getItem() == net.minecraft.world.item.Items.RED_DYE) {
            nbt.putByte("SkinID", (byte)1);
        }

        else if (middleSlot.getItem() == net.minecraft.world.item.Items.BLACK_DYE) {
            nbt.putByte("SkinID", (byte)2);
        }

        else if (middleSlot.getItem() == net.minecraft.world.item.Items.PINK_DYE) {
            nbt.putByte("SkinID", (byte)3);
        }

        return result;
    }

    @Override
    public boolean canCraftInDimensions(int pWidth, int pHeight) {
        return pWidth * pHeight >= 9;
    }

    @Override
    public RecipeSerializer<?> getSerializer() {
        return Recipes.DECK.get();
    }
}
