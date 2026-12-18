package com.gregtechceu.gtceu.core.mixins.fluxnetworks;

import com.gregtechceu.gtceu.api.blockentity.GTBlockEntity;
import com.gregtechceu.gtceu.api.capability.GTCapabilityHelper;
import com.gregtechceu.gtceu.api.capability.IEnergyContainer;
import com.gregtechceu.gtceu.api.capability.item.IElectricItem;
import com.gregtechceu.gtceu.integration.fluxnetworks.FluxEnergyTransfer;

import net.minecraft.core.Direction;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;

import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Overwrite;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Unique;

/** Flux Networks 7.2.1.15 expresses transfers in FE. This fork's network containers accept and return EU. */
@Pseudo
@Mixin(targets = "sonar.fluxnetworks.common.integration.energy.GTCEUEnergyConnector", remap = false)
public abstract class GTCEUEnergyConnectorMixin {

    @Unique
    private static @Nullable IEnergyContainer gtceu$blockEnergy(BlockEntity block, Direction side) {
        // Flux has its own Forge Energy connector; only report native GT endpoints here.
        return block instanceof GTBlockEntity && !block.isRemoved() ? GTCapabilityHelper.getEnergyContainer(block, side) : null;
    }

    @Unique
    private static @Nullable IElectricItem gtceu$itemEnergy(ItemStack stack) {
        return stack.isEmpty() ? null : GTCapabilityHelper.getElectricItem(stack);
    }

    /**
     * @author cyx
     * @reason Identify native GT endpoints without claiming Forge Energy capabilities.
     */
    @Overwrite
    public boolean hasCapability(BlockEntity block, Direction side) {
        return gtceu$blockEnergy(block, side) != null;
    }

    /**
     * @author cyx
     * @reason Check the actual GT input side before accepting energy.
     */
    @Overwrite
    public boolean canSendTo(BlockEntity block, Direction side) {
        var energy = gtceu$blockEnergy(block, side);
        return energy != null && energy.inputsEnergy(side);
    }

    /**
     * @author cyx
     * @reason Check the actual GT output side before extracting energy.
     */
    @Overwrite
    public boolean canReceiveFrom(BlockEntity block, Direction side) {
        var energy = gtceu$blockEnergy(block, side);
        return energy != null && energy.outputsEnergy(side);
    }

    /**
     * @author cyx
     * @reason Convert FE to EU and report the amount the machine accepted in FE.
     */
    @Overwrite
    public long sendTo(long fe, BlockEntity block, Direction side, boolean simulate) {
        return FluxEnergyTransfer.send(fe, gtceu$blockEnergy(block, side), side, simulate, this);
    }

    /**
     * @author cyx
     * @reason Simulate or extract from the sided container in whole EU.
     */
    @Overwrite
    public long receiveFrom(long fe, BlockEntity block, Direction side, boolean simulate) {
        return FluxEnergyTransfer.receive(fe, gtceu$blockEnergy(block, side), side, simulate);
    }

    /**
     * @author cyx
     * @reason Resolve the GT electric capability directly on the item.
     */
    @Overwrite
    public boolean hasCapability(ItemStack stack) {
        return gtceu$itemEnergy(stack) != null;
    }

    /**
     * @author cyx
     * @reason Allow charging only for chargeable electric items.
     */
    @Overwrite
    public boolean canSendTo(ItemStack stack) {
        var item = gtceu$itemEnergy(stack);
        return item != null && item.chargeable();
    }

    /**
     * @author cyx
     * @reason Respect restrictions on discharging into an external network.
     */
    @Overwrite
    public boolean canReceiveFrom(ItemStack stack) {
        var item = gtceu$itemEnergy(stack);
        return item != null && item.canProvideChargeExternally();
    }

    /**
     * @author cyx
     * @reason Honor the charge limit and convert the accepted EU back to FE.
     */
    @Overwrite
    public long sendTo(long fe, ItemStack stack, boolean simulate) {
        return FluxEnergyTransfer.send(fe, gtceu$itemEnergy(stack), simulate);
    }

    /**
     * @author cyx
     * @reason Report the energy actually discharged in FE, including simulation.
     */
    @Overwrite
    public long receiveFrom(long fe, ItemStack stack, boolean simulate) {
        return FluxEnergyTransfer.receive(fe, gtceu$itemEnergy(stack), simulate);
    }
}
