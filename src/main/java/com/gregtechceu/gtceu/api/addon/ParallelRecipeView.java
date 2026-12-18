package com.gregtechceu.gtceu.api.addon;

import com.gregtechceu.gtceu.api.recipe.GTRecipe;

import java.util.function.Consumer;

/** Read-only view for monitors that cannot infer active work from a single last recipe. */
public interface ParallelRecipeView {

    boolean hasActiveRecipes();

    long activeEnergyPerTick();

    void forEachActiveRecipe(Consumer<GTRecipe> action);
}
