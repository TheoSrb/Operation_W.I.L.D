package net.tiew.operationWild.entity.client.layer;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.FastColor;
import net.minecraft.util.Mth;
import net.tiew.operationWild.OperationWild;
import net.tiew.operationWild.entity.client.model.SeaTitanModel;
import net.tiew.operationWild.entity.client.render.SeaTitanRenderer;
import net.tiew.operationWild.entity.misc.SeaTitanEntity;

public class SeaTitanLayer extends RenderLayer<SeaTitanEntity, SeaTitanModel<SeaTitanEntity>> {

    private static final ResourceLocation HEAT = texture("seatitan_heat");
    private static final ResourceLocation CRITICAL = texture("seatitan_critical");
    private static final ResourceLocation[] GLASS_CRITICAL = {
            texture("seatitan_glass_critical_stage_0"), texture("seatitan_glass_critical_stage_1"), texture("seatitan_glass_critical_stage_2")
    };
    private static final float HEAT_VISIBLE = 0.4f;
    private static final float HEAT_PULSE = 0.12f;

    public SeaTitanLayer(SeaTitanRenderer renderer) {
        super(renderer);
    }

    private static ResourceLocation texture(String name) {
        return ResourceLocation.fromNamespaceAndPath(OperationWild.MOD_ID, "textures/entity/seatitan/" + name + ".png");
    }

    @Override
    public void render(PoseStack poseStack, MultiBufferSource buffers, int packedLight, SeaTitanEntity titan, float limbSwing, float limbSwingAmount, float partialTick, float ageInTicks, float netHeadYaw, float headPitch) {
        float health = titan.getHealth() / titan.getMaxHealth();
        int wear = Mth.floor(255.0f * Mth.clamp(1.0f - health, 0.0f, 1.0f));
        if (wear > 0) draw(poseStack, buffers, RenderType.entityTranslucent(CRITICAL), packedLight, FastColor.ARGB32.color(wear, 0xFFFFFF));

        int stage = health < 1.0f / 4.0f ? 2 : health < 1.0f / 3.0f ? 1 : health < 1.0f / 2.0f ? 0 : -1;
        if (stage >= 0) draw(poseStack, buffers, RenderType.entityCutoutNoCull(GLASS_CRITICAL[stage]), packedLight, -1);

        renderHeat(poseStack, buffers, titan.getHeat(partialTick), ageInTicks);
    }

    private void renderHeat(PoseStack poseStack, MultiBufferSource buffers, float heat, float ageInTicks) {
        if (heat <= HEAT_VISIBLE) return;
        float glow = (heat - HEAT_VISIBLE) / (1.0f - HEAT_VISIBLE);
        float pulse = 1.0f - HEAT_PULSE * glow * (0.5f + 0.5f * Mth.sin(ageInTicks * (0.25f + 0.6f * glow)));
        int color = FastColor.ARGB32.colorFromFloat(Mth.sqrt(glow) * pulse, 1.0f, Mth.lerp(glow, 0.45f, 1.0f), Mth.lerp(glow, 0.3f, 1.0f));
        draw(poseStack, buffers, RenderType.entityTranslucentEmissive(HEAT), LightTexture.FULL_BRIGHT, color);
    }

    private void draw(PoseStack poseStack, MultiBufferSource buffers, RenderType type, int light, int color) {
        this.getParentModel().renderToBuffer(poseStack, buffers.getBuffer(type), light, OverlayTexture.NO_OVERLAY, color);
    }
}
