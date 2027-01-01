package net.tiew.operationWild.entity;

import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.tiew.operationWild.OperationWild;
import net.tiew.operationWild.entity.animals.aquatic.*;
import net.tiew.operationWild.entity.animals.terrestrial.*;
import net.tiew.operationWild.entity.bosses.BasiliskEntity;
import net.tiew.operationWild.entity.bosses.PlantEmpressEntity;
import net.tiew.operationWild.entity.bosses.plantempress.EmpressRootSpike;
import net.tiew.operationWild.entity.bosses.plantempress.EmpressSeedProjectile;
import net.tiew.operationWild.entity.bosses.plantempress.EmpressThornBush;
import net.tiew.operationWild.entity.bosses.plantempress.EmpressVineSnare;
import net.tiew.operationWild.entity.misc.*;
import net.minecraft.core.registries.BuiltInRegistries;
import net.neoforged.neoforge.registries.DeferredHolder;

public class OWEntityRegistry {
    public static final DeferredRegister<EntityType<?>> ENTITY_TYPES = DeferredRegister.create(BuiltInRegistries.ENTITY_TYPE, OperationWild.MOD_ID);
    public static void register(IEventBus eventBus) { ENTITY_TYPES.register(eventBus);}



    public static final DeferredHolder<EntityType<?>, EntityType<KodiakEntity>> KODIAK = ENTITY_TYPES.register("kodiak", () -> EntityType.Builder.<KodiakEntity>of((type, world) -> new KodiakEntity(type, world, 1.0f, KodiakEntity.MAX_SOMNOLENCE, KodiakEntity.SOMNOLENCE_LOSS_INTERVAL), MobCategory.CREATURE).sized(1.9f, 1.9f).build("kodiak"));
    public static final DeferredHolder<EntityType<?>, EntityType<KangarooEntity>> KANGAROO = ENTITY_TYPES.register("kangaroo", () -> EntityType.Builder.<KangarooEntity>of((type, world) -> new KangarooEntity(type, world, 0.925f, KangarooEntity.MAX_SOMNOLENCE, KangarooEntity.SOMNOLENCE_LOSS_INTERVAL), MobCategory.CREATURE).sized(1.6f, 1.5f).build("kangaroo"));
    public static final DeferredHolder<EntityType<?>, EntityType<TigerEntity>> TIGER = ENTITY_TYPES.register("tiger", () -> EntityType.Builder.<TigerEntity>of((type, world) -> new TigerEntity(type, world, 1.0f, TigerEntity.MAX_SOMNOLENCE, TigerEntity.SOMNOLENCE_LOSS_INTERVAL), MobCategory.CREATURE).sized(1.3f, 1.4f).build("tiger"));
    public static final DeferredHolder<EntityType<?>, EntityType<BoaEntity>> BOA = ENTITY_TYPES.register("boa", () -> EntityType.Builder.<BoaEntity>of((type, world) -> new BoaEntity(type, world, 1.0f, BoaEntity.MAX_SOMNOLENCE, BoaEntity.SOMNOLENCE_LOSS_INTERVAL), MobCategory.CREATURE).sized(1.0f, 1.0f).build("boa"));
    public static final DeferredHolder<EntityType<?>, EntityType<CrocodileEntity>> CROCODILE = ENTITY_TYPES.register("crocodile", () -> EntityType.Builder.<CrocodileEntity>of((type, world) -> new CrocodileEntity(type, world, 1.0f, CrocodileEntity.MAX_SOMNOLENCE, CrocodileEntity.SOMNOLENCE_LOSS_INTERVAL), MobCategory.CREATURE).sized(1.9f, 1.1f).build("crocodile"));
    public static final DeferredHolder<EntityType<?>, EntityType<OrcaEntity>> ORCA = ENTITY_TYPES.register("orca", () -> EntityType.Builder.<OrcaEntity>of((type, world) -> new OrcaEntity(type, world, 1.1f, OrcaEntity.MAX_SOMNOLENCE, OrcaEntity.SOMNOLENCE_LOSS_INTERVAL), MobCategory.CREATURE).sized(2.2f, 2.0f).build("orca"));
    public static final DeferredHolder<EntityType<?>, EntityType<ElephantEntity>> ELEPHANT = ENTITY_TYPES.register("elephant", () -> EntityType.Builder.<ElephantEntity>of((type, world) -> new ElephantEntity(type, world, 1.05f, ElephantEntity.MAX_SOMNOLENCE, ElephantEntity.SOMNOLENCE_LOSS_INTERVAL), MobCategory.CREATURE).sized(2.6f, 3.2f).build("elephant"));
    public static final DeferredHolder<EntityType<?>, EntityType<RedPandaEntity>> RED_PANDA = ENTITY_TYPES.register("red_panda", () -> EntityType.Builder.<RedPandaEntity>of((type, world) -> new RedPandaEntity(type, world, 0.95f, RedPandaEntity.MAX_SOMNOLENCE, RedPandaEntity.SOMNOLENCE_LOSS_INTERVAL), MobCategory.CREATURE).sized(0.8f, 0.7f).build("red_panda"));
    public static final DeferredHolder<EntityType<?>, EntityType<ChameleonEntity>> CHAMELEON = ENTITY_TYPES.register("chameleon", () -> EntityType.Builder.<ChameleonEntity>of((type, world) -> new ChameleonEntity(type, world, 0.9f, ChameleonEntity.MAX_SOMNOLENCE, ChameleonEntity.SOMNOLENCE_LOSS_INTERVAL), MobCategory.CREATURE).sized(0.55f, 0.55f).build("chameleon"));
    public static final DeferredHolder<EntityType<?>, EntityType<TarantulaEntity>> TARANTULA = ENTITY_TYPES.register("tarantula", () -> EntityType.Builder.<TarantulaEntity>of((type, world) -> new TarantulaEntity(type, world, 0.9f, TarantulaEntity.MAX_SOMNOLENCE, TarantulaEntity.SOMNOLENCE_LOSS_INTERVAL), MobCategory.CREATURE).sized(0.6f, 0.4f).build("tarantula"));
    public static final DeferredHolder<EntityType<?>, EntityType<GorillaEntity>> GORILLA = ENTITY_TYPES.register("gorilla", () -> EntityType.Builder.<GorillaEntity>of((type, world) -> new GorillaEntity(type, world, 1.0f, GorillaEntity.MAX_SOMNOLENCE, GorillaEntity.SOMNOLENCE_LOSS_INTERVAL), MobCategory.CREATURE).sized(1.5f, 1.9f).build("gorilla"));
    public static final DeferredHolder<EntityType<?>, EntityType<HippopotamusEntity>> HIPPOPOTAMUS = ENTITY_TYPES.register("hippopotamus", () -> EntityType.Builder.<HippopotamusEntity>of((type, world) -> new HippopotamusEntity(type, world, 1.035f, HippopotamusEntity.MAX_SOMNOLENCE, HippopotamusEntity.SOMNOLENCE_LOSS_INTERVAL), MobCategory.CREATURE).sized(1.8f, 1.7f).build("hippopotamus"));
    public static final DeferredHolder<EntityType<?>, EntityType<LionEntity>> LION = ENTITY_TYPES.register("lion", () -> EntityType.Builder.<LionEntity>of((type, world) -> new LionEntity(type, world, 1.03f, LionEntity.MAX_SOMNOLENCE, LionEntity.SOMNOLENCE_LOSS_INTERVAL), MobCategory.CREATURE).sized(1.3f, 1.5f).build("lion"));
    public static final DeferredHolder<EntityType<?>, EntityType<PeacockEntity>> PEACOCK = ENTITY_TYPES.register("peacock", () -> EntityType.Builder.<PeacockEntity>of((type, world) -> new PeacockEntity(type, world, 1.0f, PeacockEntity.MAX_SOMNOLENCE, PeacockEntity.SOMNOLENCE_LOSS_INTERVAL), MobCategory.CREATURE).sized(0.6f, 1.2f).build("peacock"));
    public static final DeferredHolder<EntityType<?>, EntityType<net.tiew.operationWild.entity.animals.terrestrial.GiraffeEntity>> GIRAFFE = ENTITY_TYPES.register("giraffe", () -> EntityType.Builder.<net.tiew.operationWild.entity.animals.terrestrial.GiraffeEntity>of((type, world) -> new net.tiew.operationWild.entity.animals.terrestrial.GiraffeEntity(type, world, 1.0f, net.tiew.operationWild.entity.animals.terrestrial.GiraffeEntity.MAX_SOMNOLENCE, net.tiew.operationWild.entity.animals.terrestrial.GiraffeEntity.SOMNOLENCE_LOSS_INTERVAL), MobCategory.CREATURE).sized(1.6f, 3.4f).clientTrackingRange(12).build("giraffe"));
    public static final DeferredHolder<EntityType<?>, EntityType<net.tiew.operationWild.entity.animals.terrestrial.KomodoDragonEntity>> KOMODO_DRAGON = ENTITY_TYPES.register("komodo_dragon", () -> EntityType.Builder.<net.tiew.operationWild.entity.animals.terrestrial.KomodoDragonEntity>of((type, world) -> new net.tiew.operationWild.entity.animals.terrestrial.KomodoDragonEntity(type, world, 1.0f, net.tiew.operationWild.entity.animals.terrestrial.KomodoDragonEntity.MAX_SOMNOLENCE, net.tiew.operationWild.entity.animals.terrestrial.KomodoDragonEntity.SOMNOLENCE_LOSS_INTERVAL), MobCategory.CREATURE).sized(1.5f, 1.0f).build("komodo_dragon"));
    public static final DeferredHolder<EntityType<?>, EntityType<net.tiew.operationWild.entity.animals.terrestrial.CassowaryEntity>> CASSOWARY = ENTITY_TYPES.register("cassowary", () -> EntityType.Builder.<net.tiew.operationWild.entity.animals.terrestrial.CassowaryEntity>of((type, world) -> new net.tiew.operationWild.entity.animals.terrestrial.CassowaryEntity(type, world, 0.9f, net.tiew.operationWild.entity.animals.terrestrial.CassowaryEntity.MAX_SOMNOLENCE, net.tiew.operationWild.entity.animals.terrestrial.CassowaryEntity.SOMNOLENCE_LOSS_INTERVAL), MobCategory.CREATURE).sized(1.0f, 2.0f).build("cassowary"));
    public static final DeferredHolder<EntityType<?>, EntityType<net.tiew.operationWild.entity.animals.terrestrial.PrayingMantisEntity>> PRAYING_MANTIS = ENTITY_TYPES.register("praying_mantis", () -> EntityType.Builder.<net.tiew.operationWild.entity.animals.terrestrial.PrayingMantisEntity>of((type, world) -> new net.tiew.operationWild.entity.animals.terrestrial.PrayingMantisEntity(type, world, 0.9f, net.tiew.operationWild.entity.animals.terrestrial.PrayingMantisEntity.MAX_SOMNOLENCE, net.tiew.operationWild.entity.animals.terrestrial.PrayingMantisEntity.SOMNOLENCE_LOSS_INTERVAL), MobCategory.CREATURE).sized(1.4f, 1.6f).build("praying_mantis"));
    public static final DeferredHolder<EntityType<?>, EntityType<net.tiew.operationWild.entity.animals.terrestrial.CentipedeEntity>> CENTIPEDE = ENTITY_TYPES.register("centipede", () -> EntityType.Builder.<net.tiew.operationWild.entity.animals.terrestrial.CentipedeEntity>of((type, world) -> new net.tiew.operationWild.entity.animals.terrestrial.CentipedeEntity(type, world, 1.0f, net.tiew.operationWild.entity.animals.terrestrial.CentipedeEntity.MAX_SOMNOLENCE, net.tiew.operationWild.entity.animals.terrestrial.CentipedeEntity.SOMNOLENCE_LOSS_INTERVAL), OWMobCategories.CAVE_CREATURE).sized(1.4f, 0.9f).clientTrackingRange(10).build("centipede"));
    public static final DeferredHolder<EntityType<?>, EntityType<net.tiew.operationWild.entity.animals.terrestrial.EmperorScorpionEntity>> EMPEROR_SCORPION = ENTITY_TYPES.register("emperor_scorpion", () -> EntityType.Builder.<net.tiew.operationWild.entity.animals.terrestrial.EmperorScorpionEntity>of((type, world) -> new net.tiew.operationWild.entity.animals.terrestrial.EmperorScorpionEntity(type, world, 1.0f, net.tiew.operationWild.entity.animals.terrestrial.EmperorScorpionEntity.MAX_SOMNOLENCE, net.tiew.operationWild.entity.animals.terrestrial.EmperorScorpionEntity.SOMNOLENCE_LOSS_INTERVAL), OWMobCategories.SCORPION).sized(1.6f, 1.1f).clientTrackingRange(10).build("emperor_scorpion"));
    public static final DeferredHolder<EntityType<?>, EntityType<net.tiew.operationWild.entity.animals.terrestrial.MooseEntity>> MOOSE = ENTITY_TYPES.register("moose", () -> EntityType.Builder.<net.tiew.operationWild.entity.animals.terrestrial.MooseEntity>of((type, world) -> new net.tiew.operationWild.entity.animals.terrestrial.MooseEntity(type, world, 1.0f, net.tiew.operationWild.entity.animals.terrestrial.MooseEntity.MAX_SOMNOLENCE, net.tiew.operationWild.entity.animals.terrestrial.MooseEntity.SOMNOLENCE_LOSS_INTERVAL), MobCategory.CREATURE).sized(1.6f, 2.3f).clientTrackingRange(10).build("moose"));
    public static final DeferredHolder<EntityType<?>, EntityType<net.tiew.operationWild.entity.animals.terrestrial.BuffaloEntity>> BUFFALO = ENTITY_TYPES.register("buffalo", () -> EntityType.Builder.<net.tiew.operationWild.entity.animals.terrestrial.BuffaloEntity>of((type, world) -> new net.tiew.operationWild.entity.animals.terrestrial.BuffaloEntity(type, world, 1.0f, net.tiew.operationWild.entity.animals.terrestrial.BuffaloEntity.MAX_SOMNOLENCE, net.tiew.operationWild.entity.animals.terrestrial.BuffaloEntity.SOMNOLENCE_LOSS_INTERVAL), MobCategory.CREATURE).sized(1.7f, 2.0f).clientTrackingRange(10).build("buffalo"));
    public static final DeferredHolder<EntityType<?>, EntityType<net.tiew.operationWild.entity.animals.terrestrial.RhinocerosEntity>> RHINOCEROS = ENTITY_TYPES.register("rhinoceros", () -> EntityType.Builder.<net.tiew.operationWild.entity.animals.terrestrial.RhinocerosEntity>of((type, world) -> new net.tiew.operationWild.entity.animals.terrestrial.RhinocerosEntity(type, world, 1.035f, net.tiew.operationWild.entity.animals.terrestrial.RhinocerosEntity.MAX_SOMNOLENCE, net.tiew.operationWild.entity.animals.terrestrial.RhinocerosEntity.SOMNOLENCE_LOSS_INTERVAL), MobCategory.CREATURE).sized(1.9f, 2.0f).build("rhinoceros"));
    public static final DeferredHolder<EntityType<?>, EntityType<net.tiew.operationWild.entity.animals.aquatic.WalrusEntity>> WALRUS = ENTITY_TYPES.register("walrus", () -> EntityType.Builder.<net.tiew.operationWild.entity.animals.aquatic.WalrusEntity>of((type, world) -> new net.tiew.operationWild.entity.animals.aquatic.WalrusEntity(type, world, 0.95f, net.tiew.operationWild.entity.animals.aquatic.WalrusEntity.MAX_SOMNOLENCE, net.tiew.operationWild.entity.animals.aquatic.WalrusEntity.SOMNOLENCE_LOSS_INTERVAL), MobCategory.CREATURE).sized(1.8f, 1.8f).build("walrus"));
    public static final DeferredHolder<EntityType<?>, EntityType<net.tiew.operationWild.entity.animals.flying.VultureEntity>> VULTURE = ENTITY_TYPES.register("vulture", () -> EntityType.Builder.<net.tiew.operationWild.entity.animals.flying.VultureEntity>of((type, world) -> new net.tiew.operationWild.entity.animals.flying.VultureEntity(type, world, 1.0f, net.tiew.operationWild.entity.animals.flying.VultureEntity.MAX_SOMNOLENCE, net.tiew.operationWild.entity.animals.flying.VultureEntity.SOMNOLENCE_LOSS_INTERVAL), MobCategory.CREATURE).sized(0.7f, 0.9f).clientTrackingRange(10).updateInterval(1).build("vulture"));
    public static final DeferredHolder<EntityType<?>, EntityType<net.tiew.operationWild.entity.animals.flying.ToucanEntity>> TOUCAN = ENTITY_TYPES.register("toucan", () -> EntityType.Builder.<net.tiew.operationWild.entity.animals.flying.ToucanEntity>of((type, world) -> new net.tiew.operationWild.entity.animals.flying.ToucanEntity(type, world, 1.0f, net.tiew.operationWild.entity.animals.flying.ToucanEntity.MAX_SOMNOLENCE, net.tiew.operationWild.entity.animals.flying.ToucanEntity.SOMNOLENCE_LOSS_INTERVAL), MobCategory.CREATURE).sized(0.6f, 0.95f).clientTrackingRange(10).updateInterval(1).build("toucan"));
    public static final DeferredHolder<EntityType<?>, EntityType<net.tiew.operationWild.entity.animals.flying.OwlEntity>> OWL = ENTITY_TYPES.register("owl", () -> EntityType.Builder.<net.tiew.operationWild.entity.animals.flying.OwlEntity>of((type, world) -> new net.tiew.operationWild.entity.animals.flying.OwlEntity(type, world, 0.9f, net.tiew.operationWild.entity.animals.flying.OwlEntity.MAX_SOMNOLENCE, net.tiew.operationWild.entity.animals.flying.OwlEntity.SOMNOLENCE_LOSS_INTERVAL), MobCategory.CREATURE).sized(0.75f, 1.3f).clientTrackingRange(10).updateInterval(1).build("owl"));
    public static final DeferredHolder<EntityType<?>, EntityType<net.tiew.operationWild.entity.misc.WalrusIceSpikeEntity>> WALRUS_ICE_SPIKE = ENTITY_TYPES.register("walrus_ice_spike", () -> EntityType.Builder.<net.tiew.operationWild.entity.misc.WalrusIceSpikeEntity>of(net.tiew.operationWild.entity.misc.WalrusIceSpikeEntity::new, MobCategory.MISC).sized(1.45f, 3.0f).fireImmune().clientTrackingRange(10).build("walrus_ice_spike"));
    public static final DeferredHolder<EntityType<?>, EntityType<net.tiew.operationWild.entity.animals.flying.CondorEntity>> CONDOR = ENTITY_TYPES.register("condor", () -> EntityType.Builder.<net.tiew.operationWild.entity.animals.flying.CondorEntity>of((type, world) -> new net.tiew.operationWild.entity.animals.flying.CondorEntity(type, world, 1.0f, net.tiew.operationWild.entity.animals.flying.CondorEntity.MAX_SOMNOLENCE, net.tiew.operationWild.entity.animals.flying.CondorEntity.SOMNOLENCE_LOSS_INTERVAL), MobCategory.CREATURE).sized(1.5f, 2.1f).clientTrackingRange(12).build("condor"));
    public static final DeferredHolder<EntityType<?>, EntityType<ColossalSquidEntity>> COLOSSAL_SQUID = ENTITY_TYPES.register("colossal_squid", () -> EntityType.Builder.<ColossalSquidEntity>of((type, world) -> new ColossalSquidEntity(type, world, 1.1f, ColossalSquidEntity.MAX_SOMNOLENCE, ColossalSquidEntity.SOMNOLENCE_LOSS_INTERVAL), MobCategory.WATER_CREATURE).sized(2.6f, 1.4f).build("colossal_squid"));
    public static final DeferredHolder<EntityType<?>, EntityType<net.tiew.operationWild.entity.animals.aquatic.WhaleEntity>> WHALE = ENTITY_TYPES.register("whale", () -> EntityType.Builder.<net.tiew.operationWild.entity.animals.aquatic.WhaleEntity>of((type, world) -> new net.tiew.operationWild.entity.animals.aquatic.WhaleEntity(type, world, 1.3f, net.tiew.operationWild.entity.animals.aquatic.WhaleEntity.MAX_SOMNOLENCE, net.tiew.operationWild.entity.animals.aquatic.WhaleEntity.SOMNOLENCE_LOSS_INTERVAL), MobCategory.WATER_CREATURE).sized(2.6f, 2.4f).clientTrackingRange(16).build("whale"));
    public static final DeferredHolder<EntityType<?>, EntityType<net.tiew.operationWild.entity.animals.aquatic.MantaEntity>> MANTA = ENTITY_TYPES.register("manta", () -> EntityType.Builder.<net.tiew.operationWild.entity.animals.aquatic.MantaEntity>of((type, world) -> new net.tiew.operationWild.entity.animals.aquatic.MantaEntity(type, world, 1.0f, net.tiew.operationWild.entity.animals.aquatic.MantaEntity.MAX_SOMNOLENCE, net.tiew.operationWild.entity.animals.aquatic.MantaEntity.SOMNOLENCE_LOSS_INTERVAL), MobCategory.WATER_CREATURE).sized(2.0f, 0.8f).clientTrackingRange(12).updateInterval(1).build("manta"));
    public static final DeferredHolder<EntityType<?>, EntityType<net.tiew.operationWild.entity.animals.aquatic.OarfishEntity>> OARFISH = ENTITY_TYPES.register("oarfish", () -> EntityType.Builder.<net.tiew.operationWild.entity.animals.aquatic.OarfishEntity>of((type, world) -> new net.tiew.operationWild.entity.animals.aquatic.OarfishEntity(type, world, 1.0f, net.tiew.operationWild.entity.animals.aquatic.OarfishEntity.MAX_SOMNOLENCE, net.tiew.operationWild.entity.animals.aquatic.OarfishEntity.SOMNOLENCE_LOSS_INTERVAL), MobCategory.WATER_CREATURE).sized(1.2f, 1.3f).clientTrackingRange(12).updateInterval(1).build("oarfish"));
    public static final DeferredHolder<EntityType<?>, EntityType<net.tiew.operationWild.entity.animals.aquatic.JellyfishEntity>> JELLYFISH = ENTITY_TYPES.register("jellyfish", () -> EntityType.Builder.<net.tiew.operationWild.entity.animals.aquatic.JellyfishEntity>of((type, world) -> new net.tiew.operationWild.entity.animals.aquatic.JellyfishEntity(type, world, 1.0f, net.tiew.operationWild.entity.animals.aquatic.JellyfishEntity.MAX_SOMNOLENCE, net.tiew.operationWild.entity.animals.aquatic.JellyfishEntity.SOMNOLENCE_LOSS_INTERVAL), MobCategory.WATER_CREATURE).sized(1.0f, 1.9f).clientTrackingRange(10).updateInterval(1).build("jellyfish"));
    public static final DeferredHolder<EntityType<?>, EntityType<net.tiew.operationWild.entity.animals.aquatic.HammerheadSharkEntity>> HAMMERHEAD_SHARK = ENTITY_TYPES.register("hammerhead_shark", () -> EntityType.Builder.<net.tiew.operationWild.entity.animals.aquatic.HammerheadSharkEntity>of((type, world) -> new net.tiew.operationWild.entity.animals.aquatic.HammerheadSharkEntity(type, world, 1.0f, net.tiew.operationWild.entity.animals.aquatic.HammerheadSharkEntity.MAX_SOMNOLENCE, net.tiew.operationWild.entity.animals.aquatic.HammerheadSharkEntity.SOMNOLENCE_LOSS_INTERVAL), MobCategory.WATER_CREATURE).sized(1.9f, 1.3f).clientTrackingRange(12).updateInterval(1).build("hammerhead_shark"));
    public static final DeferredHolder<EntityType<?>, EntityType<net.tiew.operationWild.entity.animals.aquatic.GoblinSharkEntity>> GOBLIN_SHARK = ENTITY_TYPES.register("goblin_shark", () -> EntityType.Builder.<net.tiew.operationWild.entity.animals.aquatic.GoblinSharkEntity>of((type, world) -> new net.tiew.operationWild.entity.animals.aquatic.GoblinSharkEntity(type, world, 1.0f, net.tiew.operationWild.entity.animals.aquatic.GoblinSharkEntity.MAX_SOMNOLENCE, net.tiew.operationWild.entity.animals.aquatic.GoblinSharkEntity.SOMNOLENCE_LOSS_INTERVAL), OWMobCategories.ABYSS_CREATURE).sized(1.7f, 1.2f).clientTrackingRange(12).updateInterval(1).build("goblin_shark"));
    public static final DeferredHolder<EntityType<?>, EntityType<net.tiew.operationWild.entity.animals.aquatic.AnglerfishEntity>> ANGLERFISH = ENTITY_TYPES.register("anglerfish", () -> EntityType.Builder.<net.tiew.operationWild.entity.animals.aquatic.AnglerfishEntity>of((type, world) -> new net.tiew.operationWild.entity.animals.aquatic.AnglerfishEntity(type, world, 1.0f, net.tiew.operationWild.entity.animals.aquatic.AnglerfishEntity.MAX_SOMNOLENCE, net.tiew.operationWild.entity.animals.aquatic.AnglerfishEntity.SOMNOLENCE_LOSS_INTERVAL), OWMobCategories.ABYSS_CREATURE).sized(0.9f, 0.9f).clientTrackingRange(12).updateInterval(1).build("anglerfish"));
    public static final DeferredHolder<EntityType<?>, EntityType<net.tiew.operationWild.entity.animals.aquatic.BathynomeEntity>> BATHYNOME = ENTITY_TYPES.register("bathynome", () -> EntityType.Builder.<net.tiew.operationWild.entity.animals.aquatic.BathynomeEntity>of((type, world) -> new net.tiew.operationWild.entity.animals.aquatic.BathynomeEntity(type, world, 1.0f, net.tiew.operationWild.entity.animals.aquatic.BathynomeEntity.MAX_SOMNOLENCE, net.tiew.operationWild.entity.animals.aquatic.BathynomeEntity.SOMNOLENCE_LOSS_INTERVAL), OWMobCategories.ABYSS_CREATURE).sized(0.9f, 0.4f).clientTrackingRange(10).updateInterval(1).build("bathynome"));
    public static final DeferredHolder<EntityType<?>, EntityType<net.tiew.operationWild.entity.animals.aquatic.SpiderCrabEntity>> SPIDER_CRAB = ENTITY_TYPES.register("spider_crab", () -> EntityType.Builder.<net.tiew.operationWild.entity.animals.aquatic.SpiderCrabEntity>of((type, world) -> new net.tiew.operationWild.entity.animals.aquatic.SpiderCrabEntity(type, world, 1.0f, net.tiew.operationWild.entity.animals.aquatic.SpiderCrabEntity.MAX_SOMNOLENCE, net.tiew.operationWild.entity.animals.aquatic.SpiderCrabEntity.SOMNOLENCE_LOSS_INTERVAL), OWMobCategories.ABYSS_CREATURE).sized(1.9f, 1.7f).clientTrackingRange(10).build("spider_crab"));
    public static final DeferredHolder<EntityType<?>, EntityType<net.tiew.operationWild.entity.misc.MantaVortexEntity>> MANTA_VORTEX = ENTITY_TYPES.register("manta_vortex", () -> EntityType.Builder.<net.tiew.operationWild.entity.misc.MantaVortexEntity>of(net.tiew.operationWild.entity.misc.MantaVortexEntity::new, MobCategory.MISC).sized(2.0f, 2.0f).fireImmune().clientTrackingRange(12).updateInterval(1).build("manta_vortex"));

