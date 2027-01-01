package net.tiew.operationWild.datagen;

import net.minecraft.advancements.critereon.DamageSourcePredicate;
import net.minecraft.advancements.critereon.EntityFlagsPredicate;
import net.minecraft.advancements.critereon.EntityPredicate;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.loot.EntityLootSubProvider;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.flag.FeatureFlags;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.LootPool;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.entries.LootItem;
import net.minecraft.world.level.storage.loot.functions.ApplyBonusCount;
import net.minecraft.world.level.storage.loot.functions.EnchantedCountIncreaseFunction;
import net.minecraft.world.level.storage.loot.functions.SetItemCountFunction;
import net.minecraft.world.level.storage.loot.functions.SmeltItemFunction;
import net.minecraft.world.level.storage.loot.predicates.LootItemEntityPropertyCondition;
import net.minecraft.world.level.storage.loot.predicates.LootItemKilledByPlayerCondition;
import net.minecraft.world.level.storage.loot.predicates.LootItemRandomChanceCondition;
import net.minecraft.world.level.storage.loot.providers.number.ConstantValue;
import net.minecraft.world.level.storage.loot.providers.number.UniformGenerator;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.tiew.operationWild.entity.OWEntityRegistry;
import net.tiew.operationWild.item.OWItems;

import java.util.stream.Stream;

public class OWEntityLootTableProvider extends EntityLootSubProvider {

    public OWEntityLootTableProvider(HolderLookup.Provider provider) {
        super(FeatureFlags.REGISTRY.allFlags(), provider);
    }

