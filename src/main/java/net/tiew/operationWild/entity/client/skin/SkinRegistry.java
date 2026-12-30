package net.tiew.operationWild.entity.client.skin;

import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.tiew.operationWild.OperationWild;
import net.tiew.operationWild.entity.client.skin.skins.*;
import net.tiew.operationWild.entity.variants.BoaVariant;
import net.tiew.operationWild.entity.variants.CrocodileVariant;
import net.tiew.operationWild.entity.variants.ElephantVariant;
import net.tiew.operationWild.entity.variants.GorillaVariant;
import net.tiew.operationWild.entity.variants.HippopotamusVariant;
import net.tiew.operationWild.entity.variants.KangarooVariant;
import net.tiew.operationWild.entity.variants.KodiakVariant;
import net.tiew.operationWild.entity.variants.KomodoDragonVariant;
import net.tiew.operationWild.entity.variants.CassowaryVariant;
import net.tiew.operationWild.entity.variants.PrayingMantisVariant;
import net.tiew.operationWild.entity.variants.CentipedeVariant;
import net.tiew.operationWild.entity.variants.SpiderCrabVariant;
import net.tiew.operationWild.entity.variants.EmperorScorpionVariant;
import net.tiew.operationWild.entity.variants.MooseVariant;
import net.tiew.operationWild.entity.variants.BuffaloVariant;
import net.tiew.operationWild.entity.variants.RhinocerosVariant;
import net.tiew.operationWild.entity.variants.OrangutanVariant;
import net.tiew.operationWild.entity.variants.MantaVariant;
import net.tiew.operationWild.entity.variants.OarfishVariant;
import net.tiew.operationWild.entity.variants.SlothVariant;
import net.tiew.operationWild.entity.variants.JellyfishVariant;
import net.tiew.operationWild.entity.variants.MoleVariant;
import net.tiew.operationWild.entity.variants.FennecVariant;
import net.tiew.operationWild.entity.variants.HammerheadSharkVariant;
import net.tiew.operationWild.entity.variants.WalrusVariant;
import net.tiew.operationWild.entity.variants.VultureVariant;
import net.tiew.operationWild.entity.variants.LionVariant;
import net.tiew.operationWild.entity.variants.ColossalSquidVariant;
import net.tiew.operationWild.entity.variants.OrcaVariant;
import net.tiew.operationWild.entity.variants.RedPandaVariant;
import net.tiew.operationWild.entity.variants.TigerVariant;

import java.util.EnumMap;
import java.util.Map;

public final class SkinRegistry {

    // ──────────────────────────────────────────────────────────────────────────
    //  RED PANDA SKINS
    // ──────────────────────────────────────────────────────────────────────────

    public static class GorillaSkins {

        private static final Map<GorillaVariant, GorillaSkin> REGISTRY = new EnumMap<>(GorillaVariant.class);

        private static ResourceLocation tex(String path) {
            return ResourceLocation.fromNamespaceAndPath(OperationWild.MOD_ID, "textures/entity/gorilla/" + path);
        }

        static {
            register(GorillaVariant.DEFAULT, GorillaSkin.base(tex("gorilla_default.png")));
            register(GorillaVariant.DARK,    GorillaSkin.base(tex("gorilla_dark.png")));
            register(GorillaVariant.SILVER,  GorillaSkin.base(tex("gorilla_silver.png")));
            register(GorillaVariant.ALBINOS, GorillaSkin.base(tex("gorilla_albinos.png")));
        }

        public static void register(GorillaVariant variant, GorillaSkin skin) {
            REGISTRY.put(variant, skin);
        }

        public static GorillaSkin get(GorillaVariant variant) {
            return REGISTRY.getOrDefault(variant, REGISTRY.get(GorillaVariant.DEFAULT));
        }

        public static void registerAllLayerDefinitions(EntityRenderersEvent.RegisterLayerDefinitions event) {
            REGISTRY.values().stream()
                    .distinct()
                    .forEach(skin -> skin.getModelLayer().ifPresent(layer ->
                            skin.getLayerDefinitionSupplier().ifPresent(supplier ->
                                    event.registerLayerDefinition(layer, supplier)
                            )
                    ));
        }
    }

    public static class HippopotamusSkins {

        private static final Map<HippopotamusVariant, HippopotamusSkin> REGISTRY = new EnumMap<>(HippopotamusVariant.class);

        private static ResourceLocation tex(String path) {
            return ResourceLocation.fromNamespaceAndPath(OperationWild.MOD_ID, "textures/entity/hippopotamus/" + path);
        }

        static {
            register(HippopotamusVariant.DEFAULT, HippopotamusSkin.base(tex("hippopotamus_default.png")));
        }

        public static void register(HippopotamusVariant variant, HippopotamusSkin skin) {
            REGISTRY.put(variant, skin);
        }

        public static HippopotamusSkin get(HippopotamusVariant variant) {
            return REGISTRY.getOrDefault(variant, REGISTRY.get(HippopotamusVariant.DEFAULT));
        }

        public static void registerAllLayerDefinitions(EntityRenderersEvent.RegisterLayerDefinitions event) {
            REGISTRY.values().stream()
                    .distinct()
                    .forEach(skin -> skin.getModelLayer().ifPresent(layer ->
                            skin.getLayerDefinitionSupplier().ifPresent(supplier ->
                                    event.registerLayerDefinition(layer, supplier)
                            )
                    ));
        }
    }

    public static class KomodoDragonSkins {

        private static final Map<KomodoDragonVariant, KomodoDragonSkin> REGISTRY = new EnumMap<>(KomodoDragonVariant.class);

        private static ResourceLocation tex(String path) {
            return ResourceLocation.fromNamespaceAndPath(OperationWild.MOD_ID, "textures/entity/komodo_dragon/" + path);
        }

        static {
            register(KomodoDragonVariant.DEFAULT, KomodoDragonSkin.base(tex("komodo_dragon_default.png")));
            register(KomodoDragonVariant.GREEN, KomodoDragonSkin.base(tex("komodo_dragon_green.png")));
            register(KomodoDragonVariant.RED, KomodoDragonSkin.base(tex("komodo_dragon_red.png")));
        }

        public static void register(KomodoDragonVariant variant, KomodoDragonSkin skin) {
            REGISTRY.put(variant, skin);
        }

        public static KomodoDragonSkin get(KomodoDragonVariant variant) {
            return REGISTRY.getOrDefault(variant, REGISTRY.get(KomodoDragonVariant.DEFAULT));
        }

