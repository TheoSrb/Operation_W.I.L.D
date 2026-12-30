package net.tiew.operationWild.entity.attacks;

public class OWAttacksConstants {

    public static class Tiger {
        /**
         * Recharge commune aux deux cartes secondaires : le Bond Bestial et le Rugissement Primal.
         *
         * <p>Une valeur unique, et surtout un seul compteur pour les deux. Chacune avait la sienne —
         * vingt secondes pour le bond, soixante pour le cri — et il suffisait d'un cran de molette
         * entre les deux pour n'en subir aucune : on bondissait, on retournait la carte, on
         * rugissait, et le tigre repartait comme si de rien n'était.</p>
         */
        public static final int SECONDARY_COOLDOWN_TICKS = 800;
        public static final float JUMP_POWER = 1.75f;
        public static final float JUMP_ENERGY = 100f;
        public static final int BOND_COOLDOWN_TICKS = 320;
        public static final int PRIMAL_ROAR_COOLDOWN_TICKS = 800;
        public static final long BOND_MIN_CHARGE_MS = 1000L;
        public static final long BOND_MAX_CHARGE_MS = 2000L;
        public static final float BOND_MIN_RANGE = 8f;
        public static final float BOND_MAX_RANGE = 22f;
        public static final double BOND_LOCK_CONE_COS = Math.cos(Math.toRadians(10.0));
        public static final int BOND_BLEED_TICKS = 100;
        public static final int BOND_BLEED_AMPLIFIER = 3;
        public static final float BOND_IMPACT_DAMAGE_FACTOR = 0.5f;
        public static final double BOND_IMPACT_PUSH = 0.9;
        public static final byte BOND_IMPACT_EVENT = 71;
        public static final float GRAB_DRAG_SPEED_FACTOR = 0.30f;
        public static final float GRAB_CARRY_FORWARD_FACTOR = 1.2f;
        public static final int RIDDEN_GRAB_MAX_TICKS = 200;
        public static final float GRAB_DRAG_TURN_DEGREES = 9f;
        public static final double GRAB_THROW_HORIZONTAL = 0.9;
        public static final double GRAB_THROW_VERTICAL = 0.5;
        public static final int GRAB_THROW_COOLDOWN_TICKS = 40;
        public static final float AI_GRAB_BITE_FACTOR = 0.2f;
        public static final int AI_GRAB_BITE_INTERVAL = 10;
        public static final int AI_GRAB_MAX_TICKS = 60;
        public static final float RIDING_JUMP_MOMENTUM_KEEP = 0.9f;
        public static final float EXECUTION_DAMAGE_RATIO = 0.30f;
        public static final int SCENT_STILL_TICKS = 40;
        public static final int SCENT_DURATION_TICKS = 300;
        public static final float SCENT_RADIUS = 48f;
        public static final float SCENT_THRESHOLD = 0.50f;

        public static final int SHADOW_STRIKE_KILLS_REQUIRED = 5;
        public static final int SHADOW_STRIKE_DURATION_TICKS = 200;
        public static final long SHADOW_STRIKE_DURATION_MS = SHADOW_STRIKE_DURATION_TICKS * 50L;
        public static final int SHADOW_STRIKE_COOLDOWN_TICKS = 1200;
        public static final double SHADOW_STRIKE_DAMAGE_BONUS = 0.25;
        public static final float SHADOW_STRIKE_SPEED_FACTOR = 1.15f;
        public static final float SHADOW_STRIKE_ENERGY = 100f;
        public static final float PREDATOR_THRESHOLD = 0.30f;
        public static final float PREDATOR_RADIUS = 32f;

        public static final long PRIMAL_ROAR_CHARGE_MS = 2000L;
        public static final int PRIMAL_ROAR_CHARGE_TICKS = (int) (PRIMAL_ROAR_CHARGE_MS / 50L);
        public static final float PRIMAL_ROAR_ENERGY = 70f;
        public static final double PRIMAL_ROAR_RADIUS = 15.0;
        public static final int PRIMAL_ROAR_FEAR_TICKS = 100;
        public static final int PRIMAL_ROAR_SLOW_TICKS = 200;

        /**
         * Images sautées de l'animation de rugissement au moment du déclenchement.
         *
         * <p>La charge laisse le tigre ramassé, dans la pose que ROAR atteint au bout de 0,4 s. Faire
         * repartir le rugissement de zéro le remettrait debout le temps d'un battement avant de le
         * recroqueviller à nouveau ; on entre donc dans l'animation là où la charge s'est arrêtée.</p>
         */
        public static final int PRIMAL_ROAR_ANIM_SKIP_TICKS = 8;
    }

    public static class Elephant {
        /**
         * Recharge commune aux deux cartes secondaires : le Coup d'Épaule et le Jet de Trompe.
         *
         * <p>Elle n'est armée que par le Coup d'Épaule — le jet, lui, se paie sur la réserve de la
         * trompe et non sur le temps. Mais elle les bloque tous les deux : sans cela, retourner la
         * carte après une charge rendait à l'éléphant l'usage immédiat de sa trompe, et le retour à
         * la charge n'attendait plus que la fin d'un compteur qu'on avait cessé de subir.</p>
         */
        public static final int SECONDARY_COOLDOWN_TICKS = 300;

        // ── Coup d'Épaule (attaque secondaire instantanée) ──────────────────────
        public static final float SHOULDER_BASH_ENERGY = 60f;

        /**
         * Le geste se joue en trois temps, et c'est ce découpage qui le rend lisible : la bête se
         * ramasse du côté opposé, se jette sur l'épaule, puis se rattrape.
         *
         * <p>L'amorce sert aussi de tampon réseau. La ruée n'est plus une impulsion unique posée par
         * le client du cavalier mais une vitesse <b>entretenue</b> des deux côtés pendant toute sa
         * durée ; il faut donc que l'état soit arrivé avant qu'elle ne commence, et un quart de
         * seconde d'anticipation y suffit largement.</p>
         */
        public static final int SHOULDER_BASH_WINDUP_TICKS = 4;
        public static final int SHOULDER_BASH_DASH_TICKS = 8;
        public static final int SHOULDER_BASH_RECOVER_TICKS = 7;
        public static final int SHOULDER_BASH_DURATION_TICKS =
                SHOULDER_BASH_WINDUP_TICKS + SHOULDER_BASH_DASH_TICKS + SHOULDER_BASH_RECOVER_TICKS;

        public static final double SHOULDER_BASH_DASH_SPEED = 0.22;
        /** Petit sursaut vertical au départ : sans lui la masse colle au sol et l'écart ne se voit pas. */
        public static final double SHOULDER_BASH_LIFT = 0.26;
        /** Demi-largeur de la boîte de frappe, prise du côté vers lequel l'éléphant se déporte. */
        public static final double SHOULDER_BASH_RADIUS = 5.0;
        /**
         * Part des dégâts de l'éléphant infligée par le coup d'épaule.
         *
         * <p>Proportionnel et non plus forfaitaire : un chiffre fixe ignorait le niveau et les
         * statistiques de la bête, si bien qu'une jeune recrue frappait aussi fort qu'une monture
         * de fin de partie. La moitié des dégâts, c'est plus d'une frappe de combo — qui n'en vaut
         * qu'un tiers — sans approcher la démesure d'un ultime.</p>
         */
        public static final float SHOULDER_BASH_DAMAGE_RATIO = 0.5f;
        public static final float SHOULDER_BASH_KNOCKBACK = 2.0f;
        public static final double SHOULDER_BASH_KNOCKBACK_LIFT = 0.38;
        /**
         * Bornes du dosage par gabarit, plus resserrées que celles du jet d'eau.
         *
         * <p>Un coup d'épaule reste un choc physique : il doit ébranler même une grosse bête, là où
         * de l'eau se contente de la mouiller. L'écart entre une poule et un pachyderme y est donc
         * de un à six, contre un à quinze pour le jet.</p>
         */
        public static final double SHOULDER_BASH_PUSH_MIN_FACTOR = 0.25;
        public static final double SHOULDER_BASH_PUSH_MAX_FACTOR = 1.5;

        // ── Jet de Trompe (attaque secondaire alternative, maintenue) ───────────
        public static final float WATER_SPRAY_ENERGY = 0f;
        /** Contenance de la trompe, en unités de réserve. */
        public static final int WATER_SPRAY_CAPACITY = 300;
        /** Aspiration par tick au contact de l'eau : sept secondes et demie pour faire le plein. */
        public static final int WATER_SPRAY_FILL_PER_TICK = 2;
        /** Distance à laquelle la trompe atteint l'eau : il faut vraiment être au bord. */
        public static final double WATER_SPRAY_FILL_REACH = 2.5;
        /**
         * Consommation du jet : une unité tous les deux ticks, soit trente secondes de douche à
         * pleine trompe. De quoi figer une douzaine de blocs de lave par plein.
         */
        public static final int WATER_SPRAY_COST_INTERVAL = 2;
        /**
         * Fuite naturelle. Elle aussi mise à l'échelle : une trompe pleine se vide en cinq minutes,
         * comme avant l'agrandissement de la réserve.
         */
        public static final int WATER_SPRAY_LEAK_INTERVAL = 20;
        /**
         * Longueur maximale de la trajectoire, mesurée le long de la direction de tir.
         *
         * <p>C'est un plafond, pas une portée : l'arc s'arrête au premier bloc plein rencontré. Tiré
         * à plat, le jet touche le sol bien avant ; tiré vers le haut, il déroule toute sa parabole
         * et porte loin. C'est le geste de visée qui décide de l'allonge, comme avec une lance.</p>
         */
        public static final double WATER_SPRAY_RANGE = 30.0;
        /**
         * Demi-largeur du faisceau à pleine portée. Resserrée : le jet est une lance, pas une
         * douche. Il se resserre encore en approchant de la trompe, et l'émission de particules
         * reprend exactement ce profil pour que ce qu'on voit arrosé soit bien ce qui est touché.
         */
        public static final double WATER_SPRAY_RADIUS = 3.2;
        /**
         * Rayon d'extinction autour de l'arc, en blocs.
         *
         * <p>Plus généreux que le faisceau près de la trompe : viser un brasier au bloc près relève
         * de l'exercice de tir, alors qu'arroser un incendie devrait rester facile. Il reste
         * toutefois en deçà du panache sur la fin de course, pour qu'un feu s'éteigne parce qu'on
         * l'a arrosé et non parce qu'on est passé à côté.</p>
         */
        public static final double WATER_SPRAY_DOUSE_RADIUS = 1.9;
        /**
         * Affaissement du jet : la moitié de la gravité, la vitesse initiale valant un bloc par tick.
         *
         * <p>Le jet est un <b>projectile</b>. Il part droit dans l'axe de la trompe — donc vers le
         * haut si l'on vise haut — monte, culmine, puis retombe. Une valeur trop forte donnait un
         * filet qui piquait du nez dès la sortie, sans jamais s'élever : la parabole existait mais
         * son sommet était collé à la trompe.</p>
         *
         * <p>À 40° de visée, le sommet est atteint vers douze blocs et culmine à près de quatre
         * blocs au-dessus de la trompe, avant de redescendre. C'est cette courbe-là qui porte le
         * panache comme la zone touchée.</p>
         */
        public static final double WATER_SPRAY_DROOP = 0.0275;
        /**
         * Relevé de la trompe au-dessus de la ligne de visée, en degrés.
         *
         * <p>Une trompe qui pointe pile là où l'on regarde pend trop bas : elle donne l'impression
         * d'une bête qui traîne son nez par terre. Elle se tient donc un peu au-dessus.</p>
         *
         * <p>Le relevé s'applique <b>aussi</b> à la direction du jet, et c'est indispensable : les
         * gouttes partent selon l'axe réel de la trompe, si bien qu'un relevé purement décoratif
         * ferait diverger le panache de la zone réellement arrosée. Effet de bord bienvenu — même
         * en visant à plat, le jet est lobé et décrit un arc au lieu de tomber devant les pattes.</p>
         */
        public static final float WATER_SPRAY_LIFT_DEGREES = 11f;
        /** Vitesse de sortie des gouttes, en blocs par tick : vingt blocs franchis en une seconde. */
        public static final double WATER_SPRAY_LAUNCH_SPEED = 1.5;
        /**
         * Gravité de la goutte, au format attendu par {@code Particle} (qui retranche
         * {@code 0.04 × gravity} à la vitesse verticale à chaque tick).
         *
         * <p>Déduite de l'affaissement et de la vitesse de sortie plutôt que réglée à la main : la
         * parabole parcourue par les gouttes est ainsi <b>exactement</b> celle sur laquelle le
         * serveur calcule les dégâts, et un ajustement de l'une suit forcément l'autre.</p>
         */
        public static final float WATER_SPRAY_PARTICLE_GRAVITY =
                (float) (2.0 * WATER_SPRAY_DROOP * WATER_SPRAY_LAUNCH_SPEED * WATER_SPRAY_LAUNCH_SPEED / 0.04);
        /** Poussée par tick sur ce que le jet balaie : on bouscule, on ne projette pas. */
        public static final double WATER_SPRAY_PUSH = 0.42;
        /**
         * Encombrement de référence pour la poussée du jet : celui d'un joueur.
         *
         * <p>Un jet d'eau n'a aucune raison de déplacer une bête d'une tonne comme il chasse une
         * poule. La poussée se pondère donc par le volume de la cible, rapporté à ce gabarit-là.</p>
         */
        public static final double WATER_SPRAY_PUSH_REFERENCE_VOLUME = 0.65;
        /**
         * Bornes de cette pondération.
         *
         * <p>Le rapport brut des volumes va de un à plusieurs centaines entre une poule et un
         * éléphant : appliqué tel quel, il enverrait la volaille en orbite et rendrait les grosses
         * bêtes parfaitement inamovibles. On en prend la racine carrée, puis on borne.</p>
         */
        public static final double WATER_SPRAY_PUSH_MIN_FACTOR = 0.12;
        public static final double WATER_SPRAY_PUSH_MAX_FACTOR = 1.8;
        /**
         * Dégâts par salve aux créatures que l'eau brûle — blaze, enderman, golem de neige,
         * strider. Modestes mais réguliers : c'est l'arrosage qui tue, pas le premier jet.
         */
        public static final float WATER_SPRAY_SENSITIVE_DAMAGE = 1.5f;
        /** Intervalle entre deux salves de dégâts : trois par seconde, pas vingt. */
        public static final int WATER_SPRAY_DAMAGE_INTERVAL = 6;
        /**
         * Ticks de jet <b>continu</b> sur le même bloc de lave avant qu'il ne fige. Deux secteurs
         * et demi par bloc : nettoyer une coulée demande de s'y tenir, et vide la trompe.
         */
        public static final int WATER_SPRAY_LAVA_TICKS = 50;
        /** Points échantillonnés le long de l'arc : un tous les trois quarts de bloc environ. */
        public static final int WATER_SPRAY_BLOCK_STEPS = 40;

        // ── Tremblement de Terre (ultime) ───────────────────────────────────────
        public static final int EARTHQUAKE_KILLS_REQUIRED = 5;
        public static final float EARTHQUAKE_ENERGY = 100f;
        public static final int EARTHQUAKE_COOLDOWN_TICKS = 1200;
        /**
         * Levée des pattes avant l'impact. L'animation {@code super_attack} dure 4,16 s et frappe
         * le sol à 3,0 s : le tick d'impact est donc calé là, pas à la fin du geste.
         */
        public static final int EARTHQUAKE_WINDUP_TICKS = 62;
        /** Durée totale du geste (4,16 s), au-delà de laquelle l'éléphant redevient mobile. */
        public static final int EARTHQUAKE_TOTAL_TICKS = 84;
        public static final long EARTHQUAKE_DURATION_MS = EARTHQUAKE_TOTAL_TICKS * 50L;
        /**
         * Le séisme n'est pas une onde qui s'éloigne, c'est une zone qui tremble.
         *
         * <p>Il a d'abord été un front de fracture partant du centre — spectaculaire une fois, mais
         * qui laissait une couronne nette et ne se passait plus rien après. Il bat maintenant : une
         * pulsation par seconde pendant quinze secondes, chacune disloquant seize blocs pris au
         * hasard dans le rayon et faisant sursauter tout ce qui s'y trouve. Le sol se ruine par
         * plaques et la menace dure, au lieu de balayer une fois et de s'éteindre.</p>
         */
        public static final int EARTHQUAKE_DURATION_TICKS = 300;
        public static final int EARTHQUAKE_PULSE_INTERVAL = 20;
        public static final double EARTHQUAKE_RADIUS = 24.0;
        public static final int EARTHQUAKE_BLOCKS_PER_PULSE = 16;
        public static final float EARTHQUAKE_PULSE_DAMAGE = 2f;
        /** Sursaut imprimé à chaque pulsation : on trébuche, on n'est pas projeté. */
        public static final double EARTHQUAKE_PULSE_HOP = 0.25;
        /** Portée de la secousse de caméra, plus large que le cratère : on la sent avant de la voir. */
        public static final double EARTHQUAKE_SHAKE_RADIUS = 40.0;
        /**
         * Amplitude de la secousse de caméra, et part qui subsiste entre deux pulsations.
         *
         * <p>Elle court sur toute la durée du séisme et n'épargne personne, cavalier compris : le
         * sol tremble sous tout le monde. Mais elle <b>bat</b> au lieu de vibrer à plat — pleine à
         * chaque effondrement, retombée au tiers juste avant le suivant. Une secousse constante
         * pendant quinze secondes se lit comme un bug d'affichage ; une secousse qui pulse se lit
         * comme un sol qui cède par à-coups.</p>
         */
        public static final float EARTHQUAKE_SHAKE_INTENSITY = 1.6f;
        public static final float EARTHQUAKE_SHAKE_FLOOR = 0.33f;

