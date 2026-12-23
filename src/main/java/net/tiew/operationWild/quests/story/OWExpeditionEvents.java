package net.tiew.operationWild.quests.story;

import net.minecraft.core.BlockPos;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.portal.DimensionTransition;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.EntityTravelToDimensionEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.entity.player.PlayerRespawnPositionEvent;
import net.neoforged.neoforge.event.entity.player.PlayerSetSpawnEvent;
import net.neoforged.neoforge.event.level.BlockEvent;
import net.neoforged.neoforge.event.level.ExplosionEvent;
import net.neoforged.neoforge.event.server.ServerStoppedEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;
import net.tiew.operationWild.OperationWild;
import net.tiew.operationWild.worldgen.dimension.OWDimensions;
import org.jetbrains.annotations.Nullable;

@EventBusSubscriber(modid = OperationWild.MOD_ID, bus = EventBusSubscriber.Bus.GAME)
public final class OWExpeditionEvents {

    private OWExpeditionEvents() {
    }

    @SubscribeEvent
    public static void onServerTick(ServerTickEvent.Post event) {
        OWExpeditionManager.tick(event.getServer());
    }

    @SubscribeEvent
    public static void onServerStopped(ServerStoppedEvent event) {
        OWExpeditionManager.clear();
    }

    @SubscribeEvent
    public static void onLogin(PlayerEvent.PlayerLoggedInEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) return;
        OWExpeditionManager.rescue(player);
        OWExpeditionManager.sync(player);
    }

    @SubscribeEvent
    public static void onLogout(PlayerEvent.PlayerLoggedOutEvent event) {
        OWExpeditionManager.forget(event.getEntity().getUUID());
    }

    @SubscribeEvent
    public static void onRespawnPosition(PlayerRespawnPositionEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer player) || !OWExpeditionManager.isExpedition(player.level())) return;
        OWExpedition expedition = OWExpeditionData.get(player.server).active(player.getUUID());
        if (expedition == null || !expedition.inside() || expedition.checkpoint().isEmpty()) return;
        ServerLevel level = player.serverLevel();
        Vec3 position = OWExpeditionManager.respawnPosition(level, expedition.checkpoint().get());
        event.setDimensionTransition(new DimensionTransition(level, position, Vec3.ZERO, player.getYRot(), 0.0F, DimensionTransition.DO_NOTHING));
    }

    @SubscribeEvent
    public static void onSetSpawn(PlayerSetSpawnEvent event) {
        if (event.getNewSpawn() != null && OWDimensions.EXPEDITION.equals(event.getSpawnLevel())) event.setCanceled(true);
    }

    @SubscribeEvent
    public static void onTravel(EntityTravelToDimensionEvent event) {
        Entity entity = event.getEntity();
        if (OWExpeditionManager.isTransferring(entity)) return;
        if (!OWExpeditionManager.isExpedition(entity.level()) && !OWDimensions.EXPEDITION.equals(event.getDimension())) return;
        if (entity instanceof ServerPlayer player && OWExpeditionManager.bypasses(player)) return;
        event.setCanceled(true);
    }

    @SubscribeEvent
    public static void onPortalSpawn(BlockEvent.PortalSpawnEvent event) {
        if (event.getLevel() instanceof ServerLevel level && OWExpeditionManager.isExpedition(level)) event.setCanceled(true);
    }

    @SubscribeEvent(priority = EventPriority.HIGH)
    public static void onBreak(BlockEvent.BreakEvent event) {
        if (isProtected(event.getLevel(), event.getPos()) && !event.getPlayer().isCreative()) event.setCanceled(true);
    }

    @SubscribeEvent(priority = EventPriority.HIGH)
    public static void onPlace(BlockEvent.EntityPlaceEvent event) {
        if (event.getEntity() instanceof ServerPlayer player && player.isCreative()) return;
        if (isProtected(event.getLevel(), event.getPos())) event.setCanceled(true);
    }

    @SubscribeEvent
    public static void onExplosion(ExplosionEvent.Detonate event) {
        if (!OWExpeditionManager.isExpedition(event.getLevel())) return;
        event.getAffectedBlocks().removeIf(pos -> isProtected(event.getLevel(), pos));
    }

    private static boolean isProtected(@Nullable LevelAccessor accessor, BlockPos pos) {
        if (!(accessor instanceof ServerLevel level) || !OWExpeditionManager.isExpedition(level)) return false;
        MinecraftServer server = level.getServer();
        for (BlockPos site : OWExpeditionData.get(server).sites()) {
            if (Math.abs(site.getX() - pos.getX()) <= OWExpeditionSite.PROTECTED_RADIUS
                    && Math.abs(site.getZ() - pos.getZ()) <= OWExpeditionSite.PROTECTED_RADIUS
                    && Math.abs(site.getY() - pos.getY()) <= OWExpeditionSite.PROTECTED_HEIGHT) return true;
        }
        return false;
    }
}
