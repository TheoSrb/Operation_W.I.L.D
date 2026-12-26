package net.tiew.operationWild.item;

import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ItemLike;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.tiew.operationWild.OperationWild;
import net.tiew.operationWild.block.OWBlocks;
import net.tiew.operationWild.item.custom.BananaItem;

import java.util.function.Supplier;

public class OWCreativeTabs {
    public static final DeferredRegister<CreativeModeTab> CREATIVE_MODE_TABS = DeferredRegister.create(Registries.CREATIVE_MODE_TAB, OperationWild.MOD_ID);

    public static void register(IEventBus eventBus) {
        CREATIVE_MODE_TABS.register(eventBus);
    }

    @SafeVarargs
    private static void add(CreativeModeTab.Output output, Supplier<? extends ItemLike>... entries) {
        for (Supplier<? extends ItemLike> entry : entries) {
            output.accept(entry.get());
        }
    }

    public static final DeferredHolder<CreativeModeTab, CreativeModeTab> ANIMALS_TAB = CREATIVE_MODE_TABS.register("animals",
            () -> CreativeModeTab.builder()
                    .icon(() -> new ItemStack(OWItems.LION_SPAWN_EGG.get()))
                    .title(Component.translatable("creativetab.ow.animals"))
                    .withTabsBefore(CreativeModeTabs.SPAWN_EGGS)
                    .displayItems((parameters, output) -> {
                        add(output,
                                OWItems.BOA_SPAWN_EGG,
                                OWItems.CASSOWARY_SPAWN_EGG,
                                OWItems.CHAMELEON_SPAWN_EGG,
                                OWItems.COLOSSAL_SQUID_SPAWN_EGG,
                                OWItems.CONDOR_SPAWN_EGG,
                                OWItems.CROCODILE_SPAWN_EGG,
                                OWItems.ELEPHANT_SPAWN_EGG,
                                OWItems.FENNEC_SPAWN_EGG,
                                OWItems.GIRAFFE_SPAWN_EGG,
                                OWItems.GORILLA_SPAWN_EGG,
                                OWItems.HAMMERHEAD_SHARK_SPAWN_EGG,
                                OWItems.HIPPOPOTAMUS_SPAWN_EGG,
                                OWItems.JELLYFISH_SPAWN_EGG,
                                OWItems.KANGAROO_SPAWN_EGG,
                                OWItems.KODIAK_SPAWN_EGG,
                                OWItems.KOMODO_DRAGON_SPAWN_EGG,
                                OWItems.LION_SPAWN_EGG,
                                OWItems.MANTA_SPAWN_EGG,
                                OWItems.MOLE_SPAWN_EGG,
                                OWItems.OARFISH_SPAWN_EGG,
                                OWItems.ORANGUTAN_SPAWN_EGG,
                                OWItems.ORCA_SPAWN_EGG,
                                OWItems.PEACOCK_SPAWN_EGG,
                                OWItems.PRAYING_MANTIS_SPAWN_EGG,
                                OWItems.RED_PANDA_SPAWN_EGG,
                                OWItems.RHINOCEROS_SPAWN_EGG,
                                OWItems.SLOTH_SPAWN_EGG,
                                OWItems.TARANTULA_SPAWN_EGG,
                                OWItems.TIGER_SPAWN_EGG,
                                OWItems.TOUCAN_SPAWN_EGG,
                                OWItems.VULTURE_SPAWN_EGG,
                                OWItems.WALRUS_SPAWN_EGG,
                                OWItems.WHALE_SPAWN_EGG);

                        add(output,
                                OWBlocks.PEACOCK_EGG,
                                OWItems.ANIMAL_SOUL,
                                OWItems.RESURRECTION_AMULET);
                    }).build());