    public static final DeferredHolder<EntityType<?>, EntityType<CrocodileTailPart>> CROCODILE_TAIL_PART =
            ENTITY_TYPES.register("crocodile_tail_part", () -> EntityType.Builder
                    .<CrocodileTailPart>of(CrocodileTailPart::new, MobCategory.MISC)
                    .noSave()
                    .noSummon()
                    .clientTrackingRange(10)
                    .sized(0.7f, 0.55f)
                    .build("crocodile_tail_part"));

    public static final DeferredHolder<EntityType<?>, EntityType<BoaTailPart>> BOA_TAIL_PART =
            ENTITY_TYPES.register("boa_tail_part", () -> EntityType.Builder
                    .<BoaTailPart>of(BoaTailPart::new, MobCategory.MISC)
                    .noSave()
                    .noSummon()
                    .clientTrackingRange(10)
                    .updateInterval(1)
                    .sized(0.6f, 0.5f)
                    .build("boa_tail_part"));

    public static final DeferredHolder<EntityType<?>, EntityType<net.tiew.operationWild.entity.misc.SeaWraithEntity>> SEAWRAITH = ENTITY_TYPES.register("seawraith", () -> EntityType.Builder.<net.tiew.operationWild.entity.misc.SeaWraithEntity>of((type, world) -> new net.tiew.operationWild.entity.misc.SeaWraithEntity(type, world, 1.0f, 0, 0), MobCategory.WATER_CREATURE).sized(3.0f, 3.7f).clientTrackingRange(12).build("seawraith"));
    public static final DeferredHolder<EntityType<?>, EntityType<net.tiew.operationWild.entity.misc.SeaCrawlerEntity>> SEACRAWLER = ENTITY_TYPES.register("seacrawler", () -> EntityType.Builder.<net.tiew.operationWild.entity.misc.SeaCrawlerEntity>of((type, world) -> new net.tiew.operationWild.entity.misc.SeaCrawlerEntity(type, world, 1.0f, 0, 0), MobCategory.WATER_CREATURE).sized(4.6f, 5.0f).clientTrackingRange(14).build("seacrawler"));
    public static final DeferredHolder<EntityType<?>, EntityType<net.tiew.operationWild.entity.misc.SeaTitanEntity>> SEATITAN = ENTITY_TYPES.register("seatitan", () -> EntityType.Builder.<net.tiew.operationWild.entity.misc.SeaTitanEntity>of((type, world) -> new net.tiew.operationWild.entity.misc.SeaTitanEntity(type, world, 1.0f, 0, 0), MobCategory.WATER_CREATURE).sized(2.6f, 4.4f).clientTrackingRange(12).build("seatitan"));
    public static final DeferredHolder<EntityType<?>, EntityType<SeaBugEntity>> SEABUG = ENTITY_TYPES.register("seabug", () -> EntityType.Builder.<SeaBugEntity>of((type, world) -> new SeaBugEntity(type, world, 1.1f, 0, 0), MobCategory.WATER_CREATURE).sized(2.0f, 2.1f).build("SeaBug"));

