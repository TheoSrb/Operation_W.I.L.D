package net.tiew.operationWild.advancements;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.tiew.operationWild.OperationWild;

import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Stream;

public class OWAdvancements {

    public static final ResourceLocation KODIAK_TAMED_ADVANCEMENT = ResourceLocation.fromNamespaceAndPath(OperationWild.MOD_ID, "big_fuzzball");
    public static final ResourceLocation CROCODILE_TAMED_ADVANCEMENT = ResourceLocation.fromNamespaceAndPath(OperationWild.MOD_ID, "predatory_smile");
    public static final ResourceLocation ORCA_TAMED_ADVANCEMENT = ResourceLocation.fromNamespaceAndPath(OperationWild.MOD_ID, "deep_shadow");
    public static final ResourceLocation WALRUS_TAMED_ADVANCEMENT = ResourceLocation.fromNamespaceAndPath(OperationWild.MOD_ID, "large_teeth");
    public static final ResourceLocation MANTA_TAMED_ADVANCEMENT = ResourceLocation.fromNamespaceAndPath(OperationWild.MOD_ID, "ocean_beauty");
    public static final ResourceLocation HAMMERHEAD_SHARK_TAMED_ADVANCEMENT = ResourceLocation.fromNamespaceAndPath(OperationWild.MOD_ID, "bounty_hunter");
    public static final ResourceLocation BOA_TAMED_ADVANCEMENT = ResourceLocation.fromNamespaceAndPath(OperationWild.MOD_ID, "arms_what_for");
    public static final ResourceLocation ELEPHANT_TAMED_ADVANCEMENT = ResourceLocation.fromNamespaceAndPath(OperationWild.MOD_ID, "trailer");
    public static final ResourceLocation TIGER_TAMED_ADVANCEMENT = ResourceLocation.fromNamespaceAndPath(OperationWild.MOD_ID, "wild_meow");
    public static final ResourceLocation HYENA_TAMED_ADVANCEMENT = ResourceLocation.fromNamespaceAndPath(OperationWild.MOD_ID, "hyena_tamed_advancement");
    public static final ResourceLocation MANDRILL_TAMED_ADVANCEMENT = ResourceLocation.fromNamespaceAndPath(OperationWild.MOD_ID, "mandrill_tamed_advancement");
    public static final ResourceLocation PEACOCK_TAMED_ADVANCEMENT = ResourceLocation.fromNamespaceAndPath(OperationWild.MOD_ID, "colors");
    public static final ResourceLocation GIRAFFE_TAMED_ADVANCEMENT = ResourceLocation.fromNamespaceAndPath(OperationWild.MOD_ID, "watchtower");
    public static final ResourceLocation TIGER_SHARK_TAMED_ADVANCEMENT = ResourceLocation.fromNamespaceAndPath(OperationWild.MOD_ID, "tiger_shark_advancement");
    public static final ResourceLocation CHAMELEON_TAMED_ADVANCEMENT = ResourceLocation.fromNamespaceAndPath(OperationWild.MOD_ID, "master_of_disguise");
    public static final ResourceLocation TARANTULA_TAMED_ADVANCEMENT = ResourceLocation.fromNamespaceAndPath(OperationWild.MOD_ID, "eight_legged_friend");
    public static final ResourceLocation RED_PANDA_TAMED_ADVANCEMENT = ResourceLocation.fromNamespaceAndPath(OperationWild.MOD_ID, "little_fire_fox");
    public static final ResourceLocation GORILLA_TAMED_ADVANCEMENT = ResourceLocation.fromNamespaceAndPath(OperationWild.MOD_ID, "silverback");
    public static final ResourceLocation HIPPOPOTAMUS_TAMED_ADVANCEMENT = ResourceLocation.fromNamespaceAndPath(OperationWild.MOD_ID, "river_giant");
    public static final ResourceLocation LION_TAMED_ADVANCEMENT = ResourceLocation.fromNamespaceAndPath(OperationWild.MOD_ID, "king_of_the_savanna");
    public static final ResourceLocation COLOSSAL_SQUID_TAMED_ADVANCEMENT = ResourceLocation.fromNamespaceAndPath(OperationWild.MOD_ID, "abyssal_terror");
    public static final ResourceLocation CONDOR_TAMED_ADVANCEMENT = ResourceLocation.fromNamespaceAndPath(OperationWild.MOD_ID, "lord_of_the_peaks");
    public static final ResourceLocation WHALE_TAMED_ADVANCEMENT = ResourceLocation.fromNamespaceAndPath(OperationWild.MOD_ID, "ocean_giant");
    public static final ResourceLocation OARFISH_TAMED_ADVANCEMENT = ResourceLocation.fromNamespaceAndPath(OperationWild.MOD_ID, "ribbon_of_the_abyss");
    public static final ResourceLocation JELLYFISH_TAMED_ADVANCEMENT = ResourceLocation.fromNamespaceAndPath(OperationWild.MOD_ID, "living_current");
    public static final ResourceLocation GOBLIN_SHARK_TAMED_ADVANCEMENT = ResourceLocation.fromNamespaceAndPath(OperationWild.MOD_ID, "jaws_of_the_abyss");
    public static final ResourceLocation ANGLERFISH_TAMED_ADVANCEMENT = ResourceLocation.fromNamespaceAndPath(OperationWild.MOD_ID, "light_in_the_dark");
    public static final ResourceLocation BATHYNOME_TAMED_ADVANCEMENT = ResourceLocation.fromNamespaceAndPath(OperationWild.MOD_ID, "armored_backpack");
    public static final ResourceLocation SLOTH_TAMED_ADVANCEMENT = ResourceLocation.fromNamespaceAndPath(OperationWild.MOD_ID, "slow_and_steady");
    public static final ResourceLocation KOMODO_DRAGON_TAMED_ADVANCEMENT = ResourceLocation.fromNamespaceAndPath(OperationWild.MOD_ID, "living_venom");
    public static final ResourceLocation CASSOWARY_TAMED_ADVANCEMENT = ResourceLocation.fromNamespaceAndPath(OperationWild.MOD_ID, "living_dagger");
    public static final ResourceLocation PRAYING_MANTIS_TAMED_ADVANCEMENT = ResourceLocation.fromNamespaceAndPath(OperationWild.MOD_ID, "silent_scythes");
    public static final ResourceLocation CENTIPEDE_TAMED_ADVANCEMENT = ResourceLocation.fromNamespaceAndPath(OperationWild.MOD_ID, "a_hundred_legs");
    public static final ResourceLocation SPIDER_CRAB_TAMED_ADVANCEMENT = ResourceLocation.fromNamespaceAndPath(OperationWild.MOD_ID, "pinch_me");
    public static final ResourceLocation EMPEROR_SCORPION_TAMED_ADVANCEMENT = ResourceLocation.fromNamespaceAndPath(OperationWild.MOD_ID, "emperor_of_the_sands");
    public static final ResourceLocation MOOSE_TAMED_ADVANCEMENT = ResourceLocation.fromNamespaceAndPath(OperationWild.MOD_ID, "the_north_remembers");
    public static final ResourceLocation BUFFALO_TAMED_ADVANCEMENT = ResourceLocation.fromNamespaceAndPath(OperationWild.MOD_ID, "where_the_buffalo_roam");
    public static final ResourceLocation ORANGUTAN_TAMED_ADVANCEMENT = ResourceLocation.fromNamespaceAndPath(OperationWild.MOD_ID, "lord_of_the_canopy");
    public static final ResourceLocation RHINOCEROS_TAMED_ADVANCEMENT = ResourceLocation.fromNamespaceAndPath(OperationWild.MOD_ID, "living_ram");
    public static final ResourceLocation VULTURE_TAMED_ADVANCEMENT = ResourceLocation.fromNamespaceAndPath(OperationWild.MOD_ID, "eyes_in_the_sky");
    public static final ResourceLocation MOLE_TAMED_ADVANCEMENT = ResourceLocation.fromNamespaceAndPath(OperationWild.MOD_ID, "living_shovel");
    public static final ResourceLocation FENNEC_TAMED_ADVANCEMENT = ResourceLocation.fromNamespaceAndPath(OperationWild.MOD_ID, "desert_ears");
    public static final ResourceLocation PORCUPINE_TAMED_ADVANCEMENT = ResourceLocation.fromNamespaceAndPath(OperationWild.MOD_ID, "touch_and_regret");
    public static final ResourceLocation OWL_TAMED_ADVANCEMENT = ResourceLocation.fromNamespaceAndPath(OperationWild.MOD_ID, "silent_wings");
    public static final ResourceLocation TOUCAN_TAMED_ADVANCEMENT = ResourceLocation.fromNamespaceAndPath(OperationWild.MOD_ID, "tropical_crown");

