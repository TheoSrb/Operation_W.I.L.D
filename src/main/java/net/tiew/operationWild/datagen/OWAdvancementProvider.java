package net.tiew.operationWild.datagen;

import net.minecraft.advancements.*;
import net.minecraft.advancements.critereon.*;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.PackOutput;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.ItemLike;
import net.neoforged.neoforge.common.data.AdvancementProvider;
import net.neoforged.neoforge.common.data.ExistingFileHelper;
import net.tiew.operationWild.OperationWild;
import net.tiew.operationWild.entity.OWEntityRegistry;
import net.tiew.operationWild.item.OWItems;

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
                    createImpossibleAdvancement(professionalTamer, saver, OWItems.MEDAL_0.get(), "legendary_tamer", AdvancementType.CHALLENGE);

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

            AdvancementHolder slothTamingAdvancement =
                    createNewTamingAdvancement(renownedTamer, saver, OWItems.SLOTH_SPAWN_EGG.get(), OWEntityRegistry.SLOTH.get(), "slow_and_steady", AdvancementType.GOAL);
                    createNewTamingAdvancement(renownedTamer, saver, OWItems.ORANGUTAN_SPAWN_EGG.get(), OWEntityRegistry.ORANGUTAN.get(), "lord_of_the_canopy", AdvancementType.GOAL);

            AdvancementHolder moleTamingAdvancement =
                    createNewTamingAdvancement(renownedTamer, saver, OWItems.MOLE_SPAWN_EGG.get(), OWEntityRegistry.MOLE.get(), "living_shovel", AdvancementType.GOAL);

            AdvancementHolder fennecTamingAdvancement =
                    createNewTamingAdvancement(renownedTamer, saver, OWItems.FENNEC_SPAWN_EGG.get(), OWEntityRegistry.FENNEC.get(), "desert_ears", AdvancementType.GOAL);

            AdvancementHolder toucanTamingAdvancement =
                    createNewTamingAdvancement(renownedTamer, saver, OWItems.TOUCAN_SPAWN_EGG.get(), OWEntityRegistry.TOUCAN.get(), "tropical_crown", AdvancementType.GOAL);


        }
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