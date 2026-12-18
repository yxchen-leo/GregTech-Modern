package com.gregtechceu.gtceu.api.addon;

import com.gregtechceu.gtceu.api.data.chemical.Element;
import com.gregtechceu.gtceu.api.data.chemical.material.Material;
import com.gregtechceu.gtceu.api.data.tag.TagPrefix;
import com.gregtechceu.gtceu.api.item.component.ICustomRenderer;
import com.gregtechceu.gtceu.data.loot.MaterialLoot;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.storage.loot.LootTable;

import com.google.common.collect.ImmutableTable;
import com.gto.registrate.util.entry.BlockEntry;
import com.gto.registrate.util.entry.ItemEntry;
import org.jetbrains.annotations.Nullable;

import java.util.Map;

/** Provides defaults for element creation, material forms, display and generated loot tables. */
public interface MaterialPolicy {

    MaterialPolicy INSTANCE = AddonFinder.policy(IGTAddon::materialPolicy, new MaterialPolicy() {});

    default Element createElement(long protons, long neutrons, long halfLife, String name, String symbol) {
        return new Element(protons, neutrons, halfLife, name, symbol);
    }

    default void generateOres(ImmutableTable.Builder<TagPrefix, Material, BlockEntry<? extends Block>> entries,
                              Runnable nativeGeneration) {
        nativeGeneration.run();
    }

    default void generateItems(ImmutableTable.Builder<TagPrefix, Material, ItemEntry<? extends Item>> entries,
                               Runnable nativeGeneration) {
        nativeGeneration.run();
    }

    default @Nullable ICustomRenderer renderer(TagPrefix prefix, Material material) {
        return null;
    }

    default boolean glow(Material material) {
        return false;
    }

    default Material oreDust(Material material) {
        return material;
    }

    default void generateLoot(Map<ResourceLocation, LootTable> tables) {
        MaterialLoot.generateGTDynamicLoot(tables);
    }
}
