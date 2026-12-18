package com.gregtechceu.gtceu.core.mixins;

import com.gregtechceu.gtceu.data.pack.NativeRecipeData;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.GsonHelper;
import net.minecraft.world.item.crafting.ShapedRecipe;

import com.google.gson.JsonObject;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/** GT's in-memory builder treats leading and trailing blank slots as part of the grid. */
@Mixin(ShapedRecipe.Serializer.class)
public abstract class ShapedRecipeSerializerMixin {

    @Redirect(method = "fromJson(Lnet/minecraft/resources/ResourceLocation;Lcom/google/gson/JsonObject;)Lnet/minecraft/world/item/crafting/ShapedRecipe;",
              at = @At(value = "INVOKE", target = "Lnet/minecraft/world/item/crafting/ShapedRecipe;shrink([Ljava/lang/String;)[Ljava/lang/String;"))
    private String[] gtceu$readPatternBounds(String[] rows, ResourceLocation id, JsonObject json) {
        return GsonHelper.getAsBoolean(json, NativeRecipeData.KEEP_BOUNDS, false) ? rows : ShapedRecipeAccessor.callShrink(rows);
    }
}
