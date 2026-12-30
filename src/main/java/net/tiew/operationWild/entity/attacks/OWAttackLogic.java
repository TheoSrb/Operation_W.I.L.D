package net.tiew.operationWild.entity.attacks;

import net.minecraft.client.Minecraft;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.SpawnEggItem;
import net.minecraft.world.item.UseAnim;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.ComputeFovModifierEvent;
import net.neoforged.neoforge.client.event.InputEvent;
import net.neoforged.neoforge.client.event.ViewportEvent;
import net.neoforged.neoforge.network.PacketDistributor;
import net.tiew.operationWild.OperationWild;
import net.tiew.operationWild.entity.OWEntity;
import net.tiew.operationWild.entity.animals.aquatic.CrocodileEntity;
import net.tiew.operationWild.entity.animals.aquatic.OrcaEntity;
import net.tiew.operationWild.entity.animals.terrestrial.BoaEntity;
import net.tiew.operationWild.entity.animals.terrestrial.KangarooEntity;
import net.tiew.operationWild.entity.animals.terrestrial.KodiakEntity;
import net.tiew.operationWild.entity.animals.terrestrial.OrangutanEntity;
import net.tiew.operationWild.entity.animals.terrestrial.RedPandaEntity;
import net.tiew.operationWild.entity.animals.terrestrial.RhinocerosEntity;
import net.tiew.operationWild.entity.animals.terrestrial.TigerEntity;
import net.tiew.operationWild.entity.animals.aquatic.WalrusEntity;
import net.tiew.operationWild.entity.animals.aquatic.MantaEntity;
import net.tiew.operationWild.entity.animals.aquatic.HammerheadSharkEntity;
import net.tiew.operationWild.client.OWBountyClient;
import net.tiew.operationWild.networking.packets.to_server.OWAttackPacket;
import net.tiew.operationWild.networking.packets.to_server.OWSelectSecondaryAttackPacket;
import org.lwjgl.glfw.GLFW;

import java.util.List;

import java.util.HashMap;
import java.util.Map;

/**
 * Generic client-side input handler for all OW attacks.
 * Works for any OWEntity + any OWChargedAttack declared in OWAttacksHandler.
 * No changes needed here when adding a new attack — just add it to OWAttacksHandler.
 */
@EventBusSubscriber(modid = OperationWild.MOD_ID, bus = EventBusSubscriber.Bus.GAME, value = Dist.CLIENT)
public class OWAttackLogic {

    private static long shortChargeCooldownEndMs = -1L;
    // Shared state — read by renderers (TigerGhostRenderer, OWAttacksOverlay…)
    public static boolean isCharging = false;
    public static long chargeStartMs = -1L;
    public static Vec3 chargeDirection = Vec3.ZERO;

    // Wow effect : flash + zoom + shake lors du déclenchement d'un ultime
    public static long ultimateWowEffectStartMs = -1L;
    public static final long ULTIMATE_WOW_DURATION_MS = 700L;

    // Orca Tidal Rush — effet de rush caméra au déclenchement du bond
    public static long orcaTailSlapEffectStartMs = -1L;
    public static final long ORCA_TAIL_SLAP_SHAKE_MS = 420L;

    private static OWChargedAttack currentAttack = null;
    // Cooldown end timestamp — clé = pack(entityId, attackId), valeur = System.currentTimeMillis() de fin
    private static final Map<Long, Long> cooldownEndMs = new HashMap<>();
    // Timestamp de déclenchement des ultimes actifs — même clé packée
    private static final Map<Long, Long> ultimateActiveMs = new HashMap<>();
    // Cooldown de combo par entité — clé = entityId
    private static final Map<Integer, Long> comboEndMsByEntity = new HashMap<>();
    // ID de l'entité dont le Primal Dive targeting est actif (pour nettoyer ultimateActiveMs à l'annulation)
    public static int crocRidingEntityId = -1;

    // Timestamps des clics pour l'animation de rebond de la carte (toutes attaques)
    public static final Map<Integer, Long> clickAnimTimeByAttackId = new HashMap<>();
    public static long comboClickAnimTimeMs = -1L; // carte 0 (combo)

    public static final Map<Integer, Boolean> clickAnimInvalidByAttackId = new HashMap<>();
    public static boolean comboClickAnimInvalid = false;

    // ── Helpers per-entity ────────────────────────────────────────────────────
    private static long packKey(int entityId, int attackId) {
        return ((long) entityId << 32) | (attackId & 0xFFFFFFFFL);
    }
    private static long getCooldownEnd(int entityId, int attackId) {
        return cooldownEndMs.getOrDefault(packKey(entityId, attackId), -1L);
    }
    private static void setCooldownEnd(int entityId, int attackId, long endMs) {
        cooldownEndMs.put(packKey(entityId, attackId), endMs);
    }
    public static void shortenCooldown(int entityId, int attackId, long ms) {
        long end = getCooldownEnd(entityId, attackId);
        if (end == -1L) return;
        long now = System.currentTimeMillis();
        if (end <= now) return;
        setCooldownEnd(entityId, attackId, Math.max(now, end - ms));
    }
    private static long getUltimateStart(int entityId, int attackId) {
        return ultimateActiveMs.getOrDefault(packKey(entityId, attackId), -1L);
    }
    private static void setUltimateStart(int entityId, int attackId, long startMs) {
        ultimateActiveMs.put(packKey(entityId, attackId), startMs);
    }
    private static void removeUltimateStart(int entityId, int attackId) {
        ultimateActiveMs.remove(packKey(entityId, attackId));
    }

    // ── Temps de recharge commun aux cartes secondaires ───────────────────────
    //
    // Générique : rien ici ne connaît d'espèce en particulier. Toute bête qui porte plusieurs cartes
    // de clic droit et déclare une durée commune ({@code OWEntity#getSecondaryCooldownDuration})
    // les fait tenir sur un seul compteur, aujourd'hui le tigre et l'éléphant, demain les autres.

    /**
     * Clé de la prédiction locale des secondaires — une seule pour toutes les cartes de la bête.
     *
     * <p>Zéro est libre : les attaques sont numérotées à partir de 1, et la carte 0, celle du combo,
     * tient son délai dans une table à part.</p>
     */
    private static final int SHARED_SECONDARY_KEY = 0;

    public static boolean hasSharedSecondaryCooldown(OWEntity entity) {
        return entity.getSecondaryCooldownDuration() > 0
                && OWAttacksHandler.hasSwitchableSecondary(entity);
    }

    private static boolean isSharedSecondary(OWEntity entity, OWAttack attack) {
        return OWAttacksHandler.isSecondaryCard(attack) && hasSharedSecondaryCooldown(entity);
    }

    /**
     * Recharge restante [1..0] des cartes secondaires de cette bête.
     *
     * <p>Deux sources, et on retient la plus longue. L'entité fait autorité — le serveur seul décide
     * qu'un coup est parti, et sa valeur vaut pour tout client qui prend les rênes ensuite, y
     * compris un coéquipier qui monte en cours de route. La prédiction locale, elle, comble le
     * battement de tick entre le clic et le retour du serveur, pendant lequel la carte semblerait
     * encore prête.</p>
     */
    public static float getSharedSecondaryProgress(OWEntity entity) {
        if (entity.getSecondaryCooldownDuration() <= 0) return 0f;

        long serverRemaining = (long) entity.getSecondaryCooldown() * 50L;
        long totalMs = (long) entity.getSecondaryCooldownTotal() * 50L;
        long remaining = serverRemaining;
        long localEnd = getCooldownEnd(entity.getId(), SHARED_SECONDARY_KEY);
        if (localEnd != -1L) {
            long localRemaining = localEnd - System.currentTimeMillis();
            if (localRemaining > serverRemaining) {
                remaining = localRemaining;
                totalMs = sharedLocalDurationMs.getOrDefault(entity.getId(), totalMs);
            }
        }

        if (remaining <= 0L || totalMs <= 0L) return 0f;
        return Math.min(1f, (float) remaining / totalMs);
    }

    private static final Map<Integer, Long> sharedLocalDurationMs = new HashMap<>();

    /** Cette carte est-elle indisponible pour cause de recharge, commune ou propre ? */
    private static boolean isAttackOnCooldown(OWEntity entity, OWAttack attack) {
        if (isSharedSecondary(entity, attack)) return getSharedSecondaryProgress(entity) > 0f;
        long endMs = getCooldownEnd(entity.getId(), attack.getId());
        return endMs != -1L && System.currentTimeMillis() < endMs;
    }

    /** Arme la prédiction locale, sur le compteur commun quand la carte en relève. */
    private static void armCooldown(OWEntity entity, OWAttack attack) {
        if (isSharedSecondary(entity, attack)) {
            long durationMs = (long) entity.secondaryCooldownTicksFor(attack.getId()) * 50L;
            sharedLocalDurationMs.put(entity.getId(), durationMs);
            setCooldownEnd(entity.getId(), SHARED_SECONDARY_KEY, System.currentTimeMillis() + durationMs);
            return;
        }
        setCooldownEnd(entity.getId(), attack.getId(),
                System.currentTimeMillis() + (long) attack.getCooldownTicks() * 50L);
    }

    /**
     * Défait la prédiction locale d'une attaque que le serveur vient de refuser.
     *
     * <p>Le client arme le temps de recharge, la jauge de drain et l'effet de déclenchement sans
     * attendre la réponse — c'est ce qui rend la touche vive. Quand le serveur refuse (énergie ou
     * déverrouillage jugés sur SA copie de l'état, seule qui fasse foi), il faut tout rendre :
     * sinon le joueur entend son ultime partir, voit la carte se vider, et rien ne se produit.</p>
     */
    public static void rollbackRejectedAttack(int entityId, int attackId) {
        cooldownEndMs.remove(packKey(entityId, attackId));
        removeUltimateStart(entityId, attackId);
        ultimateWowEffectStartMs = -1L;

        Entity rejectedEntity = Minecraft.getInstance().level != null ? Minecraft.getInstance().level.getEntity(entityId) : null;
        if (rejectedEntity instanceof OWEntity rejectedOw && hasSharedSecondaryCooldown(rejectedOw)
                && OWAttacksHandler.getSecondaryAttacks(rejectedOw).stream().anyMatch(a -> a.getId() == attackId)) {
            cooldownEndMs.remove(packKey(entityId, SHARED_SECONDARY_KEY));
            sharedLocalDurationMs.remove(entityId);
        }
        if (rejectedEntity instanceof TigerEntity rejectedTiger) {
            if (attackId == OWAttacksHandler.ATTACK_JUMP_ID) rejectedTiger.cancelPredictedLeap();
            if (attackId == OWAttacksHandler.PRIMAL_ROAR_ID && isCharging && currentAttack != null
                    && currentAttack.getId() == attackId) {
                isCharging = false;
                currentAttack = null;
            }
            if (attackId == OWAttacksHandler.PRIMAL_ROAR_ID) rejectedTiger.setRoarCharging(false);
        }

        if (attackId == OWAttacksHandler.TOUCAN_LIFT_ID) net.tiew.operationWild.client.ToucanFlightController.cancelLift();
        if (attackId == OWAttacksHandler.MANTA_SPIN_ID && Minecraft.getInstance().level != null
                && Minecraft.getInstance().level.getEntity(entityId) instanceof MantaEntity manta) {
            manta.cancelPredictedSpin();
        }
        if (attackId == OWAttacksHandler.HAMMERHEAD_CONTRACT_ID) {
            OWBountyClient.onContractRejected();
        }
        if (attackId == OWAttacksHandler.NAP_ULTIMATE_ID && kodiakNapEntityId == entityId) {
            isKodiakNapping = false;
            kodiakNapEntityId = -1;
        }
        if (attackId == OWAttacksHandler.PRIMAL_DIVE_ID) {
            if (crocRidingEntityId == entityId) cancelCrocTargeting(attackId);
            crocGrabActiveStartMs = -1L;
        }
        if (attackId == OWAttacksHandler.CONSTRICT_ULTIMATE_ID && boaRidingEntityId == entityId) {
            cancelBoaTargeting(attackId);
        }

        recordAttackClick(attackId, true);
    }

    // ── Kodiak Bear Nap (ultime) state ───────────────────────────────────────
    public static boolean isKodiakNapping    = false;
    public static int     kodiakNapEntityId  = -1;

    // ── Croc Primal Dive targeting state ─────────────────────────────────────
    public static boolean isCrocTargeting      = false;
    public static int     crocTargetEntityId   = -1;
    public static long    crocTargetingStartMs = -1L;
    /** Start timestamp of the grab phase (phase 2), used to show the 10s drain on the card. */
    public static long    crocGrabActiveStartMs = -1L;

    // ── Boa "Étreinte Fatale" targeting state ───────────────────────────────
    public static boolean isBoaTargeting      = false;
    public static int     boaTargetEntityId   = -1;
    public static long    boaTargetingStartMs = -1L;
    public static int     boaRidingEntityId   = -1;

    public static long deathRollCooldownEndMs = -1L;

    // ── Kangourou « Tornade de Poings » : maintien local du clic droit ────────
    private static boolean kangarooWhirlwindHeld = false;
    // Phase d'amorce : touche pressée mais maintien minimal pas encore atteint (anti spam-clic).
    private static boolean kangarooWhirlwindPending = false;
    private static long    kangarooWhirlwindPressMs = -1L;
    private static OWAttack kangarooWhirlwindAttack = null;

    // ── Pilon Tellurique : suivi du plongeon pour déclencher la secousse à l'impact ──
    private static boolean kangarooWasTelluricStomping = false;

    private static final long   CLICK_ANIM_DURATION_MS = 200L;
    private static final float  CLICK_ANIM_PEAK_SCALE  = 1.22f;

    // ── Public queries used by overlays ──────────────────────────────────────

    /** ID of the attack currently being charged, or -1 if none. */
    public static int getCurrentAttackId() {
        return currentAttack != null ? currentAttack.getId() : -1;
    }

    /** Max charge duration for the active attack (used by ghost renderer). */
    public static long getCurrentMaxChargeMs() {
        return currentAttack != null ? currentAttack.getMaxChargeMs() : 3000L;
    }

    /** Whether the active attack should display a ghost preview. */
    public static boolean isShowGhost() {
        return currentAttack != null && currentAttack.isShowGhost();
    }

    /**
     * Progression restante [1..0] de la phase active d'un ultime.
     * 1.0 = vient d'être déclenché, 0.0 = terminé (ou pas actif).
     * Utilisé par l'overlay pour l'animation de drain de haut en bas.
     */
    public static float getUltimateActiveProgress(int entityId, int attackId) {
        long startMs = getUltimateStart(entityId, attackId);
        if (startMs == -1L) return 0f;
        OWAttack attack = OWAttackPacket.getAttack(attackId);
        if (attack == null || attack.getUltimateDurationMs() <= 0) return 0f;
        long elapsed = System.currentTimeMillis() - startMs;
        if (elapsed >= attack.getUltimateDurationMs()) {
            removeUltimateStart(entityId, attackId);
            return 0f;
        }
        return 1f - (float) elapsed / attack.getUltimateDurationMs();
    }

    /**
     * Cooldown fraction remaining for a given entity + attack.
     * 0.0 = ready to use, 1.0 = just triggered (full cooldown remaining).
     */
    public static float getCooldownProgress(int entityId, int attackId) {
        long endMs = getCooldownEnd(entityId, attackId);
        if (endMs == -1L) return 0f;
        long remaining = endMs - System.currentTimeMillis();
        if (remaining <= 0) return 0f;
        OWAttack attack = OWAttackPacket.getAttack(attackId);
        if (attack == null || attack.getCooldownTicks() == 0) return 0f;
        long totalMs = (long) attack.getCooldownTicks() * 50L;
        return Math.min(1f, (float) remaining / totalMs);
    }

    /**
     * Charge progress [0..1] for the currently charging attack.
     * 0 = not charging or just started, 1 = fully charged.
     */
    public static float getChargeProgress() {
        if (!isCharging || currentAttack == null) return 0f;
        long elapsed = System.currentTimeMillis() - chargeStartMs;
        return (float) Math.min((double) elapsed / currentAttack.getMaxChargeMs(), 1.0);
    }

    // ── Animation de rebond des cartes d'attaque ──────────────────────────────

    /** Enregistre un clic sur une carte d'attaque (ID ≥ 1). */
    public static long whaleVoyageCooldownMs(net.tiew.operationWild.entity.animals.aquatic.WhaleEntity whale) {
        long endMs = getCooldownEnd(whale.getId(), OWAttacksHandler.WHALE_ULTIMATE_ID);
        return endMs == -1L ? 0L : Math.max(0L, endMs - System.currentTimeMillis());
    }

    public static boolean launchWhaleVoyage(net.tiew.operationWild.entity.animals.aquatic.WhaleEntity whale, int targetX, int targetZ) {
        OWAttack attack = OWAttacksHandler.WhaleAttacks.ULTIMATE;
        if (whaleVoyageCooldownMs(whale) > 0L || !attack.isUnlocked(whale) || !whale.canUseUltimate()) {
            recordAttackClick(attack.getId(), true);
            return false;
        }
        PacketDistributor.sendToServer(new net.tiew.operationWild.networking.packets.to_server.WhaleVoyagePacket(whale.getId(),
                net.tiew.operationWild.networking.packets.to_server.WhaleVoyagePacket.ACTION_TARGET, targetX, targetZ));
        PacketDistributor.sendToServer(new OWAttackPacket(attack.getId(), OWAttackPacket.ACTION_EXECUTE, 0f));
        long now = System.currentTimeMillis();
        setCooldownEnd(whale.getId(), attack.getId(), now + (long) attack.getCooldownTicks() * 50L);
        recordAttackClick(attack.getId(), false);
        ultimateWowEffectStartMs = now;
        return true;
    }

    public static void recordAttackClick(int attackId, boolean invalid) {
        long now = System.currentTimeMillis();
        clickAnimTimeByAttackId.put(attackId, now);
        clickAnimInvalidByAttackId.put(attackId, invalid);
        if (invalid && attackId != OWAttacksHandler.MANTA_SPIN_ID) refusalLockUntilMs.put(attackId, now + REFUSAL_LOCK_MS);
    }

    public static final long REFUSAL_LOCK_MS = 300L;
    private static final Map<Integer, Long> refusalLockUntilMs = new HashMap<>();

    private static boolean isRefusalLocked(int attackId) {
        Long until = refusalLockUntilMs.get(attackId);
        return until != null && System.currentTimeMillis() < until;
    }

    /** Enregistre un clic sur la carte combo (carte 0). */
    public static void recordComboClick(boolean invalid) {
        comboClickAnimTimeMs = System.currentTimeMillis();
        comboClickAnimInvalid = invalid;
    }

    public static boolean isAttackClickInvalid(int attackId) {
        return Boolean.TRUE.equals(clickAnimInvalidByAttackId.get(attackId));
    }

    public static float getClickAnimProgress(int attackId) {
        Long t = clickAnimTimeByAttackId.get(attackId);
        if (t == null) return -1f;
        return (float)(System.currentTimeMillis() - t) / CLICK_ANIM_DURATION_MS;
    }

    /**
     * Facteur de scale oscillant doucement [~0.95..~1.05] pour les cartes en état "glow".
     * S'utilise en remplacement du scale fixe 1.0 quand une carte brille en continu.
     */
    public static float getGlowPulseScale() {
        return 1f + 0.05f * (float) Math.sin(System.currentTimeMillis() / 350.0 * Math.PI * 2);
    }

    // ── Retournement de carte secondaire ──────────────────────────────────────
    //
    // Générique : rien ici ne connaît d'espèce en particulier. Toute bête qui déclare plusieurs
    // cartes secondaires en hérite, aujourd'hui l'éléphant et demain les autres.

    public static final long SECONDARY_FLIP_DURATION_MS = 260L;

    /** Dernier changement de carte, pour borner la molette côté client comme le serveur le fait. */
    private static long lastSecondarySwitchMs = -1L;

    private static long secondaryFlipStartMs = -1L;
    private static int secondaryFlipEntityId = -1;
    private static int secondaryFlipFromId = -1;

    /** Arme le retournement, en retenant la carte qu'on quitte pour la montrer sur la 1re moitié. */
    public static void startSecondaryFlip(int entityId, int fromAttackId) {
        secondaryFlipStartMs = System.currentTimeMillis();
        secondaryFlipEntityId = entityId;
        secondaryFlipFromId = fromAttackId;
    }

    /** Progression [0..1] du retournement de cette entité, ou -1 si aucun n'est en cours. */
    public static float getSecondaryFlipProgress(int entityId) {
        if (secondaryFlipStartMs < 0 || secondaryFlipEntityId != entityId) return -1f;
        float p = (float) (System.currentTimeMillis() - secondaryFlipStartMs) / SECONDARY_FLIP_DURATION_MS;
        if (p >= 1f) {
            secondaryFlipStartMs = -1L;
            secondaryFlipEntityId = -1;
            secondaryFlipFromId = -1;
            return -1f;
        }
        return p;
    }

    /** Identifiant de la carte qu'on quitte, à dessiner tant que la tranche montre encore sa face. */
    public static int getSecondaryFlipFromId() {
        return secondaryFlipFromId;
    }

    /**
     * Écrasement horizontal de la carte pendant le retournement.
     *
     * <p>Un cosinus : la carte se met de profil à mi-course — largeur nulle — puis se rouvre sur son
     * autre face. C'est ce passage par zéro qui fait lire un <i>retournement</i> plutôt qu'un
     * simple écrasement. Un plancher évite la largeur strictement nulle, qui ne dessinerait rien du
     * tout et ferait clignoter la carte.</p>
     */
    public static float getSecondaryFlipScaleX(float progress) {
        return Math.max(0.04f, Math.abs((float) Math.cos(progress * Math.PI)));
    }

    /** Hauteur du petit bond, en pixels : une cloche, pleine à mi-retournement. */
    public static final float SECONDARY_FLIP_LIFT = 3.5f;

    public static float getSecondaryFlipLift(float progress) {
        return SECONDARY_FLIP_LIFT * (float) Math.sin(progress * Math.PI);
    }

    /**
     * Angle du pictogramme, en degrés : un <b>demi</b>-tour, au même rythme que la carte.
     *
     * <p>Rotation dans le plan de l'écran (axe Z) et non basculement sur la tranche : le
     * pictogramme figure une molette, et une molette tourne sur elle-même. L'écraser
     * horizontalement le faisait basculer comme une carte, ce qui n'a aucun sens pour cet objet.</p>
     */
    public static float getSecondaryFlipIconAngle(float progress) {
        return progress * 180f;
    }

    /**
     * Facteur de scale [1.0 .. PEAK .. 1.0] pour la carte d'une attaque (ID ≥ 1).
     * Retourne 1.0 si aucune animation en cours.
     */
    public static float getAttackClickScale(int attackId) {
        Long t = clickAnimTimeByAttackId.get(attackId);
        if (t == null) return 1f;
        float progress = (float)(System.currentTimeMillis() - t) / CLICK_ANIM_DURATION_MS;
        if (progress >= 1f) {
            clickAnimTimeByAttackId.remove(attackId);
            clickAnimInvalidByAttackId.remove(attackId);
            return 1f;
        }
        return 1f + (CLICK_ANIM_PEAK_SCALE - 1f) * (float) Math.sin(progress * Math.PI);
    }

    /**
     * Facteur de scale [1.0 .. PEAK .. 1.0] pour la carte combo (carte 0).
     * Retourne 1.0 si aucune animation en cours.
     */
    public static float getComboClickScale() {
        if (comboClickAnimTimeMs < 0) return 1f;
        float progress = (float)(System.currentTimeMillis() - comboClickAnimTimeMs) / CLICK_ANIM_DURATION_MS;
        if (progress >= 1f) { comboClickAnimTimeMs = -1L; return 1f; }
        return 1f + (CLICK_ANIM_PEAK_SCALE - 1f) * (float) Math.sin(progress * Math.PI);
    }

