package com.gregtechceu.gtceu.core.mixins;

import com.gregtechceu.gtceu.GTCEu;
import com.gregtechceu.gtceu.api.addon.MaterialPolicy;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.storage.loot.LootDataManager;
import net.minecraft.world.level.storage.loot.LootDataType;
import net.minecraft.world.level.storage.loot.LootTable;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.Map;

@Mixin(LootDataManager.class)
public abstract class LootDataManagerMixin {

    @SuppressWarnings("unchecked")
    @Inject(method = "apply", at = @At("HEAD"))
    private void gtceu$loadMaterialLoot(Map<LootDataType<?>, Map<ResourceLocation, ?>> elements, CallbackInfo ci) {
        if (!GTCEu.isDataGen()) MaterialPolicy.INSTANCE.generateLoot((Map<ResourceLocation, LootTable>) elements.get(LootDataType.TABLE));
    }
}