    public static final DeferredHolder<EntityType<?>, EntityType<SeaBugShard0Entity>> SEABUG_SHARD_0 = ENTITY_TYPES.register("seabug_shard_0", () -> EntityType.Builder.<SeaBugShard0Entity>of((type, world) -> new SeaBugShard0Entity(type, world, 1.1f, 0, 0), MobCategory.WATER_CREATURE).sized(1.8f, 1.6f).build("seabug_shard_0"));
    public static final DeferredHolder<EntityType<?>, EntityType<SeaBugShard1Entity>> SEABUG_SHARD_1 = ENTITY_TYPES.register("seabug_shard_1", () -> EntityType.Builder.<SeaBugShard1Entity>of((type, world) -> new SeaBugShard1Entity(type, world, 1.1f, 0, 0), MobCategory.WATER_CREATURE).sized(1.8f, 1.1f).build("seabug_shard_1"));
    public static final DeferredHolder<EntityType<?>, EntityType<SeaBugShard2Entity>> SEABUG_SHARD_2 = ENTITY_TYPES.register("seabug_shard_2", () -> EntityType.Builder.<SeaBugShard2Entity>of((type, world) -> new SeaBugShard2Entity(type, world, 1.1f, 0, 0), MobCategory.WATER_CREATURE).sized(1.3f, 1.1f).build("seabug_shard_2"));


