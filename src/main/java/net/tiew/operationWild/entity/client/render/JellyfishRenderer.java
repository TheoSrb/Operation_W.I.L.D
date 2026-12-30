package net.tiew.operationWild.entity.client.render;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import net.tiew.operationWild.OperationWild;
import net.tiew.operationWild.entity.OWEntity;
import net.tiew.operationWild.entity.animals.aquatic.JellyfishEntity;
import net.tiew.operationWild.entity.animals.terrestrial.ChameleonEntity;
import net.tiew.operationWild.entity.client.layer.JellyfishGlowLayer;
import net.tiew.operationWild.entity.client.layer.OWInjuryLayer;
import net.tiew.operationWild.entity.client.model.JellyfishModel;
import net.tiew.operationWild.entity.client.skin.SkinRegistry;
import net.tiew.operationWild.entity.client.skin.model.OWSkinRenderer;

public class JellyfishRenderer extends OWEntityRenderer<JellyfishEntity, JellyfishModel<JellyfishEntity>> {

    public static final ResourceLocation ELECTRIFIED_TEXTURE = ResourceLocation.fromNamespaceAndPath(OperationWild.MOD_ID, "textures/entity/jellyfish/jellyfish_electrified.png");

    private static final float SHADOW_RADIUS = 0.45f;
    private static final int BODY_ALPHA = 132;
    private static final int ELECTRIFIED_ALPHA = 196;
    private static final int DRIED_ALPHA = 236;
    private static final java.util.Map<ResourceLocation, ResourceLocation> DRIED_TEXTURES = new java.util.HashMap<>();

    public JellyfishRenderer(EntityRendererProvider.Context context) {
        super(context, new JellyfishModel<>(context.bakeLayer(JellyfishModel.LAYER_LOCATION)), SHADOW_RADIUS);
        this.addLayer(new JellyfishGlowLayer(this));
        this.addLayer(new OWInjuryLayer<>(this, "jellyfish"));
    }

    public static ResourceLocation baseTexture(JellyfishEntity jellyfish) {
        return SkinRegistry.JellyfishSkins.get(jellyfish.getVariant()).getTexture();
    }

    public static ResourceLocation driedTexture(ResourceLocation texture) {
        return DRIED_TEXTURES.computeIfAbsent(texture, t -> ResourceLocation.fromNamespaceAndPath(t.getNamespace(), t.getPath().replace(".png", "_dried.png")));
    }

    public static boolean looksDried(JellyfishEntity jellyfish, float partialTick) {
        return !JellyfishModel.RENDER_AS_GROUNDED && jellyfish.dryBlend(partialTick) > 0.5f;
    }

    public static boolean isFlashing(JellyfishEntity jellyfish) {
        return jellyfish.isElectrified() && !jellyfish.isDried() && ((jellyfish.tickCount >> 1) & 1) == 0;
    }

    @Override
    public ResourceLocation getTextureLocation(JellyfishEntity jellyfish) {
        if (JellyfishModel.RENDER_AS_GROUNDED) return baseTexture(jellyfish);
        if (looksDried(jellyfish, Minecraft.getInstance().getTimer().getGameTimeDeltaPartialTick(false))) return driedTexture(baseTexture(jellyfish));
        if (isFlashing(jellyfish)) return ELECTRIFIED_TEXTURE;
        return baseTexture(jellyfish);
    }

    @Override
    protected RenderType getRenderType(JellyfishEntity jellyfish, boolean bodyVisible, boolean translucent, boolean glowing) {
        if (OWSkinRenderer.replacesBody(jellyfish)) return null;
        if (!bodyVisible && !translucent) return super.getRenderType(jellyfish, bodyVisible, translucent, glowing);
        return RenderType.entityTranslucent(this.getTextureLocation(jellyfish));
    }

    @Override
    protected int getBlockLightLevel(JellyfishEntity jellyfish, BlockPos pos) {
        if (looksDried(jellyfish, 1f)) return super.getBlockLightLevel(jellyfish, pos);
        return 15;
    }

