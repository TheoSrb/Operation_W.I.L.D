package net.tiew.operationWild.datagen;

import net.minecraft.data.PackOutput;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.PackType;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.armortrim.TrimMaterial;
import net.minecraft.world.item.armortrim.TrimMaterials;
import net.minecraft.world.level.block.Block;
import net.neoforged.neoforge.client.model.generators.ItemModelBuilder;
import net.neoforged.neoforge.client.model.generators.ItemModelProvider;
import net.neoforged.neoforge.client.model.generators.ModelFile;
import net.neoforged.neoforge.common.data.ExistingFileHelper;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.tiew.operationWild.OperationWild;
import net.tiew.operationWild.block.OWBlocks;
import net.tiew.operationWild.item.OWItems;

import java.util.LinkedHashMap;

public class OWItemModelProvider extends ItemModelProvider {

    public OWItemModelProvider(PackOutput output, ExistingFileHelper existingFileHelper) {
        super(output, OperationWild.MOD_ID, existingFileHelper);
    }

    @Override
    protected void registerModels() {

        basicItem(OWItems.CRUSTED_LAVA_BUCKET.get());
        basicItem(OWItems.MEDAL_0.get());
        basicItem(OWItems.MEDAL_1.get());
        basicItem(OWItems.MEDAL_2.get());
        basicItem(OWItems.MEDAL_3.get());



        handheldItem(OWItems.EMPTY_SYRINGE);
        handheldItem(OWItems.BLOODY_SYRINGE);

        basicItem(OWItems.SHIPYARD_BLUEPRINT.get());
        var schematic = withExistingParent("upgrade_schematic", mcLoc("item/generated")).texture("layer0", modLoc("item/upgrade_schematic"));
        for (net.tiew.operationWild.entity.misc.SubmarineModule module : net.tiew.operationWild.entity.misc.SubmarineModule.values()) {
            String name = "upgrade_schematic_" + module.id();
            schematic.override()
                    .predicate(modLoc("upgrade_module"), net.tiew.operationWild.item.custom.UpgradeSchematicItem.modelValue(module))
                    .model(withExistingParent(name, mcLoc("item/generated")).texture("layer0", modLoc("item/" + name)))
                    .end();
        }
        withExistingParent("seawraith_blueprint", mcLoc("item/generated")).texture("layer0", modLoc("item/seawraith_blueprint"));
        withExistingParent("seatitan_blueprint", mcLoc("item/generated")).texture("layer0", modLoc("item/seatitan_blueprint"));
        basicItem(OWItems.SEABUG_COCKPIT.get());
        basicItem(OWItems.SEABUG_HULL.get());
        basicItem(OWItems.SEABUG_PORTHOLE.get());


        basicItem(OWItems.PLANT_FIBER.get());
        basicItem(OWItems.LAVENDER_BOUQUET.get());


        basicItem(OWItems.PLANT_EMPRESS_MUSIC_DISC.get());


        basicItem(OWItems.SAVAGE_BERRIES.get());
        basicItem(OWItems.ALPINE_BERRIES.get());
        basicItem(OWItems.BAOBAB_FRUIT.get());
        basicItem(OWItems.DRAGON_FRUIT.get());
        basicItem(OWItems.OPEN_DRAGON_FRUIT.get());
        basicItem(OWItems.MANGO.get());
        bananaItem();

        basicItem(OWItems.JADE.get());
        basicItem(OWItems.RUBY.get());

        basicItem(OWItems.BATTERY.get());
        basicItem(OWItems.HULL_REINFORCEMENT_MODULE_1.get());
        basicItem(OWItems.HULL_REINFORCEMENT_MODULE_2.get());
        basicItem(OWItems.SILENT_LIGHTS_MODULE.get());
        basicItem(OWItems.LONG_RANGE_LIGHTS_MODULE.get());
        basicItem(OWItems.ELECTRIC_INSULATION_MODULE.get());
        basicItem(OWItems.POWER_SAVER_MODULE.get());
        basicItem(OWItems.RECHARGE_TURBINE_MODULE.get());
        basicItem(OWItems.AUTO_REPAIR_MODULE.get());
        basicItem(OWItems.RACING_PROPELLER_MODULE.get());
        basicItem(OWItems.LIGHT_DECOY_MODULE.get());
        basicItem(OWItems.EMERGENCY_EJECTION_MODULE.get());
        basicItem(OWItems.SILENT_ENGINE_MODULE.get());
        basicItem(OWItems.SONAR_MODULE.get());
        basicItem(OWItems.INK_CLOUD_MODULE.get());
        basicItem(OWItems.STEAM_PURGE_MODULE.get());
        basicItem(OWItems.EXTENDED_HOLD_MODULE.get());
        basicItem(OWItems.CHARGING_STATION_MODULE.get());
        basicItem(OWItems.OXYGEN_HALO_MODULE.get());
        basicItem(OWItems.MOTHER_BEACON_MODULE.get());
        basicItem(OWItems.CAPACITOR_MODULE.get());
        basicItem(OWItems.DOUBLE_JUMP_MODULE.get());
        basicItem(OWItems.VERSATILITY_MODULE.get());
        basicItem(OWItems.AUXILIARY_TANK_MODULE.get());
        basicItem(OWItems.HEAVY_SOLES_MODULE.get());
        basicItem(OWItems.TERRAIN_SCANNER_MODULE.get());
        basicItem(OWItems.SEATITAN_BASIC_ARM.get());
        basicItem(OWItems.SEATITAN_ANCHOR_ARM.get());
        basicItem(OWItems.SEATITAN_TRANQUILIZER_ARM.get());
        basicItem(OWItems.SEATITAN_DRILL_ARM.get());
        basicItem(OWItems.SEATITAN_SHIELD_ARM.get());
        basicItem(OWItems.SEATITAN_PULSE_ARM.get());
        basicItem(OWItems.SEATITAN_RIVETER_ARM.get());
        basicItem(OWItems.SEATITAN_RIVET.get());
        basicItem(OWItems.SEATITAN_TRANQUILIZER_DART.get());

        handheldItem(OWItems.JADE_SWORD);
        handheldItem(OWItems.JADE_PICKAXE);
        handheldItem(OWItems.JADE_AXE);
        handheldItem(OWItems.JADE_SHOVEL);
        handheldItem(OWItems.JADE_HOE);

        handheldItem(OWItems.RUBY_SWORD);
        handheldItem(OWItems.RUBY_PICKAXE);
        handheldItem(OWItems.RUBY_AXE);
        handheldItem(OWItems.RUBY_SHOVEL);
        handheldItem(OWItems.RUBY_HOE);


        handheldItem(OWItems.PRIMITIVE_SLINGSHOT);
        handheldItem(OWItems.PRIMITIVE_BOOMERANG);
        handheldItem(OWItems.PRIMITIVE_SICKLE);
        handheldItem(OWItems.MANTIS_SICKLE);
        handheldItem(OWItems.PRIMITIVE_HAMMER);
        handheldItem(OWItems.BEAVER_CHAINSAW).override()
                .predicate(ResourceLocation.fromNamespaceAndPath(OperationWild.MOD_ID, "sawing"), 1.0f)
                .model(withExistingParent("beaver_chainsaw_running", "minecraft:item/handheld")
                        .texture("layer0", ResourceLocation.fromNamespaceAndPath(OperationWild.MOD_ID, "item/beaver_chainsaw_running")))
                .end();
        handheldItem(OWItems.CRAB_CLAW_WRENCH);
        handheldItem(OWItems.MAYA_BLOWPIPE);
        rifleItem(OWItems.SYRINGE_RIFLE, "primitive_syringe_rifle");
        rifleItem(OWItems.SYRINGE_RIFLE_SPY_GLASS, "primitive_syringe_rifle_spy_glass");

        ItemModelBuilder daggerHeld = withExistingParent("reptilian_dagger_held", "minecraft:item/handheld")
                .texture("layer0", ResourceLocation.fromNamespaceAndPath(OperationWild.MOD_ID, "item/reptilian_dagger"));

        withExistingParent(OWItems.REPTILIAN_DAGGER.getId().getPath(), "minecraft:item/handheld")
                .texture("layer0", ResourceLocation.fromNamespaceAndPath(OperationWild.MOD_ID, "item/reptilian_dagger_full"))
                .override()
                .predicate(ResourceLocation.fromNamespaceAndPath(OperationWild.MOD_ID, "selected"), 1.0f)
                .model(daggerHeld)
                .end();

        basicItem(OWItems.TIGER_FUR.get());
        basicItem(OWItems.BOA_TONG.get());
        basicItem(OWItems.PREDATOR_TOOTH.get());
        basicItem(OWItems.VENOMOUS_TOOTH.get());
        basicItem(OWItems.VENOMOUS_GLANDS.get());
        basicItem(OWItems.PEACOCK_FEATHER.get());
        basicItem(OWItems.SHARK_FIN.get());
        basicItem(OWItems.HOOKED_TENTACLE.get());
        basicItem(OWItems.HAMMERHEAD_SHARK_HEAD.get());
        basicItem(OWItems.LION_FUR.get());
        basicItem(OWItems.SCAVENGER_BEAK.get());
        basicItem(OWItems.KERATIN.get());
        basicItem(OWItems.MANTIS_WING.get());
        basicItem(OWItems.ORCA_FIN.get());
        basicItem(OWItems.PRIMATE_HAND.get());
        basicItem(OWItems.MANTA_STING.get());
        basicItem(OWItems.FELINE_CLAW.get());
        basicItem(OWItems.BEAVER_TOOTH.get());
        basicItem(OWItems.BOA_SHED.get());
        basicItem(OWItems.CHAMELEON_ESSENCE.get());
        basicItem(OWItems.PORCUPINE_QUILL.get());
        basicItem(OWItems.SPIDER_CRAB_CLAW.get());
        basicItem(OWItems.SQUIRREL_HIDE.get());
        basicItem(OWItems.CENTIPEDE_CARAPACE.get());
        basicItem(OWItems.CHAMELEON_TONGUE.get());
        basicItem(OWItems.FLAMINGO_FEATHER.get());
        basicItem(OWItems.SCORPION_CLAW.get());
        basicItem(OWItems.SCORPION_STINGER.get());
        basicItem(OWItems.BATHYNOMUS_SHELL.get());
        basicItem(OWItems.OWL_EYE.get());
        basicItem(OWItems.STINGING_FILAMENT.get());
        basicItem(OWItems.BIOLUMINESCENT_JELLY.get());
        basicItem(OWItems.KODIAK_COAT.get());
        basicItem(OWItems.CROCODILE_SCALE.get());
        basicItem(OWItems.CONDOR_FEATHER.get());
        basicItem(OWItems.TOUCAN_BEAK.get());
        basicItem(OWItems.CHITIN.get());
        basicItem(OWItems.ADVENTURER_NOTE.get());
        basicItem(OWItems.MANTIS_ARM.get());
        basicItem(OWItems.ANT_ANTENNA.get());
        basicItem(OWItems.RED_ANT.get());
        basicItem(OWItems.BLACK_ANT.get());
        basicItem(OWItems.BROWN_ANT.get());
        basicItem(OWItems.WHALE_GREASE.get());
        basicItem(OWItems.GIRAFFE_HIDE.get());
        basicItem(OWItems.THICK_LEATHER.get());
        basicItem(OWItems.VERY_THICK_LEATHER.get());
        basicItem(OWItems.GIANT_BONE.get());
        basicItem(OWItems.MOOSE_ANTLER.get());
        basicItem(OWItems.LION_HEART.get());
        basicItem(OWItems.FENNEC_EAR.get());
        basicItem(OWItems.KANGAROO_FOOT.get());
        basicItem(OWItems.TUSK.get());
        basicItem(OWItems.COLOSSAL_SQUID_EYE.get());
        basicItem(OWItems.MOLE_CLAW.get());
        basicItem(OWItems.CASSOWARY_SPUR.get());
        basicItem(OWItems.TOPAZ.get());
        basicItem(OWItems.STEEL_INGOT.get());
        basicItem(OWItems.CRUDE_OIL.get());
        basicItem(OWItems.FUEL_CAN.get());
        basicItem(OWItems.ANGLERFISH_LANTERN.get());
        basicItem(OWItems.TARANTULA_LEG.get());

        basicItem(OWItems.ANIMAL_SOUL.get());

        basicItem(OWItems.TIGER_SADDLE.get());
        basicItem(OWItems.GIRAFFE_PLATFORM.get());
        basicItem(OWItems.WHALE_PLATFORM.get());
        basicItem(OWItems.KODIAK_SADDLE.get());
        basicItem(OWItems.BOA_SADDLE.get());
        basicItem(OWItems.PEACOCK_SADDLE.get());
        basicItem(OWItems.TIGER_SHARK_SADDLE.get());
        basicItem(OWItems.ELEPHANT_SADDLE.get());
        basicItem(OWItems.CROCODILE_SADDLE.get());
        basicItem(OWItems.ORCA_SADDLE.get());
        basicItem(OWItems.CASSOWARY_SADDLE.get());
        basicItem(OWItems.COLOSSAL_SQUID_SADDLE.get());
        basicItem(OWItems.CONDOR_SADDLE.get());
        basicItem(OWItems.GIRAFFE_SADDLE.get());
        basicItem(OWItems.HAMMERHEAD_SHARK_SADDLE.get());
        itemOrStandIn(OWItems.GOBLIN_SHARK_SADDLE.getId(), mcLoc("item/saddle"));
        itemOrStandIn(OWItems.BATHYNOME_BUCKET.getId(), mcLoc("item/cod_bucket"));
        basicItem(OWItems.HIPPOPOTAMUS_SADDLE.get());
        basicItem(OWItems.KANGAROO_SADDLE.get());
        basicItem(OWItems.KOMODO_DRAGON_SADDLE.get());
        basicItem(OWItems.LION_SADDLE.get());
        basicItem(OWItems.MANTA_SADDLE.get());
        basicItem(OWItems.OARFISH_SADDLE.get());
        basicItem(OWItems.ORANGUTAN_SADDLE.get());
        basicItem(OWItems.PRAYING_MANTIS_SADDLE.get());
        basicItem(OWItems.CENTIPEDE_SADDLE.get());
        basicItem(OWItems.SPIDER_CRAB_SADDLE.get());
        basicItem(OWItems.EMPEROR_SCORPION_SADDLE.get());
        basicItem(OWItems.MOOSE_SADDLE.get());
        basicItem(OWItems.BUFFALO_SADDLE.get());
        basicItem(OWItems.RHINOCEROS_SADDLE.get());
        basicItem(OWItems.WALRUS_SADDLE.get());
        basicItem(OWItems.WHALE_SADDLE.get());
        basicItem(OWItems.BOXING_GLOVES.get());

        trimmedArmorItem(OWItems.CAMOUFLAGE_HELMET);
        trimmedArmorItem(OWItems.CAMOUFLAGE_CHESTPLATE);
        trimmedArmorItem(OWItems.CAMOUFLAGE_LEGGINGS);
        trimmedArmorItem(OWItems.CAMOUFLAGE_BOOTS);

        regularArmorItem(OWItems.RESURRECTION_AMULET);

        trimmedArmorItem(OWItems.CHITIN_HELMET);
        trimmedArmorItem(OWItems.CHITIN_CHESTPLATE);
        trimmedArmorItem(OWItems.CHITIN_LEGGINGS);
        trimmedArmorItem(OWItems.CHITIN_BOOTS);
        regularArmorItem(OWItems.SHARK_FLIPPERS);

        regularArmorItem(OWItems.PRIMITIVE_DIVING_HELMET);
        regularArmorItem(OWItems.PRIMITIVE_DIVING_CHESTPLATE);
        regularArmorItem(OWItems.PRIMITIVE_DIVING_LEGGINGS);
        regularArmorItem(OWItems.PRIMITIVE_DIVING_BOOTS);

        trimmedArmorItem(OWItems.JADE_HELMET);
        trimmedArmorItem(OWItems.JADE_CHESTPLATE);
        trimmedArmorItem(OWItems.JADE_LEGGINGS);
        trimmedArmorItem(OWItems.JADE_BOOTS);


        basicItem(OWItems.TRANQUILIZER_ARROW.get());
        basicItem(OWItems.VENOMOUS_ARROW.get());
        basicItem(OWItems.WOODEN_STINGER.get());
        basicItem(OWItems.TRANQUILIZER_WOODEN_STINGER.get());
        basicItem(OWItems.TRANQUILIZER_DART.get());
        basicItem(OWItems.CONCENTRATED_TRANQUILIZER_DART.get());

        basicItem(OWItems.RAW_TIGER.get());
        basicItem(OWItems.COOKED_TIGER.get());
        basicItem(OWItems.RAW_KODIAK.get());
        basicItem(OWItems.COOKED_KODIAK.get());
        basicItem(OWItems.RAW_BOA.get());
        basicItem(OWItems.COOKED_BOA.get());
        basicItem(OWItems.RAW_PEACOCK.get());
        basicItem(OWItems.COOKED_PEACOCK.get());
        basicItem(OWItems.RAW_ELEPHANT.get());
        basicItem(OWItems.COOKED_ELEPHANT.get());
        basicItem(OWItems.RAW_GIRAFFE.get());
        basicItem(OWItems.COOKED_GIRAFFE.get());
        basicItem(OWItems.RAW_HYENA.get());
        basicItem(OWItems.COOKED_HYENA.get());
        basicItem(OWItems.RAW_KANGAROO.get());
        basicItem(OWItems.COOKED_KANGAROO.get());
        basicItem(OWItems.RAW_RHINOCEROS.get());
        basicItem(OWItems.COOKED_RHINOCEROS.get());
        basicItem(OWItems.RAW_MOOSE.get());
        basicItem(OWItems.COOKED_MOOSE.get());
        basicItem(OWItems.RAW_LION.get());
        basicItem(OWItems.COOKED_LION.get());
        basicItem(OWItems.RAW_GORILLA.get());
        basicItem(OWItems.COOKED_GORILLA.get());
        basicItem(OWItems.RAW_ORANGUTAN.get());
        basicItem(OWItems.COOKED_ORANGUTAN.get());
        basicItem(OWItems.RAW_RED_PANDA.get());
        basicItem(OWItems.COOKED_RED_PANDA.get());
        basicItem(OWItems.RAW_SLOTH.get());
        basicItem(OWItems.COOKED_SLOTH.get());
        basicItem(OWItems.RAW_MOLE.get());
        basicItem(OWItems.COOKED_MOLE.get());
        basicItem(OWItems.RAW_FENNEC.get());
        basicItem(OWItems.COOKED_FENNEC.get());
        basicItem(OWItems.RAW_HIPPOPOTAMUS.get());
        basicItem(OWItems.COOKED_HIPPOPOTAMUS.get());
        basicItem(OWItems.RAW_CROCODILE.get());
        basicItem(OWItems.COOKED_CROCODILE.get());
        basicItem(OWItems.RAW_KOMODO_DRAGON.get());
        basicItem(OWItems.COOKED_KOMODO_DRAGON.get());
        basicItem(OWItems.RAW_CHAMELEON.get());
        basicItem(OWItems.COOKED_CHAMELEON.get());
        basicItem(OWItems.RAW_PRAYING_MANTIS.get());
        basicItem(OWItems.COOKED_PRAYING_MANTIS.get());
        basicItem(OWItems.RAW_CASSOWARY.get());
        basicItem(OWItems.COOKED_CASSOWARY.get());
        basicItem(OWItems.RAW_CONDOR.get());
        basicItem(OWItems.COOKED_CONDOR.get());
        basicItem(OWItems.RAW_VULTURE.get());
        basicItem(OWItems.COOKED_VULTURE.get());
        basicItem(OWItems.RAW_TOUCAN.get());
        basicItem(OWItems.COOKED_TOUCAN.get());
        basicItem(OWItems.RAW_WALRUS.get());
        basicItem(OWItems.COOKED_WALRUS.get());
        basicItem(OWItems.RAW_ORCA.get());
        basicItem(OWItems.COOKED_ORCA.get());
        basicItem(OWItems.RAW_WHALE.get());
        basicItem(OWItems.COOKED_WHALE.get());
        basicItem(OWItems.RAW_COLOSSAL_SQUID.get());
        basicItem(OWItems.COOKED_COLOSSAL_SQUID.get());
        basicItem(OWItems.RAW_HAMMERHEAD_SHARK.get());
        basicItem(OWItems.COOKED_HAMMERHEAD_SHARK.get());
        basicItem(OWItems.RAW_MANTA.get());
        basicItem(OWItems.COOKED_MANTA.get());
        basicItem(OWItems.RAW_OARFISH.get());
        basicItem(OWItems.COOKED_OARFISH.get());

        simpleBlockItemBlockTexture(OWBlocks.CAMELLIA);
        simpleBlockItemBlockTexture(OWBlocks.LAVENDER);
        withExistingParent("reed", mcLoc("item/generated")).texture("layer0", modLoc("block/reed_top"));

        withExistingParent(OWItems.KODIAK_SPAWN_EGG.getId().getPath(), mcLoc("item/template_spawn_egg"));
        withExistingParent(OWItems.KANGAROO_SPAWN_EGG.getId().getPath(), mcLoc("item/template_spawn_egg"));
        withExistingParent(OWItems.TIGER_SPAWN_EGG.getId().getPath(), mcLoc("item/template_spawn_egg"));
        withExistingParent(OWItems.CROCODILE_SPAWN_EGG.getId().getPath(), mcLoc("item/template_spawn_egg"));
        withExistingParent(OWItems.ORCA_SPAWN_EGG.getId().getPath(), mcLoc("item/template_spawn_egg"));
        withExistingParent(OWItems.BOA_SPAWN_EGG.getId().getPath(), mcLoc("item/template_spawn_egg"));
        withExistingParent(OWItems.ELEPHANT_SPAWN_EGG.getId().getPath(), mcLoc("item/template_spawn_egg"));
        withExistingParent(OWItems.RED_PANDA_SPAWN_EGG.getId().getPath(), mcLoc("item/template_spawn_egg"));
        withExistingParent(OWItems.CHAMELEON_SPAWN_EGG.getId().getPath(), mcLoc("item/template_spawn_egg"));
        withExistingParent(OWItems.TARANTULA_SPAWN_EGG.getId().getPath(), mcLoc("item/template_spawn_egg"));
        withExistingParent(OWItems.GORILLA_SPAWN_EGG.getId().getPath(), mcLoc("item/template_spawn_egg"));
        withExistingParent(OWItems.HIPPOPOTAMUS_SPAWN_EGG.getId().getPath(), mcLoc("item/template_spawn_egg"));
        withExistingParent(OWItems.LION_SPAWN_EGG.getId().getPath(), mcLoc("item/template_spawn_egg"));
        withExistingParent(OWItems.PEACOCK_SPAWN_EGG.getId().getPath(), mcLoc("item/template_spawn_egg"));
        withExistingParent(OWItems.CONDOR_SPAWN_EGG.getId().getPath(), mcLoc("item/template_spawn_egg"));
        withExistingParent(OWItems.GIRAFFE_SPAWN_EGG.getId().getPath(), mcLoc("item/template_spawn_egg"));
        withExistingParent(OWItems.WHALE_SPAWN_EGG.getId().getPath(), mcLoc("item/template_spawn_egg"));
        withExistingParent(OWItems.RHINOCEROS_SPAWN_EGG.getId().getPath(), mcLoc("item/template_spawn_egg"));
        withExistingParent(OWItems.WALRUS_SPAWN_EGG.getId().getPath(), mcLoc("item/template_spawn_egg"));
        withExistingParent(OWItems.MANTA_SPAWN_EGG.getId().getPath(), mcLoc("item/template_spawn_egg"));
        withExistingParent(OWItems.OARFISH_SPAWN_EGG.getId().getPath(), mcLoc("item/template_spawn_egg"));
        withExistingParent(OWItems.JELLYFISH_SPAWN_EGG.getId().getPath(), mcLoc("item/template_spawn_egg"));
        withExistingParent(OWItems.SLOTH_SPAWN_EGG.getId().getPath(), mcLoc("item/template_spawn_egg"));
        withExistingParent(OWItems.ORANGUTAN_SPAWN_EGG.getId().getPath(), mcLoc("item/template_spawn_egg"));
        withExistingParent(OWItems.MOLE_SPAWN_EGG.getId().getPath(), mcLoc("item/template_spawn_egg"));
        withExistingParent(OWItems.FENNEC_SPAWN_EGG.getId().getPath(), mcLoc("item/template_spawn_egg"));
        withExistingParent(OWItems.PORCUPINE_SPAWN_EGG.getId().getPath(), mcLoc("item/template_spawn_egg"));
        withExistingParent(OWItems.OWL_SPAWN_EGG.getId().getPath(), mcLoc("item/template_spawn_egg"));
        withExistingParent(OWItems.HAMMERHEAD_SHARK_SPAWN_EGG.getId().getPath(), mcLoc("item/template_spawn_egg"));
        withExistingParent(OWItems.GOBLIN_SHARK_SPAWN_EGG.getId().getPath(), mcLoc("item/template_spawn_egg"));
        withExistingParent(OWItems.ANGLERFISH_SPAWN_EGG.getId().getPath(), mcLoc("item/template_spawn_egg"));
        withExistingParent(OWItems.BATHYNOME_SPAWN_EGG.getId().getPath(), mcLoc("item/template_spawn_egg"));
        withExistingParent(OWItems.VULTURE_SPAWN_EGG.getId().getPath(), mcLoc("item/template_spawn_egg"));
        withExistingParent(OWItems.TOUCAN_SPAWN_EGG.getId().getPath(), mcLoc("item/template_spawn_egg"));
        withExistingParent(OWItems.KOMODO_DRAGON_SPAWN_EGG.getId().getPath(), mcLoc("item/template_spawn_egg"));
        withExistingParent(OWItems.CASSOWARY_SPAWN_EGG.getId().getPath(), mcLoc("item/template_spawn_egg"));
        withExistingParent(OWItems.PRAYING_MANTIS_SPAWN_EGG.getId().getPath(), mcLoc("item/template_spawn_egg"));
        withExistingParent(OWItems.CENTIPEDE_SPAWN_EGG.getId().getPath(), mcLoc("item/template_spawn_egg"));
        withExistingParent(OWItems.SPIDER_CRAB_SPAWN_EGG.getId().getPath(), mcLoc("item/template_spawn_egg"));
        withExistingParent(OWItems.EMPEROR_SCORPION_SPAWN_EGG.getId().getPath(), mcLoc("item/template_spawn_egg"));
        withExistingParent(OWItems.MOOSE_SPAWN_EGG.getId().getPath(), mcLoc("item/template_spawn_egg"));
        withExistingParent(OWItems.BUFFALO_SPAWN_EGG.getId().getPath(), mcLoc("item/template_spawn_egg"));
        withExistingParent(OWItems.COLOSSAL_SQUID_SPAWN_EGG.getId().getPath(), mcLoc("item/template_spawn_egg"));


        saplingItem(OWBlocks.REDWOOD_SAPLING);
        buttonItem(OWBlocks.REDWOOD_BUTTON, OWBlocks.REDWOOD_PLANKS);
        fenceItem(OWBlocks.REDWOOD_FENCE, OWBlocks.REDWOOD_PLANKS);
        basicItem(OWItems.BIOLUMINESCENT_BULB.get());
        basicItem(OWBlocks.ABYSSAL_KELP.get().asItem());
        basicItem(OWBlocks.GLOWING_KELP.get().asItem());
        basicItem(OWBlocks.ABYSSAL_ALGAE.get().asItem());
        basicItem(OWBlocks.ABYSSAL_FERN.get().asItem());
        basicItem(OWBlocks.TALL_ABYSSAL_ALGAE.get().asItem());
        basicItem(OWBlocks.TALL_ABYSSAL_FERN.get().asItem());
        basicItem(OWBlocks.ABYSSAL_FLOWER.get().asItem());
        basicItem(OWBlocks.ABYSSAL_MUSHROOM.get().asItem());
        basicItem(OWBlocks.MIDNIGHT_ALGAE.get().asItem());
        basicItem(OWBlocks.TALL_MIDNIGHT_ALGAE.get().asItem());
        basicItem(OWBlocks.MIDNIGHT_ANEMONE.get().asItem());
        basicItem(OWBlocks.MIDNIGHT_FLOWER.get().asItem());
        basicItem(OWBlocks.GIANT_TUBE_WORMS.get().asItem());
        basicItem(OWBlocks.BLAZING_CORAL.get().asItem());
        basicItem(OWBlocks.SULFUR_SPONGE.get().asItem());
        basicItem(OWBlocks.RED_ALGAE.get().asItem());
        basicItem(OWBlocks.PURPLE_ALGAE.get().asItem());
        basicItem(OWBlocks.REDWOOD_DOOR.asItem());
        basicItem(OWItems.REDWOOD_SIGN.get());
        basicItem(OWItems.REDWOOD_HANGING_SIGN.get());
        basicItem(OWItems.REDWOOD_BOAT.get());
        basicItem(OWItems.REDWOOD_CHEST_BOAT.get());

        saplingItem(OWBlocks.EBONY_SAPLING);
        buttonItem(OWBlocks.EBONY_BUTTON, OWBlocks.EBONY_PLANKS);
        fenceItem(OWBlocks.EBONY_FENCE, OWBlocks.EBONY_PLANKS);
        basicItem(OWBlocks.EBONY_DOOR.asItem());
        basicItem(OWItems.EBONY_SIGN.get());
        basicItem(OWItems.EBONY_HANGING_SIGN.get());
        basicItem(OWItems.EBONY_BOAT.get());
        basicItem(OWItems.EBONY_CHEST_BOAT.get());
        saplingItem(OWBlocks.CYPRESS_SAPLING);
        buttonItem(OWBlocks.CYPRESS_BUTTON, OWBlocks.CYPRESS_PLANKS);
        fenceItem(OWBlocks.CYPRESS_FENCE, OWBlocks.CYPRESS_PLANKS);
        basicItem(OWBlocks.CYPRESS_DOOR.asItem());
        basicItem(OWItems.CYPRESS_SIGN.get());
        basicItem(OWItems.CYPRESS_HANGING_SIGN.get());
        basicItem(OWItems.CYPRESS_BOAT.get());
        basicItem(OWItems.CYPRESS_CHEST_BOAT.get());
        saplingItem(OWBlocks.BAOBAB_SAPLING);
        buttonItem(OWBlocks.BAOBAB_BUTTON, OWBlocks.BAOBAB_PLANKS);
        fenceItem(OWBlocks.BAOBAB_FENCE, OWBlocks.BAOBAB_PLANKS);
        basicItem(OWBlocks.BAOBAB_DOOR.asItem());
        basicItem(OWItems.BAOBAB_SIGN.get());
        basicItem(OWItems.BAOBAB_HANGING_SIGN.get());
        basicItem(OWItems.BAOBAB_BOAT.get());
        basicItem(OWItems.BAOBAB_CHEST_BOAT.get());
        saplingItem(OWBlocks.PINE_SAPLING);
        buttonItem(OWBlocks.PINE_BUTTON, OWBlocks.PINE_PLANKS);
        fenceItem(OWBlocks.PINE_FENCE, OWBlocks.PINE_PLANKS);
        basicItem(OWBlocks.PINE_DOOR.asItem());
        basicItem(OWItems.PINE_SIGN.get());
        basicItem(OWItems.PINE_HANGING_SIGN.get());
        basicItem(OWItems.PINE_BOAT.get());
        basicItem(OWItems.PINE_CHEST_BOAT.get());
        saplingItem(OWBlocks.LARCH_SAPLING);
        buttonItem(OWBlocks.LARCH_BUTTON, OWBlocks.LARCH_PLANKS);
        fenceItem(OWBlocks.LARCH_FENCE, OWBlocks.LARCH_PLANKS);
        basicItem(OWBlocks.LARCH_DOOR.asItem());
        basicItem(OWItems.LARCH_SIGN.get());
        basicItem(OWItems.LARCH_HANGING_SIGN.get());
        basicItem(OWItems.LARCH_BOAT.get());
        basicItem(OWItems.LARCH_CHEST_BOAT.get());
        saplingItem(OWBlocks.PALM_SAPLING);
        buttonItem(OWBlocks.PALM_BUTTON, OWBlocks.PALM_PLANKS);
        fenceItem(OWBlocks.PALM_FENCE, OWBlocks.PALM_PLANKS);
        basicItem(OWBlocks.PALM_DOOR.asItem());
        basicItem(OWItems.PALM_SIGN.get());
        basicItem(OWItems.PALM_HANGING_SIGN.get());
        basicItem(OWItems.PALM_BOAT.get());
        basicItem(OWItems.PALM_CHEST_BOAT.get());
        basicItem(OWItems.DATES.get());
        saplingItem(OWBlocks.WILLOW_SAPLING);
        buttonItem(OWBlocks.WILLOW_BUTTON, OWBlocks.WILLOW_PLANKS);
        fenceItem(OWBlocks.WILLOW_FENCE, OWBlocks.WILLOW_PLANKS);
        basicItem(OWBlocks.WILLOW_DOOR.asItem());
        basicItem(OWItems.WILLOW_SIGN.get());
        basicItem(OWItems.WILLOW_HANGING_SIGN.get());
        basicItem(OWItems.WILLOW_BOAT.get());
        basicItem(OWItems.WILLOW_CHEST_BOAT.get());

    }

