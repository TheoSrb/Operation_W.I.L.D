package net.tiew.operationWild.datagen;

import net.minecraft.advancements.*;
import net.minecraft.advancements.critereon.*;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.PackOutput;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.biome.Biome;
import net.neoforged.neoforge.common.data.AdvancementProvider;
import net.neoforged.neoforge.common.data.ExistingFileHelper;
import net.tiew.operationWild.worldgen.biome.OWBiomes;
import net.tiew.operationWild.OperationWild;
import net.tiew.operationWild.block.OWBlocks;
import net.tiew.operationWild.entity.OWEntityRegistry;
import net.tiew.operationWild.item.OWItems;
import net.tiew.operationWild.manuscript.OWManuscriptBiomes;
import net.tiew.operationWild.worldgen.OWBiomeModifiers;

import java.util.Collection;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.function.Consumer;

public class OWAdvancementProvider extends AdvancementProvider {

    public OWAdvancementProvider(PackOutput output, CompletableFuture<HolderLookup.Provider> registries, ExistingFileHelper existingFileHelper) {
        super(output, registries, existingFileHelper, List.of(new OWAdvancements()));
    }

    public static class OWAdvancements implements AdvancementGenerator {

        @Override
        public void generate(HolderLookup.Provider registries, Consumer<AdvancementHolder> saver, ExistingFileHelper existingFileHelper) {
            createCategory(saver, Items.CAMPFIRE, "adventure", "ebony_planks");
            exploration(registries.lookupOrThrow(Registries.BIOME), saver);
            taming(saver);
            others(saver);
        }

