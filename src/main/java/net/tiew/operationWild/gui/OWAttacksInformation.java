package net.tiew.operationWild.gui;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.Style;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.world.entity.player.Player;
import net.tiew.operationWild.OperationWild;
import net.tiew.operationWild.core.OWKeysBinding;
import net.tiew.operationWild.entity.OWEntity;
import net.tiew.operationWild.entity.animals.aquatic.ColossalSquidEntity;
import net.tiew.operationWild.entity.animals.aquatic.CrocodileEntity;
import net.tiew.operationWild.entity.animals.aquatic.HippopotamusEntity;
import net.tiew.operationWild.entity.animals.aquatic.OrcaEntity;
import net.tiew.operationWild.entity.animals.terrestrial.BoaEntity;
import net.tiew.operationWild.entity.animals.terrestrial.ElephantEntity;
import net.tiew.operationWild.entity.animals.terrestrial.GorillaEntity;
import net.tiew.operationWild.entity.animals.terrestrial.KangarooEntity;
import net.tiew.operationWild.entity.animals.terrestrial.KodiakEntity;
import net.tiew.operationWild.entity.animals.terrestrial.LionEntity;
import net.tiew.operationWild.entity.animals.terrestrial.PeacockEntity;
import net.tiew.operationWild.entity.animals.terrestrial.RedPandaEntity;
import net.tiew.operationWild.entity.animals.terrestrial.TigerEntity;
import net.tiew.operationWild.entity.attacks.OWAttacksConstants;
import net.tiew.operationWild.entity.attacks.OWAttacksHandler;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;

/**
 * Overlay d'information sur les attaques — affiché tant que la touche dédiée est maintenue.
 *
 * ─── Ajouter une entité ──────────────────────────────────────────────────────
 *   1. Créer un nouveau bloc dans la section "DÉFINITIONS" ci-dessous.
 *   2. PROFILES.put(MonEntity.class, new EntityProfile(...)).
 *   3. Pour les cartes, coordonnées de la carte dans ow_entity_attacks_cards.png.
 *
 * ─── Formater du texte ───────────────────────────────────────────────────────
 *   e -> desc("ow.attacks.xxx.desc", val("3"), val(e.getDamage()))
 */
public class OWAttacksInformation {

    // ── Textures ──────────────────────────────────────────────────────────────
    private static final ResourceLocation BG    = ResourceLocation.fromNamespaceAndPath(
            OperationWild.MOD_ID, "textures/overlay/attacks_information.png");
    private static final int CARD_SIZE = OWAttackCards.CARD_SIZE;
    private static final int BG_W      = 256;
    private static final int BG_H      = 136;

    // ── Animation ouverte / fermée ────────────────────────────────────────────
    private static long    openStartMs  = -1L;
    private static long    closeStartMs = -1L;
    private static boolean wasKeyDown   = false;
    private static final long ANIM_MS   = 160L;

    /** Appelé chaque tick client (depuis ClientEvents). */
    public static void tick() {
        boolean keyDown = OWKeysBinding.OW_ATTACKS_INFO.isDown();
        long    now     = System.currentTimeMillis();

        if (keyDown && !wasKeyDown) {
            openStartMs  = now;
            closeStartMs = -1L;
        } else if (!keyDown && wasKeyDown) {
            closeStartMs = now;
            openStartMs  = -1L;
        }
        wasKeyDown = keyDown;
    }

    /** true pendant l'ouverture, la phase active et la fermeture animée. */
    public static boolean shouldRender() {
        long now = System.currentTimeMillis();
        return wasKeyDown || (closeStartMs >= 0 && now - closeStartMs < ANIM_MS);
    }

    private static float animScale() {
        long now = System.currentTimeMillis();
        if (openStartMs  >= 0) return easeOut(Math.min(1f, (float)(now - openStartMs)  / ANIM_MS));
        if (closeStartMs >= 0) return easeOut(Math.max(0f, 1f - (float)(now - closeStartMs) / ANIM_MS));
        return 1f;
    }

    private static float easeOut(float t) { return 1f - (1f - t) * (1f - t); }

    // =========================================================================
    //  MODÈLE DE DONNÉES
    // =========================================================================

    record AttackSlot(
            int cardTexX, int cardTexY,
            String keyLabel,
            Component title,
            Function<OWEntity, Component> desc
    ) {
        boolean hasCard() { return cardTexX >= 0; }
    }

    record EntityProfile(
            AttackSlot combo,
            AttackSlot charged,
            AttackSlot charged2,
            AttackSlot ultimate,
            AttackSlot passive
    ) {
        /** Espèce à carte secondaire unique : la seconde reste vide. */
        EntityProfile(AttackSlot combo, AttackSlot charged, AttackSlot ultimate, AttackSlot passive) {
            this(combo, charged, null, ultimate, passive);
        }

        /**
         * Colonnes d'attaque (combo/secondaire/ultime) ; les null sont filtrés → moins de colonnes.
         * Le passif est affiché à part (bandeau du bas), pas comme une colonne.
         *
         * <p>Une espèce qui porte plusieurs cartes secondaires n'en documente qu'une : celle qui est
         * en place. La fiche reste ainsi sur trois colonnes lisibles, et dit ce que fait vraiment le
         * clic droit à cet instant — comme le HUD, qui n'affiche lui aussi que la carte équipée.</p>
         */
        AttackSlot[] columnSlots(OWEntity entity) {
            AttackSlot secondary = charged2 != null && entity.getSecondaryAttackIndex() == 1 ? charged2 : charged;
            return java.util.stream.Stream.of(combo, secondary, ultimate)
                    .filter(java.util.Objects::nonNull)
                    .toArray(AttackSlot[]::new);
        }
    }

    private static final Map<Class<? extends OWEntity>, EntityProfile> PROFILES = new HashMap<>();
    private static final EntityProfile LIONESS_PROFILE;

    // =========================================================================
    //  DÉFINITIONS DES ENTITÉS  ──  MODIFIER / AJOUTER ICI
    // =========================================================================