        // ── Onde de Choc (troisième frappe du combo) ────────────────────────────
        /** Avancée par tick, en blocs. Trente blocs parcourus en huit secondes et demie. */
        public static final double SHOCKWAVE_SPEED = 0.18;
        public static final double SHOCKWAVE_LENGTH = 30.0;
        /** Demi-largeur du couloir : quatre blocs de large en tout. */
        public static final double SHOCKWAVE_HALF_WIDTH = 2.0;
        /**
         * L'onde bouscule, elle ne tue pas : deux points, comme une pulsation de séisme. Sa valeur
         * est de désorganiser un groupe, pas de nettoyer un couloir de trente blocs d'un coup de
         * clic gauche.
         */
        public static final float SHOCKWAVE_DAMAGE = 2f;
        /**
         * L'onde ne frappe pas, elle <b>charrie</b> : chaque impact projette la victime vers l'avant,
         * dans le sens de la marche du front. Elle retombe devant lui, il la rattrape, la relance —
         * et la promène ainsi sur toute la longueur du couloir en la punissant à chaque bond.
         *
         * <p>Le dosage se règle tout seul, et c'est ce qui rend le charriage lisible. Un bond porte
         * à cinq blocs et demi pour une vingtaine de ticks de vol, pendant que le front n'avance que
         * de trois et demi : la victime atterrit donc <b>devant</b> lui et doit attendre qu'il la
         * rejoigne. Sur trente blocs de couloir, cela fait cinq ou six reprises — pas trente.</p>
         *
         * <p>La hauteur se lit au carré de sa valeur : 0,62 donnait encore près de trois blocs, ce
         * qui expliquait qu'un premier abaissement ne se voie pas. À 0,34 on retombe sous le saut du
         * joueur. La portée, elle, est linéaire une fois divisée par la friction de l'air.</p>
         */
        public static final double SHOCKWAVE_LAUNCH = 0.34;
        public static final double SHOCKWAVE_CARRY = 0.50;
    }

    public static class Kodiak {
        public static final int PAW_SLAM_COOLDOWN_TICKS = 800;
        public static final float PAW_SLAM_ENERGY = 100f;
        public static final long PAW_SLAM_MIN_CHARGE_MS = 1000L;
        public static final long PAW_SLAM_MAX_CHARGE_MS = 3000L;
        public static final double PAW_SLAM_LIFT_MIN = 0.62;
        public static final double PAW_SLAM_LIFT_MAX = 0.70;
        public static final int PAW_SLAM_STUN_TICKS = 20;

        public static final float FURY_HEALTH_THRESHOLD = 0.40f;
        public static final int FURY_COOLDOWN_REDUCTION_TICKS = 40;

        public static final int FISH_DURATION_TICKS = 30;
        public static final int FISH_STRIKE_TICK = 13;
        public static final int FISH_COOLDOWN_TICKS = 80;
        public static final float FISH_SUCCESS_CHANCE = 0.35f;
        public static final int HONEY_DURATION_TICKS = 40;
        public static final int HONEY_HARVEST_TICK = 27;
        public static final int HONEY_MIN_COMBS = 1;
        public static final int HONEY_MAX_COMBS = 5;
        public static final double HONEY_REACH = 3.0;

        public static final int NAP_KILLS_REQUIRED = 5;
        public static final int NAP_DURATION_TICKS = 500;
        public static final long NAP_DURATION_MS = NAP_DURATION_TICKS * 50L;
        public static final int NAP_COOLDOWN_TICKS = 1200;
        public static final float NAP_ENERGY = 100f;
        public static final float BUTCHER_INSTINCT_MULTIPLIER = 1.5f;
    }

    public static class Crocodile {
        public static final int MOUTH_SLAM_COOLDOWN_TICKS = 600;
        public static final float MOUTH_SLAM_ENERGY = 100f;
        public static final long MOUTH_SLAM_MIN_CHARGE_MS = 1000L;
        public static final long MOUTH_SLAM_MAX_CHARGE_MS = 3000L;

        public static final int PRIMAL_DIVE_KILLS_REQUIRED = 5;
        public static final int PRIMAL_DIVE_COOLDOWN_TICKS = 1200;
        public static final long PRIMAL_DIVE_TARGETING_MS = 10_000L;
        public static final float PRIMAL_DIVE_ENERGY = 100f;
        /** Rayon de recherche des cibles pendant la phase de désignation de l'ultime. */
        public static final double PRIMAL_DIVE_TARGET_RANGE = 10.0;
    }

    public static class Orca {
        public static final int TAIL_SLAP_COOLDOWN_TICKS = 140;
        public static final float TAIL_SLAP_ENERGY = 25f;
        public static final float TAIL_SLAP_DAMAGE_RATIO = 0.5f;
        public static final int TAIL_SLAP_DURATION_TICKS = 20;
        public static final int TAIL_SLAP_IMPACT_TICK = 11;
        public static final double TAIL_SLAP_RADIUS = 3.0;
        public static final double TAIL_SLAP_REAR_REACH = 6.0;
        public static final double TAIL_SLAP_VERTICAL = 2.5;
        public static final double TAIL_SLAP_LAUNCH_OUT = 1.15;
        public static final double TAIL_SLAP_LAUNCH_UP = 0.85;
        public static final double TAIL_SLAP_WATER_BOOST = 1.8;
        /** Damage multiplier applied to the Tidal Rush when the orca is wild:
         *  the dash then acts mainly as a mobility boost rather than a heavy hit.
         *  The tamed version keeps full damage (multiplier 1.0). */
        public static final float TIDAL_RUSH_WILD_DAMAGE_MULTIPLIER = 0.3f;

        public static final int BIG_MOUTH_KILLS_REQUIRED = 5;
        public static final int BIG_MOUTH_COOLDOWN_TICKS = 1200;
        /**
         * Duree du transport dans la gueule : c'est elle que la carte du HUD fait descendre, et
         * elle doit rester le miroir exact de {@code OrcaEntity.MOUTH_HOLD_TICKS}.
         */
        public static final long BIG_MOUTH_DURATION_MS = 50_000L;
        public static final float BIG_MOUTH_ENERGY = 100f;
    }

    public static class Kangaroo {
        public static final int WHIRLWIND_MAX_DURATION_TICKS = 300;
        public static final int WHIRLWIND_COOLDOWN_TICKS = 700;
        public static final int WHIRLWIND_COOLDOWN_THRESHOLD_TICKS = 60;
        public static final int WHIRLWIND_DAMAGE_START_TICKS = 10;
        public static final int WHIRLWIND_DAMAGE_PEAK_TICKS = 60;
        public static final int WHIRLWIND_DAMAGE_INTERVAL_TICKS = 10;
        public static final double WHIRLWIND_RADIUS = 3.0;
        public static final double WHIRLWIND_FRONT_DOT = 0.3;
        public static final float WHIRLWIND_DAMAGE_MIN = 1.0f;
        public static final float WHIRLWIND_DAMAGE_MAX = 3.0f;
        public static final float WHIRLWIND_ENERGY = 0f;
        public static final long WHIRLWIND_HOLD_TO_START_MS = 120L;

        // ── Pilon Tellurique (ultime) ──────────────────────────────────────────
        public static final int    TELLURIC_STOMP_KILLS_REQUIRED   = 5;
        /** Ancrage au sol avant le bond : le kangourou s'écrase sur ses pattes et frappe le sol. */
        public static final int    TELLURIC_STOMP_WINDUP_TICKS     = 7;
        /** Réception après l'impact (client) : amorti des pattes puis retour au repos. */
        public static final int    TELLURIC_STOMP_OUTRO_TICKS      = 10;
        public static final int    TELLURIC_STOMP_COOLDOWN_TICKS   = 500;   // 25 s
        public static final float  TELLURIC_STOMP_ENERGY           = 100f;
        /** Vitesse verticale initiale du bond (blocs/tick) : gros BOOM au départ, amorti vers l'apogée. */
        public static final double TELLURIC_STOMP_LEAP_POWER       = 2.0;
        /** Élan horizontal du bond (blocs/tick, vers le yaw du rider) → trajectoire en arc. */
        public static final double TELLURIC_STOMP_LEAP_FORWARD     = 0.55;
        /** Durée de la montée du bond initial avant la suspension. */
        public static final int    TELLURIC_STOMP_LEAP_TICKS       = 11;
        /** Suspension en l'air avant le plongeon (inclut la décélération). */
        public static final int    TELLURIC_STOMP_HOVER_TICKS      = 5;
        /** Facteur d'amortissement de la vélocité par tick pendant la suspension (proche de 1 = plus doux). */
        public static final float  TELLURIC_STOMP_HOVER_DAMPING    = 0.5f;
        /** Vitesse verticale du plongeon (blocs/tick). */
        public static final double TELLURIC_STOMP_DIVE_SPEED       = 2.5;
        /** Durée de montée en puissance du plongeon (départ doux puis pleine vitesse). */
        public static final int    TELLURIC_STOMP_DIVE_RAMP_TICKS  = 3;
        /** Angle minimal du plongeon sous l'horizontale (degrés) : on suit le yaw du regard mais le
         *  pitch est borné entre cette valeur et 90° (verticale) → jamais vers le haut. */
        public static final float  TELLURIC_STOMP_MIN_DIVE_PITCH   = 45f;
        /** Sécurité : durée max du plongeon avant impact forcé. */
        public static final int    TELLURIC_STOMP_MAX_DIVE_TICKS   = 60;
        public static final double TELLURIC_STOMP_RADIUS           = 5.0;
        /** Multiplicateur de getDamage() au centre de l'impact (distance 0). */
        public static final float  TELLURIC_STOMP_DAMAGE_CENTER_MULT = 1.5f;
        /** Multiplicateur de getDamage() au bord de l'impact (distance = rayon). */
        public static final float  TELLURIC_STOMP_DAMAGE_EDGE_MULT   = 0.5f;
        /** Durée de Lenteur I appliquée aux ennemis touchés. */
        public static final int    TELLURIC_STOMP_SLOWNESS_TICKS   = 200;   // 10 s
    }

    public static class RedPanda {
        public static final int HEAL_SNACK_COOLDOWN_TICKS = 100;
        /**
         * Coût d'une orbe, sur une réserve de 300.
         *
         * <p>Dimensionné contre la récupération, pas dans l'absolu : le panda regagne 7 points par
         * seconde, soit 35 sur les cinq secondes de recharge. À 70, chaque jet creuse donc de 35 —
         * une poignée de soins d'affilée passe sans peine, mais un soutien continu vide la réserve
         * en une quarantaine de secondes et impose une pause. C'est le débit soutenu qui est borné,
         * pas la réaction d'urgence.</p>
         */
        public static final float HEAL_SNACK_ENERGY = 70f;
        public static final double HEAL_SNACK_RANGE = 36.0;
        public static final double HEAL_SNACK_AIM_TOLERANCE = 1.5;
        /**
         * Distance en deçà de laquelle rien n'est désignable.
         *
         * <p>La visée part des yeux du porteur, et le panda comme le porteur lui-même occupent cet
         * espace : sans plancher, l'orbe se verrouillait systématiquement sur ce qui était collé à
         * la caméra au lieu de la bête qu'on regardait.</p>
         */
        public static final double HEAL_SNACK_MIN_AIM_DISTANCE = 2.0;
        /**
         * Parts de la vie maximale rendues par un en-cas, en deux temps.
         *
         * <p>La premiere bouchee compte tout de suite, le reste vient pendant la mastication et la
         * digestion qui suit.</p>
         */
        public static final float HEAL_SNACK_INSTANT_RATIO = 0.05f;
        public static final float HEAL_SNACK_OVER_TIME_RATIO = 0.14f;
        /** Duree de la mastication. Purement visuelle : la digestion, elle, court bien plus longtemps. */
        public static final int HEAL_SNACK_FEED_TICKS = 45;
        public static final int HEAL_SNACK_OVER_TIME_TICKS = 200;
        public static final int HEAL_SNACK_OVER_TIME_INTERVAL = 10;
        public static final double HEAL_SNACK_SPEED = 0.85;
        public static final int HEAL_SNACK_MAX_LIFETIME = 200;
        public static final int HEAL_SNACK_THROW_TICKS = 26;
        public static final int HEAL_SNACK_RELEASE_TICKS = 15;

        /**
         * L'aura prend les deux tiers de la réserve : on ne la déclenche pas au passage. Épuisé, on
         * n'y a pas droit du tout, et juste après il ne reste de quoi lancer qu'une seule orbe.
         */
        public static final float FEAST_ENERGY = 210f;
        public static final int FEAST_COOLDOWN_TICKS = 1200;
        public static final int FEAST_DURATION_TICKS = 100;
        public static final long FEAST_DURATION_MS = FEAST_DURATION_TICKS * 50L;
        public static final double FEAST_RADIUS = 8.0;
        /**
         * Nombre de parts du tas, et duree au-dela de laquelle il se gate.
         *
         * <p>Une part part a chaque pulsation OU QUELQU'UN MANGE : un tas devant lequel personne ne
         * vient ne s'epuise pas. Le minuteur de peremption est la pour qu'il finisse quand meme par
         * disparaitre, faute de quoi un festin oublie resterait la jusqu'a la fin du monde.</p>
         */
        public static final int FEAST_PORTIONS = FEAST_DURATION_TICKS / 20;
        /**
         * Peremption du tas, en parts de sa propre duree.
         *
         * <p>Une fois et demie : un festin que personne ne vient manger restait sur place une
         * demi-minute, si bien que l'ultime paraissait interminable alors que son minuteur etait
         * depuis longtemps ecoule. La duree variant desormais avec la surcharge, le plafond se
         * calcule sur celle du tas et non sur une constante.</p>
         */
        public static final int FEAST_LIFETIME_FACTOR_NUM = 3;
        public static final int FEAST_LIFETIME_FACTOR_DEN = 2;
        /** Distance devant le panda ou le tas est pose. */
        public static final double FEAST_TOSS_DISTANCE = 1.6;
        /**
         * Repartition du festin : nombre de petits tas, et part du rayon laissee libre au centre.
         *
         * <p>Un tas unique sur un seul bloc ne disait rien de la portee et ne ressemblait pas a un
         * festin. La nourriture couvre desormais toute la nappe, avec un creux au milieu — c'est ce
         * vide central qui laisse la place aux convives et fait lire la chose comme une tablee.</p>
         */
        /**
         * Densite de la nappe, en emplacements par bloc carre, et plafond de securite.
         *
         * <p>Un nombre fixe ne tenait pas : la Grande Tablee elargit le rayon de trente pour cent,
         * soit deux tiers de surface en plus, et la meme quantite de nourriture s'y serait diluee au
         * point de rendre le bonus moins fourni que le festin ordinaire. Compter en densite le fait
         * suivre tout seul, ici comme pour toute portee future.</p>
         */
        public static final double FEAST_SPOT_DENSITY = 0.95;
        public static final int FEAST_SPOTS_MIN = 40;
        public static final int FEAST_SPOTS_MAX = 340;
        /**
         * Arrivee de la nourriture : duree de vol d'une piece, et retard du bord sur le centre.
         *
         * <p>Le tas surgissait d'un bloc a l'image ou les pattes s'ouvraient. Les pieces partent
         * desormais du panda, grandissent en vol et se posent de proche en proche, si bien que la
         * nappe se deroule vers l'exterieur au lieu d'apparaitre.</p>
         */
        public static final float FEAST_ARRIVAL_TICKS = 9f;
        public static final float FEAST_ARRIVAL_SPREAD = 8f;
        public static final double FEAST_SPREAD_INNER = 0.18;
        public static final double FEAST_SPREAD_OUTER = 0.94;
        /** Couronne de miettes qui marque la limite : cadence et nombre de points. */
        public static final int FEAST_EDGE_INTERVAL = 6;
        public static final int FEAST_EDGE_POINTS = 30;
        /**
         * Bruits de nappe : cadence, et pas angulaire d'un bruit au suivant.
         *
         * <p>Le point d'emission fait le tour du bord par bonds irreguliers, ce qui donne a entendre
         * l'etendue du festin. Un son cale sur le centre n'aurait rien dit de sa portee.</p>
         */
        public static final int FEAST_EDGE_SOUND_INTERVAL = 13;
        /**
         * Vagues de miettes qui partent du centre et gagnent le bord.
         *
         * <p>Deux fronts sont toujours en vol, l'un a mi-chemin quand l'autre nait : une seule onde
         * a la fois laissait de longs silences visuels entre deux passages. Elles rasent le sol et
         * n'emploient que la particule de nourriture — c'est une nappe qu'on deroule, pas un sort.</p>
         */
        /**
         * Ronde de miettes autour de chaque convive : cadence d'emission, points par tour, vitesse
         * angulaire, et cadence de recensement des betes concernees.
         */
        public static final int FEAST_SWIRL_INTERVAL = 1;
        public static final int FEAST_SWIRL_POINTS = 4;
        public static final double FEAST_SWIRL_SPEED = 0.26;
        public static final int FEAST_DINER_SCAN_INTERVAL = 5;