    public static final DeferredHolder<CreativeModeTab, CreativeModeTab> SADDLES_TAB = CREATIVE_MODE_TABS.register("saddles",
            () -> CreativeModeTab.builder()
                    .icon(() -> new ItemStack(OWItems.KODIAK_SADDLE.get()))
                    .title(Component.translatable("creativetab.ow.saddles"))
                    .withTabsBefore(ANIMALS_TAB.getKey())
                    .displayItems((parameters, output) -> {
                        add(output,
                                OWBlocks.SADDLER);

                        add(output,
                                OWItems.BOA_SADDLE,
                                OWItems.CASSOWARY_SADDLE,
                                OWItems.COLOSSAL_SQUID_SADDLE,
                                OWItems.CONDOR_SADDLE,
                                OWItems.CROCODILE_SADDLE,
                                OWItems.ELEPHANT_SADDLE,
                                OWItems.GIRAFFE_SADDLE,
                                OWItems.HAMMERHEAD_SHARK_SADDLE,
                                OWItems.HIPPOPOTAMUS_SADDLE,
                                OWItems.KANGAROO_SADDLE,
                                OWItems.KODIAK_SADDLE,
                                OWItems.KOMODO_DRAGON_SADDLE,
                                OWItems.LION_SADDLE,
                                OWItems.MANTA_SADDLE,
                                OWItems.OARFISH_SADDLE,
                                OWItems.ORANGUTAN_SADDLE,
                                OWItems.ORCA_SADDLE,
                                OWItems.PEACOCK_SADDLE,
                                OWItems.PRAYING_MANTIS_SADDLE,
                                OWItems.RHINOCEROS_SADDLE,
                                OWItems.TIGER_SADDLE,
                                OWItems.TIGER_SHARK_SADDLE,
                                OWItems.WALRUS_SADDLE,
                                OWItems.WHALE_SADDLE);

                        add(output,
                                OWItems.GIRAFFE_PLATFORM,
                                OWItems.WHALE_PLATFORM,
                                OWItems.BOXING_GLOVES);
                    }).build());