        private static void exploration(HolderLookup.RegistryLookup<Biome> biomes, Consumer<AdvancementHolder> saver) {
            AdvancementHolder root = createCategory(saver, OWItems.NIGHT_VISION_BINOCULARS.get(), "exploration", "cypress_planks");

            AdvancementHolder firstSteps =
                    createBiomeAdvancement(root, saver, biomes, Items.MAP, OWManuscriptBiomes.surface(), "first_steps", AdvancementType.TASK, AdvancementRequirements.Strategy.OR);
            createBiomeAdvancement(firstSteps, saver, biomes, OWItems.LAVENDER_BOUQUET.get(), OWManuscriptBiomes.surface(), "travel_log", AdvancementType.CHALLENGE, AdvancementRequirements.Strategy.AND);
            createImpossibleAdvancement(firstSteps, saver, Items.COMPASS, "mission_accomplished", AdvancementType.GOAL);
            AdvancementHolder amongGiants =
                    createBiomeAdvancement(firstSteps, saver, biomes, OWBlocks.REDWOOD_SAPLING.get(), List.of(OWBiomes.REDWOOD_FOREST_BIOME.location()), "among_giants", AdvancementType.TASK, AdvancementRequirements.Strategy.OR);
            AdvancementHolder purpleFields =
                    createBiomeAdvancement(amongGiants, saver, biomes, OWBlocks.LAVENDER.get(), List.of(OWBiomes.LAVENDER_FIELDS_BIOME.location()), "purple_fields", AdvancementType.TASK, AdvancementRequirements.Strategy.OR);
            createBiomeAdvancement(purpleFields, saver, biomes, OWItems.DATES.get(), List.of(OWBiomes.OASIS_BIOME.location()), "not_a_mirage", AdvancementType.TASK, AdvancementRequirements.Strategy.OR);
            AdvancementHolder endlessCanopy =
                    createBiomeAdvancement(firstSteps, saver, biomes, OWBlocks.EBONY_SAPLING.get(), List.of(OWBiomes.CANOPY_RAINFOREST_BIOME.location()), "endless_canopy", AdvancementType.TASK, AdvancementRequirements.Strategy.OR);
            createSummitAdvancement(endlessCanopy, saver, biomes, OWBlocks.PINE_SAPLING.get(), OWBiomes.KARST_SPIRES_BIOME, 100, "vertigo", AdvancementType.GOAL);
            AdvancementHolder ashHolidays =
                    createBiomeAdvancement(firstSteps, saver, biomes, OWBlocks.SCORCHED_ROCK.get(), List.of(OWBiomes.VOLCANIC_ARCHIPELAGO_BIOME.location()), "ash_holidays", AdvancementType.TASK, AdvancementRequirements.Strategy.OR);
            AdvancementHolder tipOfTheIceberg =
                    createBiomeAdvancement(ashHolidays, saver, biomes, OWBlocks.FIRN.get(), List.of(OWBiomes.ICEBERG_SEA_BIOME.location()), "tip_of_the_iceberg", AdvancementType.TASK, AdvancementRequirements.Strategy.OR);
            createBiomeAdvancement(tipOfTheIceberg, saver, biomes, Items.RED_DYE, List.of(OWBiomes.SCARLET_OCEAN_BIOME.location()), "the_real_red_sea", AdvancementType.TASK, AdvancementRequirements.Strategy.OR);
            AdvancementHolder wildHarvest =
                    createTastingAdvancement(firstSteps, saver, OWItems.ALPINE_BERRIES.get(), List.of(OWItems.SAVAGE_BERRIES.get(), OWItems.ALPINE_BERRIES.get(), OWItems.DATES.get()), "wild_harvest", AdvancementType.GOAL);
            createImpossibleAdvancement(wildHarvest, saver, OWItems.BANANA.get(), "overripe", AdvancementType.TASK);
            AdvancementHolder growingWings =
                    createImpossibleAdvancement(firstSteps, saver, OWItems.CONDOR_GLIDER.get(), "growing_wings", AdvancementType.TASK);
            createItemChangedAdvancement(growingWings, saver, OWItems.GRAPPLING_HOOK.get(), OWItems.GRAPPLING_HOOK.get(), "hang_on", AdvancementType.GOAL);

            createImpossibleAdvancement(root, saver, OWItems.ADVENTURER_NOTE.get(), "bedtime_reading", AdvancementType.TASK);

            AdvancementHolder sundayDiver =
                    createItemChangedAdvancement(root, saver, OWItems.PRIMITIVE_DIVING_HELMET.get(), new ItemLike[]{
                            OWItems.PRIMITIVE_DIVING_HELMET.get(),
                            OWItems.PRIMITIVE_DIVING_CHESTPLATE.get(),
                            OWItems.PRIMITIVE_DIVING_LEGGINGS.get(),
                            OWItems.PRIMITIVE_DIVING_BOOTS.get()
                    }, "primitive_diving_suit", "sunday_diver", AdvancementType.TASK);

            AdvancementHolder anyoneHome =
                    createImpossibleAdvancement(sundayDiver, saver, OWItems.SHIPYARD_BLUEPRINT.get(), "anyone_home", AdvancementType.TASK);
            AdvancementHolder captain =
                    createImpossibleAdvancement(anyoneHome, saver, OWItems.SEABUG.get(), "captain", AdvancementType.CHALLENGE);
            AdvancementHolder fenderBender =
                    createImpossibleAdvancement(captain, saver, OWItems.SEABUG_PORTHOLE.get(), "fender_bender", AdvancementType.TASK);
            createImpossibleAdvancement(fenderBender, saver, OWItems.COLOSSAL_SQUID_EYE.get(), "let_go_of_my_submarine", AdvancementType.CHALLENGE);
            createImpossibleAdvancement(fenderBender, saver, OWItems.CRAB_CLAW_WRENCH.get(), "good_as_new", AdvancementType.TASK);
            AdvancementHolder failedExperiment =
                    createImpossibleAdvancement(captain, saver, OWItems.SEAWRAITH_BLUEPRINT.get(), "failed_experiment", AdvancementType.GOAL);
            AdvancementHolder deepTinkerer =
                    createImpossibleAdvancement(failedExperiment, saver, OWBlocks.SUBMARINE_UPGRADE_TABLE.get(), "deep_tinkerer", AdvancementType.TASK);
            createImpossibleAdvancement(deepTinkerer, saver, OWItems.AUTO_REPAIR_MODULE.get(), "fully_loaded", AdvancementType.GOAL);

            AdvancementHolder intoTheUnknown =
                    createBiomeAdvancement(sundayDiver, saver, biomes, OWItems.BIOLUMINESCENT_BULB.get(), OWManuscriptBiomes.deep(), "into_the_unknown", AdvancementType.TASK, AdvancementRequirements.Strategy.OR);
            AdvancementHolder hotEvenUnderwater =
                    createItemChangedAdvancement(intoTheUnknown, saver, OWItems.CRUSTED_LAVA_BUCKET.get(), OWItems.CRUSTED_LAVA_BUCKET.get(), "hot_even_underwater", AdvancementType.TASK);
            createBiomeAdvancement(hotEvenUnderwater, saver, biomes, OWItems.ANGLERFISH_LANTERN.get(), OWManuscriptBiomes.deep(), "bottom_of_the_abyss", AdvancementType.GOAL, AdvancementRequirements.Strategy.AND);
            AdvancementHolder blackGold =
                    createItemChangedAdvancement(intoTheUnknown, saver, OWItems.CRUDE_OIL.get(), OWItems.CRUDE_OIL.get(), "black_gold", AdvancementType.TASK);
            createImpossibleAdvancement(blackGold, saver, Items.POINTED_DRIPSTONE, "heads_up", AdvancementType.GOAL);
            AdvancementHolder blackTide =
                    createImpossibleAdvancement(blackGold, saver, OWItems.FUEL_CAN.get(), "black_tide", AdvancementType.GOAL);
            createImpossibleAdvancement(blackTide, saver, OWItems.SEATITAN_BASIC_ARM.get(), "giant_robot", AdvancementType.GOAL);
        }

