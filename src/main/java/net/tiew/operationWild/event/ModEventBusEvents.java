package net.tiew.operationWild.event;

import net.minecraft.world.entity.SpawnPlacementTypes;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.level.levelgen.Heightmap;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.EntityAttributeCreationEvent;
import net.neoforged.neoforge.event.entity.RegisterSpawnPlacementsEvent;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.tiew.operationWild.OperationWild;
import net.tiew.operationWild.entity.OWEntityRegistry;
import net.tiew.operationWild.entity.animals.aquatic.*;
import net.tiew.operationWild.entity.animals.terrestrial.*;
import net.tiew.operationWild.entity.bosses.PlantEmpressEntity;
import net.tiew.operationWild.entity.misc.*;
import net.tiew.operationWild.networking.OWNetworkHandler;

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
        event.put(OWEntityRegistry.RHINOCEROS.get(), net.tiew.operationWild.entity.animals.terrestrial.RhinocerosEntity.createAttributes().build());
        event.put(OWEntityRegistry.WALRUS.get(), net.tiew.operationWild.entity.animals.aquatic.WalrusEntity.createAttributes().build());
        event.put(OWEntityRegistry.MANTA.get(), net.tiew.operationWild.entity.animals.aquatic.MantaEntity.createAttributes().build());
        event.put(OWEntityRegistry.JELLYFISH.get(), net.tiew.operationWild.entity.animals.aquatic.JellyfishEntity.createAttributes().build());
        event.put(OWEntityRegistry.OARFISH.get(), net.tiew.operationWild.entity.animals.aquatic.OarfishEntity.createAttributes().build());
        event.put(OWEntityRegistry.SLOTH.get(), net.tiew.operationWild.entity.animals.terrestrial.SlothEntity.createAttributes().build());
        event.put(OWEntityRegistry.ORANGUTAN.get(), net.tiew.operationWild.entity.animals.terrestrial.OrangutanEntity.createAttributes().build());
        event.put(OWEntityRegistry.MOLE.get(), net.tiew.operationWild.entity.animals.terrestrial.MoleEntity.createAttributes().build());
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
        event.put(OWEntityRegistry.PLANT_EMPRESS.get(), PlantEmpressEntity.createAttributes().build());
        event.put(OWEntityRegistry.MORVETH.get(), net.tiew.operationWild.entity.bosses.MorvethEntity.createAttributes().build());
        event.put(OWEntityRegistry.MAYA_GUARDIAN.get(), net.tiew.operationWild.entity.bosses.MayaGuardianEntity.createAttributes().build());

        event.put(OWEntityRegistry.SEABUG_SHARD_0.get(), SeaBugShard0Entity.createAttributes().build());
        event.put(OWEntityRegistry.SEABUG_SHARD_1.get(), SeaBugShard1Entity.createAttributes().build());
        event.put(OWEntityRegistry.SEABUG_SHARD_2.get(), SeaBugShard2Entity.createAttributes().build());

        event.put(OWEntityRegistry.ADVENTURER_MANUSCRIPT.get(), AdventurerManuscript.createAttributes().build());

        event.put(OWEntityRegistry.SOUL_GHOST.get(), SoulGhostEntity.createAttributes().build());
    }

    @SubscribeEvent
    public static void registerSpawnPlacements(RegisterSpawnPlacementsEvent event) {
        event.register(OWEntityRegistry.KODIAK.get(), SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                Animal::checkAnimalSpawnRules, RegisterSpawnPlacementsEvent.Operation.AND);
        event.register(OWEntityRegistry.CROCODILE.get(), SpawnPlacementTypes.NO_RESTRICTIONS, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                CrocodileEntity::checkCrocodileSpawnRules, RegisterSpawnPlacementsEvent.Operation.AND);
        event.register(OWEntityRegistry.BOA.get(), SpawnPlacementTypes.NO_RESTRICTIONS, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                CrocodileEntity::checkCrocodileSpawnRules, RegisterSpawnPlacementsEvent.Operation.AND);
        event.register(OWEntityRegistry.KANGAROO.get(), SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                KangarooEntity::checkKangarooSpawnRules, RegisterSpawnPlacementsEvent.Operation.AND);
        event.register(OWEntityRegistry.ELEPHANT.get(), SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                Animal::checkAnimalSpawnRules, RegisterSpawnPlacementsEvent.Operation.AND);
        event.register(OWEntityRegistry.GORILLA.get(), SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                Animal::checkAnimalSpawnRules, RegisterSpawnPlacementsEvent.Operation.AND);
        event.register(OWEntityRegistry.TIGER.get(), SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                Animal::checkAnimalSpawnRules, RegisterSpawnPlacementsEvent.Operation.AND);
        event.register(OWEntityRegistry.RED_PANDA.get(), SpawnPlacementTypes.NO_RESTRICTIONS, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                RedPandaEntity::checkRedPandaSpawnRules, RegisterSpawnPlacementsEvent.Operation.AND);
        event.register(OWEntityRegistry.CHAMELEON.get(), SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                Animal::checkAnimalSpawnRules, RegisterSpawnPlacementsEvent.Operation.AND);
        event.register(OWEntityRegistry.TARANTULA.get(), SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                Animal::checkAnimalSpawnRules, RegisterSpawnPlacementsEvent.Operation.AND);
        event.register(OWEntityRegistry.TOUCAN.get(), SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                Animal::checkAnimalSpawnRules, RegisterSpawnPlacementsEvent.Operation.AND);
        event.register(OWEntityRegistry.SLOTH.get(), SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                Animal::checkAnimalSpawnRules, RegisterSpawnPlacementsEvent.Operation.AND);
        event.register(OWEntityRegistry.ORANGUTAN.get(), SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                Animal::checkAnimalSpawnRules, RegisterSpawnPlacementsEvent.Operation.AND);
        event.register(OWEntityRegistry.ORCA.get(), SpawnPlacementTypes.IN_WATER, Heightmap.Types.OCEAN_FLOOR,
                OrcaEntity::checkOrcaSpawnRules, RegisterSpawnPlacementsEvent.Operation.AND);
        event.register(OWEntityRegistry.HIPPOPOTAMUS.get(), SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                HippopotamusEntity::checkHippopotamusSpawnRules, RegisterSpawnPlacementsEvent.Operation.AND);
        event.register(OWEntityRegistry.PEACOCK.get(), SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                Animal::checkAnimalSpawnRules, RegisterSpawnPlacementsEvent.Operation.AND);
        event.register(OWEntityRegistry.GIRAFFE.get(), SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                Animal::checkAnimalSpawnRules, RegisterSpawnPlacementsEvent.Operation.AND);
        event.register(OWEntityRegistry.CONDOR.get(), SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                net.tiew.operationWild.entity.animals.flying.CondorEntity::checkCondorSpawnRules, RegisterSpawnPlacementsEvent.Operation.AND);
        event.register(OWEntityRegistry.WHALE.get(), SpawnPlacementTypes.IN_WATER, Heightmap.Types.OCEAN_FLOOR,
                net.tiew.operationWild.entity.animals.aquatic.WhaleEntity::checkWhaleSpawnRules, RegisterSpawnPlacementsEvent.Operation.AND);
        event.register(OWEntityRegistry.LION.get(), SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                Animal::checkAnimalSpawnRules, RegisterSpawnPlacementsEvent.Operation.AND);
        event.register(OWEntityRegistry.RHINOCEROS.get(), SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                Animal::checkAnimalSpawnRules, RegisterSpawnPlacementsEvent.Operation.AND);
        event.register(OWEntityRegistry.KOMODO_DRAGON.get(), SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                net.tiew.operationWild.entity.animals.terrestrial.KomodoDragonEntity::checkKomodoSpawnRules, RegisterSpawnPlacementsEvent.Operation.AND);
        event.register(OWEntityRegistry.WALRUS.get(), SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                net.tiew.operationWild.entity.animals.aquatic.WalrusEntity::checkWalrusSpawnRules, RegisterSpawnPlacementsEvent.Operation.AND);
        event.register(OWEntityRegistry.VULTURE.get(), SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                net.tiew.operationWild.entity.animals.flying.CondorEntity::checkCondorSpawnRules, RegisterSpawnPlacementsEvent.Operation.AND);
        event.register(OWEntityRegistry.COLOSSAL_SQUID.get(), SpawnPlacementTypes.IN_WATER, Heightmap.Types.OCEAN_FLOOR,
                net.tiew.operationWild.entity.animals.aquatic.ColossalSquidEntity::checkColossalSquidSpawnRules, RegisterSpawnPlacementsEvent.Operation.AND);
        event.register(OWEntityRegistry.MANTA.get(), SpawnPlacementTypes.IN_WATER, Heightmap.Types.OCEAN_FLOOR,
                net.tiew.operationWild.entity.animals.aquatic.MantaEntity::checkMantaSpawnRules, RegisterSpawnPlacementsEvent.Operation.AND);
        event.register(OWEntityRegistry.HAMMERHEAD_SHARK.get(), SpawnPlacementTypes.IN_WATER, Heightmap.Types.OCEAN_FLOOR,
                net.tiew.operationWild.entity.animals.aquatic.HammerheadSharkEntity::checkHammerheadSpawnRules, RegisterSpawnPlacementsEvent.Operation.AND);
        event.register(OWEntityRegistry.JELLYFISH.get(), SpawnPlacementTypes.IN_WATER, Heightmap.Types.OCEAN_FLOOR,
                net.tiew.operationWild.entity.animals.aquatic.JellyfishEntity::checkJellyfishSpawnRules, RegisterSpawnPlacementsEvent.Operation.AND);
        event.register(OWEntityRegistry.OARFISH.get(), SpawnPlacementTypes.IN_WATER, Heightmap.Types.OCEAN_FLOOR,
                net.tiew.operationWild.entity.animals.aquatic.OarfishEntity::checkOarfishSpawnRules, RegisterSpawnPlacementsEvent.Operation.AND);
    }
}