package net.tiew.operationWild.entity.client.layer;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.FastColor;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.tiew.operationWild.OperationWild;
import net.tiew.operationWild.entity.misc.SlothStatus;

public class SlothStatusLayer<T extends LivingEntity, M extends EntityModel<T>> extends RenderLayer<T, M> {

    private static final ResourceLocation MOSS_TEXTURE =
            ResourceLocation.fromNamespaceAndPath(OperationWild.MOD_ID, "textures/entity/sloth/moss_entangle_overlay.png");
    private static final ResourceLocation REWIND_TEXTURE =
            ResourceLocation.fromNamespaceAndPath(OperationWild.MOD_ID, "textures/entity/sloth/rewind_overlay.png");
    private static final float FADE_TICKS = 6f;

    public SlothStatusLayer(RenderLayerParent<T, M> parent) {
        super(parent);
    }

    public static <T extends LivingEntity, M extends EntityModel<T>> void attach(LivingEntityRenderer<T, M> renderer) {
        renderer.addLayer(new SlothStatusLayer<>(renderer));
    }

    @Override
    public void render(PoseStack poseStack, MultiBufferSource bufferSource, int packedLight, T entity,
                       float limbSwing, float limbSwingAmount, float partialTicks, float ageInTicks, float netHeadYaw, float headPitch) {
        if (entity.isInvisible()) return;

        if (SlothStatus.isActive(entity, SlothStatus.MOSS)) {
            float fade = fade(entity, SlothStatus.MOSS, partialTicks);
            int color = FastColor.ARGB32.color((int) (215 * fade), 255, 255, 255);
            this.getParentModel().renderToBuffer(poseStack, bufferSource.getBuffer(RenderType.entityTranslucent(MOSS_TEXTURE)),
                    packedLight, OverlayTexture.NO_OVERLAY, color);
            if (!SlothStatus.isActive(entity, SlothStatus.REWIND)) {
                float clock = entity.level().getGameTime() + partialTicks;
                float glow = fade * (0.55f + 0.45f * Mth.sin(clock * 0.18f));
                int shimmer = FastColor.ARGB32.color((int) (255 * glow), (int) (235 * glow), (int) (205 * glow), (int) (110 * glow));
                RenderType aura = RenderType.energySwirl(REWIND_TEXTURE, (clock * 0.0025f) % 1f, (clock * 0.012f) % 1f);
                this.getParentModel().renderToBuffer(poseStack, bufferSource.getBuffer(aura), packedLight, OverlayTexture.NO_OVERLAY, shimmer);
            }
        }

        if (SlothStatus.isActive(entity, SlothStatus.REWIND)) {
            float fade = fade(entity, SlothStatus.REWIND, partialTicks);
            float time = ageInTicks;
            float pulse = 0.75f + 0.25f * Mth.sin(time * 0.9f);
            int alpha = (int) (255 * fade * pulse);
            int color = FastColor.ARGB32.color(alpha, (int) (255 * fade), (int) (215 * fade), (int) (80 * fade));
            RenderType swirl = RenderType.energySwirl(REWIND_TEXTURE, (time * 0.004f) % 1f, -(time * 0.045f) % 1f);
            this.getParentModel().renderToBuffer(poseStack, bufferSource.getBuffer(swirl), packedLight, OverlayTexture.NO_OVERLAY, color);
        }
    }

    private static float fade(LivingEntity entity, int kind, float partialTicks) {
        float elapsed = SlothStatus.elapsed(entity, kind, partialTicks);
        float remaining = SlothStatus.remaining(entity, kind, partialTicks);
        float in = elapsed < 0f ? 1f : Mth.clamp(elapsed / FADE_TICKS, 0f, 1f);
        float out = Mth.clamp(remaining / FADE_TICKS, 0f, 1f);
        return Math.min(in, out);
    }
}
