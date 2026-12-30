package net.tiew.operationWild.manuscript;

import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.EntityType;
import net.tiew.operationWild.entity.OWEntity;
import net.tiew.operationWild.entity.OWEntityRegistry;
import net.tiew.operationWild.entity.animals.aquatic.ColossalSquidEntity;
import net.tiew.operationWild.entity.animals.aquatic.CrocodileEntity;
import net.tiew.operationWild.entity.animals.aquatic.HammerheadSharkEntity;
import net.tiew.operationWild.entity.animals.aquatic.HippopotamusEntity;
import net.tiew.operationWild.entity.animals.aquatic.JellyfishEntity;
import net.tiew.operationWild.entity.animals.aquatic.GoblinSharkEntity;
import net.tiew.operationWild.entity.animals.aquatic.AnglerfishEntity;
import net.tiew.operationWild.entity.animals.aquatic.BathynomeEntity;
import net.tiew.operationWild.entity.animals.aquatic.MantaEntity;
import net.tiew.operationWild.entity.animals.aquatic.OarfishEntity;
import net.tiew.operationWild.entity.animals.aquatic.OrcaEntity;
import net.tiew.operationWild.entity.animals.aquatic.WalrusEntity;
import net.tiew.operationWild.entity.animals.aquatic.SpiderCrabEntity;
import net.tiew.operationWild.entity.animals.aquatic.WhaleEntity;
import net.tiew.operationWild.entity.animals.flying.CondorEntity;
import net.tiew.operationWild.entity.animals.flying.OwlEntity;
import net.tiew.operationWild.entity.animals.flying.ToucanEntity;
import net.tiew.operationWild.entity.animals.flying.VultureEntity;
import net.tiew.operationWild.entity.animals.terrestrial.BoaEntity;
import net.tiew.operationWild.entity.animals.terrestrial.CassowaryEntity;
import net.tiew.operationWild.entity.animals.terrestrial.PorcupineEntity;
import net.tiew.operationWild.entity.animals.terrestrial.PrayingMantisEntity;
import net.tiew.operationWild.entity.animals.terrestrial.CentipedeEntity;
import net.tiew.operationWild.entity.animals.terrestrial.EmperorScorpionEntity;
import net.tiew.operationWild.entity.animals.terrestrial.MooseEntity;
import net.tiew.operationWild.entity.animals.terrestrial.BuffaloEntity;
import net.tiew.operationWild.entity.animals.terrestrial.ChameleonEntity;
import net.tiew.operationWild.entity.animals.terrestrial.ElephantEntity;
import net.tiew.operationWild.entity.animals.terrestrial.FennecEntity;
import net.tiew.operationWild.entity.animals.terrestrial.GiraffeEntity;
import net.tiew.operationWild.entity.animals.terrestrial.GorillaEntity;
import net.tiew.operationWild.entity.animals.terrestrial.KangarooEntity;
import net.tiew.operationWild.entity.animals.terrestrial.KodiakEntity;
import net.tiew.operationWild.entity.animals.terrestrial.KomodoDragonEntity;
import net.tiew.operationWild.entity.animals.terrestrial.LionEntity;
import net.tiew.operationWild.entity.animals.terrestrial.MoleEntity;
import net.tiew.operationWild.entity.animals.terrestrial.OrangutanEntity;
import net.tiew.operationWild.entity.animals.terrestrial.PeacockEntity;
import net.tiew.operationWild.entity.animals.terrestrial.RedPandaEntity;
import net.tiew.operationWild.entity.animals.terrestrial.RhinocerosEntity;
import net.tiew.operationWild.entity.animals.terrestrial.SlothEntity;
import net.tiew.operationWild.entity.animals.terrestrial.TarantulaEntity;
import net.tiew.operationWild.entity.animals.terrestrial.TigerEntity;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Supplier;

