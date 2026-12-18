package com.gregtechceu.gtceu.api.addon;

import com.gregtechceu.gtceu.api.registry.registrate.GTRegistrate;

import net.minecraft.data.recipes.FinishedRecipe;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.eventbus.api.IEventBus;

import org.jetbrains.annotations.Nullable;

import java.util.function.Consumer;

/** Forge discovers implementations marked with {@link GTAddon}. Additive callbacks run for every addon. */
public interface IGTAddon {

    /**
     * @return this addon's GTRegistrate instance.
     */
    GTRegistrate getRegistrate();

    /**
     * this addon's Mod id.
     * 
     * @return the Mod ID this addon uses for content.
     */
    String addonModId();

    default void initializeAddon() {}

    default void addRecipes(Consumer<FinishedRecipe> recipes) {}

    default void removeRecipes(Consumer<ResourceLocation> recipes) {}

    /**
     * Call init on your custom TagPrefix class(es) here
     */
    default void registerTagPrefixes() {}

    /**
     * Call init on your custom Element class(es) here
     */
    default void registerElements() {}

    /**
     * Call init on your custom Material class(es) here
     */
    default void registerMaterials() {}

    /** All materials are now visible and their properties may still be changed. */
    default void modifyMaterialsAfterRegistration() {}

    /**
     * Call init on your custom Sound class(es) here
     */
    default void registerSounds() {}

    /**
     * Call init on your custom Cover class(es) here
     */
    default void registerCovers() {}

    default void registerMachiness() {}

    default void registerDimensionMarkers() {}

    /**
     * Call init on your custom Recipe Capabilities here
     */
    default void registerRecipeCapabilities() {}

    default void registerRecipeTypes() {}

    default void registerRecipeCategories() {}

    default void registerRecipeDataKey() {}

    default void registerTickTimeMonitor() {}

    /**
     * Call init on your custom IWorldGenLayer class(es) here
     */
    default void registerWorldgenLayers() {}

    /**
     * Call init on your custom VeinGenerator class(es) here
     */
    default void registerVeinGenerators() {}

    /**
     * Call init on your custom IndicatorGenerator class(es) here
     */
    default void registerIndicatorGenerators() {}

    /**
     * Does this addon require high-tier content to be enabled?
     * 
     * @return if this addon requires highTier.
     */
    default boolean requiresHighTier() {
        return false;
    }

    /** Return a shared {@link RecipePolicy} or {@code null} to keep the current provider. */
    default @Nullable RecipePolicy recipePolicy() {
        return null;
    }

    /** Bind listeners immediately after the GT registry and before material generation. */
    default void registerEventListeners(IEventBus bus) {}

    default void registerOreVeins() {}

    default void registerBedrockFluids() {}

    default void registerStorageSettings() {}

    default void registerNetworkPackets() {}

    /** Return a shared {@link MaterialPolicy} or {@code null} to keep the current provider. */
    default @Nullable MaterialPolicy materialPolicy() {
        return null;
    }

    /** Return a shared {@link MachinePolicy} or {@code null} to keep the current provider. */
    default @Nullable MachinePolicy machinePolicy() {
        return null;
    }

    /** Return a shared {@link MachineRegistration} or {@code null} to keep the current provider. */
    default @Nullable MachineRegistration machineRegistration() {
        return null;
    }

    /** Return a shared {@link ItemDisplay} or {@code null} to keep the current provider. */
    default @Nullable ItemDisplay itemDisplay() {
        return null;
    }
}
