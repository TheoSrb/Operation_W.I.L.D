package net.tiew.operationWild.item;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.*;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.tiew.operationWild.entity.misc.SeaTitanArm;
import net.tiew.operationWild.entity.misc.SubmarineModule;
import net.tiew.operationWild.OperationWild;
import net.tiew.operationWild.OperationWild;
import net.tiew.operationWild.block.OWBlocks;
import net.tiew.operationWild.entity.OWEntityRegistry;
import net.tiew.operationWild.item.custom.*;
import net.tiew.operationWild.item.custom.projectile.TranquilizerArrowItem;
import net.tiew.operationWild.item.custom.projectile.TranquilizerDartItem;
import net.tiew.operationWild.item.custom.projectile.TranquilizerWoodenStingerItem;
import net.tiew.operationWild.item.custom.projectile.VenomousArrowItem;
import net.tiew.operationWild.item.custom.projectile.WoodenStingerItem;
import net.tiew.operationWild.sound.OWSounds;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.Item;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.common.DeferredSpawnEggItem;

public class OWItems {
    public static final DeferredRegister<Item> ITEMS = DeferredRegister.create(BuiltInRegistries.ITEM, OperationWild.MOD_ID);





    public static final DeferredHolder<Item, Item> EMPTY_SYRINGE = ITEMS.register("empty_syringe", () -> new SyringeItem(new Item.Properties().stacksTo(16)));
    public static final DeferredHolder<Item, Item> BLOODY_SYRINGE = ITEMS.register("bloody_syringe", () -> new BloodyShyringeItem(new Item.Properties().stacksTo(1)));


    public static final DeferredHolder<Item, Item> MEDAL_0 = ITEMS.register("medal_0", () -> new Item(new Item.Properties()));
    public static final DeferredHolder<Item, Item> MEDAL_1 = ITEMS.register("medal_1", () -> new Item(new Item.Properties()));
    public static final DeferredHolder<Item, Item> MEDAL_2 = ITEMS.register("medal_2", () -> new Item(new Item.Properties()));
    public static final DeferredHolder<Item, Item> MEDAL_3 = ITEMS.register("medal_3", () -> new Item(new Item.Properties()));


    public static final DeferredHolder<Item, Item> SHIPYARD_BLUEPRINT = ITEMS.register("shipyard_blueprint", () -> new Item(new Item.Properties().stacksTo(1).rarity(Rarity.RARE)));
    public static final DeferredHolder<Item, Item> SEAWRAITH_BLUEPRINT = ITEMS.register("seawraith_blueprint", () -> new net.tiew.operationWild.item.custom.SubmarinePlanItem(() -> net.tiew.operationWild.entity.OWEntityRegistry.SEAWRAITH.get(), new Item.Properties().stacksTo(1).rarity(Rarity.EPIC)));
    public static final DeferredHolder<Item, Item> SEATITAN_BLUEPRINT = ITEMS.register("seatitan_blueprint", () -> new net.tiew.operationWild.item.custom.SubmarinePlanItem(() -> net.tiew.operationWild.entity.OWEntityRegistry.SEATITAN.get(), new Item.Properties().stacksTo(1).rarity(Rarity.EPIC)));
    public static final DeferredHolder<Item, Item> SEABUG_COCKPIT = ITEMS.register("seabug_cockpit", () -> new Item(new Item.Properties().stacksTo(1).rarity(Rarity.RARE)));
    public static final DeferredHolder<Item, Item> SEABUG_HULL = ITEMS.register("seabug_hull", () -> new Item(new Item.Properties().stacksTo(1).rarity(Rarity.RARE)));
    public static final DeferredHolder<Item, Item> SEABUG_PORTHOLE = ITEMS.register("seabug_porthole", () -> new Item(new Item.Properties().stacksTo(1).rarity(Rarity.RARE)));

    public static final DeferredHolder<Item, Item> SEABUG = ITEMS.register("seabug", () -> new net.tiew.operationWild.item.custom.SubmarineItem(() -> net.tiew.operationWild.entity.OWEntityRegistry.SEABUG.get(), new Item.Properties().stacksTo(1).rarity(Rarity.EPIC)));





    public static final DeferredHolder<Item, Item> PLANT_FIBER = ITEMS.register("plant_fiber", () -> new Item(new Item.Properties()));

    public static final DeferredHolder<Item, Item> LAVENDER_BOUQUET = ITEMS.register("lavender_bouquet", () -> new Item(new Item.Properties()));

    public static final DeferredHolder<Item, Item> JADE = ITEMS.register("jade", () -> new Item(new Item.Properties()));
    public static final DeferredHolder<Item, Item> RUBY = ITEMS.register("ruby", () -> new Item(new Item.Properties()));


    public static final DeferredHolder<Item, Item> BATTERY = ITEMS.register("battery", () -> new Item(new Item.Properties().stacksTo(16).durability(100)));
    public static final DeferredHolder<Item, Item> HULL_REINFORCEMENT_MODULE_1 = ITEMS.register("hull_reinforcement_module_1", () -> new SubmarineModuleItem(SubmarineModule.HULL_REINFORCEMENT_1, new Item.Properties().stacksTo(1)));
    public static final DeferredHolder<Item, Item> HULL_REINFORCEMENT_MODULE_2 = ITEMS.register("hull_reinforcement_module_2", () -> new SubmarineModuleItem(SubmarineModule.HULL_REINFORCEMENT_2, new Item.Properties().stacksTo(1)));
    public static final DeferredHolder<Item, Item> ELECTRIC_INSULATION_MODULE = ITEMS.register("electric_insulation_module", () -> new SubmarineModuleItem(SubmarineModule.ELECTRIC_INSULATION, new Item.Properties().stacksTo(1)));
    public static final DeferredHolder<Item, Item> POWER_SAVER_MODULE = ITEMS.register("power_saver_module", () -> new SubmarineModuleItem(SubmarineModule.POWER_SAVER, new Item.Properties().stacksTo(1)));
    public static final DeferredHolder<Item, Item> RECHARGE_TURBINE_MODULE = ITEMS.register("recharge_turbine_module", () -> new SubmarineModuleItem(SubmarineModule.RECHARGE_TURBINE, new Item.Properties().stacksTo(1)));
    public static final DeferredHolder<Item, Item> AUTO_REPAIR_MODULE = ITEMS.register("auto_repair_module", () -> new SubmarineModuleItem(SubmarineModule.AUTO_REPAIR, new Item.Properties().stacksTo(1)));
    public static final DeferredHolder<Item, Item> LONG_RANGE_LIGHTS_MODULE = ITEMS.register("long_range_lights_module", () -> new SubmarineModuleItem(SubmarineModule.LONG_RANGE_LIGHTS, new Item.Properties().stacksTo(1)));
    public static final DeferredHolder<Item, Item> SILENT_LIGHTS_MODULE = ITEMS.register("silent_lights_module", () -> new SubmarineModuleItem(SubmarineModule.SILENT_LIGHTS, new Item.Properties().stacksTo(1)));
    public static final DeferredHolder<Item, Item> STEAM_PURGE_MODULE = ITEMS.register("steam_purge_module", () -> new SubmarineModuleItem(SubmarineModule.STEAM_PURGE, new Item.Properties().stacksTo(1)));
    public static final DeferredHolder<Item, Item> RACING_PROPELLER_MODULE = ITEMS.register("racing_propeller_module", () -> new SubmarineModuleItem(SubmarineModule.RACING_PROPELLER, new Item.Properties().stacksTo(1)));
    public static final DeferredHolder<Item, Item> LIGHT_DECOY_MODULE = ITEMS.register("light_decoy_module", () -> new SubmarineModuleItem(SubmarineModule.LIGHT_DECOY, new Item.Properties().stacksTo(1)));
    public static final DeferredHolder<Item, Item> EMERGENCY_EJECTION_MODULE = ITEMS.register("emergency_ejection_module", () -> new SubmarineModuleItem(SubmarineModule.EMERGENCY_EJECTION, new Item.Properties().stacksTo(1)));
    public static final DeferredHolder<Item, Item> SILENT_ENGINE_MODULE = ITEMS.register("silent_engine_module", () -> new SubmarineModuleItem(SubmarineModule.SILENT_ENGINE, new Item.Properties().stacksTo(1)));
    public static final DeferredHolder<Item, Item> SONAR_MODULE = ITEMS.register("sonar_module", () -> new SubmarineModuleItem(SubmarineModule.SONAR, new Item.Properties().stacksTo(1)));
    public static final DeferredHolder<Item, Item> INK_CLOUD_MODULE = ITEMS.register("ink_cloud_module", () -> new SubmarineModuleItem(SubmarineModule.INK_CLOUD, new Item.Properties().stacksTo(1)));
    public static final DeferredHolder<Item, Item> EXTENDED_HOLD_MODULE = ITEMS.register("extended_hold_module", () -> new SubmarineModuleItem(SubmarineModule.EXTENDED_HOLD, new Item.Properties().stacksTo(1)));
    public static final DeferredHolder<Item, Item> CHARGING_STATION_MODULE = ITEMS.register("charging_station_module", () -> new SubmarineModuleItem(SubmarineModule.CHARGING_STATION, new Item.Properties().stacksTo(1)));
    public static final DeferredHolder<Item, Item> OXYGEN_HALO_MODULE = ITEMS.register("oxygen_halo_module", () -> new SubmarineModuleItem(SubmarineModule.OXYGEN_HALO, new Item.Properties().stacksTo(1)));
    public static final DeferredHolder<Item, Item> MOTHER_BEACON_MODULE = ITEMS.register("mother_beacon_module", () -> new SubmarineModuleItem(SubmarineModule.MOTHER_BEACON, new Item.Properties().stacksTo(1)));
    public static final DeferredHolder<Item, Item> HEAVY_SOLES_MODULE = ITEMS.register("heavy_soles_module", () -> new SubmarineModuleItem(SubmarineModule.HEAVY_SOLES, new Item.Properties().stacksTo(1)));
    public static final DeferredHolder<Item, Item> CAPACITOR_MODULE = ITEMS.register("capacitor_module", () -> new SubmarineModuleItem(SubmarineModule.CAPACITOR, new Item.Properties().stacksTo(1)));
    public static final DeferredHolder<Item, Item> DOUBLE_JUMP_MODULE = ITEMS.register("double_jump_module", () -> new SubmarineModuleItem(SubmarineModule.DOUBLE_JUMP, new Item.Properties().stacksTo(1)));
    public static final DeferredHolder<Item, Item> VERSATILITY_MODULE = ITEMS.register("versatility_module", () -> new SubmarineModuleItem(SubmarineModule.VERSATILITY, new Item.Properties().stacksTo(1)));
    public static final DeferredHolder<Item, Item> AUXILIARY_TANK_MODULE = ITEMS.register("auxiliary_tank_module", () -> new SubmarineModuleItem(SubmarineModule.AUXILIARY_TANK, new Item.Properties().stacksTo(1)));
    public static final DeferredHolder<Item, Item> UPGRADE_SCHEMATIC = ITEMS.register("upgrade_schematic", () -> new net.tiew.operationWild.item.custom.UpgradeSchematicItem(new Item.Properties().stacksTo(16)));
    public static final DeferredHolder<Item, Item> ADVENTURER_NOTE = ITEMS.register("adventurer_note", () -> new net.tiew.operationWild.note.AdventurerNoteItem(OWBlocks.ADVENTURER_NOTE.get(), new Item.Properties().stacksTo(1)));
    public static final DeferredHolder<Item, Item> SEATITAN_BASIC_ARM = ITEMS.register("seatitan_basic_arm", () -> new SeaTitanArmItem(SeaTitanArm.BASIC, new Item.Properties().stacksTo(1)));
    public static final DeferredHolder<Item, Item> SEATITAN_ANCHOR_ARM = ITEMS.register("seatitan_anchor_arm", () -> new SeaTitanArmItem(SeaTitanArm.ANCHOR, new Item.Properties().stacksTo(1)));
    public static final DeferredHolder<Item, Item> SEATITAN_TRANQUILIZER_ARM = ITEMS.register("seatitan_tranquilizer_arm", () -> new SeaTitanArmItem(SeaTitanArm.TRANQUILIZER, new Item.Properties().stacksTo(1)));
    public static final DeferredHolder<Item, Item> SEATITAN_DRILL_ARM = ITEMS.register("seatitan_drill_arm", () -> new SeaTitanArmItem(SeaTitanArm.DRILL, new Item.Properties().stacksTo(1)));
    public static final DeferredHolder<Item, Item> SEATITAN_SHIELD_ARM = ITEMS.register("seatitan_shield_arm", () -> new SeaTitanArmItem(SeaTitanArm.SHIELD, new Item.Properties().stacksTo(1)));
    public static final DeferredHolder<Item, Item> SEATITAN_PULSE_ARM = ITEMS.register("seatitan_pulse_arm", () -> new SeaTitanArmItem(SeaTitanArm.PULSE, new Item.Properties().stacksTo(1)));
    public static final DeferredHolder<Item, Item> SEATITAN_RIVETER_ARM = ITEMS.register("seatitan_riveter_arm", () -> new SeaTitanArmItem(SeaTitanArm.RIVETER, new Item.Properties().stacksTo(1)));
    public static final DeferredHolder<Item, Item> SEATITAN_RIVET = ITEMS.register("seatitan_rivet", () -> new Item(new Item.Properties()));
    public static final DeferredHolder<Item, Item> SEATITAN_TRANQUILIZER_DART = ITEMS.register("seatitan_tranquilizer_dart", () -> new Item(new Item.Properties()));
    public static final DeferredHolder<Item, Item> TERRAIN_SCANNER_MODULE = ITEMS.register("terrain_scanner_module", () -> new SubmarineModuleItem(SubmarineModule.TERRAIN_SCANNER, new Item.Properties().stacksTo(1)));