    @Override
    public void generate() {

        this.add(OWEntityRegistry.KODIAK.get(), LootTable.lootTable()
                .withPool(createBasicPool(OWItems.KODIAK_COAT.get(), 0.0F, 2.0F, true))
                .withPool(createBasicPool(OWItems.RAW_KODIAK.get(), 1.0F, 3.0F, true, true))
                .withPool(createRarePool(OWItems.PREDATOR_TOOTH.get(), 0.4F, 1, false))
                .withPool(createBasicPool(OWItems.THICK_LEATHER.get(), 1.0F, 2.0F, true))
                .withPool(createRarePool(OWItems.GIANT_BONE.get(), 0.3F, 1, false))
        );

        this.add(OWEntityRegistry.TIGER.get(), LootTable.lootTable()
                .withPool(createBasicPool(OWItems.TIGER_FUR.get(), 1.0F, 3.0F, true))
                .withPool(createBasicPool(OWItems.RAW_TIGER.get(), 1.0F, 2.0F, true, true))
                .withPool(createRarePool(OWItems.PREDATOR_TOOTH.get(), 0.65F, 1, false))
        );

        this.add(OWEntityRegistry.CROCODILE.get(), LootTable.lootTable()
                .withPool(createBasicPool(OWItems.RAW_CROCODILE.get(), 1.0F, 3.0F, true, true))
                .withPool(createBasicPool(OWItems.CROCODILE_SCALE.get(), 1.0F, 2.0F, true))
                .withPool(createRarePoolWithLooting(OWItems.THICK_LEATHER.get(), 0.5F, 1.0F, 1.0F))
                .withPool(createRarePool(OWItems.PREDATOR_TOOTH.get(), 0.5F, 1, false))
        );

        this.add(OWEntityRegistry.ORCA.get(), LootTable.lootTable()
                .withPool(createBasicPool(OWItems.RAW_ORCA.get(), 2.0F, 4.0F, true, true))
                .withPool(createBasicPool(OWItems.THICK_LEATHER.get(), 1.0F, 2.0F, true))
                .withPool(createRarePool(OWItems.ORCA_FIN.get(), 0.5F, 1, false))
                .withPool(createRarePool(OWItems.PREDATOR_TOOTH.get(), 0.4F, 1, false))
                .withPool(createRarePool(OWItems.GIANT_BONE.get(), 0.35F, 1, false))
        );

        this.add(OWEntityRegistry.BOA.get(), LootTable.lootTable()
                .withPool(createBasicPool(OWItems.VENOMOUS_GLANDS.get(), 0.0F, 2.0F, true))
                .withPool(createBasicPool(OWItems.RAW_BOA.get(), 1.0F, 3.0F, true))
                .withPool(createRarePool(OWItems.VENOMOUS_TOOTH.get(), 0.35F, 1, false))
                .withPool(createRarePool(OWItems.BOA_TONG.get(), 0.5F, 1, false))
                .withPool(createRarePoolWithLooting(OWItems.BOA_SHED.get(), 0.5F, 1.0F, 2.0F))
        );

        this.add(OWEntityRegistry.KANGAROO.get(), LootTable.lootTable()
                .withPool(createBasicPool(OWItems.RAW_KANGAROO.get(), 1.0F, 2.0F, true, true))
                .withPool(createBasicPool(Items.LEATHER, 1.0F, 2.0F, true))
                .withPool(createRarePool(OWItems.KANGAROO_FOOT.get(), 0.35F, 1, false))
        );


        this.add(OWEntityRegistry.ELEPHANT.get(), LootTable.lootTable()
                .withPool(createBasicPool(OWItems.RAW_ELEPHANT.get(), 3.0F, 5.0F, true, true))
                .withPool(createBasicPool(OWItems.VERY_THICK_LEATHER.get(), 1.0F, 2.0F, true))
                .withPool(createBasicPool(OWItems.TUSK.get(), 1.0F, 2.0F, true))
                .withPool(createRarePoolWithLooting(OWItems.GIANT_BONE.get(), 0.5F, 1.0F, 2.0F))
        );
        this.add(OWEntityRegistry.RED_PANDA.get(), LootTable.lootTable()
                .withPool(createBasicPool(OWItems.RAW_RED_PANDA.get(), 1.0F, 2.0F, true, true))
        );
        this.add(OWEntityRegistry.CHAMELEON.get(), LootTable.lootTable()
                .withPool(createBasicPool(OWItems.RAW_CHAMELEON.get(), 1.0F, 1.0F, true, true))
                .withPool(createRarePool(OWItems.CHAMELEON_TONGUE.get(), 0.5F, 1, false))
                .withPool(createRarePool(OWItems.CHAMELEON_ESSENCE.get(), 0.25F, 1, false))
        );
        this.add(OWEntityRegistry.TARANTULA.get(), LootTable.lootTable()
                .withPool(createBasicPool(OWItems.CHITIN.get(), 1.0F, 2.0F, true))
                .withPool(createRarePoolWithLooting(OWItems.TARANTULA_LEG.get(), 0.5F, 1.0F, 2.0F))
        );
        this.add(OWEntityRegistry.GORILLA.get(), LootTable.lootTable()
                .withPool(createBasicPool(OWItems.RAW_GORILLA.get(), 1.0F, 3.0F, true, true))
                .withPool(createBasicPool(Items.LEATHER, 1.0F, 2.0F, true))
                .withPool(createRarePool(OWItems.PRIMATE_HAND.get(), 0.25F, 1, false))
        );
        this.add(OWEntityRegistry.ORANGUTAN.get(), LootTable.lootTable()
                .withPool(createBasicPool(OWItems.RAW_ORANGUTAN.get(), 1.0F, 2.0F, true, true))
                .withPool(createBasicPool(Items.LEATHER, 0.0F, 1.0F, true))
                .withPool(createRarePool(OWItems.PRIMATE_HAND.get(), 0.25F, 1, false))
        );
        this.add(OWEntityRegistry.HIPPOPOTAMUS.get(), LootTable.lootTable()
                .withPool(createBasicPool(OWItems.RAW_HIPPOPOTAMUS.get(), 2.0F, 4.0F, true, true))
                .withPool(createBasicPool(OWItems.THICK_LEATHER.get(), 1.0F, 3.0F, true))
                .withPool(createRarePool(OWItems.TUSK.get(), 0.35F, 1, false))
                .withPool(createRarePool(OWItems.GIANT_BONE.get(), 0.35F, 1, false))
        );
        this.add(OWEntityRegistry.LION.get(), LootTable.lootTable()
                .withPool(createBasicPool(OWItems.RAW_LION.get(), 1.0F, 3.0F, true, true))
                .withPool(createBasicPool(OWItems.LION_FUR.get(), 1.0F, 2.0F, true))
                .withPool(createRarePoolWithLooting(OWItems.FELINE_CLAW.get(), 0.5F, 1.0F, 2.0F))
                .withPool(createRarePool(OWItems.PREDATOR_TOOTH.get(), 0.5F, 1, false))
                .withPool(createRarePool(OWItems.LION_HEART.get(), 0.15F, 1, false))
        );
        this.add(OWEntityRegistry.PEACOCK.get(), LootTable.lootTable()
                .withPool(createBasicPool(OWItems.RAW_PEACOCK.get(), 1.0F, 2.0F, true, true))
                .withPool(createBasicPool(OWItems.PEACOCK_FEATHER.get(), 0.0F, 2.0F, true))
        );
        this.add(OWEntityRegistry.COLOSSAL_SQUID.get(), LootTable.lootTable()
                .withPool(createBasicPool(OWItems.RAW_COLOSSAL_SQUID.get(), 3.0F, 5.0F, true, true))
                .withPool(createBasicPool(OWItems.HOOKED_TENTACLE.get(), 1.0F, 2.0F, true))
                .withPool(createRarePool(OWItems.COLOSSAL_SQUID_EYE.get(), 0.35F, 1, false))
        );
        this.add(OWEntityRegistry.CONDOR.get(), LootTable.lootTable()
                .withPool(createBasicPool(OWItems.RAW_CONDOR.get(), 1.0F, 2.0F, true, true))
                .withPool(createBasicPool(OWItems.CONDOR_FEATHER.get(), 0.0F, 2.0F, true))
                .withPool(createRarePool(OWItems.SCAVENGER_BEAK.get(), 0.35F, 1, false))
        );
        this.add(OWEntityRegistry.WHALE.get(), LootTable.lootTable()
                .withPool(createBasicPool(OWItems.RAW_WHALE.get(), 4.0F, 6.0F, true, true))
                .withPool(createBasicPool(OWItems.WHALE_GREASE.get(), 2.0F, 4.0F, true))
                .withPool(createBasicPool(OWItems.VERY_THICK_LEATHER.get(), 2.0F, 3.0F, true))
                .withPool(createBasicPool(OWItems.GIANT_BONE.get(), 1.0F, 2.0F, true))
        );
        this.add(OWEntityRegistry.OARFISH.get(), LootTable.lootTable()
                .withPool(createBasicPool(OWItems.RAW_OARFISH.get(), 1.0F, 3.0F, true, true))
        );
        this.add(OWEntityRegistry.JELLYFISH.get(), LootTable.lootTable()
                .withPool(createBasicPool(OWItems.STINGING_FILAMENT.get(), 1.0F, 3.0F, true))
                .withPool(LootPool.lootPool()
                        .setRolls(ConstantValue.exactly(1.0F))
                        .add(LootItem.lootTableItem(OWItems.BIOLUMINESCENT_JELLY.get()))
                        .when(LootItemRandomChanceCondition.randomChance(0.25F)))
        );
        this.add(OWEntityRegistry.SLOTH.get(), LootTable.lootTable()
                .withPool(createBasicPool(OWItems.RAW_SLOTH.get(), 1.0F, 2.0F, true, true))
        );
        this.add(OWEntityRegistry.MOLE.get(), LootTable.lootTable()
                .withPool(createBasicPool(OWItems.RAW_MOLE.get(), 1.0F, 1.0F, true, true))
                .withPool(createRarePoolWithLooting(OWItems.MOLE_CLAW.get(), 0.5F, 1.0F, 2.0F))
        );
        this.add(OWEntityRegistry.FENNEC.get(), LootTable.lootTable()
                .withPool(createBasicPool(OWItems.RAW_FENNEC.get(), 1.0F, 1.0F, true, true))
                .withPool(createRarePool(OWItems.FENNEC_EAR.get(), 0.4F, 1, false))
        );
        this.add(OWEntityRegistry.TOUCAN.get(), LootTable.lootTable()
                .withPool(createBasicPool(OWItems.RAW_TOUCAN.get(), 1.0F, 1.0F, true, true))
                .withPool(createRarePool(OWItems.TOUCAN_BEAK.get(), 0.5F, 1, false))
        );
        this.add(OWEntityRegistry.CASSOWARY.get(), LootTable.lootTable()
                .withPool(createBasicPool(OWItems.RAW_CASSOWARY.get(), 1.0F, 3.0F, true, true))
                .withPool(createRarePool(OWItems.CASSOWARY_SPUR.get(), 0.5F, 1, false))
        );
        this.add(OWEntityRegistry.PRAYING_MANTIS.get(), LootTable.lootTable()
                .withPool(createBasicPool(OWItems.RAW_PRAYING_MANTIS.get(), 1.0F, 2.0F, true, true))
                .withPool(createRarePool(OWItems.MANTIS_ARM.get(), 0.5F, 1, false))
                .withPool(createRarePoolWithLooting(OWItems.MANTIS_WING.get(), 0.5F, 1.0F, 2.0F))
        );
        this.add(OWEntityRegistry.EMPEROR_SCORPION.get(), LootTable.lootTable()
                .withPool(createBasicPool(OWItems.SCORPION_CLAW.get(), 1.0F, 2.0F, true))
                .withPool(createRarePool(OWItems.SCORPION_STINGER.get(), 0.5F, 1, false))
        );
        this.add(OWEntityRegistry.SPIDER_CRAB.get(), LootTable.lootTable()
                .withPool(createBasicPool(OWItems.SPIDER_CRAB_CLAW.get(), 1.0F, 2.0F, true))
        );
        this.add(OWEntityRegistry.CENTIPEDE.get(), LootTable.lootTable()
                .withPool(createBasicPool(OWItems.CENTIPEDE_CARAPACE.get(), 1.0F, 2.0F, true))
        );
        this.add(OWEntityRegistry.OWL.get(), LootTable.lootTable()
                .withPool(createBasicPool(Items.FEATHER, 1.0F, 3.0F, true))
                .withPool(createRarePool(OWItems.OWL_EYE.get(), 0.25F, 1, false))
        );
        this.add(OWEntityRegistry.PORCUPINE.get(), LootTable.lootTable()
                .withPool(createBasicPool(OWItems.PORCUPINE_QUILL.get(), 1.0F, 3.0F, true))
        );
        this.add(OWEntityRegistry.KOMODO_DRAGON.get(), LootTable.lootTable()
                .withPool(createBasicPool(OWItems.RAW_KOMODO_DRAGON.get(), 1.0F, 2.0F, true, true))
                .withPool(createBasicPool(OWItems.VENOMOUS_GLANDS.get(), 1.0F, 2.0F, true))
                .withPool(createBasicPool(Items.LEATHER, 1.0F, 2.0F, true))
        );
        this.add(OWEntityRegistry.WALRUS.get(), LootTable.lootTable()
                .withPool(createBasicPool(OWItems.RAW_WALRUS.get(), 2.0F, 4.0F, true, true))
                .withPool(createBasicPool(OWItems.THICK_LEATHER.get(), 1.0F, 2.0F, true))
                .withPool(createRarePoolWithLooting(OWItems.TUSK.get(), 0.6F, 1.0F, 2.0F))
        );
        this.add(OWEntityRegistry.MANTA.get(), LootTable.lootTable()
                .withPool(createBasicPool(OWItems.RAW_MANTA.get(), 1.0F, 3.0F, true, true))
                .withPool(createRarePool(OWItems.MANTA_STING.get(), 0.5F, 1, false))
        );
        this.add(OWEntityRegistry.HAMMERHEAD_SHARK.get(), LootTable.lootTable()
                .withPool(createBasicPool(OWItems.RAW_HAMMERHEAD_SHARK.get(), 1.0F, 3.0F, true, true))
                .withPool(createBasicPool(OWItems.SHARK_FIN.get(), 0.0F, 1.0F, true))
                .withPool(createBasicPool(OWItems.PREDATOR_TOOTH.get(), 0.0F, 2.0F, true))
                .withPool(createRarePool(OWItems.HAMMERHEAD_SHARK_HEAD.get(), 0.25F, 1, false))
        );
        this.add(OWEntityRegistry.GOBLIN_SHARK.get(), LootTable.lootTable()
                .withPool(createBasicPool(OWItems.PREDATOR_TOOTH.get(), 1.0F, 3.0F, true))
        );
        this.add(OWEntityRegistry.ANGLERFISH.get(), LootTable.lootTable()
                .withPool(createRarePool(OWItems.ANGLERFISH_LANTERN.get(), 0.5F, 1, false))
        );
        this.add(OWEntityRegistry.BATHYNOME.get(), LootTable.lootTable()
                .withPool(createBasicPool(OWItems.BATHYNOMUS_SHELL.get(), 1.0F, 1.0F, true))
        );
        this.add(OWEntityRegistry.VULTURE.get(), LootTable.lootTable()
                .withPool(createBasicPool(OWItems.RAW_VULTURE.get(), 1.0F, 2.0F, true, true))
                .withPool(createRarePool(OWItems.SCAVENGER_BEAK.get(), 0.5F, 1, false))
                .withPool(createBasicPool(Items.FEATHER, 0.0F, 2.0F, true))
        );
        this.add(OWEntityRegistry.BUFFALO.get(), LootTable.lootTable()
                .withPool(createRarePool(OWItems.THICK_LEATHER.get(), 0.5F, 1, false))
        );
        this.add(OWEntityRegistry.MOOSE.get(), LootTable.lootTable()
                .withPool(createBasicPool(OWItems.RAW_MOOSE.get(), 2.0F, 4.0F, true, true))
                .withPool(createRarePool(OWItems.MOOSE_ANTLER.get(), 0.5F, 1, false))
                .withPool(createRarePool(OWItems.THICK_LEATHER.get(), 0.5F, 1, false))
        );
        this.add(OWEntityRegistry.RHINOCEROS.get(), LootTable.lootTable()
                .withPool(createBasicPool(OWItems.RAW_RHINOCEROS.get(), 1.0F, 3.0F, true, true))
                .withPool(createBasicPool(OWItems.THICK_LEATHER.get(), 1.0F, 3.0F, true))
                .withPool(createRarePoolWithLooting(OWItems.KERATIN.get(), 0.75F, 1.0F, 2.0F))
                .withPool(createRarePool(OWItems.GIANT_BONE.get(), 0.35F, 1, false))
        );
        this.add(OWEntityRegistry.GIRAFFE.get(), LootTable.lootTable()
                .withPool(createBasicPool(OWItems.RAW_GIRAFFE.get(), 2.0F, 4.0F, true, true))
                .withPool(createBasicPool(OWItems.GIRAFFE_HIDE.get(), 1.0F, 2.0F, true))
                .withPool(createRarePoolWithLooting(OWItems.THICK_LEATHER.get(), 0.5F, 1.0F, 1.0F))
                .withPool(createRarePool(OWItems.GIANT_BONE.get(), 0.3F, 1, false))
        );

        this.add(OWEntityRegistry.SEABUG.get(), LootTable.lootTable());
        this.add(OWEntityRegistry.SEAWRAITH.get(), LootTable.lootTable());
        this.add(OWEntityRegistry.SEACRAWLER.get(), LootTable.lootTable());
        this.add(OWEntityRegistry.SEATITAN.get(), LootTable.lootTable());
        this.add(OWEntityRegistry.SEABUG_SHARD_0.get(), LootTable.lootTable());
        this.add(OWEntityRegistry.SEABUG_SHARD_1.get(), LootTable.lootTable());
        this.add(OWEntityRegistry.SEABUG_SHARD_2.get(), LootTable.lootTable());
        this.add(OWEntityRegistry.PLANT_EMPRESS.get(), LootTable.lootTable());
        this.add(OWEntityRegistry.MORVETH.get(), LootTable.lootTable());
        this.add(OWEntityRegistry.MAYA_GUARDIAN.get(), LootTable.lootTable());
        this.add(OWEntityRegistry.BASILISK.get(), LootTable.lootTable());

    }