    public void buttonItem(DeferredBlock<?> block, DeferredBlock<Block> baseBlock) {
        this.withExistingParent(block.getId().getPath(), mcLoc("block/button_inventory"))
                .texture("texture", ResourceLocation.fromNamespaceAndPath(OperationWild.MOD_ID,
                        "block/" + baseBlock.getId().getPath()));
    }

    public void fenceItem(DeferredBlock<?> block, DeferredBlock<Block> baseBlock) {
        this.withExistingParent(block.getId().getPath(), mcLoc("block/fence_inventory"))
                .texture("texture", ResourceLocation.fromNamespaceAndPath(OperationWild.MOD_ID,
                        "block/" + baseBlock.getId().getPath()));
    }

    public void wallItem(DeferredBlock<?> block, DeferredBlock<Block> baseBlock) {
        this.withExistingParent(block.getId().getPath(), mcLoc("block/wall_inventory"))
                .texture("wall", ResourceLocation.fromNamespaceAndPath(OperationWild.MOD_ID,
                        "block/" + baseBlock.getId().getPath()));
    }

    private ItemModelBuilder saplingItem(DeferredBlock<Block> item) {
        return withExistingParent(item.getId().getPath(),
                ResourceLocation.parse("item/generated")).texture("layer0",
                ResourceLocation.fromNamespaceAndPath(OperationWild.MOD_ID, "block/" + item.getId().getPath()));
    }

