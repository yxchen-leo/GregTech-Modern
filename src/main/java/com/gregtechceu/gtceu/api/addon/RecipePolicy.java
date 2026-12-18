package com.gregtechceu.gtceu.api.addon;

import com.gregtechceu.gtceu.GTCEu;
import com.gregtechceu.gtceu.api.data.chemical.material.Material;
import com.gregtechceu.gtceu.api.recipe.GTRecipeBuilder;
import com.gregtechceu.gtceu.api.recipe.GTRecipeType;
import com.gregtechceu.gtceu.data.recipe.misc.WoodMachineRecipes;

import net.minecraft.resources.ResourceLocation;

import java.util.function.Consumer;

/** Controls native recipe generation and optional research or catalyst integration. */
public interface RecipePolicy {

    RecipePolicy INSTANCE = AddonFinder.policy(IGTAddon::recipePolicy, new RecipePolicy() {});

    /** Runs in the normal recipe reload. Invoke the supplied loader to keep native recipes. */
    default void loadRecipes(Runnable nativeRecipes) {
        nativeRecipes.run();
    }

    default ResourceLocation referenceSerializer() {
        return GTCEu.id("native_recipe");
    }

    default void registerWoodMaterials(Runnable nativeMaterials) {
        nativeMaterials.run();
    }

    default void removeWoodRecipes(Consumer<ResourceLocation> registry) {
        WoodMachineRecipes.hardWoodRecipes(registry);
    }

    default void registerCraftingComponents() {}

    default GTRecipeType alloyBlastType(Material material, GTRecipeType original) {
        return original;
    }

    default int alloyBlastDuration(Material material, int original) {
        return original;
    }

    default void addCatalyst(GTRecipeBuilder builder, Material material, long amount) {
        throw new UnsupportedOperationException("A catalyst recipe requires a catalyst provider");
    }

    default void onGeneratorRecipe(GTRecipeBuilder builder) {}
}