        public static void registerAllLayerDefinitions(EntityRenderersEvent.RegisterLayerDefinitions event) {
            REGISTRY.values().stream()
                    .distinct()
                    .forEach(skin -> skin.getModelLayer().ifPresent(layer ->
                            skin.getLayerDefinitionSupplier().ifPresent(supplier ->
                                    event.registerLayerDefinition(layer, supplier)
                            )
                    ));
        }
    }

    public static class CassowarySkins {

        private static final Map<CassowaryVariant, CassowarySkin> REGISTRY = new EnumMap<>(CassowaryVariant.class);

        private static ResourceLocation tex(String path) {
            return ResourceLocation.fromNamespaceAndPath(OperationWild.MOD_ID, "textures/entity/cassowary/" + path);
        }

        static {
            register(CassowaryVariant.DEFAULT, CassowarySkin.base(tex("cassowary_default.png")));
            register(CassowaryVariant.BLACK, CassowarySkin.base(tex("cassowary_black.png")));
            register(CassowaryVariant.BROWN, CassowarySkin.base(tex("cassowary_brown.png")));
        }

        public static void register(CassowaryVariant variant, CassowarySkin skin) {
            REGISTRY.put(variant, skin);
        }

        public static CassowarySkin get(CassowaryVariant variant) {
            return REGISTRY.getOrDefault(variant, REGISTRY.get(CassowaryVariant.DEFAULT));
        }

        public static void registerAllLayerDefinitions(EntityRenderersEvent.RegisterLayerDefinitions event) {
            REGISTRY.values().stream()
                    .distinct()
                    .forEach(skin -> skin.getModelLayer().ifPresent(layer ->
                            skin.getLayerDefinitionSupplier().ifPresent(supplier ->
                                    event.registerLayerDefinition(layer, supplier)
                            )
                    ));
        }
    }

    public static class PrayingMantisSkins {

        private static final Map<PrayingMantisVariant, PrayingMantisSkin> REGISTRY = new EnumMap<>(PrayingMantisVariant.class);

        private static ResourceLocation tex(String path) {
            return ResourceLocation.fromNamespaceAndPath(OperationWild.MOD_ID, "textures/entity/praying_mantis/" + path);
        }

        static {
            register(PrayingMantisVariant.DEFAULT, PrayingMantisSkin.base(tex("praying_mantis_default.png")));
            register(PrayingMantisVariant.BROWN, PrayingMantisSkin.base(tex("praying_mantis_brown.png")));
            register(PrayingMantisVariant.PINK, PrayingMantisSkin.base(tex("praying_mantis_pink.png")));
        }

        public static void register(PrayingMantisVariant variant, PrayingMantisSkin skin) {
            REGISTRY.put(variant, skin);
        }

        public static PrayingMantisSkin get(PrayingMantisVariant variant) {
            return REGISTRY.getOrDefault(variant, REGISTRY.get(PrayingMantisVariant.DEFAULT));
        }

        public static void registerAllLayerDefinitions(EntityRenderersEvent.RegisterLayerDefinitions event) {
            REGISTRY.values().stream()
                    .distinct()
                    .forEach(skin -> skin.getModelLayer().ifPresent(layer ->
                            skin.getLayerDefinitionSupplier().ifPresent(supplier ->
                                    event.registerLayerDefinition(layer, supplier)
                            )
                    ));
        }
    }

    public static class SpiderCrabSkins {

        private static final Map<SpiderCrabVariant, SpiderCrabSkin> REGISTRY = new EnumMap<>(SpiderCrabVariant.class);

        private static ResourceLocation tex(String path) {
            return ResourceLocation.fromNamespaceAndPath(OperationWild.MOD_ID, "textures/entity/spider_crab/" + path);
        }

        static {
            register(SpiderCrabVariant.DEFAULT, SpiderCrabSkin.base(tex("spider_crab_default.png")));
            register(SpiderCrabVariant.RED, SpiderCrabSkin.base(tex("spider_crab_red.png")));
            register(SpiderCrabVariant.BROWN, SpiderCrabSkin.base(tex("spider_crab_brown.png")));
            register(SpiderCrabVariant.PINK, SpiderCrabSkin.base(tex("spider_crab_pink.png")));
        }

        public static void register(SpiderCrabVariant variant, SpiderCrabSkin skin) {
            REGISTRY.put(variant, skin);
        }

        public static SpiderCrabSkin get(SpiderCrabVariant variant) {
            return REGISTRY.getOrDefault(variant, REGISTRY.get(SpiderCrabVariant.DEFAULT));
        }

        public static void registerAllLayerDefinitions(EntityRenderersEvent.RegisterLayerDefinitions event) {
            REGISTRY.values().stream()
                    .distinct()
                    .forEach(skin -> skin.getModelLayer().ifPresent(layer ->
                            skin.getLayerDefinitionSupplier().ifPresent(supplier ->
                                    event.registerLayerDefinition(layer, supplier)
                            )
                    ));
        }
    }

    public static class CentipedeSkins {

        private static final Map<CentipedeVariant, CentipedeSkin> REGISTRY = new EnumMap<>(CentipedeVariant.class);

        private static ResourceLocation tex(String path) {
            return ResourceLocation.fromNamespaceAndPath(OperationWild.MOD_ID, "textures/entity/centipede/" + path);
        }

        static {
            register(CentipedeVariant.DEFAULT, CentipedeSkin.base(tex("centipede_default.png")));
            register(CentipedeVariant.RED, CentipedeSkin.base(tex("centipede_red.png")));
            register(CentipedeVariant.GREEN, CentipedeSkin.base(tex("centipede_green.png")));
            register(CentipedeVariant.ORANGE, CentipedeSkin.base(tex("centipede_orange.png")));
        }

        public static void register(CentipedeVariant variant, CentipedeSkin skin) {
            REGISTRY.put(variant, skin);
        }

        public static CentipedeSkin get(CentipedeVariant variant) {
            return REGISTRY.getOrDefault(variant, REGISTRY.get(CentipedeVariant.DEFAULT));
        }

        public static void registerAllLayerDefinitions(EntityRenderersEvent.RegisterLayerDefinitions event) {
            REGISTRY.values().stream()
                    .distinct()
                    .forEach(skin -> skin.getModelLayer().ifPresent(layer ->
                            skin.getLayerDefinitionSupplier().ifPresent(supplier ->
                                    event.registerLayerDefinition(layer, supplier)
                            )
                    ));
        }
    }

