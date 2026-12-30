package net.tiew.operationWild.networking.packets.to_server;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import net.tiew.operationWild.advancements.OWAdvancementAwards;
import net.tiew.operationWild.advancements.OWAdvancements;
import net.tiew.operationWild.OperationWild;
import net.tiew.operationWild.entity.OWEntity;
import net.tiew.operationWild.entity.animals.aquatic.CrocodileEntity;
import net.tiew.operationWild.entity.attacks.OWAttack;
import net.tiew.operationWild.entity.attacks.OWAttackIds;
import net.tiew.operationWild.entity.attacks.OWChargedAttack;
import net.tiew.operationWild.networking.packets.to_client.OWAttackRejectedPacket;

import java.util.HashMap;
import java.util.Map;

/**
 * Universal attack packet — one packet covers all attack types.
 *
 * Actions:
 *   ACTION_EXECUTE        (0) — trigger an instant attack
 *   ACTION_CHARGE_START   (1) — player pressed the key, start charging
 *   ACTION_CHARGE_CANCEL  (2) — released too early, cancel
 *   ACTION_CHARGE_RELEASE (3) — released after min charge; value = chargeFactor [0..1]
 */
public record OWAttackPacket(int attackId, byte action, float value) implements CustomPacketPayload {

    public static final byte ACTION_EXECUTE              = 0;
    public static final byte ACTION_CHARGE_START         = 1;
    public static final byte ACTION_CHARGE_CANCEL        = 2;
    public static final byte ACTION_CHARGE_RELEASE       = 3;
    public static final byte ACTION_EXECUTE_WITH_TARGET  = 4;
    public static final byte ACTION_TRIGGER_DEATH_ROLL   = 5;
    public static final byte ACTION_LATCH_BITE           = 6;
    public static final byte ACTION_COMPANION_DISMOUNT   = 7;
    public static final byte ACTION_COMPANION_SELECT     = 8;
    public static final byte ACTION_COMPANION_DROP       = 9;

    public static final CustomPacketPayload.Type<OWAttackPacket> TYPE =
            new CustomPacketPayload.Type<>(ResourceLocation.fromNamespaceAndPath(OperationWild.MOD_ID, "ow_attack"));

    public static final StreamCodec<FriendlyByteBuf, OWAttackPacket> STREAM_CODEC = StreamCodec.of(
            (buf, p) -> { buf.writeInt(p.attackId()); buf.writeByte(p.action()); buf.writeFloat(p.value()); },
            buf -> new OWAttackPacket(buf.readInt(), buf.readByte(), buf.readFloat())
    );

    private static final Map<Integer, OWAttack> REGISTRY = new HashMap<>();

    public static void register(OWAttack attack) {
        REGISTRY.put(attack.getId(), attack);
    }

    public static OWAttack getAttack(int id) {
        return REGISTRY.get(id);
    }

    public static void registerId(int id) {
        REGISTRY.putIfAbsent(id, null);
    }

    @Override
    public CustomPacketPayload.Type<OWAttackPacket> type() {
        return TYPE;
    }

    private static float reject(ServerPlayer player, OWEntity entity, OWAttackPacket packet) {
        PacketDistributor.sendToPlayer(player, new OWAttackRejectedPacket(entity.getId(), packet.attackId()));
        return -1f;
    }

    private static float guardChargedRelease(ServerPlayer player, OWEntity entity, OWAttackPacket packet,
                                             float energyRequired, long minChargeMs, long maxChargeMs, boolean charged) {
        float serverFactor = charged ? entity.consumeServerChargeFactor(packet.attackId(), minChargeMs, maxChargeMs) : 1f;
        if (serverFactor < 0f || entity.isServerAttackOnCooldown(packet.attackId())) return reject(player, entity, packet);
        if (entity.lacksVitalEnergyFor(energyRequired)) {
            entity.canShowVitalEnergyLack = true;
            return reject(player, entity, packet);
        }
        float clientFactor = Float.isNaN(packet.value()) ? 0f : packet.value();
        return Math.max(0f, Math.min(clientFactor, serverFactor));
    }

    private static void handleTarantula(OWAttackPacket packet, ServerPlayer player) {
        int slot = packet.value() >= 0.5f ? net.tiew.operationWild.entity.animals.terrestrial.TarantulaEntity.SLOT_LEFT
                : net.tiew.operationWild.entity.animals.terrestrial.TarantulaEntity.SLOT_RIGHT;
        var tarantula = net.tiew.operationWild.entity.animals.terrestrial.TarantulaEntity.carriedOn(player, slot);
        if (tarantula == null || !tarantula.canPilotAttacks(player)) return;
        if (packet.action() == ACTION_COMPANION_DISMOUNT) {
            tarantula.dismountFromCarrier();
            return;
        }
        if (packet.action() == ACTION_COMPANION_SELECT) {
            net.tiew.operationWild.entity.OWCarriedCompanions.selectSlot(player, slot);
            return;
        }
        if (packet.attackId() == OWAttackIds.TARANTULA_HAIR_STORM) {
            if (packet.action() == ACTION_EXECUTE && !tarantula.activateHairStorm()) reject(player, tarantula, packet);
            return;
        }
        if (packet.action() == ACTION_EXECUTE) {
            if (!tarantula.isWebAttached()) net.tiew.operationWild.entity.OWCarriedCompanions.selectSlot(player, slot);
            tarantula.useWeb();
        }
    }