        public static final int FEAST_WAVE_INTERVAL = 14;
        public static final int FEAST_WAVE_COUNT = 2;
        public static final int FEAST_WAVE_TRAVEL_TICKS = FEAST_WAVE_INTERVAL * FEAST_WAVE_COUNT;
        public static final double FEAST_EDGE_SOUND_STEP = 2.399963;
        /**
         * Soin par pulsation, et la pulsation tombe chaque seconde : trois points de vie par seconde.
         *
         * <p>Forfaitaire et non proportionnel, contrairement a l'en-cas — le festin sert tout un
         * cercle pendant plusieurs secondes, l'indexer sur la vie maximale de chacun aurait remis une
         * grosse bete d'aplomb a elle seule. Il echappe pour la meme raison a la Puissance de Soin,
         * dont la moindre multiplication pesait ici sur tout le monde a la fois.</p>
         */
        public static final float FEAST_HEAL_PER_PULSE = 3f;
        public static final int FEAST_PULSE_INTERVAL = 20;
        /**
         * En-cas a servir pour armer le festin.
         *
         * <p>Les autres ultimes s'arment sur cinq victimes. Un soigneur n'en fait aucune : le sien
         * s'arme donc sur cinq betes NOURRIES, ce qui demande le meme engagement dans le meme sens.
         * La condition n'est plus une formalite toujours vraie, et la recharge redescend a la minute
         * commune au reste du mod.</p>
         */
        public static final int FEAST_SNACKS_REQUIRED = 5;
        /**
         * Surcharge : chaque en-cas servi APRES l'armement rallonge le festin d'une seconde.
         *
         * <p>Le compteur ne s'arrete donc plus a cinq. Continuer a soigner entre deux ultimes n'est
         * plus du gaspillage mais une mise de fonds — le festin passe de cinq a quinze secondes selon
         * ce qu'on a nourri avant lui.</p>
         */
        public static final int FEAST_OVERCHARGE_MAX = 10;
        public static final int FEAST_OVERCHARGE_TICKS_EACH = 20;
        /** Duree du geste de dispersion, et image a laquelle la nourriture quitte les pattes. */
        public static final int FEAST_CAST_TICKS = 30;
        public static final int FEAST_CAST_RELEASE_TICKS = 17;

        /** Rayon de la bille, en blocs. */
        public static final float HEAL_SNACK_VISUAL_RADIUS = 0.11f;

        /**
         * Gravité de l'orbe, en blocs par tick². Le quart de celle d'un objet lancé : la bille est
         * légère et plane, elle décrit un arc franc sans plonger comme une pierre.
         */
        public static final double HEAL_SNACK_GRAVITY = 0.014;
        /** Vitesse horizontale de croisière : c'est elle qui fixe la durée de vol. */
        public static final double HEAL_SNACK_FLIGHT_SPEED = 0.75;
        /** Bornes de la durée de vol, en ticks — un jet de trois blocs garde un arc lisible. */
        public static final int HEAL_SNACK_MIN_FLIGHT_TICKS = 9;
        public static final int HEAL_SNACK_MAX_FLIGHT_TICKS = 70;

        // ── Sens Vital (passif, actif seulement quand le panda roux est porté) ──
        public static final double VITAL_SENSE_RADIUS = 32.0;
        /** Hauteur du panneau au-dessus du crâne de la cible. */
        public static final double VITAL_SENSE_BAR_HEIGHT = 0.90;

        public static final float VITAL_SENSE_SIGN_SCALE = 0.021f;
        /**
         * Grossissement par bloc de distance.
         *
         * <p>Un panneau de taille fixe dans le monde rétrécit avec l'éloignement et disparaît bien
         * avant la portée du passif. Il grandit donc avec la distance, ce qui lui garde à peu près la
         * même taille à l'écran — c'est une alerte, pas un objet posé dans le décor.</p>
         */
        public static final float VITAL_SENSE_SIGN_DISTANCE_GAIN = 0.055f;

        /** Seuil d'alerte : en dessous, et en dessous seulement, le panneau apparaît. */
        public static final float VITAL_SENSE_WARNING_RATIO = 0.35f;
    }

    public static class Boa {
        public static final int VENOM_FANGS_MIN_DURATION_TICKS = 600;
        public static final int VENOM_FANGS_MAX_DURATION_TICKS = 1200;
        public static final int VENOM_FANGS_COOLDOWN_TICKS = 1800;
        public static final float VENOM_FANGS_ENERGY = 0f;

        public static final float  THERMAL_MAX_HP       = 150f;
        public static final double THERMAL_RANGE        = 24.0;
        public static final double THERMAL_ENGAGE_RANGE = 5.0;
        public static final double THERMAL_AIM_RADIUS   = 0.65;
        public static final float  THERMAL_REF_SIZE      = 1.5f;
        public static final float  THERMAL_SCALE_MIN     = 0.6f;
        public static final float  THERMAL_SCALE_MAX     = 1.75f;
        public static final float  THERMAL_HEART_MULT   = 1.5f;

        public static final int CONSTRICT_DURATION_TICKS = 200;
        public static final int CONSTRICT_COOLDOWN_TICKS = 400;
        public static final double CONSTRICT_ENGAGE_RANGE = 3.0;
        public static final float CONSTRICT_MAX_TARGET_WIDTH = 3f;
        public static final float CONSTRICT_MAX_TARGET_HEIGHT = 3f;
        public static final int CONSTRICT_DAMAGE_INTERVAL = 10;
        public static final float CONSTRICT_BASE_DAMAGE = 0.5f;
        public static final float CONSTRICT_MAX_DAMAGE = 3.0f;
        public static final double CONSTRICT_MOVE_SPEED = 0.2;
        public static final int CONSTRICT_APPROACH_TICKS = 20;
        public static final double CONSTRICT_HEAD_RAISE_RATIO = 0.5;
        public static final int CONSTRICT_GRAB_MAX_TIMEOUT = 160;
        public static final int CONSTRICT_GRAB_START_TIMEOUT = 60;
        public static final int CONSTRICT_STRUGGLE_REDUCTION = 12;

        public static final int    CONSTRICT_ULT_KILLS_REQUIRED = 5;
        public static final int    CONSTRICT_ULT_COOLDOWN_TICKS = 1200;
        public static final long   CONSTRICT_ULT_TARGETING_MS   = 10_000L;
        public static final double CONSTRICT_ULT_RANGE          = 5.0;
        public static final float  CONSTRICT_ULT_ENERGY         = 100f;
    }

    public static class Gorilla {
        public static final int SECONDARY_COOLDOWN_TICKS = 260;

        public static final long ROCK_THROW_CHARGE_MIN_MS = 300L;
        public static final long ROCK_THROW_CHARGE_MAX_MS = 1800L;
        public static final float ROCK_THROW_ENERGY = 60f;
        public static final int ROCK_THROW_WINDUP_TICKS = 7;
        public static final int ROCK_THROW_RELEASE_TICKS = 12;
        public static final double ROCK_THROW_MIN_SPEED = 0.85;
        public static final double ROCK_THROW_MAX_SPEED = 1.80;
        public static final double ROCK_THROW_IMPACT_RADIUS = 3.5;
        public static final double ROCK_THROW_MIN_DAMAGE_RATIO = 0.375;
        public static final double ROCK_THROW_MAX_DAMAGE_RATIO = 1.00;
        public static final double ROCK_THROW_KNOCKBACK = 0.85;
        public static final int ROCK_THROW_MAX_LIFETIME_TICKS = 200;

        public static final long RIDER_LAUNCH_CHARGE_MIN_MS = 300L;
        public static final long RIDER_LAUNCH_CHARGE_MAX_MS = 1600L;
        public static final float RIDER_LAUNCH_ENERGY = 40f;
        public static final int RIDER_LAUNCH_WINDUP_TICKS = 8;
        public static final int RIDER_LAUNCH_RELEASE_TICKS = 16;
        public static final double RIDER_LAUNCH_MIN_POWER = 1.05;
        public static final double RIDER_LAUNCH_MAX_POWER = 2.35;
        public static final double RIDER_LAUNCH_LIFT_RATIO = 0.80;
        public static final int RIDER_LAUNCH_FALL_IMMUNITY_TICKS = 240;

        public static final int CHEST_BEAT_KILLS_REQUIRED = 5;
        public static final int CHEST_BEAT_WINDUP_TICKS = 10;
        public static final int CHEST_BEAT_GESTURE_TICKS = 85;
        public static final int CHEST_BEAT_DRUM_FIRST_TICK = 15;
        public static final int CHEST_BEAT_DRUM_LAST_TICK = 80;
        public static final int CHEST_BEAT_DRUM_INTERVAL = 5;
        public static final int CHEST_BEAT_DURATION_TICKS = 200;
        public static final long CHEST_BEAT_DURATION_MS = CHEST_BEAT_DURATION_TICKS * 50L;
        public static final int CHEST_BEAT_COOLDOWN_TICKS = 1200;
        public static final float CHEST_BEAT_ENERGY = 100f;
        public static final double CHEST_BEAT_RADIUS = 14.0;
        public static final double CHEST_BEAT_ALLY_DAMAGE_BONUS = 0.30;
        public static final int CHEST_BEAT_FEAR_TICKS = 120;
        public static final double CHEST_BEAT_PUSH_POWER = 0.55;
    }

    public static class Hippopotamus {
        public static final float ROLL_START_ENERGY = 25f;
        public static final float ROLL_ENERGY_PER_TICK = 0.85f;
        public static final int ROLL_COOLDOWN_TICKS = 60;
        public static final int ROLL_CURL_TICKS = 10;
        public static final int ROLL_UNCURL_TICKS = 12;
        public static final float ROLL_TOP_SPEED_RATIO = 1.45f;
        public static final int ROLL_ACCEL_TICKS = 30;
        public static final float ROLL_BRAKE_RATIO = 0.45f;
        public static final float ROLL_SLOPE_GAIN = 1.5f;
        public static final float ROLL_SLOPE_MAX_BONUS = 0.45f;
        public static final float ROLL_TURN_SPEED = 0.02f;
        public static final float ROLL_TURN_MAX_DEGREES = 2.5f;
        public static final float ROLL_STOP_GLIDE = 0.93f;
        public static final float ROLL_RADIUS_BLOCKS = 0.75f;
        public static final float ROLL_SEAT_LIFT = -0.22f;
        public static final float ROLL_SEAT_SPREAD = 0.58f;
        public static final float ROLL_STAND_LIFT = 0.7f;

        public static final double ROLL_CRUSH_MIN_SPEED = 0.10;
        public static final float ROLL_CRUSH_DAMAGE_RATIO = 0.72f;
        public static final float ROLL_BUMP_DAMAGE_RATIO = 0.32f;
        public static final int ROLL_CRUSH_IMMUNITY_TICKS = 15;
        public static final int ROLL_CRUSH_FLATTEN_TICKS = 25;
        public static final double ROLL_CRUSH_KNOCKBACK = 0.55;
        public static final float ROLL_CRUSH_MAX_SCALE = 13f;
        public static final double ROLL_ALLY_NUDGE = 0.35;

        public static final double ROLL_WALL_BOUNCE_MIN_SPEED = 0.10;
        public static final double ROLL_WALL_SPEED_DECAY = 0.8;
        public static final double ROLL_WALL_PROBE_DISTANCE = 0.3;
        public static final int ROLL_BOUNCE_TICKS = 20;
        public static final int ROLL_CREATURE_BOUNCE_TICKS = 9;
        public static final int ROLL_BOUNCE_RECOIL_TICKS = 7;
        public static final float ROLL_BOUNCE_RECOIL_SPEED = 0.32f;
        public static final int ROLL_DIZZY_TICKS = 40;

        public static final double ROLL_BAMBOO_REACH = 1.0;
        public static final double ROLL_BAMBOO_SPEED_LOOKAHEAD = 4.0;
        public static final double ROLL_BAMBOO_SIDE_MARGIN = 0.25;
        public static final int ROLL_BAMBOO_MAX_STALK = 24;

        public static final int FURY_KILLS_REQUIRED = 5;
        public static final int FURY_WINDUP_TICKS = 25;
        public static final int FURY_SHOCKWAVE_TICK = 17;
        public static final int FURY_DURATION_TICKS = 240;
        public static final int FURY_FADE_TICKS = 20;
        public static final long FURY_DURATION_MS = (FURY_WINDUP_TICKS + FURY_DURATION_TICKS) * 50L;
        public static final int FURY_COOLDOWN_TICKS = 1200;
        public static final float FURY_ENERGY = 100f;
        public static final float FURY_DAMAGE_BONUS = 0.25f;
        public static final float FURY_GRUDGE_PER_HIT = 0.05f;
        public static final float FURY_GRUDGE_MAX = 0.25f;
        public static final float FURY_DAMAGE_REDUCTION = 0.30f;
        public static final float FURY_SPEED_FACTOR = 1.10f;
        public static final float FURY_WATER_SPEED_BONUS = 0.50f;
        public static final double FURY_SHOCKWAVE_RADIUS = 5.0;
        public static final double FURY_SHOCKWAVE_PUSH = 0.9;
        public static final int FURY_SHOCKWAVE_SLOW_TICKS = 40;
        public static final int FURY_STAGGER_TICKS = 20;
        public static final float FURY_ROLL_CRUSH_MULTIPLIER = 1.5f;

        public static final int RIVER_SURGE_TICKS = 200;
        public static final int RIVER_SURGE_MIN_WATER_TICKS = 10;
        public static final float RIVER_SURGE_SPEED_BONUS = 0.15f;
    }

    public static class Lion {
        public static final int CLAN_MAX_LIONESSES = 6;
        public static final double CLAN_JOIN_RADIUS = 32.0;
        public static final double CLAN_DEFENSE_RADIUS = 50.0;
        public static final double CLAN_FIDELITY_RADIUS_TAMED = 16.0;
        public static final double CLAN_FIDELITY_RADIUS_WILD = 24.0;
        public static final int CLAN_CHECK_INTERVAL = 20;

        public static final double PACK_HEALTH_PER_LIONESS = 2.0;
        public static final double PACK_NEARBY_RADIUS = 24.0;
        public static final float PACK_BONUS_PER_LIONESS = 0.05f;
        public static final int PACK_BONUS_MAX_LIONESSES = 3;

        public static final float CLAN_CALL_ENERGY = 100f;
        public static final int CLAN_CALL_COOLDOWN_TICKS = 600;
        public static final double CLAN_CALL_RADIUS = 50.0;
        public static final int CLAN_CALL_MAX_LIONESSES = 3;
        public static final int CLAN_CALL_DURATION_TICKS = 400;
        public static final double CLAN_CALL_TARGET_RANGE = 24.0;
        public static final int CLAN_CALL_LAST_HIT_TICKS = 200;
        public static final int CLAN_CALL_GESTURE_TICKS = 28;
        public static final int CLAN_CALL_SHOUT_TICK = 10;
        public static final int CLAN_CALL_FIRST_ARRIVAL_TICK = 12;
        public static final int CLAN_CALL_ARRIVAL_SPACING = 3;
        public static final int CLAN_CALL_STOMP_TICK = 20;
        public static final double CLAN_CALL_WAVE_RADIUS = 5.0;
        public static final int ARRIVAL_TICKS = 14;
        public static final int RESPOND_TICKS = 16;

        public static final int ROAR_KILLS_REQUIRED = 5;
        public static final float ROAR_ENERGY = 100f;
        public static final int ROAR_COOLDOWN_TICKS = 1200;
        public static final int ROAR_ANIMATION_TICKS = 90;
        public static final int ROAR_SHOUT_TICK = 11;
        public static final int ROAR_STOMP_TICK = 13;
        public static final int[] ROAR_PULSE_TICKS = {11, 19, 27, 34};
        public static final double ROAR_WAVE_RADIUS = 8.0;
        public static final double ROAR_RADIUS = 32.0;
        public static final int ROAR_BUFF_TICKS = 300;
        public static final long ROAR_BUFF_MS = ROAR_BUFF_TICKS * 50L;
        public static final int ROAR_SPEED_AMPLIFIER = 1;
        public static final int ROAR_STRENGTH_AMPLIFIER = 0;
        public static final int ROAR_REGENERATION_AMPLIFIER = 0;

