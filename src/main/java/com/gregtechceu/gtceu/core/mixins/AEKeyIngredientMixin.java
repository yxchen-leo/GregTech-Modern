package com.gregtechceu.gtceu.core.mixins;

import com.gregtechceu.gtceu.api.recipe.content.KeyIngredient;

import appeng.api.stacks.AEFluidKey;
import appeng.api.stacks.AEItemKey;
import appeng.api.stacks.AEKey;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;

@Mixin(value = { AEItemKey.class, AEFluidKey.class }, remap = false)
public abstract class AEKeyIngredientMixin implements KeyIngredient {

    @Shadow(remap = false)
    public abstract boolean hasTag();

    @Override
    public byte kind() {
        return hasTag() ? EXACT : BASE;
    }

    @Override
    public AEKey key() {
        return (AEKey) (Object) this;
    }

    @Override
    public int uid() {
        return key().getUid();
    }

    @Override
    public boolean test(AEKey k) {
        return hasTag() ? (Object) k == this : k.getUid() == uid();
    }
}