    public static final DeferredHolder<Item, Item> JADE_SWORD = ITEMS.register("jade_sword", () -> new SwordItem(OWToolsTiers.JADE,  new Item.Properties().attributes(SwordItem.createAttributes(OWToolsTiers.JADE, 3, -2.4f))));
    public static final DeferredHolder<Item, Item> JADE_PICKAXE = ITEMS.register("jade_pickaxe", () -> new PickaxeItem(OWToolsTiers.JADE,  new Item.Properties().attributes(PickaxeItem.createAttributes(OWToolsTiers.JADE, 1, -2.8f))));
    public static final DeferredHolder<Item, Item> JADE_AXE = ITEMS.register("jade_axe", () -> new AxeItem(OWToolsTiers.JADE,  new Item.Properties().attributes(AxeItem.createAttributes(OWToolsTiers.JADE, 6, -3.1f))));
    public static final DeferredHolder<Item, Item> JADE_SHOVEL = ITEMS.register("jade_shovel", () -> new ShovelItem(OWToolsTiers.JADE,  new Item.Properties().attributes(ShovelItem.createAttributes(OWToolsTiers.JADE, 1.5F, -3.0f))));
    public static final DeferredHolder<Item, Item> JADE_HOE = ITEMS.register("jade_hoe", () -> new HoeItem(OWToolsTiers.JADE,  new Item.Properties().attributes(HoeItem.createAttributes(OWToolsTiers.JADE, -2.0f, -1.0f))));

    public static final DeferredHolder<Item, Item> RUBY_SWORD = ITEMS.register("ruby_sword", () -> new SwordItem(OWToolsTiers.RUBY,  new Item.Properties().attributes(SwordItem.createAttributes(OWToolsTiers.RUBY, 3, -2.4f))));
    public static final DeferredHolder<Item, Item> RUBY_PICKAXE = ITEMS.register("ruby_pickaxe", () -> new PickaxeItem(OWToolsTiers.RUBY,  new Item.Properties().attributes(PickaxeItem.createAttributes(OWToolsTiers.RUBY, 1, -2.8f))));
    public static final DeferredHolder<Item, Item> RUBY_AXE = ITEMS.register("ruby_axe", () -> new AxeItem(OWToolsTiers.RUBY,  new Item.Properties().attributes(AxeItem.createAttributes(OWToolsTiers.RUBY, 5, -3.0f))));
    public static final DeferredHolder<Item, Item> RUBY_SHOVEL = ITEMS.register("ruby_shovel", () -> new ShovelItem(OWToolsTiers.RUBY,  new Item.Properties().attributes(ShovelItem.createAttributes(OWToolsTiers.RUBY, 1.5F, -3.0f))));
    public static final DeferredHolder<Item, Item> RUBY_HOE = ITEMS.register("ruby_hoe", () -> new HoeItem(OWToolsTiers.RUBY,  new Item.Properties().attributes(HoeItem.createAttributes(OWToolsTiers.RUBY, -3.0f, 0.0f))));





    public static final DeferredHolder<Item, Item> SAVAGE_BERRIES = ITEMS.register("savage_berries", () -> new ItemNameBlockItem(OWBlocks.SAVAGE_BERRY_BUSH.get(), new Item.Properties().food(OWFoodsProperties.SAVAGE_BERRIES)));
    public static final DeferredHolder<Item, Item> ALPINE_BERRIES = ITEMS.register("alpine_berries", () -> new ItemNameBlockItem(OWBlocks.ALPINE_BERRY_BUSH.get(), new Item.Properties().food(OWFoodsProperties.ALPINE_BERRIES)));
    public static final DeferredHolder<Item, Item> BAOBAB_FRUIT = ITEMS.register("baobab_fruit", () -> new Item(new Item.Properties().food(OWFoodsProperties.BAOBAB_FRUIT)));
    public static final DeferredHolder<Item, Item> DRAGON_FRUIT = ITEMS.register("dragon_fruit", () -> new ItemNameBlockItem(OWBlocks.DRAGON_FRUIT.get(), new Item.Properties().food(OWFoodsProperties.DRAGON_FRUIT)));
    public static final DeferredHolder<Item, Item> OPEN_DRAGON_FRUIT = ITEMS.register("open_dragon_fruit", () -> new Item(new Item.Properties().food(OWFoodsProperties.OPEN_DRAGON_FRUIT)));
    public static final DeferredHolder<Item, Item> MANGO = ITEMS.register("mango", () -> new Item(new Item.Properties().food(OWFoodsProperties.MANGO)));
    public static final DeferredHolder<Item, Item> BANANA = ITEMS.register("banana", () -> new net.tiew.operationWild.item.custom.BananaItem(new Item.Properties().food(OWFoodsProperties.GREEN_BANANA)));




    public static final DeferredHolder<Item, Item> PLANT_EMPRESS_MUSIC_DISC = ITEMS.register("plant_empress_music_disc", () -> new Item(new Item.Properties().jukeboxPlayable(OWSounds.PLANT_EMPRESS_THEME_LITE_KEY).stacksTo(1).rarity(Rarity.RARE)));




