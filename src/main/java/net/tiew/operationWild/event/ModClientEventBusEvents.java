package net.tiew.operationWild.event;

import net.neoforged.api.distmarker.Dist;
import net.tiew.operationWild.entity.client.model.misc.CollectorModel;
import net.neoforged.api.distmarker.OnlyIn;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent;
import net.neoforged.neoforge.client.extensions.common.RegisterClientExtensionsEvent;
import net.tiew.operationWild.OperationWild;
import net.tiew.operationWild.core.OWKeysBinding;
import net.tiew.operationWild.entity.OWEntityRegistry;
import net.tiew.operationWild.entity.client.model.*;
import net.tiew.operationWild.entity.client.model.BasiliskModel;
import net.tiew.operationWild.entity.client.model.misc.*;
import net.tiew.operationWild.entity.client.model.skin.TigerModelSkins;
import net.tiew.operationWild.entity.client.model.BoaTailPartModel;
import net.tiew.operationWild.entity.client.render.BoaTailPartRenderer;
import net.tiew.operationWild.entity.client.render.CrocodileTailPartRenderer;
import net.tiew.operationWild.entity.client.skin.SkinRegistry;
import net.tiew.operationWild.item.OWItems;
import net.tiew.operationWild.item.client.DivingSuitClientExtensions;
import net.tiew.operationWild.item.client.SharkFlippersClientExtensions;
import net.tiew.operationWild.item.client.SyringeRifleClientExtensions;

