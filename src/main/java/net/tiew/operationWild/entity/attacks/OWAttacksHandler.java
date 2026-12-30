package net.tiew.operationWild.entity.attacks;

import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.KeyMapping;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.client.settings.KeyConflictContext;
import net.tiew.operationWild.core.OWKeysBinding;
import net.tiew.operationWild.entity.OWEntity;
import net.tiew.operationWild.entity.animals.aquatic.ColossalSquidEntity;
import net.tiew.operationWild.entity.animals.flying.CondorEntity;
import net.tiew.operationWild.entity.animals.aquatic.WhaleEntity;
import net.tiew.operationWild.entity.animals.aquatic.CrocodileEntity;
import net.tiew.operationWild.entity.animals.aquatic.HippopotamusEntity;
import net.tiew.operationWild.entity.animals.aquatic.OrcaEntity;
import net.tiew.operationWild.entity.animals.terrestrial.BoaEntity;
import net.tiew.operationWild.entity.animals.terrestrial.ChameleonEntity;
import net.tiew.operationWild.entity.animals.terrestrial.TarantulaEntity;
import net.tiew.operationWild.entity.animals.terrestrial.ElephantEntity;
import net.tiew.operationWild.entity.animals.terrestrial.GorillaEntity;
import net.tiew.operationWild.entity.animals.terrestrial.KangarooEntity;
import net.tiew.operationWild.entity.animals.terrestrial.KodiakEntity;
import net.tiew.operationWild.entity.animals.terrestrial.LionEntity;
import net.tiew.operationWild.entity.animals.terrestrial.PeacockEntity;
import net.tiew.operationWild.entity.animals.terrestrial.RedPandaEntity;
import net.tiew.operationWild.entity.animals.terrestrial.TigerEntity;
import net.tiew.operationWild.networking.packets.to_server.OWAttackPacket;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

public class OWAttacksHandler {

    public static final String OW_CATEGORY = "key.categories.operationwild";

    public static final KeyMapping OW_ATTACK_0 = OWKeysBinding.OW_ATTACK_0;
    public static final KeyMapping OW_ATTACK_1 = OWKeysBinding.OW_ATTACK_1;


    private static final Map<Class<? extends OWEntity>, List<OWAttack>> ENTITY_ATTACKS = new HashMap<>();
    private static final Map<Class<? extends OWEntity>, OWPassive> ENTITY_PASSIVES = new HashMap<>();
    private static final Map<Class<? extends OWEntity>, int[]> ENTITY_CARD_ORIGINS = new HashMap<>();
    private static final int CARD_SIZE = 20;
    private static final Map<Class<? extends OWEntity>, Integer> ENTITY_COMBO_MAX_TIMERS = new HashMap<>();


    public static final int ATTACK_JUMP_ID = OWAttackIds.ATTACK_JUMP;
    public static final int SHADOW_STRIKE_ID = OWAttackIds.SHADOW_STRIKE;
    public static final int MOUTH_SLAM_ID = OWAttackIds.MOUTH_SLAM;
    public static final int PRIMAL_DIVE_ID = OWAttackIds.PRIMAL_DIVE;
    public static final int PAW_SLAM_ID = OWAttackIds.PAW_SLAM;
    public static final int NAP_ULTIMATE_ID = OWAttackIds.NAP_ULTIMATE;
    public static final int ORCA_TAIL_SLAP_ID = OWAttackIds.ORCA_TAIL_SLAP;
    public static final int BIG_MOUTH_ID = OWAttackIds.BIG_MOUTH;
    public static final int VENOM_FANGS_ID = OWAttackIds.VENOM_FANGS;
    public static final int CONSTRICT_ULTIMATE_ID = OWAttackIds.CONSTRICT_ULTIMATE;
    public static final int WHIRLWIND_FISTS_ID = OWAttackIds.WHIRLWIND_FISTS;
    public static final int TELLURIC_STOMP_ID = OWAttackIds.TELLURIC_STOMP;
    public static final int SHOULDER_BASH_ID = OWAttackIds.SHOULDER_BASH;
    public static final int EARTHQUAKE_ID = OWAttackIds.EARTHQUAKE;
    public static final int WATER_SPRAY_ID = OWAttackIds.WATER_SPRAY;
    public static final int PRIMAL_ROAR_ID = OWAttackIds.PRIMAL_ROAR;
    public static final int HEAL_SNACK_ID = OWAttackIds.HEAL_SNACK;
    public static final int FEAST_ID = OWAttackIds.FEAST;
    public static final int ROCK_THROW_ID = OWAttackIds.ROCK_THROW;
    public static final int RIDER_LAUNCH_ID = OWAttackIds.RIDER_LAUNCH;
    public static final int CHEST_BEAT_ID = OWAttackIds.CHEST_BEAT;
    public static final int HIPPO_ROLL_ID = OWAttackIds.HIPPO_ROLL;
    public static final int RIVER_FURY_ID = OWAttackIds.RIVER_FURY;
    public static final int CLAN_CALL_ID = OWAttackIds.CLAN_CALL;
    public static final int DOMINATION_ROAR_ID = OWAttackIds.DOMINATION_ROAR;
    public static final int HUNTING_LEAP_ID = OWAttackIds.HUNTING_LEAP;
    public static final int DISTRESS_CALL_ID = OWAttackIds.DISTRESS_CALL;
    public static final int ABYSSAL_GRAB_ID = OWAttackIds.ABYSSAL_GRAB;
    public static final int INK_FRENZY_ID = OWAttackIds.INK_FRENZY;
    public static final int MAELSTROM_ID = OWAttackIds.MAELSTROM;
    public static final int LIFE_LINK_ID = OWAttackIds.LIFE_LINK;
    public static final int FEATHER_VOLLEY_ID = OWAttackIds.FEATHER_VOLLEY;
    public static final int ROYAL_SWEEP_ID = OWAttackIds.ROYAL_SWEEP;
    public static final int TONGUE_VINE_ID = OWAttackIds.TONGUE_VINE;
    public static final int MIMICRY_ID = OWAttackIds.MIMICRY;
    public static final int CONDOR_TALONS_ID = OWAttackIds.CONDOR_TALONS;
    public static final int CONDOR_WIND_ID = OWAttackIds.CONDOR_WIND;
    public static final int CONDOR_STORM_ID = OWAttackIds.CONDOR_STORM;
    public static final int WEB_GRAPPLE_ID = OWAttackIds.WEB_GRAPPLE;
    public static final int GIRAFFE_BLESSING_ID = OWAttackIds.GIRAFFE_BLESSING;
    public static final int GIRAFFE_SENTINEL_ID = OWAttackIds.GIRAFFE_SENTINEL;
    public static final int WHALE_SECONDARY_ID = OWAttackIds.WHALE_SECONDARY;
    public static final int WHALE_ULTIMATE_ID = OWAttackIds.WHALE_ULTIMATE;
    public static final int KOMODO_ACID_SPIT_ID = OWAttackIds.KOMODO_ACID_SPIT;
    public static final int KOMODO_SECONDARY_2_ID = OWAttackIds.KOMODO_SECONDARY_2;
    public static final int KOMODO_ULTIMATE_ID = OWAttackIds.KOMODO_ULTIMATE;
    public static final int RHINO_CHARGE_ID = OWAttackIds.RHINO_CHARGE;
    public static final int RHINO_ULTIMATE_ID = OWAttackIds.RHINO_ULTIMATE;
    public static final int WALRUS_BLUBBER_ID = OWAttackIds.WALRUS_BLUBBER;
    public static final int WALRUS_WALL_ID = OWAttackIds.WALRUS_WALL;
    public static final int MANTA_SPIN_ID = OWAttackIds.MANTA_SPIN;
    public static final int MANTA_VORTEX_ID = OWAttackIds.MANTA_VORTEX;
    public static final int HAMMERHEAD_CONTRACT_ID = OWAttackIds.HAMMERHEAD_CONTRACT;
    public static final int HAMMERHEAD_FRENZY_ID = OWAttackIds.HAMMERHEAD_FRENZY;
    public static final int OARFISH_SECONDARY_ID = OWAttackIds.OARFISH_SECONDARY;
    public static final int OARFISH_ULTIMATE_ID = OWAttackIds.OARFISH_ULTIMATE;
    public static final int SLOTH_MOSS_BALL_ID = OWAttackIds.SLOTH_MOSS_BALL;
    public static final int SLOTH_REWIND_ID = OWAttackIds.SLOTH_REWIND;
    public static final int MOLE_SECONDARY_ID = OWAttackIds.MOLE_SECONDARY;
    public static final int MOLE_ULTIMATE_ID = OWAttackIds.MOLE_ULTIMATE;
    public static final int ORANGUTAN_GRAB_ID = OWAttackIds.ORANGUTAN_GRAB;
    public static final int ORANGUTAN_LEAP_ID = OWAttackIds.ORANGUTAN_LEAP;
    public static final int ORANGUTAN_ULTIMATE_ID = OWAttackIds.ORANGUTAN_ULTIMATE;
    public static final int JELLYFISH_SECONDARY_ID = OWAttackIds.JELLYFISH_SECONDARY;
    public static final int JELLYFISH_ULTIMATE_ID = OWAttackIds.JELLYFISH_ULTIMATE;
    public static final int VULTURE_SOAR_ID = OWAttackIds.VULTURE_SOAR;
    public static final int VULTURE_GUST_ID = OWAttackIds.VULTURE_GUST;
    public static final int VULTURE_ULTIMATE_ID = OWAttackIds.VULTURE_ULTIMATE;
    public static final int TOUCAN_LIFT_ID = OWAttackIds.TOUCAN_LIFT;
    public static final int TOUCAN_SERENADE_ID = OWAttackIds.TOUCAN_SERENADE;
    public static final int FENNEC_POUNCE_ID = OWAttackIds.FENNEC_POUNCE;
    public static final int FENNEC_HEARING_ID = OWAttackIds.FENNEC_HEARING;
    public static final int CASSOWARY_SECONDARY_ID = OWAttackIds.CASSOWARY_SECONDARY;
    public static final int CASSOWARY_ULTIMATE_ID = OWAttackIds.CASSOWARY_ULTIMATE;
    public static final int PRAYING_MANTIS_SECONDARY_ID = OWAttackIds.PRAYING_MANTIS_SECONDARY;
    public static final int CENTIPEDE_SECONDARY_ID = OWAttackIds.CENTIPEDE_SECONDARY;
    public static final int SPIDER_CRAB_SECONDARY_ID = OWAttackIds.SPIDER_CRAB_SECONDARY;
    public static final int EMPEROR_SCORPION_SECONDARY_ID = OWAttackIds.EMPEROR_SCORPION_SECONDARY;
    public static final int MOOSE_SECONDARY_ID = OWAttackIds.MOOSE_SECONDARY;
    public static final int BUFFALO_SECONDARY_ID = OWAttackIds.BUFFALO_SECONDARY;
    public static final int PRAYING_MANTIS_ULTIMATE_ID = OWAttackIds.PRAYING_MANTIS_ULTIMATE;
    public static final int CENTIPEDE_ULTIMATE_ID = OWAttackIds.CENTIPEDE_ULTIMATE;
    public static final int SPIDER_CRAB_ULTIMATE_ID = OWAttackIds.SPIDER_CRAB_ULTIMATE;
    public static final int EMPEROR_SCORPION_ULTIMATE_ID = OWAttackIds.EMPEROR_SCORPION_ULTIMATE;
    public static final int MOOSE_ULTIMATE_ID = OWAttackIds.MOOSE_ULTIMATE;
    public static final int BUFFALO_ULTIMATE_ID = OWAttackIds.BUFFALO_ULTIMATE;
    public static final int GOBLIN_SHARK_SECONDARY_ID = OWAttackIds.GOBLIN_SHARK_SECONDARY;
    public static final int GOBLIN_SHARK_ULTIMATE_ID = OWAttackIds.GOBLIN_SHARK_ULTIMATE;
    public static final int ANGLERFISH_SECONDARY_ID = OWAttackIds.ANGLERFISH_SECONDARY;
    public static final int ANGLERFISH_ULTIMATE_ID = OWAttackIds.ANGLERFISH_ULTIMATE;
    public static final int BATHYNOME_SECONDARY_ID = OWAttackIds.BATHYNOME_SECONDARY;
    public static final int BATHYNOME_ULTIMATE_ID = OWAttackIds.BATHYNOME_ULTIMATE;
    public static final int PORCUPINE_SECONDARY_ID = OWAttackIds.PORCUPINE_SECONDARY;
    public static final int OWL_SECONDARY_ID = OWAttackIds.OWL_SECONDARY;
    public static final int PORCUPINE_ULTIMATE_ID = OWAttackIds.PORCUPINE_ULTIMATE;
    public static final int OWL_ULTIMATE_ID = OWAttackIds.OWL_ULTIMATE;


    public static void register(Class<? extends OWEntity> entityClass, OWAttack attack) {
        ENTITY_ATTACKS.computeIfAbsent(entityClass, k -> new ArrayList<>()).add(attack);
        OWAttackPacket.register(attack);
    }

    public static void registerCardOrigin(Class<? extends OWEntity> entityClass, int texX, int texY) {
        ENTITY_CARD_ORIGINS.put(entityClass, new int[]{texX, texY});
    }

