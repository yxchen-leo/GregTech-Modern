package com.gregtechceu.gtceu.data.pack;

import com.gregtechceu.gtceu.common.data.GTRecipes;
import com.gregtechceu.gtceu.common.recipe.ShapedEnergyTransferRecipe;
import com.gregtechceu.gtceu.common.recipe.ShapedFluidContainerRecipe;
import com.gregtechceu.gtceu.common.recipe.StrictShapedRecipe;
import com.gregtechceu.gtceu.core.mixins.ShapedRecipeAccessor;

import net.minecraft.core.RegistryAccess;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.*;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;

import java.nio.charset.StandardCharsets;

/** Publishes GT crafting and cooking recipes through the ordinary low-priority data pack. */
public final class NativeRecipeData {

    public static final String KEEP_BOUNDS = "gtceu:preserve_pattern_bounds";

    private NativeRecipeData() {}

    public static void publish() {
        var contents = new GTDynamicPackContents();
        GTRecipes.RECIPE_MAP.forEach((id, recipe) -> {
            contents.addToData(GTDynamicDataPack.getRecipeLocation(id), encode(recipe).toString().getBytes(StandardCharsets.UTF_8));
        });
        GTDynamicDataPack.setNativeRecipes(contents);
    }

    private static JsonObject encode(Recipe<?> recipe) {
        var json = new JsonObject();
        String group = recipe.getGroup();
        if (group != null && !group.isEmpty()) json.addProperty("group", group);
        Class<?> type = recipe.getClass();
        if (type == ShapedRecipe.class || type == StrictShapedRecipe.class ||
                type == ShapedEnergyTransferRecipe.class || type == ShapedFluidContainerRecipe.class) {
            var shaped = (ShapedRecipe) recipe;
            var key = new JsonObject();
            var pattern = new JsonArray();
            for (int y = 0; y < shaped.getHeight(); y++) {
                var row = new StringBuilder(shaped.getWidth());
                for (int x = 0; x < shaped.getWidth(); x++) {
                    int index = y * shaped.getWidth() + x;
                    var ingredient = shaped.getIngredients().get(index);
                    if (ingredient == Ingredient.EMPTY) {
                        row.append(' ');
                    } else {
                        char symbol = (char) ('A' + index);
                        row.append(symbol);
                        key.add(Character.toString(symbol), ingredient.toJson());
                    }
                }
                pattern.add(row.toString());
            }
            json.add("pattern", pattern);
            json.add("key", key);
            if (type == ShapedRecipe.class || type == ShapedFluidContainerRecipe.class) {
                String[] rows = new String[pattern.size()];
                for (int i = 0; i < rows.length; i++) rows[i] = pattern.get(i).getAsString();
                var trimmed = ShapedRecipeAccessor.callShrink(rows);
                if (trimmed.length != rows.length || trimmed[0].length() != shaped.getWidth()) json.addProperty(KEEP_BOUNDS, true);
            }
            json.addProperty("category", shaped.category().getSerializedName());
            json.addProperty("show_notification", shaped.showNotification());
            json.add("result", stack(((ShapedRecipeAccessor) shaped).getResult()));
            if (shaped instanceof ShapedEnergyTransferRecipe energy) {
                json.add("chargeIngredient", energy.getChargeIngredient().toJson());
                json.addProperty("overrideCharge", energy.isOverrideCharge());
                json.addProperty("transferMaxCharge", energy.isTransferMaxCharge());
            }
        } else if (type == ShapelessRecipe.class) {
            var shapeless = (ShapelessRecipe) recipe;
            var ingredients = new JsonArray();
            shapeless.getIngredients().forEach(ingredient -> ingredients.add(ingredient.toJson()));
            json.add("ingredients", ingredients);
            json.addProperty("category", shapeless.category().getSerializedName());
            json.add("result", stack(recipe.getResultItem(RegistryAccess.EMPTY)));
        } else if (type == BlastingRecipe.class || type == SmeltingRecipe.class ||
                type == SmokingRecipe.class || type == CampfireCookingRecipe.class) {
                    var cooking = (AbstractCookingRecipe) recipe;
                    json.addProperty("category", cooking.category().getSerializedName());
                    json.add("ingredient", cooking.getIngredients().get(0).toJson());
                    json.add("result", stack(cooking.getResultItem(RegistryAccess.EMPTY)));
                    json.addProperty("experience", cooking.getExperience());
                    json.addProperty("cookingtime", cooking.getCookingTime());
                } else {
                    // Addon-defined recipe implementations may not have a JSON writer.
                    json.addProperty("type", NativeRecipeReference.ID.toString());
                    return json;
                }
        json.addProperty("type", BuiltInRegistries.RECIPE_SERIALIZER.getKey(recipe.getSerializer()).toString());
        return json;
    }

    private static JsonObject stack(ItemStack stack) {
        var result = new JsonObject();
        result.addProperty("item", BuiltInRegistries.ITEM.getKey(stack.getItem()).toString());
        if (stack.getCount() != 1) result.addProperty("count", stack.getCount());
        var saved = stack.serializeNBT();
        var tag = saved.getCompound("tag");
        if (saved.contains("ForgeCaps")) tag.put("ForgeCaps", saved.getCompound("ForgeCaps"));
        if (!tag.isEmpty()) result.addProperty("nbt", tag.toString());
        return result;
    }
}
