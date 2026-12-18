package com.gregtechceu.gtceu.integration.fluxnetworks;

import com.gregtechceu.gtceu.api.capability.IEnergyContainer;
import com.gregtechceu.gtceu.api.capability.item.IElectricItem;
import com.gregtechceu.gtceu.utils.GTMath;

import net.minecraft.core.Direction;

import org.jetbrains.annotations.Nullable;

/** The installed Flux Networks connector measures its request and result in FE at a 4:1 ratio. */
public final class FluxEnergyTransfer {

    private FluxEnergyTransfer() {}

    public static long send(long fe, @Nullable IEnergyContainer energy, Direction side, boolean simulate, Object sender) {
        if (energy == null || !energy.inputsEnergy(side)) return 0;
        long available = Math.min(fe / 4, energy.getEnergyCanBeInserted());
        long voltage = Math.min(energy.getInputVoltage(), available);
        if (voltage <= 0) return 0;
        long amps = Math.min(energy.getInputAmperage(), available / voltage);
        if (amps <= 0) return 0;
        long offered = amps * voltage;
        return 4 * (simulate ? offered : energy.acceptEnergyFromNetwork(sender, side, voltage, offered));
    }

    public static long receive(long fe, @Nullable IEnergyContainer energy, Direction side, boolean simulate) {
        if (energy == null || !energy.outputsEnergy(side)) return 0;
        long available = Math.min(fe / 4, energy.getEnergyStored());
        long requested = Math.min(available, GTMath.saturatedMul(energy.getOutputVoltage(), energy.getOutputAmperage()));
        if (requested <= 0) return 0;
        return 4 * (simulate ? requested : energy.removeEnergy(requested));
    }

    public static long send(long fe, @Nullable IElectricItem item, boolean simulate) {
        return fe < 4 || item == null ? 0 : 4 * item.charge(fe / 4, item.getTier(), false, simulate);
    }

    public static long receive(long fe, @Nullable IElectricItem item, boolean simulate) {
        return fe < 4 || item == null ? 0 : 4 * item.discharge(fe / 4, item.getTier(), false, true, simulate);
    }
}