    public static final DeferredHolder<EntityType<?>, EntityType<PlantEmpressEntity>> PLANT_EMPRESS = ENTITY_TYPES.register("plant_empress", () -> EntityType.Builder.<PlantEmpressEntity>of(PlantEmpressEntity::new, MobCategory.MONSTER).sized(3.2f, 4.0f).fireImmune().clientTrackingRange(10).updateInterval(1).build("plant_empress"));
    public static final DeferredHolder<EntityType<?>, EntityType<net.tiew.operationWild.entity.bosses.MorvethEntity>> MORVETH = ENTITY_TYPES.register("morveth", () -> EntityType.Builder.<net.tiew.operationWild.entity.bosses.MorvethEntity>of(net.tiew.operationWild.entity.bosses.MorvethEntity::new, MobCategory.MONSTER).sized(4.0f, 3.5f).fireImmune().clientTrackingRange(10).updateInterval(1).build("morveth"));
    public static final DeferredHolder<EntityType<?>, EntityType<net.tiew.operationWild.entity.bosses.MayaGuardianEntity>> MAYA_GUARDIAN = ENTITY_TYPES.register("maya_guardian", () -> EntityType.Builder.<net.tiew.operationWild.entity.bosses.MayaGuardianEntity>of(net.tiew.operationWild.entity.bosses.MayaGuardianEntity::new, MobCategory.MONSTER).sized(5.0f, 8.5f).fireImmune().clientTrackingRange(10).updateInterval(1).build("maya_guardian"));
    public static final DeferredHolder<EntityType<?>, EntityType<BasiliskEntity>> BASILISK = ENTITY_TYPES.register("basilisk", () -> EntityType.Builder.<BasiliskEntity>of(BasiliskEntity::new, MobCategory.MONSTER).sized(1.8f, 2.4f).fireImmune().clientTrackingRange(10).updateInterval(1).build("basilisk"));
    public static final DeferredHolder<EntityType<?>, EntityType<CollectorEntity>> COLLECTOR = ENTITY_TYPES.register("collector", () -> EntityType.Builder.<CollectorEntity>of(CollectorEntity::new, MobCategory.MISC).sized(0.6f, 1.95f).clientTrackingRange(10).build("collector"));
    public static final DeferredHolder<EntityType<?>, EntityType<TempleTigerEntity>> TEMPLE_TIGER = ENTITY_TYPES.register("temple_tiger", () -> EntityType.Builder.<TempleTigerEntity>of(TempleTigerEntity::new, MobCategory.MISC).sized(1.3f, 1.4f).clientTrackingRange(10).build("temple_tiger"));
    public static final DeferredHolder<EntityType<?>, EntityType<EmpressSeedProjectile>> EMPRESS_SEED = ENTITY_TYPES.register("empress_seed", () -> EntityType.Builder.<EmpressSeedProjectile>of(EmpressSeedProjectile::new, MobCategory.MISC).sized(0.5f, 0.5f).clientTrackingRange(8).updateInterval(1).build("empress_seed"));
    public static final DeferredHolder<EntityType<?>, EntityType<EmpressThornBush>> EMPRESS_THORN_BUSH = ENTITY_TYPES.register("empress_thorn_bush", () -> EntityType.Builder.<EmpressThornBush>of(EmpressThornBush::new, MobCategory.MISC).sized(1.1f, 1.1f).clientTrackingRange(8).build("empress_thorn_bush"));
    public static final DeferredHolder<EntityType<?>, EntityType<EmpressRootSpike>> EMPRESS_ROOT_SPIKE = ENTITY_TYPES.register("empress_root_spike", () -> EntityType.Builder.<EmpressRootSpike>of(EmpressRootSpike::new, MobCategory.MISC).sized(0.9f, 0.5f).clientTrackingRange(8).build("empress_root_spike"));
    public static final DeferredHolder<EntityType<?>, EntityType<EmpressVineSnare>> EMPRESS_VINE_SNARE = ENTITY_TYPES.register("empress_vine_snare", () -> EntityType.Builder.<EmpressVineSnare>of(EmpressVineSnare::new, MobCategory.MISC).sized(0.5f, 0.5f).clientTrackingRange(8).build("empress_vine_snare"));

