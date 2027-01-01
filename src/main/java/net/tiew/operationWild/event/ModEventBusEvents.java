package net.tiew.operationWild.event;

import net.minecraft.core.BlockPos;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.SpawnPlacementType;
import net.minecraft.world.entity.SpawnPlacementTypes;
import net.minecraft.world.entity.SpawnPlacements;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.levelgen.Heightmap;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.EntityAttributeCreationEvent;
import net.neoforged.neoforge.event.entity.RegisterSpawnPlacementsEvent;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.tiew.operationWild.OperationWild;
import net.tiew.operationWild.entity.OWEntityRegistry;
import net.tiew.operationWild.entity.OWSpawnConditions;
import net.tiew.operationWild.entity.animals.aquatic.*;
import net.tiew.operationWild.entity.animals.flying.CondorEntity;
import net.tiew.operationWild.entity.animals.flying.VultureEntity;
import net.tiew.operationWild.entity.animals.terrestrial.*;
import net.tiew.operationWild.entity.bosses.BasiliskEntity;
import net.tiew.operationWild.entity.bosses.PlantEmpressEntity;
import net.tiew.operationWild.entity.misc.*;
import net.tiew.operationWild.networking.OWNetworkHandler;
import net.tiew.operationWild.worldgen.OWBiomeModifiers;

@EventBusSubscriber(modid = OperationWild.MOD_ID, bus = EventBusSubscriber.Bus.MOD)
public class ModEventBusEvents {

    @SubscribeEvent
    public static void onRegisterPayloadHandlers(RegisterPayloadHandlersEvent event) {
        OWNetworkHandler.register(event);
    }

    @SubscribeEvent
    public static void addBlocksToBlockEntityTypes(net.neoforged.neoforge.event.BlockEntityTypeAddBlocksEvent event) {
        net.tiew.operationWild.block.OWWoodSetup.addSignBlocks(event);
    }