    public static class EmperorScorpionSkins {

        private static final Map<EmperorScorpionVariant, EmperorScorpionSkin> REGISTRY = new EnumMap<>(EmperorScorpionVariant.class);

        private static ResourceLocation tex(String path) {
            return ResourceLocation.fromNamespaceAndPath(OperationWild.MOD_ID, "textures/entity/emperor_scorpion/" + path);
        }

        static {
            register(EmperorScorpionVariant.DEFAULT, EmperorScorpionSkin.base(tex("emperor_scorpion_default.png")));
            register(EmperorScorpionVariant.RED, EmperorScorpionSkin.base(tex("emperor_scorpion_red.png")));
            register(EmperorScorpionVariant.BLUE, EmperorScorpionSkin.base(tex("emperor_scorpion_blue.png")));
            register(EmperorScorpionVariant.BROWN, EmperorScorpionSkin.base(tex("emperor_scorpion_brown.png")));
        }

        public static void register(EmperorScorpionVariant variant, EmperorScorpionSkin skin) {
            REGISTRY.put(variant, skin);
        }

        public static EmperorScorpionSkin get(EmperorScorpionVariant variant) {
            return REGISTRY.getOrDefault(variant, REGISTRY.get(EmperorScorpionVariant.DEFAULT));
        }

        public static void registerAllLayerDefinitions(EntityRenderersEvent.RegisterLayerDefinitions event) {
            REGISTRY.values().stream()
                    .distinct()
                    .forEach(skin -> skin.getModelLayer().ifPresent(layer ->
                            skin.getLayerDefinitionSupplier().ifPresent(supplier ->
                                    event.registerLayerDefinition(layer, supplier)
                            )
                    ));
        }
    }

    public static class MooseSkins {

        private static final Map<MooseVariant, MooseSkin> REGISTRY = new EnumMap<>(MooseVariant.class);

        private static ResourceLocation tex(String path) {
            return ResourceLocation.fromNamespaceAndPath(OperationWild.MOD_ID, "textures/entity/moose/" + path);
        }

        static {
            register(MooseVariant.DEFAULT, MooseSkin.base(tex("moose_default.png")));
            register(MooseVariant.BLACK, MooseSkin.base(tex("moose_black.png")));
            register(MooseVariant.RUSSET, MooseSkin.base(tex("moose_russet.png")));
        }

        public static void register(MooseVariant variant, MooseSkin skin) {
            REGISTRY.put(variant, skin);
        }

        public static MooseSkin get(MooseVariant variant) {
            return REGISTRY.getOrDefault(variant, REGISTRY.get(MooseVariant.DEFAULT));
        }

        public static void registerAllLayerDefinitions(EntityRenderersEvent.RegisterLayerDefinitions event) {
            REGISTRY.values().stream()
                    .distinct()
                    .forEach(skin -> skin.getModelLayer().ifPresent(layer ->
                            skin.getLayerDefinitionSupplier().ifPresent(supplier ->
                                    event.registerLayerDefinition(layer, supplier)
                            )
                    ));
        }
    }

    public static class BuffaloSkins {

        private static final Map<BuffaloVariant, BuffaloSkin> REGISTRY = new EnumMap<>(BuffaloVariant.class);

        private static ResourceLocation tex(String path) {
            return ResourceLocation.fromNamespaceAndPath(OperationWild.MOD_ID, "textures/entity/buffalo/" + path);
        }

        static {
            register(BuffaloVariant.DEFAULT, BuffaloSkin.base(tex("buffalo_default.png")));
            register(BuffaloVariant.BROWN, BuffaloSkin.base(tex("buffalo_brown.png")));
            register(BuffaloVariant.GREY, BuffaloSkin.base(tex("buffalo_grey.png")));
            register(BuffaloVariant.RUSSET, BuffaloSkin.base(tex("buffalo_russet.png")));
        }

        public static void register(BuffaloVariant variant, BuffaloSkin skin) {
            REGISTRY.put(variant, skin);
        }

        public static BuffaloSkin get(BuffaloVariant variant) {
            return REGISTRY.getOrDefault(variant, REGISTRY.get(BuffaloVariant.DEFAULT));
        }

        public static void registerAllLayerDefinitions(EntityRenderersEvent.RegisterLayerDefinitions event) {
            REGISTRY.values().stream()
                    .distinct()
                    .forEach(skin -> skin.getModelLayer().ifPresent(layer ->
                            skin.getLayerDefinitionSupplier().ifPresent(supplier ->
                                    event.registerLayerDefinition(layer, supplier)
                            )
                    ));
        }
    }

    public static class RhinocerosSkins {

        private static final Map<RhinocerosVariant, RhinocerosSkin> REGISTRY = new EnumMap<>(RhinocerosVariant.class);

        private static ResourceLocation tex(String path) {
            return ResourceLocation.fromNamespaceAndPath(OperationWild.MOD_ID, "textures/entity/rhinoceros/" + path);
        }

        static {
            register(RhinocerosVariant.DEFAULT, RhinocerosSkin.base(tex("rhinoceros_default.png")));
            register(RhinocerosVariant.LIGHT, RhinocerosSkin.base(tex("rhinoceros_light.png")));
            register(RhinocerosVariant.RED, RhinocerosSkin.base(tex("rhinoceros_red.png")));
        }

        public static void register(RhinocerosVariant variant, RhinocerosSkin skin) {
            REGISTRY.put(variant, skin);
        }

        public static RhinocerosSkin get(RhinocerosVariant variant) {
            return REGISTRY.getOrDefault(variant, REGISTRY.get(RhinocerosVariant.DEFAULT));
        }

        public static void registerAllLayerDefinitions(EntityRenderersEvent.RegisterLayerDefinitions event) {
            REGISTRY.values().stream()
                    .distinct()
                    .forEach(skin -> skin.getModelLayer().ifPresent(layer ->
                            skin.getLayerDefinitionSupplier().ifPresent(supplier ->
                                    event.registerLayerDefinition(layer, supplier)
                            )
                    ));
        }
    }

    public static class OrangutanSkins {

        private static final Map<OrangutanVariant, OrangutanSkin> REGISTRY = new EnumMap<>(OrangutanVariant.class);

        private static ResourceLocation tex(String path) {
            return ResourceLocation.fromNamespaceAndPath(OperationWild.MOD_ID, "textures/entity/orangutan/" + path);
        }