        private static void taming(Consumer<AdvancementHolder> saver) {
            AdvancementHolder root = createCategory(saver, OWItems.TRANQUILIZER_ARROW.get(), "ow_taming", "redwood_planks");

            AdvancementHolder goodNight =
                    createItemChangedAdvancement(root, saver, OWItems.TRANQUILIZER_ARROW.get(), OWItems.TRANQUILIZER_ARROW.get(), "good_night", AdvancementType.TASK);
            createItemChangedAdvancement(goodNight, saver, OWItems.VENOMOUS_ARROW.get(), OWItems.VENOMOUS_ARROW.get(), "upgraded_arrows", AdvancementType.TASK);
            AdvancementHolder bullseye =
                    createImpossibleAdvancement(goodNight, saver, OWItems.TRANQUILIZER_DART.get(), "bullseye", AdvancementType.TASK);
            createItemChangedAdvancement(bullseye, saver, OWItems.BLOODY_SYRINGE.get(), OWItems.BLOODY_SYRINGE.get(), "blood_test", AdvancementType.TASK);

            AdvancementHolder firstFriend =
                    createImpossibleAdvancement(root, saver, Items.LEAD, "first_friend", AdvancementType.TASK);
            ranks(firstFriend, saver);
            jungle(firstFriend, saver);
            savanna(firstFriend, saver);
            forest(firstFriend, saver);
            drylands(firstFriend, saver);
            arthropods(firstFriend, saver);
            seas(firstFriend, saver);

            AdvancementHolder shoulderPerch =
                    createImpossibleAdvancement(firstFriend, saver, OWItems.TOUCAN_BEAK.get(), "shoulder_perch", AdvancementType.TASK);
            createImpossibleAdvancement(shoulderPerch, saver, OWItems.TOUCAN_FLUTE.get(), "flute_player", AdvancementType.GOAL);
            AdvancementHolder happyEvent =
                    createImpossibleAdvancement(firstFriend, saver, Items.EGG, "happy_event", AdvancementType.TASK);
            createImpossibleAdvancement(happyEvent, saver, Items.TURTLE_EGG, "two_for_one", AdvancementType.CHALLENGE);
            AdvancementHolder homeworkDone =
                    createImpossibleAdvancement(firstFriend, saver, Items.WRITABLE_BOOK, "homework_done", AdvancementType.TASK);
            createImpossibleAdvancement(homeworkDone, saver, OWItems.PEACOCK_FEATHER.get(), "new_look", AdvancementType.TASK);
            AdvancementHolder madeToMeasure =
                    createImpossibleAdvancement(firstFriend, saver, OWBlocks.SADDLER.get(), "made_to_measure", AdvancementType.TASK);
            AdvancementHolder unleashed =
                    createImpossibleAdvancement(madeToMeasure, saver, OWItems.TIGER_SADDLE.get(), "unleashed", AdvancementType.GOAL);
            createImpossibleAdvancement(unleashed, saver, OWItems.LION_HEART.get(), "peak_condition", AdvancementType.CHALLENGE);
            AdvancementHolder friendDead =
                    createItemChangedAdvancement(firstFriend, saver, OWItems.ANIMAL_SOUL.get(), OWItems.ANIMAL_SOUL.get(), "friend_dead", AdvancementType.GOAL);
            createImpossibleAdvancement(friendDead, saver, OWItems.RESURRECTION_AMULET.get(), "back_from_the_dead", AdvancementType.CHALLENGE);
        }

        private static void ranks(AdvancementHolder parent, Consumer<AdvancementHolder> saver) {
            AdvancementHolder novice =
                    createImpossibleAdvancement(parent, saver, OWItems.MEDAL_3.get(), "novice_tamer", AdvancementType.CHALLENGE);
            AdvancementHolder renowned =
                    createImpossibleAdvancement(novice, saver, OWItems.MEDAL_2.get(), "renowned_tamer", AdvancementType.CHALLENGE);
            AdvancementHolder professional =
                    createImpossibleAdvancement(renowned, saver, OWItems.MEDAL_1.get(), "professional_tamer", AdvancementType.CHALLENGE);
            AdvancementHolder legendary =
                    createImpossibleAdvancement(professional, saver, OWItems.MEDAL_0.get(), "legendary_adventurer", AdvancementType.CHALLENGE);
            createSpeciesAdvancement(legendary, saver, Items.WRITTEN_BOOK, "nice_book",
                    net.tiew.operationWild.advancements.OWAdvancements.TAMING.keySet().stream().filter(OWAdvancementProvider::livesInTheWild).toList());
        }

        private static void jungle(AdvancementHolder parent, Consumer<AdvancementHolder> saver) {
            AdvancementHolder redPanda =
                    createNewTamingAdvancement(parent, saver, OWItems.RED_PANDA_SPAWN_EGG.get(), OWEntityRegistry.RED_PANDA.get(), "little_fire_fox", AdvancementType.GOAL);

            AdvancementHolder toucan =
                    createNewTamingAdvancement(redPanda, saver, OWItems.TOUCAN_SPAWN_EGG.get(), OWEntityRegistry.TOUCAN.get(), "tropical_crown", AdvancementType.GOAL);
            AdvancementHolder cassowary =
                    createNewTamingAdvancement(toucan, saver, OWItems.CASSOWARY_SPAWN_EGG.get(), OWEntityRegistry.CASSOWARY.get(), "living_dagger", AdvancementType.GOAL);
            createNewTamingAdvancement(cassowary, saver, OWItems.TIGER_SPAWN_EGG.get(), OWEntityRegistry.TIGER.get(), "wild_meow", AdvancementType.GOAL);
            createImpossibleAdvancement(toucan, saver, Items.JUKEBOX, "dance_party", AdvancementType.GOAL);

            AdvancementHolder chameleon =
                    createNewTamingAdvancement(redPanda, saver, OWItems.CHAMELEON_SPAWN_EGG.get(), OWEntityRegistry.CHAMELEON.get(), "master_of_disguise", AdvancementType.GOAL);
            AdvancementHolder boa =
                    createNewTamingAdvancement(chameleon, saver, OWItems.BOA_SPAWN_EGG.get(), OWEntityRegistry.BOA.get(), "arms_what_for", AdvancementType.GOAL);
            createImpossibleAdvancement(boa, saver, OWItems.BOA_SHED.get(), "hearty_meal", AdvancementType.TASK);
            createImpossibleAdvancement(chameleon, saver, OWItems.CHAMELEON_ESSENCE.get(), "not_here", AdvancementType.TASK);

            AdvancementHolder sloth =
                    createNewTamingAdvancement(redPanda, saver, OWItems.SLOTH_SPAWN_EGG.get(), OWEntityRegistry.SLOTH.get(), "slow_and_steady", AdvancementType.GOAL);
            createImpossibleAdvancement(sloth, saver, Items.CLOCK, "not_today", AdvancementType.CHALLENGE);
            AdvancementHolder orangutan =
                    createNewTamingAdvancement(sloth, saver, OWItems.ORANGUTAN_SPAWN_EGG.get(), OWEntityRegistry.ORANGUTAN.get(), "lord_of_the_canopy", AdvancementType.GOAL);
            AdvancementHolder gorilla =
                    createNewTamingAdvancement(orangutan, saver, OWItems.GORILLA_SPAWN_EGG.get(), OWEntityRegistry.GORILLA.get(), "silverback", AdvancementType.GOAL);
            createImpossibleAdvancement(gorilla, saver, Items.COBBLESTONE, "strike", AdvancementType.GOAL);
        }

