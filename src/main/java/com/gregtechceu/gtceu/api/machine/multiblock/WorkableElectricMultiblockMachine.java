package com.gregtechceu.gtceu.api.machine.multiblock;

import com.gregtechceu.gtceu.api.blockentity.MetaMachineBlockEntity;
import com.gregtechceu.gtceu.api.capability.GTCapability;
import com.gregtechceu.gtceu.api.capability.IOpticalComputationProvider;
import com.gregtechceu.gtceu.api.capability.IParallelHatch;
import com.gregtechceu.gtceu.api.gui.fancy.*;
import com.gregtechceu.gtceu.api.machine.fancyconfigurator.OverclockCountConfigurator;
import com.gregtechceu.gtceu.api.machine.feature.*;
import com.gregtechceu.gtceu.api.machine.feature.multiblock.IMultiblockFancyUIMachine;
import com.gregtechceu.gtceu.api.misc.ComputationProviderList;
import com.gregtechceu.gtceu.api.misc.EnergyContainerList;
import com.gregtechceu.gtceu.api.recipe.handler.IO;
import com.gregtechceu.gtceu.api.recipe.modifier.RecipeModifier;
import com.gregtechceu.gtceu.api.tooltip.ElectricText;
import com.gregtechceu.gtceu.uipro.UIElement;
import com.gregtechceu.gtceu.uipro.elements.NumberField;
import com.gregtechceu.gtceu.uipro.elements.ProgressBar;
import com.gregtechceu.gtceu.uipro.styletemplate.MachineEra;
import com.gregtechceu.gtceu.uipro.styletemplate.UITheme;
import com.gregtechceu.gtceu.uiwidgets.icon.WidgetIcons;
import com.gregtechceu.gtceu.uiwidgets.machine.EnergyBufferView;
import com.gregtechceu.gtceu.uiwidgets.multiblock.MultiblockPage;
import com.gregtechceu.gtceu.uiwidgets.number.NumberSettingPage;
import com.gregtechceu.gtceu.utils.FormattingUtil;
import com.gregtechceu.gtceu.utils.GTUtil;

import com.lowdragmc.lowdraglib.gui.texture.IGuiTexture;
import com.lowdragmc.lowdraglib.gui.widget.Widget;

import net.minecraft.MethodsReturnNonnullByDefault;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import net.minecraftforge.common.ForgeConfigSpec;

import com.gto.datasynclib.annotations.SaveToDisk;
import lombok.Getter;
import org.jetbrains.annotations.NotNull;

import java.util.*;

import javax.annotation.ParametersAreNonnullByDefault;

@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
public class WorkableElectricMultiblockMachine extends WorkableMultiblockMachine implements IMultiblockFancyUIMachine, IOverclockMachine, IComputationContainerMachine, IBufferedEnergyMachine {

    private static final int DEFAULT_DURATION = 20;
    private static final ForgeConfigSpec.IntValue DEFAULT_MINIMUM;
    public static final ForgeConfigSpec MINIMUM_DURATION_CONFIG;

    static {
        var builder = new ForgeConfigSpec.Builder();
        DEFAULT_MINIMUM = builder.comment("Default minimum duration in ticks for newly placed electric multiblocks. Perfect-overclock machines and generators start at one tick.")
                .defineInRange("machines.defaultMinOverclockDuration", DEFAULT_DURATION, 1, 200);
        MINIMUM_DURATION_CONFIG = builder.build();
    }

    private int minimumDuration;

    @Getter
    @SaveToDisk(defaultValue = "0")
    protected long energyBuffer;
    @Getter
    protected long energyBufferCapacity;

    /** 超频次数限制，0 表示禁止超频。 */
    @Getter
    @SaveToDisk(defaultValue = "30")
    protected int overclockCountLimit = IOverclockMachine.MAX_OVERCLOCK_COUNT;

    // runtime
    @Getter
    @NotNull
    protected EnergyContainerList energyContainer = EnergyContainerList.EMPTY;
    @NotNull
    protected ComputationProviderList computationProviderList = ComputationProviderList.EMPTY;
    @Getter
    protected int tier;

    public WorkableElectricMultiblockMachine(MetaMachineBlockEntity holder, Object... args) {
        super(holder, args);
        var modifier = getDefinition().getRecipeModifier();
        if (isGenerator() || modifier != null && modifier.has(RecipeModifier.PERFECT_OVERCLOCKING)) {
            minimumDuration = 1;
        } else {
            minimumDuration = MINIMUM_DURATION_CONFIG.isLoaded() ? DEFAULT_MINIMUM.get() : DEFAULT_DURATION;
        }
    }