        static {
            register(OrangutanVariant.DEFAULT, OrangutanSkin.base(tex("orangutan_default.png")));
            register(OrangutanVariant.SUMATRA, OrangutanSkin.base(tex("orangutan_sumatra.png")));
            register(OrangutanVariant.DARK, OrangutanSkin.base(tex("orangutan_dark.png")));
        }

        public static void register(OrangutanVariant variant, OrangutanSkin skin) {
            REGISTRY.put(variant, skin);
        }

        public static OrangutanSkin get(OrangutanVariant variant) {
            return REGISTRY.getOrDefault(variant, REGISTRY.get(OrangutanVariant.DEFAULT));
        }

        public static void registerAllLayerDefinitions(EntityRenderersEvent.RegisterLayerDefinitions event) {
            REGISTRY.values().stream()
                    .distinct()
                    .forEach(skin -> skin.getModelLayer().ifPresent(layer ->
                            skin.getLayerDefinitionSupplier().ifPresent(supplier ->
                                    event.registerLayerDefinition(layer, supplier)
                            )
                    ));
        }
    }

    public static class WalrusSkins {

        private static final Map<WalrusVariant, WalrusSkin> REGISTRY = new EnumMap<>(WalrusVariant.class);

        private static ResourceLocation tex(String path) {
            return ResourceLocation.fromNamespaceAndPath(OperationWild.MOD_ID, "textures/entity/walrus/" + path);
        }

        static {
            register(WalrusVariant.DEFAULT, WalrusSkin.base(tex("walrus_default.png")));
            register(WalrusVariant.DARK, WalrusSkin.base(tex("walrus_dark.png")));
        }

        public static void register(WalrusVariant variant, WalrusSkin skin) {
            REGISTRY.put(variant, skin);
        }

        public static WalrusSkin get(WalrusVariant variant) {
            return REGISTRY.getOrDefault(variant, REGISTRY.get(WalrusVariant.DEFAULT));
        }

        public static void registerAllLayerDefinitions(EntityRenderersEvent.RegisterLayerDefinitions event) {
            REGISTRY.values().stream()
                    .distinct()
                    .forEach(skin -> skin.getModelLayer().ifPresent(layer ->
                            skin.getLayerDefinitionSupplier().ifPresent(supplier ->
                                    event.registerLayerDefinition(layer, supplier)
                            )
                    ));
        }
    }

    public static class MantaSkins {

        private static final Map<MantaVariant, MantaSkin> REGISTRY = new EnumMap<>(MantaVariant.class);

        private static ResourceLocation tex(String path) {
            return ResourceLocation.fromNamespaceAndPath(OperationWild.MOD_ID, "textures/entity/manta/" + path);
        }

        static {
            register(MantaVariant.DEFAULT, MantaSkin.base(tex("manta_default.png")));
            register(MantaVariant.AQUA, MantaSkin.base(tex("manta_aqua.png")));
            register(MantaVariant.DARK, MantaSkin.base(tex("manta_dark.png")));
        }

        public static void register(MantaVariant variant, MantaSkin skin) {
            REGISTRY.put(variant, skin);
        }

        public static MantaSkin get(MantaVariant variant) {
            return REGISTRY.getOrDefault(variant, REGISTRY.get(MantaVariant.DEFAULT));
        }

        public static void registerAllLayerDefinitions(EntityRenderersEvent.RegisterLayerDefinitions event) {
            REGISTRY.values().stream()
                    .distinct()
                    .forEach(skin -> skin.getModelLayer().ifPresent(layer ->
                            skin.getLayerDefinitionSupplier().ifPresent(supplier ->
                                    event.registerLayerDefinition(layer, supplier)
                            )
                    ));
        }
    }

    public static class OarfishSkins {

        private static final Map<OarfishVariant, OarfishSkin> REGISTRY = new EnumMap<>(OarfishVariant.class);

        private static ResourceLocation tex(String path) {
            return ResourceLocation.fromNamespaceAndPath(OperationWild.MOD_ID, "textures/entity/oarfish/" + path);
        }

        static {
            register(OarfishVariant.DEFAULT, OarfishSkin.base(tex("oarfish_default.png")));
            register(OarfishVariant.PEARL, OarfishSkin.base(tex("oarfish_pearl.png")));
        }

        public static void register(OarfishVariant variant, OarfishSkin skin) {
            REGISTRY.put(variant, skin);
        }

        public static OarfishSkin get(OarfishVariant variant) {
            return REGISTRY.getOrDefault(variant, REGISTRY.get(OarfishVariant.DEFAULT));
        }

        public static void registerAllLayerDefinitions(EntityRenderersEvent.RegisterLayerDefinitions event) {
            REGISTRY.values().stream()
                    .distinct()
                    .forEach(skin -> skin.getModelLayer().ifPresent(layer ->
                            skin.getLayerDefinitionSupplier().ifPresent(supplier ->
                                    event.registerLayerDefinition(layer, supplier)
                            )
                    ));
        }
    }

    public static class SlothSkins {

        private static final Map<SlothVariant, SlothSkin> REGISTRY = new EnumMap<>(SlothVariant.class);

        private static ResourceLocation tex(String path) {
            return ResourceLocation.fromNamespaceAndPath(OperationWild.MOD_ID, "textures/entity/sloth/" + path);
        }

        static {
            register(SlothVariant.DEFAULT, SlothSkin.base(tex("sloth_default.png")));
            register(SlothVariant.GREY, SlothSkin.base(tex("sloth_grey.png")));
        }

        public static void register(SlothVariant variant, SlothSkin skin) {
            REGISTRY.put(variant, skin);
        }

        public static SlothSkin get(SlothVariant variant) {
            return REGISTRY.getOrDefault(variant, REGISTRY.get(SlothVariant.DEFAULT));
        }

        public static void registerAllLayerDefinitions(EntityRenderersEvent.RegisterLayerDefinitions event) {
            REGISTRY.values().stream()
                    .distinct()
                    .forEach(skin -> skin.getModelLayer().ifPresent(layer ->
                            skin.getLayerDefinitionSupplier().ifPresent(supplier ->
                                    event.registerLayerDefinition(layer, supplier)
                            )
                    ));
        }
    }

    public static class JellyfishSkins {

        private static final Map<JellyfishVariant, JellyfishSkin> REGISTRY = new EnumMap<>(JellyfishVariant.class);

        private static ResourceLocation tex(String path) {
            return ResourceLocation.fromNamespaceAndPath(OperationWild.MOD_ID, "textures/entity/jellyfish/" + path);
        }