    public static void registerComboMaxTimer(Class<? extends OWEntity> entityClass, int timeMax) {
        ENTITY_COMBO_MAX_TIMERS.put(entityClass, timeMax);
    }

    public static void registerPassive(Class<? extends OWEntity> entityClass, OWPassive passive) {
        ENTITY_PASSIVES.put(entityClass, passive);
    }

    public static OWPassive getPassive(Class<?> entityClass) {
        return ENTITY_PASSIVES.get(entityClass);
    }

    public static void registerAll() {
        registerCardOrigin(TigerEntity.class, 0, 0);
        registerComboMaxTimer(TigerEntity.class, 12);
        register(TigerEntity.class, TigerAttacks.JUMP_ATTACK);
        register(TigerEntity.class, TigerAttacks.PRIMAL_ROAR);
        register(TigerEntity.class, TigerAttacks.SHADOW_STRIKE);
        registerPassive(TigerEntity.class, TigerPassives.PREDATOR_SENSE);

        registerCardOrigin(KodiakEntity.class, 0, 20);
        registerComboMaxTimer(KodiakEntity.class, 14);
        register(KodiakEntity.class, KodiakAttacks.PAW_SLAM);
        register(KodiakEntity.class, KodiakAttacks.NAP_ULTIMATE);
        registerPassive(KodiakEntity.class, KodiakPassives.BUTCHER_INSTINCT);

        registerCardOrigin(KangarooEntity.class, 0, 100);
        registerComboMaxTimer(KangarooEntity.class, 12);
        register(KangarooEntity.class, KangarooAttacks.WHIRLWIND_FISTS);
        register(KangarooEntity.class, KangarooAttacks.TELLURIC_STOMP);

        registerCardOrigin(CrocodileEntity.class, 0, 40);
        registerComboMaxTimer(CrocodileEntity.class, 17);
        register(CrocodileEntity.class, CrocodileAttacks.MOUTH_SLAM);
        register(CrocodileEntity.class, CrocodileAttacks.PRIMAL_DIVE);
        registerPassive(CrocodileEntity.class, CrocodilePassives.PRIMAL_DIVE_SENSE);

        registerCardOrigin(OrcaEntity.class, 0, 80);
        registerComboMaxTimer(OrcaEntity.class, 24);
        register(OrcaEntity.class, OrcaAttacks.TAIL_SLAP);
        register(OrcaEntity.class, OrcaAttacks.BIG_MOUTH);

        // Combo identique au Tigre (createCombo(16, 10, …)) → même comboMaxTimer d'affichage : 12.
        registerCardOrigin(BoaEntity.class, 0, 180);
        registerComboMaxTimer(BoaEntity.class, 12);
        register(BoaEntity.class, BoaAttacks.VENOM_FANGS);
        register(BoaEntity.class, BoaAttacks.CONSTRICT_ULTIMATE);
        registerPassive(BoaEntity.class, BoaPassives.ULTIMATE_TARGET_SENSE);

        registerCardOrigin(ElephantEntity.class, 0, 200);
        registerComboMaxTimer(ElephantEntity.class, 24);
        register(ElephantEntity.class, ElephantAttacks.SHOULDER_BASH);
        register(ElephantEntity.class, ElephantAttacks.WATER_SPRAY);
        register(ElephantEntity.class, ElephantAttacks.EARTHQUAKE);

        registerCardOrigin(RedPandaEntity.class, 196, 80);
        register(RedPandaEntity.class, RedPandaAttacks.HEAL_SNACK);
        register(RedPandaEntity.class, RedPandaAttacks.FEAST);
        registerPassive(RedPandaEntity.class, RedPandaPassives.VITAL_SENSE);

        registerCardOrigin(ChameleonEntity.class, 196, 120);
        register(ChameleonEntity.class, ChameleonAttacks.TONGUE_VINE);
        register(ChameleonEntity.class, ChameleonAttacks.MIMICRY);
        registerPassive(ChameleonEntity.class, ChameleonPassives.WATCHFUL_TONGUE);

        registerCardOrigin(TarantulaEntity.class, 80, 0);
        register(TarantulaEntity.class, TarantulaAttacks.WEB_GRAPPLE);
        register(TarantulaEntity.class, TarantulaAttacks.HAIR_STORM);

        registerCardOrigin(GorillaEntity.class, 0, 120);
        registerComboMaxTimer(GorillaEntity.class, 13);
        register(GorillaEntity.class, GorillaAttacks.ROCK_THROW);
        register(GorillaEntity.class, GorillaAttacks.RIDER_LAUNCH);
        register(GorillaEntity.class, GorillaAttacks.CHEST_BEAT);
        registerPassive(GorillaEntity.class, GorillaPassives.COLD_BLOOD);

        registerCardOrigin(HippopotamusEntity.class, 0, 140);
        registerComboMaxTimer(HippopotamusEntity.class, 14);
        register(HippopotamusEntity.class, HippopotamusAttacks.ROLL);
        register(HippopotamusEntity.class, HippopotamusAttacks.RIVER_FURY);
        registerPassive(HippopotamusEntity.class, HippopotamusPassives.RIVER_SURGE);

        registerCardOrigin(ColossalSquidEntity.class, 176, 0);
        registerComboMaxTimer(ColossalSquidEntity.class, 12);
        register(ColossalSquidEntity.class, ColossalSquidAttacks.ABYSSAL_GRAB);
        register(ColossalSquidEntity.class, ColossalSquidAttacks.MAELSTROM);
        register(ColossalSquidEntity.class, ColossalSquidAttacks.INK_FRENZY);

        registerCardOrigin(LionEntity.class, 0, 60);
        registerComboMaxTimer(LionEntity.class, 12);
        register(LionEntity.class, LionAttacks.CLAN_CALL);
        register(LionEntity.class, LionAttacks.HUNTING_LEAP);
        register(LionEntity.class, LionAttacks.DOMINATION_ROAR);
        register(LionEntity.class, LionAttacks.DISTRESS_CALL);
        registerPassive(LionEntity.class, LionPassives.PRIDE_BOND);

        registerCardOrigin(PeacockEntity.class, 0, 160);
        registerComboMaxTimer(PeacockEntity.class, 14);
        register(PeacockEntity.class, PeacockAttacks.LIFE_LINK);
        register(PeacockEntity.class, PeacockAttacks.FEATHER_VOLLEY);
        register(PeacockEntity.class, PeacockAttacks.ROYAL_SWEEP);

        registerCardOrigin(CondorEntity.class, 176, 100);
        registerComboMaxTimer(CondorEntity.class, 12);
        register(CondorEntity.class, CondorAttacks.TALONS);
        register(CondorEntity.class, CondorAttacks.WIND_BLAST);
        register(CondorEntity.class, CondorAttacks.STORM);

        registerCardOrigin(net.tiew.operationWild.entity.animals.terrestrial.GiraffeEntity.class, 196, 140);
        registerComboMaxTimer(net.tiew.operationWild.entity.animals.terrestrial.GiraffeEntity.class, 18);
        register(net.tiew.operationWild.entity.animals.terrestrial.GiraffeEntity.class, GiraffeAttacks.BLESSING);
        register(net.tiew.operationWild.entity.animals.terrestrial.GiraffeEntity.class, GiraffeAttacks.SENTINEL);

        registerCardOrigin(WhaleEntity.class, 196, 200);
        registerComboMaxTimer(WhaleEntity.class, OWAttacksConstants.Whale.COMBO_TIME_MAX);
        register(WhaleEntity.class, WhaleAttacks.SECONDARY);
        register(WhaleEntity.class, WhaleAttacks.ULTIMATE);

        registerCardOrigin(net.tiew.operationWild.entity.animals.terrestrial.KomodoDragonEntity.class, 80, 40);
        registerComboMaxTimer(net.tiew.operationWild.entity.animals.terrestrial.KomodoDragonEntity.class,
                OWAttacksConstants.KomodoDragon.COMBO_TIME_TO_HIT + 2);
        register(net.tiew.operationWild.entity.animals.terrestrial.KomodoDragonEntity.class, KomodoDragonAttacks.ACID_SPIT);
        register(net.tiew.operationWild.entity.animals.terrestrial.KomodoDragonEntity.class, KomodoDragonAttacks.SECONDARY_2);
        register(net.tiew.operationWild.entity.animals.terrestrial.KomodoDragonEntity.class, KomodoDragonAttacks.ULTIMATE);

        registerCardOrigin(net.tiew.operationWild.entity.animals.terrestrial.RhinocerosEntity.class, 196, 220);
        registerComboMaxTimer(net.tiew.operationWild.entity.animals.terrestrial.RhinocerosEntity.class,
                OWAttacksConstants.Rhinoceros.COMBO_TIME_TO_HIT + 2);
        register(net.tiew.operationWild.entity.animals.terrestrial.RhinocerosEntity.class, RhinocerosAttacks.CHARGE);
        register(net.tiew.operationWild.entity.animals.terrestrial.RhinocerosEntity.class, RhinocerosAttacks.ULTIMATE);

        registerCardOrigin(net.tiew.operationWild.entity.animals.terrestrial.OrangutanEntity.class, 176, 160);
        registerComboMaxTimer(net.tiew.operationWild.entity.animals.terrestrial.OrangutanEntity.class,
                OWAttacksConstants.Orangutan.COMBO_TIME_TO_HIT + 2);
        register(net.tiew.operationWild.entity.animals.terrestrial.OrangutanEntity.class, OrangutanAttacks.GRAB);
        register(net.tiew.operationWild.entity.animals.terrestrial.OrangutanEntity.class, OrangutanAttacks.LEAP);
        register(net.tiew.operationWild.entity.animals.terrestrial.OrangutanEntity.class, OrangutanAttacks.ULTIMATE);

        registerCardOrigin(net.tiew.operationWild.entity.animals.aquatic.WalrusEntity.class, 196, 20);
        registerComboMaxTimer(net.tiew.operationWild.entity.animals.aquatic.WalrusEntity.class,
                OWAttacksConstants.Walrus.COMBO_TIME_TO_HIT + 2);
        register(net.tiew.operationWild.entity.animals.aquatic.WalrusEntity.class, WalrusAttacks.BLUBBER);
        register(net.tiew.operationWild.entity.animals.aquatic.WalrusEntity.class, WalrusAttacks.TUSK_WALL);

        registerCardOrigin(net.tiew.operationWild.entity.animals.aquatic.MantaEntity.class, 196, 40);
        registerComboMaxTimer(net.tiew.operationWild.entity.animals.aquatic.MantaEntity.class,
                OWAttacksConstants.Manta.COMBO_HIT_TICK_1 + 2);
        register(net.tiew.operationWild.entity.animals.aquatic.MantaEntity.class, MantaAttacks.SPIN);
        register(net.tiew.operationWild.entity.animals.aquatic.MantaEntity.class, MantaAttacks.VORTEX);
        registerCardOrigin(net.tiew.operationWild.entity.animals.aquatic.HammerheadSharkEntity.class, 196, 60);
        registerComboMaxTimer(net.tiew.operationWild.entity.animals.aquatic.HammerheadSharkEntity.class,
                OWAttacksConstants.HammerheadShark.COMBO_TIME_TO_HIT + 2);
        register(net.tiew.operationWild.entity.animals.aquatic.HammerheadSharkEntity.class, HammerheadSharkAttacks.CONTRACT);
        register(net.tiew.operationWild.entity.animals.aquatic.HammerheadSharkEntity.class, HammerheadSharkAttacks.FRENZY);
        registerCardOrigin(net.tiew.operationWild.entity.animals.flying.VultureEntity.class, 196, 180);
        registerComboMaxTimer(net.tiew.operationWild.entity.animals.flying.VultureEntity.class,
                OWAttacksConstants.Vulture.COMBO_TIME_TO_HIT + 2);
        register(net.tiew.operationWild.entity.animals.flying.VultureEntity.class, VultureAttacks.GUST);
        register(net.tiew.operationWild.entity.animals.flying.VultureEntity.class, VultureAttacks.ULTIMATE);
        register(net.tiew.operationWild.entity.animals.flying.VultureEntity.class, VultureAttacks.SOAR);

        registerCardOrigin(net.tiew.operationWild.entity.animals.aquatic.OarfishEntity.class, 80, 80);
        registerComboMaxTimer(net.tiew.operationWild.entity.animals.aquatic.OarfishEntity.class,
                OWAttacksConstants.Oarfish.COMBO_TIME_TO_HIT + 2);
        register(net.tiew.operationWild.entity.animals.aquatic.OarfishEntity.class, OarfishAttacks.SECONDARY);
        register(net.tiew.operationWild.entity.animals.aquatic.OarfishEntity.class, OarfishAttacks.ULTIMATE);

        registerCardOrigin(net.tiew.operationWild.entity.animals.terrestrial.SlothEntity.class, 60, 100);
        registerComboMaxTimer(net.tiew.operationWild.entity.animals.terrestrial.SlothEntity.class, OWAttacksConstants.Sloth.COMBO_TIME_TO_HIT + 2);
        register(net.tiew.operationWild.entity.animals.terrestrial.SlothEntity.class, SlothAttacks.MOSS_BALL);
        register(net.tiew.operationWild.entity.animals.terrestrial.SlothEntity.class, SlothAttacks.REWIND);

        registerCardOrigin(net.tiew.operationWild.entity.animals.terrestrial.MoleEntity.class, 80, 120);
        registerComboMaxTimer(net.tiew.operationWild.entity.animals.terrestrial.MoleEntity.class, OWAttacksConstants.Mole.COMBO_TIME_TO_HIT + 2);
        register(net.tiew.operationWild.entity.animals.terrestrial.MoleEntity.class, MoleAttacks.SECONDARY);
        register(net.tiew.operationWild.entity.animals.terrestrial.MoleEntity.class, MoleAttacks.ULTIMATE);

        registerCardOrigin(net.tiew.operationWild.entity.animals.aquatic.JellyfishEntity.class, 60, 140);
        register(net.tiew.operationWild.entity.animals.aquatic.JellyfishEntity.class, JellyfishAttacks.SECONDARY);
        register(net.tiew.operationWild.entity.animals.aquatic.JellyfishEntity.class, JellyfishAttacks.ULTIMATE);

        registerCardOrigin(net.tiew.operationWild.entity.animals.flying.ToucanEntity.class, 80, 160);
        register(net.tiew.operationWild.entity.animals.flying.ToucanEntity.class, ToucanAttacks.LIFT);
        register(net.tiew.operationWild.entity.animals.flying.ToucanEntity.class, ToucanAttacks.SERENADE);

        registerCardOrigin(net.tiew.operationWild.entity.animals.terrestrial.FennecEntity.class, 60, 20);
        register(net.tiew.operationWild.entity.animals.terrestrial.FennecEntity.class, FennecAttacks.POUNCE);
        register(net.tiew.operationWild.entity.animals.terrestrial.FennecEntity.class, FennecAttacks.HEARING);

        registerCardOrigin(net.tiew.operationWild.entity.animals.terrestrial.CassowaryEntity.class, 120, 60);
        registerComboMaxTimer(net.tiew.operationWild.entity.animals.terrestrial.CassowaryEntity.class, OWAttacksConstants.Cassowary.COMBO_CARD_TIMER);
        register(net.tiew.operationWild.entity.animals.terrestrial.CassowaryEntity.class, CassowaryAttacks.SECONDARY);
        register(net.tiew.operationWild.entity.animals.terrestrial.CassowaryEntity.class, CassowaryAttacks.ULTIMATE);

        registerCardOrigin(net.tiew.operationWild.entity.animals.terrestrial.PrayingMantisEntity.class, 100, 200);
        registerComboMaxTimer(net.tiew.operationWild.entity.animals.terrestrial.PrayingMantisEntity.class, OWAttacksConstants.PrayingMantis.COMBO_CARD_TIMER);
        register(net.tiew.operationWild.entity.animals.terrestrial.PrayingMantisEntity.class, PrayingMantisAttacks.SECONDARY);
        register(net.tiew.operationWild.entity.animals.terrestrial.PrayingMantisEntity.class, PrayingMantisAttacks.ULTIMATE);

        registerCardOrigin(net.tiew.operationWild.entity.animals.aquatic.SpiderCrabEntity.class, 0, 316);
        registerComboMaxTimer(net.tiew.operationWild.entity.animals.aquatic.SpiderCrabEntity.class, OWAttacksConstants.SpiderCrab.COMBO_CARD_TIMER);
        register(net.tiew.operationWild.entity.animals.aquatic.SpiderCrabEntity.class, SpiderCrabAttacks.SECONDARY);
        register(net.tiew.operationWild.entity.animals.aquatic.SpiderCrabEntity.class, SpiderCrabAttacks.ULTIMATE);

        registerCardOrigin(net.tiew.operationWild.entity.animals.terrestrial.CentipedeEntity.class, 0, 336);
        registerComboMaxTimer(net.tiew.operationWild.entity.animals.terrestrial.CentipedeEntity.class, OWAttacksConstants.Centipede.COMBO_CARD_TIMER);
        register(net.tiew.operationWild.entity.animals.terrestrial.CentipedeEntity.class, CentipedeAttacks.SECONDARY);
        register(net.tiew.operationWild.entity.animals.terrestrial.CentipedeEntity.class, CentipedeAttacks.ULTIMATE);

        registerCardOrigin(net.tiew.operationWild.entity.animals.terrestrial.EmperorScorpionEntity.class, 0, 356);
        registerComboMaxTimer(net.tiew.operationWild.entity.animals.terrestrial.EmperorScorpionEntity.class, OWAttacksConstants.EmperorScorpion.COMBO_CARD_TIMER);
        register(net.tiew.operationWild.entity.animals.terrestrial.EmperorScorpionEntity.class, EmperorScorpionAttacks.SECONDARY);
        register(net.tiew.operationWild.entity.animals.terrestrial.EmperorScorpionEntity.class, EmperorScorpionAttacks.ULTIMATE);

        registerCardOrigin(net.tiew.operationWild.entity.animals.terrestrial.MooseEntity.class, 0, 396);
        registerComboMaxTimer(net.tiew.operationWild.entity.animals.terrestrial.MooseEntity.class, OWAttacksConstants.Moose.COMBO_CARD_TIMER);
        register(net.tiew.operationWild.entity.animals.terrestrial.MooseEntity.class, MooseAttacks.SECONDARY);
        register(net.tiew.operationWild.entity.animals.terrestrial.MooseEntity.class, MooseAttacks.ULTIMATE);

        registerCardOrigin(net.tiew.operationWild.entity.animals.terrestrial.BuffaloEntity.class, 0, 436);
        registerComboMaxTimer(net.tiew.operationWild.entity.animals.terrestrial.BuffaloEntity.class, OWAttacksConstants.Buffalo.COMBO_CARD_TIMER);
        register(net.tiew.operationWild.entity.animals.terrestrial.BuffaloEntity.class, BuffaloAttacks.SECONDARY);
        register(net.tiew.operationWild.entity.animals.terrestrial.BuffaloEntity.class, BuffaloAttacks.ULTIMATE);

        registerCardOrigin(net.tiew.operationWild.entity.animals.aquatic.GoblinSharkEntity.class, 0, 256);
        registerComboMaxTimer(net.tiew.operationWild.entity.animals.aquatic.GoblinSharkEntity.class, OWAttacksConstants.GoblinShark.COMBO_TIME_TO_HIT + 2);
        register(net.tiew.operationWild.entity.animals.aquatic.GoblinSharkEntity.class, GoblinSharkAttacks.SECONDARY);
        register(net.tiew.operationWild.entity.animals.aquatic.GoblinSharkEntity.class, GoblinSharkAttacks.ULTIMATE);

        registerCardOrigin(net.tiew.operationWild.entity.animals.aquatic.AnglerfishEntity.class, -20, 276);
        register(net.tiew.operationWild.entity.animals.aquatic.AnglerfishEntity.class, AnglerfishAttacks.SECONDARY);
        register(net.tiew.operationWild.entity.animals.aquatic.AnglerfishEntity.class, AnglerfishAttacks.ULTIMATE);

        registerCardOrigin(net.tiew.operationWild.entity.animals.aquatic.BathynomeEntity.class, -20, 296);
        register(net.tiew.operationWild.entity.animals.aquatic.BathynomeEntity.class, BathynomeAttacks.SECONDARY);
        register(net.tiew.operationWild.entity.animals.aquatic.BathynomeEntity.class, BathynomeAttacks.ULTIMATE);

        registerCardOrigin(net.tiew.operationWild.entity.animals.terrestrial.PorcupineEntity.class, -20, 376);
        register(net.tiew.operationWild.entity.animals.terrestrial.PorcupineEntity.class, PorcupineAttacks.SECONDARY);
        register(net.tiew.operationWild.entity.animals.terrestrial.PorcupineEntity.class, PorcupineAttacks.ULTIMATE);

        registerCardOrigin(net.tiew.operationWild.entity.animals.flying.OwlEntity.class, -20, 416);
        register(net.tiew.operationWild.entity.animals.flying.OwlEntity.class, OwlAttacks.SECONDARY);
        register(net.tiew.operationWild.entity.animals.flying.OwlEntity.class, OwlAttacks.ULTIMATE);
    }