        private static void savanna(AdvancementHolder parent, Consumer<AdvancementHolder> saver) {
            AdvancementHolder buffalo =
                    createNewTamingAdvancement(parent, saver, OWItems.BUFFALO_SPAWN_EGG.get(), OWEntityRegistry.BUFFALO.get(), "where_the_buffalo_roam", AdvancementType.GOAL);

            AdvancementHolder giraffe =
                    createNewTamingAdvancement(buffalo, saver, OWItems.GIRAFFE_SPAWN_EGG.get(), OWEntityRegistry.GIRAFFE.get(), "watchtower", AdvancementType.GOAL);
            createImpossibleAdvancement(giraffe, saver, OWItems.GIRAFFE_PLATFORM.get(), "room_with_a_view", AdvancementType.GOAL);
            createImpossibleAdvancement(giraffe, saver, Items.TOTEM_OF_UNDYING, "guardian_angel", AdvancementType.CHALLENGE);

            AdvancementHolder rhinoceros =
                    createNewTamingAdvancement(buffalo, saver, OWItems.RHINOCEROS_SPAWN_EGG.get(), OWEntityRegistry.RHINOCEROS.get(), "living_ram", AdvancementType.GOAL);
            createImpossibleAdvancement(rhinoceros, saver, OWItems.KERATIN.get(), "clear_the_way", AdvancementType.GOAL);
            AdvancementHolder elephant =
                    createNewTamingAdvancement(rhinoceros, saver, OWItems.ELEPHANT_SPAWN_EGG.get(), OWEntityRegistry.ELEPHANT.get(), "trailer", AdvancementType.GOAL);
            createImpossibleAdvancement(elephant, saver, Items.WATER_BUCKET, "volunteer_firefighter", AdvancementType.TASK);
            AdvancementHolder lion =
                    createNewTamingAdvancement(elephant, saver, OWItems.LION_SPAWN_EGG.get(), OWEntityRegistry.LION.get(), "king_of_the_savanna", AdvancementType.GOAL);
            createCollectionAdvancement(lion, saver, OWItems.TUSK.get(), "grand_safari");

            AdvancementHolder hippopotamus =
                    createNewTamingAdvancement(buffalo, saver, OWItems.HIPPOPOTAMUS_SPAWN_EGG.get(), OWEntityRegistry.HIPPOPOTAMUS.get(), "river_giant", AdvancementType.GOAL);
            AdvancementHolder crocodile =
                    createNewTamingAdvancement(hippopotamus, saver, OWItems.CROCODILE_SPAWN_EGG.get(), OWEntityRegistry.CROCODILE.get(), "predatory_smile", AdvancementType.GOAL);
            createNewTamingAdvancement(crocodile, saver, OWItems.KOMODO_DRAGON_SPAWN_EGG.get(), OWEntityRegistry.KOMODO_DRAGON.get(), "living_venom", AdvancementType.GOAL);
            createImpossibleAdvancement(crocodile, saver, OWItems.CROCODILE_SCALE.get(), "spin_cycle", AdvancementType.GOAL);
        }