        static {
            for (JellyfishVariant variant : JellyfishVariant.values()) {
                register(variant, JellyfishSkin.base(tex("jellyfish_" + variant.name().toLowerCase(java.util.Locale.ROOT) + ".png")));
            }
        }

        public static void register(JellyfishVariant variant, JellyfishSkin skin) {
            REGISTRY.put(variant, skin);
        }

        public static JellyfishSkin get(JellyfishVariant variant) {
            return REGISTRY.getOrDefault(variant, REGISTRY.get(JellyfishVariant.DEFAULT));
        }

        public static void registerAllLayerDefinitions(EntityRenderersEvent.RegisterLayerDefinitions event) {
            REGISTRY.values().stream()
                    .distinct()
                    .forEach(skin -> skin.getModelLayer().ifPresent(layer ->
                            skin.getLayerDefinitionSupplier().ifPresent(supplier ->
                                    event.registerLayerDefinition(layer, supplier)
                            )
                    ));
        }
    }

    public static class MoleSkins {

        private static final Map<MoleVariant, MoleSkin> REGISTRY = new EnumMap<>(MoleVariant.class);

        private static ResourceLocation tex(String path) {
            return ResourceLocation.fromNamespaceAndPath(OperationWild.MOD_ID, "textures/entity/mole/" + path);
        }

        static {
            register(MoleVariant.DEFAULT, MoleSkin.base(tex("mole_default.png")));
            register(MoleVariant.BROWN, MoleSkin.base(tex("mole_brown.png")));
            register(MoleVariant.FADED, MoleSkin.base(tex("mole_faded.png")));
            register(MoleVariant.DARK, MoleSkin.base(tex("mole_dark.png")));
        }

        public static void register(MoleVariant variant, MoleSkin skin) {
            REGISTRY.put(variant, skin);
        }

        public static MoleSkin get(MoleVariant variant) {
            return REGISTRY.getOrDefault(variant, REGISTRY.get(MoleVariant.DEFAULT));
        }

        public static void registerAllLayerDefinitions(EntityRenderersEvent.RegisterLayerDefinitions event) {
            REGISTRY.values().stream()
                    .distinct()
                    .forEach(skin -> skin.getModelLayer().ifPresent(layer ->
                            skin.getLayerDefinitionSupplier().ifPresent(supplier ->
                                    event.registerLayerDefinition(layer, supplier)
                            )
                    ));
        }
    }

    public static class FennecSkins {

        private static final Map<FennecVariant, FennecSkin> REGISTRY = new EnumMap<>(FennecVariant.class);

        private static ResourceLocation tex(String path) {
            return ResourceLocation.fromNamespaceAndPath(OperationWild.MOD_ID, "textures/entity/fennec/" + path);
        }

        static {
            register(FennecVariant.DEFAULT, FennecSkin.base(tex("fennec_default.png")));
            register(FennecVariant.RED, FennecSkin.base(tex("fennec_red.png")));
        }

        public static void register(FennecVariant variant, FennecSkin skin) {
            REGISTRY.put(variant, skin);
        }

        public static FennecSkin get(FennecVariant variant) {
            return REGISTRY.getOrDefault(variant, REGISTRY.get(FennecVariant.DEFAULT));
        }

        public static void registerAllLayerDefinitions(EntityRenderersEvent.RegisterLayerDefinitions event) {
            REGISTRY.values().stream()
                    .distinct()
                    .forEach(skin -> skin.getModelLayer().ifPresent(layer ->
                            skin.getLayerDefinitionSupplier().ifPresent(supplier ->
                                    event.registerLayerDefinition(layer, supplier)
                            )
                    ));
        }
    }

    public static class HammerheadSharkSkins {

        private static final Map<HammerheadSharkVariant, HammerheadSharkSkin> REGISTRY = new EnumMap<>(HammerheadSharkVariant.class);

        private static ResourceLocation tex(String path) {
            return ResourceLocation.fromNamespaceAndPath(OperationWild.MOD_ID, "textures/entity/hammerhead_shark/" + path);
        }

        static {
            register(HammerheadSharkVariant.DEFAULT, HammerheadSharkSkin.base(tex("hammerhead_shark_default.png")));
            register(HammerheadSharkVariant.GREY, HammerheadSharkSkin.base(tex("hammerhead_shark_grey.png")));
            register(HammerheadSharkVariant.BLUE, HammerheadSharkSkin.base(tex("hammerhead_shark_blue.png")));
        }

        public static void register(HammerheadSharkVariant variant, HammerheadSharkSkin skin) {
            REGISTRY.put(variant, skin);
        }

        public static HammerheadSharkSkin get(HammerheadSharkVariant variant) {
            return REGISTRY.getOrDefault(variant, REGISTRY.get(HammerheadSharkVariant.DEFAULT));
        }

        public static void registerAllLayerDefinitions(EntityRenderersEvent.RegisterLayerDefinitions event) {
            REGISTRY.values().stream()
                    .distinct()
                    .forEach(skin -> skin.getModelLayer().ifPresent(layer ->
                            skin.getLayerDefinitionSupplier().ifPresent(supplier ->
                                    event.registerLayerDefinition(layer, supplier)
                            )
                    ));
        }
    }

    public static class VultureSkins {

        private static final Map<VultureVariant, VultureSkin> REGISTRY = new EnumMap<>(VultureVariant.class);

        private static ResourceLocation tex(String path) {
            return ResourceLocation.fromNamespaceAndPath(OperationWild.MOD_ID, "textures/entity/vulture/" + path);
        }

        static {
            register(VultureVariant.DEFAULT, VultureSkin.base(tex("vulture_default.png")));
            register(VultureVariant.GRIFFON, VultureSkin.base(tex("vulture_griffon.png")));
            register(VultureVariant.CINEREOUS, VultureSkin.base(tex("vulture_cinereous.png")));
        }

        public static void register(VultureVariant variant, VultureSkin skin) {
            REGISTRY.put(variant, skin);
        }

        public static VultureSkin get(VultureVariant variant) {
            return REGISTRY.getOrDefault(variant, REGISTRY.get(VultureVariant.DEFAULT));
        }

        public static void registerAllLayerDefinitions(EntityRenderersEvent.RegisterLayerDefinitions event) {
            REGISTRY.values().stream()
                    .distinct()
                    .forEach(skin -> skin.getModelLayer().ifPresent(layer ->
                            skin.getLayerDefinitionSupplier().ifPresent(supplier ->
                                    event.registerLayerDefinition(layer, supplier)
                            )
                    ));
        }
    }