    // ── Effets de caméra pendant la charge ───────────────────────────────────

    // Réduction FOV maximale à charge complète (0.28 = -28%)
    private static final float MAX_FOV_REDUCTION  = 0.28f;
    // Roll maximal (en degrés) à charge complète
    private static final float MAX_CAMERA_ROLL    = 5.0f;
    // Amplitude du pulsing FOV quand la charge est au max
    private static final float FOV_PULSE_AMPLITUDE = 0.03f;
    // Fréquence du pulsing (ms)
    private static final float FOV_PULSE_PERIOD_MS = 400f;

    // Nouveau subscriber — détecte le dismount pendant une charge
    @SubscribeEvent
    public static void onClientTick(ClientTickEvent.Post event) {
        Minecraft mc = Minecraft.getInstance();

        // Grande Gueule : la carte cesse de se vider dès que la gueule est vide. Sa durée
        // théorique vaut pour le plus long des deux transports (50 s, un allié) ; sur une proie,
        // relâchée au bout de 10 s, la jauge aurait continué de descendre quarante secondes dans
        // le vide. On la coupe sur l'état réel de la bête plutôt que sur une durée figée.
        if (mc.player != null && mc.player.getRootVehicle() instanceof OrcaEntity orcaMouthCard) {
            boolean busy = orcaMouthCard.hasSwallowed()
                    || orcaMouthCard.getMouthLungeTicks() > 0
                    || orcaMouthCard.getMouthSpitTicks() > 0;
            if (!busy) removeUltimateStart(orcaMouthCard.getId(), OWAttacksHandler.BIG_MOUTH_ID);
        }

        // Pilon Tellurique : la fin du plongeon (stomping → non-stomping) déclenche la secousse d'impact.
        if (mc.player != null && mc.player.getRootVehicle() instanceof KangarooEntity kStomp) {
            boolean stomping = kStomp.isTelluricStomping();
            if (kangarooWasTelluricStomping && !stomping) {
                ultimateWowEffectStartMs = System.currentTimeMillis();
            }
            kangarooWasTelluricStomping = stomping;
        } else {
            kangarooWasTelluricStomping = false;
        }

        tickPeacockFeathers(mc);
        tickKomodoAcid(mc);
        tickRhinoCharge(mc);
        tickOrangutanLeap(mc);
        tickWalrusBlubber(mc);
        tickWhaleSiphon(mc);
        tickWalrusWall(mc);
        tickMantaSpin(mc);
        tickMantaVortex(mc);
        OWBountyClient.tick(mc);
        tickDeferredRightPress(mc);
        tickMoleToss(mc);
        tickFennecPounce(mc);
        tickToucanLift(mc);
        tickJellyfishArc(mc);

        if (peacockLinkAiming && (mc.player == null
                || !(mc.player.getRootVehicle() instanceof net.tiew.operationWild.entity.animals.terrestrial.PeacockEntity linkPeacock)
                || OWAttacksHandler.getActiveSecondary(linkPeacock) != OWAttacksHandler.PeacockAttacks.LIFE_LINK)) {
            peacockLinkAiming = false;
        }

        // Jet de Trompe : le robinet se ferme si le joueur quitte l'éléphant sans relâcher le clic.
        if (elephantSprayHeld && mc.player != null
                && !(mc.player.getRootVehicle() instanceof net.tiew.operationWild.entity.animals.terrestrial.ElephantEntity)) {
            elephantSprayHeld = false;
        }

        // Tornade de Poings : si le joueur n'est plus sur un kangourou, on lâche le maintien/amorce
        // (le serveur arrête déjà la rotation au démontage).
        if ((kangarooWhirlwindHeld || kangarooWhirlwindPending) && mc.player != null
                && !(mc.player.getRootVehicle() instanceof KangarooEntity)) {
            kangarooWhirlwindHeld = false;
            kangarooWhirlwindPending = false;
            kangarooWhirlwindAttack = null;
        }

        // Amorce de la tornade : une fois la touche tenue assez longtemps, on démarre réellement.
        if (kangarooWhirlwindPending && kangarooWhirlwindAttack != null && mc.player != null) {
            if (mc.player.getRootVehicle() instanceof KangarooEntity kangaroo) {
                boolean stillValid = kangaroo.getWhirlwindCooldownTicks() <= 0 && !kangaroo.isCombo();
                if (!stillValid) {
                    kangarooWhirlwindPending = false;
                    kangarooWhirlwindAttack = null;
                } else if (System.currentTimeMillis() - kangarooWhirlwindPressMs
                        >= OWAttacksConstants.Kangaroo.WHIRLWIND_HOLD_TO_START_MS) {
                    kangarooWhirlwindPending = false;
                    kangarooWhirlwindHeld = true;
                    PacketDistributor.sendToServer(
                            new OWAttackPacket(kangarooWhirlwindAttack.getId(), OWAttackPacket.ACTION_CHARGE_START, 0f));
                    recordAttackClick(kangarooWhirlwindAttack.getId(), false);
                    kangarooWhirlwindAttack = null;
                }
            }
        }

        if (mc.player == null || !isCharging || currentAttack == null) return;

        if (!(mc.player.getRootVehicle() instanceof OWEntity)) {
            isCharging = false;
            shortChargeCooldownEndMs = System.currentTimeMillis() + 300L;
            PacketDistributor.sendToServer(
                    new OWAttackPacket(currentAttack.getId(), OWAttackPacket.ACTION_CHARGE_CANCEL, 0f));
            currentAttack = null;
            return;
        }

        if (mc.player.getRootVehicle() instanceof OWEntity stunnedMount && net.tiew.operationWild.effect.OWStun.isStunned(stunnedMount)) {
            isCharging = false;
            PacketDistributor.sendToServer(new OWAttackPacket(currentAttack.getId(), OWAttackPacket.ACTION_CHARGE_CANCEL, 0f));
            currentAttack = null;
            return;
        }

        // Rugissement Primal : le cri part de lui-même au bout de l'amorce, bouton toujours enfoncé.
        // C'est le serveur qui le déclenche ; on ne lui envoie donc rien, on se contente de refermer
        // la charge locale au même instant. Sans cela le client resterait « en charge » tant que le
        // joueur tient le clic, l'anneau bloqué à plein et toute autre attaque refusée — et le
        // relâchement, quand il viendrait, partirait en annulation d'une charge déjà consommée.
        if (currentAttack.getId() == OWAttacksHandler.PRIMAL_ROAR_ID
                && System.currentTimeMillis() - chargeStartMs >= currentAttack.getMinChargeMs()) {
            OWChargedAttack fired = currentAttack;
            isCharging = false;
            currentAttack = null;
            recordAttackClick(fired.getId(), false);
            if (mc.player.getRootVehicle() instanceof OWEntity mount) {
                armCooldown(mount, fired);
            }
        }
    }

    @SubscribeEvent
    public static void onComputeFov(ComputeFovModifierEvent event) {
        applyTelluricStompFov(event);
        applySprintRushFov(event);
        applySlideFov(event);
        applyRhinoChargeFov(event);
        applyWalrusFov(event);
        applyMantaFov(event);
        applyHammerheadFov(event);
        // Wow effect : zoom rapide à l'activation d'un ultime
        if (ultimateWowEffectStartMs >= 0) {
            long elapsed = System.currentTimeMillis() - ultimateWowEffectStartMs;
            if (elapsed < ULTIMATE_WOW_DURATION_MS) {
                float t = (float) elapsed / ULTIMATE_WOW_DURATION_MS;
                // Zoom-in sur les 20 % puis retour normal sur les 30 % suivants
                float zoomPhase = t < 0.20f
                        ? (t / 0.20f)
                        : Math.max(0f, 1f - (t - 0.20f) / 0.30f);
                float reduction = 0.40f * zoomPhase;
                event.setNewFovModifier(event.getNewFovModifier() * (1.0f - reduction));
            } else {
                ultimateWowEffectStartMs = -1L;
            }
        }

        if (isCrocTargeting) {
            long elapsed = System.currentTimeMillis() - crocTargetingStartMs;
            float t = (float) Math.min(elapsed / 600.0, 1.0);
            float pulse = 0.04f * (float) Math.sin(System.currentTimeMillis() / 350.0 * Math.PI * 2);
            event.setNewFovModifier(event.getNewFovModifier() * (1.0f + 0.05f * t + pulse));
        }

        if (!isCharging || currentAttack == null || !currentAttack.hasCameraEffect()) return;
        float charge = getChargeProgress();
        if (charge <= 0f) return;

        float reduction = MAX_FOV_REDUCTION * charge;

        // Pulsing léger quand la charge est au maximum (>= 1.0)
        if (charge >= 1.0f) {
            float pulse = FOV_PULSE_AMPLITUDE
                    * (float) Math.sin((System.currentTimeMillis() % (long) FOV_PULSE_PERIOD_MS)
                    / FOV_PULSE_PERIOD_MS * 2.0 * Math.PI);
            reduction += pulse;
        }

        event.setNewFovModifier(event.getNewFovModifier() * (1.0f - reduction));
    }