    public static final DeferredHolder<EntityType<?>, EntityType<PrimitiveSpearProjectileEntity>> PRIMITIVE_SPEAR_PROJECTILE = ENTITY_TYPES.register("primitive_spear", () -> EntityType.Builder.<PrimitiveSpearProjectileEntity>of(PrimitiveSpearProjectileEntity::new, MobCategory.MISC).sized(0.5f, 0.5f).build("primitive_spear_projectile"));
    public static final DeferredHolder<EntityType<?>, EntityType<TempleBoulderEntity>> TEMPLE_BOULDER = ENTITY_TYPES.register("temple_boulder", () -> EntityType.Builder.<TempleBoulderEntity>of(TempleBoulderEntity::new, MobCategory.MISC).sized(1.0f, 1.0f).fireImmune().clientTrackingRange(8).updateInterval(1).build("temple_boulder"));
    public static final DeferredHolder<EntityType<?>, EntityType<TempleRubbleEntity>> TEMPLE_RUBBLE = ENTITY_TYPES.register("temple_rubble", () -> EntityType.Builder.<TempleRubbleEntity>of(TempleRubbleEntity::new, MobCategory.MISC).sized(1.0f, 1.0f).fireImmune().noSave().noSummon().clientTrackingRange(6).updateInterval(200).build("temple_rubble"));
    public static final DeferredHolder<EntityType<?>, EntityType<net.tiew.operationWild.entity.misc.CassowarySpearProjectileEntity>> CASSOWARY_SPEAR_PROJECTILE = ENTITY_TYPES.register("cassowary_spear", () -> EntityType.Builder.<net.tiew.operationWild.entity.misc.CassowarySpearProjectileEntity>of(net.tiew.operationWild.entity.misc.CassowarySpearProjectileEntity::new, MobCategory.MISC).sized(0.5f, 0.5f).clientTrackingRange(6).updateInterval(20).build("cassowary_spear"));
    public static final DeferredHolder<EntityType<?>, EntityType<net.tiew.operationWild.entity.misc.PrimitiveJavelinEntity>> PRIMITIVE_JAVELIN = ENTITY_TYPES.register("primitive_javelin", () -> EntityType.Builder.<net.tiew.operationWild.entity.misc.PrimitiveJavelinEntity>of(net.tiew.operationWild.entity.misc.PrimitiveJavelinEntity::new, MobCategory.MISC).sized(0.4f, 0.4f).clientTrackingRange(6).updateInterval(20).build("primitive_javelin"));
    public static final DeferredHolder<EntityType<?>, EntityType<net.tiew.operationWild.entity.misc.PrimitiveLassoEntity>> PRIMITIVE_LASSO = ENTITY_TYPES.register("primitive_lasso", () -> EntityType.Builder.<net.tiew.operationWild.entity.misc.PrimitiveLassoEntity>of(net.tiew.operationWild.entity.misc.PrimitiveLassoEntity::new, MobCategory.MISC).sized(0.6f, 0.3f).noSave().noSummon().clientTrackingRange(6).updateInterval(1).build("primitive_lasso"));
    public static final DeferredHolder<EntityType<?>, EntityType<net.tiew.operationWild.entity.misc.GrapplingHookEntity>> GRAPPLING_HOOK = ENTITY_TYPES.register("grappling_hook", () -> EntityType.Builder.<net.tiew.operationWild.entity.misc.GrapplingHookEntity>of(net.tiew.operationWild.entity.misc.GrapplingHookEntity::new, MobCategory.MISC).sized(0.3f, 0.3f).noSave().noSummon().clientTrackingRange(6).updateInterval(1).build("grappling_hook"));
    public static final DeferredHolder<EntityType<?>, EntityType<TranquilizerArrow>> TRANQUILIZER_ARROW = ENTITY_TYPES.register("tranquilizer_arrow", () -> EntityType.Builder.<TranquilizerArrow>of(TranquilizerArrow::new, MobCategory.MISC).sized(0.5f, 0.5f).build("tranquilizer_arrow"));
    public static final DeferredHolder<EntityType<?>, EntityType<WoodenStinger>> WOODEN_STINGER = ENTITY_TYPES.register("wooden_stinger", () -> EntityType.Builder.<WoodenStinger>of(WoodenStinger::new, MobCategory.MISC).sized(0.25f, 0.25f).build("wooden_stinger"));
    public static final DeferredHolder<EntityType<?>, EntityType<TranquilizerDart>> TRANQUILIZER_DART = ENTITY_TYPES.register("tranquilizer_dart", () -> EntityType.Builder.<TranquilizerDart>of(TranquilizerDart::new, MobCategory.MISC).sized(0.25f, 0.25f).clientTrackingRange(8).updateInterval(20).build("tranquilizer_dart"));
    public static final DeferredHolder<EntityType<?>, EntityType<net.tiew.operationWild.entity.misc.SeaTitanRivet>> SEATITAN_RIVET = ENTITY_TYPES.register("seatitan_rivet", () -> EntityType.Builder.<net.tiew.operationWild.entity.misc.SeaTitanRivet>of(net.tiew.operationWild.entity.misc.SeaTitanRivet::new, MobCategory.MISC).sized(0.25f, 0.25f).clientTrackingRange(6).updateInterval(20).build("seatitan_rivet"));
    public static final DeferredHolder<EntityType<?>, EntityType<TranquilizerWoodenStinger>> TRANQUILIZER_WOODEN_STINGER = ENTITY_TYPES.register("tranquilizer_wooden_stinger", () -> EntityType.Builder.<TranquilizerWoodenStinger>of(TranquilizerWoodenStinger::new, MobCategory.MISC).sized(0.25f, 0.25f).build("tranquilizer_wooden_stinger"));
    public static final DeferredHolder<EntityType<?>, EntityType<VenomousArrow>> VENOMOUS_ARROW = ENTITY_TYPES.register("venomous_arrow", () -> EntityType.Builder.<VenomousArrow>of(VenomousArrow::new, MobCategory.MISC).sized(0.5f, 0.5f).build("venomous_arrow"));
    public static final DeferredHolder<EntityType<?>, EntityType<net.tiew.operationWild.entity.misc.PrimitiveBoomerangEntity>> PRIMITIVE_BOOMERANG = ENTITY_TYPES.register("primitive_boomerang", () -> EntityType.Builder.<net.tiew.operationWild.entity.misc.PrimitiveBoomerangEntity>of(net.tiew.operationWild.entity.misc.PrimitiveBoomerangEntity::new, MobCategory.MISC).sized(0.6f, 0.3f).clientTrackingRange(6).updateInterval(1).build("primitive_boomerang"));
    public static final DeferredHolder<EntityType<?>, EntityType<SlingshotProjectile>> SLINGSHOT_PROJECTILE = ENTITY_TYPES.register("slingshot_projectile", () -> EntityType.Builder.<SlingshotProjectile>of(SlingshotProjectile::new, MobCategory.MISC).sized(0.5f, 0.5f).build("slingshot_projectile"));
    public static final DeferredHolder<EntityType<?>, EntityType<net.tiew.operationWild.entity.misc.FallingRockEntity>> FALLING_ROCK = ENTITY_TYPES.register("falling_rock", () -> EntityType.Builder.<net.tiew.operationWild.entity.misc.FallingRockEntity>of(net.tiew.operationWild.entity.misc.FallingRockEntity::new, MobCategory.MISC).sized(1.0f, 1.0f).fireImmune().noSave().noSummon().clientTrackingRange(8).updateInterval(10).build("falling_rock"));
    public static final DeferredHolder<EntityType<?>, EntityType<ThrownRockEntity>> THROWN_ROCK = ENTITY_TYPES.register("thrown_rock", () -> EntityType.Builder.<ThrownRockEntity>of(ThrownRockEntity::new, MobCategory.MISC).sized(1.0f, 1.0f).clientTrackingRange(10).updateInterval(1).build("thrown_rock"));



