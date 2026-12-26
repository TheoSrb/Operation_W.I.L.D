package net.tiew.operationWild.entity.client.skin.model;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.tiew.operationWild.ClientConfig;
import net.tiew.operationWild.entity.OWEntity;
import net.tiew.operationWild.entity.animals.terrestrial.KangarooEntity;
import net.tiew.operationWild.entity.client.render.OWEntityRenderer;
import net.tiew.operationWild.entity.client.render.misc.ChameleonCamouflage;
import net.tiew.operationWild.entity.skin.OWCosmeticSkin;
import net.tiew.operationWild.entity.skin.OWCosmeticSkins;
import org.jetbrains.annotations.Nullable;

import java.util.Map;
import java.util.WeakHashMap;

public final class OWSkinRenderer {

    private static final int INVISIBLE_ALPHA = 0x26FFFFFF;
    private static final float ATTACK_RESTART_TICKS = 6f;

    private static final class AttackClock {
        private int combo;
        private boolean attacking;
        private float start = -1000f;
    }

    private static final Map<OWEntity, AttackClock> CLOCKS = new WeakHashMap<>();

    private OWSkinRenderer() {
    }

    public static @Nullable OWSkinModel active(@Nullable Entity entity) {
        if (!(entity instanceof OWEntity beast)) return null;
        OWCosmeticSkin skin = OWCosmeticSkins.of(beast);
        if (skin == null || ChameleonCamouflage.hidesExtras(beast)) return null;
        return OWSkinModels.get(skin, beast);
    }

    public static boolean replacesBody(@Nullable Entity entity) {
        OWSkinModel model = active(entity);
        return model != null && !model.overlay;
    }

    public static void renderBody(OWEntity entity, ModelPart source, PoseStack poseStack, MultiBufferSource buffers,
                                  int packedLight, float walk, float ageInTicks) {
        OWSkinModel model = active(entity);
        if (model == null) return;
        model.copyPose(source);
        model.setHidden(isRiderView(entity), wearsGloves(entity));
        model.animate(ageInTicks, walk, attackTicks(entity, ageInTicks));
        draw(entity, model, model.root(), poseStack, buffers, packedLight, LivingEntityRenderer.getOverlayCoords(entity, 0f), ageInTicks);
    }

    private static boolean wearsGloves(Entity entity) {
        return entity instanceof KangarooEntity kangaroo && kangaroo.isWearingBoxingGloves();
    }

    private static boolean isRiderView(OWEntity entity) {
        if (ClientConfig.get(ClientConfig.FULL_SKIN_FIRST_PERSON)) return false;
        Minecraft minecraft = Minecraft.getInstance();
        return minecraft.player != null && minecraft.options.getCameraType().isFirstPerson()
                && minecraft.getCameraEntity() == minecraft.player && minecraft.player.getRootVehicle() == entity;
    }

    public static boolean renderSegment(@Nullable Entity owner, String bone, String nextSegmentPrefix, ModelPart source, PoseStack poseStack,
                                        MultiBufferSource buffers, int packedLight, int packedOverlay, float ageInTicks) {
        OWSkinModel model = active(owner);
        if (model == null) return false;
        model.setHidden(isRiderView((OWEntity) owner), wearsGloves(owner));
        ModelPart segment = model.copySegment(bone, nextSegmentPrefix, source);
        if (segment == null) return false;
        OWEntity entity = (OWEntity) owner;
        model.animate(ageInTicks, entity.walkAnimation.speed(), attackTicks(entity, ageInTicks));
        draw(entity, model, segment, poseStack, buffers, packedLight, packedOverlay, ageInTicks);
        return !model.overlay;
    }

    private static void draw(OWEntity entity, OWSkinModel model, ModelPart part, PoseStack poseStack, MultiBufferSource buffers,
                             int packedLight, int packedOverlay, float ageInTicks) {
        boolean visible = !entity.isInvisible();
        LocalPlayer player = Minecraft.getInstance().player;
        boolean faint = !visible && player != null && !entity.isInvisibleTo(player);
        if (!visible && !faint) return;

        ResourceLocation texture = model.texture(ageInTicks);
        boolean blended = faint || model.translucent || OWEntityRenderer.RENDER_AS_GHOST;
        VertexConsumer consumer = buffers.getBuffer(blended ? RenderType.entityTranslucent(texture) : RenderType.entityCutoutNoCull(texture));
        part.render(poseStack, consumer, packedLight, packedOverlay, faint ? INVISIBLE_ALPHA : -1);
        if (!visible || !model.glow) return;
        part.render(poseStack, buffers.getBuffer(RenderType.entityTranslucentEmissive(model.glowTexture(ageInTicks))), LightTexture.FULL_BRIGHT, OverlayTexture.NO_OVERLAY, -1);
    }

    public static void renderHalo(OWEntity entity, PoseStack poseStack, MultiBufferSource buffers, int packedOverlay, int color, float ageInTicks) {
        OWSkinModel model = active(entity);
        if (model == null) return;
        model.root().render(poseStack, buffers.getBuffer(RenderType.entityTranslucentEmissive(model.texture(ageInTicks))),
                LightTexture.FULL_BRIGHT, packedOverlay, color);
    }

    private static float attackTicks(OWEntity entity, float ageInTicks) {
        AttackClock clock = CLOCKS.computeIfAbsent(entity, key -> new AttackClock());
        boolean attacking = entity.isCombo() || entity.isAttacking() || entity.swinging;
        int combo = attacking ? entity.getComboAttack() : clock.combo;
        boolean started = attacking && (!clock.attacking || combo != clock.combo);
        if (started && ageInTicks - clock.start > ATTACK_RESTART_TICKS) clock.start = ageInTicks;
        if (ageInTicks < clock.start) clock.start = -1000f;
        clock.attacking = attacking;
        clock.combo = combo;
        return ageInTicks - clock.start;
    }
}