    static {

        // ──────────────────────────────────────────────────────────────────────
        //  TIGRE
        // ──────────────────────────────────────────────────────────────────────
        PROFILES.put(TigerEntity.class, new EntityProfile(

            new AttackSlot(0, 0, "LMB",
                title("ow.attacks.tiger.combo.title"),
                e -> desc("ow.attacks.tiger.combo.desc",
                    val("0.6"), val(e.getDamageToClient() / 3))
            ),

            new AttackSlot(20, 0, "RMB",
                title("ow.attacks.tiger.bond.title"),
                e -> desc("ow.attacks.tiger.bond.desc",
                    val((int) OWAttacksConstants.Tiger.BOND_MIN_RANGE),
                    val((int) OWAttacksConstants.Tiger.BOND_MAX_RANGE),
                    val(OWAttacksConstants.Tiger.BOND_COOLDOWN_TICKS / 20))
            ),

            new AttackSlot(40, 0, "RMB",
                title("ow.attacks.tiger.primal_roar.title"),
                e -> desc("ow.attacks.tiger.primal_roar.desc",
                    val(OWAttacksConstants.Tiger.PRIMAL_ROAR_CHARGE_MS / 1000),
                    val((int) OWAttacksConstants.Tiger.PRIMAL_ROAR_RADIUS),
                    val(OWAttacksConstants.Tiger.PRIMAL_ROAR_FEAR_TICKS / 20),
                    val(OWAttacksConstants.Tiger.PRIMAL_ROAR_COOLDOWN_TICKS / 20))
            ),

            new AttackSlot(60, 0, "X",
                title("ow.attacks.tiger.shadow_strike.title"),
                e -> desc("ow.attacks.tiger.shadow_strike.desc",
                    val(OWAttacksConstants.Tiger.SHADOW_STRIKE_DURATION_TICKS / 20),
                    val("15"),
                    val("25"),
                    val(Math.round(OWAttacksConstants.Tiger.PREDATOR_THRESHOLD * 100)),
                    val(Math.round(OWAttacksConstants.Tiger.EXECUTION_DAMAGE_RATIO * 100)),
                    val(String.valueOf(OWAttacksConstants.Tiger.SHADOW_STRIKE_COOLDOWN_TICKS / 20)))
            ),

            new AttackSlot(-1, -1, "",
                title("ow.attacks.tiger.predator_sense.title"),
                e -> desc("ow.attacks.tiger.predator_sense.desc",
                        val(Math.round(OWAttacksConstants.Tiger.PREDATOR_THRESHOLD * 100)),
                        val((int) OWAttacksConstants.Tiger.PREDATOR_RADIUS),
                        val(Math.round(OWAttacksConstants.Tiger.SCENT_THRESHOLD * 100)),
                        val((int) OWAttacksConstants.Tiger.SCENT_RADIUS),
                        val(OWAttacksConstants.Tiger.SCENT_DURATION_TICKS / 20))
            )

        ));



        PROFILES.put(CrocodileEntity.class, new EntityProfile(

                new AttackSlot(0, 40, "LMB",
                        title("ow.attacks.crocodile.combo.title"),
                        e -> desc("ow.attacks.crocodile.combo.desc",
                                val("0.75"), val(e.getDamageToClient() / 3))
                ),

                new AttackSlot(20, 40, "RMB",
                        title("ow.attacks.crocodile.mouth.title"),
                        e -> desc("ow.attacks.crocodile.mouth.desc",
                                val("3"), val(OWAttacksConstants.Crocodile.MOUTH_SLAM_COOLDOWN_TICKS / 20), val(e.getDamageToClient()))
                ),

                new AttackSlot(40, 40, "X",
                        title("ow.attacks.crocodile.primal_dive.title"),
                        // Total d'une rotation, déduit des constantes de l'entité : recopier le
                        // chiffre ici l'aurait laissé vieillir au premier rééquilibrage.
                        e -> desc("ow.attacks.crocodile.primal_dive.desc",
                                val(CrocodileEntity.PRIMAL_DIVE_GRAB_TICKS / 20),
                                val(e.getDamageToClient()
                                        * CrocodileEntity.DEATH_ROLL_BITE_RATIO
                                        * CrocodileEntity.DEATH_ROLL_BITES),
                                val(OWAttacksConstants.Crocodile.PRIMAL_DIVE_COOLDOWN_TICKS / 20))
                ),

                new AttackSlot(-1, -1, "",
                        title("ow.attacks.crocodile.reptilian.title"),
                        e -> desc("ow.attacks.crocodile.reptilian.desc",
                                val("10"))
                )

        ));


        PROFILES.put(KodiakEntity.class, new EntityProfile(

                new AttackSlot(0, 20, "LMB",
                        title("ow.attacks.kodiak.combo.title"),
                        e -> desc("ow.attacks.kodiak.combo.desc",
                                val("0.75"), val(e.getDamageToClient() / 3))
                ),

                new AttackSlot(20, 20, "RMB",
                        title("ow.attacks.kodiak.paw_slam.title"),
                        e -> desc("ow.attacks.kodiak.paw_slam.desc",
                                val("3"), val(OWAttacksConstants.Kodiak.PAW_SLAM_COOLDOWN_TICKS / 20))
                ),

                new AttackSlot(40, 20, "X",
                        title("ow.attacks.kodiak.nap.title"),
                        e -> desc("ow.attacks.kodiak.nap.desc",
                                val(OWAttacksConstants.Kodiak.NAP_DURATION_TICKS / 20),
                                val("3"), val("80"),
                                val(OWAttacksConstants.Kodiak.NAP_COOLDOWN_TICKS / 20))
                ),

                new AttackSlot(-1, -1, "",
                        title("ow.attacks.kodiak.butcher.title"),
                        e -> desc("ow.attacks.kodiak.butcher.desc",
                                val((OWAttacksHandler.KodiakPassives.BUTCHER_INSTINCT_MULTIPLIER - 1) * 100))
                )

        ));

        // PROFILES.put(KodiakEntity.class, new EntityProfile(
        //     new AttackSlot( 0, 40, "LMB", title("ow.attacks.kodiak.combo.title"),  e -> desc("ow.attacks.kodiak.combo.desc")),
        //     new AttackSlot(20, 40, "RMB", title("ow.attacks.kodiak.charge.title"), e -> desc("ow.attacks.kodiak.charge.desc")),
        //     new AttackSlot(40, 40, "X",   title("ow.attacks.kodiak.ult.title"),    e -> desc("ow.attacks.kodiak.ult.desc")),
        //     new AttackSlot(-1, -1, "",    title("ow.attacks.kodiak.passive.title"),e -> desc("ow.attacks.kodiak.passive.desc"))
        // ));


        // ──────────────────────────────────────────────────────────────────────
        //  BOA
        // ──────────────────────────────────────────────────────────────────────
        PROFILES.put(BoaEntity.class, new EntityProfile(

                new AttackSlot(0, 180, "LMB",
                        title("ow.attacks.boa.combo.title"),
                        e -> desc("ow.attacks.boa.combo.desc",
                                val("0.5"), val(e.getDamageToClient() / 3))
                ),

                new AttackSlot(20, 180, "RMB",
                        title("ow.attacks.boa.venom.title"),
                        e -> desc("ow.attacks.boa.venom.desc",
                                val(OWAttacksConstants.Boa.VENOM_FANGS_MIN_DURATION_TICKS / 20),
                                val(OWAttacksConstants.Boa.VENOM_FANGS_MAX_DURATION_TICKS / 20),
                                val(OWAttacksConstants.Boa.VENOM_FANGS_COOLDOWN_TICKS / 20))
                ),

                new AttackSlot(40, 180, "X",
                        title("ow.attacks.boa.ultimate.title"),
                        e -> desc("ow.attacks.boa.ultimate.desc",
                                val((int) OWAttacksConstants.Boa.CONSTRICT_ULT_RANGE))
                ),

                new AttackSlot(-1, -1, "",
                        title("ow.attacks.boa.thermal_vision.title"),
                        e -> desc("ow.attacks.boa.thermal_vision.desc",
                                val((int) OWAttacksConstants.Boa.THERMAL_MAX_HP))
                )

        ));

        PROFILES.put(GorillaEntity.class, new EntityProfile(

                new AttackSlot(0, 120, "LMB",
                        title("ow.attacks.gorilla.combo.title"),
                        e -> desc("ow.attacks.gorilla.combo.desc",
                                val("0.75"), val(e.getDamageToClient() / 3))
                ),

                new AttackSlot(20, 120, "RMB",
                        title("ow.attacks.gorilla.rock_throw.title"),
                        e -> desc("ow.attacks.gorilla.rock_throw.desc",
                                val((int) (e.getDamageToClient() * OWAttacksConstants.Gorilla.ROCK_THROW_MAX_DAMAGE_RATIO)),
                                val((int) OWAttacksConstants.Gorilla.ROCK_THROW_IMPACT_RADIUS),
                                val(OWAttacksConstants.Gorilla.SECONDARY_COOLDOWN_TICKS / 20))
                ),

                new AttackSlot(40, 120, "RMB",
                        title("ow.attacks.gorilla.rider_launch.title"),
                        e -> desc("ow.attacks.gorilla.rider_launch.desc",
                                val(OWAttacksConstants.Gorilla.SECONDARY_COOLDOWN_TICKS / 20))
                ),

                new AttackSlot(60, 120, "X",
                        title("ow.attacks.gorilla.chest_beat.title"),
                        e -> desc("ow.attacks.gorilla.chest_beat.desc",
                                val((int) OWAttacksConstants.Gorilla.CHEST_BEAT_RADIUS),
                                val((int) (OWAttacksConstants.Gorilla.CHEST_BEAT_ALLY_DAMAGE_BONUS * 100)),
                                val(OWAttacksConstants.Gorilla.CHEST_BEAT_DURATION_TICKS / 20),
                                val(OWAttacksConstants.Gorilla.CHEST_BEAT_COOLDOWN_TICKS / 20))
                ),

                new AttackSlot(-1, -1, "",
                        title("ow.attacks.gorilla.cold_blood.title"),
                        e -> desc("ow.attacks.gorilla.cold_blood.desc")
                )

        ));

        PROFILES.put(HippopotamusEntity.class, new EntityProfile(

                new AttackSlot(0, 140, "LMB",
                        title("ow.attacks.hippopotamus.combo.title"),
                        e -> desc("ow.attacks.hippopotamus.combo.desc",
                                val("0.75"), val(e.getDamageToClient() / 3))
                ),

                new AttackSlot(20, 140, "RMB",
                        title("ow.attacks.hippopotamus.roll.title"),
                        e -> desc("ow.attacks.hippopotamus.roll.desc",
                                val((int) OWAttacksConstants.Hippopotamus.ROLL_START_ENERGY),
                                val((int) (OWAttacksConstants.Hippopotamus.ROLL_CRUSH_DAMAGE_RATIO * 100)),
                                val(OWAttacksConstants.Hippopotamus.ROLL_COOLDOWN_TICKS / 20))
                ),

                new AttackSlot(40, 140, "X",
                        title("ow.attacks.hippopotamus.river_fury.title"),
                        e -> desc("ow.attacks.hippopotamus.river_fury.desc",
                                val(OWAttacksConstants.Hippopotamus.FURY_DURATION_TICKS / 20),
                                val((int) (OWAttacksConstants.Hippopotamus.FURY_DAMAGE_BONUS * 100)),
                                val((int) (OWAttacksConstants.Hippopotamus.FURY_GRUDGE_PER_HIT * 100)),
                                val((int) (OWAttacksConstants.Hippopotamus.FURY_DAMAGE_REDUCTION * 100)),
                                val((int) (OWAttacksConstants.Hippopotamus.FURY_WATER_SPEED_BONUS * 100)),
                                val(OWAttacksConstants.Hippopotamus.FURY_COOLDOWN_TICKS / 20))
                ),

                new AttackSlot(-1, -1, "",
                        title("ow.attacks.hippopotamus.river_surge.title"),
                        e -> desc("ow.attacks.hippopotamus.river_surge.desc",
                                val(OWAttacksConstants.Hippopotamus.RIVER_SURGE_TICKS / 20),
                                val((int) (OWAttacksConstants.Hippopotamus.RIVER_SURGE_SPEED_BONUS * 100)))
                )

        ));

        PROFILES.put(PeacockEntity.class, new EntityProfile(

                new AttackSlot(0, 160, "LMB",
                        title("ow.attacks.peacock.combo.title"),
                        e -> desc("ow.attacks.peacock.combo.desc",
                                val("0.9"), val(e.getDamageToClient() / 3))
                ),

                new AttackSlot(20, 160, "RMB",
                        title("ow.attacks.peacock.life_link.title"),
                        e -> desc("ow.attacks.peacock.life_link.desc",
                                val((int) (OWAttacksConstants.Peacock.LINK_TRANSFER_RATIO * 100 * 20 / OWAttacksConstants.Peacock.LINK_TRANSFER_INTERVAL)),
                                val((int) (OWAttacksConstants.Peacock.LINK_AMPLIFICATION * 100)),
                                val((int) (OWAttacksConstants.Peacock.LINK_DONOR_FLOOR * 100)),
                                val((int) OWAttacksConstants.Peacock.LINK_MAX_DISTANCE),
                                val((int) OWAttacksConstants.Peacock.LINK_START_ENERGY),
                                val(OWAttacksConstants.Peacock.LINK_DURATION_TICKS / 20))
                ),

                new AttackSlot(40, 160, "RMB",
                        title("ow.attacks.peacock.feather_volley.title"),
                        e -> desc("ow.attacks.peacock.feather_volley.desc",
                                val(e.getDamageToClient() / (e instanceof net.tiew.operationWild.entity.animals.terrestrial.PeacockEntity tempest
                                        ? tempest.getFeatherDamageDivisor() : OWAttacksConstants.Peacock.FEATHER_DAMAGE_DIVISOR)),
                                val((int) OWAttacksConstants.Peacock.FEATHER_HEAL),
                                val(e instanceof net.tiew.operationWild.entity.animals.terrestrial.PeacockEntity peacock
                                        ? peacock.getFeatherMaxStock() : OWAttacksConstants.Peacock.FEATHER_MAX_STOCK),
                                val(OWAttacksConstants.Peacock.FEATHER_REGEN_TICKS / 20))
                ),

                new AttackSlot(60, 160, "X",
                        title("ow.attacks.peacock.royal_sweep.title"),
                        e -> desc("ow.attacks.peacock.royal_sweep.desc",
                                val((int) OWAttacksConstants.Peacock.SWEEP_SHARE_RADIUS),
                                val(OWAttacksConstants.Peacock.SWEEP_COOLDOWN_TICKS / 20))
                ),

                new AttackSlot(-1, -1, "",
                        title("ow.attacks.peacock.dazzling_glint.title"),
                        e -> desc("ow.attacks.peacock.dazzling_glint.desc",
                                val(Math.round(net.tiew.operationWild.entity.animals.terrestrial.PeacockEntity.DAZZLE_STUN_CHANCE * 100)),
                                val(net.tiew.operationWild.entity.animals.terrestrial.PeacockEntity.DAZZLE_STUN_TICKS / 20)))

        ));

        PROFILES.put(net.tiew.operationWild.entity.animals.flying.CondorEntity.class, new EntityProfile(

                new AttackSlot(176, 100, "LMB",
                        title("ow.attacks.condor.combo.title"),
                        e -> desc("ow.attacks.condor.combo.desc",
                                val("0.8"), val(e.getDamageToClient() / 3))
                ),

                new AttackSlot(196, 100, "RMB",
                        title("ow.attacks.condor.talons.title"),
                        e -> desc("ow.attacks.condor.talons.desc",
                                val(OWAttacksConstants.Condor.ENEMY_MAX_CARRY_TICKS / 20),
                                val(OWAttacksConstants.Condor.TALON_COOLDOWN_TICKS / 20))
                ),

                new AttackSlot(216, 100, "RMB",
                        title("ow.attacks.condor.wind.title"),
                        e -> desc("ow.attacks.condor.wind.desc",
                                val((int) OWAttacksConstants.Condor.WIND_RADIUS),
                                val(OWAttacksConstants.Condor.WIND_COOLDOWN_TICKS / 20))
                ),

                new AttackSlot(236, 100, "X",
                        title("ow.attacks.condor.storm.title"),
                        e -> desc("ow.attacks.condor.storm.desc",
                                val((int) OWAttacksConstants.Condor.DIVE_MIN_HEIGHT),
                                val(OWAttacksConstants.Condor.DIVE_COOLDOWN_TICKS / 20))
                ),

                new AttackSlot(-1, -1, "",
                        title("ow.attacks.condor.guarded_descent.title"),
                        e -> desc("ow.attacks.condor.guarded_descent.desc",
                                val(net.tiew.operationWild.entity.passives.OWSpeciesPassives.CONDOR_FALL_GRACE_TICKS / 20)))

        ));

        PROFILES.put(net.tiew.operationWild.entity.animals.terrestrial.GiraffeEntity.class, new EntityProfile(

                new AttackSlot(196, 140, "LMB",
                        title("ow.attacks.giraffe.combo.title"),
                        e -> desc("ow.attacks.giraffe.combo.desc",
                                val("0.9"), val(e.getDamageToClient() / 3))
                ),

                new AttackSlot(216, 140, "RMB",
                        title("ow.attacks.giraffe.blessing.title"),
                        e -> desc("ow.attacks.giraffe.blessing.desc",
                                val((int) OWAttacksConstants.Giraffe.BLESSING_HEAL_PER_SECOND),
                                val((int) OWAttacksConstants.Giraffe.BLESSING_VITAL_PER_SECOND),
                                val(OWAttacksConstants.Giraffe.BLESSING_MAX_TICKS / 20),
                                val((int) OWAttacksConstants.Giraffe.BLESSING_AIM_RANGE),
                                val(OWAttacksConstants.Giraffe.BLESSING_COOLDOWN_TICKS / 20))
                ),

                new AttackSlot(236, 140, "X",
                        title("ow.attacks.giraffe.sentinel.title"),
                        e -> desc("ow.attacks.giraffe.sentinel.desc",
                                val((int) OWAttacksConstants.Giraffe.SENTINEL_RADIUS),
                                val(OWAttacksConstants.Giraffe.SENTINEL_DURATION_TICKS / 20),
                                val((int) OWAttacksConstants.Giraffe.SENTINEL_HEAL_PER_SECOND),
                                val((int) (OWAttacksConstants.Giraffe.SENTINEL_DAMAGE_REDUCTION * 100)),
                                val(OWAttacksConstants.Giraffe.SENTINEL_COOLDOWN_TICKS / 20))
                ),

                new AttackSlot(-1, -1, "",
                        title("ow.attacks.giraffe.caring_gaze.title"),
                        e -> desc("ow.attacks.giraffe.caring_gaze.desc",
                                val((int) net.tiew.operationWild.entity.passives.OWSpeciesPassives.GIRAFFE_RADIUS)))

        ));

        PROFILES.put(net.tiew.operationWild.entity.animals.terrestrial.KomodoDragonEntity.class, new EntityProfile(

                new AttackSlot(80, 40, "LMB",
                        title("ow.attacks.komodo_dragon.combo.title"),
                        e -> desc("ow.attacks.komodo_dragon.combo.desc",
                                val("0.6"), val(e.getDamageToClient() / 3),
                                val(OWAttacksConstants.KomodoDragon.BITE_POISON_TICKS / 20))
                ),

                new AttackSlot(100, 40, "RMB",
                        title("ow.attacks.komodo_dragon.acid_spit.title"),
                        e -> desc("ow.attacks.komodo_dragon.acid_spit.desc",
                                val((int) OWAttacksConstants.KomodoDragon.ACID_HIT_DAMAGE),
                                val(OWAttacksConstants.KomodoDragon.POOL_DURATION_TICKS / 20),
                                val(OWAttacksConstants.KomodoDragon.ACID_MAX_STOCK),
                                val(OWAttacksConstants.KomodoDragon.ACID_REGEN_TICKS / 20))
                ),

                new AttackSlot(120, 40, "RMB",
                        title("ow.attacks.komodo_dragon.secondary_2.title"),
                        e -> desc("ow.attacks.komodo_dragon.secondary_2.desc",
                                val((int) OWAttacksConstants.KomodoDragon.GAZE_RANGE))
                ),

                new AttackSlot(140, 40, "X",
                        title("ow.attacks.komodo_dragon.ultimate.title"),
                        e -> desc("ow.attacks.komodo_dragon.ultimate.desc",
                                val((int) OWAttacksConstants.KomodoDragon.ERUPTION_RAIN_MAX_RADIUS),
                                val(OWAttacksConstants.KomodoDragon.ERUPTION_COOLDOWN_TICKS / 20))
                ),

                new AttackSlot(-1, -1, "",
                        title("ow.attacks.komodo_dragon.predator_eye.title"),
                        e -> desc("ow.attacks.komodo_dragon.predator_eye.desc",
                                val((int) net.tiew.operationWild.entity.passives.OWSpeciesPassives.KOMODO_RADIUS)))

        ));

        PROFILES.put(net.tiew.operationWild.entity.animals.terrestrial.RhinocerosEntity.class, new EntityProfile(

                new AttackSlot(196, 220, "LMB",
                        title("ow.attacks.rhinoceros.combo.title"),
                        e -> desc("ow.attacks.rhinoceros.combo.desc",
                                val("0.8"), val(e.getDamageToClient() / 3),
                                val((int) (OWAttacksConstants.Rhinoceros.GORE_DAMAGE_BONUS * 100)))
                ),

                new AttackSlot(216, 220, "RMB",
                        title("ow.attacks.rhinoceros.charge.title"),
                        e -> desc("ow.attacks.rhinoceros.charge.desc",
                                val(OWAttacksConstants.Rhinoceros.CHARGE_MIN_TICKS / 20),
                                val(OWAttacksConstants.Rhinoceros.CHARGE_FULL_TICKS / 20),
                                val((int) (OWAttacksConstants.Rhinoceros.CHARGE_DAMAGE_MAX * 100)),
                                val((int) OWAttacksConstants.Rhinoceros.CHARGE_ENERGY),
                                val(OWAttacksConstants.Rhinoceros.CHARGE_COOLDOWN_TICKS / 20))
                ),

                new AttackSlot(236, 220, "X",
                        title("ow.attacks.rhinoceros.ultimate.title"),
                        e -> desc("ow.attacks.rhinoceros.ultimate.desc",
                                val((int) (OWAttacksConstants.Rhinoceros.THUNDER_START + OWAttacksConstants.Rhinoceros.THUNDER_ROWS - 1)),
                                val(OWAttacksConstants.Rhinoceros.THUNDER_COOLDOWN_TICKS / 20))
                ),

                new AttackSlot(-1, -1, "",
                        title("ow.attacks.rhinoceros.armored_hide.title"),
                        e -> desc("ow.attacks.rhinoceros.armored_hide.desc"))

        ));

        PROFILES.put(net.tiew.operationWild.entity.animals.aquatic.WalrusEntity.class, new EntityProfile(

                new AttackSlot(196, 20, "LMB",
                        title("ow.attacks.walrus.combo.title"),
                        e -> desc("ow.attacks.walrus.combo.desc",
                                val("0.8"), val(e.getDamageToClient() / 3))
                ),

                new AttackSlot(216, 20, "RMB",
                        title("ow.attacks.walrus.blubber.title"),
                        e -> desc("ow.attacks.walrus.blubber.desc",
                                val(OWAttacksConstants.Walrus.BLUBBER_MAX_TICKS / 20),
                                val(OWAttacksConstants.Walrus.BLUBBER_CAPACITY),
                                val((int) OWAttacksConstants.Walrus.BLUBBER_ENERGY),
                                val(OWAttacksConstants.Walrus.BLUBBER_COOLDOWN_TICKS / 20))
                ),

                new AttackSlot(236, 20, "X",
                        title("ow.attacks.walrus.wall.title"),
                        e -> desc("ow.attacks.walrus.wall.desc",
                                val(OWAttacksConstants.Walrus.WALL_SPIKES),
                                val((int) (OWAttacksConstants.Walrus.WALL_DAMAGE_SHARE * 100)),
                                val(OWAttacksConstants.Walrus.WALL_DURATION_TICKS / 20),
                                val(OWAttacksConstants.Walrus.WALL_COOLDOWN_TICKS / 20))
                ),

                new AttackSlot(-1, -1, "",
                        title("ow.attacks.walrus.icebreaker.title"),
                        e -> desc("ow.attacks.walrus.icebreaker.desc"))

        ));

        PROFILES.put(net.tiew.operationWild.entity.animals.aquatic.MantaEntity.class, new EntityProfile(

                new AttackSlot(196, 40, "LMB",
                        title("ow.attacks.manta.combo.title"),
                        e -> desc("ow.attacks.manta.combo.desc",
                                val("0.65"), val(e.getDamageToClient() / 3))
                ),

                new AttackSlot(216, 40, "RMB",
                        title("ow.attacks.manta.spin.title"),
                        e -> desc("ow.attacks.manta.spin.desc",
                                val((int) (OWAttacksConstants.Manta.SPIN_DAMAGE * 100)),
                                val(OWAttacksConstants.Manta.SPIN_MAX_CHAIN),
                                val((int) OWAttacksConstants.Manta.SPIN_ENERGY),
                                val(OWAttacksConstants.Manta.SPIN_COOLDOWN_TICKS / 20))
                ),

                new AttackSlot(236, 40, "X",
                        title("ow.attacks.manta.vortex.title"),
                        e -> desc("ow.attacks.manta.vortex.desc",
                                val(OWAttacksConstants.Manta.VORTEX_KILLS_REQUIRED),
                                val(OWAttacksConstants.Manta.VORTEX_DURATION_TICKS / 20),
                                val((int) (OWAttacksConstants.Manta.VORTEX_DAMAGE_PER_SECOND * 100)),
                                val(OWAttacksConstants.Manta.VORTEX_COOLDOWN_TICKS / 20))
                ),

                new AttackSlot(-1, -1, "",
                        title("ow.attacks.manta.hydrodynamics.title"),
                        e -> desc("ow.attacks.manta.hydrodynamics.desc",
                                val((int) net.tiew.operationWild.entity.passives.OWSpeciesPassives.MANTA_RADIUS),
                                val((int) Math.round(net.tiew.operationWild.entity.passives.OWSpeciesPassives.MANTA_SPEED_BONUS * 100)),
                                val(Math.round(net.tiew.operationWild.entity.passives.OWSpeciesPassives.MANTA_ENERGY_SAVING * 100))))

        ));

        PROFILES.put(net.tiew.operationWild.entity.animals.aquatic.HammerheadSharkEntity.class, new EntityProfile(

                new AttackSlot(196, 60, "LMB",
                        title("ow.attacks.hammerhead_shark.combo.title"),
                        e -> desc("ow.attacks.hammerhead_shark.combo.desc",
                                val("0.7"), val(e.getDamageToClient() / 3))
                ),

                new AttackSlot(216, 60, "RMB",
                        title("ow.attacks.hammerhead_shark.contract.title"),
                        e -> desc("ow.attacks.hammerhead_shark.contract.desc",
                                val((int) (OWAttacksConstants.HammerheadShark.CONTRACT_DAMAGE * 100)),
                                val((int) (OWAttacksConstants.HammerheadShark.CONTRACT_RESISTANCE * 100)),
                                val((int) (OWAttacksConstants.HammerheadShark.CONTRACT_LIFESTEAL * 100)),
                                val(OWAttacksConstants.HammerheadShark.CONTRACT_TICKS / 20),
                                val((int) OWAttacksConstants.HammerheadShark.CONTRACT_ENERGY))
                ),

                new AttackSlot(236, 60, "X",
                        title("ow.attacks.hammerhead_shark.frenzy.title"),
                        e -> desc("ow.attacks.hammerhead_shark.frenzy.desc",
                                val(OWAttacksConstants.HammerheadShark.FRENZY_MAX_POINTS),
                                val((int) (100 * (OWAttacksConstants.HammerheadShark.FRENZY_DAMAGE_BASE + OWAttacksConstants.HammerheadShark.FRENZY_DAMAGE_PER_POINT * OWAttacksConstants.HammerheadShark.FRENZY_MAX_POINTS))),
                                val(OWAttacksConstants.HammerheadShark.FRENZY_BASE_TICKS / 20),
                                val((OWAttacksConstants.HammerheadShark.FRENZY_BASE_TICKS + OWAttacksConstants.HammerheadShark.FRENZY_TICKS_PER_POINT * OWAttacksConstants.HammerheadShark.FRENZY_MAX_POINTS) / 20),
                                val(OWAttacksConstants.HammerheadShark.FRENZY_COOLDOWN_TICKS / 20))
                ),

                new AttackSlot(-1, -1, "",
                        title("ow.attacks.hammerhead_shark.blood_pack.title"),
                        e -> desc("ow.attacks.hammerhead_shark.blood_pack.desc",
                                val((int) net.tiew.operationWild.entity.passives.OWSpeciesPassives.HAMMERHEAD_RADIUS),
                                val(Math.round(net.tiew.operationWild.entity.passives.OWSpeciesPassives.HAMMERHEAD_DAMAGE_BONUS * 100))))

        ));

        PROFILES.put(net.tiew.operationWild.entity.animals.flying.VultureEntity.class, new EntityProfile(

                new AttackSlot(196, 180, "LMB",
                        title("ow.attacks.vulture.combo.title"),
                        e -> desc("ow.attacks.vulture.combo.desc",
                                val(OWAttacksConstants.Vulture.COMBO_TIME_MAX / 20f), val(e.getDamageToClient() / 3))
                ),

                new AttackSlot(216, 180, "RMB",
                        title("ow.attacks.vulture.gust.title"),
                        e -> desc("ow.attacks.vulture.gust.desc",
                                val((int) OWAttacksConstants.Vulture.GUST_RANGE),
                                val((int) OWAttacksConstants.Vulture.GUST_ENERGY),
                                val(OWAttacksConstants.Vulture.GUST_COOLDOWN_TICKS / 20f))
                ),

                new AttackSlot(236, 180, "X",
                        title("ow.attacks.vulture.ultimate.title"),
                        e -> desc("ow.attacks.vulture.ultimate.desc")
                ),

                new AttackSlot(-1, -1, "",
                        title("ow.attacks.vulture.carrion_scent.title"),
                        e -> desc("ow.attacks.vulture.carrion_scent.desc",
                                val((int) net.tiew.operationWild.entity.passives.OWSpeciesPassives.VULTURE_SCENT_RADIUS)))

        ));

        PROFILES.put(net.tiew.operationWild.entity.animals.aquatic.OarfishEntity.class, new EntityProfile(

                new AttackSlot(80, 80, "LMB",
                        title("ow.attacks.oarfish.combo.title"),
                        e -> desc("ow.attacks.oarfish.combo.desc")
                ),

                new AttackSlot(100, 80, "RMB",
                        title("ow.attacks.oarfish.secondary.title"),
                        e -> desc("ow.attacks.oarfish.secondary.desc",
                                val((int) OWAttacksConstants.Oarfish.COIL_RANGE),
                                val((int) (OWAttacksConstants.Oarfish.COIL_DAMAGE_SHARE * 100f)),
                                val(OWAttacksConstants.Oarfish.COIL_HOLD_TICKS / 20))
                ),

                new AttackSlot(120, 80, "X",
                        title("ow.attacks.oarfish.ultimate.title"),
                        e -> desc("ow.attacks.oarfish.ultimate.desc",
                                val(net.tiew.operationWild.entity.animals.aquatic.OarfishEntity.ULTIMATE_KILLS_REQUIRED),
                                val(OWAttacksConstants.Oarfish.TSUNAMI_COOLDOWN_TICKS / 20))
                ),

                null

        ));

        PROFILES.put(net.tiew.operationWild.entity.animals.aquatic.JellyfishEntity.class, new EntityProfile(

                null,

                new AttackSlot(80, 140, "RMB",
                        title("ow.attacks.jellyfish.secondary.title"),
                        e -> desc("ow.attacks.jellyfish.secondary.desc",
                                val((float) net.tiew.operationWild.entity.animals.aquatic.JellyfishEntity.ARC_RANGE),
                                val(net.tiew.operationWild.entity.animals.aquatic.JellyfishEntity.ARC_DAMAGE_FACTOR * 100f),
                                val(net.tiew.operationWild.entity.animals.aquatic.JellyfishEntity.ARC_MAX_TICKS / 20f),
                                val(net.tiew.operationWild.entity.animals.aquatic.JellyfishEntity.ARC_COOLDOWN_TICKS / 20f))
                ),

                new AttackSlot(100, 140, "X",
                        title("ow.attacks.jellyfish.ultimate.title"),
                        e -> desc("ow.attacks.jellyfish.ultimate.desc",
                                val(net.tiew.operationWild.entity.animals.aquatic.JellyfishEntity.ULTIMATE_KILLS_REQUIRED),
                                val((float) net.tiew.operationWild.entity.animals.aquatic.JellyfishEntity.SHOCKWAVE_RADIUS),
                                val(net.tiew.operationWild.entity.animals.aquatic.JellyfishEntity.SHOCKWAVE_STUN_TICKS / 20f),
                                val(net.tiew.operationWild.entity.animals.aquatic.JellyfishEntity.SHOCKWAVE_SLOW_TICKS / 20f),
                                val(net.tiew.operationWild.entity.animals.aquatic.JellyfishEntity.SHOCKWAVE_JAM_TICKS / 20f))
                ),

                null

        ));

        PROFILES.put(net.tiew.operationWild.entity.animals.terrestrial.SlothEntity.class, new EntityProfile(

                null,

                new AttackSlot(80, 100, "RMB",
                        title("ow.attacks.sloth.moss_ball.title"),
                        e -> desc("ow.attacks.sloth.moss_ball.desc",
                                val(OWAttacksConstants.Sloth.MOSS_ENTANGLE_TICKS / 20),
                                val(OWAttacksConstants.Sloth.MOSS_RELOAD_TICKS / 20f))
                ),

                new AttackSlot(100, 100, "X",
                        title("ow.attacks.sloth.rewind.title"),
                        e -> desc("ow.attacks.sloth.rewind.desc",
                                val(OWAttacksConstants.Sloth.REWIND_HISTORY_TICKS / 20),
                                val(OWAttacksConstants.Sloth.REWIND_HITS_REQUIRED))
                ),

                null

        ));

        PROFILES.put(net.tiew.operationWild.entity.animals.flying.ToucanEntity.class, new EntityProfile(

                null,

                new AttackSlot(100, 160, "RMB",
                        title("ow.attacks.toucan.lift.title"),
                        e -> desc("ow.attacks.toucan.lift.desc",
                                val(OWAttacksConstants.Toucan.LIFT_BLOCKS_MIN),
                                val(OWAttacksConstants.Toucan.LIFT_BLOCKS_MAX),
                                val(OWAttacksConstants.Toucan.LIFT_COOLDOWN_TICKS / 20))
                ),

                new AttackSlot(120, 160, "X",
                        title("ow.attacks.toucan.serenade.title"),
                        e -> desc("ow.attacks.toucan.serenade.desc",
                                val((int) OWAttacksConstants.Toucan.SERENADE_RADIUS),
                                val(OWAttacksConstants.Toucan.TRANCE_TICKS / 20),
                                val(OWAttacksConstants.Toucan.SERENADE_COOLDOWN_TICKS / 20))
                ),

                new AttackSlot(-1, -1, "",
                        title("ow.attacks.toucan.glide.title"),
                        e -> desc("ow.attacks.toucan.glide.desc"))

        ));

        PROFILES.put(net.tiew.operationWild.entity.animals.terrestrial.CassowaryEntity.class, new EntityProfile(

                new AttackSlot(120, 60, "LMB",
                        title("ow.attacks.cassowary.combo.title"),
                        e -> desc("ow.attacks.cassowary.combo.desc",
                                val("0.7"), val(e.getDamageToClient() / 3))
                ),

                new AttackSlot(140, 60, "RMB",
                        title("ow.attacks.cassowary.secondary.title"),
                        e -> desc("ow.attacks.cassowary.secondary.desc")
                ),

                new AttackSlot(160, 60, "X",
                        title("ow.attacks.cassowary.ultimate.title"),
                        e -> desc("ow.attacks.cassowary.ultimate.desc")
                ),

                null

        ));

        PROFILES.put(net.tiew.operationWild.entity.animals.terrestrial.PrayingMantisEntity.class, new EntityProfile(

                new AttackSlot(100, 200, "LMB",
                        title("ow.attacks.praying_mantis.combo.title"),
                        e -> desc("ow.attacks.praying_mantis.combo.desc",
                                val("0.6"), val(e.getDamageToClient() / 3))
                ),

                new AttackSlot(120, 200, "RMB",
                        title("ow.attacks.praying_mantis.secondary.title"),
                        e -> desc("ow.attacks.praying_mantis.secondary.desc")
                ),

                new AttackSlot(140, 200, "X",
                        title("ow.attacks.praying_mantis.ultimate.title"),
                        e -> desc("ow.attacks.praying_mantis.ultimate.desc")
                ),

                null

        ));

        PROFILES.put(net.tiew.operationWild.entity.animals.aquatic.SpiderCrabEntity.class, new EntityProfile(

                new AttackSlot(0, 316, "LMB",
                        title("ow.attacks.spider_crab.combo.title"),
                        e -> desc("ow.attacks.spider_crab.combo.desc",
                                val("0.8"), val(e.getDamageToClient() / 3))
                ),

                new AttackSlot(20, 316, "RMB",
                        title("ow.attacks.spider_crab.secondary.title"),
                        e -> desc("ow.attacks.spider_crab.secondary.desc")
                ),

                new AttackSlot(40, 316, "X",
                        title("ow.attacks.spider_crab.ultimate.title"),
                        e -> desc("ow.attacks.spider_crab.ultimate.desc")
                ),

                null

        ));

        PROFILES.put(net.tiew.operationWild.entity.animals.terrestrial.CentipedeEntity.class, new EntityProfile(

                new AttackSlot(0, 336, "LMB",
                        title("ow.attacks.centipede.combo.title"),
                        e -> desc("ow.attacks.centipede.combo.desc",
                                val("0.7"), val(e.getDamageToClient() / 3))
                ),

                new AttackSlot(20, 336, "RMB",
                        title("ow.attacks.centipede.secondary.title"),
                        e -> desc("ow.attacks.centipede.secondary.desc")
                ),

                new AttackSlot(40, 336, "X",
                        title("ow.attacks.centipede.ultimate.title"),
                        e -> desc("ow.attacks.centipede.ultimate.desc")
                ),

                null

        ));

        PROFILES.put(net.tiew.operationWild.entity.animals.terrestrial.PorcupineEntity.class, new EntityProfile(

                null,

                new AttackSlot(0, 376, "RMB",
                        title("ow.attacks.porcupine.secondary.title"),
                        e -> desc("ow.attacks.porcupine.secondary.desc")
                ),

                new AttackSlot(20, 376, "X",
                        title("ow.attacks.porcupine.ultimate.title"),
                        e -> desc("ow.attacks.porcupine.ultimate.desc")
                ),

                null

        ));

        PROFILES.put(net.tiew.operationWild.entity.animals.flying.OwlEntity.class, new EntityProfile(

                null,

                new AttackSlot(0, 416, "RMB",
                        title("ow.attacks.owl.secondary.title"),
                        e -> desc("ow.attacks.owl.secondary.desc")
                ),

                new AttackSlot(20, 416, "X",
                        title("ow.attacks.owl.ultimate.title"),
                        e -> desc("ow.attacks.owl.ultimate.desc")
                ),

                null

        ));

        PROFILES.put(net.tiew.operationWild.entity.animals.terrestrial.EmperorScorpionEntity.class, new EntityProfile(

                new AttackSlot(0, 356, "LMB",
                        title("ow.attacks.emperor_scorpion.combo.title"),
                        e -> desc("ow.attacks.emperor_scorpion.combo.desc",
                                val("0.8"), val(e.getDamageToClient() / 3))
                ),

                new AttackSlot(20, 356, "RMB",
                        title("ow.attacks.emperor_scorpion.secondary.title"),
                        e -> desc("ow.attacks.emperor_scorpion.secondary.desc")
                ),

                new AttackSlot(40, 356, "X",
                        title("ow.attacks.emperor_scorpion.ultimate.title"),
                        e -> desc("ow.attacks.emperor_scorpion.ultimate.desc")
                ),

                null

        ));

        PROFILES.put(net.tiew.operationWild.entity.animals.terrestrial.MooseEntity.class, new EntityProfile(

                new AttackSlot(0, 396, "LMB",
                        title("ow.attacks.moose.combo.title"),
                        e -> desc("ow.attacks.moose.combo.desc",
                                val("0.9"), val(e.getDamageToClient() / 3))
                ),

                new AttackSlot(20, 396, "RMB",
                        title("ow.attacks.moose.secondary.title"),
                        e -> desc("ow.attacks.moose.secondary.desc")
                ),

                new AttackSlot(40, 396, "X",
                        title("ow.attacks.moose.ultimate.title"),
                        e -> desc("ow.attacks.moose.ultimate.desc")
                ),

                new AttackSlot(-1, -1, "",
                        title("ow.attacks.moose.mowing.title"),
                        e -> desc("ow.attacks.moose.mowing.desc")
                )

        ));

        PROFILES.put(net.tiew.operationWild.entity.animals.terrestrial.BuffaloEntity.class, new EntityProfile(

                new AttackSlot(0, 436, "LMB",
                        title("ow.attacks.buffalo.combo.title"),
                        e -> desc("ow.attacks.buffalo.combo.desc",
                                val("0.9"), val(e.getDamageToClient() / 3))
                ),

                new AttackSlot(20, 436, "RMB",
                        title("ow.attacks.buffalo.secondary.title"),
                        e -> desc("ow.attacks.buffalo.secondary.desc")
                ),

                new AttackSlot(40, 436, "X",
                        title("ow.attacks.buffalo.ultimate.title"),
                        e -> desc("ow.attacks.buffalo.ultimate.desc")
                ),

                null

        ));

        PROFILES.put(net.tiew.operationWild.entity.animals.aquatic.GoblinSharkEntity.class, new EntityProfile(

                new AttackSlot(0, 256, "LMB",
                        title("ow.attacks.goblin_shark.combo.title"),
                        e -> desc("ow.attacks.goblin_shark.combo.desc",
                                val("0.6"), val(e.getDamageToClient() / 3))
                ),

                new AttackSlot(20, 256, "RMB",
                        title("ow.attacks.goblin_shark.secondary.title"),
                        e -> desc("ow.attacks.goblin_shark.secondary.desc")
                ),

                new AttackSlot(40, 256, "X",
                        title("ow.attacks.goblin_shark.ultimate.title"),
                        e -> desc("ow.attacks.goblin_shark.ultimate.desc")
                ),

                null

        ));

        PROFILES.put(net.tiew.operationWild.entity.animals.aquatic.AnglerfishEntity.class, new EntityProfile(

                null,

                new AttackSlot(0, 276, "RMB",
                        title("ow.attacks.anglerfish.secondary.title"),
                        e -> desc("ow.attacks.anglerfish.secondary.desc")
                ),

                new AttackSlot(20, 276, "X",
                        title("ow.attacks.anglerfish.ultimate.title"),
                        e -> desc("ow.attacks.anglerfish.ultimate.desc")
                ),

                null

        ));

        PROFILES.put(net.tiew.operationWild.entity.animals.aquatic.BathynomeEntity.class, new EntityProfile(

                null,

                new AttackSlot(0, 296, "RMB",
                        title("ow.attacks.bathynome.secondary.title"),
                        e -> desc("ow.attacks.bathynome.secondary.desc")
                ),

                new AttackSlot(20, 296, "X",
                        title("ow.attacks.bathynome.ultimate.title"),
                        e -> desc("ow.attacks.bathynome.ultimate.desc")
                ),

                null

        ));

        PROFILES.put(net.tiew.operationWild.entity.animals.terrestrial.FennecEntity.class, new EntityProfile(

                null,

                new AttackSlot(80, 20, "RMB",
                        title("ow.attacks.fennec.secondary.title"),
                        e -> desc("ow.attacks.fennec.secondary.desc",
                                val(OWAttacksConstants.Fennec.POUNCE_COOLDOWN_TICKS / 20))
                ),

                new AttackSlot(100, 20, "X",
                        title("ow.attacks.fennec.ultimate.title"),
                        e -> desc("ow.attacks.fennec.ultimate.desc",
                                val((int) OWAttacksConstants.Fennec.HEARING_RADIUS),
                                val(OWAttacksConstants.Fennec.HEARING_TICKS / 20))
                ),

                null

        ));

        PROFILES.put(net.tiew.operationWild.entity.animals.terrestrial.MoleEntity.class, new EntityProfile(

                null,

                new AttackSlot(100, 120, "RMB",
                        title("ow.attacks.mole.secondary.title"),
                        e -> desc("ow.attacks.mole.secondary.desc",
                                val(OWAttacksConstants.Mole.TOSS_BLOCKS_MIN),
                                val(OWAttacksConstants.Mole.TOSS_BLOCKS_MAX))
                ),

                new AttackSlot(120, 120, "X",
                        title("ow.attacks.mole.ultimate.title"),
                        e -> desc("ow.attacks.mole.ultimate.desc",
                                val(net.tiew.operationWild.entity.animals.terrestrial.MoleEntity.ULTIMATE_KILLS_REQUIRED))
                ),

                null

        ));

        PROFILES.put(net.tiew.operationWild.entity.animals.terrestrial.OrangutanEntity.class, new EntityProfile(

                new AttackSlot(176, 160, "LMB",
                        title("ow.attacks.orangutan.combo.title"),
                        e -> desc("ow.attacks.orangutan.combo.desc",
                                val((OWAttacksConstants.Orangutan.COMBO_TIME_TO_HIT + 2) / 20f), val(e.getDamageToClient() / 3),
                                val((int) (OWAttacksConstants.Orangutan.KICK_DAMAGE_BONUS * 100)))
                ),

                new AttackSlot(196, 160, "RMB",
                        title("ow.attacks.orangutan.grab.title"),
                        e -> desc("ow.attacks.orangutan.grab.desc",
                                val((float) OWAttacksConstants.Orangutan.GRAB_REACH),
                                val(OWAttacksConstants.Orangutan.GRAB_MAX_HOLD_TICKS / 20))
                ),

                new AttackSlot(216, 160, "RMB",
                        title("ow.attacks.orangutan.leap.title"),
                        e -> desc("ow.attacks.orangutan.leap.desc",
                                val(OWAttacksConstants.Orangutan.LEAP_CHARGE_MAX_MS / 1000f),
                                val((int) OWAttacksConstants.Orangutan.HEEL_RADIUS_MAX))
                ),

                new AttackSlot(236, 160, "X",
                        title("ow.attacks.orangutan.ultimate.title"),
                        e -> desc("ow.attacks.orangutan.ultimate.desc")
                ),

                null

        ));

        PROFILES.put(net.tiew.operationWild.entity.animals.aquatic.WhaleEntity.class, new EntityProfile(

                new AttackSlot(196, 200, "LMB",
                        title("ow.attacks.whale.combo.title"),
                        e -> desc("ow.attacks.whale.combo.desc",
                                val("1.5"), val(e.getDamageToClient() / 3))
                ),

                new AttackSlot(216, 200, "RMB",
                        title("ow.attacks.whale.siphon.title"),
                        e -> desc("ow.attacks.whale.siphon.desc",
                                val(OWAttacksConstants.Whale.SIPHON_MAX_TICKS / 20),
                                val((int) OWAttacksConstants.Whale.SIPHON_RADIUS),
                                val(OWAttacksConstants.Whale.SIPHON_COOLDOWN_TICKS / 20))
                ),

                new AttackSlot(236, 200, "X",
                        title("ow.attacks.whale.ultimate.title"),
                        e -> desc("ow.attacks.whale.ultimate.desc", val(net.tiew.operationWild.entity.misc.WhaleVoyageChart.RANGE), val(OWAttacksConstants.Whale.VOYAGE_COOLDOWN_TICKS / 20))
                ),

                new AttackSlot(-1, -1, "",
                        title("ow.attacks.whale.deck.title"),
                        e -> desc("ow.attacks.whale.deck.desc"))

        ));

        PROFILES.put(ColossalSquidEntity.class, new EntityProfile(

                new AttackSlot(176, 0, "LMB",
                        title("ow.attacks.colossal_squid.combo.title"),
                        e -> desc("ow.attacks.colossal_squid.combo.desc",
                                val("0.6"), val(e.getDamageToClient() / 3),
                                val((int) OWAttacksConstants.ColossalSquid.COMBO_STRIKE_ENERGY))
                ),

                new AttackSlot(196, 0, "RMB",
                        title("ow.attacks.colossal_squid.abyssal_grab.title"),
                        e -> desc("ow.attacks.colossal_squid.abyssal_grab.desc",
                                val((int) OWAttacksConstants.ColossalSquid.GRAB_RANGE),
                                val((int) (OWAttacksConstants.ColossalSquid.GRAB_HEAL_TARGET_RATIO * 100)),
                                val(OWAttacksConstants.ColossalSquid.GRAB_ENTITY_RELEASE_TICKS / 20),
                                val(OWAttacksConstants.ColossalSquid.GRAB_COOLDOWN_TICKS / 20))
                ),

                new AttackSlot(216, 0, "RMB",
                        title("ow.attacks.colossal_squid.maelstrom.title"),
                        e -> desc("ow.attacks.colossal_squid.maelstrom.desc",
                                val(OWAttacksConstants.ColossalSquid.MAELSTROM_TICKS / 20),
                                val((int) OWAttacksConstants.ColossalSquid.MAELSTROM_RADIUS),
                                val((int) (e.getDamageToClient() * OWAttacksConstants.ColossalSquid.MAELSTROM_DAMAGE_RATIO)),
                                val(OWAttacksConstants.ColossalSquid.GRAB_COOLDOWN_TICKS / 20))
                ),

                new AttackSlot(236, 0, "X",
                        title("ow.attacks.colossal_squid.ink_frenzy.title"),
                        e -> desc("ow.attacks.colossal_squid.ink_frenzy.desc",
                                val((int) OWAttacksConstants.ColossalSquid.INK_RADIUS),
                                val(OWAttacksConstants.ColossalSquid.INK_BLIND_TICKS / 20),
                                val((int) (OWAttacksConstants.ColossalSquid.INK_SPEED_BONUS * 100)),
                                val(OWAttacksConstants.ColossalSquid.INK_SPEED_TICKS / 20),
                                val(OWAttacksConstants.ColossalSquid.INK_COOLDOWN_TICKS / 20))
                ),

                new AttackSlot(-1, -1, "",
                        title("ow.attacks.colossal_squid.abyssal_eye.title"),
                        e -> desc("ow.attacks.colossal_squid.abyssal_eye.desc"))

        ));

        PROFILES.put(LionEntity.class, new EntityProfile(

                new AttackSlot(0, 60, "LMB",
                        title("ow.attacks.lion.combo.title"),
                        e -> desc("ow.attacks.lion.combo.desc",
                                val("0.5"), val(e.getDamageToClient() / 3))
                ),

                new AttackSlot(20, 60, "RMB",
                        title("ow.attacks.lion.clan_call.title"),
                        e -> desc("ow.attacks.lion.clan_call.desc",
                                val(OWAttacksConstants.Lion.CLAN_CALL_MAX_LIONESSES),
                                val((int) OWAttacksConstants.Lion.CLAN_CALL_RADIUS),
                                val(OWAttacksConstants.Lion.CLAN_CALL_DURATION_TICKS / 20),
                                val(OWAttacksConstants.Lion.CLAN_CALL_COOLDOWN_TICKS / 20))
                ),

                new AttackSlot(60, 60, "X",
                        title("ow.attacks.lion.domination_roar.title"),
                        e -> desc("ow.attacks.lion.domination_roar.desc",
                                val((int) OWAttacksConstants.Lion.ROAR_RADIUS),
                                val(OWAttacksConstants.Lion.ROAR_BUFF_TICKS / 20),
                                val(OWAttacksConstants.Lion.ROAR_COOLDOWN_TICKS / 20))
                ),

                new AttackSlot(-1, -1, "",
                        title("ow.attacks.lion.royal_presence.title"),
                        e -> desc("ow.attacks.lion.royal_presence.desc",
                                val((int) net.tiew.operationWild.entity.passives.OWSpeciesPassives.LION_RADIUS),
                                val((int) OWAttacksConstants.Lion.PACK_HEALTH_PER_LIONESS),
                                val((int) (OWAttacksConstants.Lion.PACK_BONUS_PER_LIONESS * 100)),
                                val((int) OWAttacksConstants.Lion.PACK_NEARBY_RADIUS))
                )

        ));

        LIONESS_PROFILE = new EntityProfile(

                new AttackSlot(0, 60, "LMB",
                        title("ow.attacks.lion.combo.title"),
                        e -> desc("ow.attacks.lion.combo.desc",
                                val("0.5"), val(e.getDamageToClient() / 3))
                ),

                new AttackSlot(40, 60, "RMB",
                        title("ow.attacks.lion.hunting_leap.title"),
                        e -> desc("ow.attacks.lion.hunting_leap.desc",
                                val((int) OWAttacksConstants.Lion.LEAP_TARGET_RANGE),
                                val(OWAttacksConstants.Lion.GRIP_MAX_TICKS / 20),
                                val(OWAttacksConstants.Lion.LEAP_COOLDOWN_TICKS / 20))
                ),

                new AttackSlot(80, 60, "X",
                        title("ow.attacks.lion.distress_call.title"),
                        e -> desc("ow.attacks.lion.distress_call.desc",
                                val((int) (OWAttacksConstants.Lion.DISTRESS_HEALTH_RATIO * 100)),
                                val((int) OWAttacksConstants.Lion.DISTRESS_CALL_RADIUS),
                                val(OWAttacksConstants.Lion.GUARD_TICKS / 20),
                                val(OWAttacksConstants.Lion.DISTRESS_COOLDOWN_TICKS / 20))
                ),

                new AttackSlot(-1, -1, "",
                        title("ow.attacks.lion.royal_presence.title"),
                        e -> desc("ow.attacks.lion.royal_presence.desc",
                                val((int) net.tiew.operationWild.entity.passives.OWSpeciesPassives.LION_RADIUS),
                                val((int) OWAttacksConstants.Lion.PACK_HEALTH_PER_LIONESS),
                                val((int) (OWAttacksConstants.Lion.PACK_BONUS_PER_LIONESS * 100)),
                                val((int) OWAttacksConstants.Lion.PACK_NEARBY_RADIUS))
                )

        );

        PROFILES.put(ElephantEntity.class, new EntityProfile(

                new AttackSlot(0, 200, "LMB",
                        title("ow.attacks.elephant.combo.title"),
                        e -> desc("ow.attacks.elephant.combo.desc",
                                val("1.2"), val(e.getDamageToClient() / 3))
                ),

                new AttackSlot(20, 200, "RMB",
                        title("ow.attacks.elephant.shoulder_bash.title"),
                        e -> desc("ow.attacks.elephant.shoulder_bash.desc",
                                val((int) (e.getDamageToClient()
                                        * OWAttacksConstants.Elephant.SHOULDER_BASH_DAMAGE_RATIO)),
                                val(OWAttacksConstants.Elephant.SECONDARY_COOLDOWN_TICKS / 20))
                ),

                new AttackSlot(40, 200, "RMB",
                        title("ow.attacks.elephant.water_spray.title"),
                        e -> desc("ow.attacks.elephant.water_spray.desc",
                                val((int) OWAttacksConstants.Elephant.WATER_SPRAY_RANGE),
                                val(OWAttacksConstants.Elephant.WATER_SPRAY_LAVA_TICKS / 20),
                                val(OWAttacksConstants.Elephant.SECONDARY_COOLDOWN_TICKS / 20))
                ),

                new AttackSlot(60, 200, "X",
                        title("ow.attacks.elephant.earthquake.title"),
                        e -> desc("ow.attacks.elephant.earthquake.desc",
                                val((int) OWAttacksConstants.Elephant.EARTHQUAKE_RADIUS),
                                val((int) OWAttacksConstants.Elephant.EARTHQUAKE_PULSE_DAMAGE),
                                val(OWAttacksConstants.Elephant.EARTHQUAKE_COOLDOWN_TICKS / 20))
                ),

                new AttackSlot(-1, -1, "",
                        title("ow.attacks.elephant.lumberjack.title"),
                        e -> desc("ow.attacks.elephant.lumberjack.desc", val("50"))
                )

        ));

        PROFILES.put(OrcaEntity.class, new EntityProfile(

                new AttackSlot(0, 80, "LMB",
                        title("ow.attacks.orca.combo.title"),
                        e -> desc("ow.attacks.orca.combo.desc",
                                val("1.4"), val(e.getDamageToClient() / 3))
                ),

                new AttackSlot(20, 80, "RMB",
                        title("ow.attacks.orca.tail_slap.title"),
                        e -> desc("ow.attacks.orca.tail_slap.desc",
                                val(e.getDamageToClient() * OWAttacksConstants.Orca.TAIL_SLAP_DAMAGE_RATIO),
                                val((int) OWAttacksConstants.Orca.TAIL_SLAP_REAR_REACH),
                                val(OWAttacksConstants.Orca.TAIL_SLAP_COOLDOWN_TICKS / 20))
                ),

                new AttackSlot(40, 80, "X",
                        title("ow.attacks.orca.big_mouth.title"),
                        // Durées lues sur les constantes de l'entité, pas sur celle du HUD : cette
                        // dernière ne connaît que le plus long des deux transports.
                        e -> desc("ow.attacks.orca.big_mouth.desc",
                                val(OrcaEntity.MOUTH_HOLD_ALLY_TICKS / 20),
                                val(OrcaEntity.MOUTH_HOLD_ENEMY_TICKS / 20),
                                val(OWAttacksConstants.Orca.BIG_MOUTH_COOLDOWN_TICKS / 20))
                ),

                new AttackSlot(-1, -1, "",
                        title("ow.attacks.orca.echolocation.title"),
                        e -> desc("ow.attacks.orca.echolocation.desc",
                                val((int) net.tiew.operationWild.entity.passives.OWSpeciesPassives.ORCA_SONAR_RADIUS),
                                val(net.tiew.operationWild.entity.passives.OWSpeciesPassives.ORCA_SONAR_PERIOD_TICKS / 20)))

        ));


        PROFILES.put(KangarooEntity.class, new EntityProfile(

                new AttackSlot(0, 100, "LMB",
                        title("ow.attacks.kangaroo.combo.title"),
                        e -> desc("ow.attacks.kangaroo.combo.desc",
                                val("0.5"), val(e.getDamageToClient() / 3))
                ),

                new AttackSlot(20, 100, "RMB",
                        title("ow.attacks.kangaroo.whirlwind.title"),
                        e -> desc("ow.attacks.kangaroo.whirlwind.desc",
                                val(OWAttacksConstants.Kangaroo.WHIRLWIND_DAMAGE_PEAK_TICKS / 20),
                                val(OWAttacksConstants.Kangaroo.WHIRLWIND_DAMAGE_MAX),
                                val((int) OWAttacksConstants.Kangaroo.WHIRLWIND_RADIUS),
                                val(OWAttacksConstants.Kangaroo.WHIRLWIND_MAX_DURATION_TICKS / 20),
                                val(OWAttacksConstants.Kangaroo.WHIRLWIND_COOLDOWN_TICKS / 20),
                                val(OWAttacksConstants.Kangaroo.WHIRLWIND_COOLDOWN_THRESHOLD_TICKS / 20))
                ),

                new AttackSlot(40, 100, "X",
                        title("ow.attacks.kangaroo.telluric_stomp.title"),
                        e -> desc("ow.attacks.kangaroo.telluric_stomp.desc",
                                val((int) OWAttacksConstants.Kangaroo.TELLURIC_STOMP_RADIUS),
                                val((int) (OWAttacksConstants.Kangaroo.TELLURIC_STOMP_DAMAGE_CENTER_MULT * 100)),
                                val((int) (OWAttacksConstants.Kangaroo.TELLURIC_STOMP_DAMAGE_EDGE_MULT * 100)),
                                val(OWAttacksConstants.Kangaroo.TELLURIC_STOMP_SLOWNESS_TICKS / 20),
                                val(OWAttacksConstants.Kangaroo.TELLURIC_STOMP_COOLDOWN_TICKS / 20))
                ),

                new AttackSlot(-1, -1, "",
                        title("ow.attacks.kangaroo.spring_step.title"),
                        e -> desc("ow.attacks.kangaroo.spring_step.desc")
                )

        ));


        // Panda roux : pas de carte de combo — la colonne reste vide et la fiche n'en montre que
        // deux.
        PROFILES.put(RedPandaEntity.class, new EntityProfile(

                null,

                new AttackSlot(216, 80, "RMB",
                        title("ow.attacks.red_panda.heal_snack.title"),
                        e -> desc("ow.attacks.red_panda.heal_snack.desc",
                                val((int) (OWAttacksConstants.RedPanda.HEAL_SNACK_INSTANT_RATIO * 100)),
                                val((int) (OWAttacksConstants.RedPanda.HEAL_SNACK_OVER_TIME_RATIO * 100)),
                                val(OWAttacksConstants.RedPanda.HEAL_SNACK_OVER_TIME_TICKS / 20),
                                val((int) OWAttacksConstants.RedPanda.HEAL_SNACK_RANGE),
                                val(OWAttacksConstants.RedPanda.HEAL_SNACK_COOLDOWN_TICKS / 20))
                ),

                new AttackSlot(236, 80, "X",
                        title("ow.attacks.red_panda.feast.title"),
                        e -> desc("ow.attacks.red_panda.feast.desc",
                                val((int) OWAttacksConstants.RedPanda.FEAST_RADIUS),
                                val(OWAttacksConstants.RedPanda.FEAST_HEAL_PER_PULSE),
                                val(OWAttacksConstants.RedPanda.FEAST_DURATION_TICKS / 20),
                                val(OWAttacksConstants.RedPanda.FEAST_OVERCHARGE_MAX),
                                val((OWAttacksConstants.RedPanda.FEAST_DURATION_TICKS
                                        + OWAttacksConstants.RedPanda.FEAST_OVERCHARGE_MAX
                                        * OWAttacksConstants.RedPanda.FEAST_OVERCHARGE_TICKS_EACH) / 20),
                                val(OWAttacksConstants.RedPanda.FEAST_COOLDOWN_TICKS / 20))
                ),

                new AttackSlot(-1, -1, "",
                        title("ow.attacks.red_panda.vital_sense.title"),
                        e -> desc("ow.attacks.red_panda.vital_sense.desc",
                                val((int) OWAttacksConstants.RedPanda.VITAL_SENSE_RADIUS))
                )

        ));

        PROFILES.put(net.tiew.operationWild.entity.animals.terrestrial.TarantulaEntity.class, new EntityProfile(

                null,

                new AttackSlot(100, 0, "LMB/RMB",
                        title("ow.attacks.tarantula.web_grapple.title"),
                        e -> desc("ow.attacks.tarantula.web_grapple.desc",
                                val((int) OWAttacksConstants.Tarantula.WEB_RANGE),
                                val(OWAttacksConstants.Tarantula.ANCHOR_MAX_TICKS / 20),
                                val(OWAttacksConstants.Tarantula.WEB_COOLDOWN_TICKS / 20f))
                ),

                new AttackSlot(120, 0, "X",
                        title("ow.attacks.tarantula.hair_storm.title"),
                        e -> desc("ow.attacks.tarantula.hair_storm.desc",
                                val((int) OWAttacksConstants.Tarantula.HAIR_SPREAD),
                                val(OWAttacksConstants.Tarantula.HAIR_COOLDOWN_TICKS / 20))
                ),

                new AttackSlot(-1, -1, "",
                        title("ow.attacks.tarantula.climbing_instinct.title"),
                        e -> desc("ow.attacks.tarantula.climbing_instinct.desc"))

        ));

        PROFILES.put(net.tiew.operationWild.entity.animals.terrestrial.ChameleonEntity.class, new EntityProfile(

                null,

                new AttackSlot(216, 120, "RMB",
                        title("ow.attacks.chameleon.tongue_vine.title"),
                        e -> desc("ow.attacks.chameleon.tongue_vine.desc",
                                val((int) OWAttacksConstants.Chameleon.TONGUE_RANGE),
                                val(OWAttacksConstants.Chameleon.VINE_MAX_TICKS / 20),
                                val(OWAttacksConstants.Chameleon.TONGUE_COOLDOWN_TICKS / 20f))
                ),

                new AttackSlot(236, 120, "X",
                        title("ow.attacks.chameleon.mimicry.title"),
                        e -> desc("ow.attacks.chameleon.mimicry.desc",
                                val(OWAttacksConstants.Chameleon.MIMICRY_DURATION_TICKS / 20),
                                val(OWAttacksConstants.Chameleon.MIMICRY_COOLDOWN_TICKS / 20))
                ),

                new AttackSlot(-1, -1, "",
                        title("ow.attacks.chameleon.blurred_silhouette.title"),
                        e -> desc("ow.attacks.chameleon.blurred_silhouette.desc",
                                val(Math.round((1f - net.tiew.operationWild.entity.passives.OWSpeciesPassives.CHAMELEON_VISIBILITY) * 100)),
                                val((int) OWAttacksConstants.Chameleon.WATCH_RADIUS))
                )

        ));

    }