    @Override
    public void render(JellyfishEntity jellyfish, float entityYaw, float partialTicks,
                       PoseStack poseStack, MultiBufferSource bufferSource, int packedLight) {
        int liveAlpha = jellyfish.isElectrified() ? ELECTRIFIED_ALPHA : BODY_ALPHA;
        float dry = JellyfishModel.RENDER_AS_GROUNDED ? 0f : jellyfish.dryBlend(partialTicks);
        this.model.setAlpha(Math.round(Mth.lerp(dry, liveAlpha, DRIED_ALPHA)));
        Player carrier = jellyfish.getCarrier();

        if (carrier == null || JellyfishModel.RENDER_AS_GROUNDED) {
            this.shadowRadius = SHADOW_RADIUS * (1f - jellyfish.climbScaleBlend(partialTicks));
            float shrink = JellyfishModel.RENDER_AS_GROUNDED ? 1f : Mth.lerp(jellyfish.climbScaleBlend(partialTicks), 1f, JellyfishEntity.CARRIED_SCALE);
            poseStack.pushPose();
            poseStack.scale(shrink, shrink, shrink);
            super.render(jellyfish, entityYaw, partialTicks, poseStack, bufferSource, packedLight);
            poseStack.popPose();
            return;
        }

        this.shadowRadius = 0f;
        if (isCarrierView(carrier)) return;

        poseStack.pushPose();
        ChameleonEntity.PerchPose pose = jellyfish.currentCarryPose(carrier, partialTicks);
        Vec3 entity = jellyfish.getPosition(partialTicks);
        poseStack.translate(pose.position().x - entity.x, pose.position().y - entity.y, pose.position().z - entity.z);
        if (carrier.getVehicle() instanceof OWEntity mount) {
            applyCarrierRidingTransform(carrier, mount, partialTicks, poseStack, pose.position().subtract(carrier.getPosition(partialTicks)));
        }
        poseStack.mulPose(pose.rotation());
        poseStack.mulPose(Axis.YP.rotationDegrees(Mth.rotLerp(partialTicks, jellyfish.yBodyRotO, jellyfish.yBodyRot)));
        poseStack.scale(JellyfishEntity.CARRIED_SCALE, JellyfishEntity.CARRIED_SCALE, JellyfishEntity.CARRIED_SCALE);
        poseStack.translate(0.0, -JellyfishEntity.RIM_HEIGHT, 0.0);
        super.render(jellyfish, entityYaw, partialTicks, poseStack, bufferSource, packedLight);
        poseStack.popPose();
    }

    @Override
    protected void setupRotations(JellyfishEntity jellyfish, PoseStack poseStack, float bob, float yBodyRot, float partialTicks, float scale) {
        if (!JellyfishModel.RENDER_AS_GROUNDED && jellyfish.getCarrier() == null) {
            float climbPitch = jellyfish.climbPitchDegrees(partialTicks);
            if (climbPitch != 0f) {
                poseStack.mulPose(Axis.YP.rotationDegrees(-yBodyRot));
                poseStack.translate(0.0, JellyfishEntity.RIM_HEIGHT, 0.0);
                poseStack.mulPose(Axis.XP.rotationDegrees(climbPitch));
                poseStack.translate(0.0, -JellyfishEntity.RIM_HEIGHT, 0.0);
                poseStack.mulPose(Axis.YP.rotationDegrees(yBodyRot));
            }
        }
        super.setupRotations(jellyfish, poseStack, bob, yBodyRot, partialTicks, scale);
    }

    private static boolean isCarrierView(Player carrier) {
        Minecraft minecraft = Minecraft.getInstance();
        return carrier == minecraft.player && minecraft.options.getCameraType().isFirstPerson();
    }

    private static void applyCarrierRidingTransform(Player carrier, OWEntity mount, float partialTicks, PoseStack poseStack, Vec3 offset) {
        Vec3 seatFix = net.tiew.operationWild.client.OWRiderSmoothing.bodyCorrection(carrier, mount, partialTicks);
        org.joml.Quaternionf tilt = net.tiew.operationWild.event.ClientEvents.riderBodyRotation(carrier, mount, partialTicks);

        poseStack.translate(-offset.x, -offset.y, -offset.z);
        if (seatFix != null) poseStack.translate(seatFix.x, seatFix.y, seatFix.z);
        if (tilt != null) poseStack.mulPose(tilt);
        if (mount instanceof net.tiew.operationWild.entity.animals.aquatic.HippopotamusEntity hippo) {
            net.tiew.operationWild.client.HippopotamusRiderBalance.applyBodySway(poseStack, carrier, hippo, partialTicks);
        }
        poseStack.translate(offset.x, offset.y, offset.z);
    }

    @Override
    protected void renderEntityInfo(JellyfishEntity jellyfish, PoseStack poseStack, MultiBufferSource bufferSource, int packedLight, Player player) {
        if (jellyfish.isCarried() || jellyfish.isClimbing()) return;
        super.renderEntityInfo(jellyfish, poseStack, bufferSource, packedLight, player);
    }

    @Override
    public double distanceToShowRealInfos() {
        return 4;
    }

    @Override
    public double infosUpOffset() {
        return 0.4;
    }
}
