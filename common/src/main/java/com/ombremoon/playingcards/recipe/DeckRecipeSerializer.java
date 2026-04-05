package com.ombremoon.playingcards.recipe;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonPrimitive;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.GsonHelper;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.ShapelessRecipe;

public class DeckRecipeSerializer implements RecipeSerializer<DeckRecipe> {

    @Override
    public DeckRecipe fromJson(ResourceLocation id, JsonObject json) {
        ShapelessRecipe vanilla = ShapelessRecipe.Serializer.SHAPELESS_RECIPE.fromJson(id, json);

        JsonObject result = GsonHelper.getAsJsonObject(json, "result");
        CompoundTag tag = new CompoundTag();
        JsonObject nbtJson = result.getAsJsonObject("nbt");

        if (nbtJson != null) {
            nbtJson.entrySet().forEach(entry -> {
                String key = entry.getKey();
                JsonElement value = entry.getValue();

                if (value.isJsonPrimitive()) {
                    JsonPrimitive prim = value.getAsJsonPrimitive();

                    if (prim.isNumber()) {
                        tag.putInt(key, prim.getAsInt());
                    } else if (prim.isBoolean()) {
                        tag.putBoolean(key, prim.getAsBoolean());
                    } else {
                        tag.putString(key, prim.getAsString());
                    }
                }
            });
        }

        return new DeckRecipe(
                vanilla.getId(),
                vanilla.getGroup(),
                vanilla.category(),
                vanilla.getResultItem(null),
                vanilla.getIngredients(),
                tag);
    }

    @Override
    public DeckRecipe fromNetwork(ResourceLocation id, FriendlyByteBuf buf) {
        ShapelessRecipe vanilla = ShapelessRecipe.Serializer.SHAPELESS_RECIPE.fromNetwork(id, buf);

        CompoundTag nbt = buf.readNbt();

        return new DeckRecipe(
                vanilla.getId(),
                vanilla.getGroup(),
                vanilla.category(),
                vanilla.getResultItem(null),
                vanilla.getIngredients(),
                nbt);
    }

    @Override
    public void toNetwork(FriendlyByteBuf buf, DeckRecipe recipe) {
        ShapelessRecipe.Serializer.SHAPELESS_RECIPE.toNetwork(buf, recipe);
        buf.writeNbt(recipe.getResultTag());
    }
}