    public static List<OWAttack> getAttacks(Class<?> entityClass) {
        return ENTITY_ATTACKS.get(entityClass);
    }

    public static int getComboCardTexX(Class<?> entityClass) {
        return cardOrigin(entityClass)[0];
    }

    public static int getComboCardTexY(Class<?> entityClass) {
        return cardOrigin(entityClass)[1];
    }

    public static int getCardTexX(Class<?> entityClass, OWAttack attack) {
        if (attack.hasCardTexture()) return attack.getCardTexX();
        return getComboCardTexX(entityClass) + (cardIndex(entityClass, attack) + 1) * CARD_SIZE;
    }

    public static int getCardTexY(Class<?> entityClass, OWAttack attack) {
        if (attack.hasCardTexture()) return attack.getCardTexY();
        return getComboCardTexY(entityClass);
    }

    private static int[] cardOrigin(Class<?> entityClass) {
        int[] origin = ENTITY_CARD_ORIGINS.get(entityClass);
        return origin != null ? origin : new int[]{0, 0};
    }

    private static int cardIndex(Class<?> entityClass, OWAttack attack) {
        List<OWAttack> attacks = ENTITY_ATTACKS.get(entityClass);
        return attacks == null ? 0 : Math.max(0, attacks.indexOf(attack));
    }

    public static int getComboMaxTimer(Class<?> entityClass) {
        return ENTITY_COMBO_MAX_TIMERS.getOrDefault(entityClass, 10);
    }

    /** Cartes secondaires (clic droit) déclarées par l'espèce, dans leur ordre d'enregistrement. */
    public static List<OWAttack> getSecondaryAttacks(Class<?> entityClass) {
        List<OWAttack> attacks = ENTITY_ATTACKS.get(entityClass);
        if (attacks == null) return List.of();
        return attacks.stream().filter(a -> a.getKey() == OW_ATTACK_0).toList();
    }

    public static List<OWAttack> getSecondaryAttacks(OWEntity entity) {
        return getSecondaryAttacks(entity.getClass()).stream().filter(a -> a.isAvailableFor(entity)).toList();
    }

    /** Vrai si l'espèce propose plusieurs cartes secondaires, donc si le switch a un sens. */
    public static boolean hasSwitchableSecondary(Class<?> entityClass) {
        return getSecondaryAttacks(entityClass).size() > 1;
    }

    public static boolean hasSwitchableSecondary(OWEntity entity) {
        return getSecondaryAttacks(entity).size() > 1;
    }

    /** Vrai si cette attaque occupe le rang de carte secondaire (clic droit). */
    public static boolean isSecondaryCard(OWAttack attack) {
        return attack.getKey() == OW_ATTACK_0;
    }

    /** Carte secondaire actuellement équipée, ou {@code null} si l'espèce n'en a aucune. */
    public static OWAttack getActiveSecondary(OWEntity entity) {
        List<OWAttack> secondaries = getSecondaryAttacks(entity);
        if (secondaries.isEmpty()) return null;
        return secondaries.get(Math.min(entity.getSecondaryAttackIndex(), secondaries.size() - 1));
    }

    /**
     * Attaques réellement pilotables par cette bête : toutes celles de l'espèce, mais une seule
     * carte secondaire — celle que le joueur a mise en place.
     *
     * <p>L'ordre d'enregistrement est conservé, si bien que le rang d'affichage d'une carte ne
     * bouge pas quand on change de secondaire : seul son dessin change.</p>
     */
    public static List<OWAttack> getActiveAttacks(OWEntity entity) {
        List<OWAttack> registered = ENTITY_ATTACKS.get(entity.getClass());
        if (registered == null) return List.of();
        List<OWAttack> attacks = registered.stream().filter(a -> a.isAvailableFor(entity)).toList();

        List<OWAttack> secondaries = getSecondaryAttacks(entity);
        if (secondaries.size() <= 1) return attacks;

        OWAttack active = getActiveSecondary(entity);
        List<OWAttack> result = new ArrayList<>(attacks.size());
        for (OWAttack attack : attacks) {
            if (secondaries.contains(attack) && attack != active) continue;
            result.add(attack);
        }
        return result;
    }

    public static OWChargedAttack findChargedAttack(OWEntity entity, int button) {
        for (OWAttack attack : getActiveAttacks(entity)) {
            if (attack instanceof OWChargedAttack charged
                    && charged.getKey().getKey().getValue() == button) {
                return charged;
            }
        }
        return null;
    }

    public static OWAttack findInstantAttack(OWEntity entity, int key) {
        for (OWAttack attack : getActiveAttacks(entity)) {
            if (!(attack instanceof OWChargedAttack)
                    && attack.getKey().getKey().getValue() == key) {
                return attack;
            }
        }
        return null;
    }

    public static class TigerAttacks {

        public static final OWAttack SHADOW_STRIKE = new OWAttack(
                SHADOW_STRIKE_ID,
                OW_ATTACK_1,
                100f,
                entity -> ((TigerEntity) entity).activateShadowStrike(),
                OWAttacksConstants.Tiger.SHADOW_STRIKE_COOLDOWN_TICKS
        ).withUnlockCondition(
                entity -> entity instanceof TigerEntity tiger
                        && tiger.getShadowStrikeKillCount() >= OWAttacksConstants.Tiger.SHADOW_STRIKE_KILLS_REQUIRED
        ).withUnlockProgress(
                entity -> entity instanceof TigerEntity tiger
                        ? (float) tiger.getShadowStrikeKillCount() / OWAttacksConstants.Tiger.SHADOW_STRIKE_KILLS_REQUIRED
                        : 0f
        ).withUltimateDuration(OWAttacksConstants.Tiger.SHADOW_STRIKE_DURATION_MS);