    public static class LionSkins {

        private static final Map<LionVariant, LionSkin> REGISTRY = new EnumMap<>(LionVariant.class);

        private static ResourceLocation tex(String path) {
            return ResourceLocation.fromNamespaceAndPath(OperationWild.MOD_ID, "textures/entity/lion/" + path);
        }

        static {
            register(LionVariant.DEFAULT, LionSkin.base(tex("lion_default.png"), tex("lioness_default.png")));
            register(LionVariant.ALBINO, LionSkin.base(tex("lion_white.png"), tex("lioness_white.png")));
        }

        public static void register(LionVariant variant, LionSkin skin) {
            REGISTRY.put(variant, skin);
        }

        public static LionSkin get(LionVariant variant) {
            return REGISTRY.getOrDefault(variant, REGISTRY.get(LionVariant.DEFAULT));
        }

        public static void registerAllLayerDefinitions(EntityRenderersEvent.RegisterLayerDefinitions event) {
            REGISTRY.values().stream()
                    .distinct()
                    .forEach(skin -> skin.getModelLayer().ifPresent(layer ->
                            skin.getLayerDefinitionSupplier().ifPresent(supplier ->
                                    event.registerLayerDefinition(layer, supplier)
                            )
                    ));
        }
    }

    public static class RedPandaSkins {

        private static final Map<RedPandaVariant, RedPandaSkin> REGISTRY = new EnumMap<>(RedPandaVariant.class);

        private static ResourceLocation tex(String path) {
            return ResourceLocation.fromNamespaceAndPath(OperationWild.MOD_ID, "textures/entity/red_panda/" + path);
        }

        static {
            register(RedPandaVariant.DEFAULT, RedPandaSkin.base(tex("red_panda_default.png")));
            register(RedPandaVariant.RED,     RedPandaSkin.base(tex("red_panda_red.png")));
            register(RedPandaVariant.BROWN,   RedPandaSkin.base(tex("red_panda_brown.png")));

            register(RedPandaVariant.Cosmetics.GOLD.variant, RedPandaSkin.base(tex("skins/red_panda_skin_gold.png")));
        }

        public static void register(RedPandaVariant variant, RedPandaSkin skin) {
            REGISTRY.put(variant, skin);
        }

        public static RedPandaSkin get(RedPandaVariant variant) {
            return REGISTRY.getOrDefault(variant, REGISTRY.get(RedPandaVariant.DEFAULT));
        }

        public static void registerAllLayerDefinitions(EntityRenderersEvent.RegisterLayerDefinitions event) {
            REGISTRY.values().stream()
                    .distinct()
                    .forEach(skin -> skin.getModelLayer().ifPresent(layer ->
                            skin.getLayerDefinitionSupplier().ifPresent(supplier ->
                                    event.registerLayerDefinition(layer, supplier)
                            )
                    ));
        }
    }

    // ──────────────────────────────────────────────────────────────────────────
    //  CROCODILE SKINS
    // ──────────────────────────────────────────────────────────────────────────

    public static class CrocodileSkins {

        private static final Map<CrocodileVariant, CrocodileSkin> REGISTRY = new EnumMap<>(CrocodileVariant.class);

        private static ResourceLocation tex(String path) {
            return ResourceLocation.fromNamespaceAndPath(OperationWild.MOD_ID, "textures/entity/crocodile/" + path);
        }

        static {
            // --- Base skins: texture swap only ---
            register(CrocodileVariant.DEFAULT, CrocodileSkin.base(tex("crocodile_default.png")));
            register(CrocodileVariant.GREEN,   CrocodileSkin.base(tex("crocodile_green.png")));
            register(CrocodileVariant.DARK,    CrocodileSkin.base(tex("crocodile_dark.png")));

            // --- SKIN_GOLD: base model + glowing overlay layer ---
            register(CrocodileVariant.Cosmetics.GOLD.variant, new GoldCrocodileSkin());

            register(CrocodileVariant.Cosmetics.VERMILION_GUARDIAN.variant, new VermilionGuardianCrocodileSkin());
            register(CrocodileVariant.Cosmetics.TOY.variant, new ToyCrocodileSkin());

        }

        public static void register(CrocodileVariant variant, CrocodileSkin skin) {
            REGISTRY.put(variant, skin);
        }

        public static CrocodileSkin get(CrocodileVariant variant) {
            return REGISTRY.getOrDefault(variant, REGISTRY.get(CrocodileVariant.DEFAULT));
        }

        /**
         * Called from ModClientEventBusEvents to register model layers declared by skins.
         * No need to touch that file when adding new skins with model layers.
         */
        public static void registerAllLayerDefinitions(EntityRenderersEvent.RegisterLayerDefinitions event) {
            REGISTRY.values().stream()
                    .distinct()
                    .forEach(skin -> skin.getModelLayer().ifPresent(layer ->
                            skin.getLayerDefinitionSupplier().ifPresent(supplier ->
                                    event.registerLayerDefinition(layer, supplier)
                            )
                    ));
        }
    }

    // ──────────────────────────────────────────────────────────────────────────
    //  KODIAK SKINS
    // ──────────────────────────────────────────────────────────────────────────

    public static class KodiakSkins {

        private static final Map<KodiakVariant, KodiakSkin> REGISTRY = new EnumMap<>(KodiakVariant.class);

        private static ResourceLocation tex(String path) {
            return ResourceLocation.fromNamespaceAndPath(OperationWild.MOD_ID, "textures/entity/kodiak/" + path);
        }

        static {
            // --- Base skins: texture swap only ---
            register(KodiakVariant.DEFAULT,  KodiakSkin.base(tex("kodiak_default.png")));
            register(KodiakVariant.BLACK,    KodiakSkin.base(tex("kodiak_black.png")));
            register(KodiakVariant.GREY,     KodiakSkin.base(tex("kodiak_grey.png")));

            // --- SKIN_GOLD: base model + glowing overlay layer ---
            register(KodiakVariant.Cosmetics.GOLD.variant,     new GoldKodiakSkin());

            // --- SKIN_SKELETON: base model + glowing overlay layer ---
            register(KodiakVariant.Cosmetics.SKELETON.variant, KodiakSkin.base(tex("kodiak_default.png")));
            // Note: SHADE (skinIndex 3) is not a variant — handled via isShade() in KodiakSkinRenderLayer
        }

        public static void register(KodiakVariant variant, KodiakSkin skin) {
            REGISTRY.put(variant, skin);
        }