    private static final EntityProfile PERCHED_VULTURE_PROFILE = new EntityProfile(

            null,

            new AttackSlot(216, 180, "RMB",
                    title("ow.attacks.vulture.soar.title"),
                    e -> desc("ow.attacks.vulture.soar.desc", val((int) (e instanceof net.tiew.operationWild.entity.animals.flying.VultureEntity vulture ? vulture.linkReach() : OWAttacksConstants.Vulture.LINK_RANGE)))
            ),

            null,

            new AttackSlot(-1, -1, "",
                    title("ow.attacks.vulture.carrion_scent.title"),
                    e -> desc("ow.attacks.vulture.carrion_scent.desc",
                            val((int) net.tiew.operationWild.entity.passives.OWSpeciesPassives.VULTURE_SCENT_RADIUS)))

    );

    // =========================================================================
    //  HELPERS DE FORMATAGE
    // =========================================================================

    /** Valeur numérique ou mot-clé mis en avant : blanc gras. */
    public static Component val(String s) {
        return Component.literal(s).withStyle(Style.EMPTY.withBold(true).withColor(0xFFFFFF));
    }

    /** Valeur float (arrondie à 1 décimale) en blanc gras. */
    public static Component val(float value) {
        String s = (value == (int) value) ? String.valueOf((int) value)
                                          : String.format("%.1f", value);
        return val(s);
    }