    public static final ResourceLocation KANGAROO_TAMED_ADVANCEMENT = ResourceLocation.fromNamespaceAndPath(OperationWild.MOD_ID, "one_two_punch");
    public static final ResourceLocation INTO_THE_UNKNOWN = ResourceLocation.fromNamespaceAndPath(OperationWild.MOD_ID, "into_the_unknown");
    public static final ResourceLocation BOTTOM_OF_THE_ABYSS = ResourceLocation.fromNamespaceAndPath(OperationWild.MOD_ID, "bottom_of_the_abyss");
    public static final ResourceLocation TRAVEL_LOG = ResourceLocation.fromNamespaceAndPath(OperationWild.MOD_ID, "travel_log");
    public static final ResourceLocation ALL_INCLUSIVE_CRUISE = ResourceLocation.fromNamespaceAndPath(OperationWild.MOD_ID, "all_inclusive_cruise");
    public static final ResourceLocation GROWING_WINGS = ResourceLocation.fromNamespaceAndPath(OperationWild.MOD_ID, "growing_wings");
    public static final ResourceLocation LET_GO_OF_MY_SUBMARINE = ResourceLocation.fromNamespaceAndPath(OperationWild.MOD_ID, "let_go_of_my_submarine");
    public static final ResourceLocation NOT_TODAY = ResourceLocation.fromNamespaceAndPath(OperationWild.MOD_ID, "not_today");
    public static final ResourceLocation ROOM_WITH_A_VIEW = ResourceLocation.fromNamespaceAndPath(OperationWild.MOD_ID, "room_with_a_view");
    public static final ResourceLocation BULLSEYE = ResourceLocation.fromNamespaceAndPath(OperationWild.MOD_ID, "bullseye");
    public static final ResourceLocation RICOCHET = ResourceLocation.fromNamespaceAndPath(OperationWild.MOD_ID, "ricochet");
    public static final ResourceLocation WELL_FILLED_NOTEBOOK = ResourceLocation.fromNamespaceAndPath(OperationWild.MOD_ID, "nice_book");
    public static final ResourceLocation STRENGTH_IN_NUMBERS = ResourceLocation.fromNamespaceAndPath(OperationWild.MOD_ID, "strength_in_numbers");
    public static final ResourceLocation GLORY_TO_THE_ARENA = ResourceLocation.fromNamespaceAndPath(OperationWild.MOD_ID, "glory_to_the_arena");
    public static final ResourceLocation PEAK_CONDITION = ResourceLocation.fromNamespaceAndPath(OperationWild.MOD_ID, "peak_condition");
    public static final ResourceLocation SLIPPERY = ResourceLocation.fromNamespaceAndPath(OperationWild.MOD_ID, "slippery");
    public static final ResourceLocation UNLEASHED = ResourceLocation.fromNamespaceAndPath(OperationWild.MOD_ID, "unleashed");
    public static final ResourceLocation MADE_TO_MEASURE = ResourceLocation.fromNamespaceAndPath(OperationWild.MOD_ID, "made_to_measure");
    public static final ResourceLocation SUNDAY_DIVER = ResourceLocation.fromNamespaceAndPath(OperationWild.MOD_ID, "sunday_diver");
    public static final ResourceLocation EXOSKELETON = ResourceLocation.fromNamespaceAndPath(OperationWild.MOD_ID, "exoskeleton");
    public static final ResourceLocation CALL_OF_THE_KING = ResourceLocation.fromNamespaceAndPath(OperationWild.MOD_ID, "call_of_the_king");
    public static final ResourceLocation BLACK_GOLD = ResourceLocation.fromNamespaceAndPath(OperationWild.MOD_ID, "black_gold");
    public static final ResourceLocation STEEL_AGE = ResourceLocation.fromNamespaceAndPath(OperationWild.MOD_ID, "steel_age");
    public static final ResourceLocation HOT_EVEN_UNDERWATER = ResourceLocation.fromNamespaceAndPath(OperationWild.MOD_ID, "hot_even_underwater");
    public static final ResourceLocation BLOOD_TEST = ResourceLocation.fromNamespaceAndPath(OperationWild.MOD_ID, "blood_test");
    public static final ResourceLocation WATCH_YOUR_STEP = ResourceLocation.fromNamespaceAndPath(OperationWild.MOD_ID, "watch_your_step");
    public static final ResourceLocation ABOVE_THE_CLOUDS = ResourceLocation.fromNamespaceAndPath(OperationWild.MOD_ID, "above_the_clouds");
    public static final ResourceLocation SHOULDER_PERCH = ResourceLocation.fromNamespaceAndPath(OperationWild.MOD_ID, "shoulder_perch");
    public static final ResourceLocation STRIKE = ResourceLocation.fromNamespaceAndPath(OperationWild.MOD_ID, "strike");
    public static final ResourceLocation NEW_LOOK = ResourceLocation.fromNamespaceAndPath(OperationWild.MOD_ID, "new_look");
    public static final ResourceLocation HOMEWORK_DONE = ResourceLocation.fromNamespaceAndPath(OperationWild.MOD_ID, "homework_done");
    public static final ResourceLocation JONAH = ResourceLocation.fromNamespaceAndPath(OperationWild.MOD_ID, "jonah");
    public static final ResourceLocation LIVING_BATTERY = ResourceLocation.fromNamespaceAndPath(OperationWild.MOD_ID, "living_battery");
    public static final ResourceLocation STOP_THIEF = ResourceLocation.fromNamespaceAndPath(OperationWild.MOD_ID, "stop_thief");
    public static final ResourceLocation CONTRACT_FULFILLED = ResourceLocation.fromNamespaceAndPath(OperationWild.MOD_ID, "contract_fulfilled");
    public static final ResourceLocation HEARTY_MEAL = ResourceLocation.fromNamespaceAndPath(OperationWild.MOD_ID, "hearty_meal");
    public static final ResourceLocation BIRDS_EYE_VIEW = ResourceLocation.fromNamespaceAndPath(OperationWild.MOD_ID, "birds_eye_view");
    public static final ResourceLocation NOSE_FOR_TREASURE = ResourceLocation.fromNamespaceAndPath(OperationWild.MOD_ID, "nose_for_treasure");
    public static final ResourceLocation HONEY_THIEF = ResourceLocation.fromNamespaceAndPath(OperationWild.MOD_ID, "honey_thief");
    public static final ResourceLocation CLEAR_THE_WAY = ResourceLocation.fromNamespaceAndPath(OperationWild.MOD_ID, "clear_the_way");
    public static final ResourceLocation VOLUNTEER_FIREFIGHTER = ResourceLocation.fromNamespaceAndPath(OperationWild.MOD_ID, "volunteer_firefighter");
    public static final ResourceLocation WEED_KILLER = ResourceLocation.fromNamespaceAndPath(OperationWild.MOD_ID, "weed_killer");
    public static final ResourceLocation BACK_FROM_THE_DEAD = ResourceLocation.fromNamespaceAndPath(OperationWild.MOD_ID, "back_from_the_dead");
    public static final ResourceLocation TIMBER = ResourceLocation.fromNamespaceAndPath(OperationWild.MOD_ID, "timber");
    public static final ResourceLocation GIANT_ROBOT = ResourceLocation.fromNamespaceAndPath(OperationWild.MOD_ID, "giant_robot");
    public static final ResourceLocation FULLY_LOADED = ResourceLocation.fromNamespaceAndPath(OperationWild.MOD_ID, "fully_loaded");
    public static final ResourceLocation THUNDERSTRUCK = ResourceLocation.fromNamespaceAndPath(OperationWild.MOD_ID, "thunderstruck");
    public static final ResourceLocation HEADS_UP = ResourceLocation.fromNamespaceAndPath(OperationWild.MOD_ID, "heads_up");
    public static final ResourceLocation OVERRIPE = ResourceLocation.fromNamespaceAndPath(OperationWild.MOD_ID, "overripe");
    public static final ResourceLocation FENDER_BENDER = ResourceLocation.fromNamespaceAndPath(OperationWild.MOD_ID, "fender_bender");
    public static final ResourceLocation MISSION_ACCOMPLISHED = ResourceLocation.fromNamespaceAndPath(OperationWild.MOD_ID, "mission_accomplished");
    public static final ResourceLocation FIRST_FRIEND = ResourceLocation.fromNamespaceAndPath(OperationWild.MOD_ID, "first_friend");
    public static final ResourceLocation GRAND_SAFARI = ResourceLocation.fromNamespaceAndPath(OperationWild.MOD_ID, "grand_safari");
    public static final ResourceLocation NOT_EVEN_SCARED = ResourceLocation.fromNamespaceAndPath(OperationWild.MOD_ID, "not_even_scared");
    public static final ResourceLocation IMPOSSIBLE_AQUARIUM = ResourceLocation.fromNamespaceAndPath(OperationWild.MOD_ID, "impossible_aquarium");
    public static final ResourceLocation FIRST_STEPS = ResourceLocation.fromNamespaceAndPath(OperationWild.MOD_ID, "first_steps");
    public static final ResourceLocation WILD_HARVEST = ResourceLocation.fromNamespaceAndPath(OperationWild.MOD_ID, "wild_harvest");
    public static final ResourceLocation HANG_ON = ResourceLocation.fromNamespaceAndPath(OperationWild.MOD_ID, "hang_on");
    public static final ResourceLocation BEDTIME_READING = ResourceLocation.fromNamespaceAndPath(OperationWild.MOD_ID, "bedtime_reading");
    public static final ResourceLocation ANYONE_HOME = ResourceLocation.fromNamespaceAndPath(OperationWild.MOD_ID, "anyone_home");
    public static final ResourceLocation FAILED_EXPERIMENT = ResourceLocation.fromNamespaceAndPath(OperationWild.MOD_ID, "failed_experiment");
    public static final ResourceLocation BLACK_TIDE = ResourceLocation.fromNamespaceAndPath(OperationWild.MOD_ID, "black_tide");
    public static final ResourceLocation BACK_TO_BASICS = ResourceLocation.fromNamespaceAndPath(OperationWild.MOD_ID, "back_to_basics");
    public static final ResourceLocation AMONG_GIANTS = ResourceLocation.fromNamespaceAndPath(OperationWild.MOD_ID, "among_giants");
    public static final ResourceLocation PURPLE_FIELDS = ResourceLocation.fromNamespaceAndPath(OperationWild.MOD_ID, "purple_fields");
    public static final ResourceLocation NOT_A_MIRAGE = ResourceLocation.fromNamespaceAndPath(OperationWild.MOD_ID, "not_a_mirage");
    public static final ResourceLocation ENDLESS_CANOPY = ResourceLocation.fromNamespaceAndPath(OperationWild.MOD_ID, "endless_canopy");
    public static final ResourceLocation VERTIGO = ResourceLocation.fromNamespaceAndPath(OperationWild.MOD_ID, "vertigo");
    public static final ResourceLocation ASH_HOLIDAYS = ResourceLocation.fromNamespaceAndPath(OperationWild.MOD_ID, "ash_holidays");
    public static final ResourceLocation TIP_OF_THE_ICEBERG = ResourceLocation.fromNamespaceAndPath(OperationWild.MOD_ID, "tip_of_the_iceberg");
    public static final ResourceLocation THE_REAL_RED_SEA = ResourceLocation.fromNamespaceAndPath(OperationWild.MOD_ID, "the_real_red_sea");
    public static final ResourceLocation DANCE_PARTY = ResourceLocation.fromNamespaceAndPath(OperationWild.MOD_ID, "dance_party");
    public static final ResourceLocation ONE_PER_ARM = ResourceLocation.fromNamespaceAndPath(OperationWild.MOD_ID, "one_per_arm");
    public static final ResourceLocation UPSIDE_DOWN = ResourceLocation.fromNamespaceAndPath(OperationWild.MOD_ID, "upside_down");
    public static final ResourceLocation GUARDIAN_ANGEL = ResourceLocation.fromNamespaceAndPath(OperationWild.MOD_ID, "guardian_angel");
    public static final ResourceLocation NOT_HERE = ResourceLocation.fromNamespaceAndPath(OperationWild.MOD_ID, "not_here");
    public static final ResourceLocation RETURN_TO_SENDER = ResourceLocation.fromNamespaceAndPath(OperationWild.MOD_ID, "return_to_sender");
    public static final ResourceLocation SPIN_CYCLE = ResourceLocation.fromNamespaceAndPath(OperationWild.MOD_ID, "spin_cycle");
    public static final ResourceLocation HAPPY_EVENT = ResourceLocation.fromNamespaceAndPath(OperationWild.MOD_ID, "happy_event");
    public static final ResourceLocation TWO_FOR_ONE = ResourceLocation.fromNamespaceAndPath(OperationWild.MOD_ID, "two_for_one");
    public static final ResourceLocation YEE_HAW = ResourceLocation.fromNamespaceAndPath(OperationWild.MOD_ID, "yee_haw");
    public static final ResourceLocation GOOD_AS_NEW = ResourceLocation.fromNamespaceAndPath(OperationWild.MOD_ID, "good_as_new");
    public static final ResourceLocation DEEP_TINKERER = ResourceLocation.fromNamespaceAndPath(OperationWild.MOD_ID, "deep_tinkerer");
    public static final ResourceLocation UNDER_GLASS = ResourceLocation.fromNamespaceAndPath(OperationWild.MOD_ID, "under_glass");
    public static final ResourceLocation FLUTE_PLAYER = ResourceLocation.fromNamespaceAndPath(OperationWild.MOD_ID, "flute_player");
    public static final ResourceLocation BEDSIDE_RUG = ResourceLocation.fromNamespaceAndPath(OperationWild.MOD_ID, "bedside_rug");

