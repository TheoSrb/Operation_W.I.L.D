package net.tiew.operationWild.entity.client.layer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Blocks;
import net.tiew.operationWild.OperationWild;
import net.tiew.operationWild.entity.animals.terrestrial.SlothEntity;
import net.tiew.operationWild.entity.client.model.SlothModel;
import net.tiew.operationWild.entity.client.render.SlothRenderer;
import net.tiew.operationWild.entity.skin.OWSkinFx;
import net.tiew.operationWild.entity.client.skin.OWSkinFxTextures;

public class SlothLayer extends RenderLayer<SlothEntity, SlothModel<SlothEntity>> {

    private static final ResourceLocation MOSS_FULL = tex("sloth_moss.png");
    private static final ResourceLocation MOSS_PICKED = tex("sloth_moss_picked.png");
    private static final float BALL_SCALE = 0.3f;
    private static final float ITEM_SCALE = 0.55f;

    private static ResourceLocation tex(String path) {
        return ResourceLocation.fromNamespaceAndPath(OperationWild.MOD_ID, "textures/entity/sloth/" + path);
    }

    public SlothLayer(SlothRenderer renderer) {
        super(renderer);
    }

    @Override
    public void render(PoseStack poseStack, MultiBufferSource bufferSource, int packedLight, SlothEntity sloth,
                       float limbSwing, float limbSwingAmount, float partialTick, float ageInTicks,
                       float netHeadYaw, float headPitch) {
        if (sloth.hasAmmoInSlot()) {
            ResourceLocation moss = sloth.isMossLoaded() ? MOSS_FULL : MOSS_PICKED;
            this.getParentModel().renderToBuffer(poseStack, bufferSource.getBuffer(RenderType.entityCutoutNoCull(OWSkinFxTextures.of(sloth, moss))),
                    packedLight, OverlayTexture.NO_OVERLAY, -1);
        }

        if (SlothModel.RENDER_AS_GROUNDED) return;
        if (sloth.isMossInHand()) renderMossBall(poseStack, bufferSource, packedLight, sloth, ageInTicks);
        ItemStack reload = sloth.getReloadItem();
        if (!reload.isEmpty() && sloth.getMossReloadTimer() > 0) renderReloadItem(poseStack, bufferSource, packedLight, sloth, reload, partialTick);
    }

    private void renderMossBall(PoseStack poseStack, MultiBufferSource bufferSource, int packedLight, SlothEntity sloth, float ageInTicks) {
        poseStack.pushPose();
        this.getParentModel().translateToPaw(poseStack, true);
        float wobble = 1f + Mth.sin(ageInTicks * 0.9f) * 0.08f;
        poseStack.scale(BALL_SCALE * wobble, BALL_SCALE * (2f - wobble), BALL_SCALE * wobble);
        poseStack.mulPose(Axis.YP.rotationDegrees(ageInTicks * 9f));
        poseStack.translate(-0.5, -0.5, -0.5);
        Minecraft.getInstance().getBlockRenderer().renderSingleBlock(OWSkinFx.block(sloth, Blocks.MOSS_BLOCK.defaultBlockState()), poseStack, bufferSource,
                packedLight, OverlayTexture.NO_OVERLAY);
        poseStack.popPose();
    }

    private void renderReloadItem(PoseStack poseStack, MultiBufferSource bufferSource, int packedLight, SlothEntity sloth,
                                  ItemStack stack, float partialTick) {
        float progress = sloth.reloadProgress(partialTick);
        float squeeze = progress > 0.75f ? 1f - (progress - 0.75f) / 0.25f : 1f;
        if (squeeze <= 0.02f) return;
        poseStack.pushPose();
        this.getParentModel().translateToPaw(poseStack, false);
        poseStack.mulPose(Axis.ZP.rotationDegrees(180f));
        poseStack.scale(ITEM_SCALE * squeeze, ITEM_SCALE * squeeze, ITEM_SCALE * squeeze);
        Minecraft.getInstance().getItemRenderer().renderStatic(stack, ItemDisplayContext.GROUND, packedLight,
                OverlayTexture.NO_OVERLAY, poseStack, bufferSource, sloth.level(), sloth.getId());
        poseStack.popPose();
    }
}