    private static LinkedHashMap<ResourceKey<TrimMaterial>, Float> trimMaterials = new LinkedHashMap<>();

    static {
        trimMaterials.put(TrimMaterials.QUARTZ, 0.1F);
        trimMaterials.put(TrimMaterials.IRON, 0.2F);
        trimMaterials.put(TrimMaterials.NETHERITE, 0.3F);
        trimMaterials.put(TrimMaterials.REDSTONE, 0.4F);
        trimMaterials.put(TrimMaterials.COPPER, 0.5F);
        trimMaterials.put(TrimMaterials.GOLD, 0.6F);
        trimMaterials.put(TrimMaterials.EMERALD, 0.7F);
        trimMaterials.put(TrimMaterials.DIAMOND, 0.8F);
        trimMaterials.put(TrimMaterials.LAPIS, 0.9F);
        trimMaterials.put(TrimMaterials.AMETHYST, 1.0F);
    }

    private ItemModelBuilder simpleBlockItemBlockTexture(DeferredHolder<Block, Block> item) {
        return withExistingParent(item.getId().getPath(),
                ResourceLocation.parse("item/generated")).texture("layer0",
                ResourceLocation.fromNamespaceAndPath(OperationWild.MOD_ID, "block/" + item.getId().getPath()));
    }