    public static final DeferredHolder<CreativeModeTab, CreativeModeTab> EQUIPMENT_TAB = CREATIVE_MODE_TABS.register("equipment",
            () -> CreativeModeTab.builder()
                    .icon(() -> new ItemStack(OWItems.PRIMITIVE_SPEAR.get()))
                    .title(Component.translatable("creativetab.ow.equipment"))
                    .withTabsBefore(SADDLES_TAB.getKey())
                    .displayItems((parameters, output) -> {
                        add(output,
                                OWItems.PRIMITIVE_SPEAR,
                                OWItems.PRIMITIVE_BOOMERANG,
                                OWItems.PRIMITIVE_ELECTRIC_MACE,
                                OWItems.PRIMITIVE_HAMMER,
                                OWItems.REPTILIAN_DAGGER,
                                OWItems.PRIMITIVE_SICKLE,
                                OWItems.MANTIS_SICKLE,
                                OWItems.DOUBLE_MANTIS_BLADE,
                                OWItems.JADE_SWORD,
                                OWItems.RUBY_SWORD);

                        add(output,
                                OWItems.PRIMITIVE_SLINGSHOT,
                                OWItems.IVORY_BOW,
                                OWItems.MAYA_BLOWPIPE,
                                OWItems.SYRINGE_RIFLE,
                                OWItems.SYRINGE_RIFLE_SPY_GLASS,
                                OWItems.WOODEN_STINGER,
                                OWItems.TRANQUILIZER_WOODEN_STINGER,
                                OWItems.TRANQUILIZER_DART,
                                OWItems.CONCENTRATED_TRANQUILIZER_DART,
                                OWItems.TRANQUILIZER_ARROW,
                                OWItems.VENOMOUS_ARROW,
                                OWItems.EMPTY_SYRINGE,
                                OWBlocks.BEAR_TRAP);

                        add(output,
                                OWItems.JADE_SHOVEL,
                                OWItems.JADE_PICKAXE,
                                OWItems.JADE_AXE,
                                OWItems.JADE_HOE,
                                OWItems.RUBY_SHOVEL,
                                OWItems.RUBY_PICKAXE,
                                OWItems.RUBY_AXE,
                                OWItems.RUBY_HOE);

                        add(output,
                                OWItems.CAMOUFLAGE_HELMET,
                                OWItems.CAMOUFLAGE_CHESTPLATE,
                                OWItems.CAMOUFLAGE_LEGGINGS,
                                OWItems.CAMOUFLAGE_BOOTS,
                                OWItems.CHITIN_HELMET,
                                OWItems.CHITIN_CHESTPLATE,
                                OWItems.CHITIN_LEGGINGS,
                                OWItems.CHITIN_BOOTS,
                                OWItems.JADE_HELMET,
                                OWItems.JADE_CHESTPLATE,
                                OWItems.JADE_LEGGINGS,
                                OWItems.JADE_BOOTS,
                                OWItems.PRIMITIVE_DIVING_HELMET,
                                OWItems.PRIMITIVE_DIVING_CHESTPLATE,
                                OWItems.PRIMITIVE_DIVING_LEGGINGS,
                                OWItems.PRIMITIVE_DIVING_BOOTS,
                                OWItems.SHARK_FLIPPERS);

                        add(output,
                                OWItems.REPTILIAN_SHIELD,
                                OWItems.CONDOR_GLIDER,
                                OWItems.ROYAL_HORN);

                        add(output,
                                OWItems.SEABUG,
                                OWItems.SEABUG_COCKPIT,
                                OWItems.SEABUG_HULL,
                                OWItems.SEABUG_PORTHOLE,
                                OWItems.BATTERY);

                        add(output,
                                OWItems.HULL_REINFORCEMENT_MODULE_1,
                                OWItems.HULL_REINFORCEMENT_MODULE_2,
                                OWItems.SILENT_LIGHTS_MODULE,
                                OWItems.LONG_RANGE_LIGHTS_MODULE,
                                OWItems.ELECTRIC_INSULATION_MODULE,
                                OWItems.POWER_SAVER_MODULE,
                                OWItems.RECHARGE_TURBINE_MODULE,
                                OWItems.AUTO_REPAIR_MODULE,
                                OWItems.RACING_PROPELLER_MODULE,
                                OWItems.LIGHT_DECOY_MODULE,
                                OWItems.EMERGENCY_EJECTION_MODULE,
                                OWItems.SILENT_ENGINE_MODULE,
                                OWItems.SONAR_MODULE,
                                OWItems.INK_CLOUD_MODULE,
                                OWItems.EXTENDED_HOLD_MODULE,
                                OWItems.CHARGING_STATION_MODULE,
                                OWItems.OXYGEN_HALO_MODULE,
                                OWItems.MOTHER_BEACON_MODULE,
                                OWItems.CAPACITOR_MODULE,
                                OWItems.DOUBLE_JUMP_MODULE,
                                OWItems.VERSATILITY_MODULE,
                                OWItems.AUXILIARY_TANK_MODULE,
                                OWItems.HEAVY_SOLES_MODULE,
                                OWItems.TERRAIN_SCANNER_MODULE,
                                OWItems.SEATITAN_BASIC_ARM,
                                OWItems.SEATITAN_ANCHOR_ARM,
                                OWItems.SEATITAN_TRANQUILIZER_ARM,
                                OWItems.SEATITAN_DRILL_ARM,
                                OWItems.SEATITAN_TRANQUILIZER_DART);
                    }).build());

