package com.gregtechceu.gtceu.data.pack;

import com.gregtechceu.gtceu.api.addon.RecipePolicy;
import com.gregtechceu.gtceu.common.data.GTRecipes;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeSerializer;

import com.google.gson.JsonObject;
import com.google.gson.JsonSyntaxException;

/** A data-pack reference to an addon-provided native recipe with its own matching and network serializer. */
public final class NativeRecipeReference implements RecipeSerializer<Recipe<?>> {

    public static final ResourceLocation ID = RecipePolicy.INSTANCE.referenceSerializer();
    public static final NativeRecipeReference INSTANCE = new NativeRecipeReference();

    private NativeRecipeReference() {}

    @Override
    public Recipe<?> fromJson(ResourceLocation id, JsonObject json) {
        var recipe = GTRecipes.RECIPE_MAP.get(id);
        if (recipe == null) throw new JsonSyntaxException("Unknown native recipe " + id);
        if (!id.equals(recipe.getId())) throw new JsonSyntaxException("Native recipe key " + id + " differs from its network ID " + recipe.getId());
        return recipe;
    }

    @Override
    public Recipe<?> fromNetwork(ResourceLocation id, FriendlyByteBuf buffer) {
        var serializer = BuiltInRegistries.RECIPE_SERIALIZER.getOptional(buffer.readResourceLocation())
                .orElseThrow(() -> new IllegalArgumentException("Unknown serializer for native recipe " + id));
        if (serializer == this) throw new IllegalArgumentException("Recursive native recipe " + id);
        return serializer.fromNetwork(id, buffer);
    }

    @Override
    public void toNetwork(FriendlyByteBuf buffer, Recipe<?> recipe) {
        @SuppressWarnings("unchecked")
        var serializer = (RecipeSerializer<Recipe<?>>) recipe.getSerializer();
        if (serializer == this) throw new IllegalArgumentException("Recursive native recipe " + recipe.getId());
        buffer.writeResourceLocation(BuiltInRegistries.RECIPE_SERIALIZER.getKey(serializer));
        serializer.toNetwork(buffer, recipe);
    }
}
