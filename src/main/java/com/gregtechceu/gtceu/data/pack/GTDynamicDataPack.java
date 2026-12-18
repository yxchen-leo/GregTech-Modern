package com.gregtechceu.gtceu.data.pack;

import com.gregtechceu.gtceu.GTCEu;
import com.gregtechceu.gtceu.api.addon.AddonFinder;
import com.gregtechceu.gtceu.api.addon.IGTAddon;
import com.gregtechceu.gtceu.common.data.GTRecipes;
import com.gregtechceu.gtceu.utils.GTUtil;

import net.minecraft.SharedConstants;
import net.minecraft.data.recipes.FinishedRecipe;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.PackResources;
import net.minecraft.server.packs.PackType;
import net.minecraft.server.packs.metadata.MetadataSectionSerializer;
import net.minecraft.server.packs.metadata.pack.PackMetadataSection;
import net.minecraft.server.packs.resources.IoSupplier;

import com.google.common.collect.Sets;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.gto.fastcollection.fastutil.OpenCacheHashSet;
import it.unimi.dsi.fastutil.objects.ObjectSet;
import org.jetbrains.annotations.ApiStatus;
import org.jetbrains.annotations.Nullable;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Collection;
import java.util.Collections;
import java.util.Set;
import java.util.function.Consumer;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

import javax.annotation.ParametersAreNonnullByDefault;

@ParametersAreNonnullByDefault
public class GTDynamicDataPack implements PackResources {

    public static final Consumer<FinishedRecipe> CONSUMER = GTDynamicDataPack::addRecipe;

    protected static final ObjectSet<String> SERVER_DOMAINS = new OpenCacheHashSet<>();
    protected static final GTDynamicPackContents CONTENTS = new GTDynamicPackContents();
    private static volatile GTDynamicPackContents nativeRecipes = new GTDynamicPackContents();
    private static final Pattern PATTERN = Pattern.compile("\\W");

    private final String name;

    static {
        SERVER_DOMAINS.addAll(Sets.newHashSet(GTCEu.MOD_ID, "minecraft", "forge"));
    }

    public GTDynamicDataPack(String name) {
        this(name, AddonFinder.getAddons().stream().map(IGTAddon::addonModId).collect(Collectors.toSet()));
    }

    public GTDynamicDataPack(String name, Collection<String> domains) {
        this.name = name;
        SERVER_DOMAINS.addAll(domains);
    }

    public static void clearServer() {
        CONTENTS.clearData();
    }

    static void setNativeRecipes(GTDynamicPackContents contents) {
        nativeRecipes = contents;
    }

    private static boolean nativeRecipeFiltered(ResourceLocation location) {
        String path = location.getPath();
        return GTRecipes.RECIPE_FILTERS.contains(GTUtil.getResourceLocation(location.getNamespace(),
                path.substring("recipes/".length(), path.length() - ".json".length())));
    }

    public static void addRecipe(FinishedRecipe recipe) {
        var bytes = recipe.serializeRecipe().toString().getBytes(StandardCharsets.UTF_8);
        addData(getRecipeLocation(recipe.getId()), bytes);
    }

    public static void addJsonRecipe(ResourceLocation id, String json) {
        addJsonData(getRecipeLocation(id), json);
    }

    public static void addJsonData(ResourceLocation location, String json) {
        addData(location, json.getBytes(StandardCharsets.UTF_8));
    }

    public static void addData(ResourceLocation location, byte[] data) {
        SERVER_DOMAINS.add(location.getNamespace());
        CONTENTS.addToData(location, data);
    }

    /**
     * if subdir is null, no file ending is appended.
     * 
     * @param id     the resource location of the file to be written.
     * @param subdir a nullable subdirectory for the data.
     * @param parent the parent folder where to write data to.
     * @param json   the json to write.
     */
    @ApiStatus.Internal
    public static void writeJson(ResourceLocation id, @Nullable String subdir, Path parent, JsonElement json) {
        Path namespace = parent.resolve(id.getNamespace());
        Path file = subdir == null ? namespace.resolve(id.getPath()) : namespace.resolve(subdir).resolve(id.getPath() + ".json");
        try {
            Files.createDirectories(file.getParent());
            Files.writeString(file, json.toString(), StandardCharsets.UTF_8);
        } catch (IOException e) {
            GTCEu.LOGGER.error("Could not write dynamic data to {}", file, e);
        }
    }

    @Nullable
    @Override
    public IoSupplier<InputStream> getRootResource(String... elements) {
        if (elements.length > 0 && elements[0].equals("pack.png")) {
            return () -> GTCEu.class.getResourceAsStream("/icon.png");
        }
        return null;
    }

    @Nullable
    @Override
    public IoSupplier<InputStream> getResource(PackType type, ResourceLocation location) {
        if (type == PackType.SERVER_DATA) {
            var explicit = CONTENTS.getResource(location);
            if (explicit != null) return explicit;
            var nativeRecipe = nativeRecipes.getResource(location);
            return nativeRecipe != null && !nativeRecipeFiltered(location) ? nativeRecipe : null;
        } else {
            return null;
        }
    }

    @Override
    public void listResources(PackType packType, String namespace, String path, ResourceOutput resourceOutput) {
        if (packType == PackType.SERVER_DATA) {
            nativeRecipes.listResources(namespace, path, (location, resource) -> {
                if (!nativeRecipeFiltered(location) && CONTENTS.getResource(location) == null) resourceOutput.accept(location, resource);
            });
            CONTENTS.listResources(namespace, path, resourceOutput);
        }
    }

    @Override
    public Set<String> getNamespaces(PackType type) {
        if (type != PackType.SERVER_DATA) return Collections.emptySet();
        var domains = Sets.newHashSet(SERVER_DOMAINS);
        GTRecipes.RECIPE_MAP.keySet().forEach(id -> domains.add(id.getNamespace()));
        return domains;
    }

    @Nullable
    @Override
    public <T> T getMetadataSection(MetadataSectionSerializer<T> metaReader) {
        if (metaReader == PackMetadataSection.TYPE) {
            return (T) new PackMetadataSection(Component.literal("GTCEu dynamic data"),
                    SharedConstants.getCurrentVersion().getPackVersion(PackType.SERVER_DATA));
        } else if (metaReader.getMetadataSectionName().equals("filter")) {
            JsonObject filter = new JsonObject();
            JsonArray block = new JsonArray();
            GTRecipes.RECIPE_FILTERS.forEach((id) -> { // Collect removed recipes in here, in the pack filter section.
                JsonObject entry = new JsonObject();
                entry.addProperty("namespace", "^" + PATTERN.matcher(id.getNamespace()).replaceAll("\\\\$0") + "$");
                entry.addProperty("path", "^recipes/" + PATTERN.matcher(id.getPath()).replaceAll("\\\\$0") + "\\.json" + "$");
                block.add(entry);
            });
            filter.add("block", block);
            return metaReader.fromJson(filter);
        }
        return null;
    }

    @Override
    public String packId() {
        return this.name;
    }

    @Override
    public void close() {
        // NOOP
    }

    public static ResourceLocation getRecipeLocation(ResourceLocation recipeId) {
        return GTUtil.getResourceLocation(recipeId.getNamespace(), String.join("", "recipes/", recipeId.getPath(), ".json"));
    }
}
