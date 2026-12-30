package net.tiew.operationWild.core;

import net.minecraft.tags.ItemTags;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.Ingredient;
import net.tiew.operationWild.entity.animals.aquatic.ColossalSquidEntity;
import net.tiew.operationWild.entity.animals.aquatic.CrocodileEntity;
import net.tiew.operationWild.entity.animals.aquatic.GoblinSharkEntity;
import net.tiew.operationWild.entity.animals.aquatic.HammerheadSharkEntity;
import net.tiew.operationWild.entity.animals.aquatic.HippopotamusEntity;
import net.tiew.operationWild.entity.animals.aquatic.MantaEntity;
import net.tiew.operationWild.entity.animals.aquatic.OarfishEntity;
import net.tiew.operationWild.entity.animals.aquatic.OrcaEntity;
import net.tiew.operationWild.entity.animals.aquatic.WalrusEntity;
import net.tiew.operationWild.entity.animals.aquatic.SpiderCrabEntity;
import net.tiew.operationWild.entity.animals.aquatic.WhaleEntity;
import net.tiew.operationWild.entity.animals.flying.CondorEntity;
import net.tiew.operationWild.entity.animals.terrestrial.BoaEntity;
import net.tiew.operationWild.entity.animals.terrestrial.CassowaryEntity;
import net.tiew.operationWild.entity.animals.terrestrial.ElephantEntity;
import net.tiew.operationWild.entity.animals.terrestrial.GiraffeEntity;
import net.tiew.operationWild.entity.animals.terrestrial.KangarooEntity;
import net.tiew.operationWild.entity.animals.terrestrial.KodiakEntity;
import net.tiew.operationWild.entity.animals.terrestrial.KomodoDragonEntity;
import net.tiew.operationWild.entity.animals.terrestrial.LionEntity;
import net.tiew.operationWild.entity.animals.terrestrial.OrangutanEntity;
import net.tiew.operationWild.entity.animals.terrestrial.PrayingMantisEntity;
import net.tiew.operationWild.entity.animals.terrestrial.CentipedeEntity;
import net.tiew.operationWild.entity.animals.terrestrial.EmperorScorpionEntity;
import net.tiew.operationWild.entity.animals.terrestrial.MooseEntity;
import net.tiew.operationWild.entity.animals.terrestrial.BuffaloEntity;
import net.tiew.operationWild.entity.animals.terrestrial.RhinocerosEntity;
import net.tiew.operationWild.entity.animals.terrestrial.TigerEntity;
import net.tiew.operationWild.item.OWItems;

import java.util.Comparator;
import java.util.List;
import java.util.stream.IntStream;

public final class OWSaddleRecipes {

    private OWSaddleRecipes() {}

    private static final class Holder {
        static final List<OWSaddleRecipe> LIST = build();
        static final List<Integer> DISPLAY_ORDER = IntStream.range(0, LIST.size()).boxed()
                .sorted(Comparator.comparingDouble(index -> LIST.get(index).tamingThreshold())).toList();
    }

    public static List<OWSaddleRecipe> all() {
        return Holder.LIST;
    }

    public static List<Integer> displayOrder() {
        return Holder.DISPLAY_ORDER;
    }

    public static int size() {
        return all().size();
    }

    public static OWSaddleRecipe byIndex(int index) {
        List<OWSaddleRecipe> all = all();
        return index >= 0 && index < all.size() ? all.get(index) : null;
    }

    public static int indexOf(String id) {
        List<OWSaddleRecipe> all = all();
        for (int i = 0; i < all.size(); i++) {
            if (all.get(i).id().equals(id)) return i;
        }
        return -1;
    }