        public static final OWChargedAttack JUMP_ATTACK = new OWChargedAttack(
                ATTACK_JUMP_ID,
                OW_ATTACK_0,
                OWAttacksConstants.Tiger.JUMP_ENERGY,
                OWAttacksConstants.Tiger.BOND_COOLDOWN_TICKS,
                OWAttacksConstants.Tiger.BOND_MIN_CHARGE_MS,
                OWAttacksConstants.Tiger.BOND_MAX_CHARGE_MS,
                entity -> ((TigerEntity) entity).startJumpCharge(),
                entity -> ((TigerEntity) entity).cancelJumpCharge(),
                (entity, factor) -> ((TigerEntity) entity).performJumpAttack(factor),
                (entity, factor, dir) -> {
                    if (!(entity instanceof TigerEntity tiger)) return;
                    Vec3 horizontal = new Vec3(dir.x, 0, dir.z);
                    if (horizontal.lengthSqr() > 1.0E-7) horizontal = horizontal.normalize();
                    double range = TigerEntity.bondRange(factor);
                    double distance = range;
                    net.minecraft.world.entity.LivingEntity locked =
                            net.tiew.operationWild.entity.client.render.TigerGhostRenderer.resolveLockedTarget(tiger, range);
                    if (locked != null) {
                        Vec3 toTarget = new Vec3(locked.getX() - tiger.getX(), 0, locked.getZ() - tiger.getZ());
                        if (toTarget.lengthSqr() > 1.0E-4) {
                            double reach = toTarget.length();
                            if (!tiger.canGrabEntity(locked)) {
                                reach = Math.max(1.0, reach - (locked.getBbWidth() + tiger.getBbWidth()) * 0.5);
                            }
                            distance = Math.min(range, reach);
                            horizontal = toTarget.normalize();
                        }
                    }
                    double speed = TigerEntity.bondHorizontalSpeed(distance, factor);
                    double vert = TigerEntity.bondVerticalSpeed(factor);
                    entity.setDeltaMovement(horizontal.x * speed, vert, horizontal.z * speed);
                    entity.hasImpulse = true;
                    tiger.startBondFlight(new Vec3(horizontal.x * speed, 0, horizontal.z * speed), distance);
                    tiger.isLeaping = true;
                    tiger.isPreparing = false;
                    tiger.setPlayerLeaping(true);
                    tiger.playJumpSound();
                    tiger.playJumpParticles();
                    net.tiew.operationWild.entity.client.render.TigerGhostRenderer.clearLock();
                },
                true,
                true
        );

        /**
         * Rugissement Primal — seconde carte secondaire, CHARGÉE (clic droit / OW_ATTACK_0).
         *
         * <p>Deux secondes à se ramasser, puis le cri. Pendant la charge la bête est clouée sur place
         * mais suit encore le regard de son cavalier, comme au Bond Bestial ; pendant le cri elle ne
         * bouge ni ne tourne plus — c'est ce contraste qui donne son poids au moment.</p>
         *
         * <p>Fenêtre de charge sans amplitude ({@code min == max}) : le rugissement ne se dose pas,
         * il part ou il ne part pas. L'anneau de charge se remplit donc exactement à l'instant où le
         * coup devient disponible, et le facteur transmis n'est lu par personne.</p>
         */
        public static final OWChargedAttack PRIMAL_ROAR = new OWChargedAttack(
                PRIMAL_ROAR_ID,
                OW_ATTACK_0,
                OWAttacksConstants.Tiger.PRIMAL_ROAR_ENERGY,
                OWAttacksConstants.Tiger.PRIMAL_ROAR_COOLDOWN_TICKS,
                OWAttacksConstants.Tiger.PRIMAL_ROAR_CHARGE_MS,
                OWAttacksConstants.Tiger.PRIMAL_ROAR_CHARGE_MS,
                entity -> ((TigerEntity) entity).startRoarCharge(),
                entity -> ((TigerEntity) entity).cancelRoarCharge(),
                (entity, factor) -> ((TigerEntity) entity).performPrimalRoar(),
                (entity, factor, dir) -> { },
                false,
                false
        );
    }

    public static class GorillaAttacks {

        public static final OWChargedAttack ROCK_THROW = new OWChargedAttack(
                ROCK_THROW_ID,
                OW_ATTACK_0,
                OWAttacksConstants.Gorilla.ROCK_THROW_ENERGY,
                OWAttacksConstants.Gorilla.SECONDARY_COOLDOWN_TICKS,
                OWAttacksConstants.Gorilla.ROCK_THROW_CHARGE_MIN_MS,
                OWAttacksConstants.Gorilla.ROCK_THROW_CHARGE_MAX_MS,
                entity -> ((GorillaEntity) entity).startRockCharge(),
                entity -> ((GorillaEntity) entity).cancelRockCharge(),
                (entity, factor) -> ((GorillaEntity) entity).performRockThrow(factor),
                (entity, factor, dir) -> { },
                false,
                true
        );

        public static final OWChargedAttack RIDER_LAUNCH = new OWChargedAttack(
                RIDER_LAUNCH_ID,
                OW_ATTACK_0,
                OWAttacksConstants.Gorilla.RIDER_LAUNCH_ENERGY,
                OWAttacksConstants.Gorilla.SECONDARY_COOLDOWN_TICKS,
                OWAttacksConstants.Gorilla.RIDER_LAUNCH_CHARGE_MIN_MS,
                OWAttacksConstants.Gorilla.RIDER_LAUNCH_CHARGE_MAX_MS,
                entity -> ((GorillaEntity) entity).startRiderLaunchCharge(),
                entity -> ((GorillaEntity) entity).cancelRiderLaunchCharge(),
                (entity, factor) -> ((GorillaEntity) entity).performRiderLaunch(factor),
                (entity, factor, dir) -> { },
                false,
                true
        );

        public static final OWAttack CHEST_BEAT = new OWAttack(
                CHEST_BEAT_ID,
                OW_ATTACK_1,
                OWAttacksConstants.Gorilla.CHEST_BEAT_ENERGY,
                entity -> ((GorillaEntity) entity).activateChestBeat(),
                OWAttacksConstants.Gorilla.CHEST_BEAT_COOLDOWN_TICKS
        ).withUnlockCondition(
                entity -> entity instanceof GorillaEntity gorilla
                        && gorilla.getUltimateKillCount() >= OWAttacksConstants.Gorilla.CHEST_BEAT_KILLS_REQUIRED
        ).withUnlockProgress(
                entity -> entity instanceof GorillaEntity gorilla
                        ? (float) gorilla.getUltimateKillCount() / OWAttacksConstants.Gorilla.CHEST_BEAT_KILLS_REQUIRED
                        : 0f
        ).withUnlockCounter(
                entity -> entity instanceof GorillaEntity gorilla ? gorilla.getUltimateKillCount() : 0,
                OWAttacksConstants.Gorilla.CHEST_BEAT_KILLS_REQUIRED
        ).withUltimateDuration(OWAttacksConstants.Gorilla.CHEST_BEAT_DURATION_MS);
    }

    public static class GorillaPassives {

        public static final OWPassive COLD_BLOOD = new OWPassive() {
            @Override
            public Set<Integer> getHighlightEntityIds(OWEntity entity, Level level) {
                return Set.of();
            }

            @Override
            public int highlightColor() {
                return 0x8FB4C8;
            }
        };
    }

    public static class ColossalSquidAttacks {

        public static final OWAttack ABYSSAL_GRAB = new OWAttack(
                ABYSSAL_GRAB_ID,
                OW_ATTACK_0,
                OWAttacksConstants.ColossalSquid.GRAB_ENERGY,
                entity -> ((ColossalSquidEntity) entity).startAbyssalGrab(),
                OWAttacksConstants.ColossalSquid.GRAB_COOLDOWN_TICKS
        );

        /**
         * Maelström — seconde carte de clic droit (switch). Le calamar se dresse, ses tentacules
         * tournoient trois secondes autour de lui : coups répétés et répulsion dans un large rayon.
         */
        public static final OWAttack MAELSTROM = new OWAttack(
                MAELSTROM_ID,
                OW_ATTACK_0,
                OWAttacksConstants.ColossalSquid.MAELSTROM_ENERGY,
                entity -> { },
                OWAttacksConstants.ColossalSquid.GRAB_COOLDOWN_TICKS
        );

        public static final OWAttack INK_FRENZY = new OWAttack(
                INK_FRENZY_ID,
                OW_ATTACK_1,
                OWAttacksConstants.ColossalSquid.INK_ENERGY,
                entity -> ((ColossalSquidEntity) entity).activateInkFrenzy(),
                OWAttacksConstants.ColossalSquid.INK_COOLDOWN_TICKS
        ).withUnlockCondition(
                entity -> entity instanceof ColossalSquidEntity squid
                        && squid.getUltimateKillCount() >= OWAttacksConstants.ColossalSquid.INK_KILLS_REQUIRED
        ).withUnlockProgress(
                entity -> entity instanceof ColossalSquidEntity squid
                        ? (float) squid.getUltimateKillCount() / OWAttacksConstants.ColossalSquid.INK_KILLS_REQUIRED
                        : 0f
        ).withUltimateDuration(OWAttacksConstants.ColossalSquid.INK_DURATION_MS);
    }

    public static class HippopotamusAttacks {

        public static final OWAttack ROLL = new OWAttack(
                HIPPO_ROLL_ID,
                OW_ATTACK_0,
                OWAttacksConstants.Hippopotamus.ROLL_START_ENERGY,
                entity -> ((HippopotamusEntity) entity).toggleRoll(),
                0
        );

        public static final OWAttack RIVER_FURY = new OWAttack(
                RIVER_FURY_ID,
                OW_ATTACK_1,
                OWAttacksConstants.Hippopotamus.FURY_ENERGY,
                entity -> ((HippopotamusEntity) entity).activateRiverFury(),
                OWAttacksConstants.Hippopotamus.FURY_COOLDOWN_TICKS
        ).withUnlockCondition(
                entity -> entity instanceof HippopotamusEntity hippo
                        && hippo.getUltimateKillCount() >= OWAttacksConstants.Hippopotamus.FURY_KILLS_REQUIRED
        ).withUnlockProgress(
                entity -> entity instanceof HippopotamusEntity hippo
                        ? (float) hippo.getUltimateKillCount() / OWAttacksConstants.Hippopotamus.FURY_KILLS_REQUIRED
                        : 0f
        ).withUltimateDuration(OWAttacksConstants.Hippopotamus.FURY_DURATION_MS);
    }

    public static class HippopotamusPassives {

        public static final OWPassive RIVER_SURGE = new OWPassive() {
            @Override
            public Set<Integer> getHighlightEntityIds(OWEntity entity, Level level) {
                return Set.of();
            }

            @Override
            public int highlightColor() {
                return 0x4FA3C7;
            }
        };
    }

    public static class PeacockAttacks {

        public static final OWAttack LIFE_LINK = new OWAttack(
                LIFE_LINK_ID,
                OW_ATTACK_0,
                OWAttacksConstants.Peacock.LINK_START_ENERGY,
                entity -> { },
                0
        );

        public static final OWAttack FEATHER_VOLLEY = new OWAttack(
                FEATHER_VOLLEY_ID,
                OW_ATTACK_0,
                OWAttacksConstants.Peacock.FEATHER_ENERGY,
                entity -> { },
                0
        );

        public static final OWAttack ROYAL_SWEEP = new OWAttack(
                ROYAL_SWEEP_ID,
                OW_ATTACK_1,
                OWAttacksConstants.Peacock.SWEEP_ENERGY,
                entity -> ((PeacockEntity) entity).activateRoyalSweep(),
                OWAttacksConstants.Peacock.SWEEP_COOLDOWN_TICKS
        ).withUnlockCondition(
                entity -> entity instanceof PeacockEntity peacock
                        && peacock.getUltimateKillCount() >= OWAttacksConstants.Peacock.SWEEP_KILLS_REQUIRED
        ).withUnlockProgress(
                entity -> entity instanceof PeacockEntity peacock
                        ? (float) peacock.getUltimateKillCount() / OWAttacksConstants.Peacock.SWEEP_KILLS_REQUIRED
                        : 0f
        ).withUnlockCounter(
                entity -> entity instanceof PeacockEntity peacock ? peacock.getUltimateKillCount() : 0,
                OWAttacksConstants.Peacock.SWEEP_KILLS_REQUIRED
        ).withUltimateDuration(OWAttacksConstants.Peacock.SWEEP_DURATION_MS);
    }

    public static class GiraffeAttacks {

        public static final OWAttack BLESSING = new OWAttack(
                GIRAFFE_BLESSING_ID,
                OW_ATTACK_0,
                OWAttacksConstants.Giraffe.BLESSING_START_ENERGY,
                entity -> { },
                0
        );