        public static KodiakSkin get(KodiakVariant variant) {
            return REGISTRY.getOrDefault(variant, REGISTRY.get(KodiakVariant.DEFAULT));
        }

        /**
         * Called from ModClientEventBusEvents to register model layers declared by skins.
         * No need to touch that file when adding new skins with model layers.
         */
        public static void registerAllLayerDefinitions(EntityRenderersEvent.RegisterLayerDefinitions event) {
            REGISTRY.values().stream()
                    .distinct()
                    .forEach(skin -> skin.getModelLayer().ifPresent(layer ->
                            skin.getLayerDefinitionSupplier().ifPresent(supplier ->
                                    event.registerLayerDefinition(layer, supplier)
                            )
                    ));
        }
    }

    // ──────────────────────────────────────────────────────────────────────────
    //  KANGAROO SKINS
    // ──────────────────────────────────────────────────────────────────────────

    public static class KangarooSkins {

        private static final Map<KangarooVariant, KangarooSkin> REGISTRY = new EnumMap<>(KangarooVariant.class);

        private static ResourceLocation tex(String path) {
            return ResourceLocation.fromNamespaceAndPath(OperationWild.MOD_ID, "textures/entity/kangaroo/" + path);
        }

        static {
            // --- Variantes naturelles : simple swap de texture (les gants de boxe sont un layer permanent) ---
            register(KangarooVariant.DEFAULT, KangarooSkin.base(tex("kangaroo_default.png")));
            register(KangarooVariant.ORANGE,  KangarooSkin.base(tex("kangaroo_orange.png")));
            register(KangarooVariant.BROWN,   KangarooSkin.base(tex("kangaroo_brown.png")));

            // --- SKIN_GOLD : modèle de base + overlay brillant ---
            register(KangarooVariant.Cosmetics.GOLD.variant, new GoldKangarooSkin());
        }

        public static void register(KangarooVariant variant, KangarooSkin skin) {
            REGISTRY.put(variant, skin);
        }

        public static KangarooSkin get(KangarooVariant variant) {
            return REGISTRY.getOrDefault(variant, REGISTRY.get(KangarooVariant.DEFAULT));
        }

        public static void registerAllLayerDefinitions(EntityRenderersEvent.RegisterLayerDefinitions event) {
            REGISTRY.values().stream()
                    .distinct()
                    .forEach(skin -> skin.getModelLayer().ifPresent(layer ->
                            skin.getLayerDefinitionSupplier().ifPresent(supplier ->
                                    event.registerLayerDefinition(layer, supplier)
                            )
                    ));
        }
    }

    // ──────────────────────────────────────────────────────────────────────────
    //  TIGER SKINS
    // ──────────────────────────────────────────────────────────────────────────

    public static class TigerSkins {

        private static final Map<TigerVariant, TigerSkin> REGISTRY = new EnumMap<>(TigerVariant.class);

        // Helper to shorten resource paths
        private static ResourceLocation tex(String path) {
            return ResourceLocation.fromNamespaceAndPath(OperationWild.MOD_ID, "textures/entity/tiger/" + path);
        }

        static {
            // --- Base skins: texture swap only ---
            register(TigerVariant.DEFAULT, TigerSkin.base(tex("tiger_default.png")));
            register(TigerVariant.LIGHT_ORANGE, TigerSkin.base(tex("tiger_light_orange.png")));
            register(TigerVariant.GOLDEN, TigerSkin.base(tex("tiger_golden.png")));
            register(TigerVariant.WHITE, TigerSkin.base(tex("tiger_white.png")));

            // --- SKIN_GOLD: base model + glowing overlay layer ---
            register(TigerVariant.Cosmetics.GOLD.variant, new GoldTigerSkin());

            // --- SKIN_BOSS: overlay ON TOP of the base tiger ---
            // La texture de base est résolue dynamiquement depuis getInitialVariant() du tigre (voir TigerRenderer).
            register(TigerVariant.Cosmetics.BOSS.variant, new BossTigerSkin());
            register(TigerVariant.Cosmetics.PIZZA_CHEF.variant, new PizzaChefTigerSkin());

            // --- SKIN_VIRUS: full model + texture replacement ---
            register(TigerVariant.Cosmetics.VIRUS.variant, new VirusTigerSkin());
            register(TigerVariant.Cosmetics.SEVEN_SEAS.variant, new SevenSeasTigerSkin());
            register(TigerVariant.Cosmetics.SCARLET_PIRATE.variant, new ScarletPirateTigerSkin());
            register(TigerVariant.Cosmetics.CARTOON.variant, new CartoonTigerSkin());
        }

        // ---

        public static void register(TigerVariant variant, TigerSkin skin) {
            REGISTRY.put(variant, skin);
        }

        public static TigerSkin get(TigerVariant variant) {
            return REGISTRY.getOrDefault(variant, REGISTRY.get(TigerVariant.DEFAULT));
        }

        /**
         * Called from ModClientEventBusEvents to register all model layers
         * declared by skins in the registry. No need to touch that file
         * when adding new skins with model layers.
         */
        public static void registerAllLayerDefinitions(EntityRenderersEvent.RegisterLayerDefinitions event) {
            REGISTRY.values().stream()
                    .distinct()
                    .forEach(skin -> skin.getModelLayer().ifPresent(layer ->
                            skin.getLayerDefinitionSupplier().ifPresent(supplier ->
                                    event.registerLayerDefinition(layer, supplier)
                            )
                    ));
        }
    }

    // ──────────────────────────────────────────────────────────────────────────
    //  BOA SKINS
    // ──────────────────────────────────────────────────────────────────────────

    public static class BoaSkins {

        private static final Map<BoaVariant, BoaSkin> REGISTRY = new EnumMap<>(BoaVariant.class);

        private static ResourceLocation tex(String path) {
            return ResourceLocation.fromNamespaceAndPath(OperationWild.MOD_ID, "textures/entity/boa/" + path);
        }

        static {
            register(BoaVariant.DEFAULT, new DefaultBoaSkin());
            register(BoaVariant.YELLOW,  BoaSkin.base(tex("boa_yellow.png")));
            register(BoaVariant.BROWN,   BoaSkin.base(tex("boa_brown.png")));
            register(BoaVariant.DARK,    BoaSkin.base(tex("boa_dark.png")));

            register(BoaVariant.Cosmetics.GOLD.variant, BoaSkin.base(tex("skins/boa_skin_gold.png")));

            // --- Skins REPLACEMENT : modele + texture remplaces (queue incluse) ---
            register(BoaVariant.Cosmetics.LEVIATHAN.variant, new LeviathanBoaSkin());
            register(BoaVariant.Cosmetics.PLUSH.variant,     new PlushBoaSkin());
        }