    @SubscribeEvent
    public static void registerAttributes(EntityAttributeCreationEvent event) {
        event.put(OWEntityRegistry.CROCODILE.get(), CrocodileEntity.createAttributes().build());
        event.put(OWEntityRegistry.ORCA.get(), OrcaEntity.createAttributes().build());
        event.put(OWEntityRegistry.KODIAK.get(), KodiakEntity.createAttributes().build());
        event.put(OWEntityRegistry.KANGAROO.get(), KangarooEntity.createAttributes().build());
        event.put(OWEntityRegistry.TIGER.get(), TigerEntity.createAttributes().build());
        event.put(OWEntityRegistry.BOA.get(), BoaEntity.createAttributes().build());
        event.put(OWEntityRegistry.ELEPHANT.get(), ElephantEntity.createAttributes().build());
        event.put(OWEntityRegistry.GORILLA.get(), GorillaEntity.createAttributes().build());
        event.put(OWEntityRegistry.HIPPOPOTAMUS.get(), HippopotamusEntity.createAttributes().build());
        event.put(OWEntityRegistry.LION.get(), LionEntity.createAttributes().build());
        event.put(OWEntityRegistry.PEACOCK.get(), PeacockEntity.createAttributes().build());
        event.put(OWEntityRegistry.GIRAFFE.get(), net.tiew.operationWild.entity.animals.terrestrial.GiraffeEntity.createAttributes().build());
        event.put(OWEntityRegistry.KOMODO_DRAGON.get(), net.tiew.operationWild.entity.animals.terrestrial.KomodoDragonEntity.createAttributes().build());
        event.put(OWEntityRegistry.CASSOWARY.get(), net.tiew.operationWild.entity.animals.terrestrial.CassowaryEntity.createAttributes().build());
        event.put(OWEntityRegistry.PRAYING_MANTIS.get(), net.tiew.operationWild.entity.animals.terrestrial.PrayingMantisEntity.createAttributes().build());
        event.put(OWEntityRegistry.CENTIPEDE.get(), net.tiew.operationWild.entity.animals.terrestrial.CentipedeEntity.createAttributes().build());
        event.put(OWEntityRegistry.EMPEROR_SCORPION.get(), net.tiew.operationWild.entity.animals.terrestrial.EmperorScorpionEntity.createAttributes().build());
        event.put(OWEntityRegistry.MOOSE.get(), net.tiew.operationWild.entity.animals.terrestrial.MooseEntity.createAttributes().build());
        event.put(OWEntityRegistry.BUFFALO.get(), net.tiew.operationWild.entity.animals.terrestrial.BuffaloEntity.createAttributes().build());
        event.put(OWEntityRegistry.RHINOCEROS.get(), net.tiew.operationWild.entity.animals.terrestrial.RhinocerosEntity.createAttributes().build());
        event.put(OWEntityRegistry.WALRUS.get(), net.tiew.operationWild.entity.animals.aquatic.WalrusEntity.createAttributes().build());
        event.put(OWEntityRegistry.MANTA.get(), net.tiew.operationWild.entity.animals.aquatic.MantaEntity.createAttributes().build());
        event.put(OWEntityRegistry.JELLYFISH.get(), net.tiew.operationWild.entity.animals.aquatic.JellyfishEntity.createAttributes().build());
        event.put(OWEntityRegistry.GOBLIN_SHARK.get(), net.tiew.operationWild.entity.animals.aquatic.GoblinSharkEntity.createAttributes().build());
        event.put(OWEntityRegistry.ANGLERFISH.get(), net.tiew.operationWild.entity.animals.aquatic.AnglerfishEntity.createAttributes().build());
        event.put(OWEntityRegistry.BATHYNOME.get(), net.tiew.operationWild.entity.animals.aquatic.BathynomeEntity.createAttributes().build());
        event.put(OWEntityRegistry.SPIDER_CRAB.get(), net.tiew.operationWild.entity.animals.aquatic.SpiderCrabEntity.createAttributes().build());
        event.put(OWEntityRegistry.OARFISH.get(), net.tiew.operationWild.entity.animals.aquatic.OarfishEntity.createAttributes().build());
        event.put(OWEntityRegistry.SLOTH.get(), net.tiew.operationWild.entity.animals.terrestrial.SlothEntity.createAttributes().build());
        event.put(OWEntityRegistry.ORANGUTAN.get(), net.tiew.operationWild.entity.animals.terrestrial.OrangutanEntity.createAttributes().build());
        event.put(OWEntityRegistry.MOLE.get(), net.tiew.operationWild.entity.animals.terrestrial.MoleEntity.createAttributes().build());
        event.put(OWEntityRegistry.PORCUPINE.get(), net.tiew.operationWild.entity.animals.terrestrial.PorcupineEntity.createAttributes().build());
        event.put(OWEntityRegistry.OWL.get(), net.tiew.operationWild.entity.animals.flying.OwlEntity.createAttributes().build());
        event.put(OWEntityRegistry.FENNEC.get(), net.tiew.operationWild.entity.animals.terrestrial.FennecEntity.createAttributes().build());
        event.put(OWEntityRegistry.HAMMERHEAD_SHARK.get(), net.tiew.operationWild.entity.animals.aquatic.HammerheadSharkEntity.createAttributes().build());
        event.put(OWEntityRegistry.VULTURE.get(), net.tiew.operationWild.entity.animals.flying.VultureEntity.createAttributes().build());
        event.put(OWEntityRegistry.TOUCAN.get(), net.tiew.operationWild.entity.animals.flying.ToucanEntity.createAttributes().build());
        event.put(OWEntityRegistry.CONDOR.get(), net.tiew.operationWild.entity.animals.flying.CondorEntity.createAttributes().build());
        event.put(OWEntityRegistry.COLOSSAL_SQUID.get(), ColossalSquidEntity.createAttributes().build());
        event.put(OWEntityRegistry.WHALE.get(), net.tiew.operationWild.entity.animals.aquatic.WhaleEntity.createAttributes().build());
        event.put(OWEntityRegistry.RED_PANDA.get(), RedPandaEntity.createAttributes().build());
        event.put(OWEntityRegistry.CHAMELEON.get(), net.tiew.operationWild.entity.animals.terrestrial.ChameleonEntity.createAttributes().build());
        event.put(OWEntityRegistry.TARANTULA.get(), net.tiew.operationWild.entity.animals.terrestrial.TarantulaEntity.createAttributes().build());
        event.put(OWEntityRegistry.BOA_TAIL_PART.get(), BoaTailPart.bakeAttributes().build());
        event.put(OWEntityRegistry.SEABUG.get(), SeaBugEntity.createAttributes().build());
        event.put(OWEntityRegistry.SEAWRAITH.get(), net.tiew.operationWild.entity.misc.SeaWraithEntity.createAttributes().build());
        event.put(OWEntityRegistry.SEACRAWLER.get(), net.tiew.operationWild.entity.misc.SeaCrawlerEntity.createAttributes().build());
        event.put(OWEntityRegistry.SEATITAN.get(), net.tiew.operationWild.entity.misc.SeaTitanEntity.createAttributes().build());
        event.put(OWEntityRegistry.PLANT_EMPRESS.get(), PlantEmpressEntity.createAttributes().build());
        event.put(OWEntityRegistry.MORVETH.get(), net.tiew.operationWild.entity.bosses.MorvethEntity.createAttributes().build());
        event.put(OWEntityRegistry.COLLECTOR.get(), net.tiew.operationWild.entity.misc.CollectorEntity.createAttributes().build());
        event.put(OWEntityRegistry.TEMPLE_TIGER.get(), TigerEntity.createAttributes().build());
        event.put(OWEntityRegistry.MAYA_GUARDIAN.get(), net.tiew.operationWild.entity.bosses.MayaGuardianEntity.createAttributes().build());
        event.put(OWEntityRegistry.BASILISK.get(), BasiliskEntity.createAttributes().build());

        event.put(OWEntityRegistry.SEABUG_SHARD_0.get(), SeaBugShard0Entity.createAttributes().build());
        event.put(OWEntityRegistry.SEABUG_SHARD_1.get(), SeaBugShard1Entity.createAttributes().build());
        event.put(OWEntityRegistry.SEABUG_SHARD_2.get(), SeaBugShard2Entity.createAttributes().build());


        event.put(OWEntityRegistry.SOUL_GHOST.get(), SoulGhostEntity.createAttributes().build());
    }

