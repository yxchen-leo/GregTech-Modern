package com.gregtechceu.gtceu.api.addon;

import com.gregtechceu.gtceu.api.recipe.RecipeCondition;

/** Runtime checks associated with a machine's location. The provider owns its cached state. */
public interface MachineEnvironment {

    void attachEnvironment();

    void detachEnvironment();

    RecipeCondition[] getAdditionalRecipeConditions();
}