    // Mob Loots
    public static final DeferredHolder<Item, Item> TIGER_FUR = ITEMS.register("tiger_fur", () -> new Item(new Item.Properties()));
    public static final DeferredHolder<Item, Item> BOA_TONG = ITEMS.register("boa_tong", () -> new Item(new Item.Properties()));
    public static final DeferredHolder<Item, Item> PREDATOR_TOOTH = ITEMS.register("predator_tooth", () -> new Item(new Item.Properties()));
    public static final DeferredHolder<Item, Item> RUNE_JAGUAR = ITEMS.register("rune_jaguar", () -> new Item(new Item.Properties().stacksTo(1).fireResistant().rarity(net.minecraft.world.item.Rarity.RARE)));
    public static final DeferredHolder<Item, Item> RUNE_SERPENT = ITEMS.register("rune_serpent", () -> new Item(new Item.Properties().stacksTo(1).fireResistant().rarity(net.minecraft.world.item.Rarity.RARE)));
    public static final DeferredHolder<Item, Item> OBSIDIAN_TEAR = ITEMS.register("obsidian_tear", () -> new Item(new Item.Properties().stacksTo(1).fireResistant().rarity(net.minecraft.world.item.Rarity.EPIC)));
    public static final DeferredHolder<Item, Item> VENOMOUS_TOOTH = ITEMS.register("venomous_tooth", () -> new Item(new Item.Properties()));
    public static final DeferredHolder<Item, Item> VENOMOUS_GLANDS = ITEMS.register("venomous_glands", () -> new Item(new Item.Properties()));
    public static final DeferredHolder<Item, Item> PEACOCK_FEATHER = ITEMS.register("peacock_feather", () -> new Item(new Item.Properties()));
    public static final DeferredHolder<Item, Item> SHARK_FIN = ITEMS.register("shark_fin", () -> new Item(new Item.Properties()));
    public static final DeferredHolder<Item, Item> HOOKED_TENTACLE = ITEMS.register("hooked_tentacle", () -> new Item(new Item.Properties()));
    public static final DeferredHolder<Item, Item> HAMMERHEAD_SHARK_HEAD = ITEMS.register("hammerhead_shark_head", () -> new Item(new Item.Properties()));
    public static final DeferredHolder<Item, Item> LION_FUR = ITEMS.register("lion_fur", () -> new Item(new Item.Properties()));
    public static final DeferredHolder<Item, Item> SCAVENGER_BEAK = ITEMS.register("scavenger_beak", () -> new Item(new Item.Properties()));
    public static final DeferredHolder<Item, Item> KERATIN = ITEMS.register("keratin", () -> new Item(new Item.Properties()));
    public static final DeferredHolder<Item, Item> MANTIS_WING = ITEMS.register("mantis_wing", () -> new Item(new Item.Properties()));
    public static final DeferredHolder<Item, Item> ORCA_FIN = ITEMS.register("orca_fin", () -> new Item(new Item.Properties()));
    public static final DeferredHolder<Item, Item> PRIMATE_HAND = ITEMS.register("primate_hand", () -> new Item(new Item.Properties()));
    public static final DeferredHolder<Item, Item> MANTA_STING = ITEMS.register("manta_sting", () -> new Item(new Item.Properties()));
    public static final DeferredHolder<Item, Item> FELINE_CLAW = ITEMS.register("feline_claw", () -> new Item(new Item.Properties()));
    public static final DeferredHolder<Item, Item> BEAVER_TOOTH = ITEMS.register("beaver_tooth", () -> new Item(new Item.Properties()));
    public static final DeferredHolder<Item, Item> BOA_SHED = ITEMS.register("boa_shed", () -> new Item(new Item.Properties()));
    public static final DeferredHolder<Item, Item> CHAMELEON_ESSENCE = ITEMS.register("chameleon_essence", () -> new Item(new Item.Properties()));
    public static final DeferredHolder<Item, Item> PORCUPINE_QUILL = ITEMS.register("porcupine_quill", () -> new Item(new Item.Properties()));
    public static final DeferredHolder<Item, Item> SPIDER_CRAB_CLAW = ITEMS.register("spider_crab_claw", () -> new Item(new Item.Properties()));
    public static final DeferredHolder<Item, Item> SQUIRREL_HIDE = ITEMS.register("squirrel_hide", () -> new Item(new Item.Properties()));
    public static final DeferredHolder<Item, Item> CENTIPEDE_CARAPACE = ITEMS.register("centipede_carapace", () -> new Item(new Item.Properties()));
    public static final DeferredHolder<Item, Item> CHAMELEON_TONGUE = ITEMS.register("chameleon_tongue", () -> new Item(new Item.Properties()));
    public static final DeferredHolder<Item, Item> FLAMINGO_FEATHER = ITEMS.register("flamingo_feather", () -> new Item(new Item.Properties()));
    public static final DeferredHolder<Item, Item> SCORPION_CLAW = ITEMS.register("scorpion_claw", () -> new Item(new Item.Properties()));
    public static final DeferredHolder<Item, Item> SCORPION_STINGER = ITEMS.register("scorpion_stinger", () -> new Item(new Item.Properties()));
    public static final DeferredHolder<Item, Item> BATHYNOMUS_SHELL = ITEMS.register("bathynomus_shell", () -> new Item(new Item.Properties()));
    public static final DeferredHolder<Item, Item> OWL_EYE = ITEMS.register("owl_eye", () -> new Item(new Item.Properties()));
    public static final DeferredHolder<Item, Item> STINGING_FILAMENT = ITEMS.register("stinging_filament", () -> new Item(new Item.Properties()));
    public static final DeferredHolder<Item, Item> BIOLUMINESCENT_JELLY = ITEMS.register("bioluminescent_jelly", () -> new Item(new Item.Properties()));
    public static final DeferredHolder<Item, Item> KODIAK_COAT = ITEMS.register("kodiak_coat", () -> new Item(new Item.Properties()));
    public static final DeferredHolder<Item, Item> CROCODILE_SCALE = ITEMS.register("crocodile_scale", () -> new Item(new Item.Properties()));
    public static final DeferredHolder<Item, Item> CONDOR_FEATHER = ITEMS.register("condor_feather", () -> new Item(new Item.Properties()));
    public static final DeferredHolder<Item, Item> TOUCAN_BEAK = ITEMS.register("toucan_beak", () -> new Item(new Item.Properties()));
    public static final DeferredHolder<Item, Item> CHITIN = ITEMS.register("chitin", () -> new Item(new Item.Properties()));
    public static final DeferredHolder<Item, Item> MANTIS_ARM = ITEMS.register("mantis_arm", () -> new Item(new Item.Properties()));
    public static final DeferredHolder<Item, Item> ANT_ANTENNA = ITEMS.register("ant_antenna", () -> new Item(new Item.Properties()));
    public static final DeferredHolder<Item, Item> RED_ANT = ITEMS.register("red_ant", () -> new Item(new Item.Properties()));
    public static final DeferredHolder<Item, Item> BLACK_ANT = ITEMS.register("black_ant", () -> new Item(new Item.Properties()));
    public static final DeferredHolder<Item, Item> BROWN_ANT = ITEMS.register("brown_ant", () -> new Item(new Item.Properties()));
    public static final DeferredHolder<Item, Item> BIOLUMINESCENT_BULB = ITEMS.register("bioluminescent_bulb", () -> new Item(new Item.Properties()));
    public static final DeferredHolder<Item, Item> WHALE_GREASE = ITEMS.register("whale_grease", () -> new Item(new Item.Properties().food(OWFoodsProperties.WHALE_GREASE)));
    public static final DeferredHolder<Item, Item> GIRAFFE_HIDE = ITEMS.register("giraffe_hide", () -> new Item(new Item.Properties()));
    public static final DeferredHolder<Item, Item> THICK_LEATHER = ITEMS.register("thick_leather", () -> new Item(new Item.Properties()));
    public static final DeferredHolder<Item, Item> VERY_THICK_LEATHER = ITEMS.register("very_thick_leather", () -> new Item(new Item.Properties()));
    public static final DeferredHolder<Item, Item> GIANT_BONE = ITEMS.register("giant_bone", () -> new Item(new Item.Properties()));
    public static final DeferredHolder<Item, Item> ADVENTURER_TORCH = ITEMS.register("adventurer_torch", () -> new AdventurerTorchItem(new Item.Properties().stacksTo(1)));
    public static final DeferredHolder<Item, Item> MOOSE_ANTLER = ITEMS.register("moose_antler", () -> new Item(new Item.Properties()));
    public static final DeferredHolder<Item, Item> LION_HEART = ITEMS.register("lion_heart", () -> new Item(new Item.Properties()));
    public static final DeferredHolder<Item, Item> FENNEC_EAR = ITEMS.register("fennec_ear", () -> new Item(new Item.Properties()));
    public static final DeferredHolder<Item, Item> KANGAROO_FOOT = ITEMS.register("kangaroo_foot", () -> new Item(new Item.Properties()));
    public static final DeferredHolder<Item, Item> TUSK = ITEMS.register("tusk", () -> new Item(new Item.Properties()));
    public static final DeferredHolder<Item, Item> COLOSSAL_SQUID_EYE = ITEMS.register("colossal_squid_eye", () -> new Item(new Item.Properties()));
    public static final DeferredHolder<Item, Item> MOLE_CLAW = ITEMS.register("mole_claw", () -> new Item(new Item.Properties()));
    public static final DeferredHolder<Item, Item> CASSOWARY_SPUR = ITEMS.register("cassowary_spur", () -> new Item(new Item.Properties()));
    public static final DeferredHolder<Item, Item> TOPAZ = ITEMS.register("topaz", () -> new Item(new Item.Properties()));
    public static final DeferredHolder<Item, Item> STEEL_INGOT = ITEMS.register("steel_ingot", () -> new Item(new Item.Properties()));
    public static final DeferredHolder<Item, Item> CRUDE_OIL = ITEMS.register("crude_oil", () -> new Item(new Item.Properties()));
    public static final DeferredHolder<Item, Item> FUEL_CAN = ITEMS.register("fuel_can", () -> new FuelCanItem(new Item.Properties().stacksTo(16)));
    public static final DeferredHolder<Item, Item> ANGLERFISH_LANTERN = ITEMS.register("anglerfish_lantern", () -> new Item(new Item.Properties()));
    public static final DeferredHolder<Item, Item> TARANTULA_LEG = ITEMS.register("tarantula_leg", () -> new Item(new Item.Properties()));

    public static final DeferredHolder<Item, Item> ANIMAL_SOUL = ITEMS.register("animal_soul", () -> new AnimalSoulItem(new Item.Properties().stacksTo(1).fireResistant()));

    public static final DeferredHolder<Item, Item> TIGER_SADDLE = ITEMS.register("tiger_saddle", () -> new Item(new Item.Properties().stacksTo(1)));
    public static final DeferredHolder<Item, Item> GIRAFFE_PLATFORM = ITEMS.register("giraffe_platform", () -> new net.tiew.operationWild.item.custom.OWPlatformItem(new Item.Properties().stacksTo(1)));
    public static final DeferredHolder<Item, Item> WHALE_PLATFORM = ITEMS.register("whale_platform", () -> new net.tiew.operationWild.item.custom.OWPlatformItem(new Item.Properties().stacksTo(1)));
    public static final DeferredHolder<Item, Item> BOA_SADDLE = ITEMS.register("boa_saddle", () -> new Item(new Item.Properties().stacksTo(1)));
    public static final DeferredHolder<Item, Item> PEACOCK_SADDLE = ITEMS.register("peacock_saddle", () -> new Item(new Item.Properties().stacksTo(1)));
    public static final DeferredHolder<Item, Item> TIGER_SHARK_SADDLE = ITEMS.register("tiger_shark_saddle", () -> new Item(new Item.Properties().stacksTo(1)));
    public static final DeferredHolder<Item, Item> ELEPHANT_SADDLE = ITEMS.register("elephant_saddle", () -> new ElephantSaddle(new Item.Properties().stacksTo(1)));
    public static final DeferredHolder<Item, Item> KODIAK_SADDLE = ITEMS.register("kodiak_saddle", () -> new Item(new Item.Properties().stacksTo(1)));
    public static final DeferredHolder<Item, Item> CROCODILE_SADDLE = ITEMS.register("crocodile_saddle", () -> new Item(new Item.Properties().stacksTo(1)));
    public static final DeferredHolder<Item, Item> ORCA_SADDLE = ITEMS.register("orca_saddle", () -> new Item(new Item.Properties().stacksTo(1)));
    public static final DeferredHolder<Item, Item> CASSOWARY_SADDLE = ITEMS.register("cassowary_saddle", () -> new Item(new Item.Properties().stacksTo(1)));
    public static final DeferredHolder<Item, Item> COLOSSAL_SQUID_SADDLE = ITEMS.register("colossal_squid_saddle", () -> new Item(new Item.Properties().stacksTo(1)));
    public static final DeferredHolder<Item, Item> CONDOR_SADDLE = ITEMS.register("condor_saddle", () -> new Item(new Item.Properties().stacksTo(1)));
    public static final DeferredHolder<Item, Item> GIRAFFE_SADDLE = ITEMS.register("giraffe_saddle", () -> new Item(new Item.Properties().stacksTo(1)));
    public static final DeferredHolder<Item, Item> GOBLIN_SHARK_SADDLE = ITEMS.register("goblin_shark_saddle", () -> new Item(new Item.Properties().stacksTo(1)));
    public static final DeferredHolder<Item, Item> HAMMERHEAD_SHARK_SADDLE = ITEMS.register("hammerhead_shark_saddle", () -> new Item(new Item.Properties().stacksTo(1)));
    public static final DeferredHolder<Item, Item> HIPPOPOTAMUS_SADDLE = ITEMS.register("hippopotamus_saddle", () -> new Item(new Item.Properties().stacksTo(1)));
    public static final DeferredHolder<Item, Item> KANGAROO_SADDLE = ITEMS.register("kangaroo_saddle", () -> new Item(new Item.Properties().stacksTo(1)));
    public static final DeferredHolder<Item, Item> KOMODO_DRAGON_SADDLE = ITEMS.register("komodo_dragon_saddle", () -> new Item(new Item.Properties().stacksTo(1)));
    public static final DeferredHolder<Item, Item> LION_SADDLE = ITEMS.register("lion_saddle", () -> new Item(new Item.Properties().stacksTo(1)));
    public static final DeferredHolder<Item, Item> MANTA_SADDLE = ITEMS.register("manta_saddle", () -> new Item(new Item.Properties().stacksTo(1)));
    public static final DeferredHolder<Item, Item> OARFISH_SADDLE = ITEMS.register("oarfish_saddle", () -> new Item(new Item.Properties().stacksTo(1)));
    public static final DeferredHolder<Item, Item> ORANGUTAN_SADDLE = ITEMS.register("orangutan_saddle", () -> new Item(new Item.Properties().stacksTo(1)));
    public static final DeferredHolder<Item, Item> PRAYING_MANTIS_SADDLE = ITEMS.register("praying_mantis_saddle", () -> new Item(new Item.Properties().stacksTo(1)));
    public static final DeferredHolder<Item, Item> CENTIPEDE_SADDLE = ITEMS.register("centipede_saddle", () -> new Item(new Item.Properties().stacksTo(1)));
    public static final DeferredHolder<Item, Item> SPIDER_CRAB_SADDLE = ITEMS.register("spider_crab_saddle", () -> new Item(new Item.Properties().stacksTo(1)));
    public static final DeferredHolder<Item, Item> EMPEROR_SCORPION_SADDLE = ITEMS.register("emperor_scorpion_saddle", () -> new Item(new Item.Properties().stacksTo(1)));
    public static final DeferredHolder<Item, Item> MOOSE_SADDLE = ITEMS.register("moose_saddle", () -> new Item(new Item.Properties().stacksTo(1)));
    public static final DeferredHolder<Item, Item> BUFFALO_SADDLE = ITEMS.register("buffalo_saddle", () -> new Item(new Item.Properties().stacksTo(1)));
    public static final DeferredHolder<Item, Item> RHINOCEROS_SADDLE = ITEMS.register("rhinoceros_saddle", () -> new Item(new Item.Properties().stacksTo(1)));
    public static final DeferredHolder<Item, Item> WALRUS_SADDLE = ITEMS.register("walrus_saddle", () -> new Item(new Item.Properties().stacksTo(1)));
    public static final DeferredHolder<Item, Item> WHALE_SADDLE = ITEMS.register("whale_saddle", () -> new Item(new Item.Properties().stacksTo(1)));

