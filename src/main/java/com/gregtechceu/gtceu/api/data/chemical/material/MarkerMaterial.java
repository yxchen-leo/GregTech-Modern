package com.gregtechceu.gtceu.api.data.chemical.material;

import net.minecraft.resources.ResourceLocation;

/** Stock addons use an unregistered material to represent an empty result. */
public final class MarkerMaterial extends Material {

    public MarkerMaterial(ResourceLocation id) {
        super(id);
    }

    @Override
    public void verifyMaterial() {}
}
