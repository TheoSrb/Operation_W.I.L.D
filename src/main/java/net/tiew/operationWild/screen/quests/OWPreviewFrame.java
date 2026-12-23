package net.tiew.operationWild.screen.quests;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.entity.EntityRenderDispatcher;
import net.minecraft.world.entity.LivingEntity;

record OWPreviewFrame(float span, float offset) {

    private static final class Bounds implements VertexConsumer {
        private float minX = Float.MAX_VALUE;
        private float minY = Float.MAX_VALUE;
        private float minZ = Float.MAX_VALUE;
        private float maxX = -Float.MAX_VALUE;
        private float maxY = -Float.MAX_VALUE;
        private float maxZ = -Float.MAX_VALUE;

        @Override
        public VertexConsumer addVertex(float x, float y, float z) {
            minX = Math.min(minX, x);
            minY = Math.min(minY, y);
            minZ = Math.min(minZ, z);
            maxX = Math.max(maxX, x);
            maxY = Math.max(maxY, y);
            maxZ = Math.max(maxZ, z);
            return this;
        }

        @Override
        public VertexConsumer setColor(int red, int green, int blue, int alpha) {
            return this;
        }

        @Override
        public VertexConsumer setUv(float u, float v) {
            return this;
        }

        @Override
        public VertexConsumer setUv1(int u, int v) {
            return this;
        }

        @Override
        public VertexConsumer setUv2(int u, int v) {
            return this;
        }

        @Override
        public VertexConsumer setNormal(float x, float y, float z) {
            return this;
        }
    }

    static OWPreviewFrame measure(LivingEntity entity) {
        Bounds bounds = new Bounds();
        EntityRenderDispatcher dispatcher = Minecraft.getInstance().getEntityRenderDispatcher();
        dispatcher.setRenderShadow(false);
        try {
            dispatcher.render(entity, 0.0, 0.0, 0.0, 0.0F, 1.0F, new PoseStack(), type -> bounds, LightTexture.FULL_BRIGHT);
        } finally {
            dispatcher.setRenderShadow(true);
        }
        if (bounds.maxY <= bounds.minY) {
            return new OWPreviewFrame(Math.max(entity.getBbWidth(), entity.getBbHeight()), 0.0F);
        }
        float width = bounds.maxX - bounds.minX + (bounds.maxZ - bounds.minZ) * 0.3F;
        float height = bounds.maxY - bounds.minY;
        return new OWPreviewFrame(Math.max(width, height), (bounds.minY + bounds.maxY - entity.getBbHeight()) / 2.0F);
    }
}