    public static final DeferredHolder<Item, Item> BOXING_GLOVES = ITEMS.register("boxing_gloves", () -> new Item(new Item.Properties().stacksTo(1)));

    // Armors
    public static final DeferredHolder<Item, Item> CAMOUFLAGE_HELMET = ITEMS.register("camouflage_helmet", () -> new OWArmorItem(OWArmorMaterials.CAMOUFLAGE_ARMOR_MATERIAL, ArmorItem.Type.HELMET, new Item.Properties().durability(ArmorItem.Type.HELMET.getDurability(3))));
    public static final DeferredHolder<Item, Item> CAMOUFLAGE_CHESTPLATE = ITEMS.register("camouflage_chestplate", () -> new OWArmorItem(OWArmorMaterials.CAMOUFLAGE_ARMOR_MATERIAL, ArmorItem.Type.CHESTPLATE, new Item.Properties().durability(ArmorItem.Type.CHESTPLATE.getDurability(3))));
    public static final DeferredHolder<Item, Item> CAMOUFLAGE_LEGGINGS = ITEMS.register("camouflage_leggings", () -> new OWArmorItem(OWArmorMaterials.CAMOUFLAGE_ARMOR_MATERIAL, ArmorItem.Type.LEGGINGS, new Item.Properties().durability(ArmorItem.Type.LEGGINGS.getDurability(3))));
    public static final DeferredHolder<Item, Item> CAMOUFLAGE_BOOTS = ITEMS.register("camouflage_boots", () -> new OWArmorItem(OWArmorMaterials.CAMOUFLAGE_ARMOR_MATERIAL, ArmorItem.Type.BOOTS, new Item.Properties().durability(ArmorItem.Type.BOOTS.getDurability(3))));

    public static final DeferredHolder<Item, Item> RESURRECTION_AMULET = ITEMS.register("resurrection_amulet", () -> new net.tiew.operationWild.item.custom.ResurrectionAmuletItem(OWArmorMaterials.RESURRECTION_AMULET_ARMOR_MATERIAL, ArmorItem.Type.CHESTPLATE, new Item.Properties().durability(ArmorItem.Type.HELMET.getDurability(3)).rarity(Rarity.UNCOMMON)));

    public static final DeferredHolder<Item, Item> JADE_HELMET = ITEMS.register("jade_helmet", () -> new OWArmorItem(OWArmorMaterials.JADE_ARMOR_MATERIAL, ArmorItem.Type.HELMET, new Item.Properties().durability(ArmorItem.Type.HELMET.getDurability(24))));
    public static final DeferredHolder<Item, Item> JADE_CHESTPLATE = ITEMS.register("jade_chestplate", () -> new OWArmorItem(OWArmorMaterials.JADE_ARMOR_MATERIAL, ArmorItem.Type.CHESTPLATE, new Item.Properties().durability(ArmorItem.Type.CHESTPLATE.getDurability(24))));
    public static final DeferredHolder<Item, Item> JADE_LEGGINGS = ITEMS.register("jade_leggings", () -> new OWArmorItem(OWArmorMaterials.JADE_ARMOR_MATERIAL, ArmorItem.Type.LEGGINGS, new Item.Properties().durability(ArmorItem.Type.LEGGINGS.getDurability(24))));
    public static final DeferredHolder<Item, Item> JADE_BOOTS = ITEMS.register("jade_boots", () -> new OWArmorItem(OWArmorMaterials.JADE_ARMOR_MATERIAL, ArmorItem.Type.BOOTS, new Item.Properties().durability(ArmorItem.Type.BOOTS.getDurability(24))));

    public static final DeferredHolder<Item, Item> CHITIN_HELMET = ITEMS.register("chitin_helmet", () -> new ArmorItem(OWArmorMaterials.CHITIN_ARMOR_MATERIAL, ArmorItem.Type.HELMET, new Item.Properties().durability(ArmorItem.Type.HELMET.getDurability(18))));
    public static final DeferredHolder<Item, Item> CHITIN_CHESTPLATE = ITEMS.register("chitin_chestplate", () -> new ArmorItem(OWArmorMaterials.CHITIN_ARMOR_MATERIAL, ArmorItem.Type.CHESTPLATE, new Item.Properties().durability(ArmorItem.Type.CHESTPLATE.getDurability(18))));
    public static final DeferredHolder<Item, Item> CHITIN_LEGGINGS = ITEMS.register("chitin_leggings", () -> new ArmorItem(OWArmorMaterials.CHITIN_ARMOR_MATERIAL, ArmorItem.Type.LEGGINGS, new Item.Properties().durability(ArmorItem.Type.LEGGINGS.getDurability(18))));
    public static final DeferredHolder<Item, Item> CHITIN_BOOTS = ITEMS.register("chitin_boots", () -> new ArmorItem(OWArmorMaterials.CHITIN_ARMOR_MATERIAL, ArmorItem.Type.BOOTS, new Item.Properties().durability(ArmorItem.Type.BOOTS.getDurability(18))));
    public static final DeferredHolder<Item, Item> SHARK_FLIPPERS = ITEMS.register("shark_flippers", () -> new SharkFlippersItem(OWArmorMaterials.SHARK_FLIPPERS_ARMOR_MATERIAL, new Item.Properties().durability(ArmorItem.Type.BOOTS.getDurability(15))));
    public static final DeferredHolder<Item, Item> KANGAROO_BOOTS = ITEMS.register("kangaroo_boots", () -> new net.tiew.operationWild.item.custom.KangarooBootsItem(OWArmorMaterials.KANGAROO_BOOTS_ARMOR_MATERIAL, new Item.Properties().durability(ArmorItem.Type.BOOTS.getDurability(18))));

    public static final DeferredHolder<Item, Item> PRIMITIVE_DIVING_HELMET = ITEMS.register("primitive_diving_helmet", () -> new DivingSuitItem(OWArmorMaterials.PRIMITIVE_DIVING_SUIT_ARMOR_MATERIAL, ArmorItem.Type.HELMET, new Item.Properties().durability(ArmorItem.Type.HELMET.getDurability(15))));
    public static final DeferredHolder<Item, Item> PRIMITIVE_DIVING_CHESTPLATE = ITEMS.register("primitive_diving_chestplate", () -> new DivingSuitItem(OWArmorMaterials.PRIMITIVE_DIVING_SUIT_ARMOR_MATERIAL, ArmorItem.Type.CHESTPLATE, new Item.Properties().durability(ArmorItem.Type.CHESTPLATE.getDurability(15))));
    public static final DeferredHolder<Item, Item> PRIMITIVE_DIVING_LEGGINGS = ITEMS.register("primitive_diving_leggings", () -> new DivingSuitItem(OWArmorMaterials.PRIMITIVE_DIVING_SUIT_ARMOR_MATERIAL, ArmorItem.Type.LEGGINGS, new Item.Properties().durability(ArmorItem.Type.LEGGINGS.getDurability(15))));
    public static final DeferredHolder<Item, Item> PRIMITIVE_DIVING_BOOTS = ITEMS.register("primitive_diving_boots", () -> new DivingSuitItem(OWArmorMaterials.PRIMITIVE_DIVING_SUIT_ARMOR_MATERIAL, ArmorItem.Type.BOOTS, new Item.Properties().durability(ArmorItem.Type.BOOTS.getDurability(15))));