        public static final OWAttack SENTINEL = new OWAttack(
                GIRAFFE_SENTINEL_ID,
                OW_ATTACK_1,
                OWAttacksConstants.Giraffe.SENTINEL_ENERGY,
                entity -> ((net.tiew.operationWild.entity.animals.terrestrial.GiraffeEntity) entity).activateSentinel(),
                OWAttacksConstants.Giraffe.SENTINEL_COOLDOWN_TICKS
        ).withUnlockCondition(
                entity -> entity instanceof net.tiew.operationWild.entity.animals.terrestrial.GiraffeEntity giraffe
                        && giraffe.getSentinelCharge() >= OWAttacksConstants.Giraffe.SENTINEL_BLESSINGS_REQUIRED
        ).withUnlockProgress(
                entity -> entity instanceof net.tiew.operationWild.entity.animals.terrestrial.GiraffeEntity giraffe
                        ? (float) giraffe.getSentinelCharge() / OWAttacksConstants.Giraffe.SENTINEL_BLESSINGS_REQUIRED
                        : 0f
        ).withUnlockCounter(
                entity -> entity instanceof net.tiew.operationWild.entity.animals.terrestrial.GiraffeEntity giraffe ? giraffe.getSentinelCharge() : 0,
                OWAttacksConstants.Giraffe.SENTINEL_BLESSINGS_REQUIRED
        ).withUltimateDuration(OWAttacksConstants.Giraffe.SENTINEL_DURATION_MS);
    }

    public static class KomodoDragonAttacks {

        public static final OWAttack ACID_SPIT = new OWAttack(
                KOMODO_ACID_SPIT_ID,
                OW_ATTACK_0,
                OWAttacksConstants.KomodoDragon.ACID_ENERGY,
                entity -> { },
                0
        );

        public static final OWAttack SECONDARY_2 = new OWAttack(
                KOMODO_SECONDARY_2_ID,
                OW_ATTACK_0,
                0,
                entity -> { },
                0
        );

        public static final OWAttack ULTIMATE = new OWAttack(
                KOMODO_ULTIMATE_ID,
                OW_ATTACK_1,
                0,
                entity -> { },
                OWAttacksConstants.KomodoDragon.ERUPTION_COOLDOWN_TICKS
        ).withUnlockCondition(entity -> entity instanceof net.tiew.operationWild.entity.animals.terrestrial.KomodoDragonEntity komodo
                        && komodo.getUltimateKillCount() >= OWAttacksConstants.KomodoDragon.ERUPTION_KILLS_REQUIRED)
                .withUnlockProgress(entity -> entity instanceof net.tiew.operationWild.entity.animals.terrestrial.KomodoDragonEntity komodo
                        ? Math.min(1f, (float) komodo.getUltimateKillCount() / OWAttacksConstants.KomodoDragon.ERUPTION_KILLS_REQUIRED) : 0f)
                .withUnlockCounter(entity -> entity instanceof net.tiew.operationWild.entity.animals.terrestrial.KomodoDragonEntity komodo
                        ? komodo.getUltimateKillCount() : 0, OWAttacksConstants.KomodoDragon.ERUPTION_KILLS_REQUIRED)
                .withUltimateDuration(OWAttacksConstants.KomodoDragon.ERUPTION_DURATION_MS);
    }

    public static class CassowaryAttacks {

        public static final OWAttack SECONDARY = new OWAttack(
                CASSOWARY_SECONDARY_ID,
                OW_ATTACK_0,
                0,
                entity -> { },
                0
        );

        public static final OWAttack ULTIMATE = new OWAttack(
                CASSOWARY_ULTIMATE_ID,
                OW_ATTACK_1,
                0,
                entity -> { },
                0
        ).withUnlockCondition(entity -> false)
                .withUnlockProgress(entity -> 0f);
    }

    public static class PrayingMantisAttacks {

        public static final OWAttack SECONDARY = new OWAttack(
                PRAYING_MANTIS_SECONDARY_ID,
                OW_ATTACK_0,
                0,
                entity -> { },
                0
        );

        public static final OWAttack ULTIMATE = new OWAttack(
                PRAYING_MANTIS_ULTIMATE_ID,
                OW_ATTACK_1,
                0,
                entity -> { },
                0
        ).withUnlockCondition(entity -> false)
                .withUnlockProgress(entity -> 0f);
    }

    public static class SpiderCrabAttacks {

        public static final OWAttack SECONDARY = new OWAttack(
                SPIDER_CRAB_SECONDARY_ID,
                OW_ATTACK_0,
                0,
                entity -> { },
                0
        );

        public static final OWAttack ULTIMATE = new OWAttack(
                SPIDER_CRAB_ULTIMATE_ID,
                OW_ATTACK_1,
                0,
                entity -> { },
                0
        ).withUnlockCondition(entity -> false)
                .withUnlockProgress(entity -> 0f);
    }

    public static class CentipedeAttacks {

        public static final OWAttack SECONDARY = new OWAttack(
                CENTIPEDE_SECONDARY_ID,
                OW_ATTACK_0,
                0,
                entity -> { },
                0
        );

        public static final OWAttack ULTIMATE = new OWAttack(
                CENTIPEDE_ULTIMATE_ID,
                OW_ATTACK_1,
                0,
                entity -> { },
                0
        ).withUnlockCondition(entity -> false)
                .withUnlockProgress(entity -> 0f);
    }

    public static class EmperorScorpionAttacks {

        public static final OWAttack SECONDARY = new OWAttack(
                EMPEROR_SCORPION_SECONDARY_ID,
                OW_ATTACK_0,
                0,
                entity -> { },
                0
        );

        public static final OWAttack ULTIMATE = new OWAttack(
                EMPEROR_SCORPION_ULTIMATE_ID,
                OW_ATTACK_1,
                0,
                entity -> { },
                0
        ).withUnlockCondition(entity -> false)
                .withUnlockProgress(entity -> 0f);
    }

    public static class MooseAttacks {

        public static final OWAttack SECONDARY = new OWAttack(
                MOOSE_SECONDARY_ID,
                OW_ATTACK_0,
                0,
                entity -> { },
                0
        );

        public static final OWAttack ULTIMATE = new OWAttack(
                MOOSE_ULTIMATE_ID,
                OW_ATTACK_1,
                0,
                entity -> { },
                0
        ).withUnlockCondition(entity -> false)
                .withUnlockProgress(entity -> 0f);
    }

    public static class BuffaloAttacks {

        public static final OWAttack SECONDARY = new OWAttack(
                BUFFALO_SECONDARY_ID,
                OW_ATTACK_0,
                0,
                entity -> { },
                0
        );

        public static final OWAttack ULTIMATE = new OWAttack(
                BUFFALO_ULTIMATE_ID,
                OW_ATTACK_1,
                0,
                entity -> { },
                0
        ).withUnlockCondition(entity -> false)
                .withUnlockProgress(entity -> 0f);
    }

    public static class GoblinSharkAttacks {

        public static final OWAttack SECONDARY = new OWAttack(
                GOBLIN_SHARK_SECONDARY_ID,
                OW_ATTACK_0,
                0,
                entity -> { },
                0
        );

        public static final OWAttack ULTIMATE = new OWAttack(
                GOBLIN_SHARK_ULTIMATE_ID,
                OW_ATTACK_1,
                0,
                entity -> { },
                0
        ).withUnlockCondition(entity -> false)
                .withUnlockProgress(entity -> 0f);
    }

    public static class PorcupineAttacks {

        public static final OWAttack SECONDARY = new OWAttack(
                PORCUPINE_SECONDARY_ID,
                OW_ATTACK_0,
                0,
                entity -> { },
                0
        );

        public static final OWAttack ULTIMATE = new OWAttack(
                PORCUPINE_ULTIMATE_ID,
                OW_ATTACK_1,
                0,
                entity -> { },
                0
        ).withUnlockCondition(entity -> false)
                .withUnlockProgress(entity -> 0f);
    }

    public static class OwlAttacks {

        public static final OWAttack SECONDARY = new OWAttack(
                OWL_SECONDARY_ID,
                OW_ATTACK_0,
                0,
                entity -> { },
                0
        );

        public static final OWAttack ULTIMATE = new OWAttack(
                OWL_ULTIMATE_ID,
                OW_ATTACK_1,
                0,
                entity -> { },
                0
        ).withUnlockCondition(entity -> false)
                .withUnlockProgress(entity -> 0f);
    }

    public static class AnglerfishAttacks {

        public static final OWAttack SECONDARY = new OWAttack(
                ANGLERFISH_SECONDARY_ID,
                OW_ATTACK_0,
                0,
                entity -> { },
                0
        );

        public static final OWAttack ULTIMATE = new OWAttack(
                ANGLERFISH_ULTIMATE_ID,
                OW_ATTACK_1,
                0,
                entity -> { },
                0
        ).withUnlockCondition(entity -> false)
                .withUnlockProgress(entity -> 0f);
    }

    public static class BathynomeAttacks {

        public static final OWAttack SECONDARY = new OWAttack(
                BATHYNOME_SECONDARY_ID,
                OW_ATTACK_0,
                0,
                entity -> { },
                0
        );

        public static final OWAttack ULTIMATE = new OWAttack(
                BATHYNOME_ULTIMATE_ID,
                OW_ATTACK_1,
                0,
                entity -> { },
                0
        ).withUnlockCondition(entity -> false)
                .withUnlockProgress(entity -> 0f);
    }

    public static class RhinocerosAttacks {

        public static final OWAttack CHARGE = new OWAttack(
                RHINO_CHARGE_ID,
                OW_ATTACK_0,
                OWAttacksConstants.Rhinoceros.CHARGE_ENERGY,
                entity -> { },
                0
        );

        public static final OWAttack ULTIMATE = new OWAttack(
                RHINO_ULTIMATE_ID,
                OW_ATTACK_1,
                0,
                entity -> { },
                OWAttacksConstants.Rhinoceros.THUNDER_COOLDOWN_TICKS
        ).withUnlockCondition(entity -> entity instanceof net.tiew.operationWild.entity.animals.terrestrial.RhinocerosEntity rhino
                        && rhino.getUltimateKillCount() >= OWAttacksConstants.Rhinoceros.THUNDER_KILLS_REQUIRED)
                .withUnlockProgress(entity -> entity instanceof net.tiew.operationWild.entity.animals.terrestrial.RhinocerosEntity rhino
                        ? Math.min(1f, (float) rhino.getUltimateKillCount() / OWAttacksConstants.Rhinoceros.THUNDER_KILLS_REQUIRED) : 0f)
                .withUnlockCounter(entity -> entity instanceof net.tiew.operationWild.entity.animals.terrestrial.RhinocerosEntity rhino
                        ? rhino.getUltimateKillCount() : 0, OWAttacksConstants.Rhinoceros.THUNDER_KILLS_REQUIRED)
                .withUltimateDuration(OWAttacksConstants.Rhinoceros.THUNDER_DURATION_MS);
    }

    public static class WalrusAttacks {

        public static final OWAttack BLUBBER = new OWAttack(
                WALRUS_BLUBBER_ID,
                OW_ATTACK_0,
                OWAttacksConstants.Walrus.BLUBBER_ENERGY,
                entity -> { },
                0
        );

        public static final OWAttack TUSK_WALL = new OWAttack(
                WALRUS_WALL_ID,
                OW_ATTACK_1,
                OWAttacksConstants.Walrus.WALL_ENERGY,
                entity -> ((net.tiew.operationWild.entity.animals.aquatic.WalrusEntity) entity).activateTuskWall(),
                OWAttacksConstants.Walrus.WALL_COOLDOWN_TICKS
        ).withUnlockCondition(
                entity -> entity instanceof net.tiew.operationWild.entity.animals.aquatic.WalrusEntity walrus
                        && (walrus.isWallActive() || walrus.getUltimateKillCount() >= OWAttacksConstants.Walrus.WALL_KILLS_REQUIRED)
        ).withUnlockProgress(
                entity -> entity instanceof net.tiew.operationWild.entity.animals.aquatic.WalrusEntity walrus
                        ? (float) walrus.getUltimateKillCount() / OWAttacksConstants.Walrus.WALL_KILLS_REQUIRED
                        : 0f
        ).withUltimateDuration(OWAttacksConstants.Walrus.WALL_DURATION_MS);
    }

    public static class HammerheadSharkAttacks {

        public static final OWAttack CONTRACT = new OWAttack(
                HAMMERHEAD_CONTRACT_ID,
                OW_ATTACK_0,
                OWAttacksConstants.HammerheadShark.CONTRACT_ENERGY,
                entity -> { },
                0
        );

        public static final OWAttack FRENZY = new OWAttack(
                HAMMERHEAD_FRENZY_ID,
                OW_ATTACK_1,
                OWAttacksConstants.HammerheadShark.FRENZY_ENERGY,
                entity -> ((net.tiew.operationWild.entity.animals.aquatic.HammerheadSharkEntity) entity).activateFrenzy(),
                OWAttacksConstants.HammerheadShark.FRENZY_COOLDOWN_TICKS
        ).withUnlockCondition(
                entity -> entity instanceof net.tiew.operationWild.entity.animals.aquatic.HammerheadSharkEntity shark
                        && (shark.isFrenzied() || shark.getBountyPoints() > 0)
        ).withUnlockProgress(
                entity -> entity instanceof net.tiew.operationWild.entity.animals.aquatic.HammerheadSharkEntity shark
                        ? (float) shark.getBountyPoints() / OWAttacksConstants.HammerheadShark.FRENZY_MAX_POINTS
                        : 0f
        );
    }

    public static class MantaAttacks {

        public static final OWAttack SPIN = new OWAttack(
                MANTA_SPIN_ID,
                OW_ATTACK_0,
                OWAttacksConstants.Manta.SPIN_ENERGY,
                entity -> { },
                0
        );