    /** Description traduite avec valeurs dynamiques injectées dans les %s. Le texte statique est en gris. */
    public static Component desc(String key, Object... args) {
        return Component.translatable(key, args).withStyle(Style.EMPTY.withColor(0x999999));
    }

    /** Concatène plusieurs Components en un seul. */
    public static Component line(Component... parts) {
        MutableComponent r = Component.empty();
        for (Component c : parts) r = r.append(c);
        return r;
    }

    /** Titre de slot : blanc souligné, clé de traduction. */
    public static Component title(String key) {
        return Component.translatable(key).withStyle(Style.EMPTY.withUnderlined(true).withColor(0xFFFFFF));
    }

    // =========================================================================
    //  RENDU PRINCIPAL
    // =========================================================================

    public static void render(GuiGraphics g, int screenWidth, int screenHeight) {
        Player player = Minecraft.getInstance().player;
        if (player == null) return;
        OWEntity entity = net.tiew.operationWild.entity.animals.terrestrial.RedPandaEntity.resolveControlledEntity(player);
        if (entity == null) return;

        EntityProfile profile = entity instanceof LionEntity lion && !lion.isMale() ? LIONESS_PROFILE : PROFILES.get(entity.getClass());
        if (entity instanceof net.tiew.operationWild.entity.animals.flying.VultureEntity vulture && !vulture.isPiloted()) profile = PERCHED_VULTURE_PROFILE;
        if (profile == null) return;

        float scale = animScale();
        if (scale <= 0f) return;

        int   bgX    = (screenWidth  - BG_W) / 2;
        int   bgY    = (screenHeight - BG_H) / 2;
        float pivotX = bgX + BG_W / 2f;
        float pivotY = bgY + BG_H / 2f;

        g.pose().pushPose();
        g.pose().translate(pivotX, pivotY, 0f);
        g.pose().scale(scale, scale, 1f);
        g.pose().translate(-pivotX, -pivotY, 0f);

        g.blit(BG, bgX, bgY, 0, 0, BG_W, BG_H);

        Font font      = Minecraft.getInstance().font;
        int  PASSIVE_H = 34;
        int  colW      = BG_W / 3;
        int  innerW    = colW - 14;
        int  maxDescY  = bgY + BG_H - PASSIVE_H - 8;

        AttackSlot[] slots = profile.columnSlots(entity);

        // Le groupe de colonnes est centre au lieu d'etre cale a gauche. Une espece sans combo n'en
        // remplit que deux, et les laisser a leur rang laissait un tiers de vide sur la droite.
        // La largeur de colonne, elle, ne bouge pas : elle regle la coupure des descriptions.
        int  usedCols = Math.min(3, slots.length);
        int  colsX    = bgX + (BG_W - usedCols * colW) / 2;

        // ── colonnes d'attaque ────────────────────────────────────────────────
        for (int i = 0; i < usedCols; i++) {
            AttackSlot slot  = slots[i];
            int colCX = colsX + i * colW + colW / 2;
            int curY  = bgY + 6;

            if (slot.hasCard()) {
                OWAttackCards.drawLit(g, colCX - CARD_SIZE / 2, curY, slot.cardTexX(), slot.cardTexY());
            }
            curY += CARD_SIZE + 2;

            if (!slot.keyLabel().isEmpty()) {
                drawText(g, font,
                        Component.literal("[" + slot.keyLabel() + "]")
                                .withStyle(Style.EMPTY.withColor(0x666666)),
                        colCX, curY, 0.6f);
            }
            curY += 7;

            // Carte secondaire interchangeable : c'est ici qu'on explique la commande, sous la
            // touche d'usage. Le HUD, lui, ne porte qu'un pictogramme — vingt pixels de carte ne
            // suffisent pas à écrire lisiblement un nom de touche.
            if (profile.charged2() != null && i == 1) {
                drawSwitchLine(g, font, colCX, curY);
                curY += 7;
            }

            drawText(g, font, slot.title(), colCX, curY, 0.7f);
            curY += (int)(font.lineHeight * 0.7f) + 3;

            Component description = slot.desc().apply(entity);
            int available = maxDescY + 4 - curY;
            float ds = DESC_SCALE_MAX;
            List<FormattedCharSequence> lines = font.split(description, (int) (innerW / ds));
            while (ds > DESC_SCALE_MIN && lines.size() * descLineHeight(font, ds) > available) {
                ds = Math.max(DESC_SCALE_MIN, ds - DESC_SCALE_STEP);
                lines = font.split(description, (int) (innerW / ds));
            }
            float lineH = descLineHeight(font, ds);
            float lineY = curY;
            for (FormattedCharSequence line : lines) {
                if (lineY + lineH > maxDescY + 4 + 0.5f) break;
                drawLine(g, font, line, colCX, lineY, ds);
                lineY += lineH;
            }
        }

        // ── Séparateur ────────────────────────────────────────────────────────
        int divY = bgY + BG_H - PASSIVE_H - 4;
        g.fill(bgX + 6, divY, bgX + BG_W - 6, divY + 1, 0x33FFFFFF);

        // ── Bandeau passif ────────────────────────────────────────────────────
        if (profile.passive() != null) {
            AttackSlot passive = profile.passive();
            int bannerCX = bgX + BG_W / 2;
            int bannerY  = divY + 5;

            Component header = Component.empty()
                    .append(Component.literal("✦ ").withStyle(Style.EMPTY.withColor(0xFFD080).withBold(true)))
                    .append(Component.translatable("ow.attacks.passive_label")
                            .withStyle(Style.EMPTY.withColor(0x555555)))
                    .append(passive.title());
            drawText(g, font, header, bannerCX, bannerY, 0.65f);

            int descY  = bannerY + (int)(font.lineHeight * 0.65f) + 3;
            Component passiveDesc = passive.desc().apply(entity);
            int passiveRoom = bgY + BG_H - 3 - descY;
            float ds2 = PASSIVE_SCALE_MAX;
            List<FormattedCharSequence> descLines = font.split(passiveDesc, (int) ((BG_W - 24) / ds2));
            while (ds2 > DESC_SCALE_MIN && descLines.size() * descLineHeight(font, ds2) > passiveRoom) {
                ds2 = Math.max(DESC_SCALE_MIN, ds2 - DESC_SCALE_STEP);
                descLines = font.split(passiveDesc, (int) ((BG_W - 24) / ds2));
            }
            float lineH2 = descLineHeight(font, ds2);
            int shown = Math.min(descLines.size(), Math.max(1, (int) (passiveRoom / lineH2)));
            for (int li = 0; li < shown; li++) {
                drawLine(g, font, descLines.get(li), bannerCX, descY + li * lineH2, ds2);
            }
        }

        g.pose().popPose();
    }