    public static final DeferredHolder<EntityType<?>, EntityType<SoulGhostEntity>> SOUL_GHOST = ENTITY_TYPES.register("soul_ghost", () -> EntityType.Builder.<SoulGhostEntity>of(SoulGhostEntity::new, MobCategory.MISC).sized(1.0f, 1.0f).clientTrackingRange(12).build("soul_ghost"));

    public static final DeferredHolder<EntityType<?>, EntityType<HealSnackEntity>> HEAL_SNACK =
            ENTITY_TYPES.register("heal_snack", () -> EntityType.Builder
                    .<HealSnackEntity>of(HealSnackEntity::new, MobCategory.MISC)
                    .noSave()
                    .noSummon()
                    .clientTrackingRange(8)
                    .updateInterval(1)
                    .sized(0.4f, 0.4f)
                    .build("heal_snack"));

    public static final DeferredHolder<EntityType<?>, EntityType<PeacockFeatherEntity>> PEACOCK_FEATHER =
            ENTITY_TYPES.register("peacock_feather", () -> EntityType.Builder
                    .<PeacockFeatherEntity>of(PeacockFeatherEntity::new, MobCategory.MISC)
                    .noSave()
                    .noSummon()
                    .clientTrackingRange(8)
                    .updateInterval(1)
                    .sized(0.6f, 0.6f)
                    .build("peacock_feather"));

