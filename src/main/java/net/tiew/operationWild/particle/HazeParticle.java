package net.tiew.operationWild.particle;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.Tesselator;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleProvider;
import net.minecraft.client.particle.ParticleRenderType;
import net.minecraft.client.renderer.texture.TextureManager;
import net.minecraft.client.particle.SpriteSet;
import net.minecraft.client.particle.TextureSheetParticle;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.util.Mth;
import org.jetbrains.annotations.Nullable;

public class HazeParticle extends TextureSheetParticle {
    private static final ParticleRenderType VEIL = new ParticleRenderType() {
        @Override
        public BufferBuilder begin(Tesselator tesselator, TextureManager textures) {
            BufferBuilder builder = ParticleRenderType.PARTICLE_SHEET_TRANSLUCENT.begin(tesselator, textures);
            RenderSystem.depthMask(false);
            return builder;
        }

        @Override
        public String toString() {
            return "OW_HAZE";
        }
    };

    private static final float APPEAR = 0.18f;
    private static final float VANISH = 0.45f;

    public enum Style {
        SMOKE(0.075f, 0.080f, 0.085f, 0.62f, 0.35f, 1.35f, 90, 60, 0.985f, 0),
        TOXIC(0.30f, 0.62f, 0.26f, 0.38f, 0.9f, 1.7f, 70, 50, 0.97f, 150),
        GROUND(0.26f, 0.40f, 0.29f, 0.40f, 1.3f, 2.4f, 100, 60, 0.97f, 110),
        DUST(0.47f, 0.41f, 0.34f, 0.62f, 0.7f, 2.6f, 34, 26, 0.93f, 0),
        VAPOR(0.15f, 0.15f, 0.33f, 0.42f, 1.5f, 3.4f, 110, 70, 0.985f, 150);

        private final float red;
        private final float green;
        private final float blue;
        private final float opacity;
        private final float startSize;
        private final float endSize;
        private final int life;
        private final int lifeJitter;
        private final float drag;
        private final int glow;

        Style(float red, float green, float blue, float opacity, float startSize, float endSize, int life, int lifeJitter, float drag, int glow) {
            this.red = red;
            this.green = green;
            this.blue = blue;
            this.opacity = opacity;
            this.startSize = startSize;
            this.endSize = endSize;
            this.life = life;
            this.lifeJitter = lifeJitter;
            this.drag = drag;
            this.glow = glow;
        }
    }

    private final Style style;
    private final float scale;
    private final float spin;

    protected HazeParticle(ClientLevel level, double x, double y, double z, double vx, double vy, double vz, SpriteSet sprites, Style style) {
        super(level, x, y, z);
        this.style = style;
        this.xd = vx + (random.nextDouble() - 0.5D) * 0.01D;
        this.yd = vy;
        this.zd = vz + (random.nextDouble() - 0.5D) * 0.01D;
        this.friction = style == Style.SMOKE ? 1.0f : style.drag;
        this.gravity = 0f;
        this.hasPhysics = false;
        this.lifetime = style.life + this.random.nextInt(style.lifeJitter);
        float shade = 0.8f + this.random.nextFloat() * 0.4f;
        float blue = style == Style.VAPOR ? this.random.nextFloat() : 0f;
        this.setColor(style.red * shade * (1f - blue * 0.6f), style.green * shade, style.blue * shade);
        this.scale = (style == Style.SMOKE ? 0.6f + (float) Math.min(vy, 0.12D) * 7.0f : 1.0f) * (0.8f + this.random.nextFloat() * 0.4f);
        this.spin = (this.random.nextFloat() - 0.5f) * 0.02f;
        this.roll = this.random.nextFloat() * Mth.TWO_PI;
        this.oRoll = this.roll;
        this.alpha = 0f;
        this.quadSize = style.startSize * scale;
        this.pickSprite(sprites);
    }

    @Override
    public ParticleRenderType getRenderType() {
        return VEIL;
    }

    @Override
    public void tick() {
        super.tick();
        float life = Mth.clamp((float) this.age / this.lifetime, 0f, 1f);
        this.alpha = style.opacity * Math.min(1f, life / APPEAR) * Math.min(1f, (1f - life) / VANISH);
        this.quadSize = Mth.lerp(life, style.startSize, style.endSize) * scale;
        this.oRoll = this.roll;
        this.roll += spin;
        if (style == Style.SMOKE) {
            this.xd = this.xd * style.drag + (random.nextDouble() - 0.5D) * 0.004D;
            this.zd = this.zd * style.drag + (random.nextDouble() - 0.5D) * 0.004D;
        }
    }

    @Override
    protected int getLightColor(float partialTick) {
        int light = super.getLightColor(partialTick);
        return Math.max(light & 0xFFFF, style.glow) | light & 0xFFFF0000;
    }

    public static class Provider implements ParticleProvider<SimpleParticleType> {
        private final SpriteSet sprites;
        private final Style style;

        public Provider(SpriteSet sprites, Style style) {
            this.sprites = sprites;
            this.style = style;
        }

        @Override
        public @Nullable Particle createParticle(SimpleParticleType type, ClientLevel level, double x, double y, double z, double vx, double vy, double vz) {
            return new HazeParticle(level, x, y, z, vx, vy, vz, this.sprites, this.style);
        }
    }
}