    // ── Utilitaires de rendu ──────────────────────────────────────────────────

    /**
     * Souris du didacticiel de Minecraft, celle des info-bulles « bougez la souris ».
     *
     * <p>Sprite vanilla plutôt que celui du mod : le HUD, lui, garde le pictogramme maison au coin
     * de la carte. Ici on est dans une fiche d'aide, où le dessin que le joueur associe déjà à sa
     * souris se lit mieux qu'un symbole propre au mod.</p>
     */
    private static final ResourceLocation WHEEL_SPRITE = ResourceLocation.withDefaultNamespace("toast/mouse");
    private static final int WHEEL_DRAW_W = 8, WHEEL_DRAW_H = 8;

    /**
     * Ligne de rappel de la commande, avec le <b>dessin</b> de la molette au milieu de la phrase.
     *
     * <p>Le libellé est donc coupé en deux morceaux traduits séparément, l'image se glissant entre
     * les deux. Écrire « molette » en toutes lettres obligeait le lecteur à faire le lien lui-même,
     * là où le pictogramme est celui qu'il a déjà sous les yeux sur la carte.</p>
     */
    private static void drawSwitchLine(GuiGraphics g, Font font, int cx, int y) {
        final float scale = 0.55f;
        final int gap = 2;

        Component before = Component.translatable("ow.attacks.switch_secondary.before",
                OWKeysBinding.OW_SWITCH_ATTACK.getTranslatedKeyMessage());
        Component after = Component.translatable("ow.attacks.switch_secondary.after");

        float beforeW = font.width(before) * scale;
        float afterW = font.width(after) * scale;
        float total = beforeW + gap + WHEEL_DRAW_W + gap + afterW;
        float x = cx - total / 2f;

        drawScaled(g, font, before, x, y, scale);

        // Remontée de deux pixels : le dessin est plus haut que la ligne de texte, il faut le
        // recentrer sur elle plutôt que de l'aligner par le haut.
        g.blitSprite(WHEEL_SPRITE, (int) (x + beforeW + gap), (int) y - 2,
                WHEEL_DRAW_W, WHEEL_DRAW_H);

        drawScaled(g, font, after, x + beforeW + gap + WHEEL_DRAW_W + gap, y, scale);
    }

