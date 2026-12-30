package net.tiew.operationWild.entity.config;

public class OWEntityConfig {
    public enum Archetypes {
        TANK(1.2f, 1.0f, 0.8f, 1.3f),
        ASSASSIN(0.8f, 1.3f, 1.0f, 0.9f),
        MARAUDER(0.9f, 1.1f, 1.25f, 1.0f),
        HEALER(1.2f, 0.7f, 1.0f, 1.1f),
        BERSERKER(1.2f, 1.1f, 1.0f, 0.8f),
        SCOUT(1.0f, 0.8f, 1.4f, 1.4f),
        NORMAL(1.0f, 1.0f, 1.0f, 1.0f);

        private final float healthMultiplier;
        private final float damageMultiplier;
        private final float speedMultiplier;
        private final float energyMultiplier;

        Archetypes(float healthMultiplier, float damageMultiplier, float speedMultiplier, float energyMultiplier) {
            this.healthMultiplier = healthMultiplier;
            this.damageMultiplier = damageMultiplier;
            this.speedMultiplier = speedMultiplier;
            this.energyMultiplier = energyMultiplier;
        }

        public float getHealthMultiplier() {
            return healthMultiplier;
        }

        public float getDamageMultiplier() {
            return damageMultiplier;
        }

        public float getSpeedMultiplier() {
            return speedMultiplier;
        }

        public float getEnergyMultiplier() {
            return energyMultiplier;
        }
    }

    public enum Diet {
        VEGETARIAN(0.75f),
        CARNIVOROUS(1.0f),
        OMNIVOROUS(0.825f);

        private final float saturationMultiplier;

        Diet(float saturationMultiplier) {
            this.saturationMultiplier = saturationMultiplier;
        }

        public float getSaturationMultiplier() {
            return saturationMultiplier;
        }
    }

    public enum Category {
        FARMER("farmer", 0x5DA548),
        HYBRID("hybrid", 0xD9A43A),
        FIGHTER("fighter", 0xC8473A);

        private static final String ANIMALS = "net.tiew.operationWild.entity.animals.";
        private static final java.util.Map<String, Category> BY_CLASS = java.util.Map.ofEntries(
                java.util.Map.entry(ANIMALS + "terrestrial.ElephantEntity", FARMER),
                java.util.Map.entry(ANIMALS + "aquatic.WhaleEntity", FARMER),
                java.util.Map.entry(ANIMALS + "terrestrial.GiraffeEntity", FARMER),
                java.util.Map.entry(ANIMALS + "terrestrial.TigerEntity", HYBRID),
                java.util.Map.entry(ANIMALS + "terrestrial.KodiakEntity", HYBRID),
                java.util.Map.entry(ANIMALS + "terrestrial.KangarooEntity", HYBRID),
                java.util.Map.entry(ANIMALS + "terrestrial.RedPandaEntity", HYBRID),
                java.util.Map.entry(ANIMALS + "terrestrial.ChameleonEntity", HYBRID),
                java.util.Map.entry(ANIMALS + "terrestrial.TarantulaEntity", HYBRID),
                java.util.Map.entry(ANIMALS + "terrestrial.PeacockEntity", HYBRID),
                java.util.Map.entry(ANIMALS + "flying.VultureEntity", HYBRID),
                java.util.Map.entry(ANIMALS + "flying.ToucanEntity", HYBRID),
                java.util.Map.entry(ANIMALS + "flying.OwlEntity", HYBRID),
                java.util.Map.entry(ANIMALS + "flying.CondorEntity", HYBRID),
                java.util.Map.entry(ANIMALS + "aquatic.MantaEntity", HYBRID),
                java.util.Map.entry(ANIMALS + "aquatic.OarfishEntity", HYBRID),
                java.util.Map.entry(ANIMALS + "terrestrial.SlothEntity", HYBRID),
                java.util.Map.entry(ANIMALS + "terrestrial.MoleEntity", HYBRID),
                java.util.Map.entry(ANIMALS + "terrestrial.FennecEntity", HYBRID),
                java.util.Map.entry(ANIMALS + "terrestrial.PorcupineEntity", HYBRID),
                java.util.Map.entry(ANIMALS + "aquatic.JellyfishEntity", FIGHTER),
                java.util.Map.entry(ANIMALS + "aquatic.GoblinSharkEntity", FIGHTER),
                java.util.Map.entry(ANIMALS + "aquatic.AnglerfishEntity", HYBRID),
                java.util.Map.entry(ANIMALS + "aquatic.BathynomeEntity", HYBRID),
                java.util.Map.entry(ANIMALS + "aquatic.CrocodileEntity", FIGHTER),
                java.util.Map.entry(ANIMALS + "terrestrial.BoaEntity", FIGHTER),
                java.util.Map.entry(ANIMALS + "aquatic.OrcaEntity", FIGHTER),
                java.util.Map.entry(ANIMALS + "terrestrial.GorillaEntity", FIGHTER),
                java.util.Map.entry(ANIMALS + "aquatic.HippopotamusEntity", FIGHTER),
                java.util.Map.entry(ANIMALS + "terrestrial.LionEntity", FIGHTER),
                java.util.Map.entry(ANIMALS + "terrestrial.KomodoDragonEntity", FIGHTER),
                java.util.Map.entry(ANIMALS + "terrestrial.CassowaryEntity", FIGHTER),
                java.util.Map.entry(ANIMALS + "terrestrial.PrayingMantisEntity", FIGHTER),
                java.util.Map.entry(ANIMALS + "terrestrial.CentipedeEntity", FIGHTER),
                java.util.Map.entry(ANIMALS + "terrestrial.EmperorScorpionEntity", FIGHTER),
                java.util.Map.entry(ANIMALS + "terrestrial.MooseEntity", FARMER),
                java.util.Map.entry(ANIMALS + "terrestrial.BuffaloEntity", HYBRID),
                java.util.Map.entry(ANIMALS + "terrestrial.RhinocerosEntity", HYBRID),
                java.util.Map.entry(ANIMALS + "aquatic.WalrusEntity", FIGHTER),
                java.util.Map.entry(ANIMALS + "aquatic.SpiderCrabEntity", FIGHTER),
                java.util.Map.entry(ANIMALS + "aquatic.ColossalSquidEntity", FIGHTER),
                java.util.Map.entry(ANIMALS + "terrestrial.OrangutanEntity", FIGHTER),
                java.util.Map.entry(ANIMALS + "aquatic.HammerheadSharkEntity", FIGHTER));

        private final String id;
        private final int color;

        Category(String id, int color) {
            this.id = id;
            this.color = color;
        }

        public String id() {
            return id;
        }

        public int color() {
            return color;
        }

        public String translationKey() {
            return "ow.category." + id;
        }

        public static Category of(Class<?> species) {
            for (Class<?> type = species; type != null; type = type.getSuperclass()) {
                Category category = BY_CLASS.get(type.getName());
                if (category != null) return category;
            }
            return HYBRID;
        }
    }

    public enum Temperament {
        PASSIVE,
        NEUTRAL,
        AGGRESSIVE
    }
}