    public static final DeferredHolder<Item, Item> PRIMITIVE_SPEAR = ITEMS.register("primitive_spear", () -> new PrimitiveSpearItem(new Item.Properties().stacksTo(1).durability(211).attributes(SwordItem.createAttributes(OWToolsTiers.PRIMITIVE, 5, -3.0f))));
    public static final DeferredHolder<Item, Item> CASSOWARY_SPEAR = ITEMS.register("cassowary_spear", () -> new net.tiew.operationWild.item.custom.CassowarySpearItem(new Item.Properties().stacksTo(1).durability(420).attributes(SwordItem.createAttributes(OWToolsTiers.PRIMITIVE, 7, -2.9f))));
    public static final DeferredHolder<Item, Item> PRIMITIVE_JAVELIN = ITEMS.register("primitive_javelin", () -> new net.tiew.operationWild.item.custom.PrimitiveJavelinItem(new Item.Properties().stacksTo(16).attributes(SwordItem.createAttributes(OWToolsTiers.PRIMITIVE, 2, -2.6f))));
    public static final DeferredHolder<Item, Item> PRIMITIVE_LASSO = ITEMS.register("primitive_lasso", () -> new net.tiew.operationWild.item.custom.PrimitiveLassoItem(new Item.Properties().stacksTo(1).durability(120)));
    public static final DeferredHolder<Item, Item> NIGHT_VISION_BINOCULARS = ITEMS.register("night_vision_binoculars", () -> new net.tiew.operationWild.item.custom.NightVisionBinocularsItem(new Item.Properties().stacksTo(1)));
    public static final DeferredHolder<Item, Item> SKINNING_KNIFE = ITEMS.register("skinning_knife", () -> new net.tiew.operationWild.item.custom.SkinningKnifeItem(OWToolsTiers.SCAVENGER, new Item.Properties().attributes(SwordItem.createAttributes(OWToolsTiers.SCAVENGER, 3, -2.0f))));
    public static final DeferredHolder<Item, Item> GRAPPLING_HOOK = ITEMS.register("grappling_hook", () -> new net.tiew.operationWild.item.custom.GrapplingHookItem(new Item.Properties().stacksTo(1).durability(200)));
    public static final DeferredHolder<Item, Item> BURROWER_CLAWS = ITEMS.register("burrower_claws", () -> new net.tiew.operationWild.item.custom.BurrowerClawsItem(OWToolsTiers.BURROWER, new Item.Properties().attributes(SwordItem.createAttributes(OWToolsTiers.BURROWER, 2, -2.4f))));
    public static final DeferredHolder<Item, Item> CHAMELEON_BALM = ITEMS.register("chameleon_balm", () -> new net.tiew.operationWild.item.custom.ChameleonBalmItem(new Item.Properties().stacksTo(16)));
    public static final DeferredHolder<Item, Item> ABYSSAL_LANTERN = ITEMS.register("abyssal_lantern", () -> new net.tiew.operationWild.item.custom.AbyssalLanternItem(new Item.Properties().stacksTo(1)));
    public static final DeferredHolder<Item, Item> TOUCAN_FLUTE = ITEMS.register("toucan_flute", () -> new net.tiew.operationWild.item.custom.ToucanFluteItem(new Item.Properties().stacksTo(1).durability(64)));
    public static final DeferredHolder<Item, Item> PRIMITIVE_BOOMERANG = ITEMS.register("primitive_boomerang", () -> new PrimitiveBoomerangItem(new Item.Properties().stacksTo(1).durability(211)));
    public static final DeferredHolder<Item, Item> PRIMITIVE_ELECTRIC_MACE = ITEMS.register("primitive_electric_mace", () -> new net.tiew.operationWild.item.custom.PrimitiveElectricMaceItem(new Item.Properties().stacksTo(1).durability(211).attributes(SwordItem.createAttributes(OWToolsTiers.PRIMITIVE, 4, -3.0f))));
    public static final DeferredHolder<Item, Item> PRIMITIVE_HAMMER = ITEMS.register("primitive_hammer", () -> new net.tiew.operationWild.item.custom.PrimitiveHammerItem(new Item.Properties().stacksTo(1).durability(211).attributes(SwordItem.createAttributes(OWToolsTiers.PRIMITIVE, 6, -3.2f))));
    public static final DeferredHolder<Item, Item> PRIMITIVE_SLINGSHOT = ITEMS.register("primitive_slingshot", () -> new PrimitiveSlingshotItem(new Item.Properties().stacksTo(1).durability(211)));
    public static final DeferredHolder<Item, Item> PRIMITIVE_SICKLE = ITEMS.register("primitive_sickle", () -> new PrimitiveSickleItem(new Item.Properties().stacksTo(1).durability(211)));
    public static final DeferredHolder<Item, Item> MANTIS_SICKLE = ITEMS.register("mantis_sickle", () -> new PrimitiveSickleItem(new Item.Properties().stacksTo(1).durability(500), 5, 4));
    public static final DeferredHolder<Item, Item> DOUBLE_MANTIS_BLADE = ITEMS.register("double_mantis_blade", () -> new DoubleMantisBladeItem(OWToolsTiers.MANTIS, new Item.Properties().attributes(SwordItem.createAttributes(OWToolsTiers.MANTIS, 2, -2.2f))));
    public static final DeferredHolder<Item, Item> BEAVER_CHAINSAW = ITEMS.register("beaver_chainsaw", () -> new ChainsawItem(OWToolsTiers.STEEL, new Item.Properties().attributes(AxeItem.createAttributes(OWToolsTiers.STEEL, 4.0f, -3.1f))));
    public static final DeferredHolder<Item, Item> CRAB_CLAW_WRENCH = ITEMS.register("crab_claw_wrench", () -> new CrabClawWrenchItem(new Item.Properties().durability(CrabClawWrenchItem.DURABILITY)));
    public static final DeferredHolder<Item, Item> IVORY_BOW = ITEMS.register("ivory_bow", () -> new IvoryBowItem(new Item.Properties().durability(500)));
    public static final DeferredHolder<Item, Item> REPTILIAN_SHIELD = ITEMS.register("reptilian_shield", () -> new ReptilianShieldItem(new Item.Properties().durability(ReptilianShieldItem.DURABILITY)));
    public static final DeferredHolder<Item, Item> CONDOR_GLIDER = ITEMS.register("condor_glider", () -> new CondorGliderItem(new Item.Properties().durability(300)));
    public static final DeferredHolder<Item, Item> ROYAL_HORN = ITEMS.register("royal_horn", () -> new RoyalHornItem(new Item.Properties().stacksTo(1).rarity(Rarity.RARE)));
    public static final DeferredHolder<Item, Item> MAYA_BLOWPIPE = ITEMS.register("maya_blowpipe", () -> new MayaBlowpipeItem(new Item.Properties().stacksTo(1).durability(211)));
    public static final DeferredHolder<Item, Item> SYRINGE_RIFLE = ITEMS.register("syringe_rifle", () -> new SyringeRifleItem(new Item.Properties().stacksTo(1).durability(211), false));
    public static final DeferredHolder<Item, Item> SYRINGE_RIFLE_SPY_GLASS = ITEMS.register("syringe_rifle_spy_glass", () -> new SyringeRifleItem(new Item.Properties().stacksTo(1).durability(211), true));

    public static final DeferredHolder<Item, Item> REPTILIAN_DAGGER = ITEMS.register("reptilian_dagger", () -> new ReptilianDaggerItem(OWToolsTiers.PRIMITIVE, new Item.Properties().attributes(SwordItem.createAttributes(OWToolsTiers.PRIMITIVE, 2, -1.6f))));


    public static final DeferredHolder<Item, Item> WOODEN_STINGER = ITEMS.register("wooden_stinger", () -> new WoodenStingerItem(new Item.Properties()));
    public static final DeferredHolder<Item, Item> TRANQUILIZER_WOODEN_STINGER = ITEMS.register("tranquilizer_wooden_stinger", () -> new TranquilizerWoodenStingerItem(new Item.Properties()));

    public static final DeferredHolder<Item, Item> TRANQUILIZER_ARROW = ITEMS.register("tranquilizer_arrow", () -> new TranquilizerArrowItem(new Item.Properties()));
    public static final DeferredHolder<Item, Item> TRANQUILIZER_DART = ITEMS.register("tranquilizer_dart", () -> new TranquilizerDartItem(new Item.Properties(), false));
    public static final DeferredHolder<Item, Item> CONCENTRATED_TRANQUILIZER_DART = ITEMS.register("concentrated_tranquilizer_dart", () -> new TranquilizerDartItem(new Item.Properties().stacksTo(16), true));
    public static final DeferredHolder<Item, Item> VENOMOUS_ARROW = ITEMS.register("venomous_arrow", () -> new VenomousArrowItem(new Item.Properties()));


    public static final DeferredHolder<Item, Item> RAW_TIGER = ITEMS.register("raw_tiger", () -> new Item(new Item.Properties().food(OWFoodsProperties.RAW_TIGER)));
    public static final DeferredHolder<Item, Item> COOKED_TIGER = ITEMS.register("cooked_tiger", () -> new Item(new Item.Properties().food(OWFoodsProperties.COOKED_TIGER)));

    public static final DeferredHolder<Item, Item> RAW_KODIAK = ITEMS.register("raw_kodiak", () -> new Item(new Item.Properties().food(OWFoodsProperties.RAW_TIGER)));
    public static final DeferredHolder<Item, Item> COOKED_KODIAK = ITEMS.register("cooked_kodiak", () -> new Item(new Item.Properties().food(OWFoodsProperties.COOKED_TIGER)));

    public static final DeferredHolder<Item, Item> RAW_BOA = ITEMS.register("raw_boa", () -> new Item(new Item.Properties().food(OWFoodsProperties.RAW_BOA)));
    public static final DeferredHolder<Item, Item> COOKED_BOA = ITEMS.register("cooked_boa", () -> new Item(new Item.Properties().food(OWFoodsProperties.COOKED_BOA)));

    public static final DeferredHolder<Item, Item> RAW_PEACOCK = ITEMS.register("raw_peacock", () -> new Item(new Item.Properties().food(OWFoodsProperties.RAW_PEACOCK)));
    public static final DeferredHolder<Item, Item> COOKED_PEACOCK = ITEMS.register("cooked_peacock", () -> new Item(new Item.Properties().food(OWFoodsProperties.COOKED_PEACOCK)));

    public static final DeferredHolder<Item, Item> RAW_ELEPHANT = ITEMS.register("raw_elephant", () -> new Item(new Item.Properties().food(OWFoodsProperties.RAW_ELEPHANT)));
    public static final DeferredHolder<Item, Item> COOKED_ELEPHANT = ITEMS.register("cooked_elephant", () -> new Item(new Item.Properties().food(OWFoodsProperties.COOKED_ELEPHANT)));

    public static final DeferredHolder<Item, Item> RAW_GIRAFFE = ITEMS.register("raw_giraffe", () -> new Item(new Item.Properties().food(OWFoodsProperties.RAW_GIRAFFE)));
    public static final DeferredHolder<Item, Item> COOKED_GIRAFFE = ITEMS.register("cooked_giraffe", () -> new Item(new Item.Properties().food(OWFoodsProperties.COOKED_GIRAFFE)));

    public static final DeferredHolder<Item, Item> RAW_HYENA = ITEMS.register("raw_hyena", () -> new Item(new Item.Properties().food(OWFoodsProperties.RAW_HYENA)));
    public static final DeferredHolder<Item, Item> COOKED_HYENA = ITEMS.register("cooked_hyena", () -> new Item(new Item.Properties().food(OWFoodsProperties.COOKED_HYENA)));

    public static final DeferredHolder<Item, Item> RAW_KANGAROO = ITEMS.register("raw_kangaroo", () -> new Item(new Item.Properties().food(OWFoodsProperties.RAW_KANGAROO)));
    public static final DeferredHolder<Item, Item> COOKED_KANGAROO = ITEMS.register("cooked_kangaroo", () -> new Item(new Item.Properties().food(OWFoodsProperties.COOKED_KANGAROO)));

    public static final DeferredHolder<Item, Item> RAW_RHINOCEROS = ITEMS.register("raw_rhinoceros", () -> new Item(new Item.Properties().food(OWFoodsProperties.RAW_RHINOCEROS)));
    public static final DeferredHolder<Item, Item> COOKED_RHINOCEROS = ITEMS.register("cooked_rhinoceros", () -> new Item(new Item.Properties().food(OWFoodsProperties.COOKED_RHINOCEROS)));

    public static final DeferredHolder<Item, Item> RAW_MOOSE = ITEMS.register("raw_moose", () -> new Item(new Item.Properties().food(OWFoodsProperties.RAW_MOOSE)));
    public static final DeferredHolder<Item, Item> COOKED_MOOSE = ITEMS.register("cooked_moose", () -> new Item(new Item.Properties().food(OWFoodsProperties.COOKED_MOOSE)));


