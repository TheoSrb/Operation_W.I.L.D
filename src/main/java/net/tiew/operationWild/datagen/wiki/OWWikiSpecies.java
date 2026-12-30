package net.tiew.operationWild.datagen.wiki;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EntityType;
import net.tiew.operationWild.entity.OWEntity;
import net.tiew.operationWild.entity.OWEntityRegistry;
import net.tiew.operationWild.entity.animals.aquatic.CrocodileEntity;
import net.tiew.operationWild.entity.animals.aquatic.HippopotamusEntity;
import net.tiew.operationWild.entity.animals.aquatic.OrcaEntity;
import net.tiew.operationWild.entity.animals.terrestrial.BoaEntity;
import net.tiew.operationWild.entity.animals.terrestrial.ElephantEntity;
import net.tiew.operationWild.entity.animals.terrestrial.LionEntity;
import net.tiew.operationWild.entity.animals.terrestrial.PeacockEntity;
import net.tiew.operationWild.entity.animals.aquatic.ColossalSquidEntity;
import net.tiew.operationWild.entity.animals.terrestrial.GorillaEntity;
import net.tiew.operationWild.entity.animals.terrestrial.KangarooEntity;
import net.tiew.operationWild.entity.animals.terrestrial.KodiakEntity;
import net.tiew.operationWild.entity.animals.terrestrial.RedPandaEntity;
import net.tiew.operationWild.entity.animals.terrestrial.TigerEntity;
import net.tiew.operationWild.entity.attacks.OWAttacksConstants;

import java.util.List;

public record OWWikiSpecies(EntityType<?> type, Class<? extends OWEntity> implementation) {

    private static final String VARIANTS_PACKAGE = "net.tiew.operationWild.entity.variants.";