    public static final DeferredHolder<EntityType<?>, EntityType<net.tiew.operationWild.entity.misc.OarfishWaveEntity>> OARFISH_WAVE =
            ENTITY_TYPES.register("oarfish_wave", () -> EntityType.Builder
                    .<net.tiew.operationWild.entity.misc.OarfishWaveEntity>of(net.tiew.operationWild.entity.misc.OarfishWaveEntity::new, MobCategory.MISC)
                    .noSave()
                    .noSummon()
                    .sized(1.0f, 1.0f)
                    .clientTrackingRange(10)
                    .updateInterval(1)
                    .build("oarfish_wave"));
    public static final DeferredHolder<EntityType<?>, EntityType<net.tiew.operationWild.entity.misc.TarantulaHairEntity>> TARANTULA_HAIR =
            ENTITY_TYPES.register("tarantula_hair", () -> EntityType.Builder
                    .<net.tiew.operationWild.entity.misc.TarantulaHairEntity>of(net.tiew.operationWild.entity.misc.TarantulaHairEntity::new, MobCategory.MISC)
                    .noSave()
                    .noSummon()
                    .clientTrackingRange(6)
                    .updateInterval(2)
                    .sized(0.2f, 0.2f)
                    .build("tarantula_hair"));

    public static final DeferredHolder<EntityType<?>, EntityType<net.tiew.operationWild.entity.misc.KomodoAcidBallEntity>> KOMODO_ACID_BALL =
            ENTITY_TYPES.register("komodo_acid_ball", () -> EntityType.Builder
                    .<net.tiew.operationWild.entity.misc.KomodoAcidBallEntity>of(net.tiew.operationWild.entity.misc.KomodoAcidBallEntity::new, MobCategory.MISC)
                    .noSave()
                    .noSummon()
                    .clientTrackingRange(8)
                    .updateInterval(1)
                    .sized(0.4f, 0.4f)
                    .build("komodo_acid_ball"));

    public static final DeferredHolder<EntityType<?>, EntityType<net.tiew.operationWild.entity.animals.terrestrial.SlothEntity>> SLOTH = ENTITY_TYPES.register("sloth", () -> EntityType.Builder.<net.tiew.operationWild.entity.animals.terrestrial.SlothEntity>of((type, world) -> new net.tiew.operationWild.entity.animals.terrestrial.SlothEntity(type, world, 1.0f, net.tiew.operationWild.entity.animals.terrestrial.SlothEntity.MAX_SOMNOLENCE, net.tiew.operationWild.entity.animals.terrestrial.SlothEntity.SOMNOLENCE_LOSS_INTERVAL), MobCategory.CREATURE).sized(0.9f, 0.9f).build("sloth"));
    public static final DeferredHolder<EntityType<?>, EntityType<net.tiew.operationWild.entity.animals.terrestrial.OrangutanEntity>> ORANGUTAN = ENTITY_TYPES.register("orangutan", () -> EntityType.Builder.<net.tiew.operationWild.entity.animals.terrestrial.OrangutanEntity>of((type, world) -> new net.tiew.operationWild.entity.animals.terrestrial.OrangutanEntity(type, world, 1.0f, net.tiew.operationWild.entity.animals.terrestrial.OrangutanEntity.MAX_SOMNOLENCE, net.tiew.operationWild.entity.animals.terrestrial.OrangutanEntity.SOMNOLENCE_LOSS_INTERVAL), MobCategory.CREATURE).sized(1.5f, 1.6f).build("orangutan"));