    @SubscribeEvent
    public static void registerSpawnPlacements(RegisterSpawnPlacementsEvent event) {
        place(event, OWEntityRegistry.KODIAK.get(), SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, ModEventBusEvents::openGround);
        place(event, OWEntityRegistry.CROCODILE.get(), SpawnPlacementTypes.NO_RESTRICTIONS, Heightmap.Types.OCEAN_FLOOR, CrocodileEntity::checkCrocodileSpawnRules);
        place(event, OWEntityRegistry.BOA.get(), SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                (type, level, spawnType, pos, random) -> OWSpawnConditions.onSturdyGround(level, pos) && OWSpawnConditions.isDry(level, pos));
        place(event, OWEntityRegistry.KANGAROO.get(), SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, KangarooEntity::checkKangarooSpawnRules);
        place(event, OWEntityRegistry.ELEPHANT.get(), SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, ModEventBusEvents::openGround);
        place(event, OWEntityRegistry.GORILLA.get(), SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, ModEventBusEvents::openGround);
        place(event, OWEntityRegistry.TIGER.get(), SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, ModEventBusEvents::openGround);
        place(event, OWEntityRegistry.RED_PANDA.get(), SpawnPlacementTypes.NO_RESTRICTIONS, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, RedPandaEntity::checkRedPandaSpawnRules);
        place(event, OWEntityRegistry.CHAMELEON.get(), SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                (type, level, spawnType, pos, random) -> OWSpawnConditions.onTreeBranch(level, pos, TREE_SPAWN_MIN_HEIGHT));
        place(event, OWEntityRegistry.TARANTULA.get(), SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                (type, level, spawnType, pos, random) -> OWSpawnConditions.isNight(level) && OWSpawnConditions.onSturdyGround(level, pos) && OWSpawnConditions.isDry(level, pos));
        place(event, OWEntityRegistry.TOUCAN.get(), SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, ModEventBusEvents::openGround);
        place(event, OWEntityRegistry.SLOTH.get(), SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                (type, level, spawnType, pos, random) -> OWSpawnConditions.onTreeBranch(level, pos, TREE_SPAWN_MIN_HEIGHT));
        place(event, OWEntityRegistry.ORANGUTAN.get(), SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                (type, level, spawnType, pos, random) -> OWSpawnConditions.isDry(level, pos) && OWSpawnConditions.onSturdyGround(level, pos)
                        && OWSpawnConditions.nearLogs(level, pos, TREE_PROXIMITY_RADIUS));
        place(event, OWEntityRegistry.ORCA.get(), SpawnPlacementTypes.IN_WATER, Heightmap.Types.OCEAN_FLOOR, OrcaEntity::checkOrcaSpawnRules);
        place(event, OWEntityRegistry.HIPPOPOTAMUS.get(), SpawnPlacementTypes.NO_RESTRICTIONS, Heightmap.Types.OCEAN_FLOOR, HippopotamusEntity::checkHippopotamusSpawnRules);
        place(event, OWEntityRegistry.PEACOCK.get(), SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, ModEventBusEvents::openGround);
        place(event, OWEntityRegistry.GIRAFFE.get(), SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, ModEventBusEvents::openGround);
        place(event, OWEntityRegistry.CONDOR.get(), SpawnPlacementTypes.NO_RESTRICTIONS, Heightmap.Types.MOTION_BLOCKING, CondorEntity::checkCondorSpawnRules);
        place(event, OWEntityRegistry.OWL.get(), SpawnPlacementTypes.NO_RESTRICTIONS, Heightmap.Types.MOTION_BLOCKING, net.tiew.operationWild.entity.animals.flying.OwlEntity::checkOwlSpawnRules);
        place(event, OWEntityRegistry.WHALE.get(), SpawnPlacementTypes.IN_WATER, Heightmap.Types.OCEAN_FLOOR, WhaleEntity::checkWhaleSpawnRules);
        place(event, OWEntityRegistry.LION.get(), SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, ModEventBusEvents::openGround);
        place(event, OWEntityRegistry.RHINOCEROS.get(), SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, ModEventBusEvents::openGround);
        place(event, OWEntityRegistry.MOOSE.get(), SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, ModEventBusEvents::openGround);
        place(event, OWEntityRegistry.BUFFALO.get(), SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, ModEventBusEvents::openGround);
        place(event, OWEntityRegistry.KOMODO_DRAGON.get(), SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, ModEventBusEvents::openGround);
        place(event, OWEntityRegistry.CASSOWARY.get(), SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, ModEventBusEvents::openGround);
        place(event, OWEntityRegistry.PRAYING_MANTIS.get(), SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, ModEventBusEvents::openGround);
        place(event, OWEntityRegistry.CENTIPEDE.get(), SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, net.tiew.operationWild.entity.animals.terrestrial.CentipedeEntity::checkCentipedeSpawnRules);
        place(event, OWEntityRegistry.EMPEROR_SCORPION.get(), SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, net.tiew.operationWild.entity.animals.terrestrial.EmperorScorpionEntity::checkEmperorScorpionSpawnRules);
        place(event, OWEntityRegistry.FENNEC.get(), SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, ModEventBusEvents::openGround);
        place(event, OWEntityRegistry.PORCUPINE.get(), SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, ModEventBusEvents::openGround);
        place(event, OWEntityRegistry.MOLE.get(), SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                (type, level, spawnType, pos, random) -> level.getBlockState(pos.below()).is(BlockTags.DIRT) && OWSpawnConditions.openGround(level, pos));
        place(event, OWEntityRegistry.WALRUS.get(), SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, WalrusEntity::checkWalrusSpawnRules);
        place(event, OWEntityRegistry.VULTURE.get(), SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, VultureEntity::checkVultureSpawnRules);
        place(event, OWEntityRegistry.COLOSSAL_SQUID.get(), SpawnPlacementTypes.IN_WATER, Heightmap.Types.OCEAN_FLOOR, ColossalSquidEntity::checkColossalSquidSpawnRules);
        place(event, OWEntityRegistry.MANTA.get(), SpawnPlacementTypes.IN_WATER, Heightmap.Types.OCEAN_FLOOR, MantaEntity::checkMantaSpawnRules);
        place(event, OWEntityRegistry.HAMMERHEAD_SHARK.get(), SpawnPlacementTypes.IN_WATER, Heightmap.Types.OCEAN_FLOOR, HammerheadSharkEntity::checkHammerheadSpawnRules);
        place(event, OWEntityRegistry.JELLYFISH.get(), SpawnPlacementTypes.IN_WATER, Heightmap.Types.OCEAN_FLOOR, JellyfishEntity::checkJellyfishSpawnRules);
        place(event, OWEntityRegistry.GOBLIN_SHARK.get(), SpawnPlacementTypes.IN_WATER, Heightmap.Types.OCEAN_FLOOR, GoblinSharkEntity::checkGoblinSharkSpawnRules);
        place(event, OWEntityRegistry.ANGLERFISH.get(), SpawnPlacementTypes.IN_WATER, Heightmap.Types.OCEAN_FLOOR, AnglerfishEntity::checkAnglerfishSpawnRules);
        place(event, OWEntityRegistry.BATHYNOME.get(), SpawnPlacementTypes.IN_WATER, Heightmap.Types.OCEAN_FLOOR, BathynomeEntity::checkBathynomeSpawnRules);
        place(event, OWEntityRegistry.SPIDER_CRAB.get(), SpawnPlacementTypes.IN_WATER, Heightmap.Types.OCEAN_FLOOR, net.tiew.operationWild.entity.animals.aquatic.SpiderCrabEntity::checkSpiderCrabSpawnRules);
        place(event, OWEntityRegistry.OARFISH.get(), SpawnPlacementTypes.IN_WATER, Heightmap.Types.OCEAN_FLOOR, OarfishEntity::checkOarfishSpawnRules);
    }

    private static final int TREE_SPAWN_MIN_HEIGHT = 3;
    private static final int TREE_PROXIMITY_RADIUS = 4;

    private static <T extends Entity> boolean openGround(EntityType<T> type, ServerLevelAccessor level, MobSpawnType spawnType, BlockPos pos, RandomSource random) {
        return OWSpawnConditions.openGround(level, pos);
    }

    private static <T extends Entity> void place(RegisterSpawnPlacementsEvent event, EntityType<T> type, SpawnPlacementType placement,
                                                 Heightmap.Types heightmap, SpawnPlacements.SpawnPredicate<T> predicate) {
        event.register(type, placement, heightmap,
                (entityType, level, spawnType, pos, random) -> OWBiomeModifiers.passesChunkFilter(entityType, level, spawnType, pos)
                        && predicate.test(entityType, level, spawnType, pos, random),
                RegisterSpawnPlacementsEvent.Operation.AND);
    }
}