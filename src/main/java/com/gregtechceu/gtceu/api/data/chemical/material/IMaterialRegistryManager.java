package com.gregtechceu.gtceu.api.data.chemical.material;

import org.jetbrains.annotations.Nullable;

import java.util.Collection;

/** The stock material queries used by Core and other 1.20.1 addons. */
public interface IMaterialRegistryManager {

    @Nullable
    Material getMaterial(String name);

    Collection<Material> getRegisteredMaterials();
}