        public static final float LEAP_ENERGY = 70f;
        public static final int LEAP_COOLDOWN_TICKS = 500;
        public static final int LEAP_ABORT_COOLDOWN_TICKS = 100;
        public static final double LEAP_TARGET_RANGE = 18.0;
        public static final double LEAP_AIM_COSINE = 0.965;
        public static final double LEAP_SERVER_AIM_COSINE = 0.85;
        public static final float LEAP_MIN_TARGET_WIDTH = 0.85f;
        public static final float LEAP_MIN_TARGET_HEIGHT = 1.1f;
        public static final int LEAP_RUSH_MAX_TICKS = 50;
        public static final double LEAP_RUSH_SPEED = 0.64;
        public static final double LEAP_RUSH_ACCELERATION = 0.085;
        public static final float LEAP_RUSH_TURN_DEGREES = 16f;
        public static final float LEAP_RUSH_SLOW_TURN_DEGREES = 30f;
        public static final double LEAP_RUSH_JUMP = 0.5;
        public static final double LEAP_RUSH_TERMINAL_FALL = -3.92;
        public static final double LEAP_TRIGGER_MIN_DISTANCE = 1.8;
        public static final double LEAP_TRIGGER_MAX_DISTANCE = 4.8;
        public static final double LEAP_TRIGGER_TICKS = 7.0;
        public static final double LEAP_TRIGGER_RISE = 2.5;
        public static final double LEAP_TRIGGER_DROP = 4.0;
        public static final float LEAP_TRIGGER_FACING_DEGREES = 35f;
        public static final int LEAP_FLIGHT_MIN_TICKS = 5;
        public static final int LEAP_FLIGHT_MAX_TICKS = 12;
        public static final double LEAP_FLIGHT_MIN_SPEED = 0.35;
        public static final double LEAP_ARC_BASE = 0.35;
        public static final double LEAP_ARC_PER_TICK = 0.07;
        public static final double LEAP_ARC_STEP = 0.6;
        public static final int LEAP_ARC_TRIES = 4;
        public static final int LEAP_ARC_SAMPLES = 8;
        public static final int LEAP_RELEASE_TICKS = 10;
        public static final double LATCH_SLOTS_PER_BLOCK = 2.2;
        public static final int LATCH_MAX_SLOTS = 5;
        public static final int AUTO_LEAP_CHECK_TICKS = 10;
        public static final double AUTO_LEAP_MAX_DISTANCE = 16.0;
        public static final float AUTO_LEAP_CHANCE = 0.35f;
        public static final float AUTO_BITE_CHANCE = 0.25f;
        public static final double LEAP_RELEASE_PUSH = 0.55;
        public static final double LEAP_RELEASE_LIFT = 0.42;
        public static final double LEAP_LOSE_DISTANCE = 4.0;
        public static final int GRIP_MAX_TICKS = 200;
        public static final float GRIP_LOSS_PER_DAMAGE = 5f;
        public static final float GRIP_KNOCKOFF_HEALTH_RATIO = 0.35f;
        public static final int GRIP_SHAKE_LOSS = 32;
        public static final int[] GRIP_SHAKE_INTERVAL = {42, 58, 78};
        public static final int[] GRIP_SHAKE_SPREAD = {18, 24, 30};
        public static final float[] ZONE_EXPOSURE = {1.0f, 0.5f, 0.2f};
        public static final float LATCH_POUNCE_DAMAGE_FACTOR = 0.35f;
        public static final float BITE_COMBO_MULTIPLIER = 1.0f;
        public static final int BITE_COOLDOWN_TICKS = 14;
        public static final int BITE_ANIMATION_TICKS = 10;
        public static final int BITE_IMPACT_TICK = 3;
        public static final int LATCH_SLOW_AMPLIFIER = 1;

        public static final int DISTRESS_KILLS_REQUIRED = 5;
        public static final float DISTRESS_ENERGY = 100f;
        public static final int DISTRESS_COOLDOWN_TICKS = 1800;
        public static final float DISTRESS_HEALTH_RATIO = 0.5f;
        public static final int DISTRESS_GESTURE_TICKS = 40;
        public static final int DISTRESS_MOAN_TICK = 2;
        public static final int DISTRESS_FIRST_CALL_TICK = 8;
        public static final int DISTRESS_SECOND_CALL_TICK = 22;
        public static final double DISTRESS_CALL_RADIUS = 64.0;
        public static final int GUARD_TICKS = 500;
        public static final long GUARD_MS = GUARD_TICKS * 50L;
        public static final double GUARD_RING_RADIUS = 3.2;
        public static final double GUARD_THREAT_RADIUS = 11.0;
        public static final double GUARD_LEASH_RADIUS = 20.0;
        public static final int GUARD_SCAN_INTERVAL = 5;
        public static final int GUARD_SPEED_TICKS = 200;
        public static final double GUARD_ROAR_TRIGGER_DISTANCE = 12.0;
        public static final int GUARD_ROAR_DEADLINE_TICKS = 160;
        public static final double FEAR_RADIUS = 20.0;
        public static final int FEAR_TICKS = 120;
        public static final double FEAR_FLEE_DISTANCE = 18.0;
    }

    public static class Peacock {
        public static final double LINK_AIM_RANGE = 32.0;
        public static final double LINK_AIM_TOLERANCE = 1.5;
        public static final double LINK_MIN_AIM_DISTANCE = 2.0;
        public static final double LINK_MAX_DISTANCE = 24.0;
        public static final int LINK_SELECTION_TIMEOUT_TICKS = 200;
        public static final int LINK_START_TICKS = 15;
        public static final int LINK_END_TICKS = 12;
        public static final int LINK_TRANSFER_INTERVAL = 10;
        public static final float LINK_TRANSFER_RATIO = 0.03f;
        public static final float LINK_AMPLIFICATION = 1.5f;
        public static final float LINK_DONOR_FLOOR = 0.5f;
        public static final float LINK_START_ENERGY = 80f;
        public static final int LINK_DURATION_TICKS = 200;
        public static final float LINK_BREAK_DAMAGE = 6f;
        public static final int LINK_COOLDOWN_TICKS = 60;

        public static final int FEATHER_MAX_STOCK = 10;
        public static final float FEATHER_ENERGY = 8f;
        public static final int FEATHER_REGEN_TICKS = 80;
        public static final long FEATHER_MIN_CHARGE_MS = Kangaroo.WHIRLWIND_HOLD_TO_START_MS;
        public static final int FEATHER_MIN_CHARGE_TICKS = 2;
        public static final int FEATHER_CHARGE_SLACK_TICKS = 2;
        public static final int FEATHER_CADENCE_TICKS = 10;
        public static final int FEATHER_CADENCE_SLACK_TICKS = 2;
        public static final int FEATHER_RELEASE_TICKS = 5;
        public static final int FEATHER_AIM_HOLD_TICKS = 40;
        public static final int FEATHER_SHOT_ANIMATION_TICKS = 12;
        public static final double FEATHER_SPEED = 0.95;
        public static final int FEATHER_LIFETIME_TICKS = 21;
        public static final double FEATHER_AIM_DISTANCE = 24.0;
        public static final float FEATHER_HEAL = 5f;
        public static final float FEATHER_DAMAGE_DIVISOR = 1.5f;
        public static final float FEATHER_AIM_SPEED_FACTOR = 0.6f;

        public static final int SWEEP_KILLS_REQUIRED = 5;
        public static final int SWEEP_COOLDOWN_TICKS = 1200;
        public static final float SWEEP_ENERGY = 100f;
        public static final int SWEEP_ANIMATION_TICKS = 60;
        public static final int SWEEP_SPIN_START_TICK = 14;
        public static final int SWEEP_SPIN_END_TICK = 34;
        public static final double SWEEP_RADIUS = 6.0;
        public static final float SWEEP_HEAL_MULTIPLIER = 2f;
        public static final int SWEEP_LINK_TICKS = 24;
        public static final double SWEEP_PUSH = 1.4;
        public static final double SWEEP_LIFT = 0.45;
        public static final double SWEEP_SHARE_RADIUS = 32.0;
        public static final long SWEEP_DURATION_MS = SWEEP_ANIMATION_TICKS * 50L;
    }

    public static class Glide {
        public static final double TAKEOFF_LIFT = 0.62;
        public static final double TAKEOFF_FORWARD = 0.12;
        public static final int TAKEOFF_COOLDOWN_TICKS = 14;
        public static final double ENTRY_MIN_FALL = -0.02;
        public static final double BASE_SINK = 0.055;
        public static final double MIN_SPEED = 0.14;
        public static final double CRUISE_SPEED = 0.32;
        public static final double MAX_SPEED = 0.78;
        public static final double DIVE_GAIN = 0.045;
        public static final double CLIMB_LOSS = 0.06;
        public static final double DRAG = 0.012;
        public static final double LIFT_FACTOR = 0.55;
        public static final double STALL_SPEED = 0.2;
        public static final double VERTICAL_RESPONSE = 0.22;
        public static final float PITCH_MIN = -25f;
        public static final float PITCH_MAX = 55f;
        public static final float PITCH_RESPONSE = 0.18f;
        public static final float TURN_DEGREES = 7f;
        public static final float MAX_BANK = 38f;
        public static final double WILD_SINK = 0.09;
        public static final double WILD_MIN_FALL = 0.1;
        public static final int FALL_GRACE_TICKS = 12;
        public static final float FOV_GAIN = 0.12f;
    }

    public static class Flight {
        public static final float TAKEOFF_ENERGY = 10f;
        public static final int TAKEOFF_TICKS = 16;
        public static final int TAKEOFF_COOLDOWN_TICKS = 20;
        public static final double TAKEOFF_LIFT = 0.38;
        public static final double TAKEOFF_SUSTAIN = 0.1;
        public static final double FLY_SPEED = 0.55;
        public static final double FLY_RUN_SPEED = 0.95;
        public static final double DIVE_SPEED = 1.55;
        public static final double GLIDE_EXIT_SPEED = 0.6;
        public static final double GLIDE_DRAG = 0.012;
        public static final double GLIDE_SINK = 0.05;
        public static final double GLIDE_DIVE_GAIN = 0.04;
        public static final double GLIDE_CLIMB_LOSS = 0.05;
        public static final double GLIDE_LIFT_FACTOR = 0.9;
        public static final double GLIDE_MAX_CLIMB = 0.32;
        public static final double EXHAUSTED_SINK = 0.14;
        public static final double CLIMB_SPEED = 0.26;
        public static final double FLY_ACCELERATION = 0.035;
        public static final double FLY_DECELERATION = 0.09;
        public static final double BRAKE_DECELERATION = 0.2;
        public static final double VERTICAL_RESPONSE = 0.12;
        public static final double DRIFT_RESPONSE = 0.32;
        public static final double HOVER_DRIFT_RESPONSE = 0.22;
        public static final float FLY_TURN_SPEED = 3.5f;
        public static final float FLY_RUN_TURN_SPEED = 2.4f;
        public static final float GLIDE_TURN_SPEED = 2.8f;
        public static final float HOVER_TURN_SPEED = 4.0f;
        public static final float TURN_GAIN = 0.12f;
        public static final float TURN_SMOOTHING = 0.16f;
        public static final float PITCH_RESPONSE = 0.07f;
        public static final float GLIDE_PITCH_RESPONSE = 0.11f;
        public static final double GLIDE_VERTICAL_RESPONSE = 0.17;
        public static final double GLIDE_PULL_UP_BRAKE = 0.02;
        public static final float PITCH_MIN = -55f;
        public static final float PITCH_MAX = 65f;
        public static final float GLIDE_ENTRY_PITCH = 20f;
        public static final float GLIDE_DIVE_DEAD_ZONE = 15f;
        public static final float FLY_ENERGY = 0.16f;
        public static final float FLY_RUN_ENERGY = 0.3f;
        public static final float HOVER_ENERGY = 0.22f;
        public static final float CLIMB_ENERGY = 0.32f;
        public static final float GLIDE_ENERGY = 0.04f;
        public static final float EXHAUSTED_RECOVERY_RATIO = 0.85f;
        public static final double THERMAL_LIFT = 0.035;
        public static final double RIDGE_LIFT = 0.02;
        public static final int THERMAL_SCAN_DEPTH = 28;
        public static final int RIDGE_PROBE_DISTANCE = 5;
        public static final int RIDGE_MAX_HEIGHT = 12;
        public static final int LIFT_PROBE_INTERVAL = 5;
        public static final int FALL_GRACE_TICKS = 20;
        public static final int STALE_GROUND_TICKS = 10;
        public static final float BANK_MAX_ANGLE = 40f;
        public static final float PITCH_MAX_ANGLE = 45f;
        public static final float FOV_GAIN = 0.12f;
        public static final double WILD_FLY_SPEED = 0.42;
        public static final double WILD_GLIDE_SPEED = 0.34;
        public static final float WILD_TURN_SPEED = 3.0f;
        public static final double WILD_ACCEL = 0.06;
        public static final int WILD_ALTITUDE_MIN = 14;
        public static final int WILD_ALTITUDE_MAX = 32;
        public static final double WILD_CIRCLE_RADIUS_MIN = 10.0;
        public static final double WILD_CIRCLE_RADIUS_MAX = 20.0;
        public static final int WILD_FLIGHT_MIN_TICKS = 600;
        public static final int WILD_FLIGHT_MAX_TICKS = 1800;
        public static final int WILD_TAKEOFF_CHANCE = 1400;
        public static final float WILD_TAKEOFF_MAX_ENERGY_RATIO = 0.35f;
        public static final float WILD_LAND_ENERGY_RATIO = 0.7f;
        public static final int AIR_TASK_GRACE_TICKS = 40;
        public static final double OWNER_TAKEOFF_DISTANCE = 12.0;
        public static final double OWNER_AIRBORNE_HEIGHT = 5.0;
        public static final double OWNER_LAND_DISTANCE = 6.0;
        public static final double OWNER_FAR_DISTANCE = 24.0;
        public static final double OWNER_TRAIL_DISTANCE = 5.0;
        public static final double OWNER_LANDING_OFFSET = 2.5;
        public static final double CHASE_TAKEOFF_DISTANCE = 8.0;
        public static final double CHASE_LAND_DISTANCE = 3.5;
        public static final double CHASE_SWOOP_DISTANCE = 10.0;
        public static final double CHASE_LANDING_OFFSET = 1.5;
        public static final double TARGET_ABOVE_HEIGHT = 3.0;
        public static final double FLEE_DISTANCE = 18.0;
        public static final double FLEE_ALTITUDE = 10.0;
        public static final double APPROACH_ALTITUDE = 6.0;
        public static final double URGENT_SPEED_MODIFIER = 1.4;
        public static final double OWNER_TELEPORT_DISTANCE = 48.0;
        public static final double KO_FALL_SPEED_LIMIT = 0.7;
        public static final int WATER_SCAN_DEPTH = 8;
        public static final double WATER_CLEARANCE = 0.35;
        public static final double WATER_LEVEL_OUT = 0.22;
        public static final double WATER_RISE_SPEED = 0.3;
        public static final double WATER_LOOK_AHEAD = 3.0;
        public static final double WATER_SKIM_HEIGHT = 0.6;
        public static final double WATER_CATCH_HEIGHT = 0.8;
        public static final double WATER_STEP_HEIGHT = 1.05;
        public static final double EXHAUSTED_SKIM_SPEED = 0.6;
    }

    public static class Condor {
        public static final float TALON_ENERGY = 40f;
        public static final int TALON_COOLDOWN_TICKS = 200;
        public static final int TALON_MISS_COOLDOWN_TICKS = 30;
        public static final int TALON_GRAB_TICKS = 20;
        public static final int TALON_CATCH_TICK = 10;
        public static final int TALON_DROP_TICKS = 15;
        public static final double TALON_REACH_RADIUS = 2.4;
        public static final double TALON_REACH_AHEAD = 0.6;
        public static final double TALON_REACH_BELOW = 4.0;
        public static final double TALON_REACH_ABOVE = 0.6;
        public static final double TALON_CATCH_TOLERANCE = 1.6;
        public static final double TALON_HOLD_AHEAD = 0.25;
        public static final double TALON_HOLD_GRIP = 0.2;
        public static final double PREY_MAX_WIDTH = 1.6;
        public static final double PREY_MAX_HEIGHT = 2.0;
        public static final double PREY_MAX_VOLUME = 3.0;
        public static final int ENEMY_MAX_CARRY_TICKS = 300;
        public static final double CARRY_SPEED_FACTOR = 0.75;
        public static final float EXHAUSTED_MARGIN = 0.5f;
        public static final float CARRY_ENERGY_PER_TICK = 0.25f;
        public static final int SOFT_LANDING_MAX_TICKS = 200;

        public static final float WIND_ENERGY = 35f;
        public static final int WIND_COOLDOWN_TICKS = 160;
        public static final int WIND_TICKS = 36;
        public static final int WIND_FIRST_PULSE = 14;
        public static final int WIND_SECOND_PULSE = 24;
        public static final double WIND_RADIUS = 6.5;
        public static final double WIND_PUSH = 1.5;
        public static final double WIND_PUSH_SECOND = 0.9;
        public static final double WIND_LIFT = 0.35;

        public static final int DIVE_KILLS_REQUIRED = 5;
        public static final int DIVE_COOLDOWN_TICKS = 900;
        public static final double DIVE_MIN_HEIGHT = 6.0;
        public static final int DIVE_WINDUP_TICKS = 9;
        public static final int DIVE_MAX_TICKS = 100;
        public static final int DIVE_IMPACT_TICKS = 24;
        public static final double DIVE_SPEED_START = 0.75;
        public static final double DIVE_SPEED_MAX = 2.4;
        public static final double DIVE_ACCELERATION = 0.11;
        public static final float DIVE_MIN_PITCH = 38f;
        public static final float DIVE_DAMAGE_MIN = 1.2f;
        public static final float DIVE_DAMAGE_MAX = 4.0f;
        public static final float DIVE_DAMAGE_PER_BLOCK = 0.1f;
        public static final double DIVE_RADIUS_MIN = 3.0;
        public static final double DIVE_RADIUS_MAX = 6.5;
        public static final double DIVE_RADIUS_PER_BLOCK = 0.12;
        public static final double DIVE_LIFT = 0.85;
        public static final double DIVE_PUSH = 1.1;
    }