    @Override
    protected Stream<EntityType<?>> getKnownEntityTypes() {
        return OWEntityRegistry.ENTITY_TYPES.getEntries().stream().map(DeferredHolder::get);
    }

    private LootPool.Builder createBasicPool(Item item, float minCount, float maxCount, boolean withLooting) {
        return createBasicPool(item, minCount, maxCount, withLooting, false);
    }

    private LootPool.Builder createBasicPool(Item item, float minCount, float maxCount, boolean withLooting, boolean withFireSmelting) {
        LootItem.Builder<?> lootItem = LootItem.lootTableItem(item)
                .apply(SetItemCountFunction.setCount(UniformGenerator.between(minCount, maxCount)));

        if (withLooting) {
            lootItem.apply(EnchantedCountIncreaseFunction.lootingMultiplier(this.registries, UniformGenerator.between(0.0F, 1.0F)));
        }

        if (withFireSmelting) {
            lootItem.apply(SmeltItemFunction.smelted()
                    .when(LootItemEntityPropertyCondition.hasProperties(LootContext.EntityTarget.THIS,
                            EntityPredicate.Builder.entity()
                                    .flags(EntityFlagsPredicate.Builder.flags().setOnFire(true))
                                    .build())));
        }

        return LootPool.lootPool()
                .setRolls(ConstantValue.exactly(1))
                .add(lootItem);
    }

