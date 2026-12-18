package com.gregtechceu.gtceu.api.addon;

import com.gregtechceu.gtceu.api.data.chemical.material.Material;
import com.gregtechceu.gtceu.api.machine.MetaMachine;
import com.gregtechceu.gtceu.api.machine.SimpleTieredMachine;
import com.gregtechceu.gtceu.api.machine.multiblock.WorkableElectricMultiblockMachine;
import com.gregtechceu.gtceu.api.machine.multiblock.WorkableMultiblockMachine;
import com.gregtechceu.gtceu.api.machine.multiblockpro.ParamKey;
import com.gregtechceu.gtceu.api.machine.trait.CircuitHandler;
import com.gregtechceu.gtceu.api.machine.trait.NotifiableInventory;
import com.gregtechceu.gtceu.api.recipe.handler.RecipeHandlerUnit;
import com.gregtechceu.gtceu.common.data.GTMaterials;
import com.gregtechceu.gtceu.common.machine.multiblock.part.MaintenanceHatchPartMachine;

import net.minecraft.world.item.Item;
import net.minecraftforge.fluids.FluidStack;

import appeng.api.stacks.AEItemKey;

/** Machine behavior invoked during setup and live processing. Implementations are shared across machines. */
public interface MachinePolicy {

    MachinePolicy INSTANCE = AddonFinder.policy(IGTAddon::machinePolicy, new MachinePolicy() {});

    default int generatorAmperage(int tier) {
        return 1;
    }

    default boolean acceptsMuffler(WorkableElectricMultiblockMachine controller, int hatchTier) {
        return true;
    }

    default boolean isRainProtected(MetaMachine machine) {
        return false;
    }

    default void onRecipeTypeChanged(WorkableMultiblockMachine machine) {}

    default NotifiableInventory<AEItemKey> circuitInventory(SimpleTieredMachine machine) {
        return CircuitHandler.create(machine);
    }

    default void configureItemInput(SimpleTieredMachine machine, NotifiableInventory<AEItemKey> handler) {}

    default int minimumDataTier(Item carrier) {
        return 0;
    }

    default ParamKey distillationLayers() {
        return ParamKey.of("gtceu.multiblock.distillation_tower.layers", "gtceu.multiblock.distillation_tower.layers.desc");
    }

    default boolean tryRepair(MaintenanceHatchPartMachine hatch) {
        return false;
    }

    default void unloadMaintenance(MaintenanceHatchPartMachine hatch) {}

    default int fluidYield(MetaMachine drill, int amount) {
        return amount;
    }

    default void detachDrill(MetaMachine drill) {}

    default long arcMass(Material material) {
        return material.getMass();
    }

    default FluidStack arcOxygen(RecipeHandlerUnit input, int amount) {
        return GTMaterials.Oxygen.getFluid(amount);
    }
}