    public static class Slide {
        public static final float ENERGY = 12f;
        public static final int COOLDOWN_TICKS = 16;
        public static final int MIN_TICKS = 7;
        public static final double MIN_ENTRY_RATIO = 0.30;
        public static final double SPRINT_BOOST_RATIO = 0.30;
        public static final double WALK_BOOST_RATIO = 0.12;
        public static final double MAX_SPEED_RATIO = 1.25;
        public static final double ICE_MAX_SPEED_BONUS = 1.15;
        public static final double EXIT_SPEED_RATIO = 0.22;
        public static final double GROUND_DRAG = 0.965;
        public static final double SLICK_DRAG = 0.990;
        public static final double AIR_DRAG = 0.990;
        public static final double DOWNHILL_GAIN = 0.06;
        public static final double UPHILL_LOSS = 0.07;
        public static final float STEER_DEGREES = 3.4f;
        public static final double ICE_STEER_GRIP = 0.40;
        public static final double HOP_LIFT = 0.50;
        public static final double HOP_CARRY = 1.02;
        public static final int HANDOFF_TICKS = 14;
        public static final double SHOVE_POWER = 0.65;
        public static final float FOV_GAIN = 0.08f;
    }


    public static class ColossalSquid {
        public static final float COMBO_STRIKE_ENERGY = 10f;
        public static final int TURN_TICKS = 26;
        public static final int TURN_TO_SWIM_TICKS = 44;
        public static final int TURN_BACK_MOVE_GRACE_TICKS = 6;
        public static final int TURN_BACK_IDLE_TICKS = 60;

        public static final float GRAB_ENERGY = 60f;
        public static final int GRAB_COOLDOWN_TICKS = 1000;
        public static final int WILD_GRAB_COOLDOWN_TICKS = 240;
        public static final float GRAB_HOLD_DAMAGE_RATIO = 0.5f;
        public static final float GRAB_FACING_RATE = 0.16f;
        public static final float GRAB_FACING_MAX_STEP = 9f;
        public static final int GRAB_PREPARE_MAX_TICKS = 320;
        public static final int WILD_REEL_BASE_TICKS = 24;
        public static final double WILD_REEL_TICKS_PER_BLOCK = 4.0;
        public static final int WILD_REEL_MIN_TICKS = 50;
        public static final int WILD_REEL_MAX_TICKS = 110;
        public static final int NIBBLE_TICKS = 20;
        public static final int NIBBLE_BITE_INTERVAL = 5;
        public static final float NIBBLE_BITE_DAMAGE = 1.0f;
        public static final float NIBBLE_ESCAPE_PROGRESS = 0.85f;
        public static final double STRUGGLE_SEARCH_RADIUS = 48.0;
        public static final double LIGHT_LURE_RANGE = 48.0;
        public static final double SILENT_LIGHT_LURE_RANGE = 12.0;
        public static final double DECOY_LURE_RANGE = 80.0;
        public static final double SUBMARINE_DETECT_RANGE = 28.0;
        public static final double SUBMARINE_TURN_RANGE = 17.0;
        public static final double SUBMARINE_SEIZE_REACH = 5.0;
        public static final int SUBMARINE_LUNGE_MAX_TICKS = 200;
        public static final int SUBMARINE_SEIZE_TICKS = 40;
        public static final int SUBMARINE_STRIKE_TICK = 13;
        public static final int SUBMARINE_SECOND_STRIKE_TICK = 26;
        public static final int SUBMARINE_SHAKE_TICKS = 100;
        public static final int SUBMARINE_FINALE_TICKS = 64;
        public static final int SUBMARINE_FINALE_STRIKE_TICK = 32;
        public static final int SUBMARINE_THROW_TICK = 51;
        public static final int SUBMARINE_THRASH_PERIOD = 25;
        public static final float SUBMARINE_THRASH_DEGREES = 24f;
        public static final int SUBMARINE_DAMAGE_INTERVAL = 20;
        public static final int SUBMARINE_GROWL_INTERVAL = 33;
        public static final float SUBMARINE_DAMAGE_RATIO = 0.024f;
        public static final float SUBMARINE_STRIKE_DAMAGE_RATIO = 0.08f;
        public static final float SUBMARINE_THROW_DAMAGE_RATIO = 0.12f;
        public static final double SUBMARINE_DIVE_STEP = 14.0;
        public static final int SUBMARINE_COOLDOWN_TICKS = 2400;
        public static final int SUBMARINE_ABANDON_COOLDOWN_TICKS = 600;
        public static final float STEAM_DAMAGE_RATIO = 0.15f;
        public static final int STEAM_FLEE_TICKS = 120;
        public static final double STEAM_RECOIL = 0.9;

        public static final float MAELSTROM_ENERGY = 70f;
        public static final int MAELSTROM_TICKS = 60;
        public static final int MAELSTROM_FIRST_PULSE = 14;
        public static final int MAELSTROM_LAST_PULSE = 52;
        public static final int MAELSTROM_PULSE_INTERVAL = 8;
        public static final double MAELSTROM_RADIUS = 6.5;
        public static final float MAELSTROM_DAMAGE_RATIO = 0.3f;
        public static final double MAELSTROM_KNOCKBACK = 1.1;
        public static final int GRAB_PREPARE_TICKS = 13;
        public static final int GRAB_LUNGE_TICKS = 10;
        public static final int GRAB_CATCH_TICK = 7;
        public static final int GRAB_PULL_TICKS = 12;
        public static final int GRAB_PULL_MIN_TICKS = 14;
        public static final int GRAB_PULL_MAX_TICKS = 90;
        public static final double GRAB_PULL_TICKS_PER_BLOCK = 3.5;
        public static final int GRAB_RELEASE_TICKS = 10;
        public static final int GRAB_MISS_TICKS = 12;
        public static final int GRAB_STRIKE_TICKS = 15;
        public static final double GRAB_RANGE = 18.0;
        public static final double GRAB_AIM_RANGE_SLACK = 1.25;
        public static final int GRAB_AIM_MAX_TICKS = 200;
        public static final int GRAB_WHIFF_COOLDOWN_TICKS = 20;
        public static final double GRAB_CONE_DOT = 0.55;
        public static final double GRAB_HOLD_FORWARD = 4.2;
        public static final double GRAB_HOLD_HEIGHT = 0.15;
        public static final int GRAB_ENTITY_RELEASE_TICKS = 400;
        public static final int GRAB_START_TIMEOUT = 140;
        public static final int GRAB_MAX_TIMEOUT = 320;
        public static final int GRAB_STRUGGLE_REDUCTION = 14;
        public static final float GRAB_HEAL_TARGET_RATIO = 0.06f;
        public static final float GRAB_HEAL_SELF_CAP_RATIO = 0.05f;

        public static final int INK_KILLS_REQUIRED = 5;
        public static final int INK_COOLDOWN_TICKS = 1200;
        public static final float INK_ENERGY = 100f;
        public static final int INK_ANIMATION_TICKS = 47;
        public static final int INK_BURST_TICK = 19;
        public static final double INK_RADIUS = 16.0;
        public static final int INK_BLIND_TICKS = 120;
        public static final int INK_SPEED_TICKS = 160;
        public static final double INK_SPEED_BONUS = 0.8;
        public static final long INK_DURATION_MS = (INK_ANIMATION_TICKS + INK_SPEED_TICKS) * 50L;
    }

    public static class Mole {
        public static final int COMBO_TIME_MAX = 16;
        public static final int COMBO_TIME_TO_HIT = 10;
        public static final int FINISHER_TIME_MAX = 20;
        public static final int FINISHER_TIME_TO_HIT = 14;
        public static final double COMBO_WIDTH = 1.3;
        public static final double COMBO_HEIGHT = 1.0;
        public static final double COMBO_REACH = 0.8;
        public static final float COMBO_KNOCKBACK = 0.2f;
        public static final float FINISHER_KNOCKBACK = 0.55f;
        public static final double MELEE_REACH = 0.9;

        public static final float TOSS_ENERGY = 18f;
        public static final int TOSS_COOLDOWN_TICKS = 80;
        public static final long TOSS_CHARGE_MIN_MS = 250L;
        public static final long TOSS_CHARGE_MAX_MS = 1200L;
        public static final int TOSS_CHARGE_MIN_TICKS = 4;
        public static final double TOSS_SPEED_MIN = 0.7;
        public static final double TOSS_SPEED_MAX = 1.55;
        public static final double TOSS_GRAVITY = 0.06;
        public static final double TOSS_DRAG = 0.99;
        public static final int TOSS_MAX_FLIGHT_TICKS = 60;
        public static final int TOSS_BLOCKS_MIN = 3;
        public static final int TOSS_BLOCKS_MAX = 8;
        public static final float TOSS_MAX_HARDNESS = 5.0f;
        public static final float TOSS_DRILL_BASE_TICKS = 3f;
        public static final float TOSS_DRILL_TICKS_PER_HARDNESS = 5.5f;
        public static final int TOSS_SOFT_TICKS = 8;
        public static final int TOSS_MEDIUM_TICKS = 16;
        public static final int TOSS_DRILL_MAX_TICKS = 220;
        public static final int TOSS_LATCH_TICKS = 40;
        public static final int TOSS_SCRATCH_INTERVAL = 8;
        public static final float TOSS_IMPACT_DAMAGE_MIN = 0.35f;
        public static final float TOSS_IMPACT_DAMAGE_MAX = 0.7f;
        public static final float TOSS_SCRATCH_DAMAGE = 0.1f;
        public static final int TOSS_RETURN_MIN_TICKS = 10;
        public static final int TOSS_RETURN_MAX_TICKS = 28;
        public static final double TOSS_RETURN_LEASH = 64.0;
        public static final int TOSS_BONK_TICKS = 14;

        public static final int MOUNDS_DURATION_TICKS = 160;
        public static final long MOUNDS_DURATION_MS = MOUNDS_DURATION_TICKS * 50L;
        public static final double MOUNDS_RADIUS = 10.0;
        public static final int MOUNDS_DIVE_TICKS = 9;
        public static final double MOUNDS_DIVE_DISTANCE = 1.8;
        public static final double MOUNDS_TUNNEL_SPEED = 0.8;
        public static final int MOUNDS_MAX_CHASE_TICKS = 40;
        public static final int MOUNDS_SURFACE_TICKS = 10;
        public static final int MOUNDS_IDLE_END_TICKS = 30;
        public static final float MOUNDS_DAMAGE = 0.55f;
        public static final double MOUNDS_LAUNCH = 0.48;
        public static final int MOUNDS_SLOW_TICKS = 40;
        public static final int MOUND_LIFETIME_TICKS = 60;
    }

    public static class Sloth {
        public static final int COMBO_TIME_MAX = 16;
        public static final int COMBO_TIME_TO_HIT = 8;
        public static final int FINISHER_TIME_MAX = 15;
        public static final int FINISHER_TIME_TO_HIT = 7;
        public static final double COMBO_WIDTH = 1.6;
        public static final double COMBO_HEIGHT = 1.4;
        public static final double COMBO_REACH = 0.9;
        public static final float COMBO_KNOCKBACK = 0.25f;
        public static final float FINISHER_KNOCKBACK = 0.6f;
        public static final double MELEE_REACH = 1.1;

        public static final float MOSS_ENERGY = 25f;
        public static final int MOSS_COOLDOWN_TICKS = 400;
        public static final int MOSS_THROW_TICKS = 28;
        public static final int MOSS_GRAB_TICK = 9;
        public static final int MOSS_RELEASE_TICK = 18;
        public static final double MOSS_AIM_RANGE = 24.0;
        public static final double MOSS_GRAVITY = 0.05;
        public static final double MOSS_LOB_HEIGHT = 2.2;
        public static final int MOSS_FLIGHT_MIN_TICKS = 9;
        public static final int MOSS_FLIGHT_MAX_TICKS = 30;
        public static final double MOSS_BURST_RADIUS = 2.6;
        public static final int MOSS_ENTANGLE_TICKS = 80;
        public static final int MOSS_SLOW_AMPLIFIER = 5;
        public static final int MOSS_BOSS_SLOW_AMPLIFIER = 1;
        public static final int MOSS_MAX_LIFE_TICKS = 120;
        public static final int MOSS_RELOAD_TICKS = 30;
        public static final int MOSS_RELOAD_SOUND_INTERVAL = 9;
        public static final int MOSS_REFUSE_TICKS = 24;

        public static final int REWIND_HITS_REQUIRED = 5;
        public static final float REWIND_ENERGY = 0f;
        public static final int REWIND_COOLDOWN_TICKS = 40;
        public static final int REWIND_TRACE_TICKS = 18;
        public static final int REWIND_DRAW_TICKS = 34;
        public static final int REWIND_STRIKE_TICKS = 20;
        public static final long REWIND_DURATION_MS = (REWIND_DRAW_TICKS + REWIND_STRIKE_TICKS) * 50L;
        public static final double REWIND_DIAL_RADIUS = 5.0;
        public static final double REWIND_DIAL_REACH_DOWN = 3.0;
        public static final double REWIND_DIAL_REACH_UP = 6.0;
        public static final int REWIND_HISTORY_TICKS = 200;
        public static final int REWIND_REPLAY_TICKS = 60;
        public static final int REWIND_SELF_REPLAY_TICKS = 110;
        public static final double REWIND_TRACK_RADIUS = 40.0;
    }

    public static class Chameleon {
        public static final double WATCH_RADIUS = 7.0;
        public static final double WATCH_RADIUS_LONG_TONGUE = 10.0;
        public static final int WATCH_SCAN_INTERVAL_TICKS = 5;
        public static final int WATCH_ALERT_TICKS = 30;
        public static final double WATCH_BLIND_DOT = -0.1736;

        public static final double TONGUE_RANGE = 20.0;
        public static final double TONGUE_RANGE_LONG_TONGUE = 22.0;
        public static final float TONGUE_DAMAGE_RATIO = 0.5f;
        public static final float SHOT_PERCH_THRESHOLD = 0.5f;
        public static final float TONGUE_ENERGY = 35f;
        public static final int TONGUE_COOLDOWN_TICKS = 30;
        public static final double TONGUE_EXTEND_SPEED = 5.0;
        public static final int TONGUE_EXTEND_MAX_TICKS = 6;
        public static final double TONGUE_RETRACT_SPEED = 2.4;
        public static final int TONGUE_RETRACT_MAX_TICKS = 12;
        public static final int TONGUE_IMPACT_HOLD_TICKS = 2;
        public static final long TONGUE_HOLD_RELEASE_MS = 280L;
        public static final double TONGUE_ITEM_PICK_RADIUS = 0.45;
        public static final double TONGUE_ENTITY_PICK_RADIUS = 0.3;
        public static final int TONGUE_SHOT_TICKS = 9;
        public static final int SHOT_WINDUP_TICKS = 3;
        public static final int TONGUE_CATCH_TICKS = 10;
        public static final int TONGUE_PERCH_RETURN_DELAY = 10;

        public static final int VINE_MAX_TICKS = 600;
        public static final float VINE_ENERGY_PER_TICK = 0.45f;
        public static final double VINE_MIN_LENGTH = 2.0;
        public static final double VINE_REEL_SPEED = 0.18;
        public static final double VINE_RELEASE_SLACK = 6.0;
        public static final double VINE_DAMPING = 1.0;
        public static final double VINE_AIR_KEEP = 0.945;
        public static final double VINE_RELEASE_AIR_KEEP = 0.93;
        public static final int VINE_RELEASE_GRACE_TICKS = 10;
        public static final double VINE_PUMP = 0.016;
        public static final double VINE_MAX_SPEED = 1.8;
        public static final double AIR_FRICTION = 0.91;
        public static final double VINE_HARD_SLACK = 0.3;
        public static final double VINE_LAUNCH_LIFT = 0.32;
        public static final double VINE_LAUNCH_SPEED_REFERENCE = 0.8;
        public static final double VINE_LAUNCH_MIN_LIFT_SHARE = 0.35;
        public static final double VINE_LAUNCH_VERTICAL_KEEP = 1.15;
        public static final double VINE_LAUNCH_MIN_VERTICAL = -0.25;
        public static final int VINE_PREDICTION_TIMEOUT_TICKS = 10;

        public static final float MIMICRY_ENERGY = 100f;
        public static final int MIMICRY_COOLDOWN_TICKS = 1800;
        public static final int MIMICRY_DURATION_TICKS = 400;
        public static final int MIMICRY_SLOW_FADE_BONUS_TICKS = 100;
        public static final int MIMICRY_CAST_TICKS = 20;
        public static final int MIMICRY_FADE_TICKS = 20;
        public static final long MIMICRY_DURATION_MS = MIMICRY_DURATION_TICKS * 50L;
    }

    public static class Tarantula {
        public static final double WEB_RANGE = 32.0;
        public static final float WEB_ENERGY = 30f;
        public static final int WEB_COOLDOWN_TICKS = 8;
        public static final int EAT_TICKS = 22;
        public static final int EAT_SOUND_INTERVAL = 6;
        public static final int SELECT_FLASH_MS = 300;
        public static final int SELECT_ANIMATION_TICKS = 12;
        public static final int WEB_SLOWNESS_TICKS = 60;
        public static final int WEB_SLOWNESS_AMPLIFIER = 1;
        public static final int WEB_WINDUP_TICKS = 4;
        public static final int WEB_SHOT_TICKS = 14;
        public static final double WEB_EXTEND_SPEED = 5.0;
        public static final int WEB_EXTEND_MAX_TICKS = 9;
        public static final int REFUSE_TICKS = 18;
        public static final double WEB_RETRACT_SPEED = 3.0;
        public static final int WEB_RETRACT_MAX_TICKS = 8;
        public static final int WEB_IMPACT_HOLD_TICKS = 2;
        public static final double WEB_ENTITY_PICK_RADIUS = 0.35;
        public static final double WEB_ITEM_PICK_RADIUS = 0.45;
        public static final long WEB_TAP_MS = 280L;