    private LootPool.Builder createRarePool(Item item, float chance, int exactCount, boolean withLooting) {
        LootItem.Builder<?> lootItem = LootItem.lootTableItem(item).apply(SetItemCountFunction.setCount(ConstantValue.exactly(exactCount)));

        if (withLooting) {
            lootItem.apply(EnchantedCountIncreaseFunction.lootingMultiplier(this.registries, UniformGenerator.between(0.0F, 1.0F)));
        }

        lootItem.when(LootItemRandomChanceCondition.randomChance(chance));

        return LootPool.lootPool()
                .setRolls(ConstantValue.exactly(1))
                .add(lootItem);
    }

    private LootPool.Builder createPlayerKillPool(Item item, float chance, int exactCount) {
        return LootPool.lootPool()
                .setRolls(ConstantValue.exactly(1))
                .add(LootItem.lootTableItem(item)
                        .when(LootItemKilledByPlayerCondition.killedByPlayer())
                        .when(LootItemRandomChanceCondition.randomChance(chance))
                        .apply(SetItemCountFunction.setCount(ConstantValue.exactly(exactCount)))
                        .apply(EnchantedCountIncreaseFunction.lootingMultiplier(this.registries, UniformGenerator.between(0.0F, 1.0F)))
                );
    }

    private LootPool.Builder createSimplePool(Item item, int count) {
        return LootPool.lootPool()
                .setRolls(ConstantValue.exactly(1))
                .add(LootItem.lootTableItem(item)
                        .apply(SetItemCountFunction.setCount(ConstantValue.exactly(count)))
                );
    }

    private LootPool.Builder createRarePoolWithLooting(Item item, float chance, float minCount, float maxCount) {
        return LootPool.lootPool()
                .setRolls(ConstantValue.exactly(1))
                .add(LootItem.lootTableItem(item)
                        .when(LootItemRandomChanceCondition.randomChance(chance))
                        .apply(SetItemCountFunction.setCount(UniformGenerator.between(minCount, maxCount)))
                        .apply(EnchantedCountIncreaseFunction.lootingMultiplier(this.registries, UniformGenerator.between(0.0F, 1.0F)))
                );
    }
}