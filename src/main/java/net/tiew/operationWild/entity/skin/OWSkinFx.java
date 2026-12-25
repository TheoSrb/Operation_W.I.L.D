package net.tiew.operationWild.entity.skin;

import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.DustColorTransitionOptions;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleType;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.tiew.operationWild.entity.OWEntity;
import net.tiew.operationWild.particle.OWParticles;
import org.jetbrains.annotations.Nullable;
import org.joml.Vector3f;

import java.util.EnumSet;
import java.util.Set;
import java.util.concurrent.ThreadLocalRandom;

public final class OWSkinFx {

    private static final float LIGHT_THRESHOLD = 0.62f;
    private static final float ACCENT_CHANCE = 0.35f;
    private static final float LIQUID_CHANCE = 0.5f;
    private static final float COMMON_CHANCE = 0.4f;
    private static final float SPARK_SIZE = 1.1f;

    private static final Set<Block> SIGNATURE_BLOCKS = Set.of(Blocks.MOSS_BLOCK, Blocks.COBWEB, Blocks.PACKED_ICE, Blocks.BLUE_ICE,
            Blocks.ICE, Blocks.COBBLESTONE);
    private static final Set<ParticleType<?>> SPARKS = Set.of(ParticleTypes.ITEM_SLIME, ParticleTypes.SPIT, ParticleTypes.SNOWFLAKE,
            ParticleTypes.END_ROD, ParticleTypes.GLOW, ParticleTypes.SPORE_BLOSSOM_AIR, ParticleTypes.FALLING_SPORE_BLOSSOM,
            ParticleTypes.WHITE_ASH, ParticleTypes.ELECTRIC_SPARK, ParticleTypes.SQUID_INK, ParticleTypes.GLOW_SQUID_INK,
            ParticleTypes.ENCHANT, ParticleTypes.WAX_ON, ParticleTypes.NOTE);
    private static final Set<ParticleType<?>> LIQUIDS = Set.of(ParticleTypes.SPLASH, ParticleTypes.BUBBLE, ParticleTypes.BUBBLE_POP,
            ParticleTypes.BUBBLE_COLUMN_UP, ParticleTypes.FALLING_WATER, ParticleTypes.DRIPPING_WATER, ParticleTypes.FISHING);
    private static final Set<ParticleType<?>> COMMON = Set.of(ParticleTypes.CRIT, ParticleTypes.CLOUD, ParticleTypes.POOF);
    private static final Set<ParticleType<?>> TOO_HEAVY = Set.of(ParticleTypes.EXPLOSION, ParticleTypes.SWEEP_ATTACK, ParticleTypes.LAVA,
            ParticleTypes.LARGE_SMOKE, ParticleTypes.NOTE, ParticleTypes.FIREWORK, ParticleTypes.SQUID_INK, ParticleTypes.GLOW_SQUID_INK);
    private static final Set<OWSkinTheme> BURNING = EnumSet.of(OWSkinTheme.FIRE, OWSkinTheme.INFERNO, OWSkinTheme.MAGMA,
            OWSkinTheme.SOUL, OWSkinTheme.NETHER);

    private OWSkinFx() {
    }

    public static @Nullable OWEntity source(@Nullable Entity entity) {
        if (entity instanceof OWEntity animal) return animal;
        if (entity instanceof OWSkinFxSource proxy) return proxy.skinFxSource() instanceof OWEntity animal ? animal : null;
        if (entity instanceof Projectile projectile) return projectile.getOwner() instanceof OWEntity animal ? animal : null;
        return null;
    }

    public static @Nullable OWCosmeticSkin skin(@Nullable Entity entity) {
        OWEntity animal = source(entity);
        return animal == null ? null : OWCosmeticSkins.of(animal);
    }

    public static String key(@Nullable Entity entity) {
        OWCosmeticSkin skin = skin(entity);
        return skin == null ? "" : skin.modelId();
    }

    public static @Nullable OWCosmeticSkin byKey(@Nullable String key) {
        if (key == null || key.isEmpty()) return null;
        return OWCosmeticSkins.all().stream().filter(skin -> skin.modelId().equals(key)).findFirst().orElse(null);
    }