        public static final int ANCHOR_MAX_TICKS = 600;
        public static final float ANCHOR_ENERGY_PER_TICK = 0.35f;
        public static final double ANCHOR_RELEASE_SLACK = 6.0;
        public static final double ROPE_MIN_LENGTH = 1.2;
        public static final double ROPE_HARD_SLACK = 0.3;
        public static final double ROPE_AIR_KEEP = 0.95;
        public static final double AIR_FRICTION = 0.91;

        public static final double REEL_PULL = 0.075;
        public static final double REEL_MAX_SPEED = 0.85;
        public static final int REEL_RAMP_TICKS = 25;
        public static final double REEL_SLOW_DISTANCE = 4.0;
        public static final double REEL_MIN_APPROACH = 0.35;
        public static final double REEL_LATERAL_KEEP = 0.97;
        public static final double REEL_GRAVITY_SHARE = 0.7;
        public static final double REEL_ARRIVE_DISTANCE = 1.3;
        public static final double REEL_HOLD_GAIN = 0.12;
        public static final double REEL_HOLD_DAMPING = 0.75;
        public static final double DETACH_HOP_DISTANCE = 2.5;
        public static final double DETACH_HOP_LIFT = 0.42;
        public static final double DETACH_HOP_PUSH = 0.18;
        public static final int PREDICTION_TIMEOUT_TICKS = 10;

        public static final double COCOON_SIZE_PER_LAYER = 0.34;
        public static final int COCOON_MIN_LAYERS = 1;
        public static final int COCOON_MAX_LAYERS = 12;
        public static final int COCOON_LOCK_TICKS = 100;
        public static final int COCOON_DECAY_DELAY = 100;
        public static final int COCOON_DECAY_INTERVAL = 30;
        public static final double COCOON_MAX_SLOW = 0.75;
        public static final int STRONG_SILK_TIME_FACTOR = 2;
        public static final float STRONG_SILK_DRAIN_FACTOR = 0.5f;

        public static final int HAIR_HITS_REQUIRED = 6;
        public static final int HAIR_COOLDOWN_TICKS = 700;
        public static final int HAIR_TICKS = 52;
        public static final int[] HAIR_BURST_TICKS = {11, 18, 24, 31};
        public static final int[] HAIR_BURST_COUNTS = {10, 10, 12, 26};
        public static final double HAIR_FORWARD = 3.5;
        public static final double HAIR_SPREAD = 6.0;
        public static final int HAIR_FLIGHT_MIN_TICKS = 24;
        public static final int HAIR_FLIGHT_MAX_TICKS = 40;
        public static final double HAIR_GRAVITY = 0.035;
        public static final double HAIR_TERMINAL_FALL = 0.3;
        public static final double HAIR_FLUTTER = 0.035;
        public static final int HAIR_LIFETIME_TICKS = 90;
        public static final float HAIR_DAMAGE = 1.0f;
        public static final int HAIR_MAX_HITS_PER_TARGET = 8;
        public static final int HAIR_ITCH_TICKS = 100;
    }

    public static class Giraffe {
        public static final double BLESSING_AIM_RANGE = 24.0;
        public static final double BLESSING_AIM_TOLERANCE = 1.5;
        public static final double BLESSING_MIN_AIM_DISTANCE = 1.5;
        public static final float BLESSING_START_ENERGY = 15f;
        public static final float BLESSING_ENERGY_PER_SECOND = 30f;
        public static final int BLESSING_MAX_TICKS = 60;
        public static final int BLESSING_PULSE_TICKS = 5;
        public static final int BLESSING_COOLDOWN_TICKS = 100;
        public static final float BLESSING_HEAL_PER_SECOND = 4f;
        public static final float BLESSING_VITAL_PER_SECOND = 15f;
        public static final int BLESSING_RESISTANCE_TICKS = 60;
        public static final int BLESSING_RESISTANCE_AMPLIFIER = 1;

        public static final int SENTINEL_BLESSINGS_REQUIRED = 5;
        public static final int SENTINEL_COOLDOWN_TICKS = 1200;
        public static final float SENTINEL_ENERGY = 100f;
        public static final int SENTINEL_CAST_TICKS = 40;
        public static final int SENTINEL_IMPACT_TICK = 26;
        public static final int SENTINEL_DURATION_TICKS = 240;
        public static final long SENTINEL_DURATION_MS = (SENTINEL_CAST_TICKS - SENTINEL_IMPACT_TICK + SENTINEL_DURATION_TICKS) * 50L;
        public static final double SENTINEL_RADIUS = 16.0;
        public static final double SENTINEL_BREAK_DISTANCE = 24.0;
        public static final float SENTINEL_HEAL_PER_SECOND = 2f;
        public static final int SENTINEL_HEAL_INTERVAL = 10;
        public static final float SENTINEL_DAMAGE_REDUCTION = 0.35f;
        public static final int SENTINEL_SCAN_INTERVAL = 10;
        public static final int SENTINEL_MAX_LINKS = 24;

        public static final double AUTO_HEAL_RANGE = 20.0;
        public static final float AUTO_BLESS_THRESHOLD = 0.6f;
        public static final float AUTO_SENTINEL_GROUP_THRESHOLD = 0.6f;
        public static final float AUTO_SENTINEL_SINGLE_THRESHOLD = 0.35f;
        public static final int AUTO_SENTINEL_COOLDOWN_TICKS = 1200;

        public static final double HERD_FLEE_RADIUS = 20.0;
        public static final int HERD_FLEE_TICKS = 160;
    }

    public static class Whale {
        public static final int COMBO_TIME_MAX = 30;
        public static final int COMBO_HIT_TICK_1 = 24;
        public static final int COMBO_HIT_TICK_2 = 22;
        public static final int COMBO_HIT_TICK_3 = 20;
        public static final double COMBO_WIDTH = 5.0;
        public static final double COMBO_HEIGHT = 4.0;
        public static final double COMBO_REACH = 3.5;
        public static final float COMBO_KNOCKBACK = 1.6f;
        public static final float COMBO_FINISHER_KNOCKBACK = 2.6f;

        public static final int SIPHON_MAX_TICKS = 120;
        public static final int SIPHON_OPEN_TICKS = 32;
        public static final int SIPHON_GULP_TICKS = 12;
        public static final double SIPHON_RADIUS = 3.0;
        public static final double SIPHON_SWALLOW_DISTANCE = 1.3;
        public static final double SIPHON_PULL_MIN = 0.08;
        public static final double SIPHON_PULL_MAX = 0.34;
        public static final float SIPHON_SPEED_FACTOR = 0.3f;
        public static final float SIPHON_ENERGY = 8f;
        public static final int SIPHON_COOLDOWN_TICKS = 100;
        public static final int SIPHON_EMPTY_COOLDOWN_TICKS = 40;

        public static final int VOYAGE_COOLDOWN_TICKS = 2400;
        public static final double VOYAGE_ACCELERATION = 0.012;
        public static final float VOYAGE_TURN_DEGREES = 3.5f;
        public static final double VOYAGE_WAYPOINT_RADIUS = 12.0;
        public static final double VOYAGE_ARRIVE_RADIUS = 8.0;
        public static final double VOYAGE_SLOWDOWN_DISTANCE = 28.0;
        public static final double VOYAGE_DANGER_RADIUS = 18.0;
        public static final int VOYAGE_STUCK_WINDOW_TICKS = 80;
        public static final double VOYAGE_STUCK_PROGRESS = 2.5;
        public static final int VOYAGE_MAX_REPLANS = 5;
        public static final int VOYAGE_STRANDED_TICKS = 60;
        public static final int VOYAGE_CHART_REUSE_TICKS = 100;
        public static final int VOYAGE_REFINE_RADIUS = 8;
        public static final double VOYAGE_CHART_REUSE_DISTANCE = 48.0;
        public static final float VOYAGE_LOW_AIR_FRACTION = 0.6f;
    }

    public static class KomodoDragon {
        public static final int COMBO_TIME_MAX = 18;
        public static final int COMBO_TIME_TO_HIT = 10;
        public static final int SLAM_TIME_MAX = 30;
        public static final int SLAM_TIME_TO_HIT = 16;
        public static final int SLAM_RECOVERY = 10;
        public static final double COMBO_WIDTH = 3.0;
        public static final double COMBO_HEIGHT = 3.0;
        public static final double COMBO_REACH = 1.8;
        public static final float COMBO_KNOCKBACK = 0.6f;
        public static final float SLAM_KNOCKBACK = 2.2f;
        public static final int BITE_POISON_TICKS = 100;
        public static final int BITE_POISON_AMPLIFIER = 0;

        public static final int ACID_MAX_STOCK = 3;
        public static final int ACID_REGEN_TICKS = 100;
        public static final float ACID_ENERGY = 12f;
        public static final int ACID_CADENCE_TICKS = 14;
        public static final int ACID_CADENCE_SLACK_TICKS = 2;
        public static final int ACID_RELEASE_TICKS = 6;
        public static final int ACID_SPIT_ANIMATION_TICKS = 14;
        public static final double ACID_SPEED = 0.85;
        public static final double ACID_UPWARD_BOOST = 0.18;
        public static final double ACID_GRAVITY = 0.07;
        public static final int ACID_LIFETIME_TICKS = 60;
        public static final float ACID_HIT_DAMAGE = 3f;
        public static final int ACID_HIT_POISON_TICKS = 80;
        public static final int ACID_HIT_POISON_AMPLIFIER = 1;

        public static final float POOL_RADIUS = 1.8f;
        public static final int POOL_DURATION_TICKS = 120;
        public static final int POOL_TICK_INTERVAL = 10;
        public static final int POOL_POISON_TICKS = 60;
        public static final int POOL_POISON_AMPLIFIER = 0;

        public static final double GAZE_RANGE = 40.0;
        public static final double GAZE_BREAK_RANGE = 56.0;
        public static final double GAZE_PICK_INFLATE = 1.2;
        public static final float GAZE_NECK_SHARE = 0.45f;
        public static final float GAZE_MAX_NECK_YAW = 35f;
        public static final float GAZE_MAX_HEAD_YAW = 40f;
        public static final float GAZE_MAX_HEAD_PITCH = 35f;
        public static final double GAZE_AIM_LEAD = 0.6;

        public static final int ERUPTION_KILLS_REQUIRED = 5;
        public static final int ERUPTION_COOLDOWN_TICKS = 1100;
        public static final int ERUPTION_TICKS = 96;
        public static final int ERUPTION_LOCK_TICKS = 46;
        public static final int[] ERUPTION_HEAVE_TICKS = {12, 17, 23, 28};
        public static final int ERUPTION_BALLS_PER_HEAVE = 2;
        public static final double ERUPTION_SKY_SPEED = 1.45;
        public static final int ERUPTION_SKY_TICKS = 16;
        public static final int ERUPTION_IMPACT_TICK = 36;
        public static final double ERUPTION_IMPACT_RADIUS = 5.0;
        public static final float ERUPTION_IMPACT_DAMAGE = 0.9f;
        public static final double ERUPTION_IMPACT_LIFT = 0.75;
        public static final double ERUPTION_IMPACT_PUSH = 0.6;
        public static final int ERUPTION_RAIN_START = 40;
        public static final int ERUPTION_RAIN_INTERVAL = 2;
        public static final int ERUPTION_RAIN_BALLS = 26;
        public static final double ERUPTION_RAIN_MIN_RADIUS = 2.5;
        public static final double ERUPTION_RAIN_MAX_RADIUS = 11.0;
        public static final double ERUPTION_RAIN_HEIGHT = 16.0;
        public static final double ERUPTION_RAIN_SPEED = 0.55;
        public static final int ERUPTION_RAIN_POOL_ONE_IN = 2;
        public static final long ERUPTION_DURATION_MS = ERUPTION_TICKS * 50L;
    }

    public static class Rhinoceros {
        public static final int THUNDER_KILLS_REQUIRED = 5;
        public static final int THUNDER_COOLDOWN_TICKS = 1200;
        public static final int THUNDER_TICKS = 52;
        public static final int THUNDER_IMPACT_TICK = 22;
        public static final long THUNDER_DURATION_MS = 2600L;
        public static final int THUNDER_ROWS = 16;
        public static final int THUNDER_ROW_DELAY = 2;
        public static final double THUNDER_START = 2.4;
        public static final double THUNDER_HALF_WIDTH_START = 1.4;
        public static final double THUNDER_HALF_WIDTH_END = 4.0;
        public static final float THUNDER_DAMAGE = 1.6f;
        public static final double THUNDER_LIFT = 1.0;
        public static final double THUNDER_PUSH = 0.55;

        public static final int COMBO_TIME_MAX = 22;
        public static final int COMBO_TIME_TO_HIT = 14;
        public static final int GORE_TIME_MAX = 26;
        public static final int GORE_TIME_TO_HIT = 13;
        public static final int GORE_RECOVERY = 10;
        public static final double COMBO_WIDTH = 3.4;
        public static final double COMBO_HEIGHT = 3.2;
        public static final double COMBO_REACH = 2.2;
        public static final float COMBO_KNOCKBACK = 0.9f;
        public static final float GORE_KNOCKBACK = 1.3f;
        public static final float GORE_DAMAGE_BONUS = 0.35f;
        public static final double MELEE_REACH = 3.1;

        public static final float CHARGE_ENERGY = 90f;
        public static final float CHARGE_ENERGY_PER_TICK = 1.5f;
        public static final int CHARGE_COOLDOWN_TICKS = 160;
        public static final int CHARGE_MIN_TICKS = 20;
        public static final int CHARGE_FULL_TICKS = 100;
        public static final float CHARGE_PAW_GLIDE = 0.82f;
        public static final float CHARGE_PAW_INTERVAL_SLOW = 18f;
        public static final float CHARGE_PAW_INTERVAL_FAST = 11f;
        public static final float CHARGE_PAW_RATE_SLOW = 0.8f;
        public static final float CHARGE_PAW_RATE_FAST = 1.35f;
        public static final float CHARGE_PAW_TURN_SPEED = 0.14f;

        public static final float CHARGE_SPEED_RATIO_MIN = 0.55f;
        public static final float CHARGE_SPEED_RATIO_FULL = 1.18f;
        public static final float CHARGE_LAUNCH_RATIO = 0.42f;
        public static final float CHARGE_FLOOR_RATIO = 0.25f;
        public static final float CHARGE_ACCEL_TICKS = 28f;
        public static final float CHARGE_BRAKE_GLIDE = 0.9f;
        public static final float CHARGE_HIT_SLOWDOWN = 0.94f;
        public static final float CHARGE_COLLISION_SLOWDOWN = 0.96f;
        public static final float CHARGE_TURN_SPEED = 0.05f;
        public static final float CHARGE_TURN_DEGREES_SLOW = 2.6f;
        public static final float CHARGE_TURN_DEGREES_FULL = 1.2f;

        public static final double CHARGE_SPEED_MEMORY = 0.8;
        public static final double CHARGE_CRASH_MIN_SPEED = 0.12;
        public static final int CHARGE_STUCK_GRACE_TICKS = 8;
        public static final double CHARGE_STUCK_SPEED = 0.03;
        public static final int CHARGE_STUCK_TICKS = 12;
        public static final int CHARGE_FLOAT_TICKS = 4;

        public static final double CHARGE_HIT_MIN_SPEED = 0.12;
        public static final float CHARGE_DAMAGE_MIN = 1.0f;
        public static final float CHARGE_DAMAGE_MAX = 2.2f;
        public static final double CHARGE_TOSS_FORWARD = 0.95;
        public static final double CHARGE_TOSS_LIFT = 0.72;
        public static final double CHARGE_TOSS_SIDE = 0.55;
        public static final double CHARGE_ALLY_NUDGE = 0.45;
        public static final float CHARGE_HEAVY_SCALE = 13f;
        public static final float CHARGE_HEAVY_VOLUME = 3.7f;
        public static final double CHARGE_HEAVY_PUSH = 1.1;

        public static final int IMPACT_TICKS = 22;
        public static final int IMPACT_TOSS_TICK = 6;
        public static final double IMPACT_LIFT = 0.45;
        public static final int STUN_TICKS = 40;
        public static final int CRASH_RECOIL_TICKS = 7;
        public static final float CRASH_RECOIL_SPEED = 0.34f;
    }

    public static class Vulture {
        public static final int COMBO_TIME_MAX = 13;
        public static final int COMBO_TIME_TO_HIT = 7;
        public static final int FINISHER_TIME_MAX = 16;
        public static final int FINISHER_TIME_TO_HIT = 9;
        public static final double COMBO_WIDTH = 2.0;
        public static final double COMBO_HEIGHT = 1.8;
        public static final double COMBO_REACH = 1.0;
        public static final float COMBO_KNOCKBACK = 0.3f;
        public static final float FINISHER_KNOCKBACK = 0.8f;
        public static final double MELEE_REACH = 1.6;