    public static void handle(OWAttackPacket packet, IPayloadContext context) {
        context.enqueueWork(() -> {
            if (!(context.player() instanceof ServerPlayer player)) return;

            if (packet.attackId() == OWAttackIds.WEB_GRAPPLE || packet.attackId() == OWAttackIds.TARANTULA_HAIR_STORM) {
                handleTarantula(packet, player);
                return;
            }

            // Le panda roux inverse la relation : c'est lui qui monte le joueur, et non l'inverse.
            // Il n'est donc jamais le véhicule racine, et le contrôle lui revient seulement quand le
            // joueur ne chevauche rien d'autre (cf. RedPandaEntity#resolveControlledEntity).
            OWEntity entity = net.tiew.operationWild.entity.animals.terrestrial.RedPandaEntity
                    .resolveControlledEntity(player);
            if (entity == null) return;
            boolean carriedOnShoulder = net.tiew.operationWild.entity.OWCarriedCompanions.isCarried(entity);
            if (!net.tiew.operationWild.entity.OWCarriedCompanions.isDrivenBy(entity, player)) return;
            // Le propriétaire OU tout membre de sa tribu doté du Contrôle peut piloter les attaques
            // de l'entité (cf. OWEntity#canPilotAttacks, garde commune client/serveur).
            if (!entity.canPilotAttacks(player)) return;
            if ((net.tiew.operationWild.effect.OWStun.isStunned(entity) || net.tiew.operationWild.entity.misc.SlothStatus.isOutOfTime(entity)
                    || net.tiew.operationWild.entity.misc.SlothStatus.isOutOfTime(player)) && packet.action() != ACTION_CHARGE_CANCEL
                    && packet.action() != ACTION_COMPANION_DISMOUNT) {
                reject(player, entity, packet);
                return;
            }

            if (packet.attackId() == OWAttackIds.VULTURE_SOAR || packet.attackId() == OWAttackIds.VULTURE_GUST) {
                if (entity instanceof net.tiew.operationWild.entity.animals.flying.VultureEntity vulture) {
                    if (packet.action() == ACTION_COMPANION_DISMOUNT) vulture.cutRemoteFlight(player);
                    else if (packet.action() == ACTION_COMPANION_DROP) vulture.releaseHeldItem(player);
                    else if (packet.action() != ACTION_EXECUTE) return;
                    else if (packet.attackId() == OWAttackIds.VULTURE_SOAR) vulture.startRemoteLaunch(player);
                    else vulture.useGust();
                }
                return;
            }

            if (packet.attackId() == OWAttackIds.RHINO_CHARGE) {
                if (entity instanceof net.tiew.operationWild.entity.animals.terrestrial.RhinocerosEntity rhinoceros) {
                    if (packet.action() == ACTION_CHARGE_START) rhinoceros.startCharge();
                    else if (packet.action() == ACTION_CHARGE_RELEASE) rhinoceros.releaseCharge();
                    else if (packet.action() == ACTION_CHARGE_CANCEL) rhinoceros.stopCharge();
                }
                return;
            }

            if (packet.attackId() == OWAttackIds.MANTA_SPIN) {
                if (entity instanceof net.tiew.operationWild.entity.animals.aquatic.MantaEntity manta && packet.action() == ACTION_EXECUTE) manta.startSpin();
                return;
            }

            if (packet.attackId() == OWAttackIds.MANTA_VORTEX && entity instanceof net.tiew.operationWild.entity.animals.aquatic.MantaEntity vortexManta
                    && vortexManta.isVortexActive()) {
                if (packet.action() == ACTION_EXECUTE) vortexManta.activateVortex();
                return;
            }

            if (packet.attackId() == OWAttackIds.HAMMERHEAD_CONTRACT) {
                if (entity instanceof net.tiew.operationWild.entity.animals.aquatic.HammerheadSharkEntity shark) {
                    if (packet.action() == ACTION_CHARGE_START) shark.startTracking();
                    else if (packet.action() == ACTION_CHARGE_CANCEL) shark.stopTracking();
                    else if (packet.action() == ACTION_EXECUTE_WITH_TARGET) shark.signContract(Float.floatToRawIntBits(packet.value()));
                    else if (packet.action() == ACTION_EXECUTE) shark.breakContract();
                }
                return;
            }

            if (packet.attackId() == OWAttackIds.WHALE_SECONDARY) {
                if (entity instanceof net.tiew.operationWild.entity.animals.aquatic.WhaleEntity whale) {
                    if (packet.action() == ACTION_CHARGE_START) whale.startSiphon();
                    else if (packet.action() == ACTION_CHARGE_RELEASE || packet.action() == ACTION_CHARGE_CANCEL) whale.releaseSiphon();
                }
                return;
            }

            if (packet.attackId() == OWAttackIds.JELLYFISH_SECONDARY) {
                if (entity instanceof net.tiew.operationWild.entity.animals.aquatic.JellyfishEntity jellyfish) {
                    if (packet.action() == ACTION_CHARGE_START && !jellyfish.startArc()) reject(player, entity, packet);
                    else if (packet.action() == ACTION_CHARGE_CANCEL || packet.action() == ACTION_CHARGE_RELEASE) jellyfish.stopArc();
                }
                return;
            }

            if (packet.attackId() == OWAttackIds.WALRUS_BLUBBER) {
                if (entity instanceof net.tiew.operationWild.entity.animals.aquatic.WalrusEntity walrus) {
                    if (packet.action() == ACTION_CHARGE_START) walrus.startBlubber();
                    else if (packet.action() == ACTION_CHARGE_RELEASE || packet.action() == ACTION_CHARGE_CANCEL) walrus.releaseBlubber();
                }
                return;
            }

            // Geste exclusif en cours — panique, rugissement… : la bête n'accepte plus rien. Le refus
            // est net pour les ultimes — le client a déjà armé sa prédiction (recharge, son, jauge
            // grisée), il faut la lui faire défaire, sans quoi la capacité reste consommée pour rien.
            if (entity.isAttackLocked()) {
                if (OWAttackIds.isUltimate(packet.attackId())) {
                    PacketDistributor.sendToPlayer(player,
                            new OWAttackRejectedPacket(entity.getId(), packet.attackId()));
                }
                return;
            }

            if (packet.action() == ACTION_LATCH_BITE) {
                if (entity instanceof net.tiew.operationWild.entity.animals.terrestrial.LionEntity lioness) lioness.lionessBite();
                return;
            }

            if (packet.action() == ACTION_TRIGGER_DEATH_ROLL) {
                // Le délai est vérifié côté serveur : le client en applique un de son côté, mais
                // lui seul ne protège de rien face à un envoi répété.
                if (entity instanceof CrocodileEntity croc) croc.startDeathRoll();
                return;
            }

            if (packet.attackId() == OWAttackIds.FEATHER_VOLLEY
                    && entity instanceof net.tiew.operationWild.entity.animals.terrestrial.PeacockEntity peacockCharge
                    && (packet.action() == ACTION_CHARGE_START || packet.action() == ACTION_CHARGE_CANCEL)) {
                if (packet.action() == ACTION_CHARGE_START) peacockCharge.startFeatherCharge();
                else peacockCharge.cancelFeatherCharge();
                return;
            }

            if (packet.attackId() == OWAttackIds.GIRAFFE_BLESSING
                    && entity instanceof net.tiew.operationWild.entity.animals.terrestrial.GiraffeEntity giraffeBlessing) {
                if (packet.action() == ACTION_EXECUTE_WITH_TARGET) giraffeBlessing.requestBlessing(Float.floatToRawIntBits(packet.value()));
                else if (packet.action() == ACTION_CHARGE_CANCEL) giraffeBlessing.releaseBlessingByRider();
                return;
            }

            if (packet.attackId() == OWAttackIds.MAELSTROM
                    && entity instanceof net.tiew.operationWild.entity.animals.aquatic.ColossalSquidEntity squidMaelstrom) {
                if (packet.action() == ACTION_EXECUTE) squidMaelstrom.startMaelstrom();
                return;
            }

            if (packet.attackId() == OWAttackIds.TONGUE_VINE
                    && entity instanceof net.tiew.operationWild.entity.animals.terrestrial.ChameleonEntity chameleonTongue) {
                if (packet.action() == ACTION_EXECUTE) chameleonTongue.useTongue();
                else if (packet.action() == ACTION_CHARGE_RELEASE) chameleonTongue.releaseHeldTongue();
                return;
            }

            if (packet.attackId() == OWAttackIds.FENNEC_POUNCE && entity instanceof net.tiew.operationWild.entity.animals.terrestrial.FennecEntity pounceFennec) {
                switch (packet.action()) {
                    case ACTION_CHARGE_START -> pounceFennec.startPounceCharge(player);
                    case ACTION_CHARGE_CANCEL -> pounceFennec.cancelPounceCharge();
                    case ACTION_CHARGE_RELEASE -> pounceFennec.releasePounce(player, packet.value());
                    case ACTION_EXECUTE -> pounceFennec.recallPounce();
                    default -> { }
                }
                return;
            }

            if (packet.attackId() == OWAttackIds.MOLE_SECONDARY && entity instanceof net.tiew.operationWild.entity.animals.terrestrial.MoleEntity tossMole) {
                switch (packet.action()) {
                    case ACTION_CHARGE_START -> tossMole.startTossCharge(player);
                    case ACTION_CHARGE_CANCEL -> tossMole.cancelTossCharge();
                    case ACTION_CHARGE_RELEASE -> tossMole.releaseToss(player, packet.value());
                    case ACTION_EXECUTE -> tossMole.recallToss();
                    default -> { }
                }
                return;
            }

            if (packet.attackId() == OWAttackIds.ORANGUTAN_GRAB
                    && entity instanceof net.tiew.operationWild.entity.animals.terrestrial.OrangutanEntity grabber) {
                if (packet.action() != ACTION_EXECUTE) return;
                int grabAction = Math.round(packet.value());
                if (!grabber.handleGrabAction(grabAction)
                        && grabAction == net.tiew.operationWild.entity.animals.terrestrial.OrangutanEntity.GRAB_ACTION_START) {
                    reject(player, entity, packet);
                }
                return;
            }

            if (packet.attackId() == OWAttackIds.ORANGUTAN_LEAP
                    && entity instanceof net.tiew.operationWild.entity.animals.terrestrial.OrangutanEntity leaper) {
                switch (packet.action()) {
                    case ACTION_CHARGE_START -> {
                        entity.markServerChargeStart(packet.attackId());
                        leaper.startLeapCharge();
                    }
                    case ACTION_CHARGE_CANCEL -> {
                        entity.clearServerChargeStart(packet.attackId());
                        leaper.cancelLeapCharge();
                    }
                    case ACTION_CHARGE_RELEASE -> {
                        float factor = guardChargedRelease(player, entity, packet,
                                net.tiew.operationWild.entity.attacks.OWAttacksConstants.Orangutan.LEAP_ENERGY,
                                net.tiew.operationWild.entity.attacks.OWAttacksConstants.Orangutan.LEAP_CHARGE_MIN_MS,
                                net.tiew.operationWild.entity.attacks.OWAttacksConstants.Orangutan.LEAP_CHARGE_MAX_MS, true);
                        if (factor < 0f) {
                            leaper.cancelLeapCharge();
                            return;
                        }
                        if (!leaper.performLeap(factor)) reject(player, entity, packet);
                    }
                    case ACTION_EXECUTE -> leaper.startHeelDive();
                    default -> { }
                }
                return;
            }

            if (packet.attackId() == OWAttackIds.TOUCAN_LIFT
                    && entity instanceof net.tiew.operationWild.entity.animals.flying.ToucanEntity lifter) {
                switch (packet.action()) {
                    case ACTION_CHARGE_START -> {
                        entity.markServerChargeStart(packet.attackId());
                        lifter.startLiftCharge();
                    }
                    case ACTION_CHARGE_CANCEL -> {
                        entity.clearServerChargeStart(packet.attackId());
                        lifter.cancelLiftCharge();
                    }
                    case ACTION_CHARGE_RELEASE -> {
                        float factor = guardChargedRelease(player, entity, packet,
                                net.tiew.operationWild.entity.attacks.OWAttacksConstants.Toucan.LIFT_ENERGY,
                                net.tiew.operationWild.entity.attacks.OWAttacksConstants.Toucan.LIFT_CHARGE_MIN_MS,
                                net.tiew.operationWild.entity.attacks.OWAttacksConstants.Toucan.LIFT_CHARGE_MAX_MS, true);
                        if (factor < 0f) {
                            lifter.cancelLiftCharge();
                            return;
                        }
                        if (!lifter.performLift(factor)) reject(player, entity, packet);
                    }
                    default -> { }
                }
                return;
            }

            if (packet.attackId() == OWAttackIds.SLOTH_MOSS_BALL && entity instanceof net.tiew.operationWild.entity.animals.terrestrial.SlothEntity slothMoss) {
                if (packet.action() == ACTION_EXECUTE) slothMoss.useMossBall();
                return;
            }

            if (packet.attackId() == OWAttackIds.CONDOR_TALONS
                    && entity instanceof net.tiew.operationWild.entity.animals.flying.CondorEntity condorTalons) {
                if (packet.action() == ACTION_EXECUTE) condorTalons.useTalons();
                return;
            }

            if (packet.attackId() == OWAttackIds.CONDOR_WIND) {
                if (entity instanceof net.tiew.operationWild.entity.animals.flying.CondorEntity condorWind && packet.action() == ACTION_EXECUTE) condorWind.useWind();
                return;
            }

            if (packet.attackId() == OWAttackIds.ABYSSAL_GRAB
                    && entity instanceof net.tiew.operationWild.entity.animals.aquatic.ColossalSquidEntity squid) {
                switch (packet.action()) {
                    case ACTION_CHARGE_START -> squid.beginGrabAim();
                    case ACTION_CHARGE_CANCEL -> squid.releaseGrabAim(-1);
                    case ACTION_EXECUTE_WITH_TARGET -> squid.releaseGrabAim(Float.floatToRawIntBits(packet.value()));
                    default -> squid.startAbyssalGrab();
                }
                return;
            }

            switch (packet.action()) {
                case ACTION_EXECUTE -> {
                    if (packet.attackId() == OWAttackIds.ATTACK_JUMP && entity instanceof net.tiew.operationWild.entity.animals.terrestrial.TigerEntity grabbingTiger
                            && grabbingTiger.isRiddenGrab()) {
                        grabbingTiger.throwGrabbedPrey(player);
                        return;
                    }
                    // Panda roux — Orbe de Soin : lancer instantané, sans combo à interrompre.
                    if (packet.attackId() == OWAttackIds.HEAL_SNACK) {
                        if (entity instanceof net.tiew.operationWild.entity.animals.terrestrial.RedPandaEntity redPandaOrb)
                            redPandaOrb.throwHealSnack();
                        return;
                    }

                    if (packet.attackId() == OWAttackIds.HUNTING_LEAP) {
                        if (entity instanceof net.tiew.operationWild.entity.animals.terrestrial.LionEntity lioness)
                            lioness.releaseLatchByRider();
                        return;
                    }

                    if (packet.attackId() == OWAttackIds.LIFE_LINK) {
                        if (entity instanceof net.tiew.operationWild.entity.animals.terrestrial.PeacockEntity peacockLink)
                            peacockLink.breakLinkByRider();
                        return;
                    }

                    if (packet.attackId() == OWAttackIds.FEATHER_VOLLEY) {
                        if (entity instanceof net.tiew.operationWild.entity.animals.terrestrial.PeacockEntity peacockFeather)
                            peacockFeather.shootFeather();
                        return;
                    }

                    if (packet.attackId() == OWAttackIds.KOMODO_ACID_SPIT) {
                        if (entity instanceof net.tiew.operationWild.entity.animals.terrestrial.KomodoDragonEntity komodoAcid)
                            komodoAcid.spitAcid();
                        return;
                    }

                    if (packet.attackId() == OWAttackIds.OARFISH_SECONDARY) {
                        if (entity instanceof net.tiew.operationWild.entity.animals.aquatic.OarfishEntity oarfishCoil)
                            oarfishCoil.requestCoil(Float.floatToRawIntBits(packet.value()));
                        return;
                    }

                    if (packet.attackId() == OWAttackIds.KOMODO_SECONDARY_2) {
                        if (entity instanceof net.tiew.operationWild.entity.animals.terrestrial.KomodoDragonEntity komodoGaze)
                            komodoGaze.toggleGaze(Float.floatToRawIntBits(packet.value()));
                        return;
                    }

                    if (packet.attackId() == OWAttackIds.HIPPO_ROLL) {
                        if (entity instanceof net.tiew.operationWild.entity.animals.aquatic.HippopotamusEntity hippo)
                            hippo.toggleRoll();
                        return;
                    }

                    // Boa — toggle Crochets Venimeux : autorisé à tout moment (même pendant un combo)
                    if (packet.attackId() == OWAttackIds.VENOM_FANGS) {
                        if (entity instanceof net.tiew.operationWild.entity.animals.terrestrial.BoaEntity boa)
                            boa.toggleVenomFangs();
                        return;
                    }

                    boolean ultimate = OWAttackIds.isUltimate(packet.attackId());

                    // Refus net plutôt que silencieux : le client a déjà armé sa prédiction, il
                    // faut la lui faire défaire (cf. OWAttackRejectedPacket plus bas).
                    if (ultimate && !entity.canUseUltimate()) {
                        PacketDistributor.sendToPlayer(player,
                                new OWAttackRejectedPacket(entity.getId(), packet.attackId()));
                        return;
                    }

                    // Un ultime l'emporte sur l'enchaînement en cours au lieu d'être jeté en
                    // silence : le client, dont la copie de l'état de combo arrive avec un tick de
                    // retard, croyait l'avoir lancé et en jouait déjà le son.
                    if (entity.isCombo()) {
                        if (!ultimate) return;
                        entity.resetCombo(0);
                        entity.actualAttackNumber = 0;
                    }

                    boolean started = switch (packet.attackId()) {
                        case OWAttackIds.SHADOW_STRIKE ->
                                entity instanceof net.tiew.operationWild.entity.animals.terrestrial.TigerEntity tiger
                                        && tiger.activateShadowStrike();
                        case OWAttackIds.PRIMAL_DIVE ->
                                entity instanceof CrocodileEntity croc && croc.activatePrimalDive();
                        case OWAttackIds.NAP_ULTIMATE ->
                                entity instanceof net.tiew.operationWild.entity.animals.terrestrial.KodiakEntity kodiak
                                        && kodiak.activateUltimateNap();
                        case OWAttackIds.BIG_MOUTH ->
                                entity instanceof net.tiew.operationWild.entity.animals.aquatic.OrcaEntity orca
                                        && orca.activateBigMouth();
                        case OWAttackIds.CONSTRICT_ULTIMATE ->
                                entity instanceof net.tiew.operationWild.entity.animals.terrestrial.BoaEntity boa
                                        && boa.activateConstrictUltimate();
                        case OWAttackIds.TELLURIC_STOMP ->
                                entity instanceof net.tiew.operationWild.entity.animals.terrestrial.KangarooEntity kangaroo
                                        && kangaroo.activateTelluricStomp();
                        case OWAttackIds.EARTHQUAKE ->
                                entity instanceof net.tiew.operationWild.entity.animals.terrestrial.ElephantEntity elephant
                                        && elephant.activateEarthquake();
                        case OWAttackIds.FEAST ->
                                entity instanceof net.tiew.operationWild.entity.animals.terrestrial.RedPandaEntity redPandaAura
                                        && redPandaAura.activateFeast();
                        case OWAttackIds.MIMICRY ->
                                entity instanceof net.tiew.operationWild.entity.animals.terrestrial.ChameleonEntity chameleonMimicry
                                        && chameleonMimicry.activateMimicry();
                        case OWAttackIds.CHEST_BEAT ->
                                entity instanceof net.tiew.operationWild.entity.animals.terrestrial.GorillaEntity gorillaBeat
                                        && gorillaBeat.activateChestBeat();
                        case OWAttackIds.RIVER_FURY ->
                                entity instanceof net.tiew.operationWild.entity.animals.aquatic.HippopotamusEntity hippoFury
                                        && hippoFury.activateRiverFury();
                        case OWAttackIds.DOMINATION_ROAR ->
                                entity instanceof net.tiew.operationWild.entity.animals.terrestrial.LionEntity lionRoar
                                        && lionRoar.activateDominationRoar();
                        case OWAttackIds.INK_FRENZY ->
                                entity instanceof net.tiew.operationWild.entity.animals.aquatic.ColossalSquidEntity squidInk
                                        && squidInk.activateInkFrenzy();
                        case OWAttackIds.DISTRESS_CALL ->
                                entity instanceof net.tiew.operationWild.entity.animals.terrestrial.LionEntity lionDistress
                                        && lionDistress.activateDistressCall();
                        case OWAttackIds.GIRAFFE_SENTINEL ->
                                entity instanceof net.tiew.operationWild.entity.animals.terrestrial.GiraffeEntity giraffeSentinel
                                        && giraffeSentinel.activateSentinel();
                        case OWAttackIds.ROYAL_SWEEP ->
                                entity instanceof net.tiew.operationWild.entity.animals.terrestrial.PeacockEntity peacockSweep
                                        && peacockSweep.activateRoyalSweep();
                        case OWAttackIds.WALRUS_WALL ->
                                entity instanceof net.tiew.operationWild.entity.animals.aquatic.WalrusEntity walrusWall
                                        && walrusWall.activateTuskWall();
                        case OWAttackIds.MANTA_VORTEX ->
                                entity instanceof net.tiew.operationWild.entity.animals.aquatic.MantaEntity mantaVortex
                                        && mantaVortex.activateVortex();
                        case OWAttackIds.HAMMERHEAD_FRENZY ->
                                entity instanceof net.tiew.operationWild.entity.animals.aquatic.HammerheadSharkEntity frenziedShark
                                        && frenziedShark.activateFrenzy();
                        case OWAttackIds.SLOTH_REWIND ->
                                entity instanceof net.tiew.operationWild.entity.animals.terrestrial.SlothEntity slothRewind
                                        && slothRewind.activateRewind();
                        case OWAttackIds.TOUCAN_SERENADE ->
                                entity instanceof net.tiew.operationWild.entity.animals.flying.ToucanEntity toucanSong
                                        && toucanSong.activateSerenade();
                        case OWAttackIds.FENNEC_HEARING ->
                                entity instanceof net.tiew.operationWild.entity.animals.terrestrial.FennecEntity hearingFennec
                                        && hearingFennec.activateHearing();
                        case OWAttackIds.MOLE_ULTIMATE ->
                                entity instanceof net.tiew.operationWild.entity.animals.terrestrial.MoleEntity moleMounds
                                        && moleMounds.activateMolehills();
                        case OWAttackIds.CONDOR_STORM ->
                                entity instanceof net.tiew.operationWild.entity.animals.flying.CondorEntity condorDive
                                        && condorDive.activateDive();
                        case OWAttackIds.RHINO_ULTIMATE ->
                                entity instanceof net.tiew.operationWild.entity.animals.terrestrial.RhinocerosEntity rhinoThunder
                                        && rhinoThunder.activateThunder();
                        case OWAttackIds.JELLYFISH_ULTIMATE ->
                                entity instanceof net.tiew.operationWild.entity.animals.aquatic.JellyfishEntity jellyfishWave
                                        && jellyfishWave.activateShockwave();
                        case OWAttackIds.KOMODO_ULTIMATE ->
                                entity instanceof net.tiew.operationWild.entity.animals.terrestrial.KomodoDragonEntity komodoEruption
                                        && komodoEruption.activateEruption();
                        case OWAttackIds.OARFISH_ULTIMATE ->
                                entity instanceof net.tiew.operationWild.entity.animals.aquatic.OarfishEntity oarfishTsunami
                                        && oarfishTsunami.activateTsunami();
                        case OWAttackIds.WHALE_ULTIMATE ->
                                entity instanceof net.tiew.operationWild.entity.animals.aquatic.WhaleEntity voyagingWhale
                                        && voyagingWhale.startVoyage(player);
                        case OWAttackIds.ORANGUTAN_ULTIMATE, OWAttackIds.VULTURE_ULTIMATE,
                             OWAttackIds.CASSOWARY_SECONDARY, OWAttackIds.CASSOWARY_ULTIMATE,
                             OWAttackIds.PRAYING_MANTIS_SECONDARY, OWAttackIds.PRAYING_MANTIS_ULTIMATE,
                             OWAttackIds.GOBLIN_SHARK_SECONDARY, OWAttackIds.GOBLIN_SHARK_ULTIMATE,
                             OWAttackIds.ANGLERFISH_SECONDARY, OWAttackIds.ANGLERFISH_ULTIMATE,
                             OWAttackIds.PORCUPINE_SECONDARY, OWAttackIds.PORCUPINE_ULTIMATE,
                             OWAttackIds.OWL_SECONDARY, OWAttackIds.OWL_ULTIMATE,
                             OWAttackIds.BATHYNOME_SECONDARY, OWAttackIds.BATHYNOME_ULTIMATE,
                             OWAttackIds.SPIDER_CRAB_SECONDARY, OWAttackIds.SPIDER_CRAB_ULTIMATE,
                             OWAttackIds.CENTIPEDE_SECONDARY, OWAttackIds.CENTIPEDE_ULTIMATE,
                             OWAttackIds.MOOSE_SECONDARY, OWAttackIds.MOOSE_ULTIMATE,
                             OWAttackIds.BUFFALO_SECONDARY, OWAttackIds.BUFFALO_ULTIMATE,
                             OWAttackIds.EMPEROR_SCORPION_SECONDARY, OWAttackIds.EMPEROR_SCORPION_ULTIMATE -> false;
                        default -> true;
                    };

                    // Le serveur reste seul juge de l'énergie et du déverrouillage : quand il refuse,
                    // le client doit défaire sa prédiction (temps de recharge, jauge de drain, effet
                    // de déclenchement) au lieu de laisser croire au joueur que le coup est parti.
                    if (started && ultimate) OWAdvancementAwards.grant(player, OWAdvancements.UNLEASHED);
                    if (!started && ultimate) {
                        PacketDistributor.sendToPlayer(player,
                                new OWAttackRejectedPacket(entity.getId(), packet.attackId()));
                    }
                }

                case ACTION_EXECUTE_WITH_TARGET -> {
                    switch (packet.attackId()) {
                        case OWAttackIds.PRIMAL_DIVE -> {
                            if (entity instanceof CrocodileEntity croc) {
                                int targetId = Float.floatToRawIntBits(packet.value());
                                if (!croc.executePrimalDive(targetId)) {
                                    PacketDistributor.sendToPlayer(player,
                                            new OWAttackRejectedPacket(entity.getId(), packet.attackId()));
                                }
                            }
                        }
                        case OWAttackIds.CONSTRICT_ULTIMATE -> {
                            if (entity instanceof net.tiew.operationWild.entity.animals.terrestrial.BoaEntity boa) {
                                int targetId = Float.floatToRawIntBits(packet.value());
                                boa.executeConstrictUltimate(targetId);
                            }
                        }
                        case OWAttackIds.LIFE_LINK -> {
                            if (entity instanceof net.tiew.operationWild.entity.animals.terrestrial.PeacockEntity peacockLink) {
                                peacockLink.selectLinkTarget(Float.floatToRawIntBits(packet.value()));
                            }
                        }
                        case OWAttackIds.HUNTING_LEAP -> {
                            if (entity instanceof net.tiew.operationWild.entity.animals.terrestrial.LionEntity lioness) {
                                if (entity.isCombo()) {
                                    entity.resetCombo(0);
                                    entity.actualAttackNumber = 0;
                                }
                                if (!lioness.startHuntingLeap(Float.floatToRawIntBits(packet.value()))) {
                                    PacketDistributor.sendToPlayer(player,
                                            new OWAttackRejectedPacket(entity.getId(), packet.attackId()));
                                }
                            }
                        }
                    }
                }

                case ACTION_CHARGE_START -> {
                    // Éléphant — Jet de Trompe : ouverture du robinet (autorisée hors combo).
                    if (packet.attackId() == OWAttackIds.WATER_SPRAY) {
                        if (!entity.isCombo()
                                && entity instanceof net.tiew.operationWild.entity.animals.terrestrial.ElephantEntity elephant)
                            elephant.startTrunkAction();
                        return;
                    }
                    // Kangourou — Tornade de Poings : démarrage du maintien (autorisé hors combo).
                    if (packet.attackId() == OWAttackIds.WHIRLWIND_FISTS) {
                        if (!entity.isCombo()
                                && entity instanceof net.tiew.operationWild.entity.animals.terrestrial.KangarooEntity kangaroo)
                            kangaroo.startWhirlwind();
                        return;
                    }
                    if ((packet.attackId() == OWAttackIds.ROCK_THROW || packet.attackId() == OWAttackIds.RIDER_LAUNCH)
                            && entity instanceof net.tiew.operationWild.entity.animals.terrestrial.GorillaEntity) {
                        entity.isChargingAttack = true;
                        net.tiew.operationWild.entity.animals.terrestrial.GorillaEntity gorilla =
                                (net.tiew.operationWild.entity.animals.terrestrial.GorillaEntity) entity;
                        if (packet.attackId() == OWAttackIds.ROCK_THROW) gorilla.startRockCharge();
                        else gorilla.startRiderLaunchCharge();
                        return;
                    }
                    if (packet.attackId() == OWAttackIds.PAW_SLAM || packet.attackId() == OWAttackIds.MOUTH_SLAM
                            || packet.attackId() == OWAttackIds.ATTACK_JUMP)
                        entity.markServerChargeStart(packet.attackId());
                    if (entity.isCombo()) return;
                    entity.isChargingAttack = true;
                    switch (packet.attackId()) {
                        case OWAttackIds.PRIMAL_ROAR -> {
                            if (entity instanceof net.tiew.operationWild.entity.animals.terrestrial.TigerEntity tiger && !tiger.startRoarCharge()) {
                                entity.isChargingAttack = false;
                                reject(player, entity, packet);
                            }
                        }
                        case OWAttackIds.ATTACK_JUMP -> {
                            if (entity instanceof net.tiew.operationWild.entity.animals.terrestrial.TigerEntity tiger)
                                tiger.startJumpCharge();
                        }
                        case OWAttackIds.PAW_SLAM -> {
                            if (entity instanceof net.tiew.operationWild.entity.animals.terrestrial.KodiakEntity kodiak)
                                kodiak.startPawSlamCharge();
                        }
                        case OWAttackIds.MOUTH_SLAM -> {
                            if (entity instanceof net.tiew.operationWild.entity.animals.aquatic.CrocodileEntity croc) {
                                croc.startMouthSlamCharge();
                            }
                        }
                        case OWAttackIds.ROCK_THROW -> {
                            if (entity instanceof net.tiew.operationWild.entity.animals.terrestrial.GorillaEntity gorilla)
                                gorilla.startRockCharge();
                        }
                        case OWAttackIds.RIDER_LAUNCH -> {
                            if (entity instanceof net.tiew.operationWild.entity.animals.terrestrial.GorillaEntity gorilla)
                                gorilla.startRiderLaunchCharge();
                        }
                    }
                }

                case ACTION_CHARGE_CANCEL -> {
                    // Éléphant — Jet de Trompe : fermeture du robinet.
                    if (packet.attackId() == OWAttackIds.WATER_SPRAY) {
                        if (entity instanceof net.tiew.operationWild.entity.animals.terrestrial.ElephantEntity elephant)
                            elephant.stopTrunkAction();
                        return;
                    }
                    // Kangourou — Tornade de Poings : relâchement du maintien.
                    if (packet.attackId() == OWAttackIds.WHIRLWIND_FISTS) {
                        if (entity instanceof net.tiew.operationWild.entity.animals.terrestrial.KangarooEntity kangaroo)
                            kangaroo.stopWhirlwind();
                        return;
                    }
                    entity.isChargingAttack = false;
                    entity.clearServerChargeStart(packet.attackId());
                    switch (packet.attackId()) {
                        case OWAttackIds.PRIMAL_ROAR -> {
                            if (entity instanceof net.tiew.operationWild.entity.animals.terrestrial.TigerEntity tiger)
                                tiger.cancelRoarCharge();
                        }
                        case OWAttackIds.ATTACK_JUMP -> {
                            if (entity instanceof net.tiew.operationWild.entity.animals.terrestrial.TigerEntity tiger)
                                tiger.cancelJumpCharge();
                        }
                        case OWAttackIds.PAW_SLAM -> {
                            if (entity instanceof net.tiew.operationWild.entity.animals.terrestrial.KodiakEntity kodiak)
                                kodiak.cancelPawSlamCharge();
                        }
                        case OWAttackIds.MOUTH_SLAM -> {
                            if (entity instanceof net.tiew.operationWild.entity.animals.aquatic.CrocodileEntity croc) {
                                croc.cancelMouthSlamCharge();
                            }
                        }
                        case OWAttackIds.SHOULDER_BASH -> {
                            if (entity instanceof net.tiew.operationWild.entity.animals.terrestrial.ElephantEntity elephant)
                                elephant.cancelShoulderBash();
                        }
                        case OWAttackIds.ROCK_THROW -> {
                            if (entity instanceof net.tiew.operationWild.entity.animals.terrestrial.GorillaEntity gorilla)
                                gorilla.cancelRockCharge();
                        }
                        case OWAttackIds.RIDER_LAUNCH -> {
                            if (entity instanceof net.tiew.operationWild.entity.animals.terrestrial.GorillaEntity gorilla)
                                gorilla.cancelRiderLaunchCharge();
                        }
                    }
                }

                case ACTION_CHARGE_RELEASE -> {
                    entity.isChargingAttack = false;
                    switch (packet.attackId()) {
                        case OWAttackIds.PRIMAL_ROAR -> {
                            if (entity instanceof net.tiew.operationWild.entity.animals.terrestrial.TigerEntity tiger)
                                tiger.performPrimalRoar();
                        }
                        case OWAttackIds.ATTACK_JUMP -> {
                            if (entity instanceof net.tiew.operationWild.entity.animals.terrestrial.TigerEntity tiger) {
                                float factor = guardChargedRelease(player, entity, packet, net.tiew.operationWild.entity.attacks.OWAttacksConstants.Tiger.JUMP_ENERGY,
                                        net.tiew.operationWild.entity.attacks.OWAttacksConstants.Tiger.BOND_MIN_CHARGE_MS, net.tiew.operationWild.entity.attacks.OWAttacksConstants.Tiger.BOND_MAX_CHARGE_MS, true);
                                if (factor < 0f) {
                                    tiger.cancelJumpCharge();
                                    return;
                                }
                                if (!tiger.performJumpAttack(factor)) reject(player, entity, packet);
                            }
                        }
                        case OWAttackIds.PAW_SLAM -> {
                            if (entity instanceof net.tiew.operationWild.entity.animals.terrestrial.KodiakEntity kodiak) {
                                float factor = guardChargedRelease(player, entity, packet,
                                        net.tiew.operationWild.entity.attacks.OWAttacksConstants.Kodiak.PAW_SLAM_ENERGY,
                                        net.tiew.operationWild.entity.attacks.OWAttacksConstants.Kodiak.PAW_SLAM_MIN_CHARGE_MS,
                                        net.tiew.operationWild.entity.attacks.OWAttacksConstants.Kodiak.PAW_SLAM_MAX_CHARGE_MS, true);
                                if (factor < 0f) {
                                    kodiak.cancelPawSlamCharge();
                                    return;
                                }
                                kodiak.performPawSlam(factor);
                                entity.startServerAttackCooldown(packet.attackId(),
                                        net.tiew.operationWild.entity.attacks.OWAttacksConstants.Kodiak.PAW_SLAM_COOLDOWN_TICKS);
                            }
                        }
                        case OWAttackIds.MOUTH_SLAM -> {
                            if (entity instanceof net.tiew.operationWild.entity.animals.aquatic.CrocodileEntity croc) {
                                boolean ready = croc.isPlayerMouthCharging() && !croc.isGrabbing();
                                float factor = ready ? guardChargedRelease(player, entity, packet,
                                        net.tiew.operationWild.entity.attacks.OWAttacksConstants.Crocodile.MOUTH_SLAM_ENERGY,
                                        net.tiew.operationWild.entity.attacks.OWAttacksConstants.Crocodile.MOUTH_SLAM_MIN_CHARGE_MS,
                                        net.tiew.operationWild.entity.attacks.OWAttacksConstants.Crocodile.MOUTH_SLAM_MAX_CHARGE_MS, true)
                                        : reject(player, entity, packet);
                                if (factor < 0f) {
                                    croc.cancelMouthSlamCharge();
                                    return;
                                }
                                croc.performMouthSlam(factor);
                                croc.setPlayerMouthCharging(false);
                                entity.startServerAttackCooldown(packet.attackId(),
                                        net.tiew.operationWild.entity.attacks.OWAttacksConstants.Crocodile.MOUTH_SLAM_COOLDOWN_TICKS);
                            }
                        }
                        case OWAttackIds.ORCA_TAIL_SLAP -> {
                            if (entity instanceof net.tiew.operationWild.entity.animals.aquatic.OrcaEntity orca) {
                                float factor = guardChargedRelease(player, entity, packet,
                                        net.tiew.operationWild.entity.attacks.OWAttacksConstants.Orca.TAIL_SLAP_ENERGY,
                                        0L, 0L, false);
                                if (factor < 0f) return;
                                if (!orca.performTailSlap()) {
                                    reject(player, entity, packet);
                                    return;
                                }
                                entity.startServerAttackCooldown(packet.attackId(),
                                        net.tiew.operationWild.entity.attacks.OWAttacksConstants.Orca.TAIL_SLAP_COOLDOWN_TICKS);
                            }
                        }
                        case OWAttackIds.CLAN_CALL -> {
                            if (entity instanceof net.tiew.operationWild.entity.animals.terrestrial.LionEntity lion)
                                lion.performClanCall();
                        }
                        case OWAttackIds.SHOULDER_BASH -> {
                            if (entity instanceof net.tiew.operationWild.entity.animals.terrestrial.ElephantEntity elephant)
                                elephant.performShoulderBash();
                        }
                        case OWAttackIds.ROCK_THROW -> {
                            if (entity instanceof net.tiew.operationWild.entity.animals.terrestrial.GorillaEntity gorilla)
                                gorilla.performRockThrow(packet.value());
                        }
                        case OWAttackIds.RIDER_LAUNCH -> {
                            if (entity instanceof net.tiew.operationWild.entity.animals.terrestrial.GorillaEntity gorilla)
                                gorilla.performRiderLaunch(packet.value());
                        }
                    }
                }
            }
        });
    }
}
