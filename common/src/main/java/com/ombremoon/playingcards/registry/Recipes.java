package com.ombremoon.playingcards.registry;

import com.ombremoon.playingcards.main.PCReference;
import com.ombremoon.playingcards.recipe.DeckRecipe;
import com.ombremoon.playingcards.recipe.DeckRecipeSerializer;

import dev.architectury.registry.registries.DeferredRegister;
import dev.architectury.registry.registries.RegistrySupplier;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.item.crafting.RecipeSerializer;

public class Recipes {

    public static final DeferredRegister<RecipeSerializer<?>> RECIPE_SERIALIZERS = DeferredRegister.create(
            PCReference.MOD_ID,
            Registries.RECIPE_SERIALIZER);

    public static final RegistrySupplier<RecipeSerializer<DeckRecipe>> DECK_RECIPE = RECIPE_SERIALIZERS.register(
            "shapeless_nbt",
            DeckRecipeSerializer::new);
}