    @Override
    public int getOverclockLimit() {
        return minimumDuration;
    }

    public void setMinimumDuration(int ticks) {
        setOverclockLimit(ticks);
    }

    public void setOverclockLimit(int ticks) {
        minimumDuration = Mth.clamp(ticks, 1, 200);
        onChanged();
    }

    @Override
    public void saveCustomPersistedData(CompoundTag tag, boolean forDrop) {
        super.saveCustomPersistedData(tag, forDrop);

        if (!isGenerator()) tag.putInt("ocLimit", minimumDuration);
    }

    @Override
    public void loadCustomPersistedData(CompoundTag tag) {
        super.loadCustomPersistedData(tag);

        if (!isGenerator() && tag.contains("ocLimit", Tag.TAG_INT)) minimumDuration = Mth.clamp(tag.getInt("ocLimit"), 1, 200);
    }

    @Override
    public boolean useEnergy(long eu, boolean simulate) {
        if (eu < 0) return generateEnergy(-eu, simulate);
        if (simulate) return (energyBuffer + energyContainer.getEnergyStored()) >= eu;
        if (energyBuffer < eu) {
            energyBuffer -= energyContainer.changeEnergy(-energyBufferCapacity);
            if (energyBuffer < eu) return false;
        }
        energyBuffer -= eu;
        return true;
    }

    //////////////////////////////////////
    // *** Multiblock Lifecycle ***//
    //////////////////////////////////////
    @Override
    public void onStructureInvalid() {
        super.onStructureInvalid();
        this.energyContainer = EnergyContainerList.EMPTY;
        this.computationProviderList = ComputationProviderList.EMPTY;
        this.tier = 0;
        energyBufferCapacity = 0;
    }

    @Override
    public void onStructureFormed() {
        super.onStructureFormed();
        var containers = getCapabilitiesFlat(IO.IN, GTCapability.ENERGY_CONTAINER);
        if (containers.length == 0) containers = getCapabilitiesFlat(IO.OUT, GTCapability.ENERGY_CONTAINER);
        var providers = getCapabilitiesFlat(IO.IN, GTCapability.COMPUTATION_PROVIDER);
        if (containers.length > 0) energyContainer = new EnergyContainerList(containers);
        if (providers.length > 0) computationProviderList = new ComputationProviderList(providers);
        this.tier = GTUtil.getFloorTierByVoltage(getMaxVoltage());
        energyBufferCapacity = IBufferedEnergyMachine.bufferCapacity(getOverclockVoltage());
    }

    //////////////////////////////////////
    // ********** GUI ***********//
    //////////////////////////////////////
    @Override
    public void addDisplayText(List<Component> textList) {
        long numParallels;
        long batchParallels;
        boolean exact = false;
        if (recipeLogic.isActive() && recipeLogic.getLastRecipe() != null) {
            numParallels = (int) recipeLogic.getLastRecipe().parallels;
            batchParallels = recipeLogic.getLastRecipe().batchParallels;
            exact = true;
        } else {
            numParallels = Optional.ofNullable(getParallelHatch()).map(IParallelHatch::getCurrentParallel).orElse(0L);
            batchParallels = 0;
        }
        MultiblockDisplayText.builder(textList, isFormed()).setWorkingStatus(recipeLogic.isWorkingEnabled(), recipeLogic.isActive()).addEnergyUsageLine(energyContainer).addEnergyTierLine(tier).addMachineModeLine(getRecipeType(), getAvailableRecipeTypes().length > 1).addParallelsLine(numParallels, exact).addBatchModeLine(isBatchEnabled(), batchParallels).addReasonLines(recipeLogic).addProgressLine(recipeLogic.getProgress(), recipeLogic.getMaxProgress(), recipeLogic.getProgressPercent()).addOutputLines(recipeLogic.getLastRecipe());
        getDefinition().getAdditionalDisplay().accept(this, textList);
        IMultiblockFancyUIMachine.super.addDisplayText(textList);
    }

