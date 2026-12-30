package net.tiew.operationWild.entity.misc;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import net.tiew.operationWild.entity.OWEntity;
import net.tiew.operationWild.entity.animals.terrestrial.LionEntity;
import org.jetbrains.annotations.Nullable;

import java.util.Map;

public final class OWDeathMessages {

    private static final String KEY_PREFIX = "death.attack.ow.species.";

    private static final Map<String, Integer> VARIANTS = Map.ofEntries(
            Map.entry("kodiak", 2),
            Map.entry("kangaroo", 2),
            Map.entry("tiger", 2),
            Map.entry("boa", 2),
            Map.entry("crocodile", 1),
            Map.entry("orca", 2),
            Map.entry("elephant", 1),
            Map.entry("chameleon", 1),
            Map.entry("tarantula", 1),
            Map.entry("gorilla", 2),
            Map.entry("hippopotamus", 1),
            Map.entry("lion", 1),
            Map.entry("lioness", 1),
            Map.entry("peacock", 2),
            Map.entry("giraffe", 1),
            Map.entry("komodo_dragon", 1),
            Map.entry("cassowary", 1),
            Map.entry("praying_mantis", 1),
            Map.entry("centipede", 1),
            Map.entry("spider_crab", 1),
            Map.entry("emperor_scorpion", 1),
            Map.entry("moose", 1),
            Map.entry("buffalo", 1),
            Map.entry("rhinoceros", 2),
            Map.entry("walrus", 1),
            Map.entry("vulture", 1),
            Map.entry("condor", 1),
            Map.entry("colossal_squid", 2),
            Map.entry("whale", 1),
            Map.entry("manta", 2),
            Map.entry("jellyfish", 2),
            Map.entry("hammerhead_shark", 3),
            Map.entry("goblin_shark", 1),
            Map.entry("anglerfish", 1),
            Map.entry("bathynome", 1),
            Map.entry("orangutan", 1),
            Map.entry("mole", 1),
            Map.entry("porcupine", 1),
            Map.entry("fennec", 1)
    );

    private OWDeathMessages() {}

    public static @Nullable Component forKill(DamageSource source, LivingEntity killed) {
        if (!(source.getEntity() instanceof OWEntity killer) || killer == killed) return null;
        String species = speciesOf(killer);
        Integer variants = VARIANTS.get(species);
        if (variants == null) return null;
        int index = 1 + killed.getRandom().nextInt(variants);
        return Component.translatable(KEY_PREFIX + species + "." + index, killed.getDisplayName());
    }

    private static String speciesOf(OWEntity entity) {
        if (entity instanceof LionEntity lion && lion.isFemale()) return "lioness";
        return BuiltInRegistries.ENTITY_TYPE.getKey(entity.getType()).getPath();
    }
}