    public static List<OWWikiSpecies> all() {
        return List.of(
                of(OWEntityRegistry.TIGER.get(), TigerEntity.class),
                of(OWEntityRegistry.KODIAK.get(), KodiakEntity.class),
                of(OWEntityRegistry.CROCODILE.get(), CrocodileEntity.class),
                of(OWEntityRegistry.BOA.get(), BoaEntity.class),
                of(OWEntityRegistry.ORCA.get(), OrcaEntity.class),
                of(OWEntityRegistry.ELEPHANT.get(), ElephantEntity.class),
                of(OWEntityRegistry.KANGAROO.get(), KangarooEntity.class),
                of(OWEntityRegistry.RED_PANDA.get(), RedPandaEntity.class),
                of(OWEntityRegistry.CHAMELEON.get(), net.tiew.operationWild.entity.animals.terrestrial.ChameleonEntity.class),
                of(OWEntityRegistry.TARANTULA.get(), net.tiew.operationWild.entity.animals.terrestrial.TarantulaEntity.class),
                of(OWEntityRegistry.GORILLA.get(), GorillaEntity.class),
                of(OWEntityRegistry.HIPPOPOTAMUS.get(), HippopotamusEntity.class),
                of(OWEntityRegistry.LION.get(), LionEntity.class),
                of(OWEntityRegistry.PEACOCK.get(), PeacockEntity.class),
                of(OWEntityRegistry.GIRAFFE.get(), net.tiew.operationWild.entity.animals.terrestrial.GiraffeEntity.class),
                of(OWEntityRegistry.KOMODO_DRAGON.get(), net.tiew.operationWild.entity.animals.terrestrial.KomodoDragonEntity.class),
                of(OWEntityRegistry.CASSOWARY.get(), net.tiew.operationWild.entity.animals.terrestrial.CassowaryEntity.class),
                of(OWEntityRegistry.PRAYING_MANTIS.get(), net.tiew.operationWild.entity.animals.terrestrial.PrayingMantisEntity.class),
                of(OWEntityRegistry.CENTIPEDE.get(), net.tiew.operationWild.entity.animals.terrestrial.CentipedeEntity.class),
                of(OWEntityRegistry.EMPEROR_SCORPION.get(), net.tiew.operationWild.entity.animals.terrestrial.EmperorScorpionEntity.class),
                of(OWEntityRegistry.RHINOCEROS.get(), net.tiew.operationWild.entity.animals.terrestrial.RhinocerosEntity.class),
                of(OWEntityRegistry.MOOSE.get(), net.tiew.operationWild.entity.animals.terrestrial.MooseEntity.class),
                of(OWEntityRegistry.BUFFALO.get(), net.tiew.operationWild.entity.animals.terrestrial.BuffaloEntity.class),
                of(OWEntityRegistry.WALRUS.get(), net.tiew.operationWild.entity.animals.aquatic.WalrusEntity.class),
                of(OWEntityRegistry.VULTURE.get(), net.tiew.operationWild.entity.animals.flying.VultureEntity.class),
                of(OWEntityRegistry.TOUCAN.get(), net.tiew.operationWild.entity.animals.flying.ToucanEntity.class),
                of(OWEntityRegistry.OWL.get(), net.tiew.operationWild.entity.animals.flying.OwlEntity.class),
                of(OWEntityRegistry.CONDOR.get(), net.tiew.operationWild.entity.animals.flying.CondorEntity.class),
                of(OWEntityRegistry.COLOSSAL_SQUID.get(), ColossalSquidEntity.class),
                of(OWEntityRegistry.WHALE.get(), net.tiew.operationWild.entity.animals.aquatic.WhaleEntity.class),
                of(OWEntityRegistry.MANTA.get(), net.tiew.operationWild.entity.animals.aquatic.MantaEntity.class),
                of(OWEntityRegistry.OARFISH.get(), net.tiew.operationWild.entity.animals.aquatic.OarfishEntity.class),
                of(OWEntityRegistry.JELLYFISH.get(), net.tiew.operationWild.entity.animals.aquatic.JellyfishEntity.class),
                of(OWEntityRegistry.SLOTH.get(), net.tiew.operationWild.entity.animals.terrestrial.SlothEntity.class),
                of(OWEntityRegistry.ORANGUTAN.get(), net.tiew.operationWild.entity.animals.terrestrial.OrangutanEntity.class),
                of(OWEntityRegistry.MOLE.get(), net.tiew.operationWild.entity.animals.terrestrial.MoleEntity.class),
                of(OWEntityRegistry.FENNEC.get(), net.tiew.operationWild.entity.animals.terrestrial.FennecEntity.class),
                of(OWEntityRegistry.PORCUPINE.get(), net.tiew.operationWild.entity.animals.terrestrial.PorcupineEntity.class),
                of(OWEntityRegistry.HAMMERHEAD_SHARK.get(), net.tiew.operationWild.entity.animals.aquatic.HammerheadSharkEntity.class),
                of(OWEntityRegistry.GOBLIN_SHARK.get(), net.tiew.operationWild.entity.animals.aquatic.GoblinSharkEntity.class),
                of(OWEntityRegistry.ANGLERFISH.get(), net.tiew.operationWild.entity.animals.aquatic.AnglerfishEntity.class),
                of(OWEntityRegistry.SPIDER_CRAB.get(), net.tiew.operationWild.entity.animals.aquatic.SpiderCrabEntity.class),
                of(OWEntityRegistry.BATHYNOME.get(), net.tiew.operationWild.entity.animals.aquatic.BathynomeEntity.class));
    }

    private static OWWikiSpecies of(EntityType<?> type, Class<? extends OWEntity> implementation) {
        return new OWWikiSpecies(type, implementation);
    }

    public ResourceLocation key() {
        return BuiltInRegistries.ENTITY_TYPE.getKey(type);
    }

    public String id() {
        return key().getPath();
    }

    public String stem() {
        String name = implementation.getSimpleName();
        return name.endsWith("Entity") ? name.substring(0, name.length() - "Entity".length()) : name;
    }

    public Class<?> variantEnum() {
        return OWWikiReflect.classOrNull(VARIANTS_PACKAGE + stem() + "Variant");
    }

    public Class<?> cosmeticEnum() {
        return OWWikiReflect.nestedOrNull(variantEnum(), "Cosmetics");
    }

    public Class<?> attackConstants() {
        return OWWikiReflect.nestedOrNull(OWAttacksConstants.class, stem());
    }
}
