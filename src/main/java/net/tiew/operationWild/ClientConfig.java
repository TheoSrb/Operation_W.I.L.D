package net.tiew.operationWild;

import net.neoforged.neoforge.common.ModConfigSpec;

public class ClientConfig {

    public static final ModConfigSpec SPEC;
    public static final ModConfigSpec.DoubleValue CAMERA_SHAKE_INTENSITY;
    public static final ModConfigSpec.BooleanValue LEVEL_UP_ANIMATION;
    public static final ModConfigSpec.BooleanValue TUTORIAL_HINTS;
    public static final ModConfigSpec.BooleanValue MOUNT_ALERTS;
    public static final ModConfigSpec.BooleanValue WIND_RUSH;
    public static final ModConfigSpec.BooleanValue FEAR_EFFECTS;
    public static final ModConfigSpec.EnumValue<ShoulderCamera> MOUNTED_SHOULDER_CAMERA;
    public static final ModConfigSpec.BooleanValue MOUNTED_RETICLE;
    public static final ModConfigSpec.BooleanValue FULL_SKIN_FIRST_PERSON;

    public enum ShoulderCamera implements net.neoforged.neoforge.common.TranslatableEnum {
        NONE, LEFT, RIGHT;

        @Override
        public net.minecraft.network.chat.Component getTranslatedName() {
            return net.minecraft.network.chat.Component.translatable("config.ow.shoulder_camera." + name().toLowerCase(java.util.Locale.ROOT));
        }
    }

    static {
        ModConfigSpec.Builder builder = new ModConfigSpec.Builder();

        builder.comment("Paramètres visuels");
        CAMERA_SHAKE_INTENSITY = builder
                .comment("Intensité des shakes de caméra (0.0 = désactivé, 1.0 = normal, 2.0 = maximum)")
                .translation("config.ow.camera_shake_intensity")
                .defineInRange("cameraShakeIntensity", 1.0, 0.0, 2.0);
        LEVEL_UP_ANIMATION = builder
                .comment("Animation à l'écran quand la monture passe un niveau")
                .translation("config.ow.level_up_animation")
                .define("levelUpAnimation", true);
        TUTORIAL_HINTS = builder
                .comment("Indications de didacticiel à l'écran")
                .translation("config.ow.tutorial_hints")
                .define("tutorialHints", true);
        MOUNT_ALERTS = builder
                .comment("Vignette d'alerte quand la monture est blessée ou épuisée")
                .translation("config.ow.mount_alerts")
                .define("mountAlerts", true);
        WIND_RUSH = builder
                .comment("Effet de vent (traînées, champ de vision) aux grandes vitesses à dos de monture")
                .translation("config.ow.wind_rush")
                .define("windRush", true);
        FEAR_EFFECTS = builder
                .comment("Effets d'écran de la peur primitive de la monture")
                .translation("config.ow.fear_effects")
                .define("fearEffects", true);
        MOUNTED_SHOULDER_CAMERA = builder
                .comment("Caméra à la troisième personne décalée sur l'épaule quand le joueur est sur une monture (NONE, LEFT, RIGHT)")
                .translation("config.ow.mounted_shoulder_camera")
                .defineEnum("mountedShoulderCamera", ShoulderCamera.RIGHT);
        MOUNTED_RETICLE = builder
                .comment("Réticule de visée à la troisième personne sur une monture")
                .translation("config.ow.mounted_reticle")
                .define("mountedReticle", true);
        FULL_SKIN_FIRST_PERSON = builder
                .comment("Skin de la monture affiché en entier à la première personne, même les pièces qui gênent la vue")
                .translation("config.ow.full_skin_first_person")
                .define("fullSkinFirstPerson", false);

        SPEC = builder.build();
    }

    public static boolean get(ModConfigSpec.BooleanValue value) {
        return SPEC.isLoaded() ? value.get() : value.getDefault();
    }

    public static <T extends Enum<T>> T get(ModConfigSpec.EnumValue<T> value) {
        return SPEC.isLoaded() ? value.get() : value.getDefault();
    }
}