    private ItemModelBuilder rifleItem(DeferredHolder<Item, Item> item, String texture) {
        return withExistingParent(item.getId().getPath(), ResourceLocation.parse("item/generated"))
                .texture("layer0", ResourceLocation.fromNamespaceAndPath(OperationWild.MOD_ID, "item/" + texture))
                .transforms()
                .transform(ItemDisplayContext.THIRD_PERSON_RIGHT_HAND).rotation(0, -90, 45).translation(0, 1.5f, -1.5f).scale(0.9f).end()
                .transform(ItemDisplayContext.THIRD_PERSON_LEFT_HAND).rotation(0, 90, -45).translation(0, 1.5f, -1.5f).scale(0.9f).end()
                .transform(ItemDisplayContext.FIRST_PERSON_RIGHT_HAND).rotation(0, -90, 45).translation(1.13f, 3.2f, 1.13f).scale(0.68f).end()
                .transform(ItemDisplayContext.FIRST_PERSON_LEFT_HAND).rotation(0, 90, -45).translation(1.13f, 3.2f, 1.13f).scale(0.68f).end()
                .end();
    }

    private ItemModelBuilder handheldItem(DeferredHolder<Item, Item> item) {
        return withExistingParent(item.getId().getPath(),
                ResourceLocation.parse("item/handheld")).texture("layer0",
                ResourceLocation.fromNamespaceAndPath(OperationWild.MOD_ID, "item/" + item.getId().getPath()));
    }

