package net.tiew.operationWild.entity.skin;

import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ItemParticleOption;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import org.joml.Vector3f;

import java.util.function.Supplier;

public enum OWSkinTheme {

    FIRE(() -> ParticleTypes.FLAME, () -> ParticleTypes.LAVA, () -> SoundEvents.BLAZE_SHOOT, 0.9f, Shape.PILLAR),
    INFERNO(() -> ParticleTypes.FLAME, () -> ParticleTypes.LARGE_SMOKE, () -> SoundEvents.FIRECHARGE_USE, 0.7f, Shape.RING),
    MAGMA(() -> ParticleTypes.LAVA, () -> ParticleTypes.FLAME, () -> SoundEvents.LAVA_EXTINGUISH, 0.7f, Shape.PILLAR),
    SOUL(() -> ParticleTypes.SOUL_FIRE_FLAME, () -> ParticleTypes.SOUL, () -> SoundEvents.SOUL_ESCAPE.value(), 0.8f, Shape.SPIRAL),
    SPECTRE(() -> ParticleTypes.SOUL, () -> ParticleTypes.WHITE_ASH, () -> SoundEvents.VEX_CHARGE, 0.7f, Shape.RING),
    BONE(() -> item(Items.BONE), () -> ParticleTypes.SOUL_FIRE_FLAME, () -> SoundEvents.SKELETON_HURT, 0.7f, Shape.BURST),
    ROT(() -> ParticleTypes.SOUL, () -> item(Items.ROTTEN_FLESH), () -> SoundEvents.ZOMBIE_HURT, 0.6f, Shape.BURST),
    POISON(() -> dust(0x7BCB3A, 1.4f), () -> ParticleTypes.ITEM_SLIME, () -> SoundEvents.LLAMA_SPIT, 0.7f, Shape.SPIRAL),
    VENOM_BREATH(() -> dust(0x9BE04A, 1.6f), () -> ParticleTypes.SPIT, () -> SoundEvents.ENDER_DRAGON_GROWL, 1.6f, Shape.TRIPLE),
    ICE(() -> ParticleTypes.SNOWFLAKE, () -> block(Blocks.ICE), () -> SoundEvents.GLASS_BREAK, 1.3f, Shape.RING),
    THUNDER(() -> ParticleTypes.ELECTRIC_SPARK, () -> ParticleTypes.END_ROD, () -> SoundEvents.TRIDENT_THUNDER.value(), 1.5f, Shape.PILLAR),
    COSMIC(() -> ParticleTypes.END_ROD, () -> ParticleTypes.PORTAL, () -> SoundEvents.AMETHYST_BLOCK_RESONATE, 0.8f, Shape.SPIRAL),
    LUNAR(() -> ParticleTypes.END_ROD, () -> dust(0xC9D6F2, 1.2f), () -> SoundEvents.AMETHYST_BLOCK_CHIME, 0.6f, Shape.RING),
    MAGIC(() -> ParticleTypes.WITCH, () -> ParticleTypes.ENCHANT, () -> SoundEvents.EVOKER_CAST_SPELL, 1.2f, Shape.RING),
    HOLY(() -> ParticleTypes.END_ROD, () -> dust(0xF6E3A1, 1.3f), () -> SoundEvents.BELL_RESONATE, 1.5f, Shape.PILLAR),
    SOLAR(() -> dust(0xFFC64A, 1.6f), () -> ParticleTypes.FLAME, () -> SoundEvents.BEACON_ACTIVATE, 1.5f, Shape.RING),
    SAKURA(() -> ParticleTypes.CHERRY_LEAVES, () -> block(Blocks.CHERRY_LEAVES), () -> SoundEvents.CHERRY_LEAVES_BREAK, 0.8f, Shape.RAIN),
    NATURE(() -> ParticleTypes.HAPPY_VILLAGER, () -> block(Blocks.MOSS_BLOCK), () -> SoundEvents.AZALEA_LEAVES_BREAK, 0.7f, Shape.RING),
    SWAMP(() -> ParticleTypes.ITEM_SLIME, () -> block(Blocks.MUD), () -> SoundEvents.MUD_BREAK, 0.6f, Shape.RING),
    ABYSS(() -> ParticleTypes.GLOW_SQUID_INK, () -> ParticleTypes.GLOW, () -> SoundEvents.ELDER_GUARDIAN_AMBIENT, 1.4f, Shape.SPIRAL),
    TIDE(() -> ParticleTypes.SPLASH, () -> ParticleTypes.BUBBLE_POP, () -> SoundEvents.TRIDENT_RIPTIDE_1.value(), 0.8f, Shape.RING),
    CORAL(() -> ParticleTypes.NAUTILUS, () -> ParticleTypes.BUBBLE_POP, () -> SoundEvents.CONDUIT_ATTACK_TARGET, 0.8f, Shape.RING),
    INK(() -> ParticleTypes.SQUID_INK, () -> dust(0x6B3FA0, 1.6f), () -> SoundEvents.SQUID_SQUIRT, 0.6f, Shape.TRIPLE),
    SCULK(() -> ParticleTypes.SCULK_SOUL, () -> ParticleTypes.SCULK_CHARGE_POP, () -> SoundEvents.SCULK_BLOCK_BREAK, 0.6f, Shape.WAVE),
    NETHER(() -> ParticleTypes.REVERSE_PORTAL, () -> ParticleTypes.CRIMSON_SPORE, () -> SoundEvents.RESPAWN_ANCHOR_DEPLETE.value(), 1.2f, Shape.SPIRAL),
    DARK(() -> ParticleTypes.LARGE_SMOKE, () -> dust(0x2A2A31, 1.8f), () -> SoundEvents.WITHER_SHOOT, 0.6f, Shape.PILLAR),
    REAPER(() -> ParticleTypes.SOUL_FIRE_FLAME, () -> ParticleTypes.SWEEP_ATTACK, () -> SoundEvents.WITHER_SKELETON_HURT, 0.6f, Shape.SLASH),
    SAND(() -> block(Blocks.SAND), () -> dust(0xE8C15A, 1.4f), () -> SoundEvents.SAND_BREAK, 0.7f, Shape.SPIRAL),
    JADE(() -> dust(0x3FAF82, 1.4f), () -> ParticleTypes.FLAME, () -> SoundEvents.ENDER_DRAGON_FLAP, 1.4f, Shape.SPIRAL),
    FEATHER(() -> item(Items.FEATHER), () -> ParticleTypes.CLOUD, () -> SoundEvents.PHANTOM_FLAP, 0.9f, Shape.RAIN),
    FOX(() -> ParticleTypes.SOUL_FIRE_FLAME, () -> dust(0xB9A2F0, 1.4f), () -> SoundEvents.FOX_SCREECH, 1.3f, Shape.RING),
    BEAST(() -> ParticleTypes.CRIT, () -> dust(0x3E7F52, 1.4f), () -> SoundEvents.RAVAGER_ROAR, 1.5f, Shape.TRIPLE),
    STONE(() -> block(Blocks.STONE), () -> block(Blocks.MOSSY_COBBLESTONE), () -> SoundEvents.DEEPSLATE_BREAK, 0.6f, Shape.WAVE),
    CRYSTAL(() -> block(Blocks.AMETHYST_BLOCK), () -> ParticleTypes.END_ROD, () -> SoundEvents.AMETHYST_CLUSTER_BREAK, 0.9f, Shape.BURST),
    ROYAL(() -> dust(0xF2C14E, 1.4f), () -> dust(0xC8364A, 1.4f), () -> SoundEvents.TOTEM_USE, 1.8f, Shape.RAIN),
    TREASURE(() -> item(Items.GOLD_NUGGET), () -> dust(0xF7D35C, 1.2f), () -> SoundEvents.AMETHYST_BLOCK_CHIME, 1.2f, Shape.BURST),
    STEEL(() -> ParticleTypes.CRIT, () -> ParticleTypes.SWEEP_ATTACK, () -> SoundEvents.PLAYER_ATTACK_SWEEP, 0.8f, Shape.SLASH),
    KATANA(() -> ParticleTypes.SWEEP_ATTACK, () -> dust(0xD8DDE6, 1.1f), () -> SoundEvents.TRIDENT_THROW.value(), 1.4f, Shape.SLASH),
    BOXING(() -> ParticleTypes.CRIT, () -> ParticleTypes.CLOUD, () -> SoundEvents.PLAYER_ATTACK_KNOCKBACK, 0.7f, Shape.BURST),
    MECHA(() -> ParticleTypes.ELECTRIC_SPARK, () -> ParticleTypes.LARGE_SMOKE, () -> SoundEvents.IRON_GOLEM_ATTACK, 0.7f, Shape.BURST),
    STEAM(() -> ParticleTypes.CLOUD, () -> ParticleTypes.CRIT, () -> SoundEvents.PISTON_EXTEND, 0.8f, Shape.BURST),
    FORGE(() -> ParticleTypes.LAVA, () -> ParticleTypes.CRIT, () -> SoundEvents.ANVIL_LAND, 1.4f, Shape.BURST),
    ROCKET(() -> ParticleTypes.FIREWORK, () -> ParticleTypes.CLOUD, () -> SoundEvents.FIREWORK_ROCKET_LAUNCH, 0.8f, Shape.PILLAR),
    CANNON(() -> ParticleTypes.EXPLOSION, () -> ParticleTypes.LARGE_SMOKE, () -> SoundEvents.GENERIC_EXPLODE.value(), 1.4f, Shape.BURST),
    GLITCH(() -> ParticleTypes.ELECTRIC_SPARK, () -> dust(0x38E0D0, 1.2f), () -> SoundEvents.NOTE_BLOCK_BIT.value(), 0.5f, Shape.SPIRAL),
    MUSIC(() -> ParticleTypes.NOTE, () -> ParticleTypes.CRIT, () -> SoundEvents.NOTE_BLOCK_BASS.value(), 0.8f, Shape.SPIRAL),
    ROCK(() -> ParticleTypes.NOTE, () -> ParticleTypes.ELECTRIC_SPARK, () -> SoundEvents.NOTE_BLOCK_DIDGERIDOO.value(), 0.6f, Shape.WAVE),
    PARTY(() -> dust(0xE8628F, 1.3f), () -> dust(0x4FB3E8, 1.3f), () -> SoundEvents.FIREWORK_ROCKET_TWINKLE, 1.2f, Shape.RAIN),
    JOKER(() -> item(Items.PAPER), () -> dust(0x7C3FB0, 1.4f), () -> SoundEvents.WITCH_CELEBRATE, 1.2f, Shape.RAIN),
    BAKERY(() -> item(Items.BREAD), () -> ParticleTypes.CLOUD, () -> SoundEvents.WOOL_BREAK, 0.7f, Shape.BURST),
    PAPER(() -> item(Items.PAPER), () -> ParticleTypes.CLOUD, () -> SoundEvents.BOOK_PAGE_TURN, 0.8f, Shape.RAIN),
    WOOD(() -> block(Blocks.OAK_LOG), () -> ParticleTypes.CRIT, () -> SoundEvents.AXE_STRIP, 0.7f, Shape.BURST),
    WATER_JET(() -> ParticleTypes.SPLASH, () -> ParticleTypes.CLOUD, () -> SoundEvents.PLAYER_SPLASH_HIGH_SPEED, 1.2f, Shape.TRIPLE),
    RUBBLE(() -> block(Blocks.DIRT), () -> ParticleTypes.CLOUD, () -> SoundEvents.GRAVEL_BREAK, 0.6f, Shape.WAVE),
    PLAGUE(() -> ParticleTypes.WITCH, () -> dust(0x6F8F3A, 1.4f), () -> SoundEvents.SPLASH_POTION_BREAK, 0.8f, Shape.RING),
    GRAVE(() -> ParticleTypes.ASH, () -> ParticleTypes.SOUL, () -> SoundEvents.SOUL_SAND_BREAK, 0.6f, Shape.BURST),
    SIREN(() -> dust(0x3B6FE0, 1.6f), () -> dust(0xD9434E, 1.6f), () -> SoundEvents.NOTE_BLOCK_PLING.value(), 0.8f, Shape.RING),
    CANDLE(() -> ParticleTypes.SMALL_FLAME, () -> ParticleTypes.WAX_ON, () -> SoundEvents.CANDLE_EXTINGUISH, 0.8f, Shape.RAIN),
    EXPLORER(() -> block(Blocks.JUNGLE_LEAVES), () -> ParticleTypes.CRIT, () -> SoundEvents.AZALEA_LEAVES_BREAK, 0.8f, Shape.SLASH),
    PAINT(() -> dust(0xD9534F, 1.5f), () -> dust(0x3F8FD2, 1.5f), () -> SoundEvents.SLIME_SQUISH, 1.2f, Shape.TRIPLE),
    TOY(() -> dust(0x57B947, 1.4f), () -> ParticleTypes.CLOUD, () -> SoundEvents.BAMBOO_WOOD_BREAK, 1.6f, Shape.BURST),
    REDSTONE(() -> dust(0xE02A1E, 1.4f), () -> ParticleTypes.ELECTRIC_SPARK, () -> SoundEvents.PISTON_EXTEND, 1.3f, Shape.WAVE),
    BLIZZARD(() -> ParticleTypes.SNOWFLAKE, () -> ParticleTypes.CLOUD, () -> SoundEvents.PLAYER_HURT_FREEZE, 0.7f, Shape.SPIRAL),
    ENDER(() -> ParticleTypes.PORTAL, () -> ParticleTypes.REVERSE_PORTAL, () -> SoundEvents.ENDERMAN_TELEPORT, 0.8f, Shape.SPIRAL),
    ARROWS(() -> item(Items.ARROW), () -> ParticleTypes.CRIT, () -> SoundEvents.ARROW_SHOOT, 0.9f, Shape.RAIN),
    CLOCKWORK(() -> item(Items.CLOCK), () -> ParticleTypes.NOTE, () -> SoundEvents.NOTE_BLOCK_CHIME.value(), 1.1f, Shape.RING);

