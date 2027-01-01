package net.tiew.operationWild.client;

import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.Particle;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.material.FogType;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.ViewportEvent;
import net.tiew.operationWild.OperationWild;
import net.tiew.operationWild.client.cinematic.OWCinematicPlayer;
import net.tiew.operationWild.networking.packets.to_client.SyncStoryQuestsPacket;
import net.tiew.operationWild.quests.story.OWStoryQuest;
import org.jetbrains.annotations.Nullable;
import org.joml.Vector3f;

@EventBusSubscriber(modid = OperationWild.MOD_ID, bus = EventBusSubscriber.Bus.GAME, value = Dist.CLIENT)
public final class OWTempleAmbience {

    private static final RandomSource RANDOM = RandomSource.create();
    private static final double FULL = 58.0;
    private static final double GONE = 128.0;
    private static final double BURIED = 14.0;
    private static final float EASE = 0.05F;
    private static final float CINEMATIC = 0.2F;
    private static final double CRANE = 25.0;
    private static final float NEAR = 1.0F;
    private static final float FAR = 62.0F;
    private static final float RED = 0.34F;
    private static final float GREEN = 0.50F;
    private static final float BLUE = 0.25F;
    private static final float NIGHT = 0.18F;
    private static final double DOOR = 16.0;
    private static final int HEARTBEAT = 52;
    private static final DustParticleOptions MOTE = new DustParticleOptions(new Vector3f(0.70F, 0.95F, 0.36F), 0.55F);
    private static final BlockParticleOption LEAF = new BlockParticleOption(ParticleTypes.FALLING_DUST, Blocks.JUNGLE_LEAVES.defaultBlockState());

    private static float before;
    private static float blend;
    private static int nextCall = 100;
    private static @Nullable OWTempleHum hum;

    private OWTempleAmbience() {
    }

    static float strength() {
        return blend;
    }

    private static @Nullable BlockPos site() {
        SyncStoryQuestsPacket.Active active = OWClientStoryQuests.active();
        if (active == null || !active.inside() || active.quest() != OWStoryQuest.BURIED_TEMPLE) return null;
        return active.site().orElse(null);
    }

    private static float wanted(@Nullable BlockPos site, Vec3 eye) {
        if (site == null) return 0.0F;
        double dx = eye.x - site.getX() - 0.5;
        double dz = eye.z - site.getZ() - 0.5;
        double close = Mth.clamp((GONE - Math.sqrt(dx * dx + dz * dz)) / (GONE - FULL), 0.0, 1.0);
        double open = Mth.clamp((eye.y - site.getY() + BURIED) / BURIED, 0.0, 1.0);
        double result = close * close * (3.0 - 2.0 * close) * open;
        return (float) (OWCinematicPlayer.isPlaying() && eye.y - site.getY() > CRANE ? result * CINEMATIC : result);
    }