public record OWManuscriptSpecies(String id, Supplier<? extends EntityType<? extends OWEntity>> holder, Realm realm,
                                  int somnolence, int foodMin, int foodMax, boolean dimorphic, List<String> variants) {

    public enum Realm { LAND, WATER, SKY }

    private static final class Table {
        private static final List<OWManuscriptSpecies> ALL = build();
        private static final Map<EntityType<?>, OWManuscriptSpecies> BY_TYPE = new HashMap<>();
        private static final Map<String, OWManuscriptSpecies> BY_ID = new HashMap<>();

        static {
            for (OWManuscriptSpecies species : ALL) {
                BY_TYPE.put(species.type(), species);
                BY_ID.put(species.id(), species);
            }
        }
    }

    public static List<OWManuscriptSpecies> all() {
        return Table.ALL;
    }

    public static @Nullable OWManuscriptSpecies of(EntityType<?> type) {
        return Table.BY_TYPE.get(type);
    }

    public static @Nullable OWManuscriptSpecies byId(String id) {
        return Table.BY_ID.get(id);
    }

    public EntityType<? extends OWEntity> type() {
        return holder.get();
    }

    public Component displayName() {
        return type().getDescription();
    }

    public int form(int variant, boolean female) {
        return dimorphic && female ? variant + variants.size() / 2 : variant;
    }

    public int variantOf(int form) {
        return dimorphic ? form % (variants.size() / 2) : form;
    }

    public boolean isMale(int form) {
        return !dimorphic || form < variants.size() / 2;
    }

    private OWManuscriptSpecies withFemales() {
        List<String> forms = new ArrayList<>(variants);
        variants.forEach(variant -> forms.add("female_" + variant));
        return new OWManuscriptSpecies(id, holder, realm, somnolence, foodMin, foodMax, true, List.copyOf(forms));
    }

    public Component variantName(int variant) {
        return Component.translatable("ow.manuscript.variant." + variants.get(variant));
    }

    private static OWManuscriptSpecies of(String id, Supplier<? extends EntityType<? extends OWEntity>> holder, Realm realm,
                                          int somnolence, int foodMin, int foodMax, String... variants) {
        return new OWManuscriptSpecies(id, holder, realm, somnolence, foodMin, foodMax, false, List.of(variants));
    }

    private static List<OWManuscriptSpecies> build() {
        return List.of(
                of("tiger", OWEntityRegistry.TIGER, Realm.LAND, TigerEntity.MAX_SOMNOLENCE, TigerEntity.FOOD_WANTED_MIN, TigerEntity.FOOD_WANTED_MAX,
                        "default", "light_orange", "golden", "white"),
                of("lion", OWEntityRegistry.LION, Realm.LAND, LionEntity.MAX_SOMNOLENCE, LionEntity.FOOD_WANTED_MIN, LionEntity.FOOD_WANTED_MAX,
                        "default", "albino").withFemales(),
                of("kodiak", OWEntityRegistry.KODIAK, Realm.LAND, KodiakEntity.MAX_SOMNOLENCE, KodiakEntity.FOOD_WANTED_MIN, KodiakEntity.FOOD_WANTED_MAX,
                        "default", "black", "grey"),
                of("elephant", OWEntityRegistry.ELEPHANT, Realm.LAND, ElephantEntity.MAX_SOMNOLENCE, ElephantEntity.FOOD_WANTED_MIN, ElephantEntity.FOOD_WANTED_MAX,
                        "default", "grey", "pink"),
                of("rhinoceros", OWEntityRegistry.RHINOCEROS, Realm.LAND, RhinocerosEntity.MAX_SOMNOLENCE, RhinocerosEntity.FOOD_WANTED_MIN, RhinocerosEntity.FOOD_WANTED_MAX,
                        "default", "light", "red"),
                of("buffalo", OWEntityRegistry.BUFFALO, Realm.LAND, BuffaloEntity.MAX_SOMNOLENCE, BuffaloEntity.FOOD_WANTED_MIN, BuffaloEntity.FOOD_WANTED_MAX,
                        "default", "brown", "grey", "russet"),
                of("moose", OWEntityRegistry.MOOSE, Realm.LAND, MooseEntity.MAX_SOMNOLENCE, MooseEntity.FOOD_WANTED_MIN, MooseEntity.FOOD_WANTED_MAX,
                        "default", "black", "russet"),
                of("giraffe", OWEntityRegistry.GIRAFFE, Realm.LAND, GiraffeEntity.MAX_SOMNOLENCE, GiraffeEntity.FOOD_WANTED_MIN, GiraffeEntity.FOOD_WANTED_MAX,
                        "default", "reticulated", "golden"),
                of("gorilla", OWEntityRegistry.GORILLA, Realm.LAND, GorillaEntity.MAX_SOMNOLENCE, GorillaEntity.FOOD_WANTED_MIN, GorillaEntity.FOOD_WANTED_MAX,
                        "default", "dark", "silver", "albino"),
                of("orangutan", OWEntityRegistry.ORANGUTAN, Realm.LAND, OrangutanEntity.MAX_SOMNOLENCE, OrangutanEntity.FOOD_WANTED_MIN, OrangutanEntity.FOOD_WANTED_MAX,
                        "default", "sumatra", "dark"),
                of("kangaroo", OWEntityRegistry.KANGAROO, Realm.LAND, KangarooEntity.MAX_SOMNOLENCE, KangarooEntity.FOOD_WANTED_MIN, KangarooEntity.FOOD_WANTED_MAX,
                        "default", "orange", "brown"),
                of("boa", OWEntityRegistry.BOA, Realm.LAND, BoaEntity.MAX_SOMNOLENCE, BoaEntity.FOOD_WANTED_MIN, BoaEntity.FOOD_WANTED_MAX,
                        "default", "yellow", "brown", "dark"),
                of("komodo_dragon", OWEntityRegistry.KOMODO_DRAGON, Realm.LAND, KomodoDragonEntity.MAX_SOMNOLENCE, KomodoDragonEntity.FOOD_WANTED_MIN, KomodoDragonEntity.FOOD_WANTED_MAX,
                        "default", "green", "red"),
                of("cassowary", OWEntityRegistry.CASSOWARY, Realm.LAND, CassowaryEntity.MAX_SOMNOLENCE, CassowaryEntity.FOOD_WANTED_MIN, CassowaryEntity.FOOD_WANTED_MAX,
                        "default", "black", "brown"),
                of("praying_mantis", OWEntityRegistry.PRAYING_MANTIS, Realm.LAND, PrayingMantisEntity.MAX_SOMNOLENCE, PrayingMantisEntity.FOOD_WANTED_MIN, PrayingMantisEntity.FOOD_WANTED_MAX,
                        "default", "brown", "pink"),
                of("centipede", OWEntityRegistry.CENTIPEDE, Realm.LAND, CentipedeEntity.MAX_SOMNOLENCE, CentipedeEntity.FOOD_WANTED_MIN, CentipedeEntity.FOOD_WANTED_MAX,
                        "default", "red", "green", "orange"),
                of("emperor_scorpion", OWEntityRegistry.EMPEROR_SCORPION, Realm.LAND, EmperorScorpionEntity.MAX_SOMNOLENCE, EmperorScorpionEntity.FOOD_WANTED_MIN, EmperorScorpionEntity.FOOD_WANTED_MAX,
                        "default", "red", "blue", "brown"),
                of("peacock", OWEntityRegistry.PEACOCK, Realm.LAND, PeacockEntity.MAX_SOMNOLENCE, PeacockEntity.FOOD_WANTED_MIN, PeacockEntity.FOOD_WANTED_MAX,
                        "default", "green", "purple", "cameo", "albino"),
                of("red_panda", OWEntityRegistry.RED_PANDA, Realm.LAND, RedPandaEntity.MAX_SOMNOLENCE, RedPandaEntity.FOOD_WANTED_MIN, RedPandaEntity.FOOD_WANTED_MAX,
                        "default", "red", "brown"),
                of("sloth", OWEntityRegistry.SLOTH, Realm.LAND, SlothEntity.MAX_SOMNOLENCE, SlothEntity.FOOD_WANTED_MIN, SlothEntity.FOOD_WANTED_MAX,
                        "default", "grey"),
                of("fennec", OWEntityRegistry.FENNEC, Realm.LAND, FennecEntity.MAX_SOMNOLENCE, FennecEntity.FOOD_WANTED_MIN, FennecEntity.FOOD_WANTED_MAX,
                        "default", "red"),
                of("porcupine", OWEntityRegistry.PORCUPINE, Realm.LAND, PorcupineEntity.MAX_SOMNOLENCE, PorcupineEntity.FOOD_WANTED_MIN, PorcupineEntity.FOOD_WANTED_MAX,
                        "default", "brown", "grey"),
                of("mole", OWEntityRegistry.MOLE, Realm.LAND, MoleEntity.MAX_SOMNOLENCE, MoleEntity.FOOD_WANTED_MIN, MoleEntity.FOOD_WANTED_MAX,
                        "default", "brown", "faded", "dark"),
                of("chameleon", OWEntityRegistry.CHAMELEON, Realm.LAND, ChameleonEntity.MAX_SOMNOLENCE, ChameleonEntity.FOOD_WANTED_MIN, ChameleonEntity.FOOD_WANTED_MAX,
                        "default"),
                of("tarantula", OWEntityRegistry.TARANTULA, Realm.LAND, TarantulaEntity.MAX_SOMNOLENCE, TarantulaEntity.FOOD_WANTED_MIN, TarantulaEntity.FOOD_WANTED_MAX,
                        "default", "red_knee", "chilean_rose"),
                of("crocodile", OWEntityRegistry.CROCODILE, Realm.WATER, CrocodileEntity.MAX_SOMNOLENCE, CrocodileEntity.FOOD_WANTED_MIN, CrocodileEntity.FOOD_WANTED_MAX,
                        "default", "green", "dark"),
                of("hippopotamus", OWEntityRegistry.HIPPOPOTAMUS, Realm.WATER, HippopotamusEntity.MAX_SOMNOLENCE, HippopotamusEntity.FOOD_WANTED_MIN, HippopotamusEntity.FOOD_WANTED_MAX,
                        "default"),
                of("walrus", OWEntityRegistry.WALRUS, Realm.WATER, WalrusEntity.MAX_SOMNOLENCE, WalrusEntity.FOOD_WANTED_MIN, WalrusEntity.FOOD_WANTED_MAX,
                        "default", "dark"),
                of("orca", OWEntityRegistry.ORCA, Realm.WATER, OrcaEntity.MAX_SOMNOLENCE, OrcaEntity.FOOD_WANTED_MIN, OrcaEntity.FOOD_WANTED_MAX,
                        "default", "black", "aqua"),
                of("whale", OWEntityRegistry.WHALE, Realm.WATER, WhaleEntity.MAX_SOMNOLENCE, WhaleEntity.FOOD_WANTED_MIN, WhaleEntity.FOOD_WANTED_MAX,
                        "default", "grey", "blue"),
                of("hammerhead_shark", OWEntityRegistry.HAMMERHEAD_SHARK, Realm.WATER, HammerheadSharkEntity.MAX_SOMNOLENCE, HammerheadSharkEntity.FOOD_WANTED_MIN, HammerheadSharkEntity.FOOD_WANTED_MAX,
                        "default", "grey", "blue"),
                of("manta", OWEntityRegistry.MANTA, Realm.WATER, MantaEntity.MAX_SOMNOLENCE, MantaEntity.FOOD_WANTED_MIN, MantaEntity.FOOD_WANTED_MAX,
                        "default", "aqua", "dark"),
                of("oarfish", OWEntityRegistry.OARFISH, Realm.WATER, OarfishEntity.MAX_SOMNOLENCE, OarfishEntity.FOOD_WANTED_MIN, OarfishEntity.FOOD_WANTED_MAX,
                        "default", "pearl"),
                of("jellyfish", OWEntityRegistry.JELLYFISH, Realm.WATER, JellyfishEntity.MAX_SOMNOLENCE, JellyfishEntity.FOOD_WANTED_MIN, JellyfishEntity.FOOD_WANTED_MAX,
                        "default", "purple", "orange", "green", "pink", "yellow", "white"),
                of("goblin_shark", OWEntityRegistry.GOBLIN_SHARK, Realm.WATER, GoblinSharkEntity.MAX_SOMNOLENCE, GoblinSharkEntity.FOOD_WANTED_MIN, GoblinSharkEntity.FOOD_WANTED_MAX,
                        "default", "grey", "brown", "pink"),
                of("anglerfish", OWEntityRegistry.ANGLERFISH, Realm.WATER, AnglerfishEntity.MAX_SOMNOLENCE, AnglerfishEntity.FOOD_WANTED_MIN, AnglerfishEntity.FOOD_WANTED_MAX,
                        "default", "black", "pink", "red", "grey"),
                of("bathynome", OWEntityRegistry.BATHYNOME, Realm.WATER, BathynomeEntity.MAX_SOMNOLENCE, BathynomeEntity.FOOD_WANTED_MIN, BathynomeEntity.FOOD_WANTED_MAX,
                        "default", "black", "russet", "grey"),
                of("spider_crab", OWEntityRegistry.SPIDER_CRAB, Realm.WATER, SpiderCrabEntity.MAX_SOMNOLENCE, SpiderCrabEntity.FOOD_WANTED_MIN, SpiderCrabEntity.FOOD_WANTED_MAX,
                        "default", "red", "brown", "pink"),
                of("colossal_squid", OWEntityRegistry.COLOSSAL_SQUID, Realm.WATER, ColossalSquidEntity.MAX_SOMNOLENCE, ColossalSquidEntity.FOOD_WANTED_MIN, ColossalSquidEntity.FOOD_WANTED_MAX,
                        "default", "red", "brown", "purple"),
                of("vulture", OWEntityRegistry.VULTURE, Realm.SKY, VultureEntity.MAX_SOMNOLENCE, VultureEntity.FOOD_WANTED_MIN, VultureEntity.FOOD_WANTED_MAX,
                        "default", "griffon", "cinereous"),
                of("condor", OWEntityRegistry.CONDOR, Realm.SKY, CondorEntity.MAX_SOMNOLENCE, CondorEntity.FOOD_WANTED_MIN, CondorEntity.FOOD_WANTED_MAX,
                        "default", "grey"),
                of("owl", OWEntityRegistry.OWL, Realm.SKY, OwlEntity.MAX_SOMNOLENCE, OwlEntity.FOOD_WANTED_MIN, OwlEntity.FOOD_WANTED_MAX,
                        "default", "white", "grey", "brown", "sand"),
                of("toucan", OWEntityRegistry.TOUCAN, Realm.SKY, ToucanEntity.MAX_SOMNOLENCE, ToucanEntity.FOOD_WANTED_MIN, ToucanEntity.FOOD_WANTED_MAX,
                        "default", "keel_billed", "red_billed", "ariel"));
    }
}