    public enum Shape {
        BURST, RING, PILLAR, SPIRAL, RAIN, SLASH, TRIPLE, WAVE
    }

    private final Supplier<ParticleOptions> particle;
    private final Supplier<ParticleOptions> accent;
    private final Supplier<SoundEvent> sound;
    public final float pitch;
    public final Shape shape;

    OWSkinTheme(Supplier<ParticleOptions> particle, Supplier<ParticleOptions> accent, Supplier<SoundEvent> sound, float pitch, Shape shape) {
        this.particle = particle;
        this.accent = accent;
        this.sound = sound;
        this.pitch = pitch;
        this.shape = shape;
    }

    public ParticleOptions particle() {
        return this.particle.get();
    }

    public ParticleOptions accent() {
        return this.accent.get();
    }

    public SoundEvent sound() {
        return this.sound.get();
    }

    private static ParticleOptions dust(int color, float size) {
        return new DustParticleOptions(new Vector3f((color >> 16 & 255) / 255f, (color >> 8 & 255) / 255f, (color & 255) / 255f), size);
    }

    private static ParticleOptions block(Block block) {
        return new BlockParticleOption(ParticleTypes.BLOCK, block.defaultBlockState());
    }

    private static ParticleOptions item(Item item) {
        return new ItemParticleOption(ParticleTypes.ITEM, new ItemStack(item));
    }
}