    private void trimmedArmorItem(DeferredHolder<Item, Item> itemRegistryObject) {
        final String MOD_ID = OperationWild.MOD_ID;

        if (itemRegistryObject.get() instanceof ArmorItem armorItem) {
            trimMaterials.forEach((trimMaterial, value) -> {
                float trimValue = value;

                String armorType = switch (armorItem.getEquipmentSlot()) {
                    case HEAD -> "helmet";
                    case CHEST -> "chestplate";
                    case LEGS -> "leggings";
                    case FEET -> "boots";
                    default -> "";
                };

                String armorItemPath = armorItem.toString();
                String trimPath = "trims/items/" + armorType + "_trim_" + trimMaterial.location().getPath();
                String currentTrimName = armorItemPath + "_" + trimMaterial.location().getPath() + "_trim";
                ResourceLocation armorItemResLoc = ResourceLocation.parse(armorItemPath);
                ResourceLocation trimResLoc = ResourceLocation.parse(trimPath);
                ResourceLocation trimNameResLoc = ResourceLocation.parse(currentTrimName);

                existingFileHelper.trackGenerated(trimResLoc, PackType.CLIENT_RESOURCES, ".png", "textures");

                getBuilder(currentTrimName)
                        .parent(new ModelFile.UncheckedModelFile("item/generated"))
                        .texture("layer0", armorItemResLoc.getNamespace() + ":item/" + armorItemResLoc.getPath())
                        .texture("layer1", trimResLoc);

                this.withExistingParent(itemRegistryObject.getId().getPath(),
                                mcLoc("item/generated"))
                        .override()
                        .model(new ModelFile.UncheckedModelFile(trimNameResLoc.getNamespace() + ":item/" + trimNameResLoc.getPath()))
                        .predicate(mcLoc("trim_type"), trimValue).end()
                        .texture("layer0",
                                ResourceLocation.fromNamespaceAndPath(MOD_ID,
                                        "item/" + itemRegistryObject.getId().getPath()));
            });
        }
    }