    public static final DeferredHolder<Item, Item> RAW_LION = ITEMS.register("raw_lion", () -> new Item(new Item.Properties().food(OWFoodsProperties.RAW_LION)));
    public static final DeferredHolder<Item, Item> COOKED_LION = ITEMS.register("cooked_lion", () -> new Item(new Item.Properties().food(OWFoodsProperties.COOKED_LION)));

    public static final DeferredHolder<Item, Item> RAW_GORILLA = ITEMS.register("raw_gorilla", () -> new Item(new Item.Properties().food(OWFoodsProperties.RAW_GORILLA)));
    public static final DeferredHolder<Item, Item> COOKED_GORILLA = ITEMS.register("cooked_gorilla", () -> new Item(new Item.Properties().food(OWFoodsProperties.COOKED_GORILLA)));

    public static final DeferredHolder<Item, Item> RAW_ORANGUTAN = ITEMS.register("raw_orangutan", () -> new Item(new Item.Properties().food(OWFoodsProperties.RAW_ORANGUTAN)));
    public static final DeferredHolder<Item, Item> COOKED_ORANGUTAN = ITEMS.register("cooked_orangutan", () -> new Item(new Item.Properties().food(OWFoodsProperties.COOKED_ORANGUTAN)));

    public static final DeferredHolder<Item, Item> RAW_RED_PANDA = ITEMS.register("raw_red_panda", () -> new Item(new Item.Properties().food(OWFoodsProperties.RAW_RED_PANDA)));
    public static final DeferredHolder<Item, Item> COOKED_RED_PANDA = ITEMS.register("cooked_red_panda", () -> new Item(new Item.Properties().food(OWFoodsProperties.COOKED_RED_PANDA)));

    public static final DeferredHolder<Item, Item> RAW_SLOTH = ITEMS.register("raw_sloth", () -> new Item(new Item.Properties().food(OWFoodsProperties.RAW_SLOTH)));
    public static final DeferredHolder<Item, Item> COOKED_SLOTH = ITEMS.register("cooked_sloth", () -> new Item(new Item.Properties().food(OWFoodsProperties.COOKED_SLOTH)));

    public static final DeferredHolder<Item, Item> RAW_MOLE = ITEMS.register("raw_mole", () -> new Item(new Item.Properties().food(OWFoodsProperties.RAW_MOLE)));
    public static final DeferredHolder<Item, Item> COOKED_MOLE = ITEMS.register("cooked_mole", () -> new Item(new Item.Properties().food(OWFoodsProperties.COOKED_MOLE)));

    public static final DeferredHolder<Item, Item> RAW_FENNEC = ITEMS.register("raw_fennec", () -> new Item(new Item.Properties().food(OWFoodsProperties.RAW_FENNEC)));
    public static final DeferredHolder<Item, Item> COOKED_FENNEC = ITEMS.register("cooked_fennec", () -> new Item(new Item.Properties().food(OWFoodsProperties.COOKED_FENNEC)));

    public static final DeferredHolder<Item, Item> RAW_HIPPOPOTAMUS = ITEMS.register("raw_hippopotamus", () -> new Item(new Item.Properties().food(OWFoodsProperties.RAW_HIPPOPOTAMUS)));
    public static final DeferredHolder<Item, Item> COOKED_HIPPOPOTAMUS = ITEMS.register("cooked_hippopotamus", () -> new Item(new Item.Properties().food(OWFoodsProperties.COOKED_HIPPOPOTAMUS)));

    public static final DeferredHolder<Item, Item> RAW_CROCODILE = ITEMS.register("raw_crocodile", () -> new Item(new Item.Properties().food(OWFoodsProperties.RAW_CROCODILE)));
    public static final DeferredHolder<Item, Item> COOKED_CROCODILE = ITEMS.register("cooked_crocodile", () -> new Item(new Item.Properties().food(OWFoodsProperties.COOKED_CROCODILE)));

    public static final DeferredHolder<Item, Item> RAW_KOMODO_DRAGON = ITEMS.register("raw_komodo_dragon", () -> new Item(new Item.Properties().food(OWFoodsProperties.RAW_KOMODO_DRAGON)));
    public static final DeferredHolder<Item, Item> COOKED_KOMODO_DRAGON = ITEMS.register("cooked_komodo_dragon", () -> new Item(new Item.Properties().food(OWFoodsProperties.COOKED_KOMODO_DRAGON)));

    public static final DeferredHolder<Item, Item> RAW_CHAMELEON = ITEMS.register("raw_chameleon", () -> new Item(new Item.Properties().food(OWFoodsProperties.RAW_CHAMELEON)));
    public static final DeferredHolder<Item, Item> COOKED_CHAMELEON = ITEMS.register("cooked_chameleon", () -> new Item(new Item.Properties().food(OWFoodsProperties.COOKED_CHAMELEON)));

    public static final DeferredHolder<Item, Item> RAW_PRAYING_MANTIS = ITEMS.register("raw_praying_mantis", () -> new Item(new Item.Properties().food(OWFoodsProperties.RAW_PRAYING_MANTIS)));
    public static final DeferredHolder<Item, Item> COOKED_PRAYING_MANTIS = ITEMS.register("cooked_praying_mantis", () -> new Item(new Item.Properties().food(OWFoodsProperties.COOKED_PRAYING_MANTIS)));

    public static final DeferredHolder<Item, Item> RAW_CASSOWARY = ITEMS.register("raw_cassowary", () -> new Item(new Item.Properties().food(OWFoodsProperties.RAW_CASSOWARY)));
    public static final DeferredHolder<Item, Item> COOKED_CASSOWARY = ITEMS.register("cooked_cassowary", () -> new Item(new Item.Properties().food(OWFoodsProperties.COOKED_CASSOWARY)));

    public static final DeferredHolder<Item, Item> RAW_CONDOR = ITEMS.register("raw_condor", () -> new Item(new Item.Properties().food(OWFoodsProperties.RAW_CONDOR)));
    public static final DeferredHolder<Item, Item> COOKED_CONDOR = ITEMS.register("cooked_condor", () -> new Item(new Item.Properties().food(OWFoodsProperties.COOKED_CONDOR)));

    public static final DeferredHolder<Item, Item> RAW_VULTURE = ITEMS.register("raw_vulture", () -> new Item(new Item.Properties().food(OWFoodsProperties.RAW_VULTURE)));
    public static final DeferredHolder<Item, Item> COOKED_VULTURE = ITEMS.register("cooked_vulture", () -> new Item(new Item.Properties().food(OWFoodsProperties.COOKED_VULTURE)));

    public static final DeferredHolder<Item, Item> RAW_TOUCAN = ITEMS.register("raw_toucan", () -> new Item(new Item.Properties().food(OWFoodsProperties.RAW_TOUCAN)));
    public static final DeferredHolder<Item, Item> COOKED_TOUCAN = ITEMS.register("cooked_toucan", () -> new Item(new Item.Properties().food(OWFoodsProperties.COOKED_TOUCAN)));

    public static final DeferredHolder<Item, Item> RAW_WALRUS = ITEMS.register("raw_walrus", () -> new Item(new Item.Properties().food(OWFoodsProperties.RAW_WALRUS)));
    public static final DeferredHolder<Item, Item> COOKED_WALRUS = ITEMS.register("cooked_walrus", () -> new Item(new Item.Properties().food(OWFoodsProperties.COOKED_WALRUS)));

    public static final DeferredHolder<Item, Item> RAW_ORCA = ITEMS.register("raw_orca", () -> new Item(new Item.Properties().food(OWFoodsProperties.RAW_ORCA)));
    public static final DeferredHolder<Item, Item> COOKED_ORCA = ITEMS.register("cooked_orca", () -> new Item(new Item.Properties().food(OWFoodsProperties.COOKED_ORCA)));

    public static final DeferredHolder<Item, Item> RAW_WHALE = ITEMS.register("raw_whale", () -> new Item(new Item.Properties().food(OWFoodsProperties.RAW_WHALE)));
    public static final DeferredHolder<Item, Item> COOKED_WHALE = ITEMS.register("cooked_whale", () -> new Item(new Item.Properties().food(OWFoodsProperties.COOKED_WHALE)));

    public static final DeferredHolder<Item, Item> RAW_COLOSSAL_SQUID = ITEMS.register("raw_colossal_squid", () -> new Item(new Item.Properties().food(OWFoodsProperties.RAW_COLOSSAL_SQUID)));
    public static final DeferredHolder<Item, Item> COOKED_COLOSSAL_SQUID = ITEMS.register("cooked_colossal_squid", () -> new Item(new Item.Properties().food(OWFoodsProperties.COOKED_COLOSSAL_SQUID)));

    public static final DeferredHolder<Item, Item> RAW_HAMMERHEAD_SHARK = ITEMS.register("raw_hammerhead_shark", () -> new Item(new Item.Properties().food(OWFoodsProperties.RAW_HAMMERHEAD_SHARK)));
    public static final DeferredHolder<Item, Item> COOKED_HAMMERHEAD_SHARK = ITEMS.register("cooked_hammerhead_shark", () -> new Item(new Item.Properties().food(OWFoodsProperties.COOKED_HAMMERHEAD_SHARK)));

    public static final DeferredHolder<Item, Item> RAW_MANTA = ITEMS.register("raw_manta", () -> new Item(new Item.Properties().food(OWFoodsProperties.RAW_MANTA)));
    public static final DeferredHolder<Item, Item> COOKED_MANTA = ITEMS.register("cooked_manta", () -> new Item(new Item.Properties().food(OWFoodsProperties.COOKED_MANTA)));

    public static final DeferredHolder<Item, Item> RAW_OARFISH = ITEMS.register("raw_oarfish", () -> new Item(new Item.Properties().food(OWFoodsProperties.RAW_OARFISH)));
    public static final DeferredHolder<Item, Item> COOKED_OARFISH = ITEMS.register("cooked_oarfish", () -> new Item(new Item.Properties().food(OWFoodsProperties.COOKED_OARFISH)));


    // Mob Spawn Eggs
    public static final DeferredHolder<Item, Item> KODIAK_SPAWN_EGG = ITEMS.register("kodiak_spawn_egg",
            () -> new DeferredSpawnEggItem(OWEntityRegistry.KODIAK, 0x7d5a45, 0x4e3225, new Item.Properties()));
    public static final DeferredHolder<Item, Item> KANGAROO_SPAWN_EGG = ITEMS.register("kangaroo_spawn_egg",
            () -> new DeferredSpawnEggItem(OWEntityRegistry.KANGAROO, 0xd7b17d, 0xf3e2ba, new Item.Properties()));
    public static final DeferredHolder<Item, Item> TIGER_SPAWN_EGG = ITEMS.register("tiger_spawn_egg",
            () -> new DeferredSpawnEggItem(OWEntityRegistry.TIGER, 0xd97733, 0x61341b, new Item.Properties()));
    public static final DeferredHolder<Item, Item> CROCODILE_SPAWN_EGG = ITEMS.register("crocodile_spawn_egg",
            () -> new DeferredSpawnEggItem(OWEntityRegistry.CROCODILE, 0x54523e, 0x85895c, new Item.Properties()));
    public static final DeferredHolder<Item, Item> ORCA_SPAWN_EGG = ITEMS.register("orca_spawn_egg",
            () -> new DeferredSpawnEggItem(OWEntityRegistry.ORCA, 0x28313e, 0xdae2e5, new Item.Properties()));
    public static final DeferredHolder<Item, Item> BOA_SPAWN_EGG = ITEMS.register("boa_spawn_egg",
            () -> new DeferredSpawnEggItem(OWEntityRegistry.BOA, 0x566022, 0x363117, new Item.Properties()));
    public static final DeferredHolder<Item, Item> ELEPHANT_SPAWN_EGG = ITEMS.register("elephant_spawn_egg",
            () -> new DeferredSpawnEggItem(OWEntityRegistry.ELEPHANT, 0x827570, 0x6b5c57, new Item.Properties()));

