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
import net.tiew.operationWild.OperationWild;
import net.tiew.operationWild.block.OWBlocks;
import net.tiew.operationWild.entity.OWEntityRegistry;
import net.tiew.operationWild.item.OWItems;
import net.tiew.operationWild.manuscript.OWManuscriptBiomes;
import net.tiew.operationWild.worldgen.OWBiomeModifiers;

import java.util.List;
import java.util.Optional;
import java.util.concurrent.CompletableFuture;
import java.util.function.Consumer;

public class OWAdvancementProvider extends AdvancementProvider {

    public OWAdvancementProvider(PackOutput output, CompletableFuture<HolderLookup.Provider> registries, ExistingFileHelper existingFileHelper) {
        super(output, registries, existingFileHelper, List.of(new OWAdvancements()));
    }

    public static class OWAdvancements implements AdvancementGenerator {

        @Override
        public void generate(HolderLookup.Provider registries, Consumer<AdvancementHolder> saver, ExistingFileHelper existingFileHelper) {

            AdvancementHolder rootOW = Advancement.Builder.advancement()
                    .display(OWItems.PLANT_FIBER.get(),
                            Component.translatable("ow.advancements.ow.title"),
                            Component.translatable("ow.advancements.ow.description"),
                            ResourceLocation.fromNamespaceAndPath(OperationWild.MOD_ID, "textures/block/redwood_log.png"),
                            AdvancementType.TASK,
                            true,
                            true,
                            false)
                    .addCriterion("tick", PlayerTrigger.TriggerInstance.tick())
                    .save(saver, (OperationWild.MOD_ID + ":ow"));

            AdvancementHolder rootTaming = Advancement.Builder.advancement()
                    .display(OWItems.TRANQUILIZER_ARROW.get(),
                            Component.translatable("ow.advancements.ow_taming.title"),
                            Component.translatable("ow.advancements.ow_taming.description"),
                            ResourceLocation.fromNamespaceAndPath(OperationWild.MOD_ID, "textures/block/redwood_planks.png"),
                            AdvancementType.TASK,
                            true,
                            true,
                            false)
                    .addCriterion("tick", PlayerTrigger.TriggerInstance.tick())
                    .save(saver, (OperationWild.MOD_ID + ":ow_taming"));



            AdvancementHolder noviceTamer =
                    createImpossibleAdvancement(rootTaming, saver, OWItems.MEDAL_3.get(), "novice_tamer", AdvancementType.CHALLENGE);
            AdvancementHolder renownedTamer =
                    createImpossibleAdvancement(noviceTamer, saver, OWItems.MEDAL_2.get(), "renowned_tamer", AdvancementType.CHALLENGE);
            AdvancementHolder professionalTamer =
                    createImpossibleAdvancement(renownedTamer, saver, OWItems.MEDAL_1.get(), "professional_tamer", AdvancementType.CHALLENGE);
            AdvancementHolder legendaryTamer =
                    createImpossibleAdvancement(professionalTamer, saver, OWItems.MEDAL_0.get(), "legendary_adventurer", AdvancementType.CHALLENGE);

            AdvancementHolder youSeeMe =
                    createItemChangedAdvancement(rootOW, saver, OWItems.CAMOUFLAGE_HELMET.get(), new ItemLike[]{
                            OWItems.CAMOUFLAGE_HELMET.get(),
                            OWItems.CAMOUFLAGE_CHESTPLATE.get(),
                            OWItems.CAMOUFLAGE_LEGGINGS.get(),
                            OWItems.CAMOUFLAGE_BOOTS.get()
                    }, "camouflage_armor", "you_see_me", AdvancementType.TASK);

            AdvancementHolder friendDead =
                    createItemChangedAdvancement(rootOW, saver, OWItems.ANIMAL_SOUL.get(), OWItems.ANIMAL_SOUL.get(), "friend_dead", AdvancementType.GOAL);
            AdvancementHolder goodNight =
                    createItemChangedAdvancement(rootOW, saver, OWItems.TRANQUILIZER_ARROW.get(), OWItems.TRANQUILIZER_ARROW.get(), "good_night", AdvancementType.TASK);
            AdvancementHolder upgradedArrows =
                    createItemChangedAdvancement(rootOW, saver, OWItems.VENOMOUS_ARROW.get(), OWItems.VENOMOUS_ARROW.get(), "upgraded_arrows", AdvancementType.TASK);
            AdvancementHolder captain =
                    createImpossibleAdvancement(rootOW, saver, OWItems.SEABUG.get(), "captain", AdvancementType.CHALLENGE);


            AdvancementHolder kodiakTamingAdvancement =
                    createNewTamingAdvancement(renownedTamer, saver, OWItems.KODIAK_SPAWN_EGG.get(), OWEntityRegistry.KODIAK.get(), "big_fuzzball", AdvancementType.GOAL);

            AdvancementHolder redPandaTamingAdvancement =
                    createNewTamingAdvancement(renownedTamer, saver, OWItems.RED_PANDA_SPAWN_EGG.get(), OWEntityRegistry.RED_PANDA.get(), "little_fire_fox", AdvancementType.GOAL);

            AdvancementHolder chameleonTamingAdvancement =
                    createNewTamingAdvancement(renownedTamer, saver, OWItems.CHAMELEON_SPAWN_EGG.get(), OWEntityRegistry.CHAMELEON.get(), "master_of_disguise", AdvancementType.GOAL);

            AdvancementHolder tarantulaTamingAdvancement =
                    createNewTamingAdvancement(renownedTamer, saver, OWItems.TARANTULA_SPAWN_EGG.get(), OWEntityRegistry.TARANTULA.get(), "eight_legged_friend", AdvancementType.GOAL);

            AdvancementHolder hippopotamusTamingAdvancement =
                    createNewTamingAdvancement(renownedTamer, saver, OWItems.HIPPOPOTAMUS_SPAWN_EGG.get(), OWEntityRegistry.HIPPOPOTAMUS.get(), "river_giant", AdvancementType.GOAL);

            AdvancementHolder lionTamingAdvancement =
                    createNewTamingAdvancement(renownedTamer, saver, OWItems.LION_SPAWN_EGG.get(), OWEntityRegistry.LION.get(), "king_of_the_savanna", AdvancementType.GOAL);

            AdvancementHolder peacockTamingAdvancement =
                    createNewTamingAdvancement(renownedTamer, saver, OWItems.PEACOCK_SPAWN_EGG.get(), OWEntityRegistry.PEACOCK.get(), "colors", AdvancementType.GOAL);

            AdvancementHolder giraffeTamingAdvancement =
                    createNewTamingAdvancement(renownedTamer, saver, OWItems.GIRAFFE_SPAWN_EGG.get(), OWEntityRegistry.GIRAFFE.get(), "watchtower", AdvancementType.GOAL);

            AdvancementHolder cassowaryTamingAdvancement =
                    createNewTamingAdvancement(renownedTamer, saver, OWItems.CASSOWARY_SPAWN_EGG.get(), OWEntityRegistry.CASSOWARY.get(), "living_dagger", AdvancementType.GOAL);
            AdvancementHolder prayingMantisTamingAdvancement =
                    createNewTamingAdvancement(renownedTamer, saver, OWItems.PRAYING_MANTIS_SPAWN_EGG.get(), OWEntityRegistry.PRAYING_MANTIS.get(), "silent_scythes", AdvancementType.GOAL);
            AdvancementHolder centipedeTamingAdvancement =
                    createNewTamingAdvancement(renownedTamer, saver, OWItems.CENTIPEDE_SPAWN_EGG.get(), OWEntityRegistry.CENTIPEDE.get(), "a_hundred_legs", AdvancementType.GOAL);
            AdvancementHolder spiderCrabTamingAdvancement =
                    createNewTamingAdvancement(renownedTamer, saver, OWItems.SPIDER_CRAB_SPAWN_EGG.get(), OWEntityRegistry.SPIDER_CRAB.get(), "pinch_me", AdvancementType.GOAL);
            AdvancementHolder emperorScorpionTamingAdvancement =
                    createNewTamingAdvancement(renownedTamer, saver, OWItems.EMPEROR_SCORPION_SPAWN_EGG.get(), OWEntityRegistry.EMPEROR_SCORPION.get(), "emperor_of_the_sands", AdvancementType.GOAL);
            AdvancementHolder owlTamingAdvancement =
                    createNewTamingAdvancement(renownedTamer, saver, OWItems.OWL_SPAWN_EGG.get(), OWEntityRegistry.OWL.get(), "silent_wings", AdvancementType.GOAL);
            AdvancementHolder porcupineTamingAdvancement =
                    createNewTamingAdvancement(renownedTamer, saver, OWItems.PORCUPINE_SPAWN_EGG.get(), OWEntityRegistry.PORCUPINE.get(), "touch_and_regret", AdvancementType.GOAL);
            AdvancementHolder buffaloTamingAdvancement =
                    createNewTamingAdvancement(renownedTamer, saver, OWItems.BUFFALO_SPAWN_EGG.get(), OWEntityRegistry.BUFFALO.get(), "where_the_buffalo_roam", AdvancementType.GOAL);
            AdvancementHolder mooseTamingAdvancement =
                    createNewTamingAdvancement(renownedTamer, saver, OWItems.MOOSE_SPAWN_EGG.get(), OWEntityRegistry.MOOSE.get(), "the_north_remembers", AdvancementType.GOAL);
            AdvancementHolder komodoDragonTamingAdvancement =
                    createNewTamingAdvancement(renownedTamer, saver, OWItems.KOMODO_DRAGON_SPAWN_EGG.get(), OWEntityRegistry.KOMODO_DRAGON.get(), "living_venom", AdvancementType.GOAL);

            AdvancementHolder rhinocerosTamingAdvancement =
                    createNewTamingAdvancement(renownedTamer, saver, OWItems.RHINOCEROS_SPAWN_EGG.get(), OWEntityRegistry.RHINOCEROS.get(), "living_ram", AdvancementType.GOAL);

            AdvancementHolder walrusTamingAdvancement =
                    createNewTamingAdvancement(renownedTamer, saver, OWItems.WALRUS_SPAWN_EGG.get(), OWEntityRegistry.WALRUS.get(), "large_teeth", AdvancementType.GOAL);

            AdvancementHolder mantaTamingAdvancement =
                    createNewTamingAdvancement(renownedTamer, saver, OWItems.MANTA_SPAWN_EGG.get(), OWEntityRegistry.MANTA.get(), "ocean_beauty", AdvancementType.GOAL);

            AdvancementHolder hammerheadSharkTamingAdvancement =
                    createNewTamingAdvancement(renownedTamer, saver, OWItems.HAMMERHEAD_SHARK_SPAWN_EGG.get(), OWEntityRegistry.HAMMERHEAD_SHARK.get(), "bounty_hunter", AdvancementType.GOAL);

            AdvancementHolder vultureTamingAdvancement =
                    createNewTamingAdvancement(renownedTamer, saver, OWItems.VULTURE_SPAWN_EGG.get(), OWEntityRegistry.VULTURE.get(), "eyes_in_the_sky", AdvancementType.GOAL);

            AdvancementHolder condorTamingAdvancement =
                    createNewTamingAdvancement(renownedTamer, saver, OWItems.CONDOR_SPAWN_EGG.get(), OWEntityRegistry.CONDOR.get(), "lord_of_the_peaks", AdvancementType.GOAL);

            AdvancementHolder colossalSquidTamingAdvancement =
                    createNewTamingAdvancement(renownedTamer, saver, OWItems.COLOSSAL_SQUID_SPAWN_EGG.get(), OWEntityRegistry.COLOSSAL_SQUID.get(), "abyssal_terror", AdvancementType.CHALLENGE);

            AdvancementHolder whaleTamingAdvancement =
                    createNewTamingAdvancement(renownedTamer, saver, OWItems.WHALE_SPAWN_EGG.get(), OWEntityRegistry.WHALE.get(), "ocean_giant", AdvancementType.CHALLENGE);

            AdvancementHolder oarfishTamingAdvancement =
                    createNewTamingAdvancement(renownedTamer, saver, OWItems.OARFISH_SPAWN_EGG.get(), OWEntityRegistry.OARFISH.get(), "ribbon_of_the_abyss", AdvancementType.GOAL);

            AdvancementHolder jellyfishTamingAdvancement =
                    createNewTamingAdvancement(renownedTamer, saver, OWItems.JELLYFISH_SPAWN_EGG.get(), OWEntityRegistry.JELLYFISH.get(), "living_current", AdvancementType.GOAL);

            AdvancementHolder goblinSharkTamingAdvancement =
                    createNewTamingAdvancement(renownedTamer, saver, OWItems.GOBLIN_SHARK_SPAWN_EGG.get(), OWEntityRegistry.GOBLIN_SHARK.get(), "jaws_of_the_abyss", AdvancementType.GOAL);

            AdvancementHolder anglerfishTamingAdvancement =
                    createNewTamingAdvancement(renownedTamer, saver, OWItems.ANGLERFISH_SPAWN_EGG.get(), OWEntityRegistry.ANGLERFISH.get(), "light_in_the_dark", AdvancementType.GOAL);

            AdvancementHolder bathynomeTamingAdvancement =
                    createNewTamingAdvancement(renownedTamer, saver, OWItems.BATHYNOME_SPAWN_EGG.get(), OWEntityRegistry.BATHYNOME.get(), "armored_backpack", AdvancementType.GOAL);

            AdvancementHolder slothTamingAdvancement =
                    createNewTamingAdvancement(renownedTamer, saver, OWItems.SLOTH_SPAWN_EGG.get(), OWEntityRegistry.SLOTH.get(), "slow_and_steady", AdvancementType.GOAL);
                    createNewTamingAdvancement(renownedTamer, saver, OWItems.ORANGUTAN_SPAWN_EGG.get(), OWEntityRegistry.ORANGUTAN.get(), "lord_of_the_canopy", AdvancementType.GOAL);

            AdvancementHolder moleTamingAdvancement =
                    createNewTamingAdvancement(renownedTamer, saver, OWItems.MOLE_SPAWN_EGG.get(), OWEntityRegistry.MOLE.get(), "living_shovel", AdvancementType.GOAL);

            AdvancementHolder fennecTamingAdvancement =
                    createNewTamingAdvancement(renownedTamer, saver, OWItems.FENNEC_SPAWN_EGG.get(), OWEntityRegistry.FENNEC.get(), "desert_ears", AdvancementType.GOAL);

            AdvancementHolder toucanTamingAdvancement =
                    createNewTamingAdvancement(renownedTamer, saver, OWItems.TOUCAN_SPAWN_EGG.get(), OWEntityRegistry.TOUCAN.get(), "tropical_crown", AdvancementType.GOAL);

            createNewTamingAdvancement(renownedTamer, saver, OWItems.TIGER_SPAWN_EGG.get(), OWEntityRegistry.TIGER.get(), "wild_meow", AdvancementType.GOAL);
            createNewTamingAdvancement(renownedTamer, saver, OWItems.BOA_SPAWN_EGG.get(), OWEntityRegistry.BOA.get(), "arms_what_for", AdvancementType.GOAL);
            createNewTamingAdvancement(renownedTamer, saver, OWItems.ELEPHANT_SPAWN_EGG.get(), OWEntityRegistry.ELEPHANT.get(), "trailer", AdvancementType.GOAL);
            createNewTamingAdvancement(renownedTamer, saver, OWItems.CROCODILE_SPAWN_EGG.get(), OWEntityRegistry.CROCODILE.get(), "predatory_smile", AdvancementType.GOAL);
            createNewTamingAdvancement(renownedTamer, saver, OWItems.ORCA_SPAWN_EGG.get(), OWEntityRegistry.ORCA.get(), "deep_shadow", AdvancementType.GOAL);
            createNewTamingAdvancement(renownedTamer, saver, OWItems.GORILLA_SPAWN_EGG.get(), OWEntityRegistry.GORILLA.get(), "silverback", AdvancementType.GOAL);
            createNewTamingAdvancement(renownedTamer, saver, OWItems.KANGAROO_SPAWN_EGG.get(), OWEntityRegistry.KANGAROO.get(), "one_two_punch", AdvancementType.GOAL);

            createNotebookAdvancement(rootTaming, saver);

            HolderLookup.RegistryLookup<Biome> biomes = registries.lookupOrThrow(Registries.BIOME);
            AdvancementHolder intoTheUnknown =
                    createBiomeAdvancement(rootOW, saver, biomes, OWItems.BIOLUMINESCENT_BULB.get(), OWManuscriptBiomes.deep(), "into_the_unknown", AdvancementType.TASK, AdvancementRequirements.Strategy.OR);
            createBiomeAdvancement(intoTheUnknown, saver, biomes, OWItems.ANGLERFISH_LANTERN.get(), OWManuscriptBiomes.deep(), "bottom_of_the_abyss", AdvancementType.GOAL, AdvancementRequirements.Strategy.AND);
            createItemChangedAdvancement(intoTheUnknown, saver, OWItems.CRUDE_OIL.get(), OWItems.CRUDE_OIL.get(), "black_gold", AdvancementType.TASK);
            createItemChangedAdvancement(intoTheUnknown, saver, OWItems.CRUSTED_LAVA_BUCKET.get(), OWItems.CRUSTED_LAVA_BUCKET.get(), "hot_even_underwater", AdvancementType.TASK);
            createImpossibleAdvancement(captain, saver, OWItems.COLOSSAL_SQUID_EYE.get(), "let_go_of_my_submarine", AdvancementType.CHALLENGE);
            createItemChangedAdvancement(rootOW, saver, OWItems.PRIMITIVE_DIVING_HELMET.get(), new ItemLike[]{
                    OWItems.PRIMITIVE_DIVING_HELMET.get(),
                    OWItems.PRIMITIVE_DIVING_CHESTPLATE.get(),
                    OWItems.PRIMITIVE_DIVING_LEGGINGS.get(),
                    OWItems.PRIMITIVE_DIVING_BOOTS.get()
            }, "primitive_diving_suit", "sunday_diver", AdvancementType.TASK);

            createBiomeAdvancement(rootOW, saver, biomes, OWItems.LAVENDER_BOUQUET.get(), OWManuscriptBiomes.surface(), "travel_log", AdvancementType.CHALLENGE, AdvancementRequirements.Strategy.AND);
            AdvancementHolder growingWings =
                    createImpossibleAdvancement(rootOW, saver, OWItems.CONDOR_GLIDER.get(), "growing_wings", AdvancementType.TASK);
            createImpossibleAdvancement(growingWings, saver, OWItems.CONDOR_FEATHER.get(), "above_the_clouds", AdvancementType.TASK);

            AdvancementHolder madeToMeasure =
                    createImpossibleAdvancement(rootOW, saver, OWBlocks.SADDLER.get(), "made_to_measure", AdvancementType.TASK);
            AdvancementHolder unleashed =
                    createImpossibleAdvancement(madeToMeasure, saver, OWItems.TIGER_SADDLE.get(), "unleashed", AdvancementType.GOAL);
            createImpossibleAdvancement(unleashed, saver, OWItems.LION_HEART.get(), "peak_condition", AdvancementType.CHALLENGE);
            createImpossibleAdvancement(unleashed, saver, Items.COBBLESTONE, "strike", AdvancementType.GOAL);
            createImpossibleAdvancement(unleashed, saver, OWItems.WHALE_SADDLE.get(), "all_inclusive_cruise", AdvancementType.GOAL);
            createImpossibleAdvancement(madeToMeasure, saver, OWItems.GIRAFFE_PLATFORM.get(), "room_with_a_view", AdvancementType.GOAL);
            AdvancementHolder homeworkDone =
                    createImpossibleAdvancement(rootOW, saver, Items.WRITABLE_BOOK, "homework_done", AdvancementType.TASK);
            createImpossibleAdvancement(homeworkDone, saver, OWItems.PEACOCK_FEATHER.get(), "new_look", AdvancementType.TASK);

            AdvancementHolder shoulderPerch =
                    createImpossibleAdvancement(rootOW, saver, OWItems.TOUCAN_BEAK.get(), "shoulder_perch", AdvancementType.TASK);
            createImpossibleAdvancement(shoulderPerch, saver, OWItems.SLOTH_SPAWN_EGG.get(), "not_today", AdvancementType.CHALLENGE);

            AdvancementHolder bullseye =
                    createImpossibleAdvancement(goodNight, saver, OWItems.TRANQUILIZER_DART.get(), "bullseye", AdvancementType.TASK);
            createItemChangedAdvancement(bullseye, saver, OWItems.BLOODY_SYRINGE.get(), OWItems.BLOODY_SYRINGE.get(), "blood_test", AdvancementType.TASK);
            createImpossibleAdvancement(rootOW, saver, OWItems.PRIMITIVE_BOOMERANG.get(), "ricochet", AdvancementType.CHALLENGE);
            createImpossibleAdvancement(rootOW, saver, OWItems.ROYAL_HORN.get(), "call_of_the_king", AdvancementType.GOAL);
            createImpossibleAdvancement(rootOW, saver, OWItems.PREDATOR_TOOTH.get(), "slippery", AdvancementType.GOAL);
            createImpossibleAdvancement(rootOW, saver, OWBlocks.BEAR_TRAP.get(), "watch_your_step", AdvancementType.TASK);
            createItemChangedAdvancement(rootOW, saver, OWItems.STEEL_INGOT.get(), OWItems.STEEL_INGOT.get(), "steel_age", AdvancementType.TASK);
            createItemChangedAdvancement(youSeeMe, saver, OWItems.CHITIN_CHESTPLATE.get(), new ItemLike[]{
                    OWItems.CHITIN_HELMET.get(),
                    OWItems.CHITIN_CHESTPLATE.get(),
                    OWItems.CHITIN_LEGGINGS.get(),
                    OWItems.CHITIN_BOOTS.get()
            }, "chitin_armor", "exoskeleton", AdvancementType.GOAL);

            AdvancementHolder strengthInNumbers =
                    createImpossibleAdvancement(rootOW, saver, Items.WHITE_BANNER, "strength_in_numbers", AdvancementType.TASK);
            createImpossibleAdvancement(strengthInNumbers, saver, Items.GOLDEN_SWORD, "glory_to_the_arena", AdvancementType.CHALLENGE);

            createImpossibleAdvancement(rootOW, saver, OWItems.PRIMATE_HAND.get(), "stop_thief", AdvancementType.TASK);
            createImpossibleAdvancement(rootOW, saver, OWItems.ORCA_FIN.get(), "jonah", AdvancementType.CHALLENGE);
            createImpossibleAdvancement(shoulderPerch, saver, Items.REDSTONE_LAMP, "living_battery", AdvancementType.TASK);
            createImpossibleAdvancement(shoulderPerch, saver, OWItems.SCAVENGER_BEAK.get(), "birds_eye_view", AdvancementType.GOAL);
            createImpossibleAdvancement(shoulderPerch, saver, OWItems.MOLE_CLAW.get(), "nose_for_treasure", AdvancementType.GOAL);
            createImpossibleAdvancement(madeToMeasure, saver, Items.HONEYCOMB, "honey_thief", AdvancementType.TASK);
            createImpossibleAdvancement(madeToMeasure, saver, Items.WATER_BUCKET, "volunteer_firefighter", AdvancementType.TASK);
            createImpossibleAdvancement(madeToMeasure, saver, OWItems.KERATIN.get(), "clear_the_way", AdvancementType.GOAL);
            createImpossibleAdvancement(madeToMeasure, saver, OWItems.HAMMERHEAD_SHARK_HEAD.get(), "contract_fulfilled", AdvancementType.GOAL);
            createImpossibleAdvancement(madeToMeasure, saver, OWItems.BOA_SHED.get(), "hearty_meal", AdvancementType.TASK);

            createImpossibleAdvancement(rootOW, saver, OWItems.PLANT_EMPRESS_MUSIC_DISC.get(), "weed_killer", AdvancementType.CHALLENGE);
            createImpossibleAdvancement(friendDead, saver, OWItems.RESURRECTION_AMULET.get(), "back_from_the_dead", AdvancementType.CHALLENGE);
            createImpossibleAdvancement(rootOW, saver, OWItems.BEAVER_CHAINSAW.get(), "timber", AdvancementType.GOAL);
            AdvancementHolder giantRobot =
                    createImpossibleAdvancement(captain, saver, OWItems.SEATITAN_BASIC_ARM.get(), "giant_robot", AdvancementType.GOAL);
            createImpossibleAdvancement(giantRobot, saver, OWItems.AUTO_REPAIR_MODULE.get(), "fully_loaded", AdvancementType.GOAL);
            createImpossibleAdvancement(captain, saver, OWItems.SEABUG_PORTHOLE.get(), "fender_bender", AdvancementType.TASK);
            createImpossibleAdvancement(rootOW, saver, OWItems.PRIMITIVE_ELECTRIC_MACE.get(), "thunderstruck", AdvancementType.TASK);
            createImpossibleAdvancement(intoTheUnknown, saver, Items.POINTED_DRIPSTONE, "heads_up", AdvancementType.GOAL);
            createImpossibleAdvancement(rootOW, saver, OWItems.BANANA.get(), "overripe", AdvancementType.TASK);
            createImpossibleAdvancement(homeworkDone, saver, Items.COMPASS, "mission_accomplished", AdvancementType.GOAL);

        }
    }

    public static AdvancementHolder createNotebookAdvancement(AdvancementHolder parent, Consumer<AdvancementHolder> saver) {
        Advancement.Builder builder = Advancement.Builder.advancement()
                .parent(parent)
                .display(Items.WRITTEN_BOOK,
                        Component.translatable("ow.advancements.nice_book.title"),
                        Component.translatable("ow.advancements.nice_book.description"),
                        null,
                        AdvancementType.CHALLENGE,
                        true,
                        true,
                        false);
        net.tiew.operationWild.advancements.OWAdvancements.TAMING.keySet().stream().sorted()
                .filter(OWAdvancementProvider::livesInTheWild)
                .forEach(species -> builder.addCriterion(species, CriteriaTriggers.IMPOSSIBLE.createCriterion(new ImpossibleTrigger.TriggerInstance())));
        return builder.save(saver, OperationWild.MOD_ID + ":nice_book");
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