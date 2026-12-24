package net.tiew.operationWild.screen.quests;

import com.mojang.blaze3d.platform.NativeImage;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.entity.EntityRenderDispatcher;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.LivingEntity;
import org.jetbrains.annotations.Nullable;
import org.joml.Vector3f;

import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public record OWPreviewFrame(float width, float height, float depth, float reach, Vector3f center, float offset) {

    private static final float DEPTH_SHARE = 0.3F;

    public float centerY() {
        return center.y();
    }

    public float span() {
        return Math.max(width + depth * DEPTH_SHARE, height);
    }

    public float across(float yaw) {
        double angle = Math.toRadians(yaw);
        return (float) (width * Math.abs(Math.cos(angle)) + depth * Math.abs(Math.sin(angle)));
    }

    private static final class Bounds implements VertexConsumer {
        private static final Pattern TEXTURE = Pattern.compile("[a-z0-9_.-]+:textures/[a-z0-9_./-]+\\.png");
        private static final int CORNERS = 4;

        private final Map<ResourceLocation, Optional<NativeImage>> images = new HashMap<>();
        private final float[][] corners = new float[CORNERS][];
        private float[] corner = new float[5];
        private final List<float[]> visible = new ArrayList<>();
        private int filled;
        private @Nullable NativeImage image;
        private float minX = Float.MAX_VALUE;
        private float minY = Float.MAX_VALUE;
        private float minZ = Float.MAX_VALUE;
        private float maxX = -Float.MAX_VALUE;
        private float maxY = -Float.MAX_VALUE;
        private float maxZ = -Float.MAX_VALUE;

        private VertexConsumer begin(RenderType type) {
            Matcher texture = TEXTURE.matcher(type.toString());
            image = texture.find() ? images.computeIfAbsent(ResourceLocation.parse(texture.group()), Bounds::load).orElse(null) : null;
            filled = 0;
            return this;
        }

        private static Optional<NativeImage> load(ResourceLocation location) {
            return Minecraft.getInstance().getResourceManager().getResource(location).map(resource -> {
                try (InputStream stream = resource.open()) {
                    return NativeImage.read(stream);
                } catch (IOException exception) {
                    return null;
                }
            });
        }

        private void close() {
            images.values().forEach(loaded -> loaded.ifPresent(NativeImage::close));
        }

        private float reach(float centerX, float centerZ) {
            double farthest = 0.0;
            for (float[] point : visible) farthest = Math.max(farthest, Math.hypot(point[0] - centerX, point[2] - centerZ));
            return (float) farthest * 2.0F;
        }

        private boolean isVisible() {
            if (image == null) return true;
            float u0 = Float.MAX_VALUE;
            float v0 = Float.MAX_VALUE;
            float u1 = -Float.MAX_VALUE;
            float v1 = -Float.MAX_VALUE;
            for (float[] point : corners) {
                u0 = Math.min(u0, point[3]);
                v0 = Math.min(v0, point[4]);
                u1 = Math.max(u1, point[3]);
                v1 = Math.max(v1, point[4]);
            }
            int right = Math.min(image.getWidth(), Math.round(u1 * image.getWidth()));
            int bottom = Math.min(image.getHeight(), Math.round(v1 * image.getHeight()));
            for (int x = Math.max(0, Math.round(u0 * image.getWidth())); x < right; x++) {
                for (int y = Math.max(0, Math.round(v0 * image.getHeight())); y < bottom; y++) {
                    if (image.getLuminanceOrAlpha(x, y) != 0) return true;
                }
            }
            return false;
        }

        @Override
        public VertexConsumer addVertex(float x, float y, float z) {
            corner = new float[]{x, y, z, 0.0F, 0.0F};
            return this;
        }

        @Override
        public VertexConsumer setUv(float u, float v) {
            corner[3] = u;
            corner[4] = v;
            corners[filled++] = corner;
            if (filled < CORNERS) return this;
            filled = 0;
            if (!isVisible()) return this;
            for (float[] point : corners) {
                visible.add(point);
                minX = Math.min(minX, point[0]);
                minY = Math.min(minY, point[1]);
                minZ = Math.min(minZ, point[2]);
                maxX = Math.max(maxX, point[0]);
                maxY = Math.max(maxY, point[1]);
                maxZ = Math.max(maxZ, point[2]);
            }
            return this;
        }

        @Override
        public VertexConsumer setColor(int red, int green, int blue, int alpha) {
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

    public static OWPreviewFrame measure(LivingEntity entity) {
        Bounds bounds = new Bounds();
        EntityRenderDispatcher dispatcher = Minecraft.getInstance().getEntityRenderDispatcher();
        dispatcher.setRenderShadow(false);
        try {
            dispatcher.render(entity, 0.0, 0.0, 0.0, 0.0F, 1.0F, new PoseStack(), bounds::begin, LightTexture.FULL_BRIGHT);
        } finally {
            dispatcher.setRenderShadow(true);
            bounds.close();
        }
        if (bounds.maxY <= bounds.minY) {
            return new OWPreviewFrame(entity.getBbWidth(), entity.getBbHeight(), entity.getBbWidth(), entity.getBbWidth(), new Vector3f(0.0F, entity.getBbHeight() / 2.0F, 0.0F), 0.0F);
        }
        float centerX = (bounds.minX + bounds.maxX) / 2.0F;
        float centerY = (bounds.minY + bounds.maxY) / 2.0F;
        float centerZ = (bounds.minZ + bounds.maxZ) / 2.0F;
        return new OWPreviewFrame(bounds.maxX - bounds.minX, bounds.maxY - bounds.minY, bounds.maxZ - bounds.minZ,
                bounds.reach(centerX, centerZ), new Vector3f(centerX, centerY, centerZ), centerY - entity.getBbHeight() / 2.0F);
    }
}