        private static void forest(AdvancementHolder parent, Consumer<AdvancementHolder> saver) {
            AdvancementHolder mole =
                    createNewTamingAdvancement(parent, saver, OWItems.MOLE_SPAWN_EGG.get(), OWEntityRegistry.MOLE.get(), "living_shovel", AdvancementType.GOAL);
            createImpossibleAdvancement(mole, saver, OWItems.MOLE_CLAW.get(), "nose_for_treasure", AdvancementType.GOAL);
            createNewTamingAdvancement(mole, saver, OWItems.PEACOCK_SPAWN_EGG.get(), OWEntityRegistry.PEACOCK.get(), "colors", AdvancementType.GOAL);

            AdvancementHolder owl =
                    createNewTamingAdvancement(mole, saver, OWItems.OWL_SPAWN_EGG.get(), OWEntityRegistry.OWL.get(), "silent_wings", AdvancementType.GOAL);
            createNewTamingAdvancement(owl, saver, OWItems.PORCUPINE_SPAWN_EGG.get(), OWEntityRegistry.PORCUPINE.get(), "touch_and_regret", AdvancementType.GOAL);

            AdvancementHolder moose =
                    createNewTamingAdvancement(mole, saver, OWItems.MOOSE_SPAWN_EGG.get(), OWEntityRegistry.MOOSE.get(), "the_north_remembers", AdvancementType.GOAL);
            AdvancementHolder kodiak =
                    createNewTamingAdvancement(moose, saver, OWItems.KODIAK_SPAWN_EGG.get(), OWEntityRegistry.KODIAK.get(), "big_fuzzball", AdvancementType.GOAL);
            createImpossibleAdvancement(kodiak, saver, Items.HONEYCOMB, "honey_thief", AdvancementType.TASK);
        }

        private static void drylands(AdvancementHolder parent, Consumer<AdvancementHolder> saver) {
            AdvancementHolder fennec =
                    createNewTamingAdvancement(parent, saver, OWItems.FENNEC_SPAWN_EGG.get(), OWEntityRegistry.FENNEC.get(), "desert_ears", AdvancementType.GOAL);
            createNewTamingAdvancement(fennec, saver, OWItems.KANGAROO_SPAWN_EGG.get(), OWEntityRegistry.KANGAROO.get(), "one_two_punch", AdvancementType.GOAL);

            AdvancementHolder vulture =
                    createNewTamingAdvancement(fennec, saver, OWItems.VULTURE_SPAWN_EGG.get(), OWEntityRegistry.VULTURE.get(), "eyes_in_the_sky", AdvancementType.GOAL);
            createImpossibleAdvancement(vulture, saver, OWItems.SCAVENGER_BEAK.get(), "birds_eye_view", AdvancementType.GOAL);
            AdvancementHolder condor =
                    createNewTamingAdvancement(vulture, saver, OWItems.CONDOR_SPAWN_EGG.get(), OWEntityRegistry.CONDOR.get(), "lord_of_the_peaks", AdvancementType.GOAL);
            createImpossibleAdvancement(condor, saver, OWItems.CONDOR_FEATHER.get(), "above_the_clouds", AdvancementType.TASK);
        }

        private static void arthropods(AdvancementHolder parent, Consumer<AdvancementHolder> saver) {
            AdvancementHolder tarantula =
                    createNewTamingAdvancement(parent, saver, OWItems.TARANTULA_SPAWN_EGG.get(), OWEntityRegistry.TARANTULA.get(), "eight_legged_friend", AdvancementType.GOAL);
            createNewTamingAdvancement(tarantula, saver, OWItems.PRAYING_MANTIS_SPAWN_EGG.get(), OWEntityRegistry.PRAYING_MANTIS.get(), "silent_scythes", AdvancementType.GOAL);
            AdvancementHolder onePerArm =
                    createImpossibleAdvancement(tarantula, saver, Items.COBWEB, "one_per_arm", AdvancementType.TASK);
            createImpossibleAdvancement(onePerArm, saver, OWBlocks.TERRARIUMS.get(0).get(), "under_glass", AdvancementType.TASK);

            AdvancementHolder emperorScorpion =
                    createNewTamingAdvancement(tarantula, saver, OWItems.EMPEROR_SCORPION_SPAWN_EGG.get(), OWEntityRegistry.EMPEROR_SCORPION.get(), "emperor_of_the_sands", AdvancementType.GOAL);
            AdvancementHolder centipede =
                    createNewTamingAdvancement(emperorScorpion, saver, OWItems.CENTIPEDE_SPAWN_EGG.get(), OWEntityRegistry.CENTIPEDE.get(), "a_hundred_legs", AdvancementType.GOAL);
            createImpossibleAdvancement(centipede, saver, OWItems.CENTIPEDE_CARAPACE.get(), "upside_down", AdvancementType.GOAL);
            AdvancementHolder spiderCrab =
                    createNewTamingAdvancement(centipede, saver, OWItems.SPIDER_CRAB_SPAWN_EGG.get(), OWEntityRegistry.SPIDER_CRAB.get(), "pinch_me", AdvancementType.GOAL);
            createCollectionAdvancement(spiderCrab, saver, OWItems.TARANTULA_LEG.get(), "not_even_scared");
        }

