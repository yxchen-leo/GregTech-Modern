package com.gregtechceu.gtceu.integration.emi;

import com.gregtechceu.gtceu.api.machine.MultiblockMachineDefinition;
import com.gregtechceu.gtceu.api.recipe.GTRecipeType;
import com.gregtechceu.gtceu.api.recipe.category.GTRecipeCategory;
import com.gregtechceu.gtceu.integration.emi.multipage.MultiblockInfoEmiRecipe;
import com.gregtechceu.gtceu.integration.emi.recipe.Ae2PatternTerminalHandler;

import net.minecraft.world.item.ItemStack;

import appeng.menu.me.items.PatternEncodingTermMenu;
import dev.emi.emi.api.EmiRegistry;
import dev.emi.emi.api.recipe.handler.EmiRecipeHandler;

/** Client-only callbacks for an addon owning a recipe category or the pattern encoding workflow. */
public interface EmiExtension {

    default void registerCategories(EmiRegistry registry) {}

    default boolean ownsCategory(GTRecipeType type) {
        return false;
    }

    default void registerHandlers(EmiRegistry registry) {}

    default void registerRecipes(EmiRegistry registry) {}

    default void registerDisplays(EmiRegistry registry, GTRecipeCategory category) {}

    default void registerWorkstations(EmiRegistry registry) {}

    default <T extends PatternEncodingTermMenu> EmiRecipeHandler<T> patternHandler() {
        return new Ae2PatternTerminalHandler<>();
    }

    default MultiblockInfoEmiRecipe structureRecipe(MultiblockMachineDefinition definition) {
        return new MultiblockInfoEmiRecipe(definition);
    }

    default ItemStack structureOutput(ItemStack controller) {
        return controller;
    }
}
