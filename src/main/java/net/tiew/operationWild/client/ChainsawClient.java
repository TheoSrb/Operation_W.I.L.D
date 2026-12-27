package net.tiew.operationWild.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.tiew.operationWild.OperationWild;
import net.tiew.operationWild.item.custom.ChainsawItem;

import java.util.HashMap;
import java.util.Map;

@OnlyIn(Dist.CLIENT)
@EventBusSubscriber(modid = OperationWild.MOD_ID, bus = EventBusSubscriber.Bus.GAME, value = Dist.CLIENT)
public final class ChainsawClient {

    private static final int KEEP_RUNNING_TICKS = 4;
    private static final float REV_UP = 0.3f;
    private static final float REV_DOWN = 0.12f;
    private static final float SAWDUST_POWER = 0.5f;

    private static final Map<Integer, Engine> ENGINES = new HashMap<>();

    private ChainsawClient() {}

    private static final class Engine {
        float power;
        float powerO;
        int running;
        ChainsawSound sound;
    }

    @SubscribeEvent
    public static void onClientTick(ClientTickEvent.Post event) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null) {
            ENGINES.clear();
            return;
        }
        if (mc.isPaused()) return;

        for (Player player : mc.level.players()) {
            if (isPulling(player)) ENGINES.computeIfAbsent(player.getId(), id -> new Engine()).running = KEEP_RUNNING_TICKS;
        }
        ENGINES.entrySet().removeIf(entry -> !tick(mc, entry.getKey(), entry.getValue()));
    }

    private static boolean tick(Minecraft mc, int id, Engine engine) {
        engine.powerO = engine.power;
        if (!(mc.level.getEntity(id) instanceof Player player) || !player.isAlive() || !holdsChainsaw(player)) return false;
        boolean running = engine.running > 0;
        if (running) engine.running--;
        engine.power = Mth.approach(engine.power, running ? 1f : 0f, running ? REV_UP : REV_DOWN);
        if (engine.power <= 0f && engine.powerO <= 0f) return false;

        if (engine.sound == null) {
            engine.sound = new ChainsawSound(player);
            mc.getSoundManager().play(engine.sound);
        }
        if (running && engine.power >= SAWDUST_POWER) sawdust(mc.level, player);
        return true;
    }

    private static boolean isPulling(Player player) {
        return player.swinging && player.swingingArm == InteractionHand.MAIN_HAND && holdsChainsaw(player) && !player.isSpectator();
    }

    private static boolean holdsChainsaw(Player player) {
        return player.getMainHandItem().getItem() instanceof ChainsawItem;
    }

    private static void sawdust(ClientLevel level, Player player) {
        HitResult hit = player.pick(player.blockInteractionRange(), 1f, false);
        if (!(hit instanceof BlockHitResult cut) || hit.getType() != HitResult.Type.BLOCK) return;
        BlockState state = level.getBlockState(cut.getBlockPos());
        if (!state.is(BlockTags.MINEABLE_WITH_AXE)) return;

        RandomSource random = level.random;
        Vec3 out = player.getLookAngle().scale(-0.12);
        Vec3 at = hit.getLocation().add(out.scale(0.5));
        for (int i = 0; i < 2; i++) {
            level.addParticle(new BlockParticleOption(ParticleTypes.BLOCK, state), at.x, at.y, at.z,
                    out.x + (random.nextDouble() - 0.5) * 0.14, 0.06 + random.nextDouble() * 0.1, out.z + (random.nextDouble() - 0.5) * 0.14);
        }
    }

    public static boolean isRunning(Player player) {
        Engine engine = ENGINES.get(player.getId());
        return engine != null && engine.running > 0;
    }

    public static float power(Player player, float partialTick) {
        Engine engine = ENGINES.get(player.getId());
        return engine == null ? 0f : Mth.lerp(partialTick, engine.powerO, engine.power);
    }

    static boolean hasEngine(Player player) {
        return ENGINES.containsKey(player.getId());
    }
}
