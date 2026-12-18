package com.gregtechceu.gtceu.core.mixins.ldlib;

import com.lowdragmc.lowdraglib.gui.util.ClickData;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin(value = ClickData.class, remap = false)
public interface ClickDataFactory {

    @Invoker("<init>")
    static ClickData gtceu$click(int button, boolean shift, boolean ctrl, boolean remote) {
        throw new AssertionError();
    }
}