    public static final DeferredHolder<CreativeModeTab, CreativeModeTab> RESOURCES_TAB = CREATIVE_MODE_TABS.register("resources",
            () -> CreativeModeTab.builder()
                    .icon(() -> new ItemStack(OWItems.TOUCAN_BEAK.get()))
                    .title(Component.translatable("creativetab.ow.resources"))
                    .withTabsBefore(EQUIPMENT_TAB.getKey())
                    .displayItems((parameters, output) -> {
                        add(output,
                                OWItems.PLANT_FIBER,
                                OWItems.JADE,
                                OWItems.RUBY,
                                OWItems.TOPAZ);

                        add(output,
                                OWItems.TIGER_FUR,
                                OWItems.KODIAK_COAT,
                                OWItems.GIRAFFE_HIDE,
                                OWItems.THICK_LEATHER,
                                OWItems.VERY_THICK_LEATHER,
                                OWItems.CROCODILE_SCALE,
                                OWItems.CHITIN,
                                OWItems.SHARK_FIN,
                                OWItems.PEACOCK_FEATHER,
                                OWItems.CONDOR_FEATHER,
                                OWItems.TOUCAN_BEAK,
                                OWItems.PREDATOR_TOOTH,
                                OWItems.VENOMOUS_TOOTH,
                                OWItems.VENOMOUS_GLANDS,
                                OWItems.BOA_TONG,
                                OWItems.MANTIS_ARM,
                                OWItems.TARANTULA_LEG,
                                OWItems.MOOSE_ANTLER,
                                OWItems.GIANT_BONE,
                                OWItems.LION_HEART,
                                OWItems.FENNEC_EAR,
                                OWItems.KANGAROO_FOOT,
                                OWItems.TUSK,
                                OWItems.COLOSSAL_SQUID_EYE,
                                OWItems.MOLE_CLAW,
                                OWItems.CASSOWARY_SPUR,
                                OWItems.HOOKED_TENTACLE,
                                OWItems.HAMMERHEAD_SHARK_HEAD,
                                OWItems.LION_FUR,
                                OWItems.SCAVENGER_BEAK,
                                OWItems.KERATIN,
                                OWItems.MANTIS_WING,
                                OWItems.ORCA_FIN,
                                OWItems.PRIMATE_HAND,
                                OWItems.MANTA_STING,
                                OWItems.FELINE_CLAW,
                                OWItems.BOA_SHED,
                                OWItems.CHAMELEON_ESSENCE,
                                OWItems.PORCUPINE_QUILL,
                                OWItems.SPIDER_CRAB_CLAW,
                                OWItems.SQUIRREL_HIDE,
                                OWItems.CENTIPEDE_CARAPACE,
                                OWItems.CHAMELEON_TONGUE,
                                OWItems.FLAMINGO_FEATHER,
                                OWItems.SCORPION_CLAW,
                                OWItems.SCORPION_STINGER,
                                OWItems.BATHYNOMUS_SHELL,
                                OWItems.OWL_EYE,
                                OWItems.WHALE_GREASE,
                                OWItems.ANGLERFISH_LANTERN,
                                OWItems.STINGING_FILAMENT,
                                OWItems.BIOLUMINESCENT_JELLY);

                        add(output,
                                OWItems.SAVAGE_BERRIES,
                                OWItems.ALPINE_BERRIES,
                                OWItems.BAOBAB_FRUIT,
                                OWItems.DRAGON_FRUIT,
                                OWItems.OPEN_DRAGON_FRUIT,
                                OWItems.MANGO,
                                OWItems.DATES);
                        for (BananaItem.Ripeness ripeness : BananaItem.Ripeness.values()) {
                            output.accept(BananaItem.withRipeness(new ItemStack(OWItems.BANANA.get()), ripeness));
                        }

                        add(output,
                                OWItems.RAW_BOA,
                                OWItems.COOKED_BOA,
                                OWItems.RAW_KODIAK,
                                OWItems.COOKED_KODIAK,
                                OWItems.RAW_PEACOCK,
                                OWItems.COOKED_PEACOCK,
                                OWItems.RAW_TIGER,
                                OWItems.COOKED_TIGER,
                                OWItems.RAW_ELEPHANT,
                                OWItems.COOKED_ELEPHANT,
                                OWItems.RAW_GIRAFFE,
                                OWItems.COOKED_GIRAFFE,
                                OWItems.RAW_HYENA,
                                OWItems.COOKED_HYENA,
                                OWItems.RAW_KANGAROO,
                                OWItems.COOKED_KANGAROO,
                                OWItems.RAW_RHINOCEROS,
                                OWItems.COOKED_RHINOCEROS,
                                OWItems.RAW_LION,
                                OWItems.COOKED_LION,
                                OWItems.RAW_GORILLA,
                                OWItems.COOKED_GORILLA,
                                OWItems.RAW_ORANGUTAN,
                                OWItems.COOKED_ORANGUTAN,
                                OWItems.RAW_RED_PANDA,
                                OWItems.COOKED_RED_PANDA,
                                OWItems.RAW_SLOTH,
                                OWItems.COOKED_SLOTH,
                                OWItems.RAW_MOLE,
                                OWItems.COOKED_MOLE,
                                OWItems.RAW_FENNEC,
                                OWItems.COOKED_FENNEC,
                                OWItems.RAW_HIPPOPOTAMUS,
                                OWItems.COOKED_HIPPOPOTAMUS,
                                OWItems.RAW_CROCODILE,
                                OWItems.COOKED_CROCODILE,
                                OWItems.RAW_KOMODO_DRAGON,
                                OWItems.COOKED_KOMODO_DRAGON,
                                OWItems.RAW_CHAMELEON,
                                OWItems.COOKED_CHAMELEON,
                                OWItems.RAW_PRAYING_MANTIS,
                                OWItems.COOKED_PRAYING_MANTIS,
                                OWItems.RAW_CASSOWARY,
                                OWItems.COOKED_CASSOWARY,
                                OWItems.RAW_CONDOR,
                                OWItems.COOKED_CONDOR,
                                OWItems.RAW_VULTURE,
                                OWItems.COOKED_VULTURE,
                                OWItems.RAW_TOUCAN,
                                OWItems.COOKED_TOUCAN,
                                OWItems.RAW_WALRUS,
                                OWItems.COOKED_WALRUS,
                                OWItems.RAW_ORCA,
                                OWItems.COOKED_ORCA,
                                OWItems.RAW_WHALE,
                                OWItems.COOKED_WHALE,
                                OWItems.RAW_COLOSSAL_SQUID,
                                OWItems.COOKED_COLOSSAL_SQUID,
                                OWItems.RAW_HAMMERHEAD_SHARK,
                                OWItems.COOKED_HAMMERHEAD_SHARK,
                                OWItems.RAW_MANTA,
                                OWItems.COOKED_MANTA,
                                OWItems.RAW_OARFISH,
                                OWItems.COOKED_OARFISH);
                    }).build());