    public static OWSkinPalettes.@Nullable Palette palette(@Nullable Entity entity) {
        return palette(skin(entity));
    }

    public static OWSkinPalettes.@Nullable Palette palette(@Nullable OWCosmeticSkin skin) {
        return skin == null ? null : OWSkinPalettes.of(skin);
    }

    public static ParticleOptions tint(@Nullable Entity entity, ParticleOptions particle) {
        return tint(skin(entity), particle);
    }

    public static ParticleOptions tint(@Nullable OWCosmeticSkin skin, ParticleOptions particle) {
        OWSkinPalettes.Palette palette = skin == null ? null : OWSkinPalettes.of(skin);
        if (palette == null) return particle;
        if (particle instanceof DustParticleOptions dust) {
            Vector3f color = dust.getColor();
            return isBlood(color) ? particle : dust(luminance(color) > LIGHT_THRESHOLD ? palette.light() : palette.main(), dust.getScale());
        }
        if (particle instanceof DustColorTransitionOptions dust) {
            return new DustColorTransitionOptions(vector(palette.light()), vector(palette.main()), dust.getScale());
        }
        if (particle instanceof BlockParticleOption block) {
            return SIGNATURE_BLOCKS.contains(block.getState().getBlock())
                    ? new BlockParticleOption(ParticleTypes.BLOCK, palette.block().defaultBlockState()) : particle;
        }
        ParticleType<?> type = particle.getType();
        if (SPARKS.contains(type)) return spark(skin, palette);
        if (COMMON.contains(type)) return ThreadLocalRandom.current().nextFloat() < COMMON_CHANCE ? spark(skin, palette) : particle;
        if (LIQUIDS.contains(type) || type == OWParticles.WATER_JET_PARTICLE.get()) return liquid(skin, palette, particle);
        return particle;
    }

    private static ParticleOptions spark(OWCosmeticSkin skin, OWSkinPalettes.Palette palette) {
        boolean accent = ThreadLocalRandom.current().nextFloat() < ACCENT_CHANCE;
        ParticleOptions fallback = dust(accent ? palette.light() : palette.main(), SPARK_SIZE);
        if (skin.theme() == null) return fallback;
        ParticleOptions themed = accent ? skin.theme().accent() : skin.theme().particle();
        return TOO_HEAVY.contains(themed.getType()) ? fallback : themed;
    }

    private static ParticleOptions liquid(OWCosmeticSkin skin, OWSkinPalettes.Palette palette, ParticleOptions water) {
        if (skin.theme() == null || !skin.legendary()) return water;
        if (BURNING.contains(skin.theme())) return spark(skin, palette);
        return ThreadLocalRandom.current().nextFloat() < LIQUID_CHANCE ? spark(skin, palette) : water;
    }

    public static BlockState block(@Nullable Entity entity, BlockState original) {
        OWSkinPalettes.Palette palette = palette(entity);
        return palette == null ? original : palette.block().defaultBlockState();
    }

    public static int rgb(@Nullable Entity entity, int original, boolean light) {
        OWSkinPalettes.Palette palette = palette(entity);
        return palette == null ? original : light ? palette.light() : palette.main();
    }

    public static int argb(@Nullable Entity entity, int original, boolean light) {
        return original & 0xFF000000 | rgb(entity, original, light) & 0xFFFFFF;
    }

    public static float[] floats(@Nullable Entity entity, float[] original, boolean light) {
        OWSkinPalettes.Palette palette = palette(entity);
        return palette == null ? original : floats(light ? palette.light() : palette.main());
    }

    public static float[] floats(int rgb) {
        return new float[]{(rgb >> 16 & 255) / 255f, (rgb >> 8 & 255) / 255f, (rgb & 255) / 255f};
    }

    private static DustParticleOptions dust(int rgb, float scale) {
        return new DustParticleOptions(vector(rgb), scale);
    }

    private static Vector3f vector(int rgb) {
        return new Vector3f(floats(rgb));
    }

    private static float luminance(Vector3f color) {
        return Mth.clamp(color.x * 0.3f + color.y * 0.59f + color.z * 0.11f, 0f, 1f);
    }

    private static boolean isBlood(Vector3f color) {
        return color.x > 0.35f && color.y < 0.16f && color.z < 0.16f;
    }
}