    @SubscribeEvent
    public static void onTick(ClientTickEvent.Post event) {
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.level == null || minecraft.player == null) {
            before = 0.0F;
            blend = 0.0F;
            hum = null;
            return;
        }
        if (minecraft.isPaused()) return;
        BlockPos site = site();
        Vec3 eye = minecraft.gameRenderer.getMainCamera().getPosition();
        before = blend;
        blend += (wanted(site, eye) - blend) * EASE;
        if (blend < 0.004F) {
            blend = 0.0F;
            return;
        }
        if (hum == null || hum.isStopped()) {
            hum = new OWTempleHum();
            minecraft.getSoundManager().play(hum);
        }
        drift(minecraft, minecraft.level, eye);
        call(minecraft.level, eye);
        if (site != null && eye.distanceTo(Vec3.atCenterOf(site)) < DOOR && minecraft.level.getGameTime() % HEARTBEAT == 0) {
            minecraft.level.playLocalSound(site.getX(), site.getY() + 6, site.getZ(), SoundEvents.WARDEN_HEARTBEAT, SoundSource.AMBIENT, 0.9F * blend, 0.5F, false);
        }
    }

    private static void drift(Minecraft minecraft, ClientLevel level, Vec3 eye) {
        for (int i = 0; i < 9; i++) {
            if (RANDOM.nextFloat() < blend) scatter(level, ParticleTypes.SPORE_BLOSSOM_AIR, eye, 14.0, -3.0, 9.0);
        }
        if (RANDOM.nextFloat() < blend * 0.9F) scatter(level, MOTE, eye, 12.0, -2.0, 5.0);
        if (RANDOM.nextFloat() < blend * 0.8F) scatter(level, LEAF, eye, 13.0, 4.0, 11.0);
        if (RANDOM.nextFloat() >= blend * 0.55F) return;
        double x = eye.x + (RANDOM.nextDouble() - 0.5) * 34.0;
        double z = eye.z + (RANDOM.nextDouble() - 0.5) * 34.0;
        BlockPos.MutableBlockPos ground = BlockPos.containing(x, eye.y + 3.0, z).mutable();
        if (ground.getY() > level.getHeight(Heightmap.Types.MOTION_BLOCKING, ground.getX(), ground.getZ()) + 4) return;
        for (int i = 0; i < 12 && level.getBlockState(ground.below()).getCollisionShape(level, ground.below()).isEmpty(); i++) ground.move(0, -1, 0);
        if (!level.getBlockState(ground).getCollisionShape(level, ground).isEmpty()) return;
        Particle mist = minecraft.particleEngine.createParticle(ParticleTypes.CAMPFIRE_COSY_SMOKE, x, ground.getY() + 0.3, z,
                (RANDOM.nextDouble() - 0.5) * 0.03, 0.004, (RANDOM.nextDouble() - 0.5) * 0.03);
        if (mist == null) return;
        float shade = 0.75F + RANDOM.nextFloat() * 0.25F;
        mist.setColor(0.78F * shade, shade, 0.58F * shade);
        mist.scale(1.8F);
    }

    private static void scatter(ClientLevel level, ParticleOptions particle, Vec3 eye, double reach, double low, double high) {
        double x = eye.x + (RANDOM.nextDouble() - 0.5) * 2.0 * reach;
        double y = eye.y + low + RANDOM.nextDouble() * (high - low);
        double z = eye.z + (RANDOM.nextDouble() - 0.5) * 2.0 * reach;
        if (level.getBlockState(BlockPos.containing(x, y, z)).isAir()) level.addParticle(particle, x, y, z, 0.0, 0.0, 0.0);
    }

    private static void call(ClientLevel level, Vec3 eye) {
        if (--nextCall > 0) return;
        nextCall = 90 + RANDOM.nextInt(170);
        if (RANDOM.nextFloat() > blend) return;
        SoundEvent sound = switch (RANDOM.nextInt(7)) {
            case 0, 1 -> SoundEvents.PARROT_AMBIENT;
            case 2 -> SoundEvents.FROG_AMBIENT;
            case 3 -> SoundEvents.AZALEA_LEAVES_BREAK;
            case 4 -> SoundEvents.WOOD_STEP;
            case 5 -> SoundEvents.AMBIENT_CAVE.value();
            default -> SoundEvents.OCELOT_AMBIENT;
        };
        double angle = RANDOM.nextDouble() * Math.PI * 2.0;
        double away = 9.0 + RANDOM.nextDouble() * 6.0;
        level.playLocalSound(eye.x + Math.cos(angle) * away, eye.y + 3.0, eye.z + Math.sin(angle) * away, sound, SoundSource.AMBIENT, 0.8F * blend, 0.6F + RANDOM.nextFloat() * 0.25F, false);
    }

    private static float at(double partialTick) {
        return Mth.lerp((float) partialTick, before, blend);
    }

    private static boolean isInAir(Camera camera) {
        return camera.getFluidInCamera() == FogType.NONE;
    }

    @SubscribeEvent
    public static void onFogColor(ViewportEvent.ComputeFogColor event) {
        float amount = at(event.getPartialTick());
        if (amount <= 0.0F || !isInAir(event.getCamera())) return;
        float light = NIGHT + (1.0F - NIGHT) * Math.max(event.getRed(), Math.max(event.getGreen(), event.getBlue()));
        event.setRed(Mth.lerp(amount, event.getRed(), RED * light));
        event.setGreen(Mth.lerp(amount, event.getGreen(), GREEN * light));
        event.setBlue(Mth.lerp(amount, event.getBlue(), BLUE * light));
    }

    @SubscribeEvent
    public static void onFog(ViewportEvent.RenderFog event) {
        float amount = at(event.getPartialTick());
        if (amount <= 0.0F || !isInAir(event.getCamera())) return;
        event.setNearPlaneDistance(Mth.lerp(amount, event.getNearPlaneDistance(), NEAR));
        event.setFarPlaneDistance(Mth.lerp(amount, event.getFarPlaneDistance(), Math.min(FAR, event.getFarPlaneDistance())));
        event.setCanceled(true);
    }
}
