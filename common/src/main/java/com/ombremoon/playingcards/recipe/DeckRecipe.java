package com.ombremoon.playingcards.recipe;

import net.minecraft.core.NonNullList;
import net.minecraft.core.RegistryAccess;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.inventory.CraftingContainer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.CraftingBookCategory;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.ShapelessRecipe;

public class DeckRecipe extends ShapelessRecipe {

    private final CompoundTag resultNbt;

    public DeckRecipe(ResourceLocation id, String group, CraftingBookCategory category, ItemStack result,
            NonNullList<Ingredient> ingredients,
            CompoundTag resultNbt) {
        super(id, group, category, result, ingredients);
        this.resultNbt = resultNbt;
    }

    public CompoundTag getResultTag() {
        return resultNbt;
    }

    @Override
    public ItemStack assemble(CraftingContainer container, RegistryAccess registryAccess) {
        ItemStack stack = super.assemble(container, registryAccess);

        if (resultNbt != null) {
            stack.setTag(resultNbt.copy());
        }

        return stack;
    }
}