    public static final DeferredHolder<CreativeModeTab, CreativeModeTab> BLOCKS_TAB = CREATIVE_MODE_TABS.register("blocks",
            () -> CreativeModeTab.builder()
                    .icon(() -> new ItemStack(OWBlocks.REDWOOD_LOG.get()))
                    .title(Component.translatable("creativetab.ow.blocks"))
                    .withTabsBefore(RESOURCES_TAB.getKey())
                    .displayItems((parameters, output) -> {
                        add(output,
                                OWBlocks.JADE_ORE,
                                OWBlocks.DEEPSLATE_JADE_ORE,
                                OWBlocks.RUBY_ORE,
                                OWBlocks.DEEPSLATE_RUBY_ORE,
                                OWBlocks.TOPAZ_ORE,
                                OWBlocks.DEEPSLATE_TOPAZ_ORE);

                        add(output,
                                OWBlocks.REDWOOD_LOG,
                                OWBlocks.REDWOOD_WOOD,
                                OWBlocks.STRIPPED_REDWOOD_LOG,
                                OWBlocks.STRIPPED_REDWOOD_WOOD,
                                OWBlocks.REDWOOD_PLANKS,
                                OWBlocks.REDWOOD_STAIRS,
                                OWBlocks.REDWOOD_SLAB,
                                OWBlocks.REDWOOD_FENCE,
                                OWBlocks.REDWOOD_FENCE_GATE,
                                OWBlocks.REDWOOD_DOOR,
                                OWBlocks.REDWOOD_TRAPDOOR,
                                OWBlocks.REDWOOD_PRESSURE_PLATE,
                                OWBlocks.REDWOOD_BUTTON,
                                OWItems.REDWOOD_SIGN,
                                OWItems.REDWOOD_HANGING_SIGN,
                                OWItems.REDWOOD_BOAT,
                                OWItems.REDWOOD_CHEST_BOAT,
                                OWBlocks.REDWOOD_LEAVES,
                                OWBlocks.REDWOOD_SAPLING);

                        add(output,
                                OWBlocks.EBONY_LOG,
                                OWBlocks.EBONY_WOOD,
                                OWBlocks.STRIPPED_EBONY_LOG,
                                OWBlocks.STRIPPED_EBONY_WOOD,
                                OWBlocks.EBONY_PLANKS,
                                OWBlocks.EBONY_STAIRS,
                                OWBlocks.EBONY_SLAB,
                                OWBlocks.EBONY_FENCE,
                                OWBlocks.EBONY_FENCE_GATE,
                                OWBlocks.EBONY_DOOR,
                                OWBlocks.EBONY_TRAPDOOR,
                                OWBlocks.EBONY_PRESSURE_PLATE,
                                OWBlocks.EBONY_BUTTON,
                                OWItems.EBONY_SIGN,
                                OWItems.EBONY_HANGING_SIGN,
                                OWItems.EBONY_BOAT,
                                OWItems.EBONY_CHEST_BOAT,
                                OWBlocks.EBONY_LEAVES,
                                OWBlocks.EBONY_SAPLING);

                        add(output,
                                OWBlocks.CYPRESS_LOG,
                                OWBlocks.CYPRESS_WOOD,
                                OWBlocks.STRIPPED_CYPRESS_LOG,
                                OWBlocks.STRIPPED_CYPRESS_WOOD,
                                OWBlocks.CYPRESS_PLANKS,
                                OWBlocks.CYPRESS_STAIRS,
                                OWBlocks.CYPRESS_SLAB,
                                OWBlocks.CYPRESS_FENCE,
                                OWBlocks.CYPRESS_FENCE_GATE,
                                OWBlocks.CYPRESS_DOOR,
                                OWBlocks.CYPRESS_TRAPDOOR,
                                OWBlocks.CYPRESS_PRESSURE_PLATE,
                                OWBlocks.CYPRESS_BUTTON,
                                OWItems.CYPRESS_SIGN,
                                OWItems.CYPRESS_HANGING_SIGN,
                                OWItems.CYPRESS_BOAT,
                                OWItems.CYPRESS_CHEST_BOAT,
                                OWBlocks.CYPRESS_LEAVES,
                                OWBlocks.CYPRESS_SAPLING);

                        add(output,
                                OWBlocks.BAOBAB_LOG,
                                OWBlocks.BAOBAB_WOOD,
                                OWBlocks.STRIPPED_BAOBAB_LOG,
                                OWBlocks.STRIPPED_BAOBAB_WOOD,
                                OWBlocks.BAOBAB_PLANKS,
                                OWBlocks.BAOBAB_STAIRS,
                                OWBlocks.BAOBAB_SLAB,
                                OWBlocks.BAOBAB_FENCE,
                                OWBlocks.BAOBAB_FENCE_GATE,
                                OWBlocks.BAOBAB_DOOR,
                                OWBlocks.BAOBAB_TRAPDOOR,
                                OWBlocks.BAOBAB_PRESSURE_PLATE,
                                OWBlocks.BAOBAB_BUTTON,
                                OWItems.BAOBAB_SIGN,
                                OWItems.BAOBAB_HANGING_SIGN,
                                OWItems.BAOBAB_BOAT,
                                OWItems.BAOBAB_CHEST_BOAT,
                                OWBlocks.BAOBAB_LEAVES,
                                OWBlocks.BAOBAB_SAPLING);

                        add(output,
                                OWBlocks.PINE_LOG,
                                OWBlocks.PINE_WOOD,
                                OWBlocks.STRIPPED_PINE_LOG,
                                OWBlocks.STRIPPED_PINE_WOOD,
                                OWBlocks.PINE_PLANKS,
                                OWBlocks.PINE_STAIRS,
                                OWBlocks.PINE_SLAB,
                                OWBlocks.PINE_FENCE,
                                OWBlocks.PINE_FENCE_GATE,
                                OWBlocks.PINE_DOOR,
                                OWBlocks.PINE_TRAPDOOR,
                                OWBlocks.PINE_PRESSURE_PLATE,
                                OWBlocks.PINE_BUTTON,
                                OWItems.PINE_SIGN,
                                OWItems.PINE_HANGING_SIGN,
                                OWItems.PINE_BOAT,
                                OWItems.PINE_CHEST_BOAT,
                                OWBlocks.PINE_LEAVES,
                                OWBlocks.PINE_SAPLING);

                        add(output,
                                OWBlocks.LARCH_LOG,
                                OWBlocks.LARCH_WOOD,
                                OWBlocks.STRIPPED_LARCH_LOG,
                                OWBlocks.STRIPPED_LARCH_WOOD,
                                OWBlocks.LARCH_PLANKS,
                                OWBlocks.LARCH_STAIRS,
                                OWBlocks.LARCH_SLAB,
                                OWBlocks.LARCH_FENCE,
                                OWBlocks.LARCH_FENCE_GATE,
                                OWBlocks.LARCH_DOOR,
                                OWBlocks.LARCH_TRAPDOOR,
                                OWBlocks.LARCH_PRESSURE_PLATE,
                                OWBlocks.LARCH_BUTTON,
                                OWItems.LARCH_SIGN,
                                OWItems.LARCH_HANGING_SIGN,
                                OWItems.LARCH_BOAT,
                                OWItems.LARCH_CHEST_BOAT,
                                OWBlocks.LARCH_LEAVES,
                                OWBlocks.LARCH_SAPLING);

                        add(output,
                                OWBlocks.PALM_LOG,
                                OWBlocks.PALM_WOOD,
                                OWBlocks.STRIPPED_PALM_LOG,
                                OWBlocks.STRIPPED_PALM_WOOD,
                                OWBlocks.PALM_PLANKS,
                                OWBlocks.PALM_STAIRS,
                                OWBlocks.PALM_SLAB,
                                OWBlocks.PALM_FENCE,
                                OWBlocks.PALM_FENCE_GATE,
                                OWBlocks.PALM_DOOR,
                                OWBlocks.PALM_TRAPDOOR,
                                OWBlocks.PALM_PRESSURE_PLATE,
                                OWBlocks.PALM_BUTTON,
                                OWItems.PALM_SIGN,
                                OWItems.PALM_HANGING_SIGN,
                                OWItems.PALM_BOAT,
                                OWItems.PALM_CHEST_BOAT,
                                OWBlocks.PALM_LEAVES,
                                OWBlocks.PALM_SAPLING);

                        add(output,
                                OWBlocks.WILLOW_LOG,
                                OWBlocks.WILLOW_WOOD,
                                OWBlocks.STRIPPED_WILLOW_LOG,
                                OWBlocks.STRIPPED_WILLOW_WOOD,
                                OWBlocks.WILLOW_PLANKS,
                                OWBlocks.WILLOW_STAIRS,
                                OWBlocks.WILLOW_SLAB,
                                OWBlocks.WILLOW_FENCE,
                                OWBlocks.WILLOW_FENCE_GATE,
                                OWBlocks.WILLOW_DOOR,
                                OWBlocks.WILLOW_TRAPDOOR,
                                OWBlocks.WILLOW_PRESSURE_PLATE,
                                OWBlocks.WILLOW_BUTTON,
                                OWItems.WILLOW_SIGN,
                                OWItems.WILLOW_HANGING_SIGN,
                                OWItems.WILLOW_BOAT,
                                OWItems.WILLOW_CHEST_BOAT,
                                OWBlocks.WILLOW_LEAVES,
                                OWBlocks.WILLOW_SAPLING);

                        add(output,
                                OWBlocks.SCARIFIED_OAK_LOG,
                                OWBlocks.SCARIFIED_DARK_OAK_LOG,
                                OWBlocks.SCARIFIED_SPRUCE_LOG,
                                OWBlocks.SCARIFIED_MANGROVE_LOG,
                                OWBlocks.SCARIFIED_CHERRY_LOG,
                                OWBlocks.SCARIFIED_BIRCH_LOG,
                                OWBlocks.SCARIFIED_ACACIA_LOG,
                                OWBlocks.SCARIFIED_JUNGLE_LOG);

                        add(output,
                                OWBlocks.LAVENDER,
                                OWBlocks.CAMELLIA,
                                OWBlocks.REED,
                                OWBlocks.GLOWING_KELP,
                                OWBlocks.RED_ALGAE,
                                OWBlocks.PURPLE_ALGAE,
                                OWItems.LAVENDER_BOUQUET);

                        add(output,
                                OWBlocks.TEDDY_BEAR,
                                OWBlocks.ANIMAL_CARCASS,
                                OWBlocks.MEAT_BLOCK,
                                OWBlocks.COOKED_MEAT_BLOCK,
                                OWBlocks.IVORY_BLOCK,
                                OWBlocks.SMOOTH_IVORY,
                                OWBlocks.SMOOTH_IVORY_STAIRS,
                                OWBlocks.SMOOTH_IVORY_SLAB,
                                OWBlocks.IVORY_BRICKS,
                                OWBlocks.IVORY_BRICK_STAIRS,
                                OWBlocks.IVORY_BRICK_SLAB,
                                OWBlocks.IVORY_PILLAR,
                                OWBlocks.CHISELED_IVORY_BLOCK,
                                OWBlocks.IVORY_FRIEZE,
                                OWItems.PLANT_EMPRESS_MUSIC_DISC);
                    }).build());
}
