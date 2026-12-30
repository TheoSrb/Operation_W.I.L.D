package net.tiew.operationWild.note;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.tiew.operationWild.OperationWild;
import org.jetbrains.annotations.Nullable;

import java.text.Normalizer;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public record OWSpawnRule(List<String> biomes, List<String> structures, List<String> on, List<String> near, Place place,
                          int minY, int maxY, double chance, int gap, @Nullable BlockPos position, @Nullable String error) {

    public enum Place { SOL, SURFACE, GROTTE, FOND, FOSSE, MUR_DE_GLACE }

    public static final int MIN_GAP = 50;
    private static final double DEFAULT_CHANCE = 5.0D;
    private static final Map<String, OWSpawnRule> PARSED = new ConcurrentHashMap<>();

    public static OWSpawnRule of(String line) {
        return PARSED.computeIfAbsent(line, OWSpawnRule::parse);
    }

    private static OWSpawnRule parse(String line) {
        List<String> biomes = List.of();
        List<String> structures = List.of();
        List<String> on = List.of();
        List<String> near = List.of();
        Place place = null;
        int minY = Integer.MIN_VALUE;
        int maxY = Integer.MAX_VALUE;
        double chance = -1.0D;
        int gap = MIN_GAP;
        BlockPos position = null;
        String error = null;
        for (String token : line.strip().replaceAll("\\h*([=,])\\h*", "$1").split("[\\h;]+")) {
            if (token.isEmpty()) continue;
            int equals = token.indexOf('=');
            String key = plain(equals < 0 ? token : token.substring(0, equals));
            String value = equals < 0 ? "" : token.substring(equals + 1).toLowerCase(Locale.ROOT);
            try {
                if (value.isEmpty()) throw new IllegalArgumentException();
                switch (key) {
                    case "biome" -> biomes = List.of(value.split(","));
                    case "structure" -> structures = List.of(value.split(","));
                    case "sur" -> on = List.of(value.split(","));
                    case "pres" -> near = List.of(value.split(","));
                    case "lieu" -> place = Place.valueOf(plain(value).toUpperCase(Locale.ROOT));
                    case "chance" -> chance = Math.min(100.0D, Double.parseDouble(value.replace("%", "")));
                    case "ecart" -> gap = Math.max(MIN_GAP, Integer.parseInt(value));
                    case "hauteur" -> {
                        String[] bounds = value.split("\\.\\.", -1);
                        if (!bounds[0].isEmpty()) minY = Integer.parseInt(bounds[0]);
                        if (!bounds[bounds.length - 1].isEmpty()) maxY = Integer.parseInt(bounds[bounds.length - 1]);
                    }
                    case "position" -> {
                        String[] xyz = value.split(",");
                        position = new BlockPos(Integer.parseInt(xyz[0]), Integer.parseInt(xyz[1]), Integer.parseInt(xyz[2]));
                    }
                    default -> throw new IllegalArgumentException();
                }
                for (List<String> names : List.of(biomes, structures, on, near)) names.forEach(OWSpawnRule::locations);
            } catch (RuntimeException exception) {
                error = "règle non comprise : " + token;
            }
        }
        if (place == null) place = structures.isEmpty() ? Place.SURFACE : Place.SOL;
        if (chance < 0.0D) chance = structures.isEmpty() && place != Place.MUR_DE_GLACE ? DEFAULT_CHANCE : 100.0D;
        return new OWSpawnRule(biomes, structures, on, near, place, minY, maxY, chance, gap, position, error);
    }

    private static String plain(String text) {
        return Normalizer.normalize(text, Normalizer.Form.NFD).replaceAll("\\p{M}+", "").toLowerCase(Locale.ROOT);
    }

    private static List<ResourceLocation> locations(String name) {
        String path = name.startsWith("#") ? name.substring(1) : name;
        if (path.contains(":")) return List.of(ResourceLocation.parse(path));
        return List.of(ResourceLocation.fromNamespaceAndPath(OperationWild.MOD_ID, path), ResourceLocation.withDefaultNamespace(path));
    }

    public static <T> boolean matches(Holder<T> holder, ResourceKey<? extends Registry<T>> registry, List<String> names) {
        for (String name : names) {
            for (ResourceLocation location : locations(name)) {
                if (name.startsWith("#") ? holder.is(TagKey.create(registry, location)) : holder.is(location)) return true;
            }
        }
        return false;
    }

    public static <T> List<String> unknown(Registry<T> registry, List<String> names) {
        List<String> missing = new ArrayList<>();
        for (String name : names) {
            boolean known = locations(name).stream().anyMatch(location -> name.startsWith("#")
                    ? registry.getTag(TagKey.create(registry.key(), location)).isPresent() : registry.containsKey(location));
            if (!known) missing.add(name);
        }
        return missing;
    }
}
