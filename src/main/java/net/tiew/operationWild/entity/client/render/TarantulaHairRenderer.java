package net.tiew.operationWild.entity.client.render;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;
import net.tiew.operationWild.OperationWild;
import net.tiew.operationWild.entity.misc.TarantulaHairEntity;
import net.tiew.operationWild.entity.client.skin.OWSkinFxTextures;

public class TarantulaHairRenderer extends EntityRenderer<TarantulaHairEntity> {

    private static final float LENGTH = 0.32f;
    private static final float WIDTH = 0.07f;
    private static final ResourceLocation TEXTURE = ResourceLocation.fromNamespaceAndPath(OperationWild.MOD_ID,
            "textures/entity/tarantula/hair.png");

    public TarantulaHairRenderer(EntityRendererProvider.Context context) {
        super(context);
    }

    @Override
    public void render(TarantulaHairEntity entity, float yaw, float partialTick, PoseStack pose,
                       MultiBufferSource buffers, int light) {
        float scale = entity.fadeScale(partialTick);
        if (scale <= 0.01f) return;

        float yRot = Mth.rotLerp(partialTick, entity.yRotO, entity.getYRot()) * Mth.DEG_TO_RAD;
        float xRot = Mth.lerp(partialTick, entity.xRotO, entity.getXRot()) * Mth.DEG_TO_RAD;
        Vec3 dir = new Vec3(Mth.sin(yRot) * Mth.cos(xRot), Mth.sin(xRot), Mth.cos(yRot) * Mth.cos(xRot));

        Vec3 position = new Vec3(Mth.lerp(partialTick, entity.xo, entity.getX()),
                Mth.lerp(partialTick, entity.yo, entity.getY()),
                Mth.lerp(partialTick, entity.zo, entity.getZ())).add(0, entity.getBbHeight() * 0.5, 0);
        Vec3 center = new Vec3(0, entity.getBbHeight() * 0.5, 0);
        Vec3 toCamera = this.entityRenderDispatcher.camera.getPosition().subtract(position);
        Vec3 side = dir.cross(toCamera);
        if (side.lengthSqr() < 1.0E-6) side = dir.cross(new Vec3(0, 1, 0));
        if (side.lengthSqr() < 1.0E-6) side = new Vec3(1, 0, 0);
        side = side.normalize();
        Vec3 normal = side.cross(dir).normalize();

        Vec3 half = dir.scale(LENGTH * 0.5f * scale);
        Vec3 halfWidth = side.scale(WIDTH * 0.5f * scale);
        VertexConsumer consumer = buffers.getBuffer(RenderType.entityCutoutNoCull(OWSkinFxTextures.of(entity, TEXTURE)));
        PeacockFeatherRenderer.quad(pose.last(), consumer, light, center.add(half), center.subtract(half), halfWidth, normal);

        super.render(entity, yaw, partialTick, pose, buffers, light);
    }

    @Override
    public ResourceLocation getTextureLocation(TarantulaHairEntity entity) {
        return TEXTURE;
    }
}