        private static void seas(AdvancementHolder parent, Consumer<AdvancementHolder> saver) {
            AdvancementHolder jellyfish =
                    createNewTamingAdvancement(parent, saver, OWItems.JELLYFISH_SPAWN_EGG.get(), OWEntityRegistry.JELLYFISH.get(), "living_current", AdvancementType.GOAL);
            createImpossibleAdvancement(jellyfish, saver, Items.REDSTONE_LAMP, "living_battery", AdvancementType.TASK);

            AdvancementHolder manta =
                    createNewTamingAdvancement(jellyfish, saver, OWItems.MANTA_SPAWN_EGG.get(), OWEntityRegistry.MANTA.get(), "ocean_beauty", AdvancementType.GOAL);
            createNewTamingAdvancement(manta, saver, OWItems.OARFISH_SPAWN_EGG.get(), OWEntityRegistry.OARFISH.get(), "ribbon_of_the_abyss", AdvancementType.GOAL);
            AdvancementHolder hammerheadShark =
                    createNewTamingAdvancement(manta, saver, OWItems.HAMMERHEAD_SHARK_SPAWN_EGG.get(), OWEntityRegistry.HAMMERHEAD_SHARK.get(), "bounty_hunter", AdvancementType.GOAL);
            createImpossibleAdvancement(hammerheadShark, saver, OWItems.HAMMERHEAD_SHARK_HEAD.get(), "contract_fulfilled", AdvancementType.GOAL);

            AdvancementHolder walrus =
                    createNewTamingAdvancement(jellyfish, saver, OWItems.WALRUS_SPAWN_EGG.get(), OWEntityRegistry.WALRUS.get(), "large_teeth", AdvancementType.GOAL);
            createImpossibleAdvancement(walrus, saver, Items.ARROW, "return_to_sender", AdvancementType.GOAL);
            AdvancementHolder orca =
                    createNewTamingAdvancement(walrus, saver, OWItems.ORCA_SPAWN_EGG.get(), OWEntityRegistry.ORCA.get(), "deep_shadow", AdvancementType.GOAL);
            AdvancementHolder whale =
                    createNewTamingAdvancement(orca, saver, OWItems.WHALE_SPAWN_EGG.get(), OWEntityRegistry.WHALE.get(), "ocean_giant", AdvancementType.CHALLENGE);
            createImpossibleAdvancement(whale, saver, OWItems.WHALE_SADDLE.get(), "all_inclusive_cruise", AdvancementType.GOAL);

            AdvancementHolder anglerfish =
                    createNewTamingAdvancement(jellyfish, saver, OWItems.ANGLERFISH_SPAWN_EGG.get(), OWEntityRegistry.ANGLERFISH.get(), "light_in_the_dark", AdvancementType.GOAL);
            AdvancementHolder bathynome =
                    createNewTamingAdvancement(anglerfish, saver, OWItems.BATHYNOME_SPAWN_EGG.get(), OWEntityRegistry.BATHYNOME.get(), "armored_backpack", AdvancementType.GOAL);
            AdvancementHolder goblinShark =
                    createNewTamingAdvancement(bathynome, saver, OWItems.GOBLIN_SHARK_SPAWN_EGG.get(), OWEntityRegistry.GOBLIN_SHARK.get(), "jaws_of_the_abyss", AdvancementType.GOAL);
            AdvancementHolder colossalSquid =
                    createNewTamingAdvancement(goblinShark, saver, OWItems.COLOSSAL_SQUID_SPAWN_EGG.get(), OWEntityRegistry.COLOSSAL_SQUID.get(), "abyssal_terror", AdvancementType.CHALLENGE);
            createCollectionAdvancement(colossalSquid, saver, OWItems.BATHYNOME_BUCKET.get(), "impossible_aquarium");
        }

