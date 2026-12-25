package net.tiew.operationWild.item;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.*;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.tiew.operationWild.entity.misc.SubmarineModule;
import net.tiew.operationWild.OperationWild;
import net.tiew.operationWild.OperationWild;
import net.tiew.operationWild.block.OWBlocks;
import net.tiew.operationWild.entity.OWEntityRegistry;
import net.tiew.operationWild.item.custom.*;
import net.tiew.operationWild.item.custom.platinum_tools.PlatinumPlatedSwordItem;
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


    public static final DeferredHolder<Item, Item> SEABUG_COCKPIT = ITEMS.register("seabug_cockpit", () -> new Item(new Item.Properties().stacksTo(1).rarity(Rarity.RARE)));
    public static final DeferredHolder<Item, Item> SEABUG_HULL = ITEMS.register("seabug_hull", () -> new Item(new Item.Properties().stacksTo(1).rarity(Rarity.RARE)));
    public static final DeferredHolder<Item, Item> SEABUG_PORTHOLE = ITEMS.register("seabug_porthole", () -> new Item(new Item.Properties().stacksTo(1).rarity(Rarity.RARE)));

    public static final DeferredHolder<Item, Item> SEABUG = ITEMS.register("seabug", () -> new net.tiew.operationWild.item.custom.SubmarineItem(() -> net.tiew.operationWild.entity.OWEntityRegistry.SEABUG.get(), new Item.Properties().stacksTo(1).rarity(Rarity.EPIC)));





    public static final DeferredHolder<Item, Item> PLANT_FIBER = ITEMS.register("plant_fiber", () -> new Item(new Item.Properties()));

    public static final DeferredHolder<Item, Item> LAVENDER_BOUQUET = ITEMS.register("lavender_bouquet", () -> new Item(new Item.Properties()));

    public static final DeferredHolder<Item, Item> JADE = ITEMS.register("jade", () -> new Item(new Item.Properties()));
    public static final DeferredHolder<Item, Item> RUBY = ITEMS.register("ruby", () -> new Item(new Item.Properties()));
    public static final DeferredHolder<Item, Item> PLATINUM_INGOT = ITEMS.register("platinum_ingot", () -> new Item(new Item.Properties()));


    public static final DeferredHolder<Item, Item> BATTERY = ITEMS.register("battery", () -> new Item(new Item.Properties().stacksTo(16).durability(100)));
    public static final DeferredHolder<Item, Item> HULL_REINFORCEMENT_MODULE_1 = ITEMS.register("hull_reinforcement_module_1", () -> new SubmarineModuleItem(SubmarineModule.HULL_REINFORCEMENT_1, new Item.Properties().stacksTo(1)));
    public static final DeferredHolder<Item, Item> HORIZONTAL_BOOST_MODULE = ITEMS.register("horizontal_boost_module", () -> new SubmarineModuleItem(SubmarineModule.HORIZONTAL_BOOST, new Item.Properties().stacksTo(1)));
    public static final DeferredHolder<Item, Item> HULL_REINFORCEMENT_MODULE_2 = ITEMS.register("hull_reinforcement_module_2", () -> new SubmarineModuleItem(SubmarineModule.HULL_REINFORCEMENT_2, new Item.Properties().stacksTo(1)));
    public static final DeferredHolder<Item, Item> ELECTRIC_INSULATION_MODULE = ITEMS.register("electric_insulation_module", () -> new SubmarineModuleItem(SubmarineModule.ELECTRIC_INSULATION, new Item.Properties().stacksTo(1)));
    public static final DeferredHolder<Item, Item> POWER_SAVER_MODULE = ITEMS.register("power_saver_module", () -> new SubmarineModuleItem(SubmarineModule.POWER_SAVER, new Item.Properties().stacksTo(1)));
    public static final DeferredHolder<Item, Item> RECHARGE_TURBINE_MODULE = ITEMS.register("recharge_turbine_module", () -> new SubmarineModuleItem(SubmarineModule.RECHARGE_TURBINE, new Item.Properties().stacksTo(1)));
    public static final DeferredHolder<Item, Item> AUTO_REPAIR_MODULE = ITEMS.register("auto_repair_module", () -> new SubmarineModuleItem(SubmarineModule.AUTO_REPAIR, new Item.Properties().stacksTo(1)));
    public static final DeferredHolder<Item, Item> LONG_RANGE_LIGHTS_MODULE = ITEMS.register("long_range_lights_module", () -> new SubmarineModuleItem(SubmarineModule.LONG_RANGE_LIGHTS, new Item.Properties().stacksTo(1)));
    public static final DeferredHolder<Item, Item> SILENT_LIGHTS_MODULE = ITEMS.register("silent_lights_module", () -> new SubmarineModuleItem(SubmarineModule.SILENT_LIGHTS, new Item.Properties().stacksTo(1)));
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



    public static final DeferredHolder<Item, Item> PLATINUM_PLATED_RUBY_SWORD = ITEMS.register("platinum_plated_ruby_sword", () -> new PlatinumPlatedSwordItem(OWToolsTiers.RUBY,  new Item.Properties().attributes(SwordItem.createAttributes(OWToolsTiers.RUBY, 3, -2.4f))));
    public static final DeferredHolder<Item, Item> PLATINUM_PLATED_RUBY_PICKAXE = ITEMS.register("platinum_plated_ruby_pickaxe", () -> new PickaxeItem(OWToolsTiers.RUBY,  new Item.Properties().attributes(PickaxeItem.createAttributes(OWToolsTiers.RUBY, 1, -2.8f))));


    public static final DeferredHolder<Item, Item> SAVAGE_BERRIES = ITEMS.register("savage_berries", () -> new ItemNameBlockItem(OWBlocks.SAVAGE_BERRY_BUSH.get(), new Item.Properties().food(OWFoodsProperties.SAVAGE_BERRIES)));




    public static final DeferredHolder<Item, Item> PLANT_EMPRESS_MUSIC_DISC = ITEMS.register("plant_empress_music_disc", () -> new Item(new Item.Properties().jukeboxPlayable(OWSounds.PLANT_EMPRESS_THEME_LITE_KEY).stacksTo(1).rarity(Rarity.RARE)));




    // Mob Loots
    public static final DeferredHolder<Item, Item> TIGER_FUR = ITEMS.register("tiger_fur", () -> new Item(new Item.Properties()));
    public static final DeferredHolder<Item, Item> BOA_TONG = ITEMS.register("boa_tong", () -> new Item(new Item.Properties()));
    public static final DeferredHolder<Item, Item> PREDATOR_TOOTH = ITEMS.register("predator_tooth", () -> new Item(new Item.Properties()));
    public static final DeferredHolder<Item, Item> VENOMOUS_TOOTH = ITEMS.register("venomous_tooth", () -> new Item(new Item.Properties()));
    public static final DeferredHolder<Item, Item> VENOMOUS_GLANDS = ITEMS.register("venomous_glands", () -> new Item(new Item.Properties()));
    public static final DeferredHolder<Item, Item> PEACOCK_FEATHER = ITEMS.register("peacock_feather", () -> new Item(new Item.Properties()));
    public static final DeferredHolder<Item, Item> SHARK_FIN = ITEMS.register("shark_fin", () -> new Item(new Item.Properties()));
    public static final DeferredHolder<Item, Item> STINGING_FILAMENT = ITEMS.register("stinging_filament", () -> new Item(new Item.Properties()));
    public static final DeferredHolder<Item, Item> BIOLUMINESCENT_JELLY = ITEMS.register("bioluminescent_jelly", () -> new Item(new Item.Properties()));
    public static final DeferredHolder<Item, Item> KODIAK_COAT = ITEMS.register("kodiak_coat", () -> new Item(new Item.Properties()));
    public static final DeferredHolder<Item, Item> CROCODILE_SCALE = ITEMS.register("crocodile_scale", () -> new Item(new Item.Properties()));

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

    public static final DeferredHolder<Item, Item> PRIMITIVE_DIVING_HELMET = ITEMS.register("primitive_diving_helmet", () -> new DivingSuitItem(OWArmorMaterials.PRIMITIVE_DIVING_SUIT_ARMOR_MATERIAL, ArmorItem.Type.HELMET, new Item.Properties().durability(ArmorItem.Type.HELMET.getDurability(15))));
    public static final DeferredHolder<Item, Item> PRIMITIVE_DIVING_CHESTPLATE = ITEMS.register("primitive_diving_chestplate", () -> new DivingSuitItem(OWArmorMaterials.PRIMITIVE_DIVING_SUIT_ARMOR_MATERIAL, ArmorItem.Type.CHESTPLATE, new Item.Properties().durability(ArmorItem.Type.CHESTPLATE.getDurability(15))));
    public static final DeferredHolder<Item, Item> PRIMITIVE_DIVING_LEGGINGS = ITEMS.register("primitive_diving_leggings", () -> new DivingSuitItem(OWArmorMaterials.PRIMITIVE_DIVING_SUIT_ARMOR_MATERIAL, ArmorItem.Type.LEGGINGS, new Item.Properties().durability(ArmorItem.Type.LEGGINGS.getDurability(15))));
    public static final DeferredHolder<Item, Item> PRIMITIVE_DIVING_BOOTS = ITEMS.register("primitive_diving_boots", () -> new DivingSuitItem(OWArmorMaterials.PRIMITIVE_DIVING_SUIT_ARMOR_MATERIAL, ArmorItem.Type.BOOTS, new Item.Properties().durability(ArmorItem.Type.BOOTS.getDurability(15))));


    public static final DeferredHolder<Item, Item> PRIMITIVE_SPEAR = ITEMS.register("primitive_spear", () -> new PrimitiveSpearItem(new Item.Properties().stacksTo(1).durability(211).attributes(SwordItem.createAttributes(OWToolsTiers.PRIMITIVE, 5, -3.0f))));
    public static final DeferredHolder<Item, Item> PRIMITIVE_BOOMERANG = ITEMS.register("primitive_boomerang", () -> new PrimitiveBoomerangItem(new Item.Properties().stacksTo(1).durability(211)));
    public static final DeferredHolder<Item, Item> PRIMITIVE_ELECTRIC_MACE = ITEMS.register("primitive_electric_mace", () -> new net.tiew.operationWild.item.custom.PrimitiveElectricMaceItem(new Item.Properties().stacksTo(1).durability(211).attributes(SwordItem.createAttributes(OWToolsTiers.PRIMITIVE, 4, -3.0f))));
    public static final DeferredHolder<Item, Item> PRIMITIVE_SLINGSHOT = ITEMS.register("primitive_slingshot", () -> new PrimitiveSlingshotItem(new Item.Properties().stacksTo(1).durability(211)));
    public static final DeferredHolder<Item, Item> PRIMITIVE_SICKLE = ITEMS.register("primitive_sickle", () -> new PrimitiveSickleItem(new Item.Properties().stacksTo(1).durability(211)));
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
    public static final DeferredHolder<Item, Item> HAMMERHEAD_SHARK_SPAWN_EGG = ITEMS.register("hammerhead_shark_spawn_egg",
            () -> new DeferredSpawnEggItem(OWEntityRegistry.HAMMERHEAD_SHARK, 0x767265, 0xd6d1c2, new Item.Properties()));
    public static final DeferredHolder<Item, Item> CASSOWARY_SPAWN_EGG = ITEMS.register("cassowary_spawn_egg",
            () -> new DeferredSpawnEggItem(OWEntityRegistry.CASSOWARY, 0x474C57, 0x68B9D4, new Item.Properties()));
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


    public static void register(IEventBus eventBus) { ITEMS.register(eventBus);}
}
