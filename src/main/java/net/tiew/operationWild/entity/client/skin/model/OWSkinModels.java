package net.tiew.operationWild.entity.client.skin.model;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.mojang.logging.LogUtils;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.packs.resources.ResourceManagerReloadListener;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RegisterClientReloadListenersEvent;
import net.tiew.operationWild.OperationWild;
import net.tiew.operationWild.entity.animals.terrestrial.LionEntity;
import net.tiew.operationWild.entity.OWEntity;
import net.tiew.operationWild.entity.client.model.*;
import net.tiew.operationWild.entity.client.model.skin.CrocodileModelSkins;
import net.tiew.operationWild.entity.skin.OWCosmeticSkin;
import org.jetbrains.annotations.Nullable;
import org.slf4j.Logger;

import java.io.Reader;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.function.Supplier;

@EventBusSubscriber(modid = OperationWild.MOD_ID, bus = EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public final class OWSkinModels {

    private static final Logger LOGGER = LogUtils.getLogger();
    private static final Map<String, Supplier<LayerDefinition>> BASES = new HashMap<>();
    private static final Map<String, Optional<OWSkinModel>> MODELS = new HashMap<>();

    static {
        BASES.put("boa", BoaModel::createBodyLayer);
        BASES.put("cassowary", CassowaryModel::createBodyLayer);
        BASES.put("chameleon", ChameleonModel::createBodyLayer);
        BASES.put("colossal_squid", ColossalSquidModel::createBodyLayer);
        BASES.put("condor", CondorModel::createBodyLayer);
        BASES.put("crocodile", CrocodileModel::createBodyLayer);
        BASES.put("elephant", ElephantModel::createBodyLayer);
        BASES.put("fennec", FennecModel::createBodyLayer);
        BASES.put("giraffe", GiraffeModel::createBodyLayer);
        BASES.put("gorilla", GorillaModel::createBodyLayer);
        BASES.put("hammerhead_shark", HammerheadSharkModel::createBodyLayer);
        BASES.put("hippopotamus", HippopotamusModel::createBodyLayer);
        BASES.put("jellyfish", JellyfishModel::createBodyLayer);
        BASES.put("goblin_shark", net.tiew.operationWild.entity.client.model.GoblinSharkModel::createBodyLayer);
        BASES.put("anglerfish", net.tiew.operationWild.entity.client.model.AnglerfishModel::createBodyLayer);
        BASES.put("bathynome", net.tiew.operationWild.entity.client.model.BathynomeModel::createBodyLayer);
        BASES.put("kangaroo", KangarooModel::createBodyLayer);
        BASES.put("kodiak", KodiakModel::createBodyLayer);
        BASES.put("komodo_dragon", KomodoDragonModel::createBodyLayer);
        BASES.put("lion", LionModel::createBodyLayer);
        BASES.put("manta", MantaModel::createBodyLayer);
        BASES.put("mole", MoleModel::createBodyLayer);
        BASES.put("oarfish", OarfishModel::createBodyLayer);
        BASES.put("orangutan", OrangutanModel::createBodyLayer);
        BASES.put("orca", OrcaModel::createBodyLayer);
        BASES.put("peacock", PeacockModel::createBodyLayer);
        BASES.put("porcupine", net.tiew.operationWild.entity.client.model.PorcupineModel::createBodyLayer);
        BASES.put("owl", net.tiew.operationWild.entity.client.model.OwlModel::createBodyLayer);
        BASES.put("praying_mantis", net.tiew.operationWild.entity.client.model.PrayingMantisModel::createBodyLayer);
        BASES.put("centipede", net.tiew.operationWild.entity.client.model.CentipedeModel::createBodyLayer);
        BASES.put("spider_crab", net.tiew.operationWild.entity.client.model.SpiderCrabModel::createBodyLayer);
        BASES.put("emperor_scorpion", net.tiew.operationWild.entity.client.model.EmperorScorpionModel::createBodyLayer);
        BASES.put("moose", net.tiew.operationWild.entity.client.model.MooseModel::createBodyLayer);
        BASES.put("buffalo", net.tiew.operationWild.entity.client.model.BuffaloModel::createBodyLayer);
        BASES.put("red_panda", RedPandaModel::createBodyLayer);
        BASES.put("rhinoceros", RhinocerosModel::createBodyLayer);
        BASES.put("sloth", SlothModel::createBodyLayer);
        BASES.put("tarantula", TarantulaModel::createBodyLayer);
        BASES.put("toucan", ToucanModel::createBodyLayer);
        BASES.put("vulture", VultureModel::createBodyLayer);
        BASES.put("walrus", WalrusModel::createBodyLayer);
        BASES.put("whale", WhaleModel::createBodyLayer);
        BASES.put("crocodile_toy", CrocodileModelSkins::createSkinToy);
        BASES.put("crocodile_vermilion_guardian", CrocodileModelSkins::createSkinVermilionGuardian);
    }

    private OWSkinModels() {
    }

    @SubscribeEvent
    public static void onRegisterReloadListeners(RegisterClientReloadListenersEvent event) {
        event.registerReloadListener((ResourceManagerReloadListener) OWSkinModels::reload);
    }

    private static void reload(ResourceManager resourceManager) {
        MODELS.clear();
    }

    public static @Nullable OWSkinModel get(OWCosmeticSkin skin, OWEntity entity) {
        if (entity instanceof LionEntity lion && !lion.isMale()) {
            Optional<OWSkinModel> lioness = load(skin.species(), skin.modelId() + "_lionne");
            if (lioness.isPresent()) return lioness.get();
        }
        return load(skin.species(), skin.modelId()).orElse(null);
    }

    private static Optional<OWSkinModel> load(String species, String modelId) {
        return MODELS.computeIfAbsent(modelId, key -> read(species, key));
    }

    private static Optional<OWSkinModel> read(String species, String modelId) {
        ResourceLocation location = ResourceLocation.fromNamespaceAndPath(OperationWild.MOD_ID, "skin_models/" + modelId + ".json");
        var resource = Minecraft.getInstance().getResourceManager().getResource(location);
        if (resource.isEmpty()) return Optional.empty();
        try (Reader reader = resource.get().openAsReader()) {
            return Optional.of(bake(species, modelId, JsonParser.parseReader(reader).getAsJsonObject()));
        } catch (Exception exception) {
            LOGGER.error("Could not load skin model {}", location, exception);
            return Optional.empty();
        }
    }

    public static OWSkinModel bake(String species, String modelId, JsonObject json) {
        return OWSkinModel.bake(json, BASES.getOrDefault(modelId, BASES.get(species)).get());
    }
}