    /** Texte calé à gauche, contrairement à {@link #drawText} qui centre sur son abscisse. */
    private static void drawScaled(GuiGraphics g, Font font, Component text, float x, float y, float scale) {
        g.pose().pushPose();
        g.pose().translate(x, y, 0f);
        g.pose().scale(scale, scale, 1f);
        g.drawString(font, text.copy().withStyle(Style.EMPTY.withColor(0x7FC8FF)), 0, 0, 0x7FC8FF, false);
        g.pose().popPose();
    }

    private static void drawText(GuiGraphics g, Font font, Component text, int cx, int y, float scale) {
        g.pose().pushPose();
        g.pose().translate(cx, y, 0f);
        g.pose().scale(scale, scale, 1f);
        g.drawCenteredString(font, text, 0, 0, 0xFFFFFF);
        g.pose().popPose();
    }

    private static final float DESC_SCALE_MAX = 0.52f;
    private static final float PASSIVE_SCALE_MAX = 0.50f;
    private static final float DESC_SCALE_MIN = 0.36f;
    private static final float DESC_SCALE_STEP = 0.02f;

    private static float descLineHeight(Font font, float scale) {
        return font.lineHeight * scale + 0.75f;
    }

    private static void drawLine(GuiGraphics g, Font font, FormattedCharSequence seq, int cx, float y, float scale) {
        g.pose().pushPose();
        g.pose().translate(cx, y, 0f);
        g.pose().scale(scale, scale, 1f);
        int tw = font.width(seq);
        g.drawString(font, seq, -tw / 2, 0, 0xFFFFFF, false);
        g.pose().popPose();
    }
}