    public static final Component LANG_MAX_POWER = Component.translatable("gtceu.gui.multiblock.max_power");
    public static final Component LANG_ENERGY_USAGE = Component.translatable("gtceu.gui.multiblock.energy_usage");
    public static final Component LANG_ENERGY_OUTPUT = Component.translatable("gtceu.gui.multiblock.energy_output");
    public static final Component LANG_ENERGY = Component.translatable("gtceu.gui.multiblock.energy");

    @Override
    public UIElement createUIWidget() {
        var page = MultiblockPage.of(this).setScreen(MachineEra.CLASSIC.getScreen());
        addPageContent(page);
        return page.build();
    }

    protected void addPageContent(MultiblockPage page) {
        page.addLine(LANG_MAX_POWER, MultiblockPage.cached(this::getMaxVoltage,
                ElectricText::voltage));
        boolean generator = isGenerator();
        page.addLine(generator ? LANG_ENERGY_OUTPUT : LANG_ENERGY_USAGE, MultiblockPage.cached(() -> getScreenEnergyRate(generator),
                ElectricText::power));
        if (hasParallelReadout()) page.addLine(MultiblockPage.PARALLEL, MultiblockPage.cached(() -> {
            var recipe = recipeLogic.isIdle() ? null : recipeLogic.getLastRecipe();
            return recipe == null ? 0 : recipe.parallels;
        }, parallels -> Component.literal(FormattingUtil.formatNumbers(parallels))));
        page.addBar(LANG_ENERGY, UITheme::barEnergy, () -> new ProgressBar.Progress(energyContainer.getEnergyStored(), Math.max(1, energyContainer.getEnergyCapacity()), 0)).percent()
                .bindDetail(MultiblockPage.cached(energyContainer::getEnergyStored, ElectricText::energyExact));
        if (!generator) EnergyBufferView.addTo(page, this);
        addScreenReadouts(page);
        page.addText(this::addScreenText, this::handleDisplayClick);
        addControls(page.getControls());
    }

    protected boolean hasParallelReadout() {
        return true;
    }

    protected long getScreenEnergyRate(boolean generator) {
        var recipe = recipeLogic.isWorking() ? recipeLogic.getLastRecipe() : null;
        return recipe == null ? 0 : generator ? recipe.getOutputEUt() : recipe.getInputEUt();
    }

    protected void addScreenText(List<Component> textList) {}

    @Override
    public void attachConfigurators(ConfiguratorPanel configuratorPanel) {
        attachRecipeConfigurators(configuratorPanel);
        attachPowerConfigurator(configuratorPanel);
        attachCoverConfigurators(configuratorPanel);
        if (hasOverclockConfig()) {
            if (!isGenerator()) {
                configuratorPanel.attachConfigurators(new IFancyConfigurator() {

                    @Override
                    public Component getTitle() {
                        return Component.translatable("gtceu.gui.minimum_overclock_duration");
                    }

                    @Override
                    public IGuiTexture getIcon() {
                        return WidgetIcons.SETTINGS;
                    }

                    @Override
                    public Widget createConfigurator() {
                        return NumberSettingPage.compact(WorkableElectricMultiblockMachine.this::getOverclockLimit,
                                value -> setOverclockLimit((int) value), () -> 1, () -> 200, NumberField.DEFAULT_STEPS);
                    }
                });
            }
            configuratorPanel.attachConfigurators(new OverclockCountConfigurator(this));
        }
    }

    @Override
    public void setOverclockCountLimit(int count) {
        this.overclockCountLimit = Math.clamp(count, 0, IOverclockMachine.MAX_OVERCLOCK_COUNT);
    }

    //////////////////////////////////////
    // ******** OVERCLOCK *********//
    //////////////////////////////////////
    @Override
    public int getOverclockTier() {
        return getTier();
    }

    @Override
    public int getMaxOverclockTier() {
        return getTier();
    }

    @Override
    public int getMinOverclockTier() {
        return getTier();
    }

    @Override
    public void setOverclockTier(int tier) {}

    @Override
    public long getOverclockVoltage() {
        return energyContainer.getOverclockVoltage();
    }

    @Override
    public long getMaxVoltage() {
        return energyContainer.getMaxVoltage();
    }

    /**
     * Is this multiblock a generator?
     * Used for max voltage calculations.
     */
    public boolean isGenerator() {
        return getDefinition().isGenerator();
    }

    @Override
    public IOpticalComputationProvider getComputationProvider() {
        return computationProviderList;
    }

    public boolean isUpgradable() {
        return getDefinition().isUpgradable();
    }
}
