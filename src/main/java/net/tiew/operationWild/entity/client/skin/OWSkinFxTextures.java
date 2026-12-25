package net.tiew.operationWild.entity.client.skin;

import net.minecraft.client.Minecraft;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.tiew.operationWild.OperationWild;
import net.tiew.operationWild.entity.skin.OWCosmeticSkin;
import net.tiew.operationWild.entity.skin.OWSkinFx;
import org.jetbrains.annotations.Nullable;

import java.util.HashMap;
import java.util.Map;

public final class OWSkinFxTextures {

    private record Key(String skin, String name) {
    }

    private static final Map<Key, ResourceLocation> FOUND = new HashMap<>();
    private static final ResourceLocation MISSING = ResourceLocation.fromNamespaceAndPath(OperationWild.MOD_ID, "missing_skin_fx");
    private static Object resources;

    private OWSkinFxTextures() {
    }

    public static ResourceLocation of(@Nullable Entity entity, ResourceLocation original) {
        return of(OWSkinFx.skin(entity), original);
    }

    public static ResourceLocation of(@Nullable OWCosmeticSkin skin, ResourceLocation original) {
        String path = original.getPath();
        return named(skin, path.substring(path.lastIndexOf('/') + 1), original);
    }

    public static ResourceLocation named(@Nullable OWCosmeticSkin skin, String name, ResourceLocation original) {
        if (skin == null) return original;
        var manager = Minecraft.getInstance().getResourceManager();
        if (manager != resources) {
            FOUND.clear();
            resources = manager;
        }
        ResourceLocation found = FOUND.computeIfAbsent(new Key(skin.modelId(), name), key -> {
            ResourceLocation candidate = ResourceLocation.fromNamespaceAndPath(OperationWild.MOD_ID,
                    "textures/entity/" + skin.species() + "/fx/" + skin.id() + "/" + name);
            return manager.getResource(candidate).isPresent() ? candidate : MISSING;
        });
        return found == MISSING ? original : found;
    }
}
