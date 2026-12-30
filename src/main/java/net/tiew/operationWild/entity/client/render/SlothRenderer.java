package net.tiew.operationWild.entity.client.render;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import net.tiew.operationWild.entity.OWEntity;
import net.tiew.operationWild.entity.animals.terrestrial.ChameleonEntity;
import net.tiew.operationWild.entity.animals.terrestrial.SlothEntity;
import net.tiew.operationWild.entity.client.layer.SlothLayer;
import net.tiew.operationWild.entity.client.layer.OWInjuryLayer;
import net.tiew.operationWild.entity.client.model.SlothModel;
import net.tiew.operationWild.entity.client.skin.SkinRegistry;

public class SlothRenderer extends OWEntityRenderer<SlothEntity, SlothModel<SlothEntity>> {

    private static final float SHADOW_RADIUS = 0.45f;

    public SlothRenderer(EntityRendererProvider.Context context) {
        super(context, new SlothModel<>(context.bakeLayer(SlothModel.LAYER_LOCATION)), SHADOW_RADIUS);
        this.addLayer(new SlothLayer(this));
        this.addLayer(new OWInjuryLayer<>(this, "sloth"));
    }

    @Override
    public ResourceLocation getTextureLocation(SlothEntity sloth) {
        return SkinRegistry.SlothSkins.get(sloth.getVariant()).getTexture();
    }

    @Override
    public void render(SlothEntity sloth, float entityYaw, float partialTicks,
                       PoseStack poseStack, MultiBufferSource bufferSource, int packedLight) {
        Player carrier = sloth.getCarrier();

        if (carrier == null || SlothModel.RENDER_AS_GROUNDED) {
            this.shadowRadius = SHADOW_RADIUS * (1f - sloth.climbScaleBlend(partialTicks));
            float shrink = SlothModel.RENDER_AS_GROUNDED ? 1f : Mth.lerp(sloth.climbScaleBlend(partialTicks), 1f, SlothEntity.CARRIED_SCALE);
            poseStack.pushPose();
            poseStack.scale(shrink, shrink, shrink);
            super.render(sloth, entityYaw, partialTicks, poseStack, bufferSource, packedLight);
            poseStack.popPose();
            return;
        }

        this.shadowRadius = 0f;
        if (isCarrierView(carrier)) return;

        poseStack.pushPose();
        ChameleonEntity.PerchPose pose = sloth.currentCarryPose(carrier, partialTicks);
        Vec3 entity = sloth.getPosition(partialTicks);
        poseStack.translate(pose.position().x - entity.x, pose.position().y - entity.y, pose.position().z - entity.z);
        if (carrier.getVehicle() instanceof OWEntity mount) {
            applyCarrierRidingTransform(carrier, mount, partialTicks, poseStack, pose.position().subtract(carrier.getPosition(partialTicks)));
        }
        poseStack.mulPose(pose.rotation());
        poseStack.mulPose(Axis.YP.rotationDegrees(Mth.rotLerp(partialTicks, sloth.yBodyRotO, sloth.yBodyRot)));
        poseStack.scale(SlothEntity.CARRIED_SCALE, SlothEntity.CARRIED_SCALE, SlothEntity.CARRIED_SCALE);
        super.render(sloth, entityYaw, partialTicks, poseStack, bufferSource, packedLight);
        poseStack.popPose();
    }

    @Override
    protected void setupRotations(SlothEntity sloth, PoseStack poseStack, float bob, float yBodyRot, float partialTicks, float scale) {
        if (!SlothModel.RENDER_AS_GROUNDED && sloth.getCarrier() == null) {
            float climbPitch = sloth.climbPitchDegrees(partialTicks);
            if (climbPitch != 0f) {
                poseStack.mulPose(Axis.YP.rotationDegrees(-yBodyRot));
                poseStack.mulPose(Axis.XP.rotationDegrees(climbPitch));
                poseStack.mulPose(Axis.YP.rotationDegrees(yBodyRot));
            }
        }
        super.setupRotations(sloth, poseStack, bob, yBodyRot, partialTicks, scale);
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
    protected void renderEntityInfo(SlothEntity sloth, PoseStack poseStack, MultiBufferSource bufferSource, int packedLight, Player player) {
        if (sloth.isCarried() || sloth.isClimbing()) return;
        super.renderEntityInfo(sloth, poseStack, bufferSource, packedLight, player);
    }

    @Override
    public double distanceToShowRealInfos() {
        return 4;
    }

    @Override
    public double infosUpOffset() {
        return 0.1;
    }
}