        public static final OWAttack VORTEX = new OWAttack(
                MANTA_VORTEX_ID,
                OW_ATTACK_1,
                OWAttacksConstants.Manta.VORTEX_ENERGY,
                entity -> ((net.tiew.operationWild.entity.animals.aquatic.MantaEntity) entity).activateVortex(),
                OWAttacksConstants.Manta.VORTEX_COOLDOWN_TICKS
        ).withUnlockCondition(
                entity -> entity instanceof net.tiew.operationWild.entity.animals.aquatic.MantaEntity manta
                        && (manta.isVortexActive() || manta.getUltimateKillCount() >= OWAttacksConstants.Manta.VORTEX_KILLS_REQUIRED)
        ).withUnlockProgress(
                entity -> entity instanceof net.tiew.operationWild.entity.animals.aquatic.MantaEntity manta
                        ? (float) manta.getUltimateKillCount() / OWAttacksConstants.Manta.VORTEX_KILLS_REQUIRED
                        : 0f
        ).withUltimateDuration(OWAttacksConstants.Manta.VORTEX_DURATION_MS);
    }

    public static class VultureAttacks {

        public static final OWAttack SOAR = new OWAttack(
                VULTURE_SOAR_ID,
                OW_ATTACK_0,
                0,
                entity -> { },
                0
        ).withCardTexture(216, 180)
                .withAvailability(OWAttacksHandler::isPerchedVulture);

        public static final OWAttack GUST = new OWAttack(
                VULTURE_GUST_ID,
                OW_ATTACK_0,
                OWAttacksConstants.Vulture.GUST_ENERGY,
                entity -> { },
                0
        ).withAvailability(entity -> !isPerchedVulture(entity));

        public static final OWAttack ULTIMATE = new OWAttack(
                VULTURE_ULTIMATE_ID,
                OW_ATTACK_1,
                0,
                entity -> { },
                0
        ).withUnlockCondition(entity -> false)
                .withUnlockProgress(entity -> 0f)
                .withAvailability(entity -> !isPerchedVulture(entity));
    }

    private static boolean isPerchedVulture(OWEntity entity) {
        return entity instanceof net.tiew.operationWild.entity.animals.flying.VultureEntity vulture && vulture.isCarried();
    }

    public static class SlothAttacks {

        public static final OWAttack MOSS_BALL = new OWAttack(
                SLOTH_MOSS_BALL_ID,
                OW_ATTACK_0,
                OWAttacksConstants.Sloth.MOSS_ENERGY,
                entity -> { },
                OWAttacksConstants.Sloth.MOSS_COOLDOWN_TICKS
        );

        public static final OWAttack REWIND = new OWAttack(
                SLOTH_REWIND_ID,
                OW_ATTACK_1,
                OWAttacksConstants.Sloth.REWIND_ENERGY,
                entity -> { },
                OWAttacksConstants.Sloth.REWIND_COOLDOWN_TICKS
        ).withUnlockCondition(
                entity -> entity instanceof net.tiew.operationWild.entity.animals.terrestrial.SlothEntity sloth
                        && sloth.isCarried() && sloth.getMossHits() >= OWAttacksConstants.Sloth.REWIND_HITS_REQUIRED
        ).withUnlockProgress(
                entity -> entity instanceof net.tiew.operationWild.entity.animals.terrestrial.SlothEntity sloth
                        ? Math.min(1f, (float) sloth.getMossHits() / OWAttacksConstants.Sloth.REWIND_HITS_REQUIRED)
                        : 0f
        ).withUnlockCounter(
                entity -> entity instanceof net.tiew.operationWild.entity.animals.terrestrial.SlothEntity sloth ? sloth.getMossHits() : 0,
                OWAttacksConstants.Sloth.REWIND_HITS_REQUIRED
        ).withUltimateDuration(OWAttacksConstants.Sloth.REWIND_DURATION_MS);
    }

    public static class MoleAttacks {

        public static final OWAttack SECONDARY = new OWAttack(
                MOLE_SECONDARY_ID,
                OW_ATTACK_0,
                OWAttacksConstants.Mole.TOSS_ENERGY,
                entity -> { },
                OWAttacksConstants.Mole.TOSS_COOLDOWN_TICKS
        );

        public static final OWAttack ULTIMATE = new OWAttack(
                MOLE_ULTIMATE_ID,
                OW_ATTACK_1,
                0,
                entity -> { },
                0
        ).withUnlockCondition(entity -> entity instanceof net.tiew.operationWild.entity.animals.terrestrial.MoleEntity mole
                        && mole.getUltimateKillCount() >= net.tiew.operationWild.entity.animals.terrestrial.MoleEntity.ULTIMATE_KILLS_REQUIRED)
                .withUnlockProgress(entity -> entity instanceof net.tiew.operationWild.entity.animals.terrestrial.MoleEntity mole
                        ? Math.min(1f, (float) mole.getUltimateKillCount() / net.tiew.operationWild.entity.animals.terrestrial.MoleEntity.ULTIMATE_KILLS_REQUIRED) : 0f)
                .withUltimateDuration(OWAttacksConstants.Mole.MOUNDS_DURATION_MS);
    }

    public static class FennecAttacks {

        public static final OWAttack POUNCE = new OWAttack(
                FENNEC_POUNCE_ID,
                OW_ATTACK_0,
                OWAttacksConstants.Fennec.POUNCE_ENERGY,
                entity -> { },
                OWAttacksConstants.Fennec.POUNCE_COOLDOWN_TICKS
        );

        public static final OWAttack HEARING = new OWAttack(
                FENNEC_HEARING_ID,
                OW_ATTACK_1,
                OWAttacksConstants.Fennec.HEARING_ENERGY,
                entity -> { },
                OWAttacksConstants.Fennec.HEARING_COOLDOWN_TICKS
        ).withUnlockCondition(entity -> true)
                .withUltimateDuration(OWAttacksConstants.Fennec.HEARING_DURATION_MS);
    }

    public static class OrangutanAttacks {

        public static final OWAttack GRAB = new OWAttack(
                ORANGUTAN_GRAB_ID,
                OW_ATTACK_0,
                OWAttacksConstants.Orangutan.GRAB_ENERGY,
                entity -> { },
                OWAttacksConstants.Orangutan.GRAB_COOLDOWN_TICKS
        );

        public static final OWAttack LEAP = new OWAttack(
                ORANGUTAN_LEAP_ID,
                OW_ATTACK_0,
                OWAttacksConstants.Orangutan.LEAP_ENERGY,
                entity -> { },
                OWAttacksConstants.Orangutan.LEAP_COOLDOWN_TICKS
        );

        public static final OWAttack ULTIMATE = new OWAttack(
                ORANGUTAN_ULTIMATE_ID,
                OW_ATTACK_1,
                0,
                entity -> { },
                0
        ).withUnlockCondition(entity -> false)
                .withUnlockProgress(entity -> 0f);
    }

    public static class OarfishAttacks {

        public static final OWAttack SECONDARY = new OWAttack(
                OARFISH_SECONDARY_ID,
                OW_ATTACK_0,
                OWAttacksConstants.Oarfish.COIL_ENERGY,
                entity -> { },
                0
        );

        public static final OWAttack ULTIMATE = new OWAttack(
                OARFISH_ULTIMATE_ID,
                OW_ATTACK_1,
                0,
                entity -> { },
                OWAttacksConstants.Oarfish.TSUNAMI_COOLDOWN_TICKS
        ).withUnlockCondition(entity -> entity instanceof net.tiew.operationWild.entity.animals.aquatic.OarfishEntity oarfish
                        && oarfish.getUltimateKillCount() >= net.tiew.operationWild.entity.animals.aquatic.OarfishEntity.ULTIMATE_KILLS_REQUIRED)
                .withUnlockProgress(entity -> entity instanceof net.tiew.operationWild.entity.animals.aquatic.OarfishEntity oarfish
                        ? Math.min(1f, (float) oarfish.getUltimateKillCount() / net.tiew.operationWild.entity.animals.aquatic.OarfishEntity.ULTIMATE_KILLS_REQUIRED) : 0f)
                .withUnlockCounter(entity -> entity instanceof net.tiew.operationWild.entity.animals.aquatic.OarfishEntity oarfish
                        ? oarfish.getUltimateKillCount() : 0, net.tiew.operationWild.entity.animals.aquatic.OarfishEntity.ULTIMATE_KILLS_REQUIRED)
                .withUltimateDuration((OWAttacksConstants.Oarfish.TSUNAMI_CAST_TICK + OWAttacksConstants.Oarfish.WAVE_LIFETIME_TICKS) * 50L);
    }

    public static class JellyfishAttacks {

        public static final OWAttack SECONDARY = new OWAttack(
                JELLYFISH_SECONDARY_ID,
                OW_ATTACK_0,
                0,
                entity -> { },
                0
        );

        public static final OWAttack ULTIMATE = new OWAttack(
                JELLYFISH_ULTIMATE_ID,
                OW_ATTACK_1,
                0,
                entity -> { },
                0
        ).withUnlockCondition(entity -> entity instanceof net.tiew.operationWild.entity.animals.aquatic.JellyfishEntity jellyfish
                        && jellyfish.getUltimateKillCount() >= net.tiew.operationWild.entity.animals.aquatic.JellyfishEntity.ULTIMATE_KILLS_REQUIRED)
                .withUnlockProgress(entity -> entity instanceof net.tiew.operationWild.entity.animals.aquatic.JellyfishEntity jellyfish
                        ? Math.min(1f, (float) jellyfish.getUltimateKillCount() / net.tiew.operationWild.entity.animals.aquatic.JellyfishEntity.ULTIMATE_KILLS_REQUIRED) : 0f)
                .withUnlockCounter(entity -> entity instanceof net.tiew.operationWild.entity.animals.aquatic.JellyfishEntity jellyfish
                        ? jellyfish.getUltimateKillCount() : 0, net.tiew.operationWild.entity.animals.aquatic.JellyfishEntity.ULTIMATE_KILLS_REQUIRED);
    }

    public static class ToucanAttacks {

        public static final OWAttack LIFT = new OWAttack(
                TOUCAN_LIFT_ID,
                OW_ATTACK_0,
                OWAttacksConstants.Toucan.LIFT_ENERGY,
                entity -> { },
                OWAttacksConstants.Toucan.LIFT_COOLDOWN_TICKS
        );

        public static final OWAttack SERENADE = new OWAttack(
                TOUCAN_SERENADE_ID,
                OW_ATTACK_1,
                OWAttacksConstants.Toucan.SERENADE_ENERGY,
                entity -> { },
                OWAttacksConstants.Toucan.SERENADE_COOLDOWN_TICKS
        ).withUnlockCondition(entity -> true)
                .withUltimateDuration(OWAttacksConstants.Toucan.SERENADE_DURATION_MS);
    }

    public static class WhaleAttacks {

        public static final OWAttack SECONDARY = new OWAttack(
                WHALE_SECONDARY_ID,
                OW_ATTACK_0,
                OWAttacksConstants.Whale.SIPHON_ENERGY,
                entity -> { },
                0
        );

        public static final OWAttack ULTIMATE = new OWAttack(
                WHALE_ULTIMATE_ID,
                OW_ATTACK_1,
                0,
                entity -> { },
                OWAttacksConstants.Whale.VOYAGE_COOLDOWN_TICKS
        ).withUnlockCondition(entity -> entity instanceof net.tiew.operationWild.entity.animals.aquatic.WhaleEntity whale && whale.isTame())
                .withUnlockProgress(entity -> 1f);
    }

    public static class CondorAttacks {

        public static final OWAttack TALONS = new OWAttack(
                CONDOR_TALONS_ID,
                OW_ATTACK_0,
                OWAttacksConstants.Condor.TALON_ENERGY,
                entity -> { },
                0
        );

        public static final OWAttack WIND_BLAST = new OWAttack(
                CONDOR_WIND_ID,
                OW_ATTACK_0,
                OWAttacksConstants.Condor.WIND_ENERGY,
                entity -> { },
                0
        );

        public static final OWAttack STORM = new OWAttack(
                CONDOR_STORM_ID,
                OW_ATTACK_1,
                0,
                entity -> { },
                OWAttacksConstants.Condor.DIVE_COOLDOWN_TICKS
        ).withUnlockCondition(entity -> entity instanceof CondorEntity condor
                        && condor.getUltimateKillCount() >= OWAttacksConstants.Condor.DIVE_KILLS_REQUIRED)
                .withUnlockProgress(entity -> entity instanceof CondorEntity condor
                        ? Math.min(1f, (float) condor.getUltimateKillCount() / OWAttacksConstants.Condor.DIVE_KILLS_REQUIRED) : 0f)
                .withUnlockCounter(entity -> entity instanceof CondorEntity condor
                        ? condor.getUltimateKillCount() : 0, OWAttacksConstants.Condor.DIVE_KILLS_REQUIRED);
    }

    public static class LionAttacks {

        public static final OWChargedAttack CLAN_CALL = new OWChargedAttack(
                CLAN_CALL_ID,
                OW_ATTACK_0,
                OWAttacksConstants.Lion.CLAN_CALL_ENERGY,
                OWAttacksConstants.Lion.CLAN_CALL_COOLDOWN_TICKS,
                0L,
                50L,
                entity -> { },
                entity -> { },
                (entity, factor) -> ((LionEntity) entity).performClanCall(),
                (entity, factor, dir) -> { },
                false,
                false
        ).withCanUsePredicate(entity -> entity instanceof LionEntity lion && lion.hasCallableClanmates())
                .withAvailability(entity -> entity instanceof LionEntity lion && lion.isMale());

