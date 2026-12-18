package com.gregtechceu.gtceu.api.addon;

import net.minecraftforge.fml.ModList;

import org.jetbrains.annotations.Nullable;
import org.objectweb.asm.Type;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;

/** Discovers GT entry points once and selects an unambiguous provider for each optional policy. */
public final class AddonFinder {

    private static final Map<Class<?>, IGTAddon> addons = new LinkedHashMap<>();
    private static boolean scanned;

    public static synchronized void add(IGTAddon addon) {
        addons.putIfAbsent(addon.getClass(), addon);
    }

    public static synchronized List<IGTAddon> getAddons() {
        if (!scanned) {
            scanned = true;
            var marker = Type.getType(GTAddon.class);
            for (var file : ModList.get().getAllScanData()) {
                for (var annotation : file.getAnnotations()) {
                    if (!marker.equals(annotation.annotationType())) continue;
                    String name = annotation.clazz().getClassName();
                    try {
                        var type = Class.forName(name, false, AddonFinder.class.getClassLoader()).asSubclass(IGTAddon.class);
                        if (!addons.containsKey(type)) add(type.getDeclaredConstructor().newInstance());
                    } catch (ReflectiveOperationException | LinkageError ex) {
                        throw new IllegalStateException("Could not initialize GT addon " + name, ex);
                    }
                }
            }
        }
        return List.copyOf(addons.values());
    }

    @Nullable
    public static IGTAddon getAddon(String modId) {
        return getAddons().stream().filter(addon -> modId.equals(addon.addonModId())).findFirst().orElse(null);
    }

    /**
     * Select one owner for a replacement policy. Ordinary additive hooks still run for every addon.
     * A conflict must fail at startup instead of silently depending on Forge scan order.
     */
    public static <T> T policy(Function<IGTAddon, T> lookup, T defaults) {
        T result = null;
        String owner = null;
        for (var addon : getAddons()) {
            T candidate = lookup.apply(addon);
            if (candidate == null) continue;
            if (result != null) {
                throw new IllegalStateException("Conflicting GT policies from " + owner + " and " + addon.addonModId());
            }
            result = candidate;
            owner = addon.addonModId();
        }
        return result == null ? defaults : result;
    }
}