        private static void others(Consumer<AdvancementHolder> saver) {
            AdvancementHolder root = createCategory(saver, OWItems.PLANT_FIBER.get(), "ow", "redwood_log");

            AdvancementHolder backToBasics =
                    createAnyItemAdvancement(root, saver, OWItems.PRIMITIVE_SPEAR.get(), new ItemLike[]{
                            OWItems.PRIMITIVE_SPEAR.get(),
                            OWItems.PRIMITIVE_JAVELIN.get(),
                            OWItems.PRIMITIVE_BOOMERANG.get(),
                            OWItems.PRIMITIVE_HAMMER.get(),
                            OWItems.PRIMITIVE_SLINGSHOT.get(),
                            OWItems.PRIMITIVE_SICKLE.get(),
                            OWItems.PRIMITIVE_ELECTRIC_MACE.get()
                    }, "primitive_weapon", "back_to_basics", AdvancementType.TASK);
            createImpossibleAdvancement(backToBasics, saver, OWItems.PRIMITIVE_BOOMERANG.get(), "ricochet", AdvancementType.CHALLENGE);
            createImpossibleAdvancement(backToBasics, saver, OWItems.PRIMITIVE_ELECTRIC_MACE.get(), "thunderstruck", AdvancementType.TASK);
            AdvancementHolder yeeHaw =
                    createImpossibleAdvancement(backToBasics, saver, OWItems.PRIMITIVE_LASSO.get(), "yee_haw", AdvancementType.TASK);
            createAnyItemAdvancement(yeeHaw, saver, OWBlocks.TIGER_RUG.get(), new ItemLike[]{OWBlocks.TIGER_RUG.get(), OWBlocks.LION_RUG.get()}, "hide_rug", "bedside_rug", AdvancementType.TASK);
            AdvancementHolder callOfTheKing =
                    createImpossibleAdvancement(backToBasics, saver, OWItems.ROYAL_HORN.get(), "call_of_the_king", AdvancementType.GOAL);
            createImpossibleAdvancement(callOfTheKing, saver, OWItems.PLANT_EMPRESS_MUSIC_DISC.get(), "weed_killer", AdvancementType.CHALLENGE);

            AdvancementHolder steelAge =
                    createItemChangedAdvancement(root, saver, OWItems.STEEL_INGOT.get(), OWItems.STEEL_INGOT.get(), "steel_age", AdvancementType.TASK);
            createImpossibleAdvancement(steelAge, saver, OWItems.BEAVER_CHAINSAW.get(), "timber", AdvancementType.GOAL);

            AdvancementHolder youSeeMe =
                    createItemChangedAdvancement(root, saver, OWItems.CAMOUFLAGE_HELMET.get(), new ItemLike[]{
                            OWItems.CAMOUFLAGE_HELMET.get(),
                            OWItems.CAMOUFLAGE_CHESTPLATE.get(),
                            OWItems.CAMOUFLAGE_LEGGINGS.get(),
                            OWItems.CAMOUFLAGE_BOOTS.get()
                    }, "camouflage_armor", "you_see_me", AdvancementType.TASK);
            createItemChangedAdvancement(youSeeMe, saver, OWItems.CHITIN_CHESTPLATE.get(), new ItemLike[]{
                    OWItems.CHITIN_HELMET.get(),
                    OWItems.CHITIN_CHESTPLATE.get(),
                    OWItems.CHITIN_LEGGINGS.get(),
                    OWItems.CHITIN_BOOTS.get()
            }, "chitin_armor", "exoskeleton", AdvancementType.GOAL);

            AdvancementHolder watchYourStep =
                    createImpossibleAdvancement(root, saver, OWBlocks.BEAR_TRAP.get(), "watch_your_step", AdvancementType.TASK);
            createImpossibleAdvancement(watchYourStep, saver, OWItems.PRIMATE_HAND.get(), "stop_thief", AdvancementType.TASK);
            AdvancementHolder slippery =
                    createImpossibleAdvancement(watchYourStep, saver, OWItems.PREDATOR_TOOTH.get(), "slippery", AdvancementType.GOAL);
            createImpossibleAdvancement(slippery, saver, OWItems.ORCA_FIN.get(), "jonah", AdvancementType.CHALLENGE);

            AdvancementHolder strengthInNumbers =
                    createImpossibleAdvancement(root, saver, Items.WHITE_BANNER, "strength_in_numbers", AdvancementType.TASK);
            createImpossibleAdvancement(strengthInNumbers, saver, Items.GOLDEN_SWORD, "glory_to_the_arena", AdvancementType.CHALLENGE);
        }
    }

    private static Advancement.Builder child(AdvancementHolder parent, ItemLike icon, String title, AdvancementType type) {
        return Advancement.Builder.advancement()
                .parent(parent)
                .display(icon,
                        Component.translatable("ow.advancements." + title + ".title"),
                        Component.translatable("ow.advancements." + title + ".description"),
                        null,
                        type,
                        true,
                        true,
                        false);
    }

    public static AdvancementHolder createCategory(Consumer<AdvancementHolder> saver, ItemLike icon, String title, String background) {
        return Advancement.Builder.advancement()
                .display(icon,
                        Component.translatable("ow.advancements." + title + ".title"),
                        Component.translatable("ow.advancements." + title + ".description"),
                        ResourceLocation.fromNamespaceAndPath(OperationWild.MOD_ID, "textures/block/" + background + ".png"),
                        AdvancementType.TASK,
                        false,
                        false,
                        false)
                .addCriterion("tick", PlayerTrigger.TriggerInstance.tick())
                .save(saver, OperationWild.MOD_ID + ":" + title);
    }

    public static AdvancementHolder createCollectionAdvancement(AdvancementHolder parent, Consumer<AdvancementHolder> saver, ItemLike icon, String title) {
        ResourceLocation id = ResourceLocation.fromNamespaceAndPath(OperationWild.MOD_ID, title);
        return createSpeciesAdvancement(parent, saver, icon, title, net.tiew.operationWild.advancements.OWAdvancements.COLLECTIONS.get(id));
    }

    public static AdvancementHolder createSpeciesAdvancement(AdvancementHolder parent, Consumer<AdvancementHolder> saver, ItemLike icon, String title, Collection<String> species) {
        Advancement.Builder builder = child(parent, icon, title, AdvancementType.CHALLENGE);
        species.stream().sorted()
                .forEach(name -> builder.addCriterion(name, CriteriaTriggers.IMPOSSIBLE.createCriterion(new ImpossibleTrigger.TriggerInstance())));
        return builder.save(saver, OperationWild.MOD_ID + ":" + title);
    }

    public static AdvancementHolder createSummitAdvancement(AdvancementHolder parent, Consumer<AdvancementHolder> saver, HolderLookup.RegistryLookup<Biome> biomes,
                                                            ItemLike icon, ResourceKey<Biome> biome, double altitude, String title, AdvancementType type) {
        return child(parent, icon, title, type)
                .addCriterion("summit", PlayerTrigger.TriggerInstance.located(LocationPredicate.Builder.inBiome(biomes.getOrThrow(biome)).setY(MinMaxBounds.Doubles.atLeast(altitude))))
                .save(saver, OperationWild.MOD_ID + ":" + title);
    }

    public static AdvancementHolder createTastingAdvancement(AdvancementHolder parent, Consumer<AdvancementHolder> saver, ItemLike icon, List<ItemLike> foods, String title, AdvancementType type) {
        Advancement.Builder builder = child(parent, icon, title, type);
        foods.forEach(food -> builder.addCriterion(BuiltInRegistries.ITEM.getKey(food.asItem()).getPath(), ConsumeItemTrigger.TriggerInstance.usedItem(food)));
        return builder.save(saver, OperationWild.MOD_ID + ":" + title);
    }

