package net.tiew.operationWild.entity.client.layer;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRenderDispatcher;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.tiew.operationWild.entity.animals.aquatic.WalrusEntity;
import net.tiew.operationWild.entity.blubber.WalrusStuckProjectile;
import net.tiew.operationWild.entity.client.model.WalrusModel;
import net.tiew.operationWild.entity.client.render.OWEntityRenderer;
import net.tiew.operationWild.entity.client.render.WalrusRenderer;
import org.joml.Matrix4f;
import org.joml.Vector3f;
import org.slf4j.Logger;

public class WalrusBlubberLayer extends RenderLayer<WalrusEntity, WalrusModel<WalrusEntity>> {

    private static final Logger LOGGER = com.mojang.logging.LogUtils.getLogger();
    private static final int WOBBLE_TICKS = 9;
    private static final float WOBBLE_DEGREES = 14f;
    private static final float MAX_DISPLAY_WIDTH = 0.55f;

    private final EntityRenderDispatcher dispatcher;

    public WalrusBlubberLayer(WalrusRenderer renderer, EntityRenderDispatcher dispatcher) {
        super(renderer);
        this.dispatcher = dispatcher;
    }

    @Override
    public void render(PoseStack poseStack, MultiBufferSource buffers, int packedLight, WalrusEntity walrus,
                       float limbSwing, float limbSwingAmount, float partialTick, float ageInTicks,
                       float netHeadYaw, float headPitch) {
        if (walrus.stuckProjectiles.isEmpty() || OWEntityRenderer.SUPPRESS_INFO_IN_GUI) return;

        for (WalrusStuckProjectile stuck : walrus.stuckProjectiles) {
            if (stuck.isBroken()) continue;
            try {
                renderStuck(stuck, poseStack, buffers, packedLight, walrus, partialTick);
            } catch (Exception e) {
                LOGGER.warn("Projectile {} impossible a dessiner dans la graisse du morse", stuck.type(), e);
                stuck.markBroken();
            }
        }
    }

    private void renderStuck(WalrusStuckProjectile stuck, PoseStack poseStack, MultiBufferSource buffers, int packedLight,
                             WalrusEntity walrus, float partialTick) {
        Entity display = display(stuck, walrus);
        if (display == null) return;

        poseStack.pushPose();
        this.getParentModel().translateToSkin(poseStack, stuck.isOnChest());
        Matrix4f skin = poseStack.last().pose();
        Vector3f at = skin.transformPosition(new Vector3f(stuck.point()));
        Vector3f direction = skin.transformDirection(new Vector3f(stuck.direction())).normalize();
        poseStack.popPose();

        float wobble = wobble(stuck, partialTick);
        float yaw = (float) Math.toDegrees(Mth.atan2(direction.x, direction.z)) + wobble * 0.6f;
        float pitch = (float) Math.toDegrees(Mth.atan2(direction.y, Math.sqrt(direction.x * direction.x + direction.z * direction.z))) + wobble;
        display.setYRot(yaw);
        display.yRotO = yaw;
        display.setXRot(pitch);
        display.xRotO = pitch;

        PoseStack world = new PoseStack();
        float size = Math.min(1f, MAX_DISPLAY_WIDTH / Math.max(0.01f, display.getBbWidth()));
        world.translate(at.x, at.y - display.getBbHeight() * 0.5f * spriteShift(display) * size, at.z);
        world.scale(size, size, size);
        dispatcher.getRenderer(display).render(display, yaw, 1f, world, buffers, packedLight);
    }

    private static float spriteShift(Entity display) {
        return display instanceof AbstractArrow ? 0f : 1f;
    }

    private static float wobble(WalrusStuckProjectile stuck, float partialTick) {
        float age = stuck.age() + partialTick;
        if (age >= WOBBLE_TICKS) return 0f;
        float left = 1f - age / WOBBLE_TICKS;
        return Mth.sin(age * 2.6f) * WOBBLE_DEGREES * left * left;
    }

    private static Entity display(WalrusStuckProjectile stuck, WalrusEntity walrus) {
        if (stuck.display() != null) return stuck.display();
        Entity display = stuck.type().create(walrus.level());
        if (display == null) {
            stuck.markBroken();
            return null;
        }
        display.getEntityData().assignValues(stuck.data());
        display.setPos(walrus.position());
        display.tickCount = 20;
        stuck.setDisplay(display);
        return display;
    }
}