@OnlyIn(Dist.CLIENT)
@EventBusSubscriber(modid = OperationWild.MOD_ID, bus = EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public class ModClientEventBusEvents {

    @SubscribeEvent
    public static void onKeyRegister(RegisterKeyMappingsEvent event) {
        event.register(OWKeysBinding.PET_INVENTORY);
        event.register(OWKeysBinding.OW_ULTIMATE);
        event.register(OWKeysBinding.OW_ATTACKS_INFO);
        event.register(OWKeysBinding.OW_ENTITY_JOURNAL);
        event.register(OWKeysBinding.OW_TRIBE_MENU);
        event.register(OWKeysBinding.OW_STORY_QUESTS);
        event.register(OWKeysBinding.OW_SKIP_TUTORIAL);
        event.register(OWKeysBinding.OW_SWITCH_ATTACK);
        event.register(OWKeysBinding.OW_SLIDE);
        event.register(OWKeysBinding.OW_SHOULDER_CAMERA);
        event.register(OWKeysBinding.OW_SEATITAN_LIGHTS);
        event.register(OWKeysBinding.OW_CINEMATIC_ADD);
        event.register(OWKeysBinding.OW_CINEMATIC_PLAY);
    }

    @SubscribeEvent
    public static void onRegisterClientExtensions(RegisterClientExtensionsEvent event) {
        event.registerItem(new SyringeRifleClientExtensions(), OWItems.SYRINGE_RIFLE.get(), OWItems.SYRINGE_RIFLE_SPY_GLASS.get());
        event.registerItem(new DivingSuitClientExtensions(), OWItems.PRIMITIVE_DIVING_HELMET.get(), OWItems.PRIMITIVE_DIVING_CHESTPLATE.get(),
                OWItems.PRIMITIVE_DIVING_LEGGINGS.get(), OWItems.PRIMITIVE_DIVING_BOOTS.get());
        event.registerItem(new SharkFlippersClientExtensions(), OWItems.SHARK_FLIPPERS.get());
        event.registerItem(new net.tiew.operationWild.item.client.KangarooBootsClientExtensions(), OWItems.KANGAROO_BOOTS.get());
        event.registerItem(new net.tiew.operationWild.item.client.ChainsawClientExtensions(), OWItems.BEAVER_CHAINSAW.get());
        event.registerItem(new net.tiew.operationWild.item.client.CrabClawWrenchClientExtensions(), OWItems.CRAB_CLAW_WRENCH.get());
    }

    @SubscribeEvent
    public static void addChameleonCamouflageLayers(EntityRenderersEvent.AddLayers event) {
        DivingSuitClientExtensions.bake(event);
        SharkFlippersClientExtensions.bake(event);
        net.tiew.operationWild.item.client.KangarooBootsClientExtensions.bake(event);
        for (net.minecraft.client.resources.PlayerSkin.Model skin : event.getSkins()) {
            if (event.getSkin(skin) instanceof net.minecraft.client.renderer.entity.player.PlayerRenderer playerRenderer) {
                playerRenderer.addLayer(new net.tiew.operationWild.entity.client.layer.ChameleonCamouflageLayer<>(playerRenderer));
                playerRenderer.addLayer(new net.tiew.operationWild.entity.client.layer.TarantulaWristLayer(playerRenderer, event.getEntityModels()));
                net.tiew.operationWild.entity.client.layer.SlothStatusLayer.attach(playerRenderer);
            }
        }
        for (net.minecraft.world.entity.EntityType<?> type : event.getEntityTypes()) {
            if (event.getRenderer(type) instanceof net.minecraft.client.renderer.entity.LivingEntityRenderer<?, ?> living) {
                attachSlothStatus(living);
            }
        }
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    private static void attachSlothStatus(net.minecraft.client.renderer.entity.LivingEntityRenderer living) {
        net.tiew.operationWild.entity.client.layer.SlothStatusLayer.attach(living);
    }

    @SubscribeEvent
    public static void registerBlockEntityRenderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerBlockEntityRenderer(net.tiew.operationWild.block.OWBlockEntities.TERRARIUM.get(),
                net.tiew.operationWild.block.terrarium.client.TerrariumRenderer::new);
        event.registerBlockEntityRenderer(net.tiew.operationWild.block.OWBlockEntities.ADVENTURER_NOTE.get(),
                net.tiew.operationWild.note.client.AdventurerNoteRenderer::new);
    }

    @SubscribeEvent
    public static void reloadNotes(net.neoforged.neoforge.client.event.RegisterClientReloadListenersEvent event) {
        event.registerReloadListener((net.minecraft.server.packs.resources.ResourceManagerReloadListener) resources ->
                net.tiew.operationWild.note.OWNotes.reload(net.minecraft.client.Minecraft.getInstance().getLanguageManager().getSelected()));
    }

    @net.neoforged.bus.api.SubscribeEvent
    public static void registerLayer(EntityRenderersEvent.RegisterLayerDefinitions event) {
        event.registerLayerDefinition(DivingSuitModel.LAYER_LOCATION, DivingSuitModel::createBodyLayer);
        event.registerLayerDefinition(SharkFlippersModel.LAYER_LOCATION, SharkFlippersModel::createBodyLayer);
        event.registerLayerDefinition(CollectorModel.LAYER_LOCATION, CollectorModel::createBodyLayer);
        event.registerLayerDefinition(net.tiew.operationWild.entity.client.model.misc.KangarooBootsModel.LAYER_LOCATION, net.tiew.operationWild.entity.client.model.misc.KangarooBootsModel::createBodyLayer);
        event.registerLayerDefinition(CrocodileModel.LAYER_LOCATION, CrocodileModel::createBodyLayer);
        event.registerLayerDefinition(OrcaModel.LAYER_LOCATION, OrcaModel::createBodyLayer);
        event.registerLayerDefinition(KodiakModel.LAYER_LOCATION, KodiakModel::createBodyLayer);
        event.registerLayerDefinition(KangarooModel.LAYER_LOCATION, KangarooModel::createBodyLayer);
        event.registerLayerDefinition(RedPandaModel.LAYER_LOCATION, RedPandaModel::createBodyLayer);
        event.registerLayerDefinition(net.tiew.operationWild.entity.client.model.ChameleonModel.LAYER_LOCATION,
                net.tiew.operationWild.entity.client.model.ChameleonModel::createBodyLayer);
        event.registerLayerDefinition(net.tiew.operationWild.entity.client.model.TarantulaModel.LAYER_LOCATION,
                net.tiew.operationWild.entity.client.model.TarantulaModel::createBodyLayer);
        event.registerLayerDefinition(TigerModel.LAYER_LOCATION, TigerModel::createBodyLayer);
        event.registerLayerDefinition(BoaModel.LAYER_LOCATION, BoaModel::createBodyLayer);
        event.registerLayerDefinition(ElephantModel.LAYER_LOCATION, ElephantModel::createBodyLayer);
        event.registerLayerDefinition(GorillaModel.LAYER_LOCATION, GorillaModel::createBodyLayer);
        event.registerLayerDefinition(HippopotamusModel.LAYER_LOCATION, HippopotamusModel::createBodyLayer);
        event.registerLayerDefinition(LionModel.LAYER_LOCATION, LionModel::createBodyLayer);
        event.registerLayerDefinition(PeacockModel.LAYER_LOCATION, PeacockModel::createBodyLayer);
        event.registerLayerDefinition(net.tiew.operationWild.entity.client.model.GiraffeModel.LAYER_LOCATION, net.tiew.operationWild.entity.client.model.GiraffeModel::createBodyLayer);
        event.registerLayerDefinition(net.tiew.operationWild.entity.client.model.KomodoDragonModel.LAYER_LOCATION, net.tiew.operationWild.entity.client.model.KomodoDragonModel::createBodyLayer);
        event.registerLayerDefinition(net.tiew.operationWild.entity.client.model.CassowaryModel.LAYER_LOCATION, net.tiew.operationWild.entity.client.model.CassowaryModel::createBodyLayer);
        event.registerLayerDefinition(net.tiew.operationWild.entity.client.model.PrayingMantisModel.LAYER_LOCATION, net.tiew.operationWild.entity.client.model.PrayingMantisModel::createBodyLayer);
        event.registerLayerDefinition(net.tiew.operationWild.entity.client.model.CentipedeModel.LAYER_LOCATION, net.tiew.operationWild.entity.client.model.CentipedeModel::createBodyLayer);
        event.registerLayerDefinition(net.tiew.operationWild.entity.client.model.SpiderCrabModel.LAYER_LOCATION, net.tiew.operationWild.entity.client.model.SpiderCrabModel::createBodyLayer);
        event.registerLayerDefinition(net.tiew.operationWild.entity.client.model.EmperorScorpionModel.LAYER_LOCATION, net.tiew.operationWild.entity.client.model.EmperorScorpionModel::createBodyLayer);
        event.registerLayerDefinition(net.tiew.operationWild.entity.client.model.MooseModel.LAYER_LOCATION, net.tiew.operationWild.entity.client.model.MooseModel::createBodyLayer);
        event.registerLayerDefinition(net.tiew.operationWild.entity.client.model.BuffaloModel.LAYER_LOCATION, net.tiew.operationWild.entity.client.model.BuffaloModel::createBodyLayer);
        event.registerLayerDefinition(net.tiew.operationWild.entity.client.model.RhinocerosModel.LAYER_LOCATION, net.tiew.operationWild.entity.client.model.RhinocerosModel::createBodyLayer);
        event.registerLayerDefinition(net.tiew.operationWild.entity.client.model.WalrusModel.LAYER_LOCATION, net.tiew.operationWild.entity.client.model.WalrusModel::createBodyLayer);
        event.registerLayerDefinition(net.tiew.operationWild.entity.client.model.VultureModel.LAYER_LOCATION, net.tiew.operationWild.entity.client.model.VultureModel::createBodyLayer);
        event.registerLayerDefinition(net.tiew.operationWild.entity.client.model.ToucanModel.LAYER_LOCATION, net.tiew.operationWild.entity.client.model.ToucanModel::createBodyLayer);
        event.registerLayerDefinition(net.tiew.operationWild.entity.client.model.WalrusIceSpikeModel.LAYER_LOCATION, net.tiew.operationWild.entity.client.model.WalrusIceSpikeModel::createBodyLayer);
        event.registerLayerDefinition(net.tiew.operationWild.entity.client.model.KomodoAcidBallModel.LAYER_LOCATION, net.tiew.operationWild.entity.client.model.KomodoAcidBallModel::createBodyLayer);
        event.registerLayerDefinition(net.tiew.operationWild.entity.client.model.WhaleModel.LAYER_LOCATION, net.tiew.operationWild.entity.client.model.WhaleModel::createBodyLayer);
        event.registerLayerDefinition(net.tiew.operationWild.entity.client.model.MantaModel.LAYER_LOCATION, net.tiew.operationWild.entity.client.model.MantaModel::createBodyLayer);
        event.registerLayerDefinition(net.tiew.operationWild.entity.client.model.OarfishModel.LAYER_LOCATION, net.tiew.operationWild.entity.client.model.OarfishModel::createBodyLayer);
        event.registerLayerDefinition(net.tiew.operationWild.entity.client.model.SlothModel.LAYER_LOCATION, net.tiew.operationWild.entity.client.model.SlothModel::createBodyLayer);
        event.registerLayerDefinition(net.tiew.operationWild.entity.client.model.JellyfishModel.LAYER_LOCATION, net.tiew.operationWild.entity.client.model.JellyfishModel::createBodyLayer);
        event.registerLayerDefinition(net.tiew.operationWild.entity.client.model.GoblinSharkModel.LAYER_LOCATION, net.tiew.operationWild.entity.client.model.GoblinSharkModel::createBodyLayer);
        event.registerLayerDefinition(net.tiew.operationWild.entity.client.model.AnglerfishModel.LAYER_LOCATION, net.tiew.operationWild.entity.client.model.AnglerfishModel::createBodyLayer);
        event.registerLayerDefinition(net.tiew.operationWild.entity.client.model.PorcupineModel.LAYER_LOCATION, net.tiew.operationWild.entity.client.model.PorcupineModel::createBodyLayer);
        event.registerLayerDefinition(net.tiew.operationWild.entity.client.model.OwlModel.LAYER_LOCATION, net.tiew.operationWild.entity.client.model.OwlModel::createBodyLayer);
        event.registerLayerDefinition(net.tiew.operationWild.entity.client.model.BathynomeModel.LAYER_LOCATION, net.tiew.operationWild.entity.client.model.BathynomeModel::createBodyLayer);
        event.registerLayerDefinition(net.tiew.operationWild.entity.client.model.OrangutanModel.LAYER_LOCATION, net.tiew.operationWild.entity.client.model.OrangutanModel::createBodyLayer);
        event.registerLayerDefinition(net.tiew.operationWild.entity.client.model.MoleModel.LAYER_LOCATION, net.tiew.operationWild.entity.client.model.MoleModel::createBodyLayer);
        event.registerLayerDefinition(net.tiew.operationWild.entity.client.model.FennecModel.LAYER_LOCATION, net.tiew.operationWild.entity.client.model.FennecModel::createBodyLayer);
        event.registerLayerDefinition(net.tiew.operationWild.entity.client.model.HammerheadSharkModel.LAYER_LOCATION, net.tiew.operationWild.entity.client.model.HammerheadSharkModel::createBodyLayer);
        event.registerLayerDefinition(net.tiew.operationWild.entity.client.model.MantaVortexModel.LAYER_LOCATION, net.tiew.operationWild.entity.client.model.MantaVortexModel::createBodyLayer);
        event.registerLayerDefinition(net.tiew.operationWild.entity.client.model.CondorModel.LAYER_LOCATION, net.tiew.operationWild.entity.client.model.CondorModel::createBodyLayer);
        event.registerLayerDefinition(ColossalSquidModel.LAYER_LOCATION, ColossalSquidModel::createBodyLayer);
        event.registerLayerDefinition(SeaBugModel.LAYER_LOCATION, SeaBugModel::createBodyLayer);
        event.registerLayerDefinition(net.tiew.operationWild.entity.client.model.SeaWraithModel.LAYER_LOCATION, net.tiew.operationWild.entity.client.model.SeaWraithModel::createBodyLayer);
        event.registerLayerDefinition(net.tiew.operationWild.entity.client.model.SeaCrawlerModel.LAYER_LOCATION, net.tiew.operationWild.entity.client.model.SeaCrawlerModel::createBodyLayer);
        event.registerLayerDefinition(net.tiew.operationWild.entity.client.model.SeaTitanModel.LAYER_LOCATION, net.tiew.operationWild.entity.client.model.SeaTitanModel::createBodyLayer);
        event.registerLayerDefinition(net.tiew.operationWild.entity.client.model.SeaTitanDartModel.LAYER_LOCATION, net.tiew.operationWild.entity.client.model.SeaTitanDartModel::createBodyLayer);
        event.registerLayerDefinition(net.tiew.operationWild.entity.client.model.SeaTitanRivetModel.LAYER_LOCATION, net.tiew.operationWild.entity.client.model.SeaTitanRivetModel::createBodyLayer);
        event.registerLayerDefinition(PlantEmpressModel.LAYER_LOCATION, PlantEmpressModel::createBodyLayer);
        event.registerLayerDefinition(net.tiew.operationWild.entity.client.model.MorvethModel.LAYER_LOCATION, net.tiew.operationWild.entity.client.model.MorvethModel::createBodyLayer);
        event.registerLayerDefinition(net.tiew.operationWild.entity.client.model.MayaGuardianModel.LAYER_LOCATION, net.tiew.operationWild.entity.client.model.MayaGuardianModel::createBodyLayer);
        event.registerLayerDefinition(BasiliskModel.LAYER_LOCATION, BasiliskModel::createBodyLayer);

        event.registerLayerDefinition(CrocodileTailPartModel.LAYER_TAIL1, CrocodileTailPartModel::createTail1Layer);
        event.registerLayerDefinition(CrocodileTailPartModel.LAYER_TAIL2, CrocodileTailPartModel::createTail2Layer);
        event.registerLayerDefinition(CrocodileTailPartModel.LAYER_TAIL3, CrocodileTailPartModel::createTail3Layer);

        event.registerLayerDefinition(BoaTailPartModel.LAYER_BODY_0, BoaTailPartModel::createBody0Layer);
        event.registerLayerDefinition(BoaTailPartModel.LAYER_BODY_1, BoaTailPartModel::createBody1Layer);
        event.registerLayerDefinition(BoaTailPartModel.LAYER_BODY_2, BoaTailPartModel::createBody2Layer);
        event.registerLayerDefinition(BoaTailPartModel.LAYER_BODY_3, BoaTailPartModel::createBody3Layer);
        event.registerLayerDefinition(BoaTailPartModel.LAYER_TAIL1, BoaTailPartModel::createTail1Layer);
        event.registerLayerDefinition(BoaTailPartModel.LAYER_TAIL2, BoaTailPartModel::createTail2Layer);
        event.registerLayerDefinition(BoaTailPartModel.LAYER_TAIL3, BoaTailPartModel::createTail3Layer);

        event.registerLayerDefinition(SeaBugShard0Model.LAYER_LOCATION, SeaBugShard0Model::createBodyLayer);
        event.registerLayerDefinition(SeaBugShard1Model.LAYER_LOCATION, SeaBugShard1Model::createBodyLayer);
        event.registerLayerDefinition(SeaBugShard2Model.LAYER_LOCATION, SeaBugShard2Model::createBodyLayer);

        event.registerLayerDefinition(PrimitiveSpearProjectileModel.LAYER_LOCATION, PrimitiveSpearProjectileModel::createBodyLayer);
        event.registerLayerDefinition(TranquilizerArrowModel.LAYER_LOCATION, TranquilizerArrowModel::createBodyLayer);
        event.registerLayerDefinition(WoodenStingerModel.LAYER_LOCATION, WoodenStingerModel::createBodyLayer);
        event.registerLayerDefinition(TranquilizerWoodenStingerModel.LAYER_LOCATION, TranquilizerWoodenStingerModel::createBodyLayer);
        event.registerLayerDefinition(VenomousArrowModel.LAYER_LOCATION, VenomousArrowModel::createBodyLayer);
        event.registerLayerDefinition(SlingshotProjectileModel.LAYER_LOCATION, SlingshotProjectileModel::createBodyLayer);



        SkinRegistry.TigerSkins.registerAllLayerDefinitions(event);
        SkinRegistry.ColossalSquidSkins.registerAllLayerDefinitions(event);
        SkinRegistry.CrocodileSkins.registerAllLayerDefinitions(event);
        SkinRegistry.KodiakSkins.registerAllLayerDefinitions(event);
        SkinRegistry.KangarooSkins.registerAllLayerDefinitions(event);
        SkinRegistry.BoaSkins.registerAllLayerDefinitions(event);
        SkinRegistry.ElephantSkins.registerAllLayerDefinitions(event);
        SkinRegistry.RedPandaSkins.registerAllLayerDefinitions(event);
        SkinRegistry.GorillaSkins.registerAllLayerDefinitions(event);
        SkinRegistry.HippopotamusSkins.registerAllLayerDefinitions(event);
        SkinRegistry.LionSkins.registerAllLayerDefinitions(event);
        SkinRegistry.KomodoDragonSkins.registerAllLayerDefinitions(event);
        SkinRegistry.CassowarySkins.registerAllLayerDefinitions(event);
        SkinRegistry.PrayingMantisSkins.registerAllLayerDefinitions(event);
        SkinRegistry.CentipedeSkins.registerAllLayerDefinitions(event);
        SkinRegistry.SpiderCrabSkins.registerAllLayerDefinitions(event);
        SkinRegistry.EmperorScorpionSkins.registerAllLayerDefinitions(event);
        SkinRegistry.MooseSkins.registerAllLayerDefinitions(event);
        SkinRegistry.BuffaloSkins.registerAllLayerDefinitions(event);
        SkinRegistry.RhinocerosSkins.registerAllLayerDefinitions(event);
        SkinRegistry.WalrusSkins.registerAllLayerDefinitions(event);
        SkinRegistry.MantaSkins.registerAllLayerDefinitions(event);
        SkinRegistry.OarfishSkins.registerAllLayerDefinitions(event);
        SkinRegistry.SlothSkins.registerAllLayerDefinitions(event);
        SkinRegistry.JellyfishSkins.registerAllLayerDefinitions(event);
        SkinRegistry.OrangutanSkins.registerAllLayerDefinitions(event);
        SkinRegistry.MoleSkins.registerAllLayerDefinitions(event);
        SkinRegistry.FennecSkins.registerAllLayerDefinitions(event);
        SkinRegistry.HammerheadSharkSkins.registerAllLayerDefinitions(event);
        SkinRegistry.VultureSkins.registerAllLayerDefinitions(event);
    }
}