package net.tiew.operationWild.quests.story.temple;

import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.level.Level;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.EntityJoinLevelEvent;
import net.neoforged.neoforge.event.entity.EntityTeleportEvent;
import net.neoforged.neoforge.event.entity.living.MobSpawnEvent;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.neoforge.event.server.ServerStoppedEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;
import net.tiew.operationWild.OperationWild;
import net.tiew.operationWild.quests.story.OWExpedition;
import net.tiew.operationWild.quests.story.OWExpeditionData;
import net.tiew.operationWild.quests.story.OWExpeditionManager;
import net.tiew.operationWild.quests.story.OWStoryQuest;
import org.jetbrains.annotations.Nullable;

import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

@EventBusSubscriber(modid = OperationWild.MOD_ID, bus = EventBusSubscriber.Bus.GAME)
public final class OWTempleRuns {

    private static final Map<ResourceKey<Level>, OWTempleRun> RUNS = new HashMap<>();

    private OWTempleRuns() {
    }

    public static @Nullable OWTempleRun of(ServerPlayer player) {
        OWExpedition expedition = OWExpeditionData.get(player.server).active(player.getUUID());
        return expedition != null && expedition.inside() && expedition.isIn(player.level()) ? RUNS.get(player.level().dimension()) : null;
    }

    public static Optional<Component> objective(ServerPlayer player) {
        return Optional.ofNullable(of(player)).map(OWTempleRun::objective);
    }

    public static Optional<BlockPos> target(ServerPlayer player) {
        return Optional.ofNullable(of(player)).flatMap(OWTempleRun::target);
    }

    public static void tigerSlain(ServerLevel level) {
        for (ServerPlayer player : level.players()) {
            OWTempleRun run = of(player);
            if (run != null) run.outdoors().hunt().slain(player);
        }
    }

    public static void flame(ServerLevel level, int flame) {
        OWTempleRun run = RUNS.get(level.dimension());
        if (run != null) run.flame(flame);
    }

    public static boolean isProtected(ServerLevel level, BlockPos pos) {
        OWTempleRun run = RUNS.get(level.dimension());
        return run != null && run.isProtected(pos);
    }

    @SubscribeEvent
    public static void onServerTick(ServerTickEvent.Post event) {
        MinecraftServer server = event.getServer();
        OWExpeditionData data = OWExpeditionData.get(server);
        Set<ResourceKey<Level>> running = new HashSet<>();
        for (ServerPlayer player : List.copyOf(server.getPlayerList().getPlayers())) {
            if (!OWExpeditionManager.isExpedition(player.level())) continue;
            OWExpedition expedition = data.active(player.getUUID());
            if (expedition == null || expedition.quest() != OWStoryQuest.BURIED_TEMPLE || !expedition.inside() || !expedition.built()
                    || !expedition.isIn(player.level()) || expedition.site().isEmpty()) continue;
            ResourceKey<Level> key = player.level().dimension();
            running.add(key);
            OWTempleRun run = RUNS.get(key);
            if (run == null || run.level() != player.level() || !run.site().equals(expedition.site().get())) {
                run = new OWTempleRun(player.serverLevel(), expedition.site().get());
                RUNS.put(key, run);
            }
            run.tick(player);
        }
        RUNS.entrySet().removeIf(entry -> {
            if (running.contains(entry.getKey())) return false;
            entry.getValue().close();
            return true;
        });
    }

    @SubscribeEvent
    public static void onServerStopped(ServerStoppedEvent event) {
        RUNS.clear();
    }

    @SubscribeEvent(priority = EventPriority.HIGH)
    public static void onUseBlock(PlayerInteractEvent.RightClickBlock event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) return;
        OWTempleRun run = of(player);
        if (run == null || !run.waits(player, event.getLevel().getBlockState(event.getPos()))) return;
        event.setCanceled(true);
        event.setCancellationResult(InteractionResult.SUCCESS);
    }

    @SubscribeEvent
    public static void onUseEntity(PlayerInteractEvent.EntityInteract event) {
        if (!(event.getEntity() instanceof ServerPlayer player) || event.getHand() != InteractionHand.MAIN_HAND) return;
        OWTempleRun run = of(player);
        if (run == null || !run.outdoors().talk(player, event.getTarget())) return;
        event.setCanceled(true);
        event.setCancellationResult(InteractionResult.SUCCESS);
    }

    @SubscribeEvent
    public static void onTeleport(EntityTeleportEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) return;
        if (!(event instanceof EntityTeleportEvent.EnderPearl) && !(event instanceof EntityTeleportEvent.ChorusFruit)) return;
        OWTempleRun run = of(player);
        if (run != null && (run.isInside(player.position()) || run.isInside(event.getTarget()))) event.setCanceled(true);
    }

    @SubscribeEvent
    public static void onSpawn(MobSpawnEvent.PositionCheck event) {
        if (OWTempleRun.isSummoned(event.getSpawnType()) || !(event.getLevel() instanceof ServerLevel level)) return;
        OWTempleRun run = RUNS.get(level.dimension());
        if (run != null && run.isProtected(event.getEntity().blockPosition())) event.setResult(MobSpawnEvent.PositionCheck.Result.FAIL);
    }

    @SubscribeEvent
    public static void onJoin(EntityJoinLevelEvent event) {
        OWTempleRun run = event.getLevel() instanceof ServerLevel level ? RUNS.get(level.dimension()) : null;
        if (run != null && event.getEntity() instanceof Mob mob && run.isIntruder(mob)) event.setCanceled(true);
    }
}