    public static AdvancementHolder createAnyItemAdvancement(AdvancementHolder parent, Consumer<AdvancementHolder> saver, ItemLike icon, ItemLike[] items, String criterion, String title, AdvancementType type) {
        return child(parent, icon, title, type)
                .addCriterion(criterion, InventoryChangeTrigger.TriggerInstance.hasItems(ItemPredicate.Builder.item().of(items).build()))
                .save(saver, OperationWild.MOD_ID + ":" + title);
    }

    private static boolean livesInTheWild(String species) {
        return OWBiomeModifiers.SPAWN_RULES.stream()
                .anyMatch(rule -> BuiltInRegistries.ENTITY_TYPE.getKey(rule.entity().get()).getPath().equals(species));
    }

    public static AdvancementHolder createBiomeAdvancement(AdvancementHolder parent, Consumer<AdvancementHolder> saver, HolderLookup.RegistryLookup<Biome> biomes,
                                                           ItemLike itemIcon, List<ResourceLocation> places, String title, AdvancementType type, AdvancementRequirements.Strategy strategy) {
        Advancement.Builder builder = Advancement.Builder.advancement()
                .parent(parent)
                .display(itemIcon,
                        Component.translatable("ow.advancements." + title + ".title"),
                        Component.translatable("ow.advancements." + title + ".description"),
                        null,
                        type,
                        true,
                        true,
                        false)
                .requirements(strategy);
        places.forEach(place -> builder.addCriterion(place.getPath(), PlayerTrigger.TriggerInstance.located(
                LocationPredicate.Builder.inBiome(biomes.getOrThrow(ResourceKey.create(Registries.BIOME, place))))));
        return builder.save(saver, OperationWild.MOD_ID + ":" + title);
    }

    public static AdvancementHolder createNewTamingAdvancement(AdvancementHolder parent, Consumer<AdvancementHolder> saver,
                                                               ItemLike itemIcon, EntityType<? extends LivingEntity> entityType, String title, AdvancementType type) {
        return Advancement.Builder.advancement()
                .parent(parent)
                .display(itemIcon,
                        Component.translatable("ow.advancements." + title + ".title"),
                        Component.translatable("ow.advancements." + title + ".description"),
                        null,
                        type,
                        true,
                        true,
                        false)
                .addCriterion("tamed_" + (entityType.toString().split("entity.ow.")[1]), TameAnimalTrigger.TriggerInstance.tamedAnimal(EntityPredicate.Builder.entity().of(entityType)))
                .save(saver, "ow:" + title);
    }

    public static AdvancementHolder createImpossibleAdvancement(AdvancementHolder parent, Consumer<AdvancementHolder> saver,
                                                               ItemLike itemIcon, String title, AdvancementType type) {
        return Advancement.Builder.advancement()
                .parent(parent)
                .display(itemIcon,
                        Component.translatable("ow.advancements." + title + ".title"),
                        Component.translatable("ow.advancements." + title + ".description"),
                        null,
                        type,
                        true,
                        true,
                        false)
                .addCriterion("impossible", CriteriaTriggers.IMPOSSIBLE.createCriterion(new ImpossibleTrigger.TriggerInstance()))
                .save(saver, (OperationWild.MOD_ID + ":" + title));
    }

    public static AdvancementHolder createItemChangedAdvancement(AdvancementHolder parent, Consumer<AdvancementHolder> saver,
                                                                 ItemLike itemIcon, ItemLike itemChanged, String title, AdvancementType type) {
        String itemDescId = itemChanged.asItem().getDescriptionId();
        return Advancement.Builder.advancement()
                .parent(parent)
                .display(itemIcon,
                        Component.translatable("ow.advancements." + title + ".title"),
                        Component.translatable("ow.advancements." + title + ".description"),
                        null,
                        type,
                        true,
                        true,
                        false)
                .addCriterion(itemDescId, InventoryChangeTrigger.TriggerInstance.hasItems(
                        ItemPredicate.Builder.item().of(itemChanged).build()
                ))
                .save(saver, OperationWild.MOD_ID + ":" + title);
    }

    public static AdvancementHolder createItemChangedAdvancement(AdvancementHolder parent, Consumer<AdvancementHolder> saver,
                                                                 ItemLike itemIcon, ItemLike[] itemChanged, String criterion, String title, AdvancementType type) {

        ItemPredicate[] predicates = new ItemPredicate[itemChanged.length];
        for (int i = 0; i < itemChanged.length; i++) {
            predicates[i] = ItemPredicate.Builder.item().of(itemChanged[i]).build();
        }

        return Advancement.Builder.advancement()
                .parent(parent)
                .display(itemIcon,
                        Component.translatable("ow.advancements." + title + ".title"),
                        Component.translatable("ow.advancements." + title + ".description"),
                        null,
                        type,
                        true,
                        true,
                        false)
                .addCriterion(criterion, InventoryChangeTrigger.TriggerInstance.hasItems(predicates))
                .save(saver, OperationWild.MOD_ID + ":" + title);
    }
}