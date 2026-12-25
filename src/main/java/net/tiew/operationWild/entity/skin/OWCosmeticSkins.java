package net.tiew.operationWild.entity.skin;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EntityType;
import net.tiew.operationWild.OperationWild;
import net.tiew.operationWild.entity.OWEntity;
import net.tiew.operationWild.screen.entity.SkinRarity;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public final class OWCosmeticSkins {

    private static final Map<String, Map<Integer, OWCosmeticSkin>> BY_SPECIES = new LinkedHashMap<>();

    static {
        add("boa", 101, "rainbow", SkinRarity.RARE, null, false, false);
        add("boa", 102, "viking", SkinRarity.EPIC, OWSkinTheme.STEEL, false, false);
        add("boa", 103, "cyborg", SkinRarity.EPIC, OWSkinTheme.MECHA, false, false);
        add("boa", 104, "express", SkinRarity.EPIC, OWSkinTheme.STEAM, false, false);
        add("boa", 105, "basilisk", SkinRarity.LEGENDARY, OWSkinTheme.VENOM_BREATH, false, false);
        add("cassowary", 101, "punk", SkinRarity.RARE, null, false, false);
        add("cassowary", 102, "flamingo", SkinRarity.RARE, null, false, false);
        add("cassowary", 103, "raptor", SkinRarity.EPIC, OWSkinTheme.BEAST, false, false);
        add("cassowary", 104, "cowboy", SkinRarity.EPIC, OWSkinTheme.SAND, false, false);
        add("cassowary", 100, "gold", SkinRarity.LEGENDARY, null, true, false);
        add("cassowary", 105, "phoenix", SkinRarity.LEGENDARY, OWSkinTheme.FIRE, false, false);
        add("chameleon", 101, "candy", SkinRarity.RARE, null, false, false);
        add("chameleon", 102, "autumn", SkinRarity.RARE, null, false, false);
        add("chameleon", 103, "glitch", SkinRarity.EPIC, OWSkinTheme.GLITCH, false, false);
        add("chameleon", 104, "painter", SkinRarity.EPIC, OWSkinTheme.PAINT, false, false);
        add("chameleon", 100, "gold", SkinRarity.LEGENDARY, null, true, false);
        add("chameleon", 105, "tiki_god", SkinRarity.LEGENDARY, OWSkinTheme.FIRE, false, false);
        add("colossal_squid", 101, "ink_painting", SkinRarity.RARE, null, false, false);
        add("colossal_squid", 102, "nautilus", SkinRarity.EPIC, OWSkinTheme.STEAM, false, false);
        add("colossal_squid", 103, "shuttle", SkinRarity.EPIC, OWSkinTheme.ROCKET, false, false);
        add("colossal_squid", 100, "gold", SkinRarity.LEGENDARY, null, true, false);
        add("colossal_squid", 104, "kraken", SkinRarity.LEGENDARY, OWSkinTheme.INK, false, false);
        add("condor", 102, "mountaineer", SkinRarity.RARE, null, false, false);
        add("condor", 103, "valkyrie", SkinRarity.EPIC, OWSkinTheme.HOLY, false, false);
        add("condor", 100, "gold", SkinRarity.LEGENDARY, null, true, false);
        add("condor", 104, "thunderbird", SkinRarity.LEGENDARY, OWSkinTheme.THUNDER, false, false);
        add("condor", 105, "seraph", SkinRarity.LEGENDARY, OWSkinTheme.HOLY, false, false);
        add("crocodile", 3, "toy", SkinRarity.RARE, OWSkinTheme.TOY, false, true);
        add("crocodile", 2, "vermilion_guardian", SkinRarity.EPIC, OWSkinTheme.JADE, false, true);
        add("crocodile", 101, "holiday", SkinRarity.RARE, null, false, false);
        add("crocodile", 102, "knight", SkinRarity.RARE, null, false, false);
        add("crocodile", 103, "dragon", SkinRarity.LEGENDARY, OWSkinTheme.VENOM_BREATH, false, false);
        add("elephant", 3, "zombie", SkinRarity.EPIC, OWSkinTheme.ROT, false, true);
        add("elephant", 2, "demon", SkinRarity.LEGENDARY, OWSkinTheme.INFERNO, false, true);
        add("elephant", 101, "porcelain", SkinRarity.RARE, null, false, false);
        add("elephant", 103, "firefighter", SkinRarity.EPIC, OWSkinTheme.WATER_JET, false, false);
        add("elephant", 104, "maharaja", SkinRarity.LEGENDARY, OWSkinTheme.ROYAL, false, false);
        add("elephant", 105, "boreal_mammoth", SkinRarity.LEGENDARY, OWSkinTheme.ICE, false, false);
        add("fennec", 101, "marshmallow", SkinRarity.RARE, null, false, false);
        add("fennec", 102, "ice_cream", SkinRarity.RARE, null, false, false);
        add("fennec", 103, "aviator", SkinRarity.EPIC, OWSkinTheme.ROCKET, false, false);
        add("fennec", 100, "gold", SkinRarity.LEGENDARY, null, true, false);
        add("fennec", 104, "anubis", SkinRarity.LEGENDARY, OWSkinTheme.SAND, false, false);
        add("giraffe", 101, "candy_cane", SkinRarity.RARE, null, false, false);
        add("giraffe", 102, "lighthouse", SkinRarity.RARE, null, false, false);
        add("giraffe", 103, "crane", SkinRarity.EPIC, OWSkinTheme.MECHA, false, false);
        add("giraffe", 100, "gold", SkinRarity.LEGENDARY, null, true, false);
        add("giraffe", 104, "constellation", SkinRarity.LEGENDARY, OWSkinTheme.COSMIC, false, false);
        add("giraffe", 105, "sacred_sakura", SkinRarity.LEGENDARY, OWSkinTheme.SAKURA, false, false);
        add("gorilla", 102, "chocolate", SkinRarity.RARE, null, false, false);
        add("gorilla", 103, "gladiator", SkinRarity.EPIC, OWSkinTheme.STEEL, false, false);
        add("gorilla", 104, "dj", SkinRarity.EPIC, OWSkinTheme.MUSIC, false, false);
        add("gorilla", 100, "gold", SkinRarity.LEGENDARY, null, true, false);
        add("gorilla", 105, "magma_king", SkinRarity.LEGENDARY, OWSkinTheme.MAGMA, false, false);
        add("gorilla", 107, "deep_captain", SkinRarity.LEGENDARY, OWSkinTheme.TIDE, false, false);
        add("hammerhead_shark", 101, "sushi", SkinRarity.RARE, null, false, false);
        add("hammerhead_shark", 102, "skateboard", SkinRarity.RARE, null, false, false);
        add("hammerhead_shark", 103, "blacksmith", SkinRarity.EPIC, OWSkinTheme.FORGE, false, false);
        add("hammerhead_shark", 104, "police", SkinRarity.EPIC, OWSkinTheme.SIREN, false, false);
        add("hammerhead_shark", 100, "gold", SkinRarity.LEGENDARY, null, true, false);
        add("hammerhead_shark", 105, "nether_devourer", SkinRarity.LEGENDARY, OWSkinTheme.NETHER, false, false);
        add("hippopotamus", 101, "watermelon", SkinRarity.RARE, null, false, false);
        add("hippopotamus", 102, "piggy_bank", SkinRarity.RARE, null, false, false);
        add("hippopotamus", 103, "bulldozer", SkinRarity.EPIC, OWSkinTheme.RUBBLE, false, false);
        add("hippopotamus", 104, "ballerina", SkinRarity.EPIC, OWSkinTheme.SAKURA, false, false);
        add("hippopotamus", 105, "treasure_mimic", SkinRarity.EPIC, OWSkinTheme.TREASURE, false, false);
        add("hippopotamus", 100, "gold", SkinRarity.LEGENDARY, null, true, false);
        add("hippopotamus", 106, "swamp_behemoth", SkinRarity.LEGENDARY, OWSkinTheme.SWAMP, false, false);
        add("jellyfish", 101, "strawberry", SkinRarity.RARE, null, false, false);
        add("jellyfish", 102, "toadstool", SkinRarity.RARE, null, false, false);
        add("jellyfish", 103, "chandelier", SkinRarity.EPIC, OWSkinTheme.CANDLE, false, false);
        add("jellyfish", 104, "balloon", SkinRarity.EPIC, OWSkinTheme.PARTY, false, false);
        add("jellyfish", 100, "gold", SkinRarity.LEGENDARY, null, true, false);
        add("jellyfish", 105, "solar_crown", SkinRarity.LEGENDARY, OWSkinTheme.SOLAR, false, false);
        add("kangaroo", 101, "bunny", SkinRarity.RARE, null, false, false);
        add("kangaroo", 102, "denim", SkinRarity.RARE, null, false, false);
        add("kangaroo", 103, "boxer", SkinRarity.EPIC, OWSkinTheme.BOXING, false, false);
        add("kangaroo", 104, "postman", SkinRarity.EPIC, OWSkinTheme.PAPER, false, false);
        add("kangaroo", 105, "devils_advocate", SkinRarity.LEGENDARY, OWSkinTheme.INFERNO, false, false);
        add("kangaroo", 106, "joker", SkinRarity.LEGENDARY, OWSkinTheme.JOKER, false, false);
        add("kangaroo", 107, "dark_lord", SkinRarity.LEGENDARY, OWSkinTheme.DARK, false, false);
        add("kodiak", 2, "skeleton", SkinRarity.EPIC, OWSkinTheme.BONE, false, true);
        add("kodiak", 3, "shade", SkinRarity.EPIC, OWSkinTheme.SPECTRE, false, true);
        add("kodiak", 101, "honey_bear", SkinRarity.RARE, null, false, false);
        add("kodiak", 102, "forest_ranger", SkinRarity.EPIC, OWSkinTheme.WOOD, false, false);
        add("kodiak", 103, "spirit_shaman", SkinRarity.LEGENDARY, OWSkinTheme.SOUL, false, false);
        add("komodo_dragon", 100, "gold", SkinRarity.LEGENDARY, null, true, false);
        add("komodo_dragon", 103, "jade_dragon", SkinRarity.LEGENDARY, OWSkinTheme.JADE, false, false);
        add("komodo_dragon", 104, "venom_hydra", SkinRarity.LEGENDARY, OWSkinTheme.VENOM_BREATH, false, false);
        add("komodo_dragon", 105, "cursed_skeleton", SkinRarity.LEGENDARY, OWSkinTheme.SOUL, false, false);
        add("lion", 101, "stone_guardian", SkinRarity.RARE, null, false, false);
        add("lion", 102, "sunflower", SkinRarity.RARE, null, false, false);
        add("lion", 103, "medieval_king", SkinRarity.EPIC, OWSkinTheme.ROYAL, false, false);
        add("lion", 100, "gold", SkinRarity.LEGENDARY, null, true, false);
        add("lion", 104, "chimera", SkinRarity.LEGENDARY, OWSkinTheme.BEAST, false, false);
        add("lion", 105, "inferno_titan", SkinRarity.LEGENDARY, OWSkinTheme.INFERNO, false, false);
        add("lion", 106, "caustic_fang", SkinRarity.LEGENDARY, OWSkinTheme.POISON, false, false);
        add("manta", 101, "kite", SkinRarity.RARE, null, false, false);
        add("manta", 102, "flying_carpet", SkinRarity.RARE, null, false, false);
        add("manta", 103, "biplane", SkinRarity.EPIC, OWSkinTheme.ROCKET, false, false);
        add("manta", 100, "gold", SkinRarity.LEGENDARY, null, true, false);
        add("manta", 104, "nebula", SkinRarity.LEGENDARY, OWSkinTheme.COSMIC, false, false);
        add("manta", 105, "phantom_ship", SkinRarity.LEGENDARY, OWSkinTheme.SPECTRE, false, false);
        add("mole", 101, "terracotta", SkinRarity.RARE, null, false, false);
        add("mole", 102, "kiwi", SkinRarity.RARE, null, false, false);
        add("mole", 103, "miner", SkinRarity.EPIC, OWSkinTheme.STONE, false, false);
        add("mole", 104, "driller", SkinRarity.EPIC, OWSkinTheme.RUBBLE, false, false);
        add("mole", 100, "gold", SkinRarity.LEGENDARY, null, true, false);
        add("mole", 105, "underground_king", SkinRarity.LEGENDARY, OWSkinTheme.CRYSTAL, false, false);
        add("oarfish", 101, "gift_ribbon", SkinRarity.RARE, null, false, false);
        add("oarfish", 102, "caterpillar", SkinRarity.RARE, null, false, false);
        add("oarfish", 103, "lunar_dragon", SkinRarity.EPIC, OWSkinTheme.LUNAR, false, false);
        add("oarfish", 100, "gold", SkinRarity.LEGENDARY, null, true, false);
        add("oarfish", 104, "feathered_serpent", SkinRarity.LEGENDARY, OWSkinTheme.FEATHER, false, false);
        add("oarfish", 105, "abyssal_storm", SkinRarity.LEGENDARY, OWSkinTheme.THUNDER, false, false);
        add("orangutan", 101, "cotton_candy", SkinRarity.RARE, null, false, false);
        add("orangutan", 102, "yeti", SkinRarity.RARE, null, false, false);
        add("orangutan", 103, "monk", SkinRarity.EPIC, OWSkinTheme.HOLY, false, false);
        add("orangutan", 104, "lumberjack", SkinRarity.EPIC, OWSkinTheme.WOOD, false, false);
        add("orangutan", 105, "blackbeard_captain", SkinRarity.EPIC, OWSkinTheme.CANNON, false, false);
        add("orangutan", 100, "gold", SkinRarity.LEGENDARY, null, true, false);
        add("orangutan", 106, "monkey_king", SkinRarity.LEGENDARY, OWSkinTheme.SOLAR, false, false);
        add("orca", 101, "cow", SkinRarity.RARE, null, false, false);
        add("orca", 102, "samurai", SkinRarity.EPIC, OWSkinTheme.KATANA, false, false);
        add("orca", 103, "rocker", SkinRarity.EPIC, OWSkinTheme.ROCK, false, false);
        add("orca", 104, "abyssal", SkinRarity.LEGENDARY, OWSkinTheme.ABYSS, false, false);
        add("orca", 105, "sculk", SkinRarity.LEGENDARY, OWSkinTheme.SCULK, false, false);
        add("peacock", 103, "imperial_fan", SkinRarity.EPIC, OWSkinTheme.FEATHER, false, false);
        add("peacock", 100, "gold", SkinRarity.LEGENDARY, null, true, false);
        add("peacock", 104, "mage", SkinRarity.LEGENDARY, OWSkinTheme.MAGIC, false, false);
        add("red_panda", 101, "giant_panda", SkinRarity.RARE, null, false, false);
        add("red_panda", 102, "raccoon", SkinRarity.RARE, null, false, false);
        add("red_panda", 103, "shinobi", SkinRarity.EPIC, OWSkinTheme.KATANA, false, false);
        add("red_panda", 104, "baker", SkinRarity.EPIC, OWSkinTheme.BAKERY, false, false);
        add("red_panda", 105, "kitsune", SkinRarity.LEGENDARY, OWSkinTheme.FOX, false, false);
        add("rhinoceros", 101, "football", SkinRarity.RARE, null, false, false);
        add("rhinoceros", 103, "triceratops", SkinRarity.EPIC, OWSkinTheme.BEAST, false, false);
        add("rhinoceros", 104, "pirate_cannoneer", SkinRarity.EPIC, OWSkinTheme.CANNON, false, false);
        add("rhinoceros", 100, "gold", SkinRarity.LEGENDARY, null, true, false);
        add("rhinoceros", 105, "crystal", SkinRarity.LEGENDARY, OWSkinTheme.CRYSTAL, false, false);
        add("rhinoceros", 106, "mech_titan", SkinRarity.LEGENDARY, OWSkinTheme.MECHA, false, false);
        add("sloth", 101, "beehive", SkinRarity.RARE, null, false, false);
        add("sloth", 102, "pajamas", SkinRarity.RARE, null, false, false);
        add("sloth", 103, "astronaut", SkinRarity.EPIC, OWSkinTheme.ROCKET, false, false);
        add("sloth", 104, "tourist", SkinRarity.EPIC, OWSkinTheme.EXPLORER, false, false);
        add("sloth", 100, "gold", SkinRarity.LEGENDARY, null, true, false);
        add("sloth", 105, "forest_guardian", SkinRarity.LEGENDARY, OWSkinTheme.NATURE, false, false);
        add("tarantula", 102, "ladybug", SkinRarity.RARE, null, false, false);
        add("tarantula", 103, "clockwork", SkinRarity.EPIC, OWSkinTheme.STEAM, false, false);
        add("tarantula", 100, "gold", SkinRarity.LEGENDARY, null, true, false);
        add("tarantula", 104, "spectral_widow", SkinRarity.LEGENDARY, OWSkinTheme.SPECTRE, false, false);
        add("toucan", 102, "macaw", SkinRarity.RARE, null, false, false);
        add("toucan", 103, "carnival", SkinRarity.EPIC, OWSkinTheme.PARTY, false, false);
        add("toucan", 104, "explorer", SkinRarity.EPIC, OWSkinTheme.EXPLORER, false, false);
        add("toucan", 100, "gold", SkinRarity.LEGENDARY, null, true, false);
        add("vulture", 101, "bleached_bone", SkinRarity.RARE, null, false, false);
        add("vulture", 102, "scarecrow", SkinRarity.RARE, null, false, false);
        add("vulture", 103, "undertaker", SkinRarity.EPIC, OWSkinTheme.GRAVE, false, false);
        add("vulture", 104, "plague_doctor", SkinRarity.EPIC, OWSkinTheme.PLAGUE, false, false);
        add("vulture", 100, "gold", SkinRarity.LEGENDARY, null, true, false);
        add("vulture", 105, "reaper", SkinRarity.LEGENDARY, OWSkinTheme.REAPER, false, false);
        add("walrus", 101, "snowman", SkinRarity.RARE, null, false, false);
        add("walrus", 102, "caramel_flan", SkinRarity.RARE, null, false, false);
        add("walrus", 103, "captain", SkinRarity.EPIC, OWSkinTheme.WATER_JET, false, false);
        add("walrus", 104, "santa", SkinRarity.EPIC, OWSkinTheme.ICE, false, false);
        add("walrus", 100, "gold", SkinRarity.LEGENDARY, null, true, false);
        add("walrus", 105, "warlord", SkinRarity.LEGENDARY, OWSkinTheme.ICE, false, false);
        add("whale", 101, "wooden_toy", SkinRarity.RARE, null, false, false);
        add("whale", 102, "koi", SkinRarity.RARE, null, false, false);
        add("whale", 100, "gold", SkinRarity.LEGENDARY, null, true, false);
        add("whale", 103, "airship", SkinRarity.LEGENDARY, OWSkinTheme.STEAM, false, false);
        add("whale", 104, "sunken_city", SkinRarity.LEGENDARY, OWSkinTheme.CORAL, false, false);
    }

    private OWCosmeticSkins() {
    }

    private static void add(String species, int index, String id, SkinRarity rarity, @Nullable OWSkinTheme theme, boolean gold, boolean reworked) {
        BY_SPECIES.computeIfAbsent(species, key -> new LinkedHashMap<>())
                .put(index, new OWCosmeticSkin(species, index, id, rarity, theme, gold, reworked));
    }

    private static Map<Integer, OWCosmeticSkin> ofType(EntityType<?> type) {
        ResourceLocation key = BuiltInRegistries.ENTITY_TYPE.getKey(type);
        if (!key.getNamespace().equals(OperationWild.MOD_ID)) return Map.of();
        return BY_SPECIES.getOrDefault(key.getPath(), Map.of());
    }

    public static @Nullable OWCosmeticSkin of(OWEntity entity) {
        int index = entity.getSkinIndex();
        return index <= 0 ? null : ofType(entity.getType()).get(index);
    }

    public static List<OWCosmeticSkin> added(EntityType<?> type) {
        return ofType(type).values().stream().filter(skin -> !skin.reworked()).toList();
    }

    public static List<OWCosmeticSkin> all() {
        List<OWCosmeticSkin> skins = new ArrayList<>();
        BY_SPECIES.values().stream().map(Map::values).forEach((Collection<OWCosmeticSkin> values) -> skins.addAll(values));
        return skins;
    }
}