    public static final DeferredHolder<Item, Item> GORILLA_SPAWN_EGG = ITEMS.register("gorilla_spawn_egg",
            () -> new DeferredSpawnEggItem(OWEntityRegistry.GORILLA, 0x2f343b, 0x596662, new Item.Properties()));
    public static final DeferredHolder<Item, Item> HIPPOPOTAMUS_SPAWN_EGG = ITEMS.register("hippopotamus_spawn_egg",
            () -> new DeferredSpawnEggItem(OWEntityRegistry.HIPPOPOTAMUS, 0x675250, 0x9b7466, new Item.Properties()));
    public static final DeferredHolder<Item, Item> LION_SPAWN_EGG = ITEMS.register("lion_spawn_egg",
            () -> new DeferredSpawnEggItem(OWEntityRegistry.LION, 0xcfaa70, 0xb8835a, new Item.Properties()));
    public static final DeferredHolder<Item, Item> COLOSSAL_SQUID_SPAWN_EGG = ITEMS.register("colossal_squid_spawn_egg",
            () -> new DeferredSpawnEggItem(OWEntityRegistry.COLOSSAL_SQUID, 0xA93C4C, 0xE09874, new Item.Properties()));
    public static final DeferredHolder<Item, Item> RED_PANDA_SPAWN_EGG = ITEMS.register("red_panda_spawn_egg",
            () -> new DeferredSpawnEggItem(OWEntityRegistry.RED_PANDA, 0xec8925, 0xd15d2a, new Item.Properties()));
    public static final DeferredHolder<Item, Item> CHAMELEON_SPAWN_EGG = ITEMS.register("chameleon_spawn_egg",
            () -> new DeferredSpawnEggItem(OWEntityRegistry.CHAMELEON, 0x6e8d40, 0xa8b74c, new Item.Properties()));
    public static final DeferredHolder<Item, Item> TARANTULA_SPAWN_EGG = ITEMS.register("tarantula_spawn_egg",
            () -> new DeferredSpawnEggItem(OWEntityRegistry.TARANTULA, 0x4f3429, 0x372a2f, new Item.Properties()));
    public static final DeferredHolder<Item, Item> PEACOCK_SPAWN_EGG = ITEMS.register("peacock_spawn_egg",
            () -> new DeferredSpawnEggItem(OWEntityRegistry.PEACOCK, 0x286ec3, 0x3e7439, new Item.Properties()));
    public static final DeferredHolder<Item, Item> CONDOR_SPAWN_EGG = ITEMS.register("condor_spawn_egg",
            () -> new DeferredSpawnEggItem(OWEntityRegistry.CONDOR, 0x38364c, 0xacafb7, new Item.Properties()));
    public static final DeferredHolder<Item, Item> GIRAFFE_SPAWN_EGG = ITEMS.register("giraffe_spawn_egg",
            () -> new DeferredSpawnEggItem(OWEntityRegistry.GIRAFFE, 0xe0af7b, 0x925942, new Item.Properties()));
    public static final DeferredHolder<Item, Item> WHALE_SPAWN_EGG = ITEMS.register("whale_spawn_egg",
            () -> new DeferredSpawnEggItem(OWEntityRegistry.WHALE, 0x495160, 0xd6d3c8, new Item.Properties()));
    public static final DeferredHolder<Item, Item> MANTA_SPAWN_EGG = ITEMS.register("manta_spawn_egg",
            () -> new DeferredSpawnEggItem(OWEntityRegistry.MANTA, 0x3d4c60, 0xcbe3e8, new Item.Properties()));
    public static final DeferredHolder<Item, Item> OARFISH_SPAWN_EGG = ITEMS.register("oarfish_spawn_egg",
            () -> new DeferredSpawnEggItem(OWEntityRegistry.OARFISH, 0x9598a3, 0xda6b3c, new Item.Properties()));
    public static final DeferredHolder<Item, Item> JELLYFISH_SPAWN_EGG = ITEMS.register("jellyfish_spawn_egg",
            () -> new DeferredSpawnEggItem(OWEntityRegistry.JELLYFISH, 0x84c1d2, 0x5581be, new Item.Properties()));

    public static final DeferredHolder<Item, Item> SLOTH_SPAWN_EGG = ITEMS.register("sloth_spawn_egg",
            () -> new DeferredSpawnEggItem(OWEntityRegistry.SLOTH, 0x8c8169, 0x69584f, new Item.Properties()));
    public static final DeferredHolder<Item, Item> ORANGUTAN_SPAWN_EGG = ITEMS.register("orangutan_spawn_egg",
            () -> new DeferredSpawnEggItem(OWEntityRegistry.ORANGUTAN, 0xa1563a, 0xb3afa8, new Item.Properties()));
    public static final DeferredHolder<Item, Item> MOLE_SPAWN_EGG = ITEMS.register("mole_spawn_egg",
            () -> new DeferredSpawnEggItem(OWEntityRegistry.MOLE, 0x5f626d, 0xca868c, new Item.Properties()));
    public static final DeferredHolder<Item, Item> FENNEC_SPAWN_EGG = ITEMS.register("fennec_spawn_egg",
            () -> new DeferredSpawnEggItem(OWEntityRegistry.FENNEC, 0xd9bf92, 0xe7dfc8, new Item.Properties()));

    public static final DeferredHolder<Item, Item> OWL_SPAWN_EGG = ITEMS.register("owl_spawn_egg",
            () -> new DeferredSpawnEggItem(OWEntityRegistry.OWL, 0xa16d44, 0x54302d, new Item.Properties()));
    public static final DeferredHolder<Item, Item> PORCUPINE_SPAWN_EGG = ITEMS.register("porcupine_spawn_egg",
            () -> new DeferredSpawnEggItem(OWEntityRegistry.PORCUPINE, 0x5a4348, 0xe9dfc3, new Item.Properties()));
    public static final DeferredHolder<Item, Item> GOBLIN_SHARK_SPAWN_EGG = ITEMS.register("goblin_shark_spawn_egg",
            () -> new DeferredSpawnEggItem(OWEntityRegistry.GOBLIN_SHARK, 0xb5949c, 0x9b5068, new Item.Properties()));
    public static final DeferredHolder<Item, Item> ANGLERFISH_SPAWN_EGG = ITEMS.register("anglerfish_spawn_egg",
            () -> new DeferredSpawnEggItem(OWEntityRegistry.ANGLERFISH, 0x4b3146, 0xf4eacb, new Item.Properties()));
    public static final DeferredHolder<Item, Item> BATHYNOME_SPAWN_EGG = ITEMS.register("bathynome_spawn_egg",
            () -> new DeferredSpawnEggItem(OWEntityRegistry.BATHYNOME, 0x786054, 0x5c2f41, new Item.Properties()));
    public static final DeferredHolder<Item, Item> HAMMERHEAD_SHARK_SPAWN_EGG = ITEMS.register("hammerhead_shark_spawn_egg",
            () -> new DeferredSpawnEggItem(OWEntityRegistry.HAMMERHEAD_SHARK, 0x767265, 0xd6d1c2, new Item.Properties()));
    public static final DeferredHolder<Item, Item> CASSOWARY_SPAWN_EGG = ITEMS.register("cassowary_spawn_egg",
            () -> new DeferredSpawnEggItem(OWEntityRegistry.CASSOWARY, 0x474C57, 0x68B9D4, new Item.Properties()));
    public static final DeferredHolder<Item, Item> PRAYING_MANTIS_SPAWN_EGG = ITEMS.register("praying_mantis_spawn_egg",
            () -> new DeferredSpawnEggItem(OWEntityRegistry.PRAYING_MANTIS, 0x7fae58, 0xbd6c39, new Item.Properties()));
    public static final DeferredHolder<Item, Item> SPIDER_CRAB_SPAWN_EGG = ITEMS.register("spider_crab_spawn_egg",
            () -> new DeferredSpawnEggItem(OWEntityRegistry.SPIDER_CRAB, 0xE6682E, 0xF5E3BD, new Item.Properties()));
    public static final DeferredHolder<Item, Item> CENTIPEDE_SPAWN_EGG = ITEMS.register("centipede_spawn_egg",
            () -> new DeferredSpawnEggItem(OWEntityRegistry.CENTIPEDE, 0x8F5943, 0xC7B066, new Item.Properties()));
    public static final DeferredHolder<Item, Item> EMPEROR_SCORPION_SPAWN_EGG = ITEMS.register("emperor_scorpion_spawn_egg",
            () -> new DeferredSpawnEggItem(OWEntityRegistry.EMPEROR_SCORPION, 0x3B3545, 0xB16637, new Item.Properties()));
    public static final DeferredHolder<Item, Item> BUFFALO_SPAWN_EGG = ITEMS.register("buffalo_spawn_egg",
            () -> new DeferredSpawnEggItem(OWEntityRegistry.BUFFALO, 0x4B4044, 0xA29685, new Item.Properties()));
    public static final DeferredHolder<Item, Item> MOOSE_SPAWN_EGG = ITEMS.register("moose_spawn_egg",
            () -> new DeferredSpawnEggItem(OWEntityRegistry.MOOSE, 0x6B4E47, 0xD0B58B, new Item.Properties()));
    public static final DeferredHolder<Item, Item> KOMODO_DRAGON_SPAWN_EGG = ITEMS.register("komodo_dragon_spawn_egg",
            () -> new DeferredSpawnEggItem(OWEntityRegistry.KOMODO_DRAGON, 0x817b74, 0x5e575b, new Item.Properties()));
    public static final DeferredHolder<Item, Item> RHINOCEROS_SPAWN_EGG = ITEMS.register("rhinoceros_spawn_egg",
            () -> new DeferredSpawnEggItem(OWEntityRegistry.RHINOCEROS, 0x7a8087, 0x4b4e5d, new Item.Properties()));
    public static final DeferredHolder<Item, Item> WALRUS_SPAWN_EGG = ITEMS.register("walrus_spawn_egg",
            () -> new DeferredSpawnEggItem(OWEntityRegistry.WALRUS, 0xa47558, 0xe4cb9b, new Item.Properties()));
    public static final DeferredHolder<Item, Item> VULTURE_SPAWN_EGG = ITEMS.register("vulture_spawn_egg",
            () -> new DeferredSpawnEggItem(OWEntityRegistry.VULTURE, 0x694235, 0xd7c7a7, new Item.Properties()));
    public static final DeferredHolder<Item, Item> TOUCAN_SPAWN_EGG = ITEMS.register("toucan_spawn_egg",
            () -> new DeferredSpawnEggItem(OWEntityRegistry.TOUCAN, 0x3b465e, 0xf69e31, new Item.Properties()));