        public static final float GUST_ENERGY = 18f;
        public static final int GUST_COOLDOWN_TICKS = 50;
        public static final int GUST_IMPACT_TICK = 9;
        public static final int GUST_TICKS = 20;
        public static final double GUST_RANGE = 6.0;
        public static final double GUST_CONE_COS = 0.45;
        public static final double GUST_PUSH_FAR = 0.45;
        public static final double GUST_PUSH_NEAR = 0.95;
        public static final double GUST_LIFT = 0.24;
        public static final double GUST_RECOIL = 0.14;
        public static final double GUST_RECOIL_LIFT = 0.09;

        public static final double LINK_RANGE = 128.0;
        public static final double FAR_LINK_RANGE = 256.0;
        public static final double LINK_FRAY_RATIO = 0.75;
        public static final int LINK_VIEW_MARGIN = 4;
        public static final int LINK_VIEW_ANCHOR = 2;
        public static final int LINK_TICKET_MAX = 12;
        public static final int LINK_TRACK_INTERVAL = 4;
        public static final double RETURN_ARM_DISTANCE = 4.0;
        public static final double RETURN_DISTANCE = 1.6;
        public static final double LAUNCH_FORWARD = 0.26;
        public static final double LAUNCH_LIFT = 0.36;
        public static final double MOVE_MAX_STEP = 4.0;
        public static final int INPUT_TIMEOUT_TICKS = 10;

        public static final int LAUNCH_WINDUP_TICKS = 7;
        public static final double RECALL_FLIGHT_RANGE = 24.0;

        public static final double PICKUP_REACH = 0.7;
        public static final double PICKUP_REACH_BELOW = 0.6;
        public static final int DROP_PICKUP_DELAY = 40;
        public static final double DROP_MOMENTUM = 0.6;

        public static final int PERCH_FLIGHT_MIN_TICKS = 16;
        public static final int PERCH_FLIGHT_MAX_TICKS = 30;
        public static final double PERCH_FLIGHT_SPEED = 0.24;
        public static final double PERCH_FLIGHT_LIFT = 0.85;
        public static final double DISMOUNT_DISTANCE = 1.9;
    }

    public static class Manta {
        public static final int COMBO_TIME_MAX = 24;
        public static final int COMBO_HIT_TICK_1 = 11;
        public static final int COMBO_HIT_TICK_2 = 11;
        public static final int COMBO_HIT_TICK_3 = 13;
        public static final double COMBO_WIDTH = 4.2;
        public static final double COMBO_HEIGHT = 2.2;
        public static final double COMBO_REACH = 1.9;
        public static final float COMBO_KNOCKBACK = 0.45f;
        public static final float COMBO_FINISHER_KNOCKBACK = 0.9f;

        public static final float SPIN_ENERGY = 25f;
        public static final int SPIN_COOLDOWN_TICKS = 100;
        public static final int SPIN_MAX_CHAIN = 3;
        public static final int SPIN_TICKS = 25;
        public static final int SPIN_LAUNCH_TICKS = 4;
        public static final int SPIN_BUFFER_TICK = 5;
        public static final int SPIN_CHAIN_TICK = 19;
        public static final int SPIN_CHAIN_TOLERANCE = 5;
        public static final int SPIN_CHAIN_WINDOW = 10;
        public static final double SPIN_PEAK_SPEED = 0.98;
        public static final double SPIN_EXIT_SPEED = 0.54;
        public static final double SPIN_STEERING = 0.17;
        public static final double SPIN_AIR_DRIVE = 1.07;
        public static final double SPIN_LEAP_MAX_RISE = 0.78;
        public static final double SPIN_LEAP_BOOST = 1.65;
        public static final float SPIN_DAMAGE = 0.6f;
        public static final double SPIN_REACH = 1.4;
        public static final double SPIN_PUSH = 0.55;
        public static final double SPIN_LIFT = 0.14;

        public static final float VORTEX_ENERGY = 100f;
        public static final int VORTEX_KILLS_REQUIRED = 5;
        public static final int VORTEX_COOLDOWN_TICKS = 1200;
        public static final int VORTEX_DURATION_TICKS = 240;
        public static final long VORTEX_DURATION_MS = 12800L;
        public static final int VORTEX_CAST_TICKS = 47;
        public static final int VORTEX_BIRTH_TICK = 10;
        public static final float VORTEX_CAST_SPEED_FACTOR = 0.06f;
        public static final double VORTEX_MIN_HEIGHT = 4.0;
        public static final double VORTEX_FULL_HEIGHT = 6.0;
        public static final double VORTEX_MAX_HEIGHT = 18.0;
        public static final double VORTEX_RADIUS = 9.0;
        public static final double VORTEX_FOOT_RADIUS = 4.0;
        public static final int VORTEX_IMPLODE_TICKS = 14;
        public static final int VORTEX_FADE_TICKS = 10;
        public static final float VORTEX_DAMAGE_PER_SECOND = 0.25f;
        public static final int VORTEX_EXTRA_AIR_LOSS = 3;
        public static final double VORTEX_SWIRL_SPEED = 0.46;
        public static final double VORTEX_SINK_SPEED = 0.14;
        public static final double VORTEX_PULL_SPEED = 0.2;
        public static final double VORTEX_GRIP = 0.35;
        public static final float VORTEX_BURST_DAMAGE = 0.6f;
        public static final double VORTEX_BURST_LIFT = 1.15;
        public static final double VORTEX_BURST_PUSH = 0.55;
    }

    public static class HammerheadShark {
        public static final int COMBO_TIME_MAX = 24;
        public static final int COMBO_TIME_TO_HIT = 12;
        public static final double COMBO_WIDTH = 3.2;
        public static final double COMBO_HEIGHT = 2.2;
        public static final double COMBO_REACH = 2.3;
        public static final float COMBO_KNOCKBACK = 0.35f;
        public static final float COMBO_FINISHER_KNOCKBACK = 0.6f;
        public static final double MELEE_REACH = 3.4;
        public static final int BLEEDING_TICKS = 100;
        public static final int BLEEDING_AMPLIFIER = 4;

        public static final float CONTRACT_ENERGY = 40f;
        public static final double CONTRACT_RANGE = 32.0;
        public static final double CONTRACT_RANGE_TOLERANCE = 6.0;
        public static final double CONTRACT_MAX_DISTANCE = 96.0;
        public static final float CONTRACT_MIN_HEALTH = 10f;
        public static final int CONTRACT_TICKS = 1800;
        public static final int CONTRACT_COOLDOWN_TICKS = 160;
        public static final int CONTRACT_FAILED_COOLDOWN_TICKS = 600;
        public static final int CONTRACT_CREDIT_TICKS = 160;
        public static final float CONTRACT_DAMAGE = 0.35f;
        public static final float CONTRACT_RESISTANCE = 0.3f;
        public static final float CONTRACT_SPEED = 0.25f;
        public static final float CONTRACT_CADENCE = 0.25f;
        public static final float CONTRACT_LIFESTEAL = 0.2f;
        public static final double CONTRACT_CADENCE_RANGE = 8.0;
        public static final double CONTRACT_CHASE_DOT = 0.55;
        public static final long CONTRACT_BREAK_CONFIRM_MS = 2000L;

        public static final float FRENZY_ENERGY = 80f;
        public static final int FRENZY_MAX_POINTS = 10;
        public static final int FRENZY_BASE_TICKS = 300;
        public static final int FRENZY_TICKS_PER_POINT = 30;
        public static final int FRENZY_KILL_TICKS = 40;
        public static final int FRENZY_COOLDOWN_TICKS = 1200;
        public static final float FRENZY_DAMAGE_BASE = 0.2f;
        public static final float FRENZY_DAMAGE_PER_POINT = 0.06f;
        public static final float FRENZY_CADENCE_BASE = 0.1f;
        public static final float FRENZY_CADENCE_PER_POINT = 0.03f;
        public static final float FRENZY_SPEED_BASE = 0.1f;
        public static final float FRENZY_SPEED_PER_POINT = 0.02f;
        public static final float FRENZY_RESISTANCE_BASE = 0.1f;
        public static final float FRENZY_RESISTANCE_PER_POINT = 0.02f;
    }

    public static class Oarfish {
        public static final int COMBO_TIME_MAX = 26;
        public static final int COMBO_TIME_TO_HIT = 13;
        public static final double COMBO_WIDTH = 3.4;
        public static final double COMBO_HEIGHT = 2.4;
        public static final double COMBO_REACH = 2.4;
        public static final float COMBO_KNOCKBACK = 0.45f;
        public static final float COMBO_FINISHER_KNOCKBACK = 0.9f;
        public static final int COMBO_STRIKE_TICKS = 25;
        public static final int COMBO_FINISHER_TICKS = 30;

        public static final float COIL_ENERGY = 30f;
        public static final double COIL_RANGE = 14.0;
        public static final double COIL_AIM_TOLERANCE = 1.2;
        public static final double COIL_MIN_AIM_DISTANCE = 1.5;
        public static final double COIL_BREAK_DISTANCE = 22.0;
        public static final double COIL_APPROACH_SPEED = 0.75;
        public static final int COIL_APPROACH_MAX_TICKS = 40;
        public static final double COIL_ARRIVE_DISTANCE = 1.6;
        public static final int COIL_WRAP_TICKS = 12;
        public static final int COIL_HOLD_TICKS = 200;
        public static final int COIL_RELEASE_TICKS = 10;
        public static final int COIL_COOLDOWN_TICKS = 500;
        public static final int COIL_HEAL_INTERVAL = 20;
        public static final float COIL_HEAL_AMOUNT = 2.0f;
        public static final float COIL_DAMAGE_SHARE = 0.75f;
        public static final float COIL_MIN_HEALTH_FRACTION = 0.15f;
        public static final float COIL_ORBIT_DEGREES_PER_TICK = 1.0f;
        public static final double COIL_FOLLOW_RESPONSE = 0.45;
        public static final float COIL_CENTER_X = 17.4f;
        public static final float COIL_CENTER_Y = 22.0f;
        public static final float COIL_CENTER_Z = -22.5f;

        public static final float TSUNAMI_ENERGY = 0f;
        public static final int TSUNAMI_TICKS = 28;
        public static final int TSUNAMI_CAST_TICK = 14;
        public static final int TSUNAMI_COOLDOWN_TICKS = 1200;
        public static final double TSUNAMI_SPAWN_DISTANCE = 3.0;
        public static final int WAVE_LIFETIME_TICKS = 120;
        public static final int WAVE_RISE_TICKS = 16;
        public static final int WAVE_COLLAPSE_TICKS = 16;
        public static final double WAVE_SPEED = 0.3;
        public static final double WAVE_WIDTH = 12.0;
        public static final double WAVE_HEIGHT = 5.5;
        public static final double WAVE_DEPTH = 3.5;
        public static final double WAVE_REACH_BELOW = 6.0;
        public static final double WAVE_CARRY = 0.15;
        public static final float TSUNAMI_DAMAGE = 5.0f;
        public static final double TSUNAMI_LIFT = 0.12;
        public static final float TSUNAMI_HEAL = 6.0f;
        public static final int TSUNAMI_REGEN_TICKS = 100;
        public static final double TSUNAMI_CRASH_RADIUS = 6.0;
        public static final float TSUNAMI_CRASH_DAMAGE = 3.0f;
    }

    public static class Walrus {
        public static final int COMBO_TIME_MAX = 24;
        public static final int COMBO_TIME_TO_HIT = 14;
        public static final int BELLY_TIME_MAX = 24;
        public static final int BELLY_TIME_TO_HIT = 12;
        public static final int BELLY_RECOVERY = 12;
        public static final double COMBO_WIDTH = 3.4;
        public static final double COMBO_HEIGHT = 2.8;
        public static final double COMBO_REACH = 1.9;
        public static final float COMBO_KNOCKBACK = 0.6f;
        public static final float BELLY_KNOCKBACK = 2.6f;
        public static final float BELLY_DAMAGE_BONUS = 0.25f;
        public static final double BELLY_LIFT = 0.32;
        public static final double MELEE_REACH = 2.9;

        public static final float BLUBBER_ENERGY = 40f;
        public static final float BLUBBER_ENERGY_PER_TICK = 1.5f;
        public static final int BLUBBER_MAX_TICKS = 100;
        public static final int BLUBBER_COOLDOWN_TICKS = 120;
        public static final int BLUBBER_EMPTY_COOLDOWN_TICKS = 50;
        public static final int BLUBBER_CAPACITY = 24;
        public static final int BLUBBER_FULL_FORCE_COUNT = 10;
        public static final double BLUBBER_REACH = 0.4;
        public static final float BLUBBER_SPEED_FACTOR = 0.4f;
        public static final int RELEASE_IMPACT_TICK = 5;
        public static final int RELEASE_TICKS = 16;
        public static final long RELEASE_ANIMATION_MS = 1000L;
        public static final float RETURN_SPEED_FACTOR = 1.6f;
        public static final float RETURN_SPEED_MIN = 1.4f;
        public static final float RETURN_SPEED_MAX = 3.7f;
        public static final float RETURN_DAMAGE_FACTOR = 1.15f;
        public static final float RETURN_INACCURACY = 0.6f;
        public static final double RETURN_OFFSET = 0.45;
        public static final double RETURN_GUIDE_RANGE = 64.0;
        public static final double RETURN_GUIDE_ANGLE = 40.0;
        public static final double BURST_REACH = 2.4;
        public static final double BURST_PUSH_MIN = 0.5;
        public static final double BURST_PUSH_MAX = 1.1;

        public static final float WALL_ENERGY = 100f;
        public static final int WALL_KILLS_REQUIRED = 5;
        public static final int WALL_COOLDOWN_TICKS = 1200;
        public static final int WALL_IMPACT_TICK = 17;
        public static final int WALL_WINDUP_TICKS = 34;
        public static final long WALL_ANIMATION_MS = 1750L;
        public static final int WALL_DURATION_TICKS = 400;
        public static final long WALL_DURATION_MS = 21700L;
        public static final int WALL_SPIKES = 9;
        public static final double WALL_RADIUS = 4.4;
        public static final double WALL_STEP_DEGREES = 20.0;
        public static final int WALL_FIRST_SPIKE_TICK = 6;
        public static final int WALL_RING_DELAY = 2;
        public static final int WALL_SPREAD_TICKS = 17;
        public static final double FROST_START = 1.5;
        public static final double FROST_SPACING = 0.3;
        public static final double FROST_SWAY = 0.2;
        public static final double FROST_SIZE_MIN = 0.2;
        public static final double FROST_SIZE_MAX = 0.42;
        public static final int FROST_TRAIL_TICKS = 150;
        public static final int FROST_SPOT_PATCHES = 7;
        public static final double FROST_SPOT_RADIUS = 0.75;
        public static final float WALL_DAMAGE_SHARE = 0.7f;
        public static final double WALL_SHARE_RANGE = 8.0;

        public static final float SPIKE_HEALTH = 28f;
        public static final float SPIKE_HEIGHT_CENTRE = 3.5f;
        public static final float SPIKE_HEIGHT_EDGE = 2.3f;
        public static final int SPIKE_SEARCH_UP = 3;
        public static final int SPIKE_SEARCH_DOWN = 4;
        public static final float SPIKE_RISE_DAMAGE = 0.9f;
        public static final double SPIKE_LAUNCH = 0.75;
        public static final int SPIKE_SLOW_AMPLIFIER = 1;
        public static final double SPIKE_CHILL_REACH = 1.8;
        public static final double BREAK_REACH = 1.6;
        public static final float BREAK_DAMAGE = 0.4f;
        public static final double SHATTER_REACH = 5.5;
        public static final double SHATTER_CONE_COS = 0.7;
        public static final float SHATTER_DAMAGE_MIN = 0.8f;
        public static final float SHATTER_DAMAGE_MAX = 1.5f;
        public static final int SHATTER_FIRST_TICK = 3;
        public static final int SHATTER_RING_DELAY = 2;
    }

    public static class Orangutan {
        public static final int COMBO_TIME_MAX = 17;
        public static final int COMBO_TIME_TO_HIT = 9;
        public static final int KICK_TIME_MAX = 21;
        public static final int KICK_TIME_TO_HIT = 12;
        public static final int KICK_RECOVERY = 9;
        public static final double COMBO_WIDTH = 3.0;
        public static final double COMBO_HEIGHT = 2.6;
        public static final double COMBO_REACH = 1.9;
        public static final double KICK_REACH = 2.3;
        public static final float COMBO_KNOCKBACK = 0.7f;
        public static final float KICK_KNOCKBACK = 1.4f;
        public static final float KICK_DAMAGE_BONUS = 0.3f;
        public static final double MELEE_REACH = 2.7;

