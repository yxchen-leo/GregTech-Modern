package com.gregtechceu.gtceu.api.addon;

import com.gregtechceu.gtceu.api.recipe.GTRecipeType;

import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;

import org.jetbrains.annotations.Nullable;

import java.util.List;

/** Supplies optional item presentation and tooltip hooks. Keep implementations safe to load on a server. */
public interface ItemDisplay {

    ItemDisplay INSTANCE = AddonFinder.policy(IGTAddon::itemDisplay, new ItemDisplay() {});

    default @Nullable Component dataName(ItemStack stack) {
        return null;
    }

    default void appendDataTooltips(ItemStack stack, List<Component> tooltips) {}

    default Component dataTypeTitle(GTRecipeType type) {
        return Component.translatable("behavior.data_item.assemblyline.title");
    }

    default Component coatedRotorName(Component coating, Component rotorName) {
        return Component.translatable("gtceu.turbine_rotor.coated", coating).append(rotorName);
    }
}