        public static final OWAttack HUNTING_LEAP = new OWAttack(
                HUNTING_LEAP_ID,
                OW_ATTACK_0,
                OWAttacksConstants.Lion.LEAP_ENERGY,
                entity -> { },
                0
        )
                .withAvailability(entity -> entity instanceof LionEntity lion && !lion.isMale());

        public static final OWAttack DOMINATION_ROAR = new OWAttack(
                DOMINATION_ROAR_ID,
                OW_ATTACK_1,
                OWAttacksConstants.Lion.ROAR_ENERGY,
                entity -> ((LionEntity) entity).activateDominationRoar(),
                OWAttacksConstants.Lion.ROAR_COOLDOWN_TICKS
        ).withUnlockCondition(
                entity -> entity instanceof LionEntity lion
                        && lion.getUltimateKillCount() >= OWAttacksConstants.Lion.ROAR_KILLS_REQUIRED
        ).withUnlockProgress(
                entity -> entity instanceof LionEntity lion
                        ? (float) lion.getUltimateKillCount() / OWAttacksConstants.Lion.ROAR_KILLS_REQUIRED
                        : 0f
        ).withUnlockCounter(
                entity -> entity instanceof LionEntity lion ? lion.getUltimateKillCount() : 0,
                OWAttacksConstants.Lion.ROAR_KILLS_REQUIRED
        ).withUltimateDuration(OWAttacksConstants.Lion.ROAR_BUFF_MS)
                .withAvailability(entity -> entity instanceof LionEntity lion && lion.isMale());

        public static final OWAttack DISTRESS_CALL = new OWAttack(
                DISTRESS_CALL_ID,
                OW_ATTACK_1,
                OWAttacksConstants.Lion.DISTRESS_ENERGY,
                entity -> ((LionEntity) entity).activateDistressCall(),
                OWAttacksConstants.Lion.DISTRESS_COOLDOWN_TICKS
        ).withUnlockCondition(
                entity -> entity instanceof LionEntity lion
                        && lion.getUltimateKillCount() >= OWAttacksConstants.Lion.DISTRESS_KILLS_REQUIRED
        ).withUnlockProgress(
                entity -> entity instanceof LionEntity lion
                        ? (float) lion.getUltimateKillCount() / OWAttacksConstants.Lion.DISTRESS_KILLS_REQUIRED
                        : 0f
        ).withUnlockCounter(
                entity -> entity instanceof LionEntity lion ? lion.getUltimateKillCount() : 0,
                OWAttacksConstants.Lion.DISTRESS_KILLS_REQUIRED
        ).withUltimateDuration(OWAttacksConstants.Lion.GUARD_MS)
                .withAvailability(entity -> entity instanceof LionEntity lion && !lion.isMale());
    }

    public static class LionPassives {

        public static final OWPassive PRIDE_BOND = new OWPassive() {
            @Override
            public Set<Integer> getHighlightEntityIds(OWEntity entity, Level level) {
                return Set.of();
            }

            @Override
            public int highlightColor() {
                return 0xE8B04A;
            }
        };
    }

    public static class RedPandaAttacks {

        public static final OWAttack HEAL_SNACK = new OWAttack(
                HEAL_SNACK_ID,
                OW_ATTACK_0,
                OWAttacksConstants.RedPanda.HEAL_SNACK_ENERGY,
                entity -> ((RedPandaEntity) entity).throwHealSnack(),
                OWAttacksConstants.RedPanda.HEAL_SNACK_COOLDOWN_TICKS
        );

        /**
         * Aura de Vie — ultime sans condition de déblocage.
         *
         * <p>Les autres ultimes s'arment sur cinq victimes ; un soigneur qui n'inflige aucun dégât
         * n'en réunirait jamais une seule. La condition est donc toujours vraie — ce qui garde à la
         * carte son statut d'ultime, sa bordure dorée et sa jauge de drain — et c'est le temps de
         * recharge, une minute et demie contre une minute ailleurs, qui en règle la fréquence.</p>
         */
        public static final OWAttack FEAST = new OWAttack(
                FEAST_ID,
                OW_ATTACK_1,
                OWAttacksConstants.RedPanda.FEAST_ENERGY,
                entity -> ((RedPandaEntity) entity).activateFeast(),
                OWAttacksConstants.RedPanda.FEAST_COOLDOWN_TICKS
        ).withUnlockCondition(
                entity -> entity instanceof RedPandaEntity panda
                        && panda.getFeastCharge() >= OWAttacksConstants.RedPanda.FEAST_SNACKS_REQUIRED
        ).withUnlockProgress(
                entity -> entity instanceof RedPandaEntity panda
                        ? (float) panda.getFeastCharge() / OWAttacksConstants.RedPanda.FEAST_SNACKS_REQUIRED
                        : 0f
        ).withUnlockCounter(
                entity -> entity instanceof RedPandaEntity panda ? panda.getFeastOvercharge() : 0,
                OWAttacksConstants.RedPanda.FEAST_OVERCHARGE_MAX
        ).withUltimateDuration(OWAttacksConstants.RedPanda.FEAST_DURATION_MS);
    }

    public static class ChameleonAttacks {

        public static final OWAttack TONGUE_VINE = new OWAttack(
                TONGUE_VINE_ID,
                OW_ATTACK_0,
                OWAttacksConstants.Chameleon.TONGUE_ENERGY,
                entity -> ((ChameleonEntity) entity).useTongue(),
                OWAttacksConstants.Chameleon.TONGUE_COOLDOWN_TICKS
        );

        public static final OWAttack MIMICRY = new OWAttack(
                MIMICRY_ID,
                OW_ATTACK_1,
                OWAttacksConstants.Chameleon.MIMICRY_ENERGY,
                entity -> ((ChameleonEntity) entity).activateMimicry(),
                OWAttacksConstants.Chameleon.MIMICRY_COOLDOWN_TICKS
        ).withUnlockCondition(entity -> true)
                .withUltimateDuration(OWAttacksConstants.Chameleon.MIMICRY_DURATION_MS);
    }

    public static class TarantulaAttacks {

        public static final OWAttack WEB_GRAPPLE = new OWAttack(
                WEB_GRAPPLE_ID,
                OW_ATTACK_0,
                OWAttacksConstants.Tarantula.WEB_ENERGY,
                entity -> ((TarantulaEntity) entity).useWeb(),
                OWAttacksConstants.Tarantula.WEB_COOLDOWN_TICKS
        );

        public static final OWAttack HAIR_STORM = new OWAttack(
                OWAttackIds.TARANTULA_HAIR_STORM,
                OW_ATTACK_1,
                0,
                entity -> { },
                OWAttacksConstants.Tarantula.HAIR_COOLDOWN_TICKS
        ).withUnlockCondition(entity -> entity instanceof TarantulaEntity tarantula && tarantula.isHairStormArmed())
                .withUnlockProgress(entity -> entity instanceof TarantulaEntity tarantula
                        ? Math.min(1f, (float) tarantula.getHairCharge() / OWAttacksConstants.Tarantula.HAIR_HITS_REQUIRED) : 0f)
                .withUnlockCounter(entity -> entity instanceof TarantulaEntity tarantula ? tarantula.getHairCharge() : 0,
                        OWAttacksConstants.Tarantula.HAIR_HITS_REQUIRED);
    }

    public static class ChameleonPassives {

        public static final OWPassive WATCHFUL_TONGUE = new OWPassive() {
            @Override
            public Set<Integer> getHighlightEntityIds(OWEntity entity, Level level) {
                return Set.of();
            }

            @Override
            public int highlightColor() {
                return 0x92A846;
            }
        };
    }

    public static class RedPandaPassives {

        /**
         * Sens Vital — le seul passif du mod qui ne surligne rien.
         *
         * <p>Il ne désigne pas des cibles à travers les murs comme le Sens du Prédateur : il rend
         * lisible la vie de ce qui est déjà en vue. Le rendu vit donc dans son propre passage
         * ({@code ClientEvents.renderRedPandaVitalSense}) et la liste de surlignage reste vide ; le
         * passif n'est enregistré ici que pour figurer là où le mod énumère les passifs d'espèce.</p>
         */
        public static final OWPassive VITAL_SENSE = new OWPassive() {
            @Override
            public Set<Integer> getHighlightEntityIds(OWEntity entity, Level level) {
                return Set.of();
            }

            @Override
            public int highlightColor() {
                return 0xFF5A5A;
            }
        };
    }

    public static class KodiakAttacks {

        public static final OWChargedAttack PAW_SLAM = new OWChargedAttack(
                PAW_SLAM_ID,
                OW_ATTACK_0,
                100f,
                OWAttacksConstants.Kodiak.PAW_SLAM_COOLDOWN_TICKS,
                OWAttacksConstants.Kodiak.PAW_SLAM_MIN_CHARGE_MS,
                OWAttacksConstants.Kodiak.PAW_SLAM_MAX_CHARGE_MS,
                entity -> ((KodiakEntity) entity).startPawSlamCharge(),
                entity -> ((KodiakEntity) entity).cancelPawSlamCharge(),
                (entity, factor) -> ((KodiakEntity) entity).performPawSlam(factor),
                (entity, factor, dir) -> {
                },
                false,
                true
        );

        public static final OWAttack NAP_ULTIMATE = new OWAttack(
                NAP_ULTIMATE_ID,
                OW_ATTACK_1,
                100f,
                entity -> ((KodiakEntity) entity).activateUltimateNap(),
                OWAttacksConstants.Kodiak.NAP_COOLDOWN_TICKS
        ).withUnlockCondition(
                entity -> entity instanceof KodiakEntity kodiak
                        && kodiak.getNapKillCount() >= OWAttacksConstants.Kodiak.NAP_KILLS_REQUIRED
        ).withUnlockProgress(
                entity -> entity instanceof KodiakEntity kodiak
                        ? (float) kodiak.getNapKillCount() / OWAttacksConstants.Kodiak.NAP_KILLS_REQUIRED
                        : 0f
        ).withUltimateDuration(OWAttacksConstants.Kodiak.NAP_DURATION_MS);
    }

    public static class KangarooAttacks {

        /**
         * Tornade de Poings — attaque secondaire MAINTENUE (clic droit / OW_ATTACK_0).
         * Maintenir le clic droit fait tourner les poings du kangourou de plus en plus vite
         * (pic à 3 s) ; il ne peut plus bouger et inflige des dégâts de plus en plus rapides
         * aux entités à ≤ 2 blocs (jusqu'à 1 dmg/tick). 15 s max ; un cooldown de 35 s ne se
         * déclenche que si l'attaque a duré ≥ 3 s consécutives.
         *
         * <p>Comme le toggle du Boa, toute la machine d'état (rotation / cooldown) vit sur l'entité
         * via des données synchronisées. L'input maintenu (press/release) est géré spécifiquement
         * dans {@link OWAttackLogic#onMouseInput} ; on n'utilise donc PAS le cooldownTicks de l'OWAttack.
         */
        public static final OWAttack WHIRLWIND_FISTS = new OWAttack(
                WHIRLWIND_FISTS_ID,
                OW_ATTACK_0,
                OWAttacksConstants.Kangaroo.WHIRLWIND_ENERGY,
                entity -> { },
                0
        );

        /**
         * Pilon Tellurique — ultime (touche X). Se charge avec 5 kills et exige que le kangourou
         * soit à au moins 5 blocs du sol (sinon carte grisée). Une fois déclenché : suspension en
         * l'air (~10 ticks) puis plongeon vertical fulgurant ; à l'impact, onde de choc dans un rayon
         * de 5 blocs (dégâts dégressifs du centre vers le bord) + Lenteur I (10 s) + léger envol.
         */
        public static final OWAttack TELLURIC_STOMP = new OWAttack(
                TELLURIC_STOMP_ID,
                OW_ATTACK_1,
                OWAttacksConstants.Kangaroo.TELLURIC_STOMP_ENERGY,
                entity -> ((KangarooEntity) entity).activateTelluricStomp(),
                OWAttacksConstants.Kangaroo.TELLURIC_STOMP_COOLDOWN_TICKS
        ).withUnlockCondition(
                entity -> entity instanceof KangarooEntity kangaroo
                        && kangaroo.getUltimateKillCount() >= OWAttacksConstants.Kangaroo.TELLURIC_STOMP_KILLS_REQUIRED
        ).withUnlockProgress(
                entity -> entity instanceof KangarooEntity kangaroo
                        ? (float) kangaroo.getUltimateKillCount() / OWAttacksConstants.Kangaroo.TELLURIC_STOMP_KILLS_REQUIRED
                        : 0f
        );
    }

    public static class CrocodileAttacks {

        public static final OWChargedAttack MOUTH_SLAM = new OWChargedAttack(
                MOUTH_SLAM_ID,
                OW_ATTACK_0,
                100f,
                OWAttacksConstants.Crocodile.MOUTH_SLAM_COOLDOWN_TICKS,
                OWAttacksConstants.Crocodile.MOUTH_SLAM_MIN_CHARGE_MS,
                OWAttacksConstants.Crocodile.MOUTH_SLAM_MAX_CHARGE_MS,
                entity -> ((CrocodileEntity) entity).startMouthSlamCharge(),
                entity -> ((CrocodileEntity) entity).cancelMouthSlamCharge(),
                (entity, factor) -> ((CrocodileEntity) entity).performMouthSlam(factor),
                (entity, factor, dir) -> {
                },
                false,
                true
        );

