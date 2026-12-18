package com.gregtechceu.gtceu.api.addon;

import com.gregtechceu.gtceu.api.blockentity.MetaMachineBlockEntity;
import com.gregtechceu.gtceu.api.machine.MachineDefinition;
import com.gregtechceu.gtceu.api.machine.MetaMachine;
import com.gregtechceu.gtceu.api.machine.SimpleGeneratorMachine;
import com.gregtechceu.gtceu.api.machine.SimpleTieredMachine;
import com.gregtechceu.gtceu.api.recipe.modifier.RecipeModifier;
import com.gregtechceu.gtceu.api.registry.registrate.MachineBuilder;
import com.gregtechceu.gtceu.api.registry.registrate.MultiblockMachineBuilder;
import com.gregtechceu.gtceu.common.block.BoilerFireboxType;
import com.gregtechceu.gtceu.common.data.machines.GTMachineUtils;
import com.gregtechceu.gtceu.common.machine.electric.AirScrubberMachine;
import com.gregtechceu.gtceu.common.machine.multiblock.part.MufflerPartMachine;
import com.gregtechceu.gtceu.common.machine.multiblock.steam.LargeBoilerMachine;

import java.util.function.Consumer;

/** Constructs native machines and applies registration settings before their definitions are frozen. */
public interface MachineRegistration {

    MachineRegistration INSTANCE = AddonFinder.policy(IGTAddon::machineRegistration, new MachineRegistration() {});

    default MetaMachine scanner(MetaMachineBlockEntity holder, int tier) {
        return new SimpleTieredMachine(holder, tier, GTMachineUtils.defaultTankSizeFunction);
    }

    default MetaMachine scrubber(MetaMachineBlockEntity holder, int tier) {
        return new AirScrubberMachine(holder, tier);
    }

    default MachineBuilder<MachineDefinition> scrubberTips(int tier, MachineBuilder<MachineDefinition> builder) {
        return builder;
    }

    default MetaMachine muffler(MetaMachineBlockEntity holder, int tier) {
        return new MufflerPartMachine(holder, tier);
    }

    default LargeBoilerMachine boiler(MetaMachineBlockEntity holder, int maxTemperature, int heatSpeed) {
        return new LargeBoilerMachine(holder, maxTemperature, heatSpeed);
    }

    default boolean simpleFirebox(BoilerFireboxType firebox) {
        return false;
    }

    default RecipeModifier boilerModifier() {
        return LargeBoilerMachine::recipeModifier;
    }

    default RecipeModifier overclock() {
        return RecipeModifier.OVERCLOCKING;
    }

    default RecipeModifier generatorModifier() {
        return SimpleGeneratorMachine::recipeModifier;
    }

    /** Called only for definitions opting into a profile, before the builder is committed. */
    default void configureMultiblock(String name, MultiblockMachineBuilder builder,
                                     Consumer<MultiblockMachineBuilder> defaults) {
        defaults.accept(builder);
    }
}