        public static final float GRAB_ENERGY = 45f;
        public static final int GRAB_COOLDOWN_TICKS = 200;
        public static final int GRAB_REACH_TICKS = 10;
        public static final int GRAB_CATCH_FROM_TICK = 4;
        public static final int GRAB_CATCH_UNTIL_TICK = 8;
        public static final int GRAB_MISS_TICKS = 9;
        public static final double GRAB_REACH = 2.9;
        public static final double GRAB_REACH_RADIUS = 0.75;
        public static final float GRAB_MAX_THEORETICAL_SCALE = 9f;
        public static final double GRAB_MAX_WIDTH = 1.45;
        public static final double GRAB_MAX_HEIGHT = 2.4;
        public static final int GRAB_MAX_HOLD_TICKS = 160;
        public static final int GRAB_START_TIMEOUT = 70;
        public static final int GRAB_MAX_TIMEOUT = 160;
        public static final int GRAB_STRUGGLE_REDUCTION = 11;
        public static final int SLAM_TICKS = 10;
        public static final int SLAM_IMPACT_TICK = 5;
        public static final float SLAM_DAMAGE = 0.42f;
        public static final int THROW_TICKS = 9;
        public static final int THROW_RELEASE_TICK = 4;
        public static final double THROW_FORWARD = 1.45;
        public static final double THROW_LIFT = 0.55;
        public static final float THROW_DAMAGE = 0.35f;

        public static final float LEAP_ENERGY = 50f;
        public static final int LEAP_COOLDOWN_TICKS = 160;
        public static final long LEAP_CHARGE_MIN_MS = 250L;
        public static final long LEAP_CHARGE_MAX_MS = 1500L;
        public static final double LEAP_MIN_VELOCITY = 0.92;
        public static final double LEAP_MAX_VELOCITY = 1.62;
        public static final int LEAP_DIVE_LOCK_TICKS = 4;
        public static final double HEEL_DIVE_VELOCITY = -1.75;
        public static final double HEEL_RADIUS_BASE = 2.6;
        public static final double HEEL_RADIUS_PER_BLOCK = 0.22;
        public static final double HEEL_RADIUS_MAX = 6.0;
        public static final float HEEL_DAMAGE_BASE = 0.8f;
        public static final float HEEL_DAMAGE_PER_BLOCK = 0.07f;
        public static final float HEEL_DAMAGE_MAX = 2.0f;
        public static final double HEEL_LIFT = 0.62;
        public static final double HEEL_PUSH = 0.7;
        public static final int HEEL_IMPACT_TICKS = 18;

    }

    public static class Toucan {
        public static final float LIFT_ENERGY = 40f;
        public static final int LIFT_COOLDOWN_TICKS = 200;
        public static final long LIFT_CHARGE_MIN_MS = 250L;
        public static final long LIFT_CHARGE_MAX_MS = 1500L;
        public static final int LIFT_BLOCKS_MIN = 4;
        public static final int LIFT_BLOCKS_MAX = 20;
        public static final int LIFT_BLOCKS_THERMAL = 28;
        public static final double LIFT_RISE_SPEED_MIN = 0.48;
        public static final double LIFT_RISE_SPEED_MAX = 0.8;
        public static final double LIFT_ARRIVAL_GAIN = 0.22;
        public static final double LIFT_ARRIVAL_MIN_SPEED = 0.14;
        public static final int LIFT_RAMP_TICKS = 5;
        public static final int LIFT_MAX_RISE_TICKS = 70;
        public static final int LIFT_STUCK_TICKS = 4;
        public static final int LIFT_HOVER_TICKS = 8;
        public static final int LIFT_THERMAL_HOVER_TICKS = 40;
        public static final double LIFT_HOVER_SINK = 0.045;
        public static final double LIFT_SPIRAL_SPEED = 0.16;
        public static final float LIFT_SPIRAL_DEGREES_PER_TICK = 18f;
        public static final double LIFT_HORIZONTAL_DAMPING = 0.82;
        public static final float LIFT_SPIN_MAX_SPEED = 26f;
        public static final float LIFT_SPIN_RAMP = 3.2f;
        public static final int LIFT_SERVER_GRACE_TICKS = 30;

        public static final float SERENADE_ENERGY = 60f;
        public static final int SERENADE_COOLDOWN_TICKS = 1800;
        public static final int[] SERENADE_NOTES = {1, 1, 6, 1, 4, 4, 1, 2, 2, 1, -1, -1, 1, 1, 1, 6, 1, 4, 4, 1, 9, 9, 8, 8, 6};
        public static final int[] SERENADE_STEPS = {1, 1, 1, 1, 1, 1, 2, 1, 1, 2, 1, 1, 2, 1, 1, 1, 1, 1, 1, 2, 1, 1, 1, 1, 4};
        public static final int SERENADE_SONG_STEPS = java.util.Arrays.stream(SERENADE_STEPS).sum();
        public static final int SERENADE_STEP_TICKS_MIN = 4;
        public static final int SERENADE_STEP_TICKS_MAX = 5;
        public static final int SERENADE_PITCH_MIN = -1;
        public static final int SERENADE_PITCH_MAX = 1;
        public static final int SERENADE_SING_PASSES = 2;
        public static final int SERENADE_WAVE_TICK = 16;
        public static final double SERENADE_RADIUS = 10.0;
        public static final int TRANCE_TICKS = 240;
        public static final int CHOIR_INTERVAL_TICKS = 10;
        public static final long SERENADE_DURATION_MS = TRANCE_TICKS * 50L;

        public static final double GLIDE_TRIGGER_FALL = 2.5;
        public static final double GLIDE_SPEED = 0.32;
        public static final double GLIDE_ACCELERATION = 0.05;
        public static final double GLIDE_SINK = 0.07;
        public static final double GLIDE_DIVE_SINK = 0.32;
        public static final double GLIDE_DIVE_SPEED_BONUS = 0.14;
        public static final double GLIDE_SINK_RESPONSE = 0.18;
        public static final double GLIDE_FLAP_LIFT = 0.42;
        public static final int GLIDE_FLAP_COOLDOWN_TICKS = 12;
        public static final float GLIDE_FLAP_ENERGY = 30f;
        public static final int GLIDE_FALL_GRACE_TICKS = 12;
        public static final int GLIDE_REPORT_TIMEOUT_TICKS = 40;
    }

    public static class Fennec {
        public static final double MELEE_REACH = 0.8;
        public static final int COMBO_TIME_MAX = 16;
        public static final int COMBO_TIME_TO_HIT = 11;
        public static final int FINISHER_TIME_MAX = 22;
        public static final int FINISHER_TIME_TO_HIT = 17;
        public static final double COMBO_WIDTH = 1.2;
        public static final double COMBO_HEIGHT = 1.0;
        public static final double COMBO_REACH = 0.8;
        public static final float COMBO_KNOCKBACK = 0.15f;
        public static final float FINISHER_KNOCKBACK = 0.4f;

        public static final float POUNCE_ENERGY = 20f;
        public static final int POUNCE_COOLDOWN_TICKS = 120;
        public static final long POUNCE_CHARGE_MIN_MS = 250L;
        public static final long POUNCE_CHARGE_MAX_MS = 1000L;
        public static final int POUNCE_CHARGE_MIN_TICKS = 4;
        public static final double POUNCE_SPEED_MIN = 0.62;
        public static final double POUNCE_SPEED_MAX = 1.3;
        public static final float POUNCE_LIFT_DEGREES = 12f;
        public static final double POUNCE_GRAVITY = 0.065;
        public static final double POUNCE_DRAG = 0.99;
        public static final int POUNCE_MAX_FLIGHT_TICKS = 50;
        public static final int POUNCE_LATCH_TICKS = 30;
        public static final int POUNCE_SCRATCH_INTERVAL = 6;
        public static final float POUNCE_IMPACT_DAMAGE_MIN = 0.4f;
        public static final float POUNCE_IMPACT_DAMAGE_MAX = 0.8f;
        public static final float POUNCE_SCRATCH_DAMAGE = 0.15f;
        public static final int POUNCE_LAND_TICKS = 8;
        public static final int POUNCE_RETURN_MIN_TICKS = 10;
        public static final int POUNCE_RETURN_MAX_TICKS = 26;
        public static final double POUNCE_RETURN_LEASH = 64.0;
        public static final int POUNCE_BONK_TICKS = 12;
        public static final double CHAIN_POUNCE_RADIUS = 6.0;
        public static final int CHAIN_POUNCE_TICKS = 10;

        public static final float HEARING_ENERGY = 40f;
        public static final int HEARING_COOLDOWN_TICKS = 1800;
        public static final int HEARING_TICKS = 300;
        public static final int HEARING_LONG_TICKS = 500;
        public static final long HEARING_DURATION_MS = HEARING_TICKS * 50L;
        public static final double HEARING_RADIUS = 48.0;
        public static final double HEARING_LONG_RADIUS = 64.0;
        public static final int HEARING_PULSE_TICKS = 30;
    }

    public static class Cassowary {
        public static final int COMBO_TIME_MAX = 20;
        public static final int COMBO_HIT_TICK_1 = 11;
        public static final int COMBO_HIT_TICK_2 = 10;
        public static final int LEAP_TIME_MAX = 24;
        public static final int LEAP_HIT_TICK = 12;
        public static final int COMBO_CARD_TIMER = LEAP_HIT_TICK + 2;
        public static final double COMBO_WIDTH = 2.8;
        public static final double COMBO_HEIGHT = 3.0;
        public static final double COMBO_REACH = 1.7;
        public static final float COMBO_KNOCKBACK = 0.7f;
        public static final float LEAP_KNOCKBACK = 1.6f;

        public static final int RIPPER_SPUR_BLEED_TICKS = 100;
        public static final int RAPTOR_STRIDE_TICKS = 60;
        public static final float RAPTOR_STRIDE_SPEED_BONUS = 0.2f;
    }

    public static class PrayingMantis {
        public static final int COMBO_TIME_MAX = 17;
        public static final int COMBO_HIT_TICK_1 = 8;
        public static final int COMBO_HIT_TICK_2 = 8;
        public static final int SCYTHES_TIME_MAX = 24;
        public static final int SCYTHES_HIT_TICK = 13;
        public static final int COMBO_CARD_TIMER = SCYTHES_HIT_TICK + 2;
        public static final double COMBO_WIDTH = 3.0;
        public static final double COMBO_HEIGHT = 3.0;
        public static final double COMBO_REACH = 1.9;
        public static final float COMBO_KNOCKBACK = 0.6f;
        public static final float SCYTHES_KNOCKBACK = 1.5f;
    }

    public static class Centipede {
        public static final int COMBO_TIME_MAX = 19;
        public static final int COMBO_HIT_TICK_1 = 10;
        public static final int COMBO_HIT_TICK_2 = 10;
        public static final int CRUSH_TIME_MAX = 27;
        public static final int CRUSH_HIT_TICK = 16;
        public static final int COMBO_CARD_TIMER = CRUSH_HIT_TICK + 2;
        public static final double COMBO_WIDTH = 2.6;
        public static final double COMBO_HEIGHT = 2.4;
        public static final double COMBO_REACH = 2.2;
        public static final float COMBO_KNOCKBACK = 0.5f;
        public static final float CRUSH_KNOCKBACK = 1.6f;
    }

    public static class Buffalo {
        public static final int COMBO_TIME_MAX = 23;
        public static final int COMBO_HIT_TICK_1 = 12;
        public static final int COMBO_HIT_TICK_2 = 12;
        public static final int SLAM_TIME_MAX = 31;
        public static final int SLAM_HIT_TICK = 17;
        public static final int SLAM_RECOVERY = 10;
        public static final int COMBO_CARD_TIMER = SLAM_HIT_TICK + 2;
        public static final double COMBO_WIDTH = 3.2;
        public static final double COMBO_HEIGHT = 2.6;
        public static final double COMBO_REACH = 2.4;
        public static final float COMBO_KNOCKBACK = 0.6f;
        public static final float SLAM_KNOCKBACK = 2.0f;
        public static final float SLAM_DAMAGE_FACTOR = 1.5f;
    }

    public static class Moose {
        public static final int COMBO_TIME_MAX = 23;
        public static final int COMBO_HIT_TICK_1 = 12;
        public static final int COMBO_HIT_TICK_2 = 12;
        public static final int SLAM_TIME_MAX = 31;
        public static final int SLAM_HIT_TICK = 17;
        public static final int SLAM_RECOVERY = 10;
        public static final int COMBO_CARD_TIMER = SLAM_HIT_TICK + 2;
        public static final double COMBO_WIDTH = 3.4;
        public static final double COMBO_HEIGHT = 3.0;
        public static final double COMBO_REACH = 2.6;
        public static final float COMBO_KNOCKBACK = 0.5f;
        public static final float SLAM_KNOCKBACK = 1.8f;
        public static final float SLAM_DAMAGE_FACTOR = 1.5f;
        public static final double MOW_SWEEP_REACH = 5.0;
        public static final double MOW_SWEEP_HALF_WIDTH = 3.0;
        public static final double MOW_SLAM_RADIUS = 4.5;
        public static final float MOW_SHORT_FIBER_CHANCE = 0.06f;
        public static final float MOW_TALL_FIBER_CHANCE = 0.12f;
    }

    public static class EmperorScorpion {
        public static final int COMBO_TIME_MAX = 21;
        public static final int COMBO_HIT_TICK_1 = 11;
        public static final int COMBO_HIT_TICK_2 = 11;
        public static final int STING_TIME_MAX = 32;
        public static final int STING_HIT_TICK = 18;
        public static final int COMBO_CARD_TIMER = STING_HIT_TICK + 2;
        public static final double COMBO_WIDTH = 3.0;
        public static final double COMBO_HEIGHT = 2.6;
        public static final double COMBO_REACH = 2.4;
        public static final float COMBO_KNOCKBACK = 0.6f;
        public static final float STING_KNOCKBACK = 1.0f;

        public static final float STING_DAMAGE_FACTOR = 1.3f;
        public static final int STING_POISON_TICKS = 120;
    }

    public static class SpiderCrab {
        public static final int COMBO_TIME_MAX = 26;
        public static final int COMBO_HIT_TICK_1 = 12;
        public static final int COMBO_HIT_TICK_2 = 12;
        public static final int SLAM_TIME_MAX = 36;
        public static final int SLAM_HIT_TICK = 18;
        public static final int COMBO_CARD_TIMER = SLAM_HIT_TICK + 2;
        public static final double COMBO_WIDTH = 3.4;
        public static final double COMBO_HEIGHT = 2.4;
        public static final double COMBO_REACH = 2.9;
        public static final float COMBO_KNOCKBACK = 0.5f;
        public static final float SLAM_KNOCKBACK = 1.7f;
        public static final float SLAM_DAMAGE_FACTOR = 1.5f;
    }

    public static class GoblinShark {
        public static final double MELEE_REACH = 3.4;
        public static final int COMBO_WINDOW = 12;
        public static final int COMBO_TIME_TO_HIT = 10;
        public static final int COMBO_FINISHER_TIME_TO_HIT = 14;
        public static final double COMBO_WIDTH = 3.2;
        public static final double COMBO_HEIGHT = 2.2;
        public static final double COMBO_REACH = 2.3;
        public static final float COMBO_KNOCKBACK = 0.35f;
        public static final float COMBO_FINISHER_KNOCKBACK = 0.6f;
    }

    public static class Owl {
        public static final double HEARING_STEP = 20.0;
        public static final double HEARING_SPRINT = 28.0;
        public static final double HEARING_BLOCK = 32.0;
        public static final double HEARING_MACHINE = 64.0;
        public static final double HEARING_BLAST = 64.0;
        public static final int CHAINSAW_NOISE_INTERVAL = 10;
        public static final int STARTLE_MIN_TICKS = 6;
        public static final int STARTLE_MAX_TICKS = 24;
        public static final int ALARM_MIN_TICKS = 70;
        public static final int ALARM_EXTRA_TICKS = 40;
        public static final int ALARM_REFRESH_TICKS = 60;
        public static final double FLEE_CANOPY_HEIGHT = 5.0;
        public static final int ROOST_CALM_TICKS = 100;
        public static final double THREAT_RADIUS = 4.0;
        public static final int THREAT_TICKS = 70;
        public static final int TREE_RETURN_CHANCE = 60;
        public static final int TREE_CHANGE_CHANCE = 700;
        public static final double TREE_CHANGE_MIN_DISTANCE = 10.0;
        public static final int TREE_SEARCH_MAX_TICKS = 500;
        public static final int HOOT_MIN_INTERVAL = 500;
        public static final int HOOT_EXTRA_INTERVAL = 1300;
        public static final float HOOT_VOLUME = 2.4f;
    }

    public static class Porcupine {
        public static final double MELEE_REACH = 1.3;
        public static final int COMBO_TIME_MAX = 24;
        public static final int COMBO_HIT_TICK = 12;
        public static final int FINISHER_TIME_MAX = 34;
        public static final int FINISHER_HIT_TICK = 17;
        public static final double COMBO_WIDTH = 1.6;
        public static final double COMBO_HEIGHT = 1.2;
        public static final double COMBO_REACH = 0.9;
        public static final float COMBO_KNOCKBACK = 0.25f;
        public static final float FINISHER_KNOCKBACK = 0.9f;
        public static final float FINISHER_DAMAGE_FACTOR = 1.5f;
    }

    public static class Anglerfish {
        public static final double MELEE_REACH = 1.6;
        public static final int COMBO_WINDOW = 10;
        public static final int COMBO_TIME_TO_HIT = 10;
        public static final int COMBO_FINISHER_TIME_TO_HIT = 18;
        public static final double COMBO_WIDTH = 1.6;
        public static final double COMBO_HEIGHT = 1.4;
        public static final double COMBO_REACH = 1.2;
        public static final float COMBO_KNOCKBACK = 0.2f;
        public static final float COMBO_FINISHER_KNOCKBACK = 0.35f;
    }
}