    private static List<OWSaddleRecipe> build() {
        return List.of(
                new OWSaddleRecipe("boa", "entity.ow.boa", OWItems.BOA_SADDLE,
                        BoaEntity.TAMING_EXPERIENCE, BoaEntity.ENTITY_COLOR,
                        List.of(OWSaddleRecipe.Need.of(Items.LEATHER, 7),
                                OWSaddleRecipe.Need.of(Items.IRON_INGOT, 4),
                                OWSaddleRecipe.Need.of(OWItems.PLANT_FIBER, 19))),

                new OWSaddleRecipe("kodiak", "entity.ow.kodiak", OWItems.KODIAK_SADDLE,
                        KodiakEntity.TAMING_EXPERIENCE, KodiakEntity.ENTITY_COLOR,
                        List.of(OWSaddleRecipe.Need.of(OWItems.THICK_LEATHER, 7),
                                OWSaddleRecipe.Need.of(Items.IRON_INGOT, 16),
                                OWSaddleRecipe.Need.of(OWItems.PLANT_FIBER, 15),
                                OWSaddleRecipe.Need.of(Items.SHIELD, 1))),

                new OWSaddleRecipe("tiger", "entity.ow.tiger", OWItems.TIGER_SADDLE,
                        TigerEntity.TAMING_EXPERIENCE, TigerEntity.ENTITY_COLOR,
                        List.of(OWSaddleRecipe.Need.of(Items.LEATHER, 22),
                                OWSaddleRecipe.Need.of(Items.IRON_INGOT, 13),
                                OWSaddleRecipe.Need.of(OWItems.PLANT_FIBER, 26),
                                OWSaddleRecipe.Need.of(OWItems.KERATIN, 5))),

                new OWSaddleRecipe("crocodile", "entity.ow.crocodile", OWItems.CROCODILE_SADDLE,
                        CrocodileEntity.TAMING_EXPERIENCE, CrocodileEntity.ENTITY_COLOR,
                        List.of(OWSaddleRecipe.Need.of(OWItems.THICK_LEATHER, 6),
                                OWSaddleRecipe.Need.of(Items.IRON_INGOT, 18),
                                OWSaddleRecipe.Need.of(OWItems.PLANT_FIBER, 28),
                                OWSaddleRecipe.Need.of(OWItems.KERATIN, 7))),

                new OWSaddleRecipe("orca", "entity.ow.orca", OWItems.ORCA_SADDLE,
                        OrcaEntity.TAMING_EXPERIENCE, OrcaEntity.ENTITY_COLOR,
                        List.of(OWSaddleRecipe.Need.of(OWItems.THICK_LEATHER, 9),
                                OWSaddleRecipe.Need.of(Items.IRON_INGOT, 9),
                                OWSaddleRecipe.Need.of(OWItems.PLANT_FIBER, 32))),

                new OWSaddleRecipe("elephant", "entity.ow.elephant", OWItems.ELEPHANT_SADDLE,
                        ElephantEntity.TAMING_EXPERIENCE, ElephantEntity.ENTITY_COLOR,
                        List.of(OWSaddleRecipe.Need.of(Items.GOLD_INGOT, 16),
                                OWSaddleRecipe.Need.of(OWItems.PLANT_FIBER, 31),
                                OWSaddleRecipe.Need.colored(Ingredient.of(ItemTags.WOOL), 18,
                                        "saddler.material.wool.primary", 0),
                                OWSaddleRecipe.Need.colored(Ingredient.of(ItemTags.WOOL), 12,
                                        "saddler.material.wool.secondary", 1))),

                new OWSaddleRecipe("kangaroo", "entity.ow.kangaroo", OWItems.KANGAROO_SADDLE,
                        KangarooEntity.TAMING_EXPERIENCE, KangarooEntity.ENTITY_COLOR,
                        List.of(OWSaddleRecipe.Need.of(Items.LEATHER, 6),
                                OWSaddleRecipe.Need.of(Items.IRON_INGOT, 3),
                                OWSaddleRecipe.Need.of(OWItems.PLANT_FIBER, 15))),

                new OWSaddleRecipe("manta", "entity.ow.manta", OWItems.MANTA_SADDLE,
                        MantaEntity.TAMING_EXPERIENCE, MantaEntity.ENTITY_COLOR,
                        List.of(OWSaddleRecipe.Need.of(Items.LEATHER, 10),
                                OWSaddleRecipe.Need.of(Items.IRON_INGOT, 6),
                                OWSaddleRecipe.Need.of(OWItems.PLANT_FIBER, 18),
                                OWSaddleRecipe.Need.of(OWItems.CHITIN, 5))),

                new OWSaddleRecipe("oarfish", "entity.ow.oarfish", OWItems.OARFISH_SADDLE,
                        OarfishEntity.TAMING_EXPERIENCE, OarfishEntity.ENTITY_COLOR,
                        List.of(OWSaddleRecipe.Need.of(Items.LEATHER, 14),
                                OWSaddleRecipe.Need.of(Items.IRON_INGOT, 7),
                                OWSaddleRecipe.Need.of(OWItems.PLANT_FIBER, 20))),

                new OWSaddleRecipe("praying_mantis", "entity.ow.praying_mantis", OWItems.PRAYING_MANTIS_SADDLE,
                        PrayingMantisEntity.TAMING_EXPERIENCE, PrayingMantisEntity.ENTITY_COLOR,
                        List.of(OWSaddleRecipe.Need.of(Items.LEATHER, 14),
                                OWSaddleRecipe.Need.of(Items.IRON_INGOT, 6),
                                OWSaddleRecipe.Need.of(OWItems.PLANT_FIBER, 22),
                                OWSaddleRecipe.Need.of(OWItems.CHITIN, 10))),

                new OWSaddleRecipe("cassowary", "entity.ow.cassowary", OWItems.CASSOWARY_SADDLE,
                        CassowaryEntity.TAMING_EXPERIENCE, CassowaryEntity.ENTITY_COLOR,
                        List.of(OWSaddleRecipe.Need.of(Items.LEATHER, 14),
                                OWSaddleRecipe.Need.of(Items.IRON_INGOT, 9),
                                OWSaddleRecipe.Need.of(OWItems.PLANT_FIBER, 18),
                                OWSaddleRecipe.Need.of(Items.SHIELD, 1))),

                new OWSaddleRecipe("lion", "entity.ow.lion", OWItems.LION_SADDLE,
                        LionEntity.TAMING_EXPERIENCE, LionEntity.ENTITY_COLOR,
                        List.of(OWSaddleRecipe.Need.of(Items.LEATHER, 18),
                                OWSaddleRecipe.Need.of(Items.IRON_INGOT, 12),
                                OWSaddleRecipe.Need.of(OWItems.PLANT_FIBER, 20),
                                OWSaddleRecipe.Need.of(Items.SHIELD, 1))),

                new OWSaddleRecipe("komodo_dragon", "entity.ow.komodo_dragon", OWItems.KOMODO_DRAGON_SADDLE,
                        KomodoDragonEntity.TAMING_EXPERIENCE, KomodoDragonEntity.ENTITY_COLOR,
                        List.of(OWSaddleRecipe.Need.of(Items.LEATHER, 20),
                                OWSaddleRecipe.Need.of(Items.IRON_INGOT, 12),
                                OWSaddleRecipe.Need.of(OWItems.PLANT_FIBER, 22),
                                OWSaddleRecipe.Need.of(Items.SHIELD, 1))),

                new OWSaddleRecipe("orangutan", "entity.ow.orangutan", OWItems.ORANGUTAN_SADDLE,
                        OrangutanEntity.TAMING_EXPERIENCE, OrangutanEntity.ENTITY_COLOR,
                        List.of(OWSaddleRecipe.Need.of(Items.LEATHER, 18),
                                OWSaddleRecipe.Need.of(Items.IRON_INGOT, 11),
                                OWSaddleRecipe.Need.of(OWItems.PLANT_FIBER, 24),
                                OWSaddleRecipe.Need.of(Items.SHIELD, 1))),

                new OWSaddleRecipe("hammerhead_shark", "entity.ow.hammerhead_shark", OWItems.HAMMERHEAD_SHARK_SADDLE,
                        HammerheadSharkEntity.TAMING_EXPERIENCE, HammerheadSharkEntity.ENTITY_COLOR,
                        List.of(OWSaddleRecipe.Need.of(Items.LEATHER, 18),
                                OWSaddleRecipe.Need.of(Items.IRON_INGOT, 14),
                                OWSaddleRecipe.Need.of(OWItems.PLANT_FIBER, 22),
                                OWSaddleRecipe.Need.of(OWItems.CHITIN, 7))),

                new OWSaddleRecipe("goblin_shark", "entity.ow.goblin_shark", OWItems.GOBLIN_SHARK_SADDLE,
                        GoblinSharkEntity.TAMING_EXPERIENCE, GoblinSharkEntity.ENTITY_COLOR,
                        List.of(OWSaddleRecipe.Need.of(Items.LEATHER, 16),
                                OWSaddleRecipe.Need.of(Items.IRON_INGOT, 12),
                                OWSaddleRecipe.Need.of(OWItems.PLANT_FIBER, 22),
                                OWSaddleRecipe.Need.of(OWItems.CHITIN, 6))),

                new OWSaddleRecipe("walrus", "entity.ow.walrus", OWItems.WALRUS_SADDLE,
                        WalrusEntity.TAMING_EXPERIENCE, WalrusEntity.ENTITY_COLOR,
                        List.of(OWSaddleRecipe.Need.of(OWItems.THICK_LEATHER, 6),
                                OWSaddleRecipe.Need.of(Items.IRON_INGOT, 12),
                                OWSaddleRecipe.Need.of(OWItems.PLANT_FIBER, 24))),

                new OWSaddleRecipe("condor", "entity.ow.condor", OWItems.CONDOR_SADDLE,
                        CondorEntity.TAMING_EXPERIENCE, CondorEntity.ENTITY_COLOR,
                        List.of(OWSaddleRecipe.Need.of(Items.LEATHER, 20),
                                OWSaddleRecipe.Need.of(Items.IRON_INGOT, 10),
                                OWSaddleRecipe.Need.of(OWItems.PLANT_FIBER, 28),
                                OWSaddleRecipe.Need.of(OWItems.KERATIN, 5))),

                new OWSaddleRecipe("hippopotamus", "entity.ow.hippopotamus", OWItems.HIPPOPOTAMUS_SADDLE,
                        HippopotamusEntity.TAMING_EXPERIENCE, HippopotamusEntity.ENTITY_COLOR,
                        List.of(OWSaddleRecipe.Need.of(OWItems.THICK_LEATHER, 8),
                                OWSaddleRecipe.Need.of(Items.IRON_INGOT, 17),
                                OWSaddleRecipe.Need.of(OWItems.PLANT_FIBER, 26),
                                OWSaddleRecipe.Need.of(Items.SHIELD, 1))),

                new OWSaddleRecipe("rhinoceros", "entity.ow.rhinoceros", OWItems.RHINOCEROS_SADDLE,
                        RhinocerosEntity.TAMING_EXPERIENCE, RhinocerosEntity.ENTITY_COLOR,
                        List.of(OWSaddleRecipe.Need.of(OWItems.THICK_LEATHER, 7),
                                OWSaddleRecipe.Need.of(Items.IRON_INGOT, 20),
                                OWSaddleRecipe.Need.of(OWItems.PLANT_FIBER, 24),
                                OWSaddleRecipe.Need.of(Items.SHIELD, 1))),

                new OWSaddleRecipe("giraffe", "entity.ow.giraffe", OWItems.GIRAFFE_SADDLE,
                        GiraffeEntity.TAMING_EXPERIENCE, GiraffeEntity.ENTITY_COLOR,
                        List.of(OWSaddleRecipe.Need.of(OWItems.THICK_LEATHER, 7),
                                OWSaddleRecipe.Need.of(Items.IRON_INGOT, 12),
                                OWSaddleRecipe.Need.of(OWItems.PLANT_FIBER, 36))),

                new OWSaddleRecipe("whale", "entity.ow.whale", OWItems.WHALE_SADDLE,
                        WhaleEntity.TAMING_EXPERIENCE, WhaleEntity.ENTITY_COLOR,
                        List.of(OWSaddleRecipe.Need.of(OWItems.VERY_THICK_LEATHER, 5),
                                OWSaddleRecipe.Need.of(Items.IRON_INGOT, 22),
                                OWSaddleRecipe.Need.of(OWItems.PLANT_FIBER, 42),
                                OWSaddleRecipe.Need.of(OWItems.KERATIN, 10))),

                new OWSaddleRecipe("colossal_squid", "entity.ow.colossal_squid", OWItems.COLOSSAL_SQUID_SADDLE,
                        ColossalSquidEntity.TAMING_EXPERIENCE, ColossalSquidEntity.ENTITY_COLOR,
                        List.of(OWSaddleRecipe.Need.of(OWItems.VERY_THICK_LEATHER, 5),
                                OWSaddleRecipe.Need.of(Items.IRON_INGOT, 20),
                                OWSaddleRecipe.Need.of(OWItems.PLANT_FIBER, 52),
                                OWSaddleRecipe.Need.of(OWItems.CHITIN, 16))),

                new OWSaddleRecipe("spider_crab", "entity.ow.spider_crab", OWItems.SPIDER_CRAB_SADDLE,
                        SpiderCrabEntity.TAMING_EXPERIENCE, SpiderCrabEntity.ENTITY_COLOR,
                        List.of(OWSaddleRecipe.Need.of(Items.LEATHER, 14),
                                OWSaddleRecipe.Need.of(Items.IRON_INGOT, 7),
                                OWSaddleRecipe.Need.of(OWItems.PLANT_FIBER, 20),
                                OWSaddleRecipe.Need.of(OWItems.CHITIN, 8))),

                new OWSaddleRecipe("centipede", "entity.ow.centipede", OWItems.CENTIPEDE_SADDLE,
                        CentipedeEntity.TAMING_EXPERIENCE, CentipedeEntity.ENTITY_COLOR,
                        List.of(OWSaddleRecipe.Need.of(Items.LEATHER, 16),
                                OWSaddleRecipe.Need.of(Items.IRON_INGOT, 8),
                                OWSaddleRecipe.Need.of(OWItems.PLANT_FIBER, 22),
                                OWSaddleRecipe.Need.of(OWItems.CHITIN, 12))),

                new OWSaddleRecipe("emperor_scorpion", "entity.ow.emperor_scorpion", OWItems.EMPEROR_SCORPION_SADDLE,
                        EmperorScorpionEntity.TAMING_EXPERIENCE, EmperorScorpionEntity.ENTITY_COLOR,
                        List.of(OWSaddleRecipe.Need.of(Items.LEATHER, 14),
                                OWSaddleRecipe.Need.of(Items.IRON_INGOT, 8),
                                OWSaddleRecipe.Need.of(OWItems.PLANT_FIBER, 18),
                                OWSaddleRecipe.Need.of(OWItems.CHITIN, 10))),

                new OWSaddleRecipe("buffalo", "entity.ow.buffalo", OWItems.BUFFALO_SADDLE,
                        BuffaloEntity.TAMING_EXPERIENCE, BuffaloEntity.ENTITY_COLOR,
                        List.of(OWSaddleRecipe.Need.of(OWItems.THICK_LEATHER, 8),
                                OWSaddleRecipe.Need.of(Items.IRON_INGOT, 14),
                                OWSaddleRecipe.Need.of(OWItems.PLANT_FIBER, 27),
                                OWSaddleRecipe.Need.of(Items.SHIELD, 1))),

                new OWSaddleRecipe("moose", "entity.ow.moose", OWItems.MOOSE_SADDLE,
                        MooseEntity.TAMING_EXPERIENCE, MooseEntity.ENTITY_COLOR,
                        List.of(OWSaddleRecipe.Need.of(OWItems.THICK_LEATHER, 6),
                                OWSaddleRecipe.Need.of(Items.IRON_INGOT, 10),
                                OWSaddleRecipe.Need.of(OWItems.PLANT_FIBER, 24),
                                OWSaddleRecipe.Need.of(OWItems.MOOSE_ANTLER, 2)))
        );
    }
}