        public static final OWAttack PRIMAL_DIVE = new OWAttack(
                PRIMAL_DIVE_ID,
                OW_ATTACK_1,
                100f,
                entity -> ((net.tiew.operationWild.entity.animals.aquatic.CrocodileEntity) entity).activatePrimalDive(),
                OWAttacksConstants.Crocodile.PRIMAL_DIVE_COOLDOWN_TICKS
        ).withUnlockCondition(
                entity -> entity instanceof net.tiew.operationWild.entity.animals.aquatic.CrocodileEntity croc
                        && croc.getUltimateKillCount() >= OWAttacksConstants.Crocodile.PRIMAL_DIVE_KILLS_REQUIRED
        ).withUnlockProgress(
                entity -> entity instanceof net.tiew.operationWild.entity.animals.aquatic.CrocodileEntity croc
                        ? (float) croc.getUltimateKillCount() / OWAttacksConstants.Crocodile.PRIMAL_DIVE_KILLS_REQUIRED
                        : 0f
        ).withUltimateDuration(OWAttacksConstants.Crocodile.PRIMAL_DIVE_TARGETING_MS);
    }

    public static class OrcaAttacks {

        public static final OWChargedAttack TAIL_SLAP = new OWChargedAttack(
                ORCA_TAIL_SLAP_ID,
                OW_ATTACK_0,
                OWAttacksConstants.Orca.TAIL_SLAP_ENERGY,
                OWAttacksConstants.Orca.TAIL_SLAP_COOLDOWN_TICKS,
                0L,
                50L,
                entity -> { },
                entity -> { },
                (entity, factor) -> ((OrcaEntity) entity).performTailSlap(),
                (entity, factor, dir) -> { },
                false,
                false
        );

        /**
         * Grande Gueule — ultime (touche X). Cinq victimes pour l'armer. L'orque happe
         * l'entite qui se presente devant son museau et l'emporte dans sa gueule : une proie y est
         * broyee et privee d'air pendant la descente, un allie y voyage sans une egratignure ni le
         * moindre souci de respiration. Un second appui la recrache avant terme.
         */
        public static final OWAttack BIG_MOUTH = new OWAttack(
                BIG_MOUTH_ID,
                OW_ATTACK_1,
                OWAttacksConstants.Orca.BIG_MOUTH_ENERGY,
                entity -> ((OrcaEntity) entity).activateBigMouth(),
                OWAttacksConstants.Orca.BIG_MOUTH_COOLDOWN_TICKS
        ).withUnlockCondition(
                entity -> entity instanceof OrcaEntity orca
                        && orca.getOrcaUltimateKillCount() >= OWAttacksConstants.Orca.BIG_MOUTH_KILLS_REQUIRED
        ).withUnlockProgress(
                entity -> entity instanceof OrcaEntity orca
                        ? (float) orca.getOrcaUltimateKillCount() / OWAttacksConstants.Orca.BIG_MOUTH_KILLS_REQUIRED
                        : 0f
        ).withUltimateDuration(OWAttacksConstants.Orca.BIG_MOUTH_DURATION_MS);
    }

    public static class BoaAttacks {

        /**
         * Crochets Venimeux — attaque secondaire en toggle (clic droit / OW_ATTACK_0).
         * Un clic l'arme (carte qui respire), un autre la désarme. Le prochain coup de combo
         * qui touche injecte VENOM I (30–60 s) puis déclenche un cooldown de 1 min 30.
         * Toute la machine d'état (armé / cooldown) vit sur l'entité via des données synchronisées,
         * donc le cooldownTicks de l'OWAttack reste à 0 (pas géré par la map client d'OWAttackLogic).
         */
        public static final OWAttack VENOM_FANGS = new OWAttack(
                VENOM_FANGS_ID,
                OW_ATTACK_0,
                OWAttacksConstants.Boa.VENOM_FANGS_ENERGY,
                entity -> ((BoaEntity) entity).toggleVenomFangs(),
                0
        );

        /**
         * Étreinte Fatale — ultime (touche X). 5 kills pour charger. 1er X : ciblage (point vert sur
         * les entités grabables à ≤3 blocs) ; 2e X : la cible visée est enroulée et le rider descend.
         */
        public static final OWAttack CONSTRICT_ULTIMATE = new OWAttack(
                CONSTRICT_ULTIMATE_ID,
                OW_ATTACK_1,
                OWAttacksConstants.Boa.CONSTRICT_ULT_ENERGY,
                entity -> ((BoaEntity) entity).activateConstrictUltimate(),
                OWAttacksConstants.Boa.CONSTRICT_ULT_COOLDOWN_TICKS
        ).withUnlockCondition(
                entity -> entity instanceof BoaEntity boa
                        && boa.getUltimateKillCount() >= OWAttacksConstants.Boa.CONSTRICT_ULT_KILLS_REQUIRED
        ).withUnlockProgress(
                entity -> entity instanceof BoaEntity boa
                        ? (float) boa.getUltimateKillCount() / OWAttacksConstants.Boa.CONSTRICT_ULT_KILLS_REQUIRED
                        : 0f
        ).withUltimateDuration(OWAttacksConstants.Boa.CONSTRICT_ULT_TARGETING_MS);
    }

    public static class ElephantAttacks {

        /**
         * Coup d'Épaule — attaque secondaire instantanée (clic droit / OW_ATTACK_0).
         *
         * <p>Déclarée en {@link OWChargedAttack} avec une fenêtre de charge de 0 à 50 ms, comme la
         * Ruée Tidale de l'orque : un clic suffit et l'attaque part aussitôt, mais on récupère le
         * {@code localEffect}, seul endroit d'où l'on ait le droit de pousser une monture pilotée.
         * Un {@link OWAttack} simple n'a pas ce point d'entrée, et la poussée serait alors appliquée
         * deux fois.</p>
         *
         * <p>La ruée elle-même n'est plus posée ici. Une impulsion unique s'éteignait en un demi-bloc
         * sous l'effet du frottement ; c'est maintenant une vitesse entretenue tick après tick dans
         * {@code ElephantEntity#tickShoulderBash}, des deux côtés du réseau, le temps de l'amorce
         * suffisant à ce que l'état soit arrivé chez le cavalier.</p>
         */
        public static final OWChargedAttack SHOULDER_BASH = new OWChargedAttack(
                SHOULDER_BASH_ID,
                OW_ATTACK_0,
                OWAttacksConstants.Elephant.SHOULDER_BASH_ENERGY,
                OWAttacksConstants.Elephant.SECONDARY_COOLDOWN_TICKS,
                0L,
                50L,
                entity -> { },
                entity -> ((ElephantEntity) entity).cancelShoulderBash(),
                (entity, factor) -> ((ElephantEntity) entity).performShoulderBash(),
                (entity, factor, dir) -> { },
                false,
                false
        );

        /**
         * Jet de Trompe — seconde carte secondaire, MAINTENUE (clic droit / OW_ATTACK_0).
         *
         * <p>Une seule commande pour deux gestes : au bord de l'eau la trompe aspire, ailleurs elle
         * pulvérise. Le jet bouscule ce qu'il balaie, éteint les incendies, et fige la lave à force
         * d'insistance. Comme la Tornade de Poings, toute la machine d'état vit sur l'entité et
         * l'input maintenu est traité dans {@link OWAttackLogic#onMouseInput} : le cooldownTicks
         * de l'OWAttack reste donc à zéro.</p>
         *
         * <p>Les coordonnées de carte sont imposées : les deux secondaires occupent le même rang à
         * l'écran, chacune avec son propre dessin dans l'atlas.</p>
         */
        public static final OWAttack WATER_SPRAY = new OWAttack(
                WATER_SPRAY_ID,
                OW_ATTACK_0,
                OWAttacksConstants.Elephant.WATER_SPRAY_ENERGY,
                entity -> { },
                0
        );

        /**
         * Tremblement de Terre — ultime (touche X). Cinq victimes pour l'armer. L'éléphant se cabre
         * pendant trois secondes, retombe de tout son poids, et le sol se disloque : dégâts
         * dégressifs sur douze blocs, envol, Lenteur, cratère et caméras qui tremblent une seconde
         * de plus. Le tick d'impact est calé sur l'image de contact de l'animation, pas sur sa fin.
         */
        public static final OWAttack EARTHQUAKE = new OWAttack(
                EARTHQUAKE_ID,
                OW_ATTACK_1,
                OWAttacksConstants.Elephant.EARTHQUAKE_ENERGY,
                entity -> ((ElephantEntity) entity).activateEarthquake(),
                OWAttacksConstants.Elephant.EARTHQUAKE_COOLDOWN_TICKS
        ).withUnlockCondition(
                entity -> entity instanceof ElephantEntity elephant
                        && elephant.getUltimateKillCount() >= OWAttacksConstants.Elephant.EARTHQUAKE_KILLS_REQUIRED
        ).withUnlockProgress(
                entity -> entity instanceof ElephantEntity elephant
                        ? (float) elephant.getUltimateKillCount() / OWAttacksConstants.Elephant.EARTHQUAKE_KILLS_REQUIRED
                        : 0f
        ).withUltimateDuration(OWAttacksConstants.Elephant.EARTHQUAKE_DURATION_MS);
    }

    public static class BoaPassives {
        /** Point vert sur les entités grabables à ≤3 blocs, uniquement pendant le ciblage de l'ultime. */
        public static final OWPassive ULTIMATE_TARGET_SENSE = new OWPassive() {
            @Override
            public Set<Integer> getHighlightEntityIds(OWEntity entity, Level level) {
                if (!OWAttackLogic.isBoaTargeting) return Set.of();
                if (!(entity instanceof BoaEntity boa)) return Set.of();
                double r = OWAttacksConstants.Boa.CONSTRICT_ULT_RANGE;
                AABB box = boa.getBoundingBox().inflate(r);
                return level.getEntitiesOfClass(LivingEntity.class, box,
                                e -> boa.canConstrict(e) && boa.distanceToSqr(e) <= r * r)
                        .stream().map(Entity::getId).collect(Collectors.toSet());
            }

            @Override
            public int highlightColor() {
                return 0x00FF55;
            }
        };
    }

    public static class CrocodilePassives {
        /**
         * Marque TOUTES les proies recevables pendant la désignation, et non la seule cible déjà
         * verrouillée. Sans elles, l'écran restait vide tant qu'aucune n'était acquise : le joueur
         * n'avait aucun moyen de savoir vers quoi tourner le regard. Le réticule distingue ensuite
         * les candidates (marques d'angle ternes) de la sélection (cadre complet et chevron).
         */
        public static final OWPassive PRIMAL_DIVE_SENSE = new OWPassive() {
            @Override
            public Set<Integer> getHighlightEntityIds(OWEntity entity, Level level) {
                if (!OWAttackLogic.isCrocTargeting) return Set.of();
                if (!(entity instanceof CrocodileEntity croc)) return Set.of();
                double r = OWAttacksConstants.Crocodile.PRIMAL_DIVE_TARGET_RANGE;
                AABB box = croc.getBoundingBox().inflate(r);
                return level.getEntitiesOfClass(LivingEntity.class, box,
                                e -> croc.canPrimalDiveTarget(e) && croc.distanceToSqr(e) <= r * r)
                        .stream().map(Entity::getId).collect(Collectors.toSet());
            }

            @Override
            public int highlightColor() {
                return 0x00FF55;
            }
        };
    }

    public static class TigerPassives {

        public static final OWPassive PREDATOR_SENSE = new OWPassive() {
            @Override
            public Set<Integer> getHighlightEntityIds(OWEntity entity, Level level) {
                boolean scenting = entity instanceof TigerEntity tiger && tiger.isScenting();
                double radius = scenting ? OWAttacksConstants.Tiger.SCENT_RADIUS : OWAttacksConstants.Tiger.PREDATOR_RADIUS;
                float threshold = scenting ? OWAttacksConstants.Tiger.SCENT_THRESHOLD : OWAttacksConstants.Tiger.PREDATOR_THRESHOLD;
                Vec3 pos = entity.position();
                AABB range = new AABB(pos.x - radius, pos.y - radius, pos.z - radius, pos.x + radius, pos.y + radius, pos.z + radius);
                return level.getEntitiesOfClass(LivingEntity.class, range, e ->
                        e != entity
                                && !e.isDeadOrDying()
                                && e.getMaxHealth() > 0
                                && !entity.hasPassenger(e)
                                && e.getHealth() / e.getMaxHealth() <= threshold
                ).stream().map(Entity::getId).collect(Collectors.toSet());
            }

            @Override
            public int highlightColor() {
                return 0xFF2020;
            }
        };
    }

    public static class KodiakPassives {

        public static final float BUTCHER_INSTINCT_MULTIPLIER = 1.5f;

        public static final OWPassive BUTCHER_INSTINCT = new OWPassive() {
            @Override
            public Set<Integer> getHighlightEntityIds(OWEntity entity, Level level) {
                return Set.of();
            }

            @Override
            public int highlightColor() {
                return 0xFF8C00;
            }
        };
    }
}