    public static final DeferredHolder<EntityType<?>, EntityType<net.tiew.operationWild.entity.animals.terrestrial.MoleEntity>> MOLE = ENTITY_TYPES.register("mole", () -> EntityType.Builder.<net.tiew.operationWild.entity.animals.terrestrial.MoleEntity>of((type, world) -> new net.tiew.operationWild.entity.animals.terrestrial.MoleEntity(type, world, 1.0f, net.tiew.operationWild.entity.animals.terrestrial.MoleEntity.MAX_SOMNOLENCE, net.tiew.operationWild.entity.animals.terrestrial.MoleEntity.SOMNOLENCE_LOSS_INTERVAL), MobCategory.CREATURE).sized(0.6f, 0.45f).build("mole"));
    public static final DeferredHolder<EntityType<?>, EntityType<net.tiew.operationWild.entity.animals.terrestrial.FennecEntity>> FENNEC = ENTITY_TYPES.register("fennec", () -> EntityType.Builder.<net.tiew.operationWild.entity.animals.terrestrial.FennecEntity>of((type, world) -> new net.tiew.operationWild.entity.animals.terrestrial.FennecEntity(type, world, 0.9f, net.tiew.operationWild.entity.animals.terrestrial.FennecEntity.MAX_SOMNOLENCE, net.tiew.operationWild.entity.animals.terrestrial.FennecEntity.SOMNOLENCE_LOSS_INTERVAL), MobCategory.CREATURE).sized(0.7f, 0.85f).build("fennec"));
    public static final DeferredHolder<EntityType<?>, EntityType<net.tiew.operationWild.entity.animals.terrestrial.PorcupineEntity>> PORCUPINE = ENTITY_TYPES.register("porcupine", () -> EntityType.Builder.<net.tiew.operationWild.entity.animals.terrestrial.PorcupineEntity>of((type, world) -> new net.tiew.operationWild.entity.animals.terrestrial.PorcupineEntity(type, world, 1.0f, net.tiew.operationWild.entity.animals.terrestrial.PorcupineEntity.MAX_SOMNOLENCE, net.tiew.operationWild.entity.animals.terrestrial.PorcupineEntity.SOMNOLENCE_LOSS_INTERVAL), MobCategory.CREATURE).sized(0.75f, 0.75f).build("porcupine"));

    public static final DeferredHolder<EntityType<?>, EntityType<net.tiew.operationWild.entity.misc.MoleHillEntity>> MOLE_HILL =
            ENTITY_TYPES.register("mole_hill", () -> EntityType.Builder
                    .<net.tiew.operationWild.entity.misc.MoleHillEntity>of(net.tiew.operationWild.entity.misc.MoleHillEntity::new, MobCategory.MISC)
                    .noSave()
                    .noSummon()
                    .clientTrackingRange(6)
                    .updateInterval(20)
                    .sized(0.8f, 0.25f)
                    .build("mole_hill"));

    public static final DeferredHolder<EntityType<?>, EntityType<net.tiew.operationWild.entity.misc.SubmarineDecoyEntity>> SUBMARINE_DECOY =
            ENTITY_TYPES.register("submarine_decoy", () -> EntityType.Builder
                    .<net.tiew.operationWild.entity.misc.SubmarineDecoyEntity>of(net.tiew.operationWild.entity.misc.SubmarineDecoyEntity::new, MobCategory.MISC)
                    .noSave()
                    .clientTrackingRange(8)
                    .updateInterval(20)
                    .sized(0.5f, 0.5f)
                    .build("submarine_decoy"));

    public static final DeferredHolder<EntityType<?>, EntityType<net.tiew.operationWild.entity.misc.EscapeBubbleEntity>> ESCAPE_BUBBLE =
            ENTITY_TYPES.register("escape_bubble", () -> EntityType.Builder
                    .<net.tiew.operationWild.entity.misc.EscapeBubbleEntity>of(net.tiew.operationWild.entity.misc.EscapeBubbleEntity::new, MobCategory.MISC)
                    .passengerAttachments(0.15f)
                    .noSave()
                    .clientTrackingRange(8)
                    .updateInterval(1)
                    .sized(1.1f, 2.1f)
                    .build("escape_bubble"));

    public static final DeferredHolder<EntityType<?>, EntityType<net.tiew.operationWild.entity.misc.SlothMossBallEntity>> SLOTH_MOSS_BALL =
            ENTITY_TYPES.register("sloth_moss_ball", () -> EntityType.Builder
                    .<net.tiew.operationWild.entity.misc.SlothMossBallEntity>of(net.tiew.operationWild.entity.misc.SlothMossBallEntity::new, MobCategory.MISC)
                    .noSave()
                    .noSummon()
                    .clientTrackingRange(8)
                    .updateInterval(1)
                    .sized(0.4f, 0.4f)
                    .build("sloth_moss_ball"));

    public static final DeferredHolder<EntityType<?>, EntityType<net.tiew.operationWild.entity.misc.SlothRewindDialEntity>> SLOTH_REWIND_DIAL =
            ENTITY_TYPES.register("sloth_rewind_dial", () -> EntityType.Builder
                    .<net.tiew.operationWild.entity.misc.SlothRewindDialEntity>of(net.tiew.operationWild.entity.misc.SlothRewindDialEntity::new, MobCategory.MISC)
                    .noSave()
                    .noSummon()
                    .clientTrackingRange(8)
                    .updateInterval(1)
                    .sized(0.5f, 0.5f)
                    .build("sloth_rewind_dial"));

    public static final DeferredHolder<EntityType<?>, EntityType<net.tiew.operationWild.entity.misc.KomodoAcidPoolEntity>> KOMODO_ACID_POOL =
            ENTITY_TYPES.register("komodo_acid_pool", () -> EntityType.Builder
                    .<net.tiew.operationWild.entity.misc.KomodoAcidPoolEntity>of(net.tiew.operationWild.entity.misc.KomodoAcidPoolEntity::new, MobCategory.MISC)
                    .noSave()
                    .noSummon()
                    .clientTrackingRange(8)
                    .sized(0.5f, 0.25f)
                    .build("komodo_acid_pool"));

    public static final DeferredHolder<EntityType<?>, EntityType<FeastPileEntity>> FEAST_PILE =
            ENTITY_TYPES.register("feast_pile", () -> EntityType.Builder
                    .<FeastPileEntity>of(FeastPileEntity::new, MobCategory.MISC)
                    .noSummon()
                    .clientTrackingRange(10)
                    .updateInterval(4)
                    .sized(1.4f, 0.5f)
                    .build("feast_pile"));
}