    public static final DeferredHolder<Item, Item> EBONY_SIGN = ITEMS.register("ebony_sign",
            () -> new SignItem(new Item.Properties().stacksTo(16), OWBlocks.EBONY_SIGN.get(), OWBlocks.EBONY_WALL_SIGN.get()));
    public static final DeferredHolder<Item, Item> EBONY_HANGING_SIGN = ITEMS.register("ebony_hanging_sign",
            () -> new HangingSignItem(OWBlocks.EBONY_HANGING_SIGN.get(), OWBlocks.EBONY_WALL_HANGING_SIGN.get(), new Item.Properties().stacksTo(16)));
    public static final DeferredHolder<Item, Item> EBONY_BOAT = ITEMS.register("ebony_boat",
            () -> new BoatItem(false, net.tiew.operationWild.entity.vehicle.OWBoatTypes.EBONY.getValue(), new Item.Properties().stacksTo(1)));
    public static final DeferredHolder<Item, Item> EBONY_CHEST_BOAT = ITEMS.register("ebony_chest_boat",
            () -> new BoatItem(true, net.tiew.operationWild.entity.vehicle.OWBoatTypes.EBONY.getValue(), new Item.Properties().stacksTo(1)));
    public static final DeferredHolder<Item, Item> CYPRESS_SIGN = ITEMS.register("cypress_sign",
            () -> new SignItem(new Item.Properties().stacksTo(16), OWBlocks.CYPRESS_SIGN.get(), OWBlocks.CYPRESS_WALL_SIGN.get()));
    public static final DeferredHolder<Item, Item> CYPRESS_HANGING_SIGN = ITEMS.register("cypress_hanging_sign",
            () -> new HangingSignItem(OWBlocks.CYPRESS_HANGING_SIGN.get(), OWBlocks.CYPRESS_WALL_HANGING_SIGN.get(), new Item.Properties().stacksTo(16)));
    public static final DeferredHolder<Item, Item> CYPRESS_BOAT = ITEMS.register("cypress_boat",
            () -> new BoatItem(false, net.tiew.operationWild.entity.vehicle.OWBoatTypes.CYPRESS.getValue(), new Item.Properties().stacksTo(1)));
    public static final DeferredHolder<Item, Item> CYPRESS_CHEST_BOAT = ITEMS.register("cypress_chest_boat",
            () -> new BoatItem(true, net.tiew.operationWild.entity.vehicle.OWBoatTypes.CYPRESS.getValue(), new Item.Properties().stacksTo(1)));
    public static final DeferredHolder<Item, Item> BAOBAB_SIGN = ITEMS.register("baobab_sign",
            () -> new SignItem(new Item.Properties().stacksTo(16), OWBlocks.BAOBAB_SIGN.get(), OWBlocks.BAOBAB_WALL_SIGN.get()));
    public static final DeferredHolder<Item, Item> BAOBAB_HANGING_SIGN = ITEMS.register("baobab_hanging_sign",
            () -> new HangingSignItem(OWBlocks.BAOBAB_HANGING_SIGN.get(), OWBlocks.BAOBAB_WALL_HANGING_SIGN.get(), new Item.Properties().stacksTo(16)));
    public static final DeferredHolder<Item, Item> BAOBAB_BOAT = ITEMS.register("baobab_boat",
            () -> new BoatItem(false, net.tiew.operationWild.entity.vehicle.OWBoatTypes.BAOBAB.getValue(), new Item.Properties().stacksTo(1)));
    public static final DeferredHolder<Item, Item> BAOBAB_CHEST_BOAT = ITEMS.register("baobab_chest_boat",
            () -> new BoatItem(true, net.tiew.operationWild.entity.vehicle.OWBoatTypes.BAOBAB.getValue(), new Item.Properties().stacksTo(1)));
    public static final DeferredHolder<Item, Item> PINE_SIGN = ITEMS.register("pine_sign",
            () -> new SignItem(new Item.Properties().stacksTo(16), OWBlocks.PINE_SIGN.get(), OWBlocks.PINE_WALL_SIGN.get()));
    public static final DeferredHolder<Item, Item> PINE_HANGING_SIGN = ITEMS.register("pine_hanging_sign",
            () -> new HangingSignItem(OWBlocks.PINE_HANGING_SIGN.get(), OWBlocks.PINE_WALL_HANGING_SIGN.get(), new Item.Properties().stacksTo(16)));
    public static final DeferredHolder<Item, Item> PINE_BOAT = ITEMS.register("pine_boat",
            () -> new BoatItem(false, net.tiew.operationWild.entity.vehicle.OWBoatTypes.PINE.getValue(), new Item.Properties().stacksTo(1)));
    public static final DeferredHolder<Item, Item> PINE_CHEST_BOAT = ITEMS.register("pine_chest_boat",
            () -> new BoatItem(true, net.tiew.operationWild.entity.vehicle.OWBoatTypes.PINE.getValue(), new Item.Properties().stacksTo(1)));
    public static final DeferredHolder<Item, Item> LARCH_SIGN = ITEMS.register("larch_sign",
            () -> new SignItem(new Item.Properties().stacksTo(16), OWBlocks.LARCH_SIGN.get(), OWBlocks.LARCH_WALL_SIGN.get()));
    public static final DeferredHolder<Item, Item> LARCH_HANGING_SIGN = ITEMS.register("larch_hanging_sign",
            () -> new HangingSignItem(OWBlocks.LARCH_HANGING_SIGN.get(), OWBlocks.LARCH_WALL_HANGING_SIGN.get(), new Item.Properties().stacksTo(16)));
    public static final DeferredHolder<Item, Item> LARCH_BOAT = ITEMS.register("larch_boat",
            () -> new BoatItem(false, net.tiew.operationWild.entity.vehicle.OWBoatTypes.LARCH.getValue(), new Item.Properties().stacksTo(1)));
    public static final DeferredHolder<Item, Item> LARCH_CHEST_BOAT = ITEMS.register("larch_chest_boat",
            () -> new BoatItem(true, net.tiew.operationWild.entity.vehicle.OWBoatTypes.LARCH.getValue(), new Item.Properties().stacksTo(1)));
    public static final DeferredHolder<Item, Item> PALM_SIGN = ITEMS.register("palm_sign",
            () -> new SignItem(new Item.Properties().stacksTo(16), OWBlocks.PALM_SIGN.get(), OWBlocks.PALM_WALL_SIGN.get()));
    public static final DeferredHolder<Item, Item> PALM_HANGING_SIGN = ITEMS.register("palm_hanging_sign",
            () -> new HangingSignItem(OWBlocks.PALM_HANGING_SIGN.get(), OWBlocks.PALM_WALL_HANGING_SIGN.get(), new Item.Properties().stacksTo(16)));
    public static final DeferredHolder<Item, Item> PALM_BOAT = ITEMS.register("palm_boat",
            () -> new BoatItem(false, net.tiew.operationWild.entity.vehicle.OWBoatTypes.PALM.getValue(), new Item.Properties().stacksTo(1)));
    public static final DeferredHolder<Item, Item> PALM_CHEST_BOAT = ITEMS.register("palm_chest_boat",
            () -> new BoatItem(true, net.tiew.operationWild.entity.vehicle.OWBoatTypes.PALM.getValue(), new Item.Properties().stacksTo(1)));
    public static final DeferredHolder<Item, Item> DATES = ITEMS.register("dates",
            () -> new ItemNameBlockItem(OWBlocks.DATE_CLUSTER.get(), new Item.Properties().food(OWFoodsProperties.DATES)));
    public static final DeferredHolder<Item, Item> REDWOOD_SIGN = ITEMS.register("redwood_sign",
            () -> new SignItem(new Item.Properties().stacksTo(16), OWBlocks.REDWOOD_SIGN.get(), OWBlocks.REDWOOD_WALL_SIGN.get()));
    public static final DeferredHolder<Item, Item> REDWOOD_HANGING_SIGN = ITEMS.register("redwood_hanging_sign",
            () -> new HangingSignItem(OWBlocks.REDWOOD_HANGING_SIGN.get(), OWBlocks.REDWOOD_WALL_HANGING_SIGN.get(), new Item.Properties().stacksTo(16)));
    public static final DeferredHolder<Item, Item> REDWOOD_BOAT = ITEMS.register("redwood_boat",
            () -> new BoatItem(false, net.tiew.operationWild.entity.vehicle.OWBoatTypes.REDWOOD.getValue(), new Item.Properties().stacksTo(1)));
    public static final DeferredHolder<Item, Item> REDWOOD_CHEST_BOAT = ITEMS.register("redwood_chest_boat",
            () -> new BoatItem(true, net.tiew.operationWild.entity.vehicle.OWBoatTypes.REDWOOD.getValue(), new Item.Properties().stacksTo(1)));
    public static final DeferredHolder<Item, Item> WILLOW_SIGN = ITEMS.register("willow_sign",
            () -> new SignItem(new Item.Properties().stacksTo(16), OWBlocks.WILLOW_SIGN.get(), OWBlocks.WILLOW_WALL_SIGN.get()));
    public static final DeferredHolder<Item, Item> WILLOW_HANGING_SIGN = ITEMS.register("willow_hanging_sign",
            () -> new HangingSignItem(OWBlocks.WILLOW_HANGING_SIGN.get(), OWBlocks.WILLOW_WALL_HANGING_SIGN.get(), new Item.Properties().stacksTo(16)));
    public static final DeferredHolder<Item, Item> WILLOW_BOAT = ITEMS.register("willow_boat",
            () -> new BoatItem(false, net.tiew.operationWild.entity.vehicle.OWBoatTypes.WILLOW.getValue(), new Item.Properties().stacksTo(1)));
    public static final DeferredHolder<Item, Item> WILLOW_CHEST_BOAT = ITEMS.register("willow_chest_boat",
            () -> new BoatItem(true, net.tiew.operationWild.entity.vehicle.OWBoatTypes.WILLOW.getValue(), new Item.Properties().stacksTo(1)));

    public static final DeferredHolder<Item, Item> CRUSTED_LAVA_BUCKET = ITEMS.register("crusted_lava_bucket",
            () -> new net.tiew.operationWild.item.custom.CrustedLavaBucketItem(new Item.Properties().craftRemainder(net.minecraft.world.item.Items.BUCKET).stacksTo(1)));
    public static final DeferredHolder<Item, Item> BATHYNOME_BUCKET = ITEMS.register("bathynome_bucket",
            () -> new net.tiew.operationWild.item.custom.BathynomeBucketItem(new Item.Properties().component(net.minecraft.core.component.DataComponents.BUCKET_ENTITY_DATA, net.minecraft.world.item.component.CustomData.EMPTY).stacksTo(1)));

    public static void register(IEventBus eventBus) { ITEMS.register(eventBus);}
}