    /**
     * Secousse de caméra de la Roulade de la Mort, pour le cavalier <b>comme</b> pour la proie.
     *
     * <p>Elle est pilotée par l'état synchronisé du crocodile et non par un horodatage local : tout
     * client concerné la ressent, y compris celui de la victime, et elle reste calée sur la rotation
     * réelle même si le paquet de déclenchement a mis du temps à revenir. Le siège du cavalier, lui,
     * reste d'aplomb — sans quoi trois tours complets renverraient la caméra dans tous les sens.</p>
     */
    private static void applyDeathRollShake(ViewportEvent.ComputeCameraAngles event) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null) return;
        if (!(mc.player.getRootVehicle() instanceof CrocodileEntity croc)) return;
        if (!croc.isDeathRolling()) return;

        int progress = croc.getDeathRollProgress();
        if (progress <= CrocodileEntity.DEATH_ROLL_WINDUP_TICKS) return;

        float spin = (float) (progress - CrocodileEntity.DEATH_ROLL_WINDUP_TICKS)
                / CrocodileEntity.DEATH_ROLL_SPIN_TICKS;
        // Cloche : montée franche au départ du tonneau, extinction douce à la sortie.
        float envelope = (float) Math.sin(Mth.clamp(spin, 0f, 1f) * Math.PI);
        float amplitude = envelope * (croc.getGrabbedTarget() == mc.player ? 9.0f : 5.0f);

        long t = System.currentTimeMillis();
        event.setRoll(event.getRoll()   + amplitude * 1.6f * (float) Math.sin(t / 45.0));
        event.setPitch(event.getPitch() + amplitude * 0.5f * (float) Math.sin(t / 33.0));
        event.setYaw(event.getYaw()     + amplitude * 0.5f * (float) Math.cos(t / 39.0));
    }

    /**
     * Kangourou monté : le Pilon Tellurique à la première personne.
     *
     * <p>Comme la Roulade de la Mort, l'effet est piloté par l'état synchronisé de la bête et non par
     * un horodatage local — il reste donc calé sur le geste réel, quelle que soit la durée de la
     * chute, et vaut pour tout client concerné. On ne touche qu'aux angles de <b>vue</b> : le regard
     * du joueur, lui, oriente le plongeon et doit rester intact.</p>
     */
    private static KangarooEntity riddenTelluricKangaroo() {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null) return null;
        if (!(mc.player.getRootVehicle() instanceof KangarooEntity kangaroo)) return null;
        if (!kangaroo.isTelluricStomping() && kangaroo.telluricStompOutroTicks <= 0) return null;
        return kangaroo;
    }

    private static void applyTelluricStompShake(ViewportEvent.ComputeCameraAngles event) {
        KangarooEntity kangaroo = riddenTelluricKangaroo();
        if (kangaroo == null) return;

        long t = System.currentTimeMillis();
        int phase = kangaroo.getTelluricStompPhase();

        switch (phase) {
            case KangarooEntity.STOMP_PHASE_WINDUP -> {
                // Grondement sourd qui monte pendant que la bête se ramasse.
                float build = Mth.clamp((float) kangaroo.telluricStompPhaseTicks
                        / OWAttacksConstants.Kangaroo.TELLURIC_STOMP_WINDUP_TICKS, 0f, 1f);
                float amplitude = build * build * 1.6f;
                event.setRoll(event.getRoll() + amplitude * (float) Math.sin(t / 26.0));
                event.setPitch(event.getPitch() + amplitude * 0.6f * (float) Math.cos(t / 31.0));
            }
            case KangarooEntity.STOMP_PHASE_LEAP -> {
                float fade = 1f - Mth.clamp((float) kangaroo.telluricStompPhaseTicks
                        / OWAttacksConstants.Kangaroo.TELLURIC_STOMP_LEAP_TICKS, 0f, 1f);
                float amplitude = fade * fade * 5.0f;
                event.setPitch(event.getPitch() - amplitude * 0.8f);
                event.setRoll(event.getRoll() + amplitude * (float) Math.sin(t / 24.0));
            }
            case KangarooEntity.STOMP_PHASE_HOVER -> {
                // Le calme avant la chute : un simple roulis, la caméra reprend son souffle.
                event.setRoll(event.getRoll() + 0.9f * (float) Math.sin(t / 220.0));
            }
            case KangarooEntity.STOMP_PHASE_DIVE -> {
                // Vibration qui s'intensifie à mesure que la semelle prend de la vitesse.
                float ramp = Mth.clamp(kangaroo.telluricStompPhaseTicks / 10f, 0f, 1f);
                float amplitude = 0.7f + 2.3f * ramp;
                event.setPitch(event.getPitch() + amplitude * 0.7f * (float) Math.sin(t / 18.0));
                event.setRoll(event.getRoll() + amplitude * (float) Math.sin(t / 21.0));
            }
            default -> {
                // Impact : secousse violente qui s'éteint sur la réception.
                float remaining = (float) kangaroo.telluricStompOutroTicks
                        / OWAttacksConstants.Kangaroo.TELLURIC_STOMP_OUTRO_TICKS;
                float amplitude = remaining * remaining * 17f;
                event.setYaw(event.getYaw() + amplitude * (float) Math.sin(t / 27.0));
                event.setPitch(event.getPitch() + amplitude * 0.9f * (float) Math.cos(t / 34.0));
                event.setRoll(event.getRoll() + amplitude * 0.7f * (float) Math.sin(t / 41.0));
            }
        }
    }

    private static final float SPRINT_RUSH_FOV_GAIN = 0.14f;

    private static void applySlideFov(ComputeFovModifierEvent event) {
        net.tiew.operationWild.entity.OWEntity piloted = net.tiew.operationWild.entity.OWRemotePilots.pilotedBy(event.getPlayer());
        net.tiew.operationWild.entity.OWEntity mount = piloted != null ? piloted
                : event.getPlayer().getVehicle() instanceof net.tiew.operationWild.entity.OWEntity ridden ? ridden : null;
        if (mount == null) return;
        float modifier = mount.slideFovModifier() * mount.glideFovModifier()
                * (mount instanceof net.tiew.operationWild.entity.OWSemiFlyingEntity flyer ? flyer.flightFovModifier() : 1f);
        if (modifier <= 1.001f) return;

        event.setNewFovModifier(event.getNewFovModifier() * modifier);
    }

    private static void applySprintRushFov(ComputeFovModifierEvent event) {
        float rush = net.tiew.operationWild.gui.OWWindRushOverlay.rushIntensity();
        if (rush <= 0.01f) return;

        event.setNewFovModifier(event.getNewFovModifier() * (1.0f + SPRINT_RUSH_FOV_GAIN * rush));
    }

    private static void applyTelluricStompFov(ComputeFovModifierEvent event) {
        KangarooEntity kangaroo = riddenTelluricKangaroo();
        if (kangaroo == null) return;

        int phase = kangaroo.getTelluricStompPhase();
        if (phase == KangarooEntity.STOMP_PHASE_WINDUP) {
            // Resserrement : la vue se ferme sur la bête qui se comprime. Volontairement discret —
            // le zoom d'activation d'ultime (ultimateWowEffectStartMs) tape déjà au même instant.
            float build = Mth.clamp((float) kangaroo.telluricStompPhaseTicks
                    / OWAttacksConstants.Kangaroo.TELLURIC_STOMP_WINDUP_TICKS, 0f, 1f);
            event.setNewFovModifier(event.getNewFovModifier() * (1.0f - 0.10f * build));
        } else if (phase == KangarooEntity.STOMP_PHASE_LEAP) {
            float fade = 1f - Mth.clamp((float) kangaroo.telluricStompPhaseTicks
                    / OWAttacksConstants.Kangaroo.TELLURIC_STOMP_LEAP_TICKS, 0f, 1f);
            event.setNewFovModifier(event.getNewFovModifier() * (1.0f + 0.26f * fade));
        } else if (phase == KangarooEntity.STOMP_PHASE_DIVE) {
            float ramp = Mth.clamp(kangaroo.telluricStompPhaseTicks / 12f, 0f, 1f);
            event.setNewFovModifier(event.getNewFovModifier() * (1.0f + 0.30f * ramp));
        } else if (kangaroo.telluricStompOutroTicks > 0) {
            float remaining = (float) kangaroo.telluricStompOutroTicks
                    / OWAttacksConstants.Kangaroo.TELLURIC_STOMP_OUTRO_TICKS;
            event.setNewFovModifier(event.getNewFovModifier() * (1.0f - 0.22f * remaining * remaining));
        }
    }

    /**
     * Éléphant monté : la brutalité du coup d'épaule à la première personne.
     *
     * <p>Pilotée par l'état synchronisé de la bête, comme la Roulade de la Mort et le Pilon
     * Tellurique : la secousse reste donc calée sur le geste réel, et vaut pour tout client
     * concerné. C'est elle qui porte l'essentiel de la violence — bien plus qu'une bascule du
     * modèle, qui à force ne fait que casser la silhouette.</p>
     */
    private static void applyShoulderBashShake(ViewportEvent.ComputeCameraAngles event) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null) return;
        if (!(mc.player.getRootVehicle()
                instanceof net.tiew.operationWild.entity.animals.terrestrial.ElephantEntity elephant)) return;

        int timer = elephant.getShoulderBashTimer();
        if (timer <= 0) return;

        int elapsed = OWAttacksConstants.Elephant.SHOULDER_BASH_DURATION_TICKS - timer;
        int windup = OWAttacksConstants.Elephant.SHOULDER_BASH_WINDUP_TICKS;
        int dashEnd = windup + OWAttacksConstants.Elephant.SHOULDER_BASH_DASH_TICKS;

        float amplitude;
        if (elapsed < windup) {
            // La bête se ramasse : un grondement qui monte, discret.
            amplitude = 1.4f * ((float) elapsed / windup);
        } else if (elapsed < dashEnd) {
            // Le choc, puis l'extinction sur la longueur du déport.
            float p = (float) (elapsed - windup) / (dashEnd - windup);
            amplitude = 9.0f * (1f - p) * (1f - p);
        } else {
            float p = (float) (elapsed - dashEnd)
                    / Math.max(1, OWAttacksConstants.Elephant.SHOULDER_BASH_RECOVER_TICKS);
            amplitude = 2.2f * (1f - p);
        }

        long t = System.currentTimeMillis();
        int side = elephant.getShoulderBashSide();
        event.setRoll(event.getRoll() + amplitude * 0.9f * side + amplitude * 0.5f * (float) Math.sin(t / 24.0));
        event.setPitch(event.getPitch() + amplitude * 0.55f * (float) Math.cos(t / 31.0));
        event.setYaw(event.getYaw() + amplitude * 0.45f * (float) Math.sin(t / 27.0));
    }

    @SubscribeEvent
    public static void onComputeCameraAngles(ViewportEvent.ComputeCameraAngles event) {
        applyDeathRollShake(event);
        applyTelluricStompShake(event);
        applyShoulderBashShake(event);
        applyRhinoChargeShake(event);
        applyWalrusShake(event);
        applyMantaRoll(event);
        if (orcaTailSlapEffectStartMs >= 0) {
            long elapsed = System.currentTimeMillis() - orcaTailSlapEffectStartMs;
            if (elapsed >= ORCA_TAIL_SLAP_SHAKE_MS) {
                orcaTailSlapEffectStartMs = -1L;
            } else if (elapsed >= 0) {
                float t = (float) elapsed / ORCA_TAIL_SLAP_SHAKE_MS;
                float fade = (1f - t) * (1f - t);
                float shake = fade * 2.6f * (float) Math.sin(System.currentTimeMillis() / 19.0);
                float kick = (float) Math.sin(Math.min(1f, t * 3f) * Math.PI) * 1.8f;
                event.setPitch(event.getPitch() - kick + shake * 0.6f);
                event.setRoll(event.getRoll() + shake);
            }
        }

        // Wow effect : tremblement violent décroissant à l'activation d'un ultime
        if (ultimateWowEffectStartMs >= 0) {
            long elapsed = System.currentTimeMillis() - ultimateWowEffectStartMs;
            if (elapsed < 800L) {
                float t = (float) elapsed / 800L;
                float amplitude = (1f - t) * (1f - t) * 18f;
                long tMs = System.currentTimeMillis();
                event.setYaw(event.getYaw()     + amplitude * (float) Math.sin(tMs / 28.0));
                event.setPitch(event.getPitch() + amplitude * (float) Math.cos(tMs / 38.0));
            }
        }

        if (isCrocTargeting) {
            long t = System.currentTimeMillis();
            float sway = 0.6f * (float) Math.sin(t / 650.0);
            event.setRoll(event.getRoll() + sway);
        }

        if (!isCharging || currentAttack == null || !currentAttack.hasCameraEffect()) return;
        float charge = getChargeProgress();
        if (charge <= 0f) return;

        // Roll progressif (bascule légère sur la droite)
        float roll = MAX_CAMERA_ROLL * charge;

        // Tremblement léger à charge maximale
        if (charge >= 1.0f) {
            long t = System.currentTimeMillis();
            roll += 0.8f * (float) Math.sin(t / 80.0);
        }

        event.setRoll(event.getRoll() + roll);
    }

    // ── Input handling ────────────────────────────────────────────────────────

    /**
     * Vrai quand le clic droit ne partira pas en Orbe de Soin : le joueur s'accroupit pour reposer
     * la bête, ou il tient un objet dont le clic droit est déjà pris. Sert au geste comme à
     * l'affichage, pour que la carte s'éteigne exactement quand l'attaque est indisponible.
     */
    public static boolean isHealOrbBlocked(Player player) {
        if (player.isShiftKeyDown() || playerHoldsUsableItem(player)) return true;

        // Seule une créature sous le viseur éteint la carte. Les blocs en sont exclus : à pied on en
        // vise un presque tout le temps — le sol suffit —, et la carte passait sa vie grisée pour
        // annoncer une indisponibilité qui ne dure qu'un pas de côté.
        net.minecraft.world.phys.HitResult hit = Minecraft.getInstance().hitResult;
        return hit != null && hit.getType() == net.minecraft.world.phys.HitResult.Type.ENTITY;
    }

    private static boolean playerHoldsUsableItem(Player player) {
        return net.tiew.operationWild.event.OWItemUseRestrictions.isUsableItem(player.getMainHandItem());
    }

    /**
     * Remaining progress [1..0] of the Primal Dive grab phase.
     * 1.0 = grab just started, 0.0 = finished / not active.
     * Drives the 10-s drain on the Primal Dive card after the second click.
     */
    public static float getCrocGrabActiveProgress(OWEntity entity) {
        if (crocGrabActiveStartMs < 0) return 0f;
        long elapsed = System.currentTimeMillis() - crocGrabActiveStartMs;
        if (elapsed > 500L && entity instanceof CrocodileEntity croc
                && !croc.isPrimalDiveLunging() && !croc.isGrabbing()) {
            crocGrabActiveStartMs = -1L;
            return 0f;
        }
        if (elapsed >= OWAttacksConstants.Crocodile.PRIMAL_DIVE_TARGETING_MS) {
            crocGrabActiveStartMs = -1L;
            return 0f;
        }
        return 1f - (float) elapsed / OWAttacksConstants.Crocodile.PRIMAL_DIVE_TARGETING_MS;
    }

    public static void cancelCrocTargeting(int attackId) {
        isCrocTargeting      = false;
        crocTargetEntityId   = -1;
        crocTargetingStartMs = -1L;
        crocGrabActiveStartMs = -1L;
        if (crocRidingEntityId != -1) removeUltimateStart(crocRidingEntityId, attackId);
        crocRidingEntityId   = -1;
    }

    // ── Kodiak Bear Nap ───────────────────────────────────────────────────────

    /**
     * Nettoyage côté client quand la sieste expire naturellement (25 s).
     * Appelé depuis l'overlay dès que getUltimateActiveProgress retourne 0 alors que isKodiakNapping est vrai.
     */
    public static void onKodiakNapExpired(int entityId, OWAttack attack) {
        isKodiakNapping   = false;
        kodiakNapEntityId = -1;
        setCooldownEnd(entityId, attack.getId(),
                System.currentTimeMillis() + (long) attack.getCooldownTicks() * 50L);
    }

    private static void handleKodiakNapKey(OWAttack attack, OWEntity owEntity) {
        int eid = owEntity.getId();

        if (isKodiakNapping && kodiakNapEntityId == eid) {
            // La sieste a peut-être déjà expiré naturellement côté client
            if (getUltimateActiveProgress(eid, attack.getId()) == 0f) {
                onKodiakNapExpired(eid, attack);
                recordAttackClick(attack.getId(), false);
                return;
            }
            // Annulation manuelle par le joueur
            isKodiakNapping   = false;
            kodiakNapEntityId = -1;
            removeUltimateStart(eid, attack.getId());
            setCooldownEnd(eid, attack.getId(),
                    System.currentTimeMillis() + (long) attack.getCooldownTicks() * 50L);
            PacketDistributor.sendToServer(
                    new OWAttackPacket(attack.getId(), OWAttackPacket.ACTION_EXECUTE, 0f));
            recordAttackClick(attack.getId(), false);
            return;
        }

        // Vérifications habituelles avant activation
        long endMs = getCooldownEnd(eid, attack.getId());
        if (endMs != -1L && System.currentTimeMillis() < endMs) {
            recordAttackClick(attack.getId(), true);
            return;
        }
        if (!attack.isUnlocked(owEntity)) {
            recordAttackClick(attack.getId(), true);
            return;
        }
        if (owEntity.getVitalEnergy() > owEntity.getVitalEnergyCapacity() - attack.getEnergyRequired()) {
            owEntity.canShowVitalEnergyLack = true;
            recordAttackClick(attack.getId(), true);
            return;
        }

        // Activation
        isKodiakNapping   = true;
        kodiakNapEntityId = eid;
        long now = System.currentTimeMillis();
        setUltimateStart(eid, attack.getId(), now);
        ultimateWowEffectStartMs = now;

        PacketDistributor.sendToServer(
                new OWAttackPacket(attack.getId(), OWAttackPacket.ACTION_EXECUTE, 0f));
        recordAttackClick(attack.getId(), false);
    }

    public static void cancelBoaTargeting(int attackId) {
        isBoaTargeting      = false;
        boaTargetEntityId   = -1;
        boaTargetingStartMs = -1L;
        boaRidingEntityId   = -1;
    }

    /** Ultime du Boa : 1er X arme le ciblage (point vert sur les grabables ≤3 blocs), 2e X valide la cible visée. */
    private static void handleBoaConstrictUltimateKey(OWAttack attack, OWEntity owEntity) {
        int eid = owEntity.getId();
        if (!isBoaTargeting) {
            long endMs = getCooldownEnd(eid, attack.getId());
            if (endMs != -1L && System.currentTimeMillis() < endMs) { recordAttackClick(attack.getId(), true); return; }
            if (!attack.isUnlocked(owEntity)) { recordAttackClick(attack.getId(), true); return; }
            if (owEntity.getVitalEnergy() > owEntity.getVitalEnergyCapacity() - attack.getEnergyRequired()) {
                owEntity.canShowVitalEnergyLack = true;
                recordAttackClick(attack.getId(), true);
                return;
            }

            isBoaTargeting      = true;
            boaTargetingStartMs = System.currentTimeMillis();
            boaTargetEntityId   = -1;
            boaRidingEntityId   = eid;

            setUltimateStart(eid, attack.getId(), System.currentTimeMillis());
            PacketDistributor.sendToServer(new OWAttackPacket(attack.getId(), OWAttackPacket.ACTION_EXECUTE, 0f));
            recordAttackClick(attack.getId(), false);

        } else {
            long elapsed = System.currentTimeMillis() - boaTargetingStartMs;
            if (elapsed >= OWAttacksConstants.Boa.CONSTRICT_ULT_TARGETING_MS) {
                cancelBoaTargeting(attack.getId());
                recordAttackClick(attack.getId(), true);
                return;
            }
            if (elapsed < 500L) { recordAttackClick(attack.getId(), true); return; }   // anti double-déclenchement
            if (boaTargetEntityId == -1) { recordAttackClick(attack.getId(), true); return; }

            ultimateWowEffectStartMs = System.currentTimeMillis();
            removeUltimateStart(eid, attack.getId());
            setCooldownEnd(eid, attack.getId(), System.currentTimeMillis() + (long) attack.getCooldownTicks() * 50L);

            PacketDistributor.sendToServer(new OWAttackPacket(
                    attack.getId(), OWAttackPacket.ACTION_EXECUTE_WITH_TARGET,
                    Float.intBitsToFloat(boaTargetEntityId)));

            cancelBoaTargeting(attack.getId());
            recordAttackClick(attack.getId(), false);
        }
    }

    private static void handleCrocPrimalDiveKey(OWAttack attack, OWEntity owEntity) {
        int eid = owEntity.getId();
        if (!isCrocTargeting) {
            long endMs = getCooldownEnd(eid, attack.getId());
            if (endMs != -1L && System.currentTimeMillis() < endMs) {
                recordAttackClick(attack.getId(), true);
                return;
            }
            if (!attack.isUnlocked(owEntity)) {
                recordAttackClick(attack.getId(), true);
                return;
            }
            if (owEntity.getVitalEnergy() > owEntity.getVitalEnergyCapacity() - attack.getEnergyRequired()) {
                owEntity.canShowVitalEnergyLack = true;
                recordAttackClick(attack.getId(), true);
                return;
            }
            if (!(owEntity instanceof CrocodileEntity diveCroc) || !diveCroc.isInWaterForPrimalDive()) {
                recordAttackClick(attack.getId(), true);
                if (Minecraft.getInstance().player != null) {
                    Minecraft.getInstance().player.displayClientMessage(
                            net.minecraft.network.chat.Component.translatable("message.ow.crocodile.dive_need_water"), true);
                }
                return;
            }

            isCrocTargeting      = true;
            crocTargetingStartMs = System.currentTimeMillis();
            crocTargetEntityId   = -1;
            crocRidingEntityId   = eid;

            setUltimateStart(eid, attack.getId(), System.currentTimeMillis());

            PacketDistributor.sendToServer(
                    new OWAttackPacket(attack.getId(), OWAttackPacket.ACTION_EXECUTE, 0f));
            recordAttackClick(attack.getId(), false);

        } else {
            long elapsed = System.currentTimeMillis() - crocTargetingStartMs;

            if (elapsed >= OWAttacksConstants.Crocodile.PRIMAL_DIVE_TARGETING_MS) {
                cancelCrocTargeting(attack.getId());
                recordAttackClick(attack.getId(), true);
                return;
            }
            // Simple garde anti-rebond : il ne s'agit que d'éviter qu'un seul appui physique ne
            // vaille à la fois l'armement et le déclenchement. La seconde pleine d'avant obligeait
            // à marteler la touche — tous les appuis de la première seconde étaient rejetés en
            // silence, et le verrouillage semblait ne marcher qu'un coup sur trois.
            if (elapsed < 220L) {
                recordAttackClick(attack.getId(), true);
                return;
            }
            if (crocTargetEntityId == -1) {
                recordAttackClick(attack.getId(), true);
                return;
            }

            ultimateWowEffectStartMs = System.currentTimeMillis();
            crocGrabActiveStartMs    = System.currentTimeMillis();

            removeUltimateStart(eid, attack.getId());
            setCooldownEnd(eid, attack.getId(),
                    System.currentTimeMillis() + (long) attack.getCooldownTicks() * 50L);

            PacketDistributor.sendToServer(new OWAttackPacket(
                    attack.getId(),
                    OWAttackPacket.ACTION_EXECUTE_WITH_TARGET,
                    Float.intBitsToFloat(crocTargetEntityId)));

            isCrocTargeting      = false;
            crocTargetEntityId   = -1;
            crocTargetingStartMs = -1L;
            crocRidingEntityId   = -1;
            recordAttackClick(attack.getId(), false);
        }
    }

    /**
     * Toggle client des Crochets Venimeux du Boa.
     * Un clic l'arme, un autre la désarme. Bloqué pendant le cooldown ou si le joueur tient un objet utilisable.
     * L'état réel (armé / cooldown) est synchronisé depuis l'entité ; on n'envoie qu'un packet de toggle.
     */
    private static void handleBoaVenomToggle(OWAttack attack, BoaEntity boa, Player player) {
        if (boa.isVenomArmed()) {
            // Désarmement : toujours autorisé
            PacketDistributor.sendToServer(
                    new OWAttackPacket(attack.getId(), OWAttackPacket.ACTION_EXECUTE, 0f));
            recordAttackClick(attack.getId(), false);
            return;
        }

        // Armement : refusé pendant le cooldown, si pas assez d'énergie, ou si un objet utilisable est tenu
        if (boa.getVenomCooldownTicks() > 0) {
            recordAttackClick(attack.getId(), true);
            return;
        }
        if (playerHoldsUsableItem(player)) {
            recordAttackClick(attack.getId(), true);
            return;
        }
        if (boa.getVitalEnergy() > boa.getVitalEnergyCapacity() - attack.getEnergyRequired()) {
            boa.canShowVitalEnergyLack = true;
            recordAttackClick(attack.getId(), true);
            return;
        }

        PacketDistributor.sendToServer(
                new OWAttackPacket(attack.getId(), OWAttackPacket.ACTION_EXECUTE, 0f));
        recordAttackClick(attack.getId(), false);
    }

    private static long hippoRollStartedMs = 0L;

    private static void handleHippoRollToggle(OWAttack attack,
                                              net.tiew.operationWild.entity.animals.aquatic.HippopotamusEntity hippo,
                                              Player player) {
        if (hippo.isRolling()) {
            if (System.currentTimeMillis() - hippoRollStartedMs < REFUSAL_LOCK_MS) return;
            PacketDistributor.sendToServer(
                    new OWAttackPacket(attack.getId(), OWAttackPacket.ACTION_EXECUTE, 0f));
            recordAttackClick(attack.getId(), false);
            return;
        }

        if (getSharedSecondaryProgress(hippo) > 0f || hippo.isRollStaggered() || hippo.isFuryWindup()
                || hippo.isInWater() || hippo.isSitting() || playerHoldsUsableItem(player)) {
            recordAttackClick(attack.getId(), true);
            return;
        }
        if (!hippo.isRiverFuryActive()
                && hippo.getVitalEnergy() > hippo.getVitalEnergyCapacity() - attack.getEnergyRequired()) {
            hippo.canShowVitalEnergyLack = true;
            recordAttackClick(attack.getId(), true);
            return;
        }

        PacketDistributor.sendToServer(
                new OWAttackPacket(attack.getId(), OWAttackPacket.ACTION_EXECUTE, 0f));
        hippoRollStartedMs = System.currentTimeMillis();
        recordAttackClick(attack.getId(), false);
    }

    /**
     * Kangourou — Tornade de Poings : attaque secondaire MAINTENUE sur le clic droit.
     * Press → démarre la rotation ; release → l'arrête. Toute la machine d'état (rotation /
     * cooldown) vit sur l'entité ; on n'envoie que des packets start/stop.
     */
    private static void handleKangarooWhirlwind(OWAttack attack, KangarooEntity kangaroo, Player player, int action) {
        if (action == GLFW.GLFW_PRESS) {
            if (kangarooWhirlwindHeld || kangarooWhirlwindPending) return;
            if (kangaroo.getWhirlwindCooldownTicks() > 0) { recordAttackClick(attack.getId(), true); return; }
            if (kangaroo.isCombo()) { recordAttackClick(attack.getId(), true); return; }
            if (playerHoldsUsableItem(player)) { recordAttackClick(attack.getId(), true); return; }
            if (kangaroo.getVitalEnergy() > kangaroo.getVitalEnergyCapacity() - attack.getEnergyRequired()) {
                kangaroo.canShowVitalEnergyLack = true;
                recordAttackClick(attack.getId(), true);
                return;
            }

            // On n'amorce que le maintien : la tornade ne démarrera (côté serveur) qu'une fois
            // la touche tenue WHIRLWIND_HOLD_TO_START_MS (voir onClientTick). Empêche le spam-clic.
            kangarooWhirlwindPending = true;
            kangarooWhirlwindPressMs = System.currentTimeMillis();
            kangarooWhirlwindAttack = attack;

        } else if (action == GLFW.GLFW_RELEASE) {
            if (kangarooWhirlwindHeld) {
                kangarooWhirlwindHeld = false;
                PacketDistributor.sendToServer(
                        new OWAttackPacket(attack.getId(), OWAttackPacket.ACTION_CHARGE_CANCEL, 0f));
            } else if (kangarooWhirlwindPending) {
                // Relâché avant le seuil de maintien : rien ne se passe (feedback « clic invalide »).
                kangarooWhirlwindPending = false;
                kangarooWhirlwindAttack = null;
                recordAttackClick(attack.getId(), true);
            }
        }
    }

    /**
     * Changement de carte secondaire : modificateur maintenu + molette.
     *
     * <p>L'événement est annulé pour que la barre d'inventaire ne défile pas en même temps — le
     * joueur monté garde ses objets en main, il ne veut que retourner la carte. Sans monture, sans
     * pilotage ou sur une espèce à carte unique, on laisse la molette tranquille.</p>
     */
    @SubscribeEvent
    public static void onMouseScroll(InputEvent.MouseScrollingEvent event) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.screen != null) return;
        if (!net.tiew.operationWild.core.OWKeysBinding.OW_SWITCH_ATTACK.isDown()) return;
        if (!(mc.player.getRootVehicle() instanceof OWEntity owEntity)) return;
        if (owEntity.getPassengers().indexOf(mc.player) != 0) return;
        if (!owEntity.canPilotAttacks(mc.player)) return;

        int count = OWAttacksHandler.getSecondaryAttacks(owEntity).size();
        if (count <= 1) return;

        double scroll = event.getScrollDeltaY();
        if (scroll == 0) return;

        // Charge en cours : la molette est avalée sans rien changer. Le serveur refuse déjà le
        // changement, mais sans ce retour la carte se retournerait côté client sur une prédiction
        // que le serveur ne suivra pas.
        if (isCharging) {
            event.setCanceled(true);
            return;
        }

        // Délai entre deux changements. On avale quand même le cran de molette : pendant la demi
        // seconde d'attente, le joueur tient toujours la touche, et laisser la barre d'inventaire
        // défiler à sa place serait pire que de ne rien faire.
        long now = System.currentTimeMillis();
        if (now - lastSecondarySwitchMs < OWEntity.SECONDARY_SWITCH_COOLDOWN_TICKS * 50L) {
            event.setCanceled(true);
            return;
        }
        lastSecondarySwitchMs = now;

        int step = scroll > 0 ? -1 : 1;
        int next = Math.floorMod(owEntity.getSecondaryAttackIndex() + step, count);

        // La carte quittée est retenue AVANT le changement d'index : c'est elle que le
        // retournement montre tant qu'on voit encore sa face.
        OWAttack leaving = OWAttacksHandler.getActiveSecondary(owEntity);

        // Prédiction locale : la carte se retourne à l'instant du cran de molette. Le serveur
        // renvoie l'index retenu juste après, et c'est lui qui fait foi.
        owEntity.setSecondaryAttackIndex(next);
        PacketDistributor.sendToServer(new OWSelectSecondaryAttackPacket(next));

        startSecondaryFlip(owEntity.getId(), leaving != null ? leaving.getId() : -1);

        event.setCanceled(true);
    }

    private static long lionessBiteSentMs = -1L;

    private static boolean handleLionessLatchInput(net.tiew.operationWild.entity.animals.terrestrial.LionEntity lioness,
                                                   Player player, InputEvent.MouseButton.Pre event) {
        if (event.getAction() != GLFW.GLFW_PRESS) return lioness.isLatchActive();
        OWAttack leap = OWAttacksHandler.LionAttacks.HUNTING_LEAP;

        if (event.getButton() == GLFW.GLFW_MOUSE_BUTTON_LEFT) {
            if (!lioness.isLatchActive()) return false;
            long now = System.currentTimeMillis();
            if (lioness.getLatchPhase() == net.tiew.operationWild.entity.animals.terrestrial.LionEntity.LATCH_HOLD
                    && now - lionessBiteSentMs >= OWAttacksConstants.Lion.BITE_COOLDOWN_TICKS * 50L) {
                lionessBiteSentMs = now;
                PacketDistributor.sendToServer(new OWAttackPacket(leap.getId(), OWAttackPacket.ACTION_LATCH_BITE, 0f));
            }
            return true;
        }

        if (event.getButton() != GLFW.GLFW_MOUSE_BUTTON_RIGHT) return lioness.isLatchActive();

        if (lioness.isLatchActive()) {
            PacketDistributor.sendToServer(new OWAttackPacket(leap.getId(), OWAttackPacket.ACTION_EXECUTE, 0f));
            recordAttackClick(leap.getId(), false);
            return true;
        }
        if (lioness.getLatchPhase() != net.tiew.operationWild.entity.animals.terrestrial.LionEntity.LATCH_NONE) return true;

        if (playerHoldsUsableItem(player)) return false;
        if (isCharging || lioness.isAttackLocked() || lioness.isSecondaryOnCooldown()) {
            recordAttackClick(leap.getId(), true);
            return true;
        }
        if (lioness.getVitalEnergy() > lioness.getVitalEnergyCapacity() - leap.getEnergyRequired()) {
            lioness.canShowVitalEnergyLack = true;
            recordAttackClick(leap.getId(), true);
            return true;
        }
        int targetId = lioness.getClientLeapTargetId();
        if (targetId < 0) {
            recordAttackClick(leap.getId(), true);
            return true;
        }

        PacketDistributor.sendToServer(new OWAttackPacket(leap.getId(), OWAttackPacket.ACTION_EXECUTE_WITH_TARGET,
                Float.intBitsToFloat(targetId)));
        recordAttackClick(leap.getId(), false);
        return true;
    }

    public static boolean peacockLinkAiming = false;
    private static long peacockLinkPressMs = 0L;
    private static final long PEACOCK_LINK_TAP_MS = 300L;

    public static boolean isPeacockLinkAiming() {
        return peacockLinkAiming;
    }

    private static void handlePeacockLifeLink(OWAttack attack,
                                              net.tiew.operationWild.entity.animals.terrestrial.PeacockEntity peacock,
                                              Player player, int action) {
        if (action == GLFW.GLFW_PRESS) {
            if (peacockLinkAiming) return;
            boolean engaged = peacock.isLinking() || peacock.isSelectingLink();
            if (!engaged && (isCharging || peacock.isCombo() || peacock.isAttackLocked() || peacock.isSweeping()
                    || peacock.isGliding() || peacock.isSecondaryOnCooldown() || playerHoldsUsableItem(player))) {
                recordAttackClick(attack.getId(), true);
                return;
            }
            peacockLinkAiming = true;
            peacockLinkPressMs = System.currentTimeMillis();
            return;
        }

        if (action != GLFW.GLFW_RELEASE || !peacockLinkAiming) return;
        peacockLinkAiming = false;
        long held = System.currentTimeMillis() - peacockLinkPressMs;

        if (peacock.isLinking()) {
            if (held <= PEACOCK_LINK_TAP_MS) {
                PacketDistributor.sendToServer(new OWAttackPacket(attack.getId(), OWAttackPacket.ACTION_EXECUTE, 0f));
                recordAttackClick(attack.getId(), false);
            }
            return;
        }

        net.tiew.operationWild.entity.OWEntity target = peacock.pickLinkTarget(player);
        if (target == null) {
            recordAttackClick(attack.getId(), true);
            return;
        }

        if (!peacock.isSelectingLink()
                && !net.tiew.operationWild.entity.animals.terrestrial.PeacockEntity.canDonate(target)) {
            player.playSound(net.minecraft.sounds.SoundEvents.NOTE_BLOCK_BASS.value(), 0.8f, 0.5f);
            recordAttackClick(attack.getId(), true);
            return;
        }

        boolean choosingReceiver = peacock.isSelectingLink() && target.getId() != peacock.getLinkDonorId();
        if (choosingReceiver && peacock.getVitalEnergy() > peacock.getVitalEnergyCapacity() - attack.getEnergyRequired()) {
            peacock.canShowVitalEnergyLack = true;
            recordAttackClick(attack.getId(), true);
            return;
        }

        PacketDistributor.sendToServer(new OWAttackPacket(attack.getId(), OWAttackPacket.ACTION_EXECUTE_WITH_TARGET,
                Float.intBitsToFloat(target.getId())));
        recordAttackClick(attack.getId(), false);
    }

    private static boolean giraffeBlessingHeld = false;

    private static void handleGiraffeBlessing(OWAttack attack,
                                              net.tiew.operationWild.entity.animals.terrestrial.GiraffeEntity giraffe,
                                              Player player) {
        if (!giraffe.canBless() || isCharging || giraffe.isAttackLocked() || playerHoldsUsableItem(player)) {
            recordAttackClick(attack.getId(), true);
            return;
        }
        if (giraffe.getVitalEnergy() > giraffe.getVitalEnergyCapacity() - attack.getEnergyRequired()) {
            giraffe.canShowVitalEnergyLack = true;
            recordAttackClick(attack.getId(), true);
            return;
        }
        net.minecraft.world.entity.LivingEntity target = giraffe.pickBlessingTarget(player);
        if (target == null) {
            player.playSound(net.minecraft.sounds.SoundEvents.NOTE_BLOCK_BASS.value(), 0.8f, 0.5f);
            recordAttackClick(attack.getId(), true);
            return;
        }
        PacketDistributor.sendToServer(new OWAttackPacket(attack.getId(), OWAttackPacket.ACTION_EXECUTE_WITH_TARGET,
                Float.intBitsToFloat(target.getId())));
        giraffeBlessingHeld = true;
        recordAttackClick(attack.getId(), false);
    }

    private static boolean elephantSprayHeld = false;

    private static boolean peacockFeatherHeld = false;
    private static boolean peacockFeatherQueued = false;
    private static boolean peacockFeatherCharging = false;
    private static long peacockFeatherChargeStartMs = 0L;
    private static int peacockLastVehicleId = -1;
    private static long peacockMountedAtMs = 0L;
    private static final long PEACOCK_MOUNT_GRACE_MS = 400L;

    public static float getFeatherChargeProgress() {
        if (!peacockFeatherCharging) return -1f;
        return Math.min(1f, (System.currentTimeMillis() - peacockFeatherChargeStartMs)
                / (float) OWAttacksConstants.Peacock.FEATHER_MIN_CHARGE_MS);
    }
    private static long peacockFeatherNextMs = 0L;
    private static final long PEACOCK_FEATHER_CADENCE_MS = OWAttacksConstants.Peacock.FEATHER_CADENCE_TICKS * 50L;

    private static boolean canClientShootFeather(net.tiew.operationWild.entity.animals.terrestrial.PeacockEntity peacock, Player player) {
        if (peacock.getVitalEnergy() > peacock.getVitalEnergyCapacity() - OWAttacksConstants.Peacock.FEATHER_ENERGY) {
            peacock.canShowVitalEnergyLack = true;
            return false;
        }
        return peacock.canShootFeather() && !isCharging && !playerHoldsUsableItem(player)
                && Minecraft.getInstance().screen == null;
    }

    private static void handlePeacockFeather(OWAttack attack,
                                             net.tiew.operationWild.entity.animals.terrestrial.PeacockEntity peacock,
                                             Player player, int action) {
        if (action == GLFW.GLFW_RELEASE) {
            peacockFeatherHeld = false;
            if (peacockFeatherCharging) {
                peacockFeatherCharging = false;
                if (canClientShootFeather(peacock, player) && System.currentTimeMillis() >= peacockFeatherNextMs) {
                    sendFeatherShot(attack);
                } else {
                    cancelFeatherCharge(attack);
                    recordAttackClick(attack.getId(), true);
                }
            }
            return;
        }
        if (action != GLFW.GLFW_PRESS) return;
        if (System.currentTimeMillis() - peacockMountedAtMs < PEACOCK_MOUNT_GRACE_MS) return;

        if (!canClientShootFeather(peacock, player)) {
            if (peacock.getFeatherStock() <= 0) player.playSound(net.minecraft.sounds.SoundEvents.NOTE_BLOCK_BASS.value(), 0.6f, 0.6f);
            recordAttackClick(attack.getId(), true);
            return;
        }
        peacockFeatherHeld = true;
        if (peacockFeatherCharging) return;
        if (!peacock.isFeatherAiming()) {
            peacockFeatherCharging = true;
            peacockFeatherChargeStartMs = System.currentTimeMillis();
            PacketDistributor.sendToServer(new OWAttackPacket(attack.getId(), OWAttackPacket.ACTION_CHARGE_START, 0f));
            return;
        }
        if (System.currentTimeMillis() >= peacockFeatherNextMs) sendFeatherShot(attack);
        else peacockFeatherQueued = true;
    }

    private static void cancelFeatherCharge(OWAttack attack) {
        peacockFeatherCharging = false;
        PacketDistributor.sendToServer(new OWAttackPacket(attack.getId(), OWAttackPacket.ACTION_CHARGE_CANCEL, 0f));
    }

    private static void sendFeatherShot(OWAttack attack) {
        PacketDistributor.sendToServer(new OWAttackPacket(attack.getId(), OWAttackPacket.ACTION_EXECUTE, 0f));
        recordAttackClick(attack.getId(), false);
        peacockFeatherNextMs = System.currentTimeMillis() + PEACOCK_FEATHER_CADENCE_MS;
        peacockFeatherQueued = false;
    }

    private static void tickPeacockFeathers(Minecraft mc) {
        int vehicleId = mc.player != null && mc.player.getVehicle() != null ? mc.player.getVehicle().getId() : -1;
        if (vehicleId != peacockLastVehicleId) {
            peacockLastVehicleId = vehicleId;
            peacockMountedAtMs = System.currentTimeMillis();
        }
        if (!peacockFeatherHeld && !peacockFeatherQueued && !peacockFeatherCharging) return;
        if (mc.player == null
                || !(mc.player.getVehicle() instanceof net.tiew.operationWild.entity.animals.terrestrial.PeacockEntity peacock)
                || peacock.getControllingPassenger() != mc.player
                || OWAttacksHandler.getActiveSecondary(peacock) != OWAttacksHandler.PeacockAttacks.FEATHER_VOLLEY) {
            if (peacockFeatherCharging) cancelFeatherCharge(OWAttacksHandler.PeacockAttacks.FEATHER_VOLLEY);
            peacockFeatherHeld = false;
            peacockFeatherQueued = false;
            return;
        }
        if (peacockFeatherHeld && GLFW.glfwGetMouseButton(mc.getWindow().getWindow(), GLFW.GLFW_MOUSE_BUTTON_RIGHT) != GLFW.GLFW_PRESS) {
            peacockFeatherHeld = false;
        }
        if (peacockFeatherCharging) {
            if (!canClientShootFeather(peacock, mc.player)) {
                cancelFeatherCharge(OWAttacksHandler.PeacockAttacks.FEATHER_VOLLEY);
                peacockFeatherHeld = false;
                return;
            }
            if (!peacockFeatherHeld) {
                peacockFeatherCharging = false;
                if (System.currentTimeMillis() >= peacockFeatherNextMs) sendFeatherShot(OWAttacksHandler.PeacockAttacks.FEATHER_VOLLEY);
                else cancelFeatherCharge(OWAttacksHandler.PeacockAttacks.FEATHER_VOLLEY);
                return;
            }
            if (System.currentTimeMillis() - peacockFeatherChargeStartMs < OWAttacksConstants.Peacock.FEATHER_MIN_CHARGE_MS) return;
            peacockFeatherCharging = false;
            sendFeatherShot(OWAttacksHandler.PeacockAttacks.FEATHER_VOLLEY);
            return;
        }
        if (System.currentTimeMillis() < peacockFeatherNextMs) return;

        if (!canClientShootFeather(peacock, mc.player)) {
            peacockFeatherHeld = false;
            peacockFeatherQueued = false;
            return;
        }
        if (peacockFeatherQueued || peacockFeatherHeld) sendFeatherShot(OWAttacksHandler.PeacockAttacks.FEATHER_VOLLEY);
    }

    private static boolean komodoAcidHeld = false;
    private static long komodoAcidNextMs = 0L;
    private static final long KOMODO_ACID_CADENCE_MS = OWAttacksConstants.KomodoDragon.ACID_CADENCE_TICKS * 50L;

    private static boolean canClientSpitAcid(net.tiew.operationWild.entity.animals.terrestrial.KomodoDragonEntity komodo, Player player) {
        if (komodo.getVitalEnergy() > komodo.getVitalEnergyCapacity() - OWAttacksConstants.KomodoDragon.ACID_ENERGY) {
            komodo.canShowVitalEnergyLack = true;
            return false;
        }
        return komodo.canSpitAcid() && !isCharging && !playerHoldsUsableItem(player)
                && Minecraft.getInstance().screen == null;
    }

    private static void handleKomodoAcid(OWAttack attack,
                                         net.tiew.operationWild.entity.animals.terrestrial.KomodoDragonEntity komodo,
                                         Player player, int action) {
        if (action == GLFW.GLFW_RELEASE) {
            komodoAcidHeld = false;
            return;
        }
        if (action != GLFW.GLFW_PRESS) return;
        if (System.currentTimeMillis() - peacockMountedAtMs < PEACOCK_MOUNT_GRACE_MS) return;

        if (!canClientSpitAcid(komodo, player)) {
            if (komodo.getAcidStock() <= 0) player.playSound(net.minecraft.sounds.SoundEvents.NOTE_BLOCK_BASS.value(), 0.6f, 0.6f);
            recordAttackClick(attack.getId(), true);
            return;
        }
        komodoAcidHeld = true;
        if (System.currentTimeMillis() >= komodoAcidNextMs) sendAcidSpit(attack);
    }

    private static void handleKomodoGaze(OWAttack attack,
                                         net.tiew.operationWild.entity.animals.terrestrial.KomodoDragonEntity komodo,
                                         Player player) {
        if (playerHoldsUsableItem(player)) return;
        net.minecraft.world.entity.Entity picked = pickGazeTarget(komodo, player);
        boolean locked = komodo.hasGazeLock();
        if (picked == null && !locked) {
            player.playSound(net.minecraft.sounds.SoundEvents.NOTE_BLOCK_BASS.value(), 0.6f, 0.6f);
            recordAttackClick(attack.getId(), true);
            return;
        }
        int id = picked != null ? picked.getId() : -1;
        PacketDistributor.sendToServer(new OWAttackPacket(attack.getId(), OWAttackPacket.ACTION_EXECUTE, Float.intBitsToFloat(id)));
        recordAttackClick(attack.getId(), false);
    }

    private static net.minecraft.world.entity.Entity pickGazeTarget(net.tiew.operationWild.entity.animals.terrestrial.KomodoDragonEntity komodo,
                                                                      Player player) {
        double range = OWAttacksConstants.KomodoDragon.GAZE_RANGE;
        net.minecraft.world.phys.Vec3 eye = player.getEyePosition();
        net.minecraft.world.phys.Vec3 look = player.getLookAngle();
        net.minecraft.world.phys.Vec3 end = eye.add(look.scale(range));
        net.minecraft.world.phys.HitResult block = player.level().clip(new net.minecraft.world.level.ClipContext(eye, end,
                net.minecraft.world.level.ClipContext.Block.COLLIDER, net.minecraft.world.level.ClipContext.Fluid.NONE, player));
        if (block.getType() != net.minecraft.world.phys.HitResult.Type.MISS) end = block.getLocation();
        net.minecraft.world.phys.AABB sweep = player.getBoundingBox().expandTowards(end.subtract(eye))
                .inflate(OWAttacksConstants.KomodoDragon.GAZE_PICK_INFLATE);
        net.minecraft.world.entity.Entity best = null;
        double bestScore = Double.MAX_VALUE;
        for (net.minecraft.world.entity.Entity entity : player.level().getEntities(player, sweep, komodo::isGazeCandidate)) {
            net.minecraft.world.phys.AABB box = entity.getBoundingBox().inflate(OWAttacksConstants.KomodoDragon.GAZE_PICK_INFLATE * 0.5);
            java.util.Optional<net.minecraft.world.phys.Vec3> hit = box.clip(eye, end);
            if (box.contains(eye)) hit = java.util.Optional.of(eye);
            if (hit.isEmpty()) continue;
            double score = eye.distanceToSqr(hit.get());
            if (score < bestScore) {
                bestScore = score;
                best = entity;
            }
        }
        return best;
    }

    private static void sendAcidSpit(OWAttack attack) {
        PacketDistributor.sendToServer(new OWAttackPacket(attack.getId(), OWAttackPacket.ACTION_EXECUTE, 0f));
        recordAttackClick(attack.getId(), false);
        komodoAcidNextMs = System.currentTimeMillis() + KOMODO_ACID_CADENCE_MS;
    }

    private static void tickKomodoAcid(Minecraft mc) {
        if (!komodoAcidHeld) return;
        if (mc.player == null
                || !(mc.player.getVehicle() instanceof net.tiew.operationWild.entity.animals.terrestrial.KomodoDragonEntity komodo)
                || komodo.getControllingPassenger() != mc.player
                || OWAttacksHandler.getActiveSecondary(komodo) != OWAttacksHandler.KomodoDragonAttacks.ACID_SPIT
                || GLFW.glfwGetMouseButton(mc.getWindow().getWindow(), GLFW.GLFW_MOUSE_BUTTON_RIGHT) != GLFW.GLFW_PRESS) {
            komodoAcidHeld = false;
            return;
        }
        if (System.currentTimeMillis() < komodoAcidNextMs) return;
        if (!canClientSpitAcid(komodo, mc.player)) {
            komodoAcidHeld = false;
            return;
        }
        sendAcidSpit(OWAttacksHandler.KomodoDragonAttacks.ACID_SPIT);
    }

    private static boolean rhinoChargeHeld = false;
    private static boolean rhinoChargeSent = false;

    private static void handleRhinoCharge(OWAttack attack, RhinocerosEntity rhinoceros, Player player, int action) {
        if (action == GLFW.GLFW_RELEASE) {
            releaseRhinoCharge(OWAttackPacket.ACTION_CHARGE_RELEASE);
            return;
        }
        if (action != GLFW.GLFW_PRESS || rhinoChargeHeld) return;
        if (rhinoceros.isChargeRunning()) {
            rhinoceros.brakeLocally();
            PacketDistributor.sendToServer(new OWAttackPacket(OWAttacksHandler.RHINO_CHARGE_ID, OWAttackPacket.ACTION_CHARGE_CANCEL, 0f));
            recordAttackClick(attack.getId(), false);
            return;
        }
        if (System.currentTimeMillis() - peacockMountedAtMs < PEACOCK_MOUNT_GRACE_MS) return;

        if (getSharedSecondaryProgress(rhinoceros) > 0f || !rhinoceros.canPrepareCharge() || isCharging
                || playerHoldsUsableItem(player)) {
            recordAttackClick(attack.getId(), true);
            return;
        }
        if (!rhinoceros.hasChargeEnergy()) {
            rhinoceros.canShowVitalEnergyLack = true;
            recordAttackClick(attack.getId(), true);
            return;
        }
        rhinoChargeHeld = true;
        rhinoChargeSent = false;
        tryStartRhinoCharge(rhinoceros);
    }

    private static void tryStartRhinoCharge(RhinocerosEntity rhinoceros) {
        if (rhinoChargeSent || rhinoceros.isCombo() || !rhinoceros.canPrepareCharge()) return;
        rhinoChargeSent = true;
        PacketDistributor.sendToServer(new OWAttackPacket(OWAttacksHandler.RHINO_CHARGE_ID, OWAttackPacket.ACTION_CHARGE_START, 0f));
        recordAttackClick(OWAttacksHandler.RHINO_CHARGE_ID, false);
    }

    private static void releaseRhinoCharge(byte action) {
        if (rhinoChargeHeld && rhinoChargeSent) {
            PacketDistributor.sendToServer(new OWAttackPacket(OWAttacksHandler.RHINO_CHARGE_ID, action, 0f));
        }
        rhinoChargeHeld = false;
        rhinoChargeSent = false;
    }

    private static void tickRhinoCharge(Minecraft mc) {
        if (!rhinoChargeHeld) return;
        if (mc.player == null || !(mc.player.getVehicle() instanceof RhinocerosEntity rhinoceros)
                || rhinoceros.getControllingPassenger() != mc.player) {
            rhinoChargeHeld = false;
            rhinoChargeSent = false;
            return;
        }
        if (mc.screen != null) {
            releaseRhinoCharge(OWAttackPacket.ACTION_CHARGE_CANCEL);
            return;
        }
        if (GLFW.glfwGetMouseButton(mc.getWindow().getWindow(), GLFW.GLFW_MOUSE_BUTTON_RIGHT) != GLFW.GLFW_PRESS) {
            releaseRhinoCharge(OWAttackPacket.ACTION_CHARGE_RELEASE);
            return;
        }
        tryStartRhinoCharge(rhinoceros);
    }

    private static long orangutanLeapStartMs = -1L;
    private static int orangutanLeapEntityId = -1;
    private static long orangutanSlamSentMs = 0L;

    public static boolean isOrangutanLeapCharging() {
        return orangutanLeapStartMs >= 0L;
    }

    public static int orangutanLeapEntityId() {
        return orangutanLeapEntityId;
    }

    public static float orangutanLeapHoldProgress() {
        if (!isOrangutanLeapCharging()) return 0f;
        long held = System.currentTimeMillis() - orangutanLeapStartMs;
        return net.minecraft.util.Mth.clamp(held / (float) OWAttacksConstants.Orangutan.LEAP_CHARGE_MAX_MS, 0f, 1f);
    }

    public static float orangutanLeapFactor() {
        if (!isOrangutanLeapCharging()) return 0f;
        long held = System.currentTimeMillis() - orangutanLeapStartMs;
        return net.minecraft.util.Mth.clamp((held - OWAttacksConstants.Orangutan.LEAP_CHARGE_MIN_MS)
                / (float) (OWAttacksConstants.Orangutan.LEAP_CHARGE_MAX_MS - OWAttacksConstants.Orangutan.LEAP_CHARGE_MIN_MS), 0f, 1f);
    }

    private static void handleOrangutanRight(OrangutanEntity orangutan, Player player, int action, OWAttack card) {
        if (action == GLFW.GLFW_RELEASE) {
            if (isOrangutanLeapCharging()) releaseOrangutanLeap(orangutan, player);
            return;
        }
        if (action != GLFW.GLFW_PRESS) return;

        int phase = orangutan.getGrabPhase();
        if (phase != OrangutanEntity.GRAB_NONE) {
            boolean canThrow = orangutan.isGrabbing() && phase != OrangutanEntity.GRAB_THROW;
            if (canThrow) {
                PacketDistributor.sendToServer(new OWAttackPacket(OWAttacksHandler.ORANGUTAN_GRAB_ID, OWAttackPacket.ACTION_EXECUTE,
                        OrangutanEntity.GRAB_ACTION_THROW));
            }
            recordAttackClick(OWAttacksHandler.ORANGUTAN_GRAB_ID, !canThrow);
            return;
        }
        if (card == null || isOrangutanLeapCharging()) return;

        boolean busy = isAttackOnCooldown(orangutan, card) || isCharging || playerHoldsUsableItem(player)
                || orangutan.getLeapState() != OrangutanEntity.LEAP_NONE
                || orangutan.getCanopyMode() != net.tiew.operationWild.entity.misc.OrangutanCanopy.NONE;
        if (busy) {
            recordAttackClick(card.getId(), true);
            return;
        }
        if (orangutan.lacksVitalEnergyFor(card.getEnergyRequired())) {
            orangutan.canShowVitalEnergyLack = true;
            recordAttackClick(card.getId(), true);
            return;
        }

        if (card.getId() == OWAttacksHandler.ORANGUTAN_GRAB_ID) {
            PacketDistributor.sendToServer(new OWAttackPacket(card.getId(), OWAttackPacket.ACTION_EXECUTE, OrangutanEntity.GRAB_ACTION_START));
            armCooldown(orangutan, card);
            recordAttackClick(card.getId(), false);
            return;
        }

        if (!orangutan.onGround() || orangutan.isCombo()) {
            recordAttackClick(card.getId(), true);
            return;
        }
        orangutanLeapStartMs = System.currentTimeMillis();
        orangutanLeapEntityId = orangutan.getId();
        PacketDistributor.sendToServer(new OWAttackPacket(card.getId(), OWAttackPacket.ACTION_CHARGE_START, 0f));
        recordAttackClick(card.getId(), false);
    }

    private static void releaseOrangutanLeap(OrangutanEntity orangutan, Player player) {
        long elapsed = System.currentTimeMillis() - orangutanLeapStartMs;
        float factor = orangutanLeapFactor();
        orangutanLeapStartMs = -1L;
        OWAttack leap = OWAttacksHandler.OrangutanAttacks.LEAP;
        boolean ready = elapsed >= OWAttacksConstants.Orangutan.LEAP_CHARGE_MIN_MS && orangutan.getId() == orangutanLeapEntityId
                && orangutan.onGround() && !orangutan.lacksVitalEnergyFor(leap.getEnergyRequired());
        if (!ready) {
            PacketDistributor.sendToServer(new OWAttackPacket(leap.getId(), OWAttackPacket.ACTION_CHARGE_CANCEL, 0f));
            recordAttackClick(leap.getId(), true);
            return;
        }
        PacketDistributor.sendToServer(new OWAttackPacket(leap.getId(), OWAttackPacket.ACTION_CHARGE_RELEASE, factor));
        armCooldown(orangutan, leap);
        orangutan.applyLeapLaunch(factor, player.getLookAngle());
    }

    private static void tickOrangutanLeap(Minecraft mc) {
        if (!isOrangutanLeapCharging()) return;
        boolean riding = mc.player != null && mc.level != null
                && mc.level.getEntity(orangutanLeapEntityId) instanceof OrangutanEntity orangutan
                && orangutan.getControllingPassenger() == mc.player;
        if (!riding || mc.screen != null || System.currentTimeMillis() - orangutanLeapStartMs > 30_000L) {
            orangutanLeapStartMs = -1L;
            PacketDistributor.sendToServer(new OWAttackPacket(OWAttacksHandler.ORANGUTAN_LEAP_ID, OWAttackPacket.ACTION_CHARGE_CANCEL, 0f));
            return;
        }
        if (GLFW.glfwGetMouseButton(mc.getWindow().getWindow(), GLFW.GLFW_MOUSE_BUTTON_RIGHT) != GLFW.GLFW_PRESS
                && mc.level.getEntity(orangutanLeapEntityId) instanceof OrangutanEntity orangutan) {
            releaseOrangutanLeap(orangutan, mc.player);
        }
    }

    private static boolean handleOrangutanLeft(OrangutanEntity orangutan, InputEvent.MouseButton.Pre event) {
        if (event.getButton() != GLFW.GLFW_MOUSE_BUTTON_LEFT) return false;
        boolean press = event.getAction() == GLFW.GLFW_PRESS;
        if (orangutan.getGrabPhase() != OrangutanEntity.GRAB_NONE) {
            long now = System.currentTimeMillis();
            if (press && orangutan.getGrabPhase() == OrangutanEntity.GRAB_HOLD && now - orangutanSlamSentMs >= 150L) {
                orangutanSlamSentMs = now;
                PacketDistributor.sendToServer(new OWAttackPacket(OWAttacksHandler.ORANGUTAN_GRAB_ID, OWAttackPacket.ACTION_EXECUTE,
                        OrangutanEntity.GRAB_ACTION_SLAM));
                recordAttackClick(OWAttacksHandler.ORANGUTAN_GRAB_ID, false);
            }
            return true;
        }
        if (orangutan.isLeaping()) {
            if (press && orangutan.canHeelDiveLocal()) {
                orangutan.applyHeelDiveLocal();
                PacketDistributor.sendToServer(new OWAttackPacket(OWAttacksHandler.ORANGUTAN_LEAP_ID, OWAttackPacket.ACTION_EXECUTE, 1f));
                recordAttackClick(OWAttacksHandler.ORANGUTAN_LEAP_ID, false);
            }
            return true;
        }
        return orangutan.getLeapState() != OrangutanEntity.LEAP_NONE || isOrangutanLeapCharging();
    }

    private static boolean whaleSiphonHeld = false;
    private static boolean whaleSiphonSent = false;

    private static void handleWhaleSiphon(OWAttack attack, net.tiew.operationWild.entity.animals.aquatic.WhaleEntity whale, Player player, int action) {
        if (action == GLFW.GLFW_RELEASE) {
            releaseWhaleSiphon();
            return;
        }
        if (action != GLFW.GLFW_PRESS || whaleSiphonHeld) return;
        if (getSharedSecondaryProgress(whale) > 0f || !whale.canSiphon() || isCharging || whale.isCombo()
                || playerHoldsUsableItem(player)) {
            recordAttackClick(attack.getId(), true);
            return;
        }
        if (!whale.hasSiphonEnergy()) {
            whale.canShowVitalEnergyLack = true;
            recordAttackClick(attack.getId(), true);
            return;
        }
        whaleSiphonHeld = true;
        whaleSiphonSent = true;
        PacketDistributor.sendToServer(new OWAttackPacket(OWAttacksHandler.WHALE_SECONDARY_ID, OWAttackPacket.ACTION_CHARGE_START, 0f));
        recordAttackClick(OWAttacksHandler.WHALE_SECONDARY_ID, false);
    }

    private static void releaseWhaleSiphon() {
        if (whaleSiphonHeld && whaleSiphonSent) {
            PacketDistributor.sendToServer(new OWAttackPacket(OWAttacksHandler.WHALE_SECONDARY_ID, OWAttackPacket.ACTION_CHARGE_RELEASE, 0f));
        }
        whaleSiphonHeld = false;
        whaleSiphonSent = false;
    }

    private static void tickWhaleSiphon(Minecraft mc) {
        if (!whaleSiphonHeld) return;
        if (mc.player == null || !(mc.player.getVehicle() instanceof net.tiew.operationWild.entity.animals.aquatic.WhaleEntity whale)
                || whale.getControllingPassenger() != mc.player) {
            whaleSiphonHeld = false;
            whaleSiphonSent = false;
            return;
        }
        if (mc.screen != null || !whale.isInWater() || GLFW.glfwGetMouseButton(mc.getWindow().getWindow(), GLFW.GLFW_MOUSE_BUTTON_RIGHT) != GLFW.GLFW_PRESS) releaseWhaleSiphon();
    }

    private static boolean walrusBlubberHeld = false;
    private static boolean walrusBlubberSent = false;

    private static void handleWalrusBlubber(OWAttack attack, WalrusEntity walrus, Player player, int action) {
        if (action == GLFW.GLFW_RELEASE) {
            releaseWalrusBlubber();
            return;
        }
        if (action != GLFW.GLFW_PRESS || walrusBlubberHeld) return;
        if (System.currentTimeMillis() - peacockMountedAtMs < PEACOCK_MOUNT_GRACE_MS) return;

        if (getSharedSecondaryProgress(walrus) > 0f || !walrus.canBraceBlubber() || isCharging
                || playerHoldsUsableItem(player)) {
            recordAttackClick(attack.getId(), true);
            return;
        }
        if (!walrus.hasBlubberEnergy()) {
            walrus.canShowVitalEnergyLack = true;
            recordAttackClick(attack.getId(), true);
            return;
        }
        walrusBlubberHeld = true;
        walrusBlubberSent = false;
        tryStartWalrusBlubber(walrus);
    }

    private static void tryStartWalrusBlubber(WalrusEntity walrus) {
        if (walrusBlubberSent || walrus.isCombo() || !walrus.canBraceBlubber()) return;
        walrusBlubberSent = true;
        PacketDistributor.sendToServer(new OWAttackPacket(OWAttacksHandler.WALRUS_BLUBBER_ID, OWAttackPacket.ACTION_CHARGE_START, 0f));
        recordAttackClick(OWAttacksHandler.WALRUS_BLUBBER_ID, false);
    }

    private static void releaseWalrusBlubber() {
        if (walrusBlubberHeld && walrusBlubberSent) {
            PacketDistributor.sendToServer(new OWAttackPacket(OWAttacksHandler.WALRUS_BLUBBER_ID, OWAttackPacket.ACTION_CHARGE_RELEASE, 0f));
        }
        walrusBlubberHeld = false;
        walrusBlubberSent = false;
    }

    private static void tickWalrusBlubber(Minecraft mc) {
        if (!walrusBlubberHeld) return;
        if (mc.player == null || !(mc.player.getVehicle() instanceof WalrusEntity walrus)
                || walrus.getControllingPassenger() != mc.player) {
            walrusBlubberHeld = false;
            walrusBlubberSent = false;
            return;
        }
        boolean pressed = GLFW.glfwGetMouseButton(mc.getWindow().getWindow(), GLFW.GLFW_MOUSE_BUTTON_RIGHT) == GLFW.GLFW_PRESS;
        if (mc.screen != null || !pressed) {
            releaseWalrusBlubber();
            return;
        }
        tryStartWalrusBlubber(walrus);
    }

    private static void tickWalrusWall(Minecraft mc) {
        if (mc.player == null || !(mc.player.getRootVehicle() instanceof WalrusEntity walrus)) return;
        long startMs = getUltimateStart(walrus.getId(), OWAttacksHandler.WALRUS_WALL_ID);
        if (startMs == -1L || walrus.isWallActive()) return;
        if (System.currentTimeMillis() - startMs > WALRUS_WALL_GRACE_MS) removeUltimateStart(walrus.getId(), OWAttacksHandler.WALRUS_WALL_ID);
    }

    private static final long WALRUS_WALL_GRACE_MS = 1500L;

    private static final long MANTA_VORTEX_GRACE_MS = 2500L;
    private static void handleMantaSpin(OWAttack attack, MantaEntity manta, Player player) {
        if (System.currentTimeMillis() - peacockMountedAtMs < PEACOCK_MOUNT_GRACE_MS) return;
        boolean chained = manta.canChainSpin();
        if (isCharging || playerHoldsUsableItem(player)
                || (!chained && (manta.isSpinning() || getSharedSecondaryProgress(manta) > 0f))) {
            recordAttackClick(attack.getId(), true);
            return;
        }
        if (chained && (!manta.isSpinReady() || !manta.canSpin())) {
            recordAttackClick(attack.getId(), !manta.bufferSpin());
            return;
        }
        if (!manta.canSpin()) {
            recordAttackClick(attack.getId(), true);
            return;
        }
        launchMantaSpin(manta);
    }

    private static void launchMantaSpin(MantaEntity manta) {
        if (!manta.hasSpinEnergy()) {
            manta.canShowVitalEnergyLack = true;
            recordAttackClick(OWAttacksHandler.MANTA_SPIN_ID, true);
            return;
        }
        manta.predictSpin();
        PacketDistributor.sendToServer(new OWAttackPacket(OWAttacksHandler.MANTA_SPIN_ID, OWAttackPacket.ACTION_EXECUTE, 0f));
        recordAttackClick(OWAttacksHandler.MANTA_SPIN_ID, false);
    }

    private static void handleOarfishCoil(OWAttack attack, net.tiew.operationWild.entity.animals.aquatic.OarfishEntity oarfish, Player player) {
        if (playerHoldsUsableItem(player)) return;
        if (oarfish.isCoiling()) {
            if (oarfish.getCoilPhase() == net.tiew.operationWild.entity.animals.aquatic.OarfishEntity.COIL_RELEASE) return;
            PacketDistributor.sendToServer(new OWAttackPacket(attack.getId(), OWAttackPacket.ACTION_EXECUTE, Float.intBitsToFloat(-1)));
            recordAttackClick(attack.getId(), false);
            return;
        }
        if (!oarfish.canCoil() || isCharging || oarfish.isAttackLocked()) {
            recordAttackClick(attack.getId(), true);
            return;
        }
        if (oarfish.getVitalEnergy() > oarfish.getVitalEnergyCapacity() - attack.getEnergyRequired()) {
            oarfish.canShowVitalEnergyLack = true;
            recordAttackClick(attack.getId(), true);
            return;
        }
        net.minecraft.world.entity.LivingEntity target = oarfish.pickCoilTarget(player);
        if (target == null || oarfish.coilBlockReason(target) != null) {
            player.playSound(net.minecraft.sounds.SoundEvents.NOTE_BLOCK_BASS.value(), 0.8f, 0.5f);
            recordAttackClick(attack.getId(), true);
            return;
        }
        PacketDistributor.sendToServer(new OWAttackPacket(attack.getId(), OWAttackPacket.ACTION_EXECUTE, Float.intBitsToFloat(target.getId())));
        recordAttackClick(attack.getId(), false);
    }

    private static void handleHammerheadContract(OWAttack attack, HammerheadSharkEntity shark, Player player) {
        if (OWBountyClient.isHeld() || System.currentTimeMillis() - peacockMountedAtMs < PEACOCK_MOUNT_GRACE_MS) return;
        if (isCharging || playerHoldsUsableItem(player)) {
            recordAttackClick(attack.getId(), true);
            return;
        }
        if (shark.hasContract()) {
            OWBountyClient.pressWithContract();
            return;
        }
        if (getSharedSecondaryProgress(shark) > 0f || !shark.canTrack()) {
            recordAttackClick(attack.getId(), true);
            return;
        }
        if (!shark.hasContractEnergy()) {
            shark.canShowVitalEnergyLack = true;
            recordAttackClick(attack.getId(), true);
            return;
        }
        OWBountyClient.beginHold(shark);
    }

    private static void applyHammerheadFov(ComputeFovModifierEvent event) {
        if (!(event.getPlayer().getVehicle() instanceof HammerheadSharkEntity shark)) return;
        float partialTick = Minecraft.getInstance().getTimer().getGameTimeDeltaPartialTick(true);
        float scan = shark.scanBlend(partialTick);
        float frenzy = shark.frenzyBlend(partialTick);
        if (scan <= 0f && frenzy <= 0f) return;
        event.setNewFovModifier(event.getNewFovModifier() * (1f + 0.1f * frenzy) * (1f - 0.06f * scan));
    }

    private static void tickMantaSpin(Minecraft mc) {
        if (mc.player == null || !(mc.player.getVehicle() instanceof MantaEntity manta)
                || manta.getControllingPassenger() != mc.player) return;
        if (manta.consumeBufferedSpin()) launchMantaSpin(manta);
    }

    private static void handleMantaVortexKey(OWAttack attack, MantaEntity manta) {
        if (manta.isVortexActive()) {
            if (!manta.isVortexCollapsible()) {
                recordAttackClick(attack.getId(), true);
                return;
            }
            removeUltimateStart(manta.getId(), attack.getId());
            PacketDistributor.sendToServer(new OWAttackPacket(attack.getId(), OWAttackPacket.ACTION_EXECUTE, 0f));
            recordAttackClick(attack.getId(), false);
            return;
        }
        long endMs = getCooldownEnd(manta.getId(), attack.getId());
        boolean recharging = endMs != -1L && System.currentTimeMillis() < endMs;
        if (recharging || isCharging || !attack.isUnlocked(manta) || !manta.canUseUltimate() || !manta.canCastVortex() || manta.isAttackLocked()) {
            recordAttackClick(attack.getId(), true);
            return;
        }
        if (manta.getVitalEnergy() > manta.getVitalEnergyCapacity() - attack.getEnergyRequired()) {
            manta.canShowVitalEnergyLack = true;
            recordAttackClick(attack.getId(), true);
            return;
        }
        launchMantaVortex(manta, attack);
    }

    private static void tickMantaVortex(Minecraft mc) {
        MantaEntity manta = mc.player != null && mc.player.getVehicle() instanceof MantaEntity ridden
                && ridden.getControllingPassenger() == mc.player ? ridden : null;
        if (manta == null) return;
        OWAttack vortex = OWAttacksHandler.MantaAttacks.VORTEX;
        long startMs = getUltimateStart(manta.getId(), vortex.getId());
        if (startMs != -1L && !manta.isVortexActive() && System.currentTimeMillis() - startMs > MANTA_VORTEX_GRACE_MS) {
            removeUltimateStart(manta.getId(), vortex.getId());
        }
    }

    private static void launchMantaVortex(MantaEntity manta, OWAttack vortex) {
        if (!net.tiew.operationWild.entity.misc.MantaVortexEntity.column(manta.level(), manta.getX(), manta.getY(0.5), manta.getZ()).valid()) {
            recordAttackClick(vortex.getId(), true);
            return;
        }
        PacketDistributor.sendToServer(new OWAttackPacket(vortex.getId(), OWAttackPacket.ACTION_EXECUTE, 0f));
        long now = System.currentTimeMillis();
        setCooldownEnd(manta.getId(), vortex.getId(), now + (long) vortex.getCooldownTicks() * 50L);
        setUltimateStart(manta.getId(), vortex.getId(), now);
        recordAttackClick(vortex.getId(), false);
        ultimateWowEffectStartMs = now;
    }

    private static void applyMantaFov(ComputeFovModifierEvent event) {
        if (!(event.getPlayer().getVehicle() instanceof MantaEntity manta)) return;
        float partialTick = Minecraft.getInstance().getTimer().getGameTimeDeltaPartialTick(true);
        float spin = manta.spinFov(partialTick);
        event.setNewFovModifier(event.getNewFovModifier() * (1.0f + 0.13f * spin));
    }

    private static void applyMantaRoll(ViewportEvent.ComputeCameraAngles event) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || !(mc.player.getRootVehicle() instanceof MantaEntity manta)) return;
        float roll = manta.spinCameraRoll((float) event.getPartialTick()) * 7f;
        roll *= net.tiew.operationWild.ClientConfig.CAMERA_SHAKE_INTENSITY.get().floatValue();
        if (Math.abs(roll) > 0.01f) event.setRoll(event.getRoll() + roll);
    }

    private static void applyWalrusShake(ViewportEvent.ComputeCameraAngles event) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || !(mc.player.getRootVehicle() instanceof WalrusEntity walrus)) return;

        float amplitude = walrus.getBlubberShake() * 4.5f;
        amplitude *= net.tiew.operationWild.ClientConfig.CAMERA_SHAKE_INTENSITY.get().floatValue();
        if (amplitude <= 0.01f) return;

        long t = System.currentTimeMillis();
        event.setRoll(event.getRoll() + amplitude * 0.6f * (float) Math.sin(t / 27.0));
        event.setPitch(event.getPitch() + amplitude * 0.7f * (float) Math.cos(t / 35.0));
        event.setYaw(event.getYaw() + amplitude * 0.35f * (float) Math.sin(t / 31.0));
    }

    private static void applyWalrusFov(ComputeFovModifierEvent event) {
        if (!(event.getPlayer().getVehicle() instanceof WalrusEntity walrus)) return;
        float hold = walrus.holdBlend(Minecraft.getInstance().getTimer().getGameTimeDeltaPartialTick(true));
        if (hold > 0f) event.setNewFovModifier(event.getNewFovModifier() * (1.0f - 0.07f * hold));
    }

    private static void applyRhinoChargeShake(ViewportEvent.ComputeCameraAngles event) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || !(mc.player.getRootVehicle() instanceof RhinocerosEntity rhinoceros)) return;

        float amplitude = rhinoceros.getChargeShake() * 6f + 0.7f * rhinoceros.getPawProgress() * rhinoceros.getPawProgress();
        if (rhinoceros.isChargeRunning()) amplitude += 0.55f * rhinoceros.chargeSpeedRatio();
        amplitude *= net.tiew.operationWild.ClientConfig.CAMERA_SHAKE_INTENSITY.get().floatValue();
        if (amplitude <= 0.01f) return;

        long t = System.currentTimeMillis();
        event.setRoll(event.getRoll() + amplitude * 0.6f * (float) Math.sin(t / 29.0));
        event.setPitch(event.getPitch() + amplitude * 0.7f * (float) Math.cos(t / 37.0));
        event.setYaw(event.getYaw() + amplitude * 0.35f * (float) Math.sin(t / 33.0));
    }

    private static void applyRhinoChargeFov(ComputeFovModifierEvent event) {
        if (!(event.getPlayer().getVehicle() instanceof RhinocerosEntity rhinoceros)) return;
        float paw = rhinoceros.getPawProgress();
        if (paw > 0f) event.setNewFovModifier(event.getNewFovModifier() * (1.0f - 0.12f * paw));
    }

    private static void handleColossalSquidMaelstrom(OWAttack attack,
                                                     net.tiew.operationWild.entity.animals.aquatic.ColossalSquidEntity squid,
                                                     Player player) {
        if (isAttackOnCooldown(squid, attack) || playerHoldsUsableItem(player) || squid.isBeached() || isCharging
                || squid.isCombo() || squid.isAttackLocked() || squid.isMaelstromAnimating()
                || squid.getGrabPhase() != net.tiew.operationWild.entity.animals.aquatic.ColossalSquidEntity.GRAB_NONE) {
            recordAttackClick(attack.getId(), true);
            return;
        }
        if (squid.getVitalEnergy() > squid.getVitalEnergyCapacity() - attack.getEnergyRequired()) {
            squid.canShowVitalEnergyLack = true;
            recordAttackClick(attack.getId(), true);
            return;
        }
        PacketDistributor.sendToServer(new OWAttackPacket(attack.getId(), OWAttackPacket.ACTION_EXECUTE, 0f));
        armCooldown(squid, attack);
        recordAttackClick(attack.getId(), false);
    }

    private static void handleCondorWind(OWAttack attack,
                                         net.tiew.operationWild.entity.animals.flying.CondorEntity condor,
                                         Player player) {
        if (!condor.canUseWind() || isCharging || condor.isCombo() || condor.isAttackLocked() || playerHoldsUsableItem(player)) {
            recordAttackClick(attack.getId(), true);
            return;
        }
        if (condor.getVitalEnergy() > condor.getVitalEnergyCapacity() - attack.getEnergyRequired()) {
            condor.canShowVitalEnergyLack = true;
            recordAttackClick(attack.getId(), true);
            return;
        }
        PacketDistributor.sendToServer(new OWAttackPacket(attack.getId(), OWAttackPacket.ACTION_EXECUTE, 0f));
        recordAttackClick(attack.getId(), false);
    }

    private static void handleCondorTalons(OWAttack attack,
                                           net.tiew.operationWild.entity.animals.flying.CondorEntity condor,
                                           Player player) {
        int phase = condor.getTalonPhase();
        boolean holding = phase == net.tiew.operationWild.entity.animals.flying.CondorEntity.TALON_CARRY
                || (phase == net.tiew.operationWild.entity.animals.flying.CondorEntity.TALON_GRAB && condor.isCarryingPrey());
        if (holding) {
            PacketDistributor.sendToServer(new OWAttackPacket(attack.getId(), OWAttackPacket.ACTION_EXECUTE, 0f));
            recordAttackClick(attack.getId(), false);
            return;
        }
        if (!condor.canUseTalons() || isCharging || condor.isCombo() || condor.isAttackLocked() || playerHoldsUsableItem(player)) {
            recordAttackClick(attack.getId(), true);
            return;
        }
        if (condor.getVitalEnergy() > condor.getVitalEnergyCapacity() - attack.getEnergyRequired()) {
            condor.canShowVitalEnergyLack = true;
            recordAttackClick(attack.getId(), true);
            return;
        }
        PacketDistributor.sendToServer(new OWAttackPacket(attack.getId(), OWAttackPacket.ACTION_EXECUTE, 0f));
        recordAttackClick(attack.getId(), false);
    }

    private static void handleColossalSquidGrab(OWAttack attack,
                                                net.tiew.operationWild.entity.animals.aquatic.ColossalSquidEntity squid,
                                                Player player, int action) {
        if (action == GLFW.GLFW_PRESS) {
            if (net.tiew.operationWild.event.ColossalSquidGrabAim.aiming) return;
            int phase = squid.getGrabPhase();
            if (phase == net.tiew.operationWild.entity.animals.aquatic.ColossalSquidEntity.GRAB_HOLD) {
                PacketDistributor.sendToServer(new OWAttackPacket(attack.getId(), OWAttackPacket.ACTION_EXECUTE, 0f));
                recordAttackClick(attack.getId(), false);
                return;
            }
            if (phase != net.tiew.operationWild.entity.animals.aquatic.ColossalSquidEntity.GRAB_NONE
                    || isAttackOnCooldown(squid, attack) || playerHoldsUsableItem(player) || squid.isBeached()
                    || isCharging || squid.isCombo() || squid.isAttackLocked() || squid.isMaelstromAnimating()) {
                recordAttackClick(attack.getId(), true);
                return;
            }
            if (squid.getVitalEnergy() > squid.getVitalEnergyCapacity() - attack.getEnergyRequired()) {
                squid.canShowVitalEnergyLack = true;
                recordAttackClick(attack.getId(), true);
                return;
            }
            net.tiew.operationWild.event.ColossalSquidGrabAim.start(squid);

        } else if (action == GLFW.GLFW_RELEASE && net.tiew.operationWild.event.ColossalSquidGrabAim.aiming) {
            boolean caught = net.tiew.operationWild.event.ColossalSquidGrabAim.release();
            if (caught) armCooldown(squid, attack);
            recordAttackClick(attack.getId(), !caught);
        }
    }

    /**
     * Éléphant — Jet de Trompe : press démarre l'action de trompe, release l'arrête.
     *
     * <p>C'est le serveur qui tranche entre aspirer et pulvériser, sur SA lecture du décor : lui
     * seul sait si de l'eau est vraiment à portée. Le client ne fait qu'ouvrir et fermer le
     * robinet.</p>
     */
    private static void handleElephantWaterSpray(OWAttack attack,
                                                 net.tiew.operationWild.entity.animals.terrestrial.ElephantEntity elephant,
                                                 Player player, int action) {
        if (action == GLFW.GLFW_PRESS) {
            if (elephantSprayHeld) return;
            if (elephant.isCombo() || elephant.isShoulderBashing() || elephant.isEarthquakeGesture()) {
                recordAttackClick(attack.getId(), true);
                return;
            }
            // La trompe n'arme jamais la recharge commune, mais elle la subit : le coup d'épaule
            // resterait sinon contournable d'un cran de molette.
            if (isAttackOnCooldown(elephant, attack)) {
                recordAttackClick(attack.getId(), true);
                return;
            }
            if (playerHoldsUsableItem(player)) {
                recordAttackClick(attack.getId(), true);
                return;
            }
            elephantSprayHeld = true;
            PacketDistributor.sendToServer(
                    new OWAttackPacket(attack.getId(), OWAttackPacket.ACTION_CHARGE_START, 0f));
            recordAttackClick(attack.getId(), elephant.getTrunkWater() <= 0 && !elephant.isInWater());

        } else if (action == GLFW.GLFW_RELEASE && elephantSprayHeld) {
            elephantSprayHeld = false;
            PacketDistributor.sendToServer(
                    new OWAttackPacket(attack.getId(), OWAttackPacket.ACTION_CHARGE_CANCEL, 0f));
        }
    }

    @SubscribeEvent
    public static void onKeyInput(InputEvent.Key event) {
        if (net.tiew.operationWild.client.cinematic.OWCinematicPlayer.isLocked()) return;
        if (event.getAction() != GLFW.GLFW_PRESS) return;

        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.screen != null) return;
        if (mc.player.getVehicle() instanceof net.tiew.operationWild.entity.animals.aquatic.WhaleEntity voyager
                && voyager.isVoyaging() && voyager.isVoyageCaptain(mc.player)
                && event.getKey() == OWAttacksHandler.OW_ATTACK_1.getKey().getValue()) {
            PacketDistributor.sendToServer(net.tiew.operationWild.entity.misc.WhaleChartCache.openRequest(voyager.getId()));
            return;
        }
        OWEntity owEntity = RedPandaEntity.resolveControlledEntity(mc.player);
        if (owEntity == null || owEntity instanceof net.tiew.operationWild.entity.animals.terrestrial.TarantulaEntity) return;
        if (isLocalPlayerGrabbed(owEntity, mc.player)) return;
        if (!net.tiew.operationWild.entity.OWCarriedCompanions.isDrivenBy(owEntity, mc.player)) return;
        if (!owEntity.canPilotAttacks(mc.player)) return;

        OWAttack attack = OWAttacksHandler.findInstantAttack(owEntity, event.getKey());
        if (attack == null) return;

        if (attack.getId() == OWAttacksHandler.WHALE_ULTIMATE_ID
                && owEntity instanceof net.tiew.operationWild.entity.animals.aquatic.WhaleEntity chartWhale) {
            if (!attack.isUnlocked(chartWhale) || !chartWhale.canUseUltimate()) {
                recordAttackClick(attack.getId(), true);
                return;
            }
            PacketDistributor.sendToServer(net.tiew.operationWild.entity.misc.WhaleChartCache.openRequest(chartWhale.getId()));
            return;
        }

        if (attack.getId() == OWAttacksHandler.MANTA_VORTEX_ID && owEntity instanceof MantaEntity vortexManta) {
            handleMantaVortexKey(attack, vortexManta);
            return;
        }

        // Kodiak NAP : traité en priorité (peut annuler même si d'autres blocages sont actifs)
        if (attack.getId() == OWAttacksHandler.NAP_ULTIMATE_ID) {
            handleKodiakNapKey(attack, owEntity);
            return;
        }

        if (attack.getId() == OWAttacksHandler.MIMICRY_ID
                && owEntity instanceof net.tiew.operationWild.entity.animals.terrestrial.ChameleonEntity mimicking
                && mimicking.isMimicryActive()) {
            removeUltimateStart(mimicking.getId(), attack.getId());
            setCooldownEnd(mimicking.getId(), attack.getId(),
                    System.currentTimeMillis() + (long) attack.getCooldownTicks() * 50L);
            PacketDistributor.sendToServer(new OWAttackPacket(attack.getId(), OWAttackPacket.ACTION_EXECUTE, 0f));
            recordAttackClick(attack.getId(), false);
            return;
        }

        if (attack.getId() == OWAttacksHandler.WALRUS_WALL_ID
                && owEntity instanceof WalrusEntity walledWalrus && walledWalrus.isWallActive()) {
            if (!walledWalrus.isWallShatterable() || !walledWalrus.canUseUltimate()) {
                recordAttackClick(attack.getId(), true);
                return;
            }
            removeUltimateStart(walledWalrus.getId(), attack.getId());
            PacketDistributor.sendToServer(new OWAttackPacket(attack.getId(), OWAttackPacket.ACTION_EXECUTE, 0f));
            recordAttackClick(attack.getId(), false);
            return;
        }

        // Orque — Grande Gueule : gueule pleine, le second appui recrache. Il passe AVANT le
        // délai de récupération, sinon celui-ci, armé dès la happe, condamnerait la proie à rester
        // dedans jusqu'au bout du transport sans qu'on puisse la libérer.
        if (attack.getId() == OWAttacksHandler.BIG_MOUTH_ID
                && owEntity instanceof OrcaEntity orcaMouthFull && orcaMouthFull.hasSwallowed()) {
            PacketDistributor.sendToServer(
                    new OWAttackPacket(attack.getId(), OWAttackPacket.ACTION_EXECUTE, 0f));
            removeUltimateStart(owEntity.getId(), attack.getId());
            recordAttackClick(attack.getId(), false);
            return;
        }

        boolean isGrabBlocked = owEntity instanceof CrocodileEntity && owEntity.isGrabbing();
        // Bloquer toute autre attaque instantanée pendant la sieste ultime du Kodiak
        if (isKodiakNapping) {
            recordAttackClick(attack.getId(), true);
            return;
        }
        if (isGrabBlocked
                || (isCrocTargeting && attack.getId() != OWAttacksHandler.PRIMAL_DIVE_ID)
                || (isBoaTargeting && attack.getId() != OWAttacksHandler.CONSTRICT_ULTIMATE_ID)) {
            recordAttackClick(attack.getId(), true);
            return;
        }

        // Le SECOND appui d'un ultime déjà armé valide une cible, il ne lance pas d'attaque : un
        // combo encore en cours n'a pas à le refuser. Le combo dure près de deux secondes, et le
        // joueur qui frappait juste avant d'armer se voyait rejeter son verrouillage sans le
        // moindre signe — d'où l'impression qu'il fallait insister plusieurs fois.
        boolean isCrocLockIn = isCrocTargeting && attack.getId() == OWAttacksHandler.PRIMAL_DIVE_ID;

        if (isCharging && !isCrocLockIn) {
            recordAttackClick(attack.getId(), true);
            return;
        }

        // Un ultime prime sur l'enchaînement : le serveur interrompt le combo pour le jouer. Le
        // refuser ici rendrait la touche muette pendant les deux secondes d'un combo, alors même
        // que le coup est légitime.
        if (owEntity.isCombo() && !isCrocLockIn && !attack.isUltimate()) {
            recordAttackClick(attack.getId(), true);
            return;
        }

        // La bête est occupée ailleurs : on refuse tout de suite plutôt que de jouer le
        // déclenchement puis de le défaire au retour du serveur.
        if (attack.isUltimate() && !owEntity.canUseUltimate()) {
            recordAttackClick(attack.getId(), true);
            return;
        }

        if (attack.getId() == OWAttacksHandler.PRIMAL_DIVE_ID) {
            handleCrocPrimalDiveKey(attack, owEntity);
            return;
        }

        if (attack.getId() == OWAttacksHandler.CONSTRICT_ULTIMATE_ID) {
            handleBoaConstrictUltimateKey(attack, owEntity);
            return;
        }

        long endMs = getCooldownEnd(owEntity.getId(), attack.getId());
        if (endMs != -1L && System.currentTimeMillis() < endMs) {
            recordAttackClick(attack.getId(), true);
            return;
        }

        if (!attack.isUnlocked(owEntity)) {
            recordAttackClick(attack.getId(), true);
            return;
        }

        if (owEntity.getVitalEnergy() > owEntity.getVitalEnergyCapacity() - attack.getEnergyRequired()) {
            owEntity.canShowVitalEnergyLack = true;
            recordAttackClick(attack.getId(), true);
            return;
        }

        // Rien devant le museau : la Grande Gueule claquerait dans le vide et l'ultime serait
        // perdu pour rien. Refus net, avec le retour « clic invalide » habituel.
        if (attack.getId() == OWAttacksHandler.DISTRESS_CALL_ID
                && owEntity instanceof net.tiew.operationWild.entity.animals.terrestrial.LionEntity distressLion
                && !distressLion.isDistressReady()) {
            recordAttackClick(attack.getId(), true);
            return;
        }

        if (attack.getId() == OWAttacksHandler.CONDOR_STORM_ID
                && owEntity instanceof net.tiew.operationWild.entity.animals.flying.CondorEntity divingCondor && !divingCondor.canStartDive()) {
            recordAttackClick(attack.getId(), true);
            return;
        }

        if (attack.getId() == OWAttacksHandler.BIG_MOUTH_ID
                && owEntity instanceof OrcaEntity orcaMouthAim && !orcaMouthAim.hasMouthTarget()) {
            recordAttackClick(attack.getId(), true);
            return;
        }

        PacketDistributor.sendToServer(
                new OWAttackPacket(attack.getId(), OWAttackPacket.ACTION_EXECUTE, 0f));

        long now = System.currentTimeMillis();
        setCooldownEnd(owEntity.getId(), attack.getId(), now + (long) attack.getCooldownTicks() * 50L);
        recordAttackClick(attack.getId(), false);

        if (attack.isUltimate()) {
            ultimateWowEffectStartMs = now;
            if (attack.getUltimateDurationMs() > 0) {
                setUltimateStart(owEntity.getId(), attack.getId(), now);
            }
            // Feedback client immédiat pour les ultimes : son sans attendre le serveur
            if (attack.getId() == OWAttacksHandler.TigerAttacks.SHADOW_STRIKE.getId()
                    && owEntity instanceof TigerEntity tiger) {
                tiger.playShadowStrikeSound();
            }
        }
    }

    /**
     * Le joueur local est-il la <b>proie</b> de cette bête, et non son pilote ?
     *
     * <p>Une victime tenue en gueule est bel et bien un passager, et elle en est même le premier
     * quand la bête est sauvage : rien ici ne la distinguait d'un cavalier. Ses clics étaient donc
     * traités comme des commandes d'attaque puis annulés, et le gestionnaire de débattement
     * ({@code ClientEvents.onDebate}), qui ne reçoit pas les événements annulés, n'en voyait jamais
     * un seul. Se débattre était purement et simplement impossible.</p>
     */
    private static boolean isLocalPlayerGrabbed(OWEntity owEntity, Player player) {
        if (owEntity instanceof CrocodileEntity croc) return croc.isGrabbing() && croc.getGrabbedTarget() == player;
        if (owEntity instanceof TigerEntity tiger) return tiger.isGrabbing() && tiger.getGrabbedTarget() == player;
        if (owEntity instanceof OrangutanEntity orangutan) return orangutan.holdsPrey(player);
        if (owEntity instanceof net.tiew.operationWild.entity.animals.aquatic.ColossalSquidEntity squid) return squid.getGrabbedTarget() == player;
        return false;
    }

    /**
     * Vrai pour la seule bête du mod qui pilote ses attaques sans être montée : le panda roux perché
     * sur l'épaule. Le contrôle de rang de passager ne le concerne pas — il n'a pas de cavalier.
     */
    public static boolean isCarriedOnShoulder(OWEntity owEntity) {
        return net.tiew.operationWild.entity.OWCarriedCompanions.isCarried(owEntity)
                || net.tiew.operationWild.entity.OWCarriedCompanions.isAway(owEntity);
    }

    private static void handlePerchedVulture(net.tiew.operationWild.entity.animals.flying.VultureEntity vulture, Minecraft mc, InputEvent.MouseButton.Pre event) {
        if (event.getButton() != GLFW.GLFW_MOUSE_BUTTON_RIGHT || event.getAction() != GLFW.GLFW_PRESS) return;
        if (net.tiew.operationWild.event.OWItemUseRestrictions.holdsRightClickItem(mc.player)) return;
        if (mc.hitResult != null && mc.hitResult.getType() == net.minecraft.world.phys.HitResult.Type.ENTITY) return;
        if (mc.player.isShiftKeyDown()) {
            if (!mc.player.getMainHandItem().isEmpty()) return;
            PacketDistributor.sendToServer(new net.tiew.operationWild.networking.packets.to_server.RedPandaDismountPacket());
            event.setCanceled(true);
            return;
        }
        if (mc.hitResult != null && mc.hitResult.getType() == net.minecraft.world.phys.HitResult.Type.BLOCK) return;

        event.setCanceled(true);
        if (vulture.isLaunching()) return;
        OWAttack soar = OWAttacksHandler.VultureAttacks.SOAR;
        if (vulture.getVitalEnergy() > vulture.getVitalEnergyCapacity() - vulture.takeoffEnergyCost()) {
            vulture.canShowVitalEnergyLack = true;
            recordAttackClick(soar.getId(), true);
            return;
        }
        PacketDistributor.sendToServer(new OWAttackPacket(soar.getId(), OWAttackPacket.ACTION_EXECUTE, 0f));
        recordAttackClick(soar.getId(), false);
    }

    private static void handlePilotedVulture(net.tiew.operationWild.entity.animals.flying.VultureEntity vulture, Player player, InputEvent.MouseButton.Pre event) {
        if (event.getAction() != GLFW.GLFW_PRESS) return;
        event.setCanceled(true);

        if (event.getButton() == GLFW.GLFW_MOUSE_BUTTON_LEFT) {
            long comboEnd = comboEndMsByEntity.getOrDefault(vulture.getId(), -1L);
            boolean onCooldown = comboEnd > System.currentTimeMillis() || !vulture.canStartCombo();
            recordComboClick(onCooldown);
            if (!onCooldown) {
                comboEndMsByEntity.put(vulture.getId(), System.currentTimeMillis() + OWAttacksHandler.getComboMaxTimer(vulture.getClass()) * 50L);
            }
            PacketDistributor.sendToServer(new net.tiew.operationWild.networking.packets.to_server.ClientPressedLeftClick(false));
            return;
        }
        if (event.getButton() != GLFW.GLFW_MOUSE_BUTTON_RIGHT) return;
        if (Minecraft.getInstance().options.keyShift.isDown()) {
            PacketDistributor.sendToServer(new OWAttackPacket(OWAttacksHandler.VultureAttacks.SOAR.getId(), OWAttackPacket.ACTION_COMPANION_DISMOUNT, 0f));
            return;
        }

        OWAttack gust = OWAttacksHandler.VultureAttacks.GUST;
        if (isRefusalLocked(gust.getId())) return;
        if (!vulture.canUseGust()) {
            recordAttackClick(gust.getId(), true);
            return;
        }
        if (vulture.getVitalEnergy() > vulture.getVitalEnergyCapacity() - gust.getEnergyRequired()) {
            vulture.canShowVitalEnergyLack = true;
            recordAttackClick(gust.getId(), true);
            return;
        }
        PacketDistributor.sendToServer(new OWAttackPacket(gust.getId(), OWAttackPacket.ACTION_EXECUTE, 0f));
        recordAttackClick(gust.getId(), false);
    }

    private static long chameleonTonguePressMs = -1L;

    private static boolean targetsInteractiveBlock(Minecraft mc) {
        if (!(mc.hitResult instanceof net.minecraft.world.phys.BlockHitResult blockHit)
                || blockHit.getType() != net.minecraft.world.phys.HitResult.Type.BLOCK || mc.level == null) return false;
        if (mc.player.getMainHandItem().getItem() instanceof net.minecraft.world.item.BlockItem
                || mc.player.getOffhandItem().getItem() instanceof net.minecraft.world.item.BlockItem) return true;
        net.minecraft.core.BlockPos pos = blockHit.getBlockPos();
        net.minecraft.world.level.block.state.BlockState state = mc.level.getBlockState(pos);
        net.minecraft.world.level.block.Block block = state.getBlock();
        return state.getMenuProvider(mc.level, pos) != null
                || mc.level.getBlockEntity(pos) != null
                || block instanceof net.minecraft.world.level.block.DoorBlock
                || block instanceof net.minecraft.world.level.block.TrapDoorBlock
                || block instanceof net.minecraft.world.level.block.FenceGateBlock
                || block instanceof net.minecraft.world.level.block.ButtonBlock
                || block instanceof net.minecraft.world.level.block.LeverBlock
                || block instanceof net.minecraft.world.level.block.BedBlock
                || block instanceof net.minecraft.world.level.block.BellBlock
                || block instanceof net.minecraft.world.level.block.NoteBlock
                || block instanceof net.minecraft.world.level.block.RepeaterBlock
                || block instanceof net.minecraft.world.level.block.ComparatorBlock
                || block instanceof net.minecraft.world.level.block.CraftingTableBlock;
    }

    private static long moleTossChargeStartMs = -1L;
    private static int moleTossEntityId = -1;
    private static long moleTossReleaseMs = -1L;

    public static boolean isMoleTossCharging() {
        return moleTossChargeStartMs >= 0L;
    }

    public static int moleTossEntityId() {
        return moleTossEntityId;
    }

    public static long moleTossChargeStartMs() {
        return moleTossChargeStartMs;
    }

    public static long moleTossReleaseMs() {
        return moleTossReleaseMs;
    }

    public static boolean isMoleTossArmed() {
        return isMoleTossCharging() && System.currentTimeMillis() - moleTossChargeStartMs >= OWAttacksConstants.Mole.TOSS_CHARGE_MIN_MS;
    }

    public static float moleTossFactor() {
        if (!isMoleTossCharging()) return 0f;
        long held = System.currentTimeMillis() - moleTossChargeStartMs;
        return net.minecraft.util.Mth.clamp((held - OWAttacksConstants.Mole.TOSS_CHARGE_MIN_MS)
                / (float) (OWAttacksConstants.Mole.TOSS_CHARGE_MAX_MS - OWAttacksConstants.Mole.TOSS_CHARGE_MIN_MS), 0f, 1f);
    }

    public static float moleTossHoldProgress() {
        if (!isMoleTossCharging()) return 0f;
        return net.minecraft.util.Mth.clamp((System.currentTimeMillis() - moleTossChargeStartMs)
                / (float) OWAttacksConstants.Mole.TOSS_CHARGE_MAX_MS, 0f, 1f);
    }

    private static void beginMoleToss(net.tiew.operationWild.entity.animals.terrestrial.MoleEntity mole) {
        int id = OWAttacksHandler.MOLE_SECONDARY_ID;
        if (!mole.canStartToss()) {
            recordAttackClick(id, true);
            return;
        }
        if (mole.lacksVitalEnergyFor(OWAttacksConstants.Mole.TOSS_ENERGY)) {
            mole.canShowVitalEnergyLack = true;
            recordAttackClick(id, true);
            return;
        }
        moleTossChargeStartMs = System.currentTimeMillis();
        moleTossEntityId = mole.getId();
        PacketDistributor.sendToServer(new OWAttackPacket(id, OWAttackPacket.ACTION_CHARGE_START, 0f));
        recordAttackClick(id, false);
    }

    private static void releaseMoleToss(net.tiew.operationWild.entity.animals.terrestrial.MoleEntity mole) {
        boolean armed = isMoleTossArmed();
        float factor = moleTossFactor();
        moleTossChargeStartMs = -1L;
        if (!armed || !mole.isCarried()) {
            PacketDistributor.sendToServer(new OWAttackPacket(OWAttacksHandler.MOLE_SECONDARY_ID, OWAttackPacket.ACTION_CHARGE_CANCEL, 0f));
            return;
        }
        moleTossReleaseMs = System.currentTimeMillis();
        PacketDistributor.sendToServer(new OWAttackPacket(OWAttacksHandler.MOLE_SECONDARY_ID, OWAttackPacket.ACTION_CHARGE_RELEASE, factor));
    }

    private static void tickMoleToss(Minecraft mc) {
        if (!isMoleTossCharging()) return;
        boolean valid = mc.player != null && mc.level != null && mc.screen == null
                && mc.level.getEntity(moleTossEntityId) instanceof net.tiew.operationWild.entity.animals.terrestrial.MoleEntity mole
                && mole.getVehicle() == mc.player
                && System.currentTimeMillis() - moleTossChargeStartMs < 30_000L;
        if (valid) return;
        moleTossChargeStartMs = -1L;
        PacketDistributor.sendToServer(new OWAttackPacket(OWAttacksHandler.MOLE_SECONDARY_ID, OWAttackPacket.ACTION_CHARGE_CANCEL, 0f));
    }

    private static long fennecPounceChargeStartMs = -1L;
    private static int fennecPounceEntityId = -1;

    public static boolean isFennecPounceCharging() {
        return fennecPounceChargeStartMs >= 0L;
    }

    public static int fennecPounceEntityId() {
        return fennecPounceEntityId;
    }

    public static boolean isFennecPounceArmed() {
        return isFennecPounceCharging() && System.currentTimeMillis() - fennecPounceChargeStartMs >= OWAttacksConstants.Fennec.POUNCE_CHARGE_MIN_MS;
    }

    public static float fennecPounceFactor() {
        if (!isFennecPounceCharging()) return 0f;
        long held = System.currentTimeMillis() - fennecPounceChargeStartMs;
        return net.minecraft.util.Mth.clamp((held - OWAttacksConstants.Fennec.POUNCE_CHARGE_MIN_MS)
                / (float) (OWAttacksConstants.Fennec.POUNCE_CHARGE_MAX_MS - OWAttacksConstants.Fennec.POUNCE_CHARGE_MIN_MS), 0f, 1f);
    }

    public static float fennecPounceHoldProgress() {
        if (!isFennecPounceCharging()) return 0f;
        return net.minecraft.util.Mth.clamp((System.currentTimeMillis() - fennecPounceChargeStartMs)
                / (float) OWAttacksConstants.Fennec.POUNCE_CHARGE_MAX_MS, 0f, 1f);
    }

    private static void beginFennecPounce(net.tiew.operationWild.entity.animals.terrestrial.FennecEntity fennec) {
        int id = OWAttacksHandler.FENNEC_POUNCE_ID;
        if (!fennec.canStartPounce()) {
            recordAttackClick(id, true);
            return;
        }
        if (fennec.lacksVitalEnergyFor(OWAttacksConstants.Fennec.POUNCE_ENERGY)) {
            fennec.canShowVitalEnergyLack = true;
            recordAttackClick(id, true);
            return;
        }
        fennecPounceChargeStartMs = System.currentTimeMillis();
        fennecPounceEntityId = fennec.getId();
        PacketDistributor.sendToServer(new OWAttackPacket(id, OWAttackPacket.ACTION_CHARGE_START, 0f));
        recordAttackClick(id, false);
    }

    private static void releaseFennecPounce(net.tiew.operationWild.entity.animals.terrestrial.FennecEntity fennec) {
        boolean armed = isFennecPounceArmed();
        float factor = fennecPounceFactor();
        fennecPounceChargeStartMs = -1L;
        if (!armed || !fennec.isCarried()) {
            PacketDistributor.sendToServer(new OWAttackPacket(OWAttacksHandler.FENNEC_POUNCE_ID, OWAttackPacket.ACTION_CHARGE_CANCEL, 0f));
            return;
        }
        PacketDistributor.sendToServer(new OWAttackPacket(OWAttacksHandler.FENNEC_POUNCE_ID, OWAttackPacket.ACTION_CHARGE_RELEASE, factor));
    }

    private static void tickFennecPounce(Minecraft mc) {
        if (!isFennecPounceCharging()) return;
        boolean valid = mc.player != null && mc.level != null && mc.screen == null
                && mc.level.getEntity(fennecPounceEntityId) instanceof net.tiew.operationWild.entity.animals.terrestrial.FennecEntity fennec
                && fennec.getVehicle() == mc.player
                && System.currentTimeMillis() - fennecPounceChargeStartMs < 30_000L;
        if (valid) return;
        fennecPounceChargeStartMs = -1L;
        PacketDistributor.sendToServer(new OWAttackPacket(OWAttacksHandler.FENNEC_POUNCE_ID, OWAttackPacket.ACTION_CHARGE_CANCEL, 0f));
    }

    private static long toucanLiftChargeStartMs = -1L;
    private static int toucanLiftEntityId = -1;

    public static boolean isToucanLiftCharging() {
        return toucanLiftChargeStartMs >= 0L;
    }

    public static int toucanLiftEntityId() {
        return toucanLiftEntityId;
    }

    public static boolean isToucanLiftArmed() {
        return isToucanLiftCharging() && System.currentTimeMillis() - toucanLiftChargeStartMs >= OWAttacksConstants.Toucan.LIFT_CHARGE_MIN_MS;
    }

    public static float toucanLiftFactor() {
        if (!isToucanLiftCharging()) return 0f;
        long held = System.currentTimeMillis() - toucanLiftChargeStartMs;
        return net.minecraft.util.Mth.clamp((held - OWAttacksConstants.Toucan.LIFT_CHARGE_MIN_MS)
                / (float) (OWAttacksConstants.Toucan.LIFT_CHARGE_MAX_MS - OWAttacksConstants.Toucan.LIFT_CHARGE_MIN_MS), 0f, 1f);
    }

    public static float toucanLiftHoldProgress() {
        if (!isToucanLiftCharging()) return 0f;
        return net.minecraft.util.Mth.clamp((System.currentTimeMillis() - toucanLiftChargeStartMs)
                / (float) OWAttacksConstants.Toucan.LIFT_CHARGE_MAX_MS, 0f, 1f);
    }

    private static void beginToucanLift(net.tiew.operationWild.entity.animals.flying.ToucanEntity toucan) {
        int id = OWAttacksHandler.TOUCAN_LIFT_ID;
        long endMs = getCooldownEnd(toucan.getId(), id);
        if (!toucan.canStartLift() || net.tiew.operationWild.client.ToucanFlightController.isLifting()
                || (endMs != -1L && System.currentTimeMillis() < endMs)) {
            recordAttackClick(id, true);
            return;
        }
        if (toucan.lacksVitalEnergyFor(OWAttacksConstants.Toucan.LIFT_ENERGY)) {
            toucan.canShowVitalEnergyLack = true;
            recordAttackClick(id, true);
            return;
        }
        toucanLiftChargeStartMs = System.currentTimeMillis();
        toucanLiftEntityId = toucan.getId();
        PacketDistributor.sendToServer(new OWAttackPacket(id, OWAttackPacket.ACTION_CHARGE_START, 0f));
        recordAttackClick(id, false);
    }

    private static void releaseToucanLift(net.tiew.operationWild.entity.animals.flying.ToucanEntity toucan) {
        boolean armed = isToucanLiftArmed();
        float factor = toucanLiftFactor();
        toucanLiftChargeStartMs = -1L;
        if (!armed || !toucan.isCarried() || !toucan.canStartLift()) {
            PacketDistributor.sendToServer(new OWAttackPacket(OWAttacksHandler.TOUCAN_LIFT_ID, OWAttackPacket.ACTION_CHARGE_CANCEL, 0f));
            return;
        }
        setCooldownEnd(toucan.getId(), OWAttacksHandler.TOUCAN_LIFT_ID,
                System.currentTimeMillis() + (long) OWAttacksConstants.Toucan.LIFT_COOLDOWN_TICKS * 50L);
        net.tiew.operationWild.client.ToucanFlightController.predictLift(toucan, factor);
        PacketDistributor.sendToServer(new OWAttackPacket(OWAttacksHandler.TOUCAN_LIFT_ID, OWAttackPacket.ACTION_CHARGE_RELEASE, factor));
    }

    private static void tickToucanLift(Minecraft mc) {
        if (!isToucanLiftCharging()) return;
        boolean valid = mc.player != null && mc.level != null && mc.screen == null
                && mc.level.getEntity(toucanLiftEntityId) instanceof net.tiew.operationWild.entity.animals.flying.ToucanEntity toucan
                && toucan.getVehicle() == mc.player
                && System.currentTimeMillis() - toucanLiftChargeStartMs < 30_000L;
        if (valid) return;
        toucanLiftChargeStartMs = -1L;
        PacketDistributor.sendToServer(new OWAttackPacket(OWAttacksHandler.TOUCAN_LIFT_ID, OWAttackPacket.ACTION_CHARGE_CANCEL, 0f));
    }

    private static void handleSlothMossBall(net.tiew.operationWild.entity.animals.terrestrial.SlothEntity sloth) {
        OWAttack moss = OWAttacksHandler.SlothAttacks.MOSS_BALL;

        long endMs = getCooldownEnd(sloth.getId(), moss.getId());
        boolean busy = sloth.getMossThrowTimer() > 0 || sloth.getMossCooldown() > 0 || sloth.getMossRefuseTimer() > 0 || sloth.isRewinding()
                || (endMs != -1L && System.currentTimeMillis() < endMs);
        if (busy || sloth.getMossReloadTimer() > 0) {
            recordAttackClick(moss.getId(), true);
            return;
        }

        if (!sloth.isMossLoaded()) {
            PacketDistributor.sendToServer(new OWAttackPacket(moss.getId(), OWAttackPacket.ACTION_EXECUTE, 0f));
            recordAttackClick(moss.getId(), true);
            return;
        }

        if (sloth.getVitalEnergy() > sloth.getVitalEnergyCapacity() - moss.getEnergyRequired()) {
            sloth.canShowVitalEnergyLack = true;
            recordAttackClick(moss.getId(), true);
            return;
        }

        PacketDistributor.sendToServer(new OWAttackPacket(moss.getId(), OWAttackPacket.ACTION_EXECUTE, 0f));
        recordAttackClick(moss.getId(), false);
        setCooldownEnd(sloth.getId(), moss.getId(),
                System.currentTimeMillis() + (long) (OWAttacksConstants.Sloth.MOSS_THROW_TICKS + moss.getCooldownTicks()) * 50L);
    }

    private static boolean handleChameleonTongue(net.tiew.operationWild.entity.animals.terrestrial.ChameleonEntity chameleon) {
        OWAttack tongue = OWAttacksHandler.ChameleonAttacks.TONGUE_VINE;

        long endMs = getCooldownEnd(chameleon.getId(), tongue.getId());
        if (chameleon.isTongueOut() || chameleon.isMimicryActive() || (endMs != -1L && System.currentTimeMillis() < endMs)) {
            recordAttackClick(tongue.getId(), true);
            return false;
        }

        if (chameleon.getVitalEnergy() > chameleon.getVitalEnergyCapacity() - tongue.getEnergyRequired()) {
            chameleon.canShowVitalEnergyLack = true;
            recordAttackClick(tongue.getId(), true);
            return false;
        }

        PacketDistributor.sendToServer(new OWAttackPacket(tongue.getId(), OWAttackPacket.ACTION_EXECUTE, 0f));
        recordAttackClick(tongue.getId(), false);
        return true;
    }

    public static void startChameleonTongueCooldown(net.tiew.operationWild.entity.animals.terrestrial.ChameleonEntity chameleon) {
        OWAttack tongue = OWAttacksHandler.ChameleonAttacks.TONGUE_VINE;
        setCooldownEnd(chameleon.getId(), tongue.getId(),
                System.currentTimeMillis() + (long) tongue.getCooldownTicks() * 50L);
    }

    private static void handleRedPandaHealOrb(RedPandaEntity redPanda) {
        OWAttack orb = OWAttacksHandler.RedPandaAttacks.HEAL_SNACK;

        long endMs = getCooldownEnd(redPanda.getId(), orb.getId());
        if (endMs != -1L && System.currentTimeMillis() < endMs) {
            recordAttackClick(orb.getId(), true);
            return;
        }

        if (redPanda.getVitalEnergy() > redPanda.getVitalEnergyCapacity() - orb.getEnergyRequired()) {
            redPanda.canShowVitalEnergyLack = true;
            recordAttackClick(orb.getId(), true);
            return;
        }

        // Tir à vide : personne à soigner sous le curseur. La carte vire au rouge et rien ne part —
        // ni paquet, ni énergie, ni recharge. La désignation est demandée à la même méthode que le
        // serveur consultera, donc le refus d'ici et le refus de là-bas ne peuvent pas diverger.
        if (redPanda.pickHealTarget(Minecraft.getInstance().player) == null) {
            recordAttackClick(orb.getId(), true);
            return;
        }

        PacketDistributor.sendToServer(
                new OWAttackPacket(orb.getId(), OWAttackPacket.ACTION_EXECUTE, 0f));

        setCooldownEnd(redPanda.getId(), orb.getId(),
                System.currentTimeMillis() + (long) orb.getCooldownTicks() * 50L);
        recordAttackClick(orb.getId(), false);
    }

    private static boolean jellyfishArcHeld = false;

    private static void stopJellyfishArc() {
        jellyfishArcHeld = false;
        PacketDistributor.sendToServer(new OWAttackPacket(OWAttacksHandler.JELLYFISH_SECONDARY_ID, OWAttackPacket.ACTION_CHARGE_CANCEL, 0f));
    }

    private static void tickJellyfishArc(Minecraft mc) {
        if (!jellyfishArcHeld) return;
        if (mc.player == null) {
            jellyfishArcHeld = false;
            return;
        }
        boolean carried = RedPandaEntity.resolveControlledEntity(mc.player) instanceof net.tiew.operationWild.entity.animals.aquatic.JellyfishEntity jellyfish
                && jellyfish.isCarried() && !jellyfish.isDried();
        boolean pressed = mc.screen == null && GLFW.glfwGetMouseButton(mc.getWindow().getWindow(), GLFW.GLFW_MOUSE_BUTTON_RIGHT) == GLFW.GLFW_PRESS;
        if (!carried || !pressed) stopJellyfishArc();
    }

    private static boolean rightPressPending = false;
    private static boolean replayingRightPress = false;
    private static long rightPressPendingMs = 0L;
    private static final long RIGHT_CLICK_HOLD_TO_START_MS = OWAttacksConstants.Kangaroo.WHIRLWIND_HOLD_TO_START_MS;

    private static boolean rightPressHoldGated = false;
    private static int rightPressAttackId = -1;

    private static boolean deferRightPress(OWEntity owEntity, Player player) {
        if (rightPressPending) return true;
        if (playerHoldsUsableItem(player)) return false;
        OWAttack instant = OWAttacksHandler.findInstantAttack(owEntity, GLFW.GLFW_MOUSE_BUTTON_RIGHT);
        OWChargedAttack charged = OWAttacksHandler.findChargedAttack(owEntity, GLFW.GLFW_MOUSE_BUTTON_RIGHT);
        if (instant == null && charged == null) return false;
        int attackId = instant != null ? instant.getId() : charged.getId();
        if (isRefusalLocked(attackId)) return true;
        boolean holdGated = instant != null ? isHoldGated(attackId, owEntity) : charged.getMinChargeMs() > 120L;
        if (instant != null && !holdGated) return false;
        rightPressPending = true;
        rightPressHoldGated = holdGated;
        rightPressAttackId = attackId;
        rightPressPendingMs = System.currentTimeMillis();
        return true;
    }

    private static final long KODIAK_FORAGE_TAP_MS = 450L;

    private static boolean tryKodiakForageTap(OWEntity owEntity, int attackId) {
        if (attackId != OWAttacksHandler.PAW_SLAM_ID || !(owEntity instanceof KodiakEntity)) return false;
        if (System.currentTimeMillis() - rightPressPendingMs > KODIAK_FORAGE_TAP_MS) return false;
        PacketDistributor.sendToServer(net.tiew.operationWild.networking.packets.to_server.KodiakForagePacket.INSTANCE);
        return true;
    }

    private static boolean isHoldGated(int attackId, OWEntity owEntity) {
        if (attackId == OWAttacksHandler.WATER_SPRAY_ID) return !elephantSprayHeld;
        if (attackId == OWAttacksHandler.VENOM_FANGS_ID) return owEntity instanceof BoaEntity boa && !boa.isVenomArmed();
        if (attackId == OWAttacksHandler.HIPPO_ROLL_ID)
            return owEntity instanceof net.tiew.operationWild.entity.animals.aquatic.HippopotamusEntity hippo && !hippo.isRolling();
        if (attackId == OWAttacksHandler.LIFE_LINK_ID)
            return owEntity instanceof net.tiew.operationWild.entity.animals.terrestrial.PeacockEntity peacock && !peacock.isLinking();
        if (attackId == OWAttacksHandler.FEATHER_VOLLEY_ID)
            return owEntity instanceof net.tiew.operationWild.entity.animals.terrestrial.PeacockEntity peacock && !peacock.isFeatherAiming();
        if (attackId == OWAttacksHandler.GIRAFFE_BLESSING_ID) return true;
        if (attackId == OWAttacksHandler.ABYSSAL_GRAB_ID)
            return owEntity instanceof net.tiew.operationWild.entity.animals.aquatic.ColossalSquidEntity squid
                    && squid.getGrabPhase() == net.tiew.operationWild.entity.animals.aquatic.ColossalSquidEntity.GRAB_NONE;
        if (attackId == OWAttacksHandler.RHINO_CHARGE_ID) return owEntity instanceof RhinocerosEntity rhino && !rhino.isChargeRunning();
        if (attackId == OWAttacksHandler.ORANGUTAN_LEAP_ID)
            return owEntity instanceof OrangutanEntity orangutan && orangutan.getGrabPhase() == OrangutanEntity.GRAB_NONE;
        if (attackId == OWAttacksHandler.HAMMERHEAD_CONTRACT_ID) return owEntity instanceof HammerheadSharkEntity shark && !shark.hasContract();
        return false;
    }

    private static void replayRightPress(boolean backdate) {
        boolean wasCharging = isCharging;
        replayingRightPress = true;
        try {
            onMouseInput(new InputEvent.MouseButton.Pre(GLFW.GLFW_MOUSE_BUTTON_RIGHT, GLFW.GLFW_PRESS, 0));
        } finally {
            replayingRightPress = false;
        }
        if (backdate && !wasCharging && isCharging) chargeStartMs = rightPressPendingMs;
    }

    private static void tickDeferredRightPress(Minecraft mc) {
        if (!rightPressPending) return;
        if (mc.player == null || mc.screen != null || !(mc.player.getRootVehicle() instanceof OWEntity)) {
            rightPressPending = false;
            return;
        }
        if (GLFW.glfwGetMouseButton(mc.getWindow().getWindow(), GLFW.GLFW_MOUSE_BUTTON_RIGHT) != GLFW.GLFW_PRESS) {
            rightPressPending = false;
            return;
        }
        if (System.currentTimeMillis() - rightPressPendingMs < RIGHT_CLICK_HOLD_TO_START_MS) return;
        rightPressPending = false;
        replayRightPress(true);
    }

    @SubscribeEvent(priority = net.neoforged.bus.api.EventPriority.LOWEST, receiveCanceled = true)
    public static void letButtonReleasesThrough(InputEvent.MouseButton.Pre event) {
        if (event.getAction() == GLFW.GLFW_RELEASE && event.isCanceled()) event.setCanceled(false);
    }

    @SubscribeEvent
    public static void onMouseInput(InputEvent.MouseButton.Pre event) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.screen != null) return;
        OWEntity owEntity = RedPandaEntity.resolveControlledEntity(mc.player);
        if (owEntity == null || owEntity instanceof net.tiew.operationWild.entity.animals.terrestrial.TarantulaEntity) return;
        // Avant toute chose : la proie ne pilote pas. On laisse passer ses clics.
        if (isLocalPlayerGrabbed(owEntity, mc.player)) return;
        if (!net.tiew.operationWild.entity.OWCarriedCompanions.isDrivenBy(owEntity, mc.player)) return;
        if (!owEntity.canPilotAttacks(mc.player)) return;

        // Panda roux — Orbe de Soin : lancer instantané au clic droit, avant tout le reste. Porté
        // sur l'épaule, il n'a ni combo ni charge à arbitrer.
        if (owEntity instanceof RedPandaEntity redPanda && redPanda.isOnShoulder()) {
            if (event.getButton() != GLFW.GLFW_MOUSE_BUTTON_RIGHT || event.getAction() != GLFW.GLFW_PRESS) return;

            // Un compagnon d'épaule joue sur un clic droit déjà très encombré : à pied, ce bouton
            // sert à monter, asseoir, ouvrir, poser, manger. Le soin ne le prend donc QUE lorsque le
            // geste ne veut rien dire par ailleurs — sans quoi porter la bête interdirait le reste
            // du jeu. Chaque sortie ci-dessous rend la main sans rien annuler.

            // Nourriture, arc, trident, potion, bouclier… : le clic appartient à l'objet tenu.
            if (net.tiew.operationWild.event.OWItemUseRestrictions.holdsRightClickItem(mc.player)) return;

            // Curseur sur une créature : monter, asseoir, relever, nourrir, échanger. L'interaction
            // prime toujours — y compris accroupi, sinon vouloir asseoir sa monture délogerait le
            // passager. Au-delà de la portée d'interaction, la bête visée n'est plus dans le viseur
            // et le soin redevient possible en la regardant droit dans les yeux.
            if (mc.hitResult != null && mc.hitResult.getType() == net.minecraft.world.phys.HitResult.Type.ENTITY) return;

            // Accroupi, main vide : descente. Le geste ne peut PAS passer par l'interaction d'entité
            // vanilla — perché, le panda se tient à côté de la caméra, aucun rayon de visée ne
            // l'atteint en vue subjective. Il part donc en paquet direct, sans cible à désigner.
            // Main vide exigée : accroupi avec un bloc en main, le clic droit sert à le poser.
            if (mc.player.isShiftKeyDown()) {
                if (!mc.player.getMainHandItem().isEmpty()) return;
                PacketDistributor.sendToServer(new net.tiew.operationWild.networking.packets.to_server.RedPandaDismountPacket());
                event.setCanceled(true);
                return;
            }

            // Curseur sur un bloc à portée : coffre, porte, établi, pose de bloc.
            if (mc.hitResult != null && mc.hitResult.getType() == net.minecraft.world.phys.HitResult.Type.BLOCK) return;

            if (!isRefusalLocked(OWAttacksHandler.HEAL_SNACK_ID)) handleRedPandaHealOrb(redPanda);
            event.setCanceled(true);
            return;
        }

        if (owEntity instanceof net.tiew.operationWild.entity.animals.flying.VultureEntity vulture) {
            if (vulture.isCarried()) handlePerchedVulture(vulture, mc, event);
            else handlePilotedVulture(vulture, mc.player, event);
            return;
        }

        if (owEntity instanceof net.tiew.operationWild.entity.animals.terrestrial.ChameleonEntity chameleon && chameleon.isCarried()) {
            if (event.getButton() != GLFW.GLFW_MOUSE_BUTTON_RIGHT) return;

            if (event.getAction() == GLFW.GLFW_RELEASE) {
                long heldMs = chameleonTonguePressMs < 0 ? -1L : System.currentTimeMillis() - chameleonTonguePressMs;
                chameleonTonguePressMs = -1L;
                if (heldMs >= OWAttacksConstants.Chameleon.TONGUE_HOLD_RELEASE_MS) {
                    PacketDistributor.sendToServer(new OWAttackPacket(OWAttacksHandler.TONGUE_VINE_ID, OWAttackPacket.ACTION_CHARGE_RELEASE, 0f));
                    net.tiew.operationWild.client.ChameleonVineController.predictRelease(chameleon, mc.player);
                }
                return;
            }
            if (event.getAction() != GLFW.GLFW_PRESS) return;

            if (chameleon.getTongueState() == net.tiew.operationWild.entity.animals.terrestrial.ChameleonEntity.TONGUE_ATTACHED) {
                chameleonTonguePressMs = -1L;
                net.tiew.operationWild.client.ChameleonVineController.predictRelease(chameleon, mc.player);
                PacketDistributor.sendToServer(new OWAttackPacket(OWAttacksHandler.TONGUE_VINE_ID, OWAttackPacket.ACTION_EXECUTE, 0f));
                recordAttackClick(OWAttacksHandler.TONGUE_VINE_ID, false);
                event.setCanceled(true);
                return;
            }

            if (net.tiew.operationWild.event.OWItemUseRestrictions.holdsRightClickItem(mc.player)) return;
            if (mc.hitResult != null && mc.hitResult.getType() == net.minecraft.world.phys.HitResult.Type.ENTITY) return;
            if (mc.player.isShiftKeyDown()) {
                if (!mc.player.getMainHandItem().isEmpty()) return;
                PacketDistributor.sendToServer(new net.tiew.operationWild.networking.packets.to_server.RedPandaDismountPacket());
                event.setCanceled(true);
                return;
            }
            if (mc.hitResult != null && mc.hitResult.getType() == net.minecraft.world.phys.HitResult.Type.BLOCK) return;

            chameleonTonguePressMs = !isRefusalLocked(OWAttacksHandler.TONGUE_VINE_ID) && handleChameleonTongue(chameleon) ? System.currentTimeMillis() : -1L;
            event.setCanceled(true);
            return;
        }

        if (owEntity instanceof net.tiew.operationWild.entity.animals.aquatic.JellyfishEntity jellyfish && jellyfish.isCarried()) {
            if (event.getButton() != GLFW.GLFW_MOUSE_BUTTON_RIGHT) return;
            if (event.getAction() == GLFW.GLFW_RELEASE) {
                if (jellyfishArcHeld) stopJellyfishArc();
                return;
            }
            if (event.getAction() != GLFW.GLFW_PRESS) return;
            if (net.tiew.operationWild.event.OWItemUseRestrictions.holdsRightClickItem(mc.player)) return;
            if (mc.hitResult instanceof net.minecraft.world.phys.EntityHitResult entityHit
                    && (entityHit.getEntity() instanceof net.minecraft.world.entity.npc.Npc
                    || (jellyfish.isAlly(entityHit.getEntity()) && !jellyfish.isMending()))) return;
            if (mc.player.isShiftKeyDown()) {
                if (!mc.player.getMainHandItem().isEmpty()) return;
                PacketDistributor.sendToServer(new net.tiew.operationWild.networking.packets.to_server.RedPandaDismountPacket());
                event.setCanceled(true);
                return;
            }
            if (targetsInteractiveBlock(mc)) return;
            boolean arcEnergy = jellyfish.getVitalEnergy() <= jellyfish.getVitalEnergyCapacity()
                    - jellyfish.arcEnergyCost() * net.tiew.operationWild.entity.animals.aquatic.JellyfishEntity.ARC_MIN_ENERGY_TICKS;
            if (!jellyfish.isDried() && arcEnergy && !jellyfish.isSecondaryOnCooldown() && !isRefusalLocked(OWAttacksHandler.JELLYFISH_SECONDARY_ID)) {
                PacketDistributor.sendToServer(new OWAttackPacket(OWAttacksHandler.JELLYFISH_SECONDARY_ID, OWAttackPacket.ACTION_CHARGE_START, 0f));
                jellyfishArcHeld = true;
                recordAttackClick(OWAttacksHandler.JELLYFISH_SECONDARY_ID, false);
            } else {
                recordAttackClick(OWAttacksHandler.JELLYFISH_SECONDARY_ID, true);
            }
            event.setCanceled(true);
            return;
        }

        if (owEntity instanceof net.tiew.operationWild.entity.animals.aquatic.BathynomeEntity bathynome && bathynome.isCarried()
                || owEntity instanceof net.tiew.operationWild.entity.animals.aquatic.AnglerfishEntity anglerfish && anglerfish.isEscorting()
                || owEntity instanceof net.tiew.operationWild.entity.animals.flying.OwlEntity owl && owl.isCarried()
                || owEntity instanceof net.tiew.operationWild.entity.animals.terrestrial.PorcupineEntity porcupine && porcupine.isEscorting()) {
            if (event.getButton() != GLFW.GLFW_MOUSE_BUTTON_RIGHT || event.getAction() != GLFW.GLFW_PRESS) return;
            if (net.tiew.operationWild.event.OWItemUseRestrictions.holdsRightClickItem(mc.player)) return;
            if (mc.hitResult != null && mc.hitResult.getType() == net.minecraft.world.phys.HitResult.Type.ENTITY) return;
            if (!mc.player.isShiftKeyDown() || !mc.player.getMainHandItem().isEmpty()) return;
            PacketDistributor.sendToServer(new net.tiew.operationWild.networking.packets.to_server.RedPandaDismountPacket());
            event.setCanceled(true);
            return;
        }

        if (owEntity instanceof net.tiew.operationWild.entity.animals.terrestrial.SlothEntity sloth && sloth.isCarried()) {
            if (event.getButton() != GLFW.GLFW_MOUSE_BUTTON_RIGHT || event.getAction() != GLFW.GLFW_PRESS) return;
            if (net.tiew.operationWild.event.OWItemUseRestrictions.holdsRightClickItem(mc.player)) return;
            if (mc.hitResult != null && mc.hitResult.getType() == net.minecraft.world.phys.HitResult.Type.ENTITY) return;
            if (mc.player.isShiftKeyDown()) {
                if (!mc.player.getMainHandItem().isEmpty()) return;
                PacketDistributor.sendToServer(new net.tiew.operationWild.networking.packets.to_server.RedPandaDismountPacket());
                event.setCanceled(true);
                return;
            }
            if (targetsInteractiveBlock(mc)) return;

            if (!isRefusalLocked(OWAttacksHandler.SLOTH_MOSS_BALL_ID)) handleSlothMossBall(sloth);
            event.setCanceled(true);
            return;
        }

        if (owEntity instanceof net.tiew.operationWild.entity.animals.flying.ToucanEntity toucan && toucan.isCarried()) {
            if (event.getButton() != GLFW.GLFW_MOUSE_BUTTON_RIGHT) return;
            if (event.getAction() == GLFW.GLFW_RELEASE) {
                if (toucanLiftChargeStartMs >= 0L) releaseToucanLift(toucan);
                return;
            }
            if (event.getAction() != GLFW.GLFW_PRESS) return;
            if (net.tiew.operationWild.event.OWItemUseRestrictions.holdsRightClickItem(mc.player)) return;
            if (mc.hitResult != null && mc.hitResult.getType() == net.minecraft.world.phys.HitResult.Type.ENTITY) return;
            if (mc.player.isShiftKeyDown()) {
                if (!mc.player.getMainHandItem().isEmpty()) return;
                PacketDistributor.sendToServer(new net.tiew.operationWild.networking.packets.to_server.RedPandaDismountPacket());
                event.setCanceled(true);
                return;
            }
            if (targetsInteractiveBlock(mc)) return;

            if (!isRefusalLocked(OWAttacksHandler.TOUCAN_LIFT_ID)) beginToucanLift(toucan);
            event.setCanceled(true);
            return;
        }

        if (owEntity instanceof net.tiew.operationWild.entity.animals.terrestrial.FennecEntity fennec && (fennec.isCarried() || fennec.isPouncing())) {
            if (event.getButton() != GLFW.GLFW_MOUSE_BUTTON_RIGHT) return;
            if (event.getAction() == GLFW.GLFW_RELEASE) {
                if (fennecPounceChargeStartMs >= 0L) releaseFennecPounce(fennec);
                return;
            }
            if (event.getAction() != GLFW.GLFW_PRESS) return;

            if (fennec.isPouncing()) {
                boolean recallable = fennec.getPouncePhase() != net.tiew.operationWild.entity.animals.terrestrial.FennecEntity.POUNCE_RETURN;
                if (recallable) PacketDistributor.sendToServer(new OWAttackPacket(OWAttacksHandler.FENNEC_POUNCE_ID, OWAttackPacket.ACTION_EXECUTE, 0f));
                recordAttackClick(OWAttacksHandler.FENNEC_POUNCE_ID, !recallable);
                event.setCanceled(true);
                return;
            }

            if (net.tiew.operationWild.event.OWItemUseRestrictions.holdsRightClickItem(mc.player)) return;
            if (mc.hitResult != null && mc.hitResult.getType() == net.minecraft.world.phys.HitResult.Type.ENTITY) return;
            if (mc.player.isShiftKeyDown()) {
                if (!mc.player.getMainHandItem().isEmpty()) return;
                PacketDistributor.sendToServer(new net.tiew.operationWild.networking.packets.to_server.RedPandaDismountPacket());
                event.setCanceled(true);
                return;
            }
            if (targetsInteractiveBlock(mc)) return;

            if (!isRefusalLocked(OWAttacksHandler.FENNEC_POUNCE_ID)) beginFennecPounce(fennec);
            event.setCanceled(true);
            return;
        }

        if (owEntity instanceof net.tiew.operationWild.entity.animals.terrestrial.MoleEntity mole && (mole.isCarried() || mole.isTossing())) {
            if (event.getButton() != GLFW.GLFW_MOUSE_BUTTON_RIGHT) return;
            if (event.getAction() == GLFW.GLFW_RELEASE) {
                if (moleTossChargeStartMs >= 0L) releaseMoleToss(mole);
                return;
            }
            if (event.getAction() != GLFW.GLFW_PRESS) return;

            if (mole.isTossing()) {
                int tossPhase = mole.getTossPhase();
                boolean recallable = tossPhase != net.tiew.operationWild.entity.animals.terrestrial.MoleEntity.TOSS_RETURN
                        && tossPhase != net.tiew.operationWild.entity.animals.terrestrial.MoleEntity.TOSS_DIVE;
                if (recallable) PacketDistributor.sendToServer(new OWAttackPacket(OWAttacksHandler.MOLE_SECONDARY_ID, OWAttackPacket.ACTION_EXECUTE, 0f));
                recordAttackClick(OWAttacksHandler.MOLE_SECONDARY_ID, !recallable);
                event.setCanceled(true);
                return;
            }

            if (net.tiew.operationWild.event.OWItemUseRestrictions.holdsRightClickItem(mc.player)) return;
            if (mc.hitResult != null && mc.hitResult.getType() == net.minecraft.world.phys.HitResult.Type.ENTITY) return;
            if (mc.player.isShiftKeyDown()) {
                if (!mc.player.getMainHandItem().isEmpty()) return;
                PacketDistributor.sendToServer(new net.tiew.operationWild.networking.packets.to_server.RedPandaDismountPacket());
                event.setCanceled(true);
                return;
            }
            if (targetsInteractiveBlock(mc)) return;

            if (!isRefusalLocked(OWAttacksHandler.MOLE_SECONDARY_ID)) beginMoleToss(mole);
            event.setCanceled(true);
            return;
        }

        if (event.getButton() == GLFW.GLFW_MOUSE_BUTTON_RIGHT && owEntity instanceof TigerEntity grabTiger
                && grabTiger.isRiddenGrab()) {
            if (event.getAction() == GLFW.GLFW_PRESS) {
                PacketDistributor.sendToServer(new OWAttackPacket(OWAttacksHandler.ATTACK_JUMP_ID, OWAttackPacket.ACTION_EXECUTE, 0f));
                recordAttackClick(OWAttacksHandler.ATTACK_JUMP_ID, false);
                event.setCanceled(true);
            }
            return;
        }

        if (event.getButton() == GLFW.GLFW_MOUSE_BUTTON_RIGHT && !replayingRightPress) {
            if (event.getAction() == GLFW.GLFW_PRESS && deferRightPress(owEntity, mc.player)) {
                event.setCanceled(true);
                return;
            }
            if (event.getAction() == GLFW.GLFW_RELEASE && rightPressPending) {
                rightPressPending = false;
                if (rightPressHoldGated) {
                    if (tryKodiakForageTap(owEntity, rightPressAttackId)) return;
                    recordAttackClick(rightPressAttackId, true);
                    return;
                }
                replayRightPress(false);
            }
        }

        if (owEntity instanceof OrangutanEntity leftOrangutan && handleOrangutanLeft(leftOrangutan, event)) {
            if (event.getAction() == GLFW.GLFW_PRESS) event.setCanceled(true);
            return;
        }

        boolean isCrocGrabbing = owEntity instanceof CrocodileEntity && owEntity.isGrabbing();
        boolean isKodiakUltNapping = isKodiakNapping && owEntity instanceof KodiakEntity;

        if (owEntity instanceof net.tiew.operationWild.entity.animals.terrestrial.LionEntity lioness && !lioness.isMale()
                && handleLionessLatchInput(lioness, mc.player, event)) {
            event.setCanceled(true);
            return;
        }

        if (event.getButton() == GLFW.GLFW_MOUSE_BUTTON_LEFT && event.getAction() == GLFW.GLFW_PRESS) {
            if (owEntity.isPlayerControlledDeathRoll()) {
                // Test tolérant : isInWater() clignote à la surface, et le clic était alors avalé
                // sans même partir au serveur. C'est lui qui arbitre pour de bon (startDeathRoll).
                if (owEntity instanceof CrocodileEntity crocRoll) {
                    if (!crocRoll.isInWaterForDeathRoll() || crocRoll.isDeathRolling()) {
                        event.setCanceled(true);
                        return;
                    }
                }
                // Simple anti-flood, PAS une reproduction du délai serveur.
                //
                // Le verrou de 5,5 s d'avant partait à chaque envoi, y compris quand le serveur
                // refusait la demande — une roulade encore en récupération, ou une prise vieille de
                // moins d'une demi-seconde. Le joueur se retrouvait alors muselé par son propre
                // client pendant cinq secondes SANS que rien ne se soit passé : il martelait le clic
                // dans le vide, et seul le rare clic tombant après l'expiration du verrou aboutissait.
                // Le serveur tient déjà son propre délai et met la demande en attente ; ici on ne
                // fait plus que borner le débit de paquets.
                if (System.currentTimeMillis() >= deathRollCooldownEndMs) {
                    PacketDistributor.sendToServer(
                            new OWAttackPacket(-1, OWAttackPacket.ACTION_TRIGGER_DEATH_ROLL, 0f));
                    deathRollCooldownEndMs = System.currentTimeMillis() + 200L;
                }
                event.setCanceled(true);
                return;
            }
            // Orque : gueule pleine, le combo est refusé. Le serveur le refuse déjà (setCombo),
            // mais sans ce retour le clic passerait pour valide et lancerait le délai d'affichage.
            boolean isOrcaMouthFull = owEntity instanceof OrcaEntity orcaBite && orcaBite.hasSwallowed();

            if (isCrocGrabbing || isCrocTargeting || isKodiakUltNapping || isBoaTargeting || isOrcaMouthFull
                    || !owEntity.canStartCombo()) {
                recordComboClick(true);
                event.setCanceled(true);
                return;
            }
            // Pendant la Tornade de Poings, le combo clic-gauche est bloqué.
            if (owEntity instanceof KangarooEntity kSpin && kSpin.isSpinning()) {
                recordComboClick(true);
                event.setCanceled(true);
                return;
            }
            if (isCharging) return;
            long comboEnd = comboEndMsByEntity.getOrDefault(owEntity.getId(), -1L);
            boolean onCooldown = comboEnd > System.currentTimeMillis();
            recordComboClick(onCooldown);
            if (!onCooldown) {
                int comboMaxTicks = OWAttacksHandler.getComboMaxTimer(owEntity.getClass());
                comboEndMsByEntity.put(owEntity.getId(), System.currentTimeMillis() + comboMaxTicks * 50L);
            }
        }

        if (isCrocGrabbing || isCrocTargeting || isKodiakUltNapping || isBoaTargeting) {
            event.setCanceled(true);
            return;
        }

        // Boa — Crochets Venimeux : attaque secondaire instantanée en toggle sur le clic droit.
        if (event.getButton() == GLFW.GLFW_MOUSE_BUTTON_RIGHT
                && event.getAction() == GLFW.GLFW_PRESS
                && owEntity instanceof BoaEntity boa) {
            OWAttack venom = OWAttacksHandler.findInstantAttack(owEntity, event.getButton());
            if (venom != null) {
                handleBoaVenomToggle(venom, boa, mc.player);
                return;
            }
        }

        if (event.getButton() == GLFW.GLFW_MOUSE_BUTTON_RIGHT
                && event.getAction() == GLFW.GLFW_PRESS
                && owEntity instanceof net.tiew.operationWild.entity.animals.aquatic.HippopotamusEntity hippo) {
            OWAttack roll = OWAttacksHandler.findInstantAttack(owEntity, event.getButton());
            if (roll != null && roll.getId() == OWAttacksHandler.HIPPO_ROLL_ID) {
                handleHippoRollToggle(roll, hippo, mc.player);
                return;
            }
        }

        // Éléphant — Jet de Trompe : attaque secondaire MAINTENUE sur le clic droit (press + release).
        if (event.getButton() == GLFW.GLFW_MOUSE_BUTTON_RIGHT
                && owEntity instanceof net.tiew.operationWild.entity.animals.terrestrial.ElephantEntity elephant) {
            OWAttack spray = OWAttacksHandler.findInstantAttack(owEntity, event.getButton());
            if (spray != null && spray.getId() == OWAttacksHandler.WATER_SPRAY_ID) {
                handleElephantWaterSpray(spray, elephant, mc.player, event.getAction());
                return;
            }
        }

        // Calamar Colossal — Saisie Abyssale : clic droit maintenu pour viser, relâché pour harponner.
        if (event.getButton() == GLFW.GLFW_MOUSE_BUTTON_RIGHT
                && owEntity instanceof net.tiew.operationWild.entity.animals.aquatic.ColossalSquidEntity squid) {
            OWAttack grab = OWAttacksHandler.findInstantAttack(owEntity, event.getButton());
            if (grab != null && grab.getId() == OWAttacksHandler.MAELSTROM_ID) {
                if (event.getAction() == GLFW.GLFW_PRESS) handleColossalSquidMaelstrom(grab, squid, mc.player);
                return;
            }
            if (grab != null) {
                handleColossalSquidGrab(grab, squid, mc.player, event.getAction());
                return;
            }
        }

        if (event.getButton() == GLFW.GLFW_MOUSE_BUTTON_RIGHT
                && owEntity instanceof net.tiew.operationWild.entity.animals.flying.CondorEntity condor) {
            OWAttack talons = OWAttacksHandler.findInstantAttack(owEntity, event.getButton());
            if (talons != null && talons.getId() == OWAttacksHandler.CONDOR_TALONS_ID) {
                if (event.getAction() == GLFW.GLFW_PRESS) {
                    handleCondorTalons(talons, condor, mc.player);
                    event.setCanceled(true);
                }
                return;
            }
            if (talons != null && talons.getId() == OWAttacksHandler.CONDOR_WIND_ID) {
                if (event.getAction() == GLFW.GLFW_PRESS) {
                    handleCondorWind(talons, condor, mc.player);
                    event.setCanceled(true);
                }
                return;
            }
        }

        if (event.getButton() == GLFW.GLFW_MOUSE_BUTTON_RIGHT
                && owEntity instanceof net.tiew.operationWild.entity.animals.terrestrial.GiraffeEntity giraffe) {
            OWAttack blessing = OWAttacksHandler.findInstantAttack(owEntity, event.getButton());
            if (blessing != null && blessing.getId() == OWAttacksHandler.GIRAFFE_BLESSING_ID) {
                if (event.getAction() == GLFW.GLFW_PRESS) {
                    handleGiraffeBlessing(blessing, giraffe, mc.player);
                    event.setCanceled(true);
                } else if (event.getAction() == GLFW.GLFW_RELEASE && giraffeBlessingHeld) {
                    giraffeBlessingHeld = false;
                    PacketDistributor.sendToServer(new OWAttackPacket(blessing.getId(), OWAttackPacket.ACTION_CHARGE_CANCEL, 0f));
                }
                return;
            }
        }

        if (event.getButton() == GLFW.GLFW_MOUSE_BUTTON_RIGHT
                && owEntity instanceof net.tiew.operationWild.entity.animals.terrestrial.PeacockEntity peacock) {
            OWAttack link = OWAttacksHandler.findInstantAttack(owEntity, event.getButton());
            if (link != null && link.getId() == OWAttacksHandler.LIFE_LINK_ID) {
                handlePeacockLifeLink(link, peacock, mc.player, event.getAction());
                if (event.getAction() == GLFW.GLFW_PRESS) event.setCanceled(true);
                return;
            }
            if (link != null && link.getId() == OWAttacksHandler.FEATHER_VOLLEY_ID) {
                handlePeacockFeather(link, peacock, mc.player, event.getAction());
                if (event.getAction() == GLFW.GLFW_PRESS) event.setCanceled(true);
                return;
            }
        }

        if (event.getButton() == GLFW.GLFW_MOUSE_BUTTON_RIGHT
                && owEntity instanceof net.tiew.operationWild.entity.animals.terrestrial.KomodoDragonEntity komodo) {
            OWAttack acid = OWAttacksHandler.findInstantAttack(owEntity, event.getButton());
            if (acid != null && acid.getId() == OWAttacksHandler.KOMODO_ACID_SPIT_ID) {
                handleKomodoAcid(acid, komodo, mc.player, event.getAction());
                if (event.getAction() == GLFW.GLFW_PRESS) event.setCanceled(true);
                return;
            }
            if (acid != null && acid.getId() == OWAttacksHandler.KOMODO_SECONDARY_2_ID) {
                if (event.getAction() == GLFW.GLFW_PRESS) {
                    handleKomodoGaze(acid, komodo, mc.player);
                    event.setCanceled(true);
                }
                return;
            }
            if (acid != null) {
                if (event.getAction() == GLFW.GLFW_PRESS) {
                    recordAttackClick(acid.getId(), true);
                    event.setCanceled(true);
                }
                return;
            }
        }

        if (event.getButton() == GLFW.GLFW_MOUSE_BUTTON_RIGHT && owEntity instanceof RhinocerosEntity rhinoceros) {
            OWAttack charge = OWAttacksHandler.findInstantAttack(owEntity, event.getButton());
            if (charge != null && charge.getId() == OWAttacksHandler.RHINO_CHARGE_ID) {
                handleRhinoCharge(charge, rhinoceros, mc.player, event.getAction());
                if (event.getAction() == GLFW.GLFW_PRESS) event.setCanceled(true);
                return;
            }
        }

        if (event.getButton() == GLFW.GLFW_MOUSE_BUTTON_RIGHT && owEntity instanceof MantaEntity manta) {
            OWAttack spin = OWAttacksHandler.findInstantAttack(owEntity, event.getButton());
            if (spin != null && spin.getId() == OWAttacksHandler.MANTA_SPIN_ID) {
                if (event.getAction() == GLFW.GLFW_PRESS) {
                    handleMantaSpin(spin, manta, mc.player);
                    event.setCanceled(true);
                }
                return;
            }
        }

        if (event.getButton() == GLFW.GLFW_MOUSE_BUTTON_RIGHT
                && owEntity instanceof net.tiew.operationWild.entity.animals.aquatic.OarfishEntity oarfish) {
            OWAttack coil = OWAttacksHandler.findInstantAttack(owEntity, event.getButton());
            if (coil != null && coil.getId() == OWAttacksHandler.OARFISH_SECONDARY_ID) {
                if (event.getAction() == GLFW.GLFW_PRESS) {
                    handleOarfishCoil(coil, oarfish, mc.player);
                    event.setCanceled(true);
                }
                return;
            }
        }

        if (event.getButton() == GLFW.GLFW_MOUSE_BUTTON_RIGHT && owEntity instanceof HammerheadSharkEntity shark) {
            OWAttack contract = OWAttacksHandler.findInstantAttack(owEntity, event.getButton());
            if (contract != null && contract.getId() == OWAttacksHandler.HAMMERHEAD_CONTRACT_ID) {
                if (event.getAction() == GLFW.GLFW_PRESS) {
                    handleHammerheadContract(contract, shark, mc.player);
                    event.setCanceled(true);
                }
                return;
            }
        }

        if (event.getButton() == GLFW.GLFW_MOUSE_BUTTON_RIGHT && owEntity instanceof net.tiew.operationWild.entity.animals.aquatic.WhaleEntity whale) {
            OWAttack siphon = OWAttacksHandler.findInstantAttack(owEntity, event.getButton());
            if (siphon != null && siphon.getId() == OWAttacksHandler.WHALE_SECONDARY_ID) {
                handleWhaleSiphon(siphon, whale, mc.player, event.getAction());
                if (event.getAction() == GLFW.GLFW_PRESS) event.setCanceled(true);
                return;
            }
        }

        if (event.getButton() == GLFW.GLFW_MOUSE_BUTTON_RIGHT && owEntity instanceof WalrusEntity walrus) {
            OWAttack blubber = OWAttacksHandler.findInstantAttack(owEntity, event.getButton());
            if (blubber != null && blubber.getId() == OWAttacksHandler.WALRUS_BLUBBER_ID) {
                handleWalrusBlubber(blubber, walrus, mc.player, event.getAction());
                if (event.getAction() == GLFW.GLFW_PRESS) event.setCanceled(true);
                return;
            }
        }

        if (event.getButton() == GLFW.GLFW_MOUSE_BUTTON_RIGHT && owEntity instanceof OrangutanEntity orangutan) {
            OWAttack card = OWAttacksHandler.findInstantAttack(owEntity, event.getButton());
            boolean ownCard = card != null && (card.getId() == OWAttacksHandler.ORANGUTAN_GRAB_ID || card.getId() == OWAttacksHandler.ORANGUTAN_LEAP_ID);
            if (ownCard || orangutan.getGrabPhase() != OrangutanEntity.GRAB_NONE || isOrangutanLeapCharging()) {
                handleOrangutanRight(orangutan, mc.player, event.getAction(), ownCard ? card : null);
                if (event.getAction() == GLFW.GLFW_PRESS) event.setCanceled(true);
                return;
            }
        }

        // Kangourou — Tornade de Poings : attaque secondaire MAINTENUE sur le clic droit (press + release).
        if (event.getButton() == GLFW.GLFW_MOUSE_BUTTON_RIGHT
                && owEntity instanceof KangarooEntity kangaroo) {
            OWAttack whirlwind = OWAttacksHandler.findInstantAttack(owEntity, event.getButton());
            if (whirlwind != null) {
                handleKangarooWhirlwind(whirlwind, kangaroo, mc.player, event.getAction());
                return;
            }
        }

        OWChargedAttack attack = OWAttacksHandler.findChargedAttack(owEntity, event.getButton());
        if (attack == null) return;

        if (event.getAction() == GLFW.GLFW_PRESS) {
            if (isAttackOnCooldown(owEntity, attack)) {
                recordAttackClick(attack.getId(), true);
                return;
            }
            if (isCharging) {
                recordAttackClick(attack.getId(), true);
                return;
            }
            if (owEntity.isCombo()) {
                recordAttackClick(attack.getId(), true);
                return;
            }
            if (playerHoldsUsableItem(mc.player)) {
                recordAttackClick(attack.getId(), true);
                return;
            }
            if (shortChargeCooldownEndMs > System.currentTimeMillis()) {
                recordAttackClick(attack.getId(), true);
                return;
            }
            if (!attack.canUse(owEntity)) {
                recordAttackClick(attack.getId(), true);
                return;
            }
            if (owEntity.isAttackLocked()) {
                recordAttackClick(attack.getId(), true);
                return;
            }
            if (owEntity.getVitalEnergy() > owEntity.getVitalEnergyCapacity() - attack.getEnergyRequired()) {
                owEntity.canShowVitalEnergyLack = true;
                recordAttackClick(attack.getId(), true);
                return;
            }

            isCharging = true;
            chargeStartMs = System.currentTimeMillis();
            chargeDirection = mc.player.getLookAngle();
            currentAttack = attack;

            PacketDistributor.sendToServer(
                    new OWAttackPacket(attack.getId(), OWAttackPacket.ACTION_CHARGE_START, 0f));

            // Prédiction côté client : la pose de charge part sans attendre le serveur. Elle dépend
            // de la carte en main — le tigre en porte deux, et poser la pose de bond pendant une
            // amorce de rugissement montrerait un geste que la bête n'est pas en train de faire.
            if (owEntity instanceof net.tiew.operationWild.entity.animals.terrestrial.TigerEntity tiger) {
                if (attack.getId() == OWAttacksHandler.ATTACK_JUMP_ID) tiger.isPreparing = true;
                else if (attack.getId() == OWAttacksHandler.PRIMAL_ROAR_ID) tiger.setRoarCharging(true);
            }

        } else if (event.getAction() == GLFW.GLFW_RELEASE) {
            if (!isCharging || currentAttack != attack) {
                tryKodiakForageTap(owEntity, attack.getId());
                return;
            }

            long elapsed = System.currentTimeMillis() - chargeStartMs;
            isCharging = false;
            chargeDirection = mc.player.getLookAngle();

            if (elapsed >= attack.getMinChargeMs()) {
                float chargeFactor = (float) Math.min(
                        (double)(elapsed - attack.getMinChargeMs()) / (attack.getMaxChargeMs() - attack.getMinChargeMs()),
                        1.0);

                PacketDistributor.sendToServer(
                        new OWAttackPacket(attack.getId(), OWAttackPacket.ACTION_CHARGE_RELEASE, chargeFactor));

                if (mc.player.getRootVehicle() instanceof OWEntity entity) {
                    boolean hasEnergy = entity.getVitalEnergy() <= entity.getVitalEnergyCapacity() - attack.getEnergyRequired();

                    recordAttackClick(attack.getId(), !hasEnergy);

                    if (hasEnergy) {
                        armCooldown(entity, attack);
                    }
                    attack.applyLocalEffect(entity, chargeFactor, chargeDirection);

                    if (attack.getId() == OWAttacksHandler.ORCA_TAIL_SLAP_ID && hasEnergy) {
                        orcaTailSlapEffectStartMs = System.currentTimeMillis()
                                + OWAttacksConstants.Orca.TAIL_SLAP_IMPACT_TICK * 50L;
                    }
                }
            }  else if (owEntity instanceof KodiakEntity && attack.getId() == OWAttacksHandler.PAW_SLAM_ID
                    && System.currentTimeMillis() - rightPressPendingMs <= KODIAK_FORAGE_TAP_MS) {
                PacketDistributor.sendToServer(
                        new OWAttackPacket(attack.getId(), OWAttackPacket.ACTION_CHARGE_CANCEL, 0f));
                tryKodiakForageTap(owEntity, attack.getId());
            }  else {
                shortChargeCooldownEndMs = System.currentTimeMillis() + 300L;
                recordAttackClick(attack.getId(), true);
                PacketDistributor.sendToServer(
                        new OWAttackPacket(attack.getId(), OWAttackPacket.ACTION_CHARGE_CANCEL, 0f));
                if (owEntity instanceof TigerEntity tiger) {
                    if (attack.getId() == OWAttacksHandler.ATTACK_JUMP_ID) tiger.isPreparing = false;
                    else if (attack.getId() == OWAttacksHandler.PRIMAL_ROAR_ID) tiger.setRoarCharging(false);
                }
            }

            currentAttack = null;
        }
    }
}