    public static final Map<String, ResourceLocation> TAMING = Map.ofEntries(
            Map.entry("kodiak", KODIAK_TAMED_ADVANCEMENT),
            Map.entry("crocodile", CROCODILE_TAMED_ADVANCEMENT),
            Map.entry("orca", ORCA_TAMED_ADVANCEMENT),
            Map.entry("walrus", WALRUS_TAMED_ADVANCEMENT),
            Map.entry("manta", MANTA_TAMED_ADVANCEMENT),
            Map.entry("hammerhead_shark", HAMMERHEAD_SHARK_TAMED_ADVANCEMENT),
            Map.entry("boa", BOA_TAMED_ADVANCEMENT),
            Map.entry("elephant", ELEPHANT_TAMED_ADVANCEMENT),
            Map.entry("tiger", TIGER_TAMED_ADVANCEMENT),
            Map.entry("kangaroo", KANGAROO_TAMED_ADVANCEMENT),
            Map.entry("peacock", PEACOCK_TAMED_ADVANCEMENT),
            Map.entry("giraffe", GIRAFFE_TAMED_ADVANCEMENT),
            Map.entry("chameleon", CHAMELEON_TAMED_ADVANCEMENT),
            Map.entry("tarantula", TARANTULA_TAMED_ADVANCEMENT),
            Map.entry("red_panda", RED_PANDA_TAMED_ADVANCEMENT),
            Map.entry("gorilla", GORILLA_TAMED_ADVANCEMENT),
            Map.entry("hippopotamus", HIPPOPOTAMUS_TAMED_ADVANCEMENT),
            Map.entry("lion", LION_TAMED_ADVANCEMENT),
            Map.entry("colossal_squid", COLOSSAL_SQUID_TAMED_ADVANCEMENT),
            Map.entry("condor", CONDOR_TAMED_ADVANCEMENT),
            Map.entry("whale", WHALE_TAMED_ADVANCEMENT),
            Map.entry("oarfish", OARFISH_TAMED_ADVANCEMENT),
            Map.entry("jellyfish", JELLYFISH_TAMED_ADVANCEMENT),
            Map.entry("sloth", SLOTH_TAMED_ADVANCEMENT),
            Map.entry("komodo_dragon", KOMODO_DRAGON_TAMED_ADVANCEMENT),
            Map.entry("cassowary", CASSOWARY_TAMED_ADVANCEMENT),
            Map.entry("praying_mantis", PRAYING_MANTIS_TAMED_ADVANCEMENT),
            Map.entry("centipede", CENTIPEDE_TAMED_ADVANCEMENT),
            Map.entry("spider_crab", SPIDER_CRAB_TAMED_ADVANCEMENT),
            Map.entry("emperor_scorpion", EMPEROR_SCORPION_TAMED_ADVANCEMENT),
            Map.entry("moose", MOOSE_TAMED_ADVANCEMENT),
            Map.entry("buffalo", BUFFALO_TAMED_ADVANCEMENT),
            Map.entry("orangutan", ORANGUTAN_TAMED_ADVANCEMENT),
            Map.entry("rhinoceros", RHINOCEROS_TAMED_ADVANCEMENT),
            Map.entry("vulture", VULTURE_TAMED_ADVANCEMENT),
            Map.entry("mole", MOLE_TAMED_ADVANCEMENT),
            Map.entry("fennec", FENNEC_TAMED_ADVANCEMENT),
            Map.entry("porcupine", PORCUPINE_TAMED_ADVANCEMENT),
            Map.entry("owl", OWL_TAMED_ADVANCEMENT),
            Map.entry("toucan", TOUCAN_TAMED_ADVANCEMENT),
            Map.entry("goblin_shark", GOBLIN_SHARK_TAMED_ADVANCEMENT),
            Map.entry("anglerfish", ANGLERFISH_TAMED_ADVANCEMENT),
            Map.entry("bathynome", BATHYNOME_TAMED_ADVANCEMENT));

    public static final List<ResourceLocation> CATEGORIES = Stream.of("adventure", "exploration", "ow_taming", "ow")
            .map(category -> ResourceLocation.fromNamespaceAndPath(OperationWild.MOD_ID, category))
            .toList();

    public static final Map<ResourceLocation, Set<String>> COLLECTIONS = Map.of(
            GRAND_SAFARI, Set.of("buffalo", "giraffe", "rhinoceros", "elephant", "hippopotamus", "lion"),
            NOT_EVEN_SCARED, Set.of("tarantula", "emperor_scorpion", "centipede", "spider_crab"),
            IMPOSSIBLE_AQUARIUM, Set.of("anglerfish", "bathynome", "goblin_shark", "colossal_squid"));

    public static final Map<ResourceKey<Structure>, ResourceLocation> STRUCTURES = Map.of(
            structure("submerged_station"), ANYONE_HOME,
            structure("scarlet_lab"), FAILED_EXPERIMENT,
            structure("oil_rig"), BLACK_TIDE);

    private static ResourceKey<Structure> structure(String name) {
        return ResourceKey.create(Registries.STRUCTURE, ResourceLocation.fromNamespaceAndPath(OperationWild.MOD_ID, name));
    }
}