        public static void register(BoaVariant variant, BoaSkin skin) {
            REGISTRY.put(variant, skin);
        }

        public static BoaSkin get(BoaVariant variant) {
            return REGISTRY.getOrDefault(variant, REGISTRY.get(BoaVariant.DEFAULT));
        }

        public static void registerAllLayerDefinitions(EntityRenderersEvent.RegisterLayerDefinitions event) {
            REGISTRY.values().stream()
                    .distinct()
                    .forEach(skin -> skin.getModelLayer().ifPresent(layer ->
                            skin.getLayerDefinitionSupplier().ifPresent(supplier ->
                                    event.registerLayerDefinition(layer, supplier)
                            )
                    ));
        }
    }

    public static class ColossalSquidSkins {

        private static final Map<ColossalSquidVariant, ColossalSquidSkin> REGISTRY = new EnumMap<>(ColossalSquidVariant.class);

        private static ResourceLocation tex(String path) {
            return ResourceLocation.fromNamespaceAndPath(OperationWild.MOD_ID, "textures/entity/colossal_squid/" + path);
        }

        static {
            register(ColossalSquidVariant.DEFAULT, ColossalSquidSkin.base(tex("colossal_squid_default.png")));
            register(ColossalSquidVariant.RED, ColossalSquidSkin.base(tex("colossal_squid_red.png")));
            register(ColossalSquidVariant.BROWN, ColossalSquidSkin.base(tex("colossal_squid_brown.png")));
            register(ColossalSquidVariant.PURPLE, ColossalSquidSkin.base(tex("colossal_squid_purple.png")));
        }

        public static void register(ColossalSquidVariant variant, ColossalSquidSkin skin) {
            REGISTRY.put(variant, skin);
        }

        public static ColossalSquidSkin get(ColossalSquidVariant variant) {
            return REGISTRY.getOrDefault(variant, REGISTRY.get(ColossalSquidVariant.DEFAULT));
        }

        public static void registerAllLayerDefinitions(EntityRenderersEvent.RegisterLayerDefinitions event) {
            REGISTRY.values().stream()
                    .distinct()
                    .forEach(skin -> skin.getModelLayer().ifPresent(layer ->
                            skin.getLayerDefinitionSupplier().ifPresent(supplier ->
                                    event.registerLayerDefinition(layer, supplier)
                            )
                    ));
        }
    }

    public static class OrcaSkins {

        private static final Map<OrcaVariant, OrcaSkin> REGISTRY = new EnumMap<>(OrcaVariant.class);

        private static ResourceLocation tex(String path) {
            return ResourceLocation.fromNamespaceAndPath(OperationWild.MOD_ID, "textures/entity/orca/" + path);
        }

        static {
            // --- Base skins: texture swap only ---
            register(OrcaVariant.DEFAULT,  OrcaSkin.base(tex("orca_default.png")));
            register(OrcaVariant.BLACK,    OrcaSkin.base(tex("orca_black.png")));
            register(OrcaVariant.AQUA,     OrcaSkin.base(tex("orca_aqua.png")));

            // --- SKIN_GOLD: base model + glowing overlay layer ---

            // --- SKIN_SKELETON: base model + glowing overlay layer ---
            // Note: SHADE (skinIndex 3) is not a variant — handled via isShade() in KodiakSkinRenderLayer
        }

        public static void register(OrcaVariant variant, OrcaSkin skin) {
            REGISTRY.put(variant, skin);
        }

        public static OrcaSkin get(OrcaVariant variant) {
            return REGISTRY.getOrDefault(variant, REGISTRY.get(OrcaVariant.DEFAULT));
        }

        /**
         * Called from ModClientEventBusEvents to register model layers declared by skins.
         * No need to touch that file when adding new skins with model layers.
         */
        public static void registerAllLayerDefinitions(EntityRenderersEvent.RegisterLayerDefinitions event) {
            REGISTRY.values().stream()
                    .distinct()
                    .forEach(skin -> skin.getModelLayer().ifPresent(layer ->
                            skin.getLayerDefinitionSupplier().ifPresent(supplier ->
                                    event.registerLayerDefinition(layer, supplier)
                            )
                    ));
        }
    }

    // ──────────────────────────────────────────────────────────────────────────
    //  ELEPHANT SKINS
    // ──────────────────────────────────────────────────────────────────────────

    public static class ElephantSkins {

        private static final Map<ElephantVariant, ElephantSkin> REGISTRY = new EnumMap<>(ElephantVariant.class);

        private static ResourceLocation tex(String path) {
            return ResourceLocation.fromNamespaceAndPath(OperationWild.MOD_ID, "textures/entity/elephant/" + path);
        }

        static {
            // --- Base skins: texture swap only ---
            register(ElephantVariant.DEFAULT, ElephantSkin.base(tex("elephant_default.png")));
            register(ElephantVariant.GREY,    ElephantSkin.base(tex("elephant_grey.png")));
            register(ElephantVariant.PINK,    ElephantSkin.base(tex("elephant_pink.png")));

            // --- Cosmétiques : texture + calque émissif ---
            register(ElephantVariant.Cosmetics.GOLD.variant,   new GoldElephantSkin());
            register(ElephantVariant.Cosmetics.DEMON.variant,  ElephantSkin.base(tex("elephant_default.png")));
            register(ElephantVariant.Cosmetics.ZOMBIE.variant, ElephantSkin.base(tex("elephant_default.png")));
        }

        public static void register(ElephantVariant variant, ElephantSkin skin) {
            REGISTRY.put(variant, skin);
        }

        public static ElephantSkin get(ElephantVariant variant) {
            return REGISTRY.getOrDefault(variant, REGISTRY.get(ElephantVariant.DEFAULT));
        }

        /**
         * Called from ModClientEventBusEvents to register model layers declared by skins.
         * No need to touch that file when adding new skins with model layers.
         */
        public static void registerAllLayerDefinitions(EntityRenderersEvent.RegisterLayerDefinitions event) {
            REGISTRY.values().stream()
                    .distinct()
                    .forEach(skin -> skin.getModelLayer().ifPresent(layer ->
                            skin.getLayerDefinitionSupplier().ifPresent(supplier ->
                                    event.registerLayerDefinition(layer, supplier)
                            )
                    ));
        }
    }
}