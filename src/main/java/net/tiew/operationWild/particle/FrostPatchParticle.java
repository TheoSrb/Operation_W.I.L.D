package net.tiew.operationWild.particle;

import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.Camera;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleProvider;
import net.minecraft.client.particle.ParticleRenderType;
import net.minecraft.client.particle.SpriteSet;
import net.minecraft.client.particle.TextureSheetParticle;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

public class FrostPatchParticle extends TextureSheetParticle {

    private static final float GROW_TICKS = 4f;
    private static final float GROW_OVERSHOOT = 1.7f;
    private static final float FLASH_TICKS = 9f;
    private static final float FADE_SHARE = 0.3f;
    private static final float ALPHA = 0.92f;
    private static final int MIN_BLOCK_LIGHT = 6;

    private final float size;
    private final float yaw;
    private final float heightOffset;

    protected FrostPatchParticle(ClientLevel level, double x, double y, double z, float size, int lifetime, float yaw, SpriteSet sprites) {
        super(level, x, y, z);
        this.size = size;
        this.yaw = yaw;
        this.lifetime = lifetime;
        this.heightOffset = 0.012f + this.random.nextFloat() * 0.03f;
        this.hasPhysics = false;
        this.gravity = 0f;
        this.pickSprite(sprites);
    }

    @Override
    public void tick() {
        if (this.age++ >= this.lifetime) this.remove();
    }

    @Override
    public void render(VertexConsumer buffer, Camera camera, float partialTicks) {
        float age = this.age + partialTicks;
        float life = Mth.clamp(age / this.lifetime, 0f, 1f);
        float grow = Mth.clamp(age / GROW_TICKS, 0f, 1f) - 1f;
        float radius = this.size * Math.max(0.05f, 1f + (GROW_OVERSHOOT + 1f) * grow * grow * grow + GROW_OVERSHOOT * grow * grow);
        float fade = Mth.clamp((1f - life) / FADE_SHARE, 0f, 1f);
        float flash = 1f - Mth.clamp(age / FLASH_TICKS, 0f, 1f);

        int block = Math.max(MIN_BLOCK_LIGHT, (int) (15 * flash));
        int world = this.getLightColor(partialTicks);
        int light = LightTexture.pack(Math.max(LightTexture.block(world), block), LightTexture.sky(world));
        float r = Mth.lerp(flash, 0.86f, 1f);
        float g = Mth.lerp(flash, 0.96f, 1f);

        Vec3 cam = camera.getPosition();
        float cx = (float) (this.x - cam.x);
        float cy = (float) (this.y - cam.y) + this.heightOffset;
        float cz = (float) (this.z - cam.z);
        float cos = Mth.cos(this.yaw) * radius;
        float sin = Mth.sin(this.yaw) * radius;

        vertex(buffer, cx - cos + sin, cy, cz - sin - cos, this.getU0(), this.getV0(), r, g, ALPHA * fade, light);
        vertex(buffer, cx - cos - sin, cy, cz - sin + cos, this.getU0(), this.getV1(), r, g, ALPHA * fade, light);
        vertex(buffer, cx + cos - sin, cy, cz + sin + cos, this.getU1(), this.getV1(), r, g, ALPHA * fade, light);
        vertex(buffer, cx + cos + sin, cy, cz + sin - cos, this.getU1(), this.getV0(), r, g, ALPHA * fade, light);
    }

    private static void vertex(VertexConsumer buffer, float x, float y, float z, float u, float v, float r, float g, float a, int light) {
        buffer.addVertex(x, y, z).setUv(u, v).setColor(r, g, 1f, a).setLight(light);
    }

    @Override
    public AABB getRenderBoundingBox(float partialTicks) {
        double reach = this.size * 1.5;
        return new AABB(this.x - reach, this.y - 0.2, this.z - reach, this.x + reach, this.y + 0.2, this.z + reach);
    }

    @Override
    public ParticleRenderType getRenderType() {
        return ParticleRenderType.PARTICLE_SHEET_TRANSLUCENT;
    }

    public static class Provider implements ParticleProvider<SimpleParticleType> {

        private final SpriteSet sprites;

        public Provider(SpriteSet sprites) {
            this.sprites = sprites;
        }

        @Override
        public @Nullable Particle createParticle(SimpleParticleType type, ClientLevel level, double x, double y, double z,
                                                 double size, double lifetime, double yaw) {
            return new FrostPatchParticle(level, x, y, z, (float) Math.max(0.05, size), Math.max(1, (int) lifetime), (float) yaw, this.sprites);
        }
    }
}