    private void bananaItem() {
        ItemModelBuilder banana = withExistingParent(OWItems.BANANA.getId().getPath(), "minecraft:item/generated")
                .texture("layer0", ResourceLocation.fromNamespaceAndPath(OperationWild.MOD_ID, "item/banana_green"));
        for (net.tiew.operationWild.item.custom.BananaItem.Ripeness ripeness : net.tiew.operationWild.item.custom.BananaItem.Ripeness.values()) {
            if (ripeness == net.tiew.operationWild.item.custom.BananaItem.Ripeness.GREEN) continue;
            String name = "banana_" + ripeness.getId();
            banana.override()
                    .predicate(ResourceLocation.fromNamespaceAndPath(OperationWild.MOD_ID, "ripeness"), ripeness.getModelValue())
                    .model(withExistingParent(name, "minecraft:item/generated")
                            .texture("layer0", ResourceLocation.fromNamespaceAndPath(OperationWild.MOD_ID, "item/" + name)))
                    .end();
        }
    }

    private void itemOrStandIn(ResourceLocation item, ResourceLocation standIn) {
        ResourceLocation own = item.withPrefix("item/");
        boolean painted = existingFileHelper.exists(own, PackType.CLIENT_RESOURCES, ".png", "textures");
        withExistingParent(item.getPath(), mcLoc("item/generated")).texture("layer0", painted ? own : standIn);
    }

    private void regularArmorItem(DeferredHolder<Item, Item> itemRegistryObject) {
        final String MOD_ID = OperationWild.MOD_ID;

        if (itemRegistryObject.get() instanceof ArmorItem armorItem) {
            String armorType = switch (armorItem.getEquipmentSlot()) {
                case HEAD -> "helmet";
                case CHEST -> "chestplate";
                case LEGS -> "leggings";
                case FEET -> "boots";
                default -> "";
            };

            this.withExistingParent(itemRegistryObject.getId().getPath(),
                            mcLoc("item/generated"))
                    .texture("layer0",
                            ResourceLocation.fromNamespaceAndPath(MOD_ID,
                                    "item/" + itemRegistryObject.getId().getPath()));
        }
    }
}