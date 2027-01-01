package net.tiew.operationWild.quests.story;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.UUIDUtil;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.tiew.operationWild.core.OWArena;
import net.tiew.operationWild.entity.OWEntity;
import net.tiew.operationWild.team.OWArenaFighter;
import net.tiew.operationWild.team.OWTeam;
import net.tiew.operationWild.team.OWTribeManager;
import net.tiew.operationWild.team.OWTribePermission;
import net.tiew.operationWild.team.OWTribesSavedData;
import net.tiew.operationWild.worldgen.dimension.OWDimensions;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

public final class OWExpeditionCrew {

    public static final int MAX = 5;

    private static final int LAND_RADIUS = 12;
    private static final int WATER_RADIUS = 40;
    private static final int WATER_STEP = 4;
    private static final int WATER_MARGIN = 2;
    private static final int WATER_CLEARANCE = 2;
    private static final int WATER_OPEN_CELLS = 18;
    private static final int STRAY_ATTEMPTS = 40;

    private static final Map<UUID, Integer> ATTEMPTS = new HashMap<>();

    public record Member(UUID id, OWExpedition.ReturnPoint home, boolean sitting, boolean following, BlockPos last, Optional<CompoundTag> bag,
                         Optional<CompoundTag> snapshot, boolean fallen) {
        public static final Codec<Member> CODEC = RecordCodecBuilder.create(instance -> instance.group(
                UUIDUtil.STRING_CODEC.fieldOf("id").forGetter(Member::id),
                OWExpedition.ReturnPoint.CODEC.fieldOf("home").forGetter(Member::home),
                Codec.BOOL.fieldOf("sitting").forGetter(Member::sitting),
                Codec.BOOL.fieldOf("following").forGetter(Member::following),
                BlockPos.CODEC.fieldOf("last").forGetter(Member::last),
                CompoundTag.CODEC.optionalFieldOf("bag").forGetter(Member::bag),
                CompoundTag.CODEC.optionalFieldOf("snapshot").forGetter(Member::snapshot),
                Codec.BOOL.optionalFieldOf("fallen", false).forGetter(Member::fallen)
        ).apply(instance, Member::new));

        private Member at(BlockPos pos) {
            return new Member(id, home, sitting, following, pos, bag, snapshot, fallen);
        }

        private Member dead() {
            return new Member(id, home, sitting, following, last, bag, snapshot, true);
        }

        Member mourned() {
            return new Member(id, home, sitting, following, last, Optional.empty(), Optional.empty(), true);
        }
    }

    private OWExpeditionCrew() {
    }

    public static @Nullable OWTeam tribeOf(ServerPlayer player) {
        return OWTribesSavedData.get(player.server).findTeamByMember(player.getUUID());
    }

    public static List<OWArenaFighter> candidates(ServerPlayer player, OWStoryQuest quest) {
        List<OWArenaFighter> result = new ArrayList<>();
        OWTeam team = tribeOf(player);
        if (team == null) return result;
        for (ServerLevel level : player.server.getAllLevels()) {
            for (Entity entity : level.getAllEntities()) {
                if (!(entity instanceof OWEntity creature) || !canJoin(player, team, quest, creature)) continue;
                int index = team.getPlayerUUIDs().indexOf(creature.getOwnerUUID());
                String owner = index >= 0 && index < team.getPlayerNames().size() ? team.getPlayerNames().get(index) : "";
                OWArenaFighter snapshot = OWArenaFighter.of(creature, owner);
                if (snapshot != null) result.add(snapshot);
            }
        }
        return result;
    }

    private static boolean hasFallen(ServerPlayer player, UUID id) {
        OWExpedition active = OWExpeditionData.get(player.server).active(player.getUUID());
        return active != null && active.crew().stream().anyMatch(member -> member.fallen() && member.id().equals(id));
    }

    private static boolean canJoin(ServerPlayer player, OWTeam team, OWStoryQuest quest, OWEntity creature) {
        if (!creature.canRepresentTribe() || hasFallen(player, creature.getUUID())) return false;
        UUID owner = creature.getOwnerUUID();
        if (owner == null || !creature.isTame() || !creature.isAlive() || creature.isKnockedOut() || !team.isMember(owner)) return false;
        if (OWExpeditionManager.isExpedition(creature.level()) || creature.level().dimension().equals(OWDimensions.ARENA)) return false;
        if (!creature.hasTribePermission(player, OWTribePermission.CONTROL)) return false;
        for (Entity passenger : creature.getIndirectPassengers()) {
            if (passenger instanceof Player && passenger != player) return false;
        }
        if (creature.getVehicle() instanceof Player carrier && carrier != player) return false;
        return quest.submerged() || !isAquatic(creature);
    }

    private static boolean isAquatic(OWEntity creature) {
        return !OWArena.fitsTerrain(creature.arenaTerrainMask(), OWArena.Terrain.TERRESTRIAL);
    }

    public static List<UUID> validate(ServerPlayer player, OWStoryQuest quest, List<UUID> wanted) {
        OWTeam team = tribeOf(player);
        List<UUID> result = new ArrayList<>();
        if (team == null) return result;
        for (UUID id : new HashSet<>(wanted)) {
            if (result.size() >= MAX) break;
            if (find(player.server, id) instanceof OWEntity creature && canJoin(player, team, quest, creature)) result.add(id);
        }
        return result;
    }

    public static void keepLoaded(MinecraftServer server, List<UUID> crew) {
        for (UUID id : crew) {
            if (find(server, id) instanceof OWEntity creature && creature.level() instanceof ServerLevel level) {
                OWExpeditionManager.keepLoaded(level, creature.blockPosition());
            }
        }
    }

    public static List<Member> bring(ServerPlayer player, ServerLevel expedition, OWStoryQuest quest, BlockPos arrival, BlockPos site, List<UUID> crew) {
        OWTeam team = tribeOf(player);
        List<Member> members = new ArrayList<>();
        if (team == null) return members;
        List<AABB> taken = new ArrayList<>();
        OWExpeditionData data = OWExpeditionData.get(player.server);
        String world = OWDimensions.expeditionId(expedition.dimension());
        for (UUID id : crew) {
            if (!(find(player.server, id) instanceof OWEntity creature) || !canJoin(player, team, quest, creature)) continue;
            removeDouble(expedition, id);
            Vec3 spot = isAquatic(creature) ? waterSpot(expedition, creature, arrival, taken) : landSpot(expedition, creature, arrival, taken);
            if (spot == null) spot = waterSpot(expedition, creature, site, taken);
            if (spot == null) {
                player.sendSystemMessage(Component.translatable("owquests.message.crew_stays", creature.getDisplayName()).withStyle(ChatFormatting.GRAY));
                continue;
            }
            OWExpedition.ReturnPoint home = new OWExpedition.ReturnPoint(creature.level().dimension(), creature.position(), creature.getYRot(), creature.getXRot());
            CompoundTag snapshot = new CompoundTag();
            creature.saveAsPassenger(snapshot);
            boolean sitting = creature.isSitting();
            boolean following = creature.isFollowingOwner();
            creature.setSitting(false);
            creature.setNap(false);
            creature.setSleeping(false);
            creature.setTarget(null);
            AABB box = creature.getDimensions(creature.getPose()).makeBoundingBox(spot);
            CompoundTag bag = OWExpeditionBags.carriedBy(creature);
            Entity moved = OWExpeditionManager.transfer(creature, expedition, spot, player.getYRot(), 0.0F);
            if (!(moved instanceof OWEntity arrived)) {
                if (creature.isAlive()) creature.setSitting(sitting);
                continue;
            }
            taken.add(box);
            CompoundTag questBag = data.crewBag(world, id);
            if (questBag != null) OWExpeditionBags.load(arrived, questBag);
            settleIn(arrived, false, true);
            members.add(new Member(id, home, sitting, following, arrived.blockPosition(), Optional.of(bag), snapshot.isEmpty() ? Optional.empty() : Optional.of(snapshot), false));
        }
        return members;
    }

    public static void removeDouble(ServerLevel expedition, UUID original) {
        if (!OWDimensions.isExpedition(expedition.dimension())) return;
        Entity twin = expedition.getEntity(OWExpeditionDoubles.of(OWDimensions.expeditionId(expedition.dimension()), original));
        if (twin == null) return;
        twin.ejectPassengers();
        twin.discard();
    }

    public static boolean isReplaced(ServerLevel expedition, UUID twin) {
        String world = OWDimensions.expeditionId(expedition.dimension());
        for (OWExpedition active : OWExpeditionData.get(expedition.getServer()).in(expedition)) {
            for (Member member : active.crew()) {
                if (OWExpeditionDoubles.of(world, member.id()).equals(twin)) return true;
            }
        }
        return false;
    }

    private static void settleIn(OWEntity creature, boolean sitting, boolean following) {
        creature.setTarget(null);
        creature.setSitting(sitting);
        creature.setFollowingOwner(following);
        creature.resetFallDistance();
        OWTribeManager.refreshEntityTeam(creature.getServer(), creature);
    }

    public static List<Member> follow(ServerLevel expedition, List<Member> members) {
        List<Member> updated = null;
        for (int i = 0; i < members.size(); i++) {
            Member member = members.get(i);
            removeDouble(expedition, member.id());
            Entity entity = expedition.getEntity(member.id());
            if (entity == null || entity.blockPosition().closerThan(member.last(), 8.0)) continue;
            if (updated == null) updated = new ArrayList<>(members);
            updated.set(i, member.at(entity.blockPosition()));
        }
        return updated != null ? List.copyOf(updated) : members;
    }

    public static void sendHome(MinecraftServer server, OWExpedition from) {
        if (from.world().isEmpty()) return;
        String world = from.world().get();
        for (Member member : from.crew()) {
            if (!returnHome(server, world, member)) OWExpeditionData.get(server).addStray(world, member);
        }
    }

    public static void mourn(ServerLevel expedition, UUID id) {
        OWExpeditionData data = OWExpeditionData.get(expedition.getServer());
        for (ServerPlayer player : expedition.getServer().getPlayerList().getPlayers()) {
            OWExpedition active = data.active(player.getUUID());
            if (active == null || !active.isIn(expedition)) continue;
            List<Member> crew = new ArrayList<>(active.crew());
            for (int i = 0; i < crew.size(); i++) {
                if (!crew.get(i).id().equals(id)) continue;
                crew.set(i, crew.get(i).dead());
                data.setActive(player.getUUID(), active.withCrew(crew));
                player.sendSystemMessage(Component.translatable("owquests.message.crew_fallen").withStyle(ChatFormatting.GRAY));
                return;
            }
        }
    }

    private static boolean revive(MinecraftServer server, Member member) {
        if (member.snapshot().isEmpty()) return true;
        ServerLevel destination = server.getLevel(member.home().dimension());
        Vec3 position = member.home().position();
        if (destination == null || OWExpeditionManager.isExpedition(destination)) {
            destination = server.overworld();
            position = Vec3.atBottomCenterOf(destination.getSharedSpawnPos());
        }
        OWExpeditionManager.keepLoaded(destination, BlockPos.containing(position));
        destination.getChunk(BlockPos.containing(position));
        if (destination.getEntity(member.id()) != null) return true;
        Entity revived = EntityType.loadEntityRecursive(member.snapshot().get(), destination, entity -> entity);
        if (!(revived instanceof OWEntity creature)) return true;
        Vec3 spot = isAquatic(creature) ? position : OWExpeditionManager.settle(destination, position);
        creature.moveTo(spot.x, spot.y, spot.z, member.home().yRot(), member.home().xRot());
        destination.addWithUUID(creature);
        settleIn(creature, member.sitting(), member.following());
        return true;
    }

    private static boolean returnHome(MinecraftServer server, String world, Member member) {
        if (member.fallen()) return revive(server, member);
        ServerLevel expedition = OWExpeditionWorlds.get(server, world);
        if (expedition == null || !(expedition.getEntity(member.id()) instanceof OWEntity creature) || !creature.isAlive()) return false;
        ServerLevel destination = server.getLevel(member.home().dimension());
        Vec3 position = member.home().position();
        if (destination == null || OWExpeditionManager.isExpedition(destination)) {
            destination = server.overworld();
            position = Vec3.atBottomCenterOf(destination.getSharedSpawnPos());
        }
        OWExpeditionManager.keepLoaded(destination, BlockPos.containing(position));
        Vec3 spot = isAquatic(creature) ? position : OWExpeditionManager.settle(destination, position);
        CompoundTag questBag = OWExpeditionBags.carriedBy(creature);
        Entity back = OWExpeditionManager.transfer(creature, destination, spot, member.home().yRot(), member.home().xRot());
        if (!(back instanceof OWEntity arrived)) return false;
        member.bag().ifPresent(bag -> OWExpeditionBags.load(arrived, bag));
        OWExpeditionData.get(server).keepCrewBag(world, member.id(), questBag);
        settleIn(arrived, member.sitting(), member.following());
        return true;
    }

    public static void tickStrays(MinecraftServer server) {
        OWExpeditionData data = OWExpeditionData.get(server);
        if (data.strays().isEmpty()) return;
        Iterator<OWExpeditionData.Stray> iterator = data.strays().iterator();
        while (iterator.hasNext()) {
            OWExpeditionData.Stray stray = iterator.next();
            Member member = stray.member();
            ServerLevel expedition = OWExpeditionWorlds.get(server, stray.world());
            if (expedition == null) {
                if (OWExpeditionWorlds.exists(server, stray.world())) {
                    OWExpeditionWorlds.open(server, stray.world());
                    continue;
                }
                iterator.remove();
                data.setDirty();
                continue;
            }
            OWExpeditionManager.keepLoaded(expedition, member.last());
            if (!returnHome(server, stray.world(), member)) {
                if (!expedition.areEntitiesLoaded(ChunkPos.asLong(member.last()))) continue;
                if (ATTEMPTS.merge(member.id(), 1, Integer::sum) < STRAY_ATTEMPTS) continue;
            }
            ATTEMPTS.remove(member.id());
            iterator.remove();
            data.setDirty();
        }
    }

    public static void clear() {
        ATTEMPTS.clear();
    }

    private static @Nullable Entity find(MinecraftServer server, UUID id) {
        for (ServerLevel level : server.getAllLevels()) {
            Entity entity = level.getEntity(id);
            if (entity != null) return entity;
        }
        return null;
    }

    private static @Nullable Vec3 landSpot(ServerLevel level, OWEntity creature, BlockPos arrival, List<AABB> taken) {
        for (int radius = 2; radius <= LAND_RADIUS; radius++) {
            for (int dx = -radius; dx <= radius; dx++) {
                for (int dz = -radius; dz <= radius; dz++) {
                    if (Math.max(Math.abs(dx), Math.abs(dz)) != radius) continue;
                    BlockPos ground = OWExpeditionSite.findGround(level, arrival.offset(dx, 0, dz), 0);
                    if (ground == null || Math.abs(ground.getY() - arrival.getY()) > 8) continue;
                    Vec3 spot = Vec3.atBottomCenterOf(ground);
                    if (hasRoom(level, creature, spot, taken)) return spot;
                }
            }
        }
        return Vec3.atBottomCenterOf(arrival);
    }

    private static @Nullable Vec3 waterSpot(ServerLevel level, OWEntity creature, BlockPos center, List<AABB> taken) {
        int cells = WATER_RADIUS / WATER_STEP;
        int border = cells + WATER_MARGIN;
        int size = border * 2 + 1;
        int needed = (int) Math.ceil(creature.getBbHeight()) + WATER_CLEARANCE;
        boolean[][] deep = new boolean[size][size];
        for (int i = 0; i < size; i++) {
            for (int j = 0; j < size; j++) {
                int x = center.getX() + (i - border) * WATER_STEP;
                int z = center.getZ() + (j - border) * WATER_STEP;
                int surface = level.getHeight(Heightmap.Types.WORLD_SURFACE, x, z);
                deep[i][j] = surface - level.getHeight(Heightmap.Types.OCEAN_FLOOR, x, z) >= needed
                        && level.getFluidState(new BlockPos(x, surface - 2, z)).is(FluidTags.WATER);
            }
        }
        Vec3 best = null;
        int bestOpen = WATER_OPEN_CELLS - 1;
        int bestDistance = Integer.MAX_VALUE;
        for (int i = WATER_MARGIN; i < size - WATER_MARGIN; i++) {
            for (int j = WATER_MARGIN; j < size - WATER_MARGIN; j++) {
                if (!deep[i][j]) continue;
                int open = 0;
                for (int di = -WATER_MARGIN; di <= WATER_MARGIN; di++) {
                    for (int dj = -WATER_MARGIN; dj <= WATER_MARGIN; dj++) {
                        if (deep[i + di][j + dj]) open++;
                    }
                }
                int distance = (i - border) * (i - border) + (j - border) * (j - border);
                if (open < bestOpen || open < WATER_OPEN_CELLS || open == bestOpen && distance >= bestDistance) continue;
                int x = center.getX() + (i - border) * WATER_STEP;
                int z = center.getZ() + (j - border) * WATER_STEP;
                int surface = level.getHeight(Heightmap.Types.WORLD_SURFACE, x, z);
                Vec3 spot = new Vec3(x + 0.5, surface - Math.ceil(creature.getBbHeight()) - 1, z + 0.5);
                if (!hasRoom(level, creature, spot, taken)) continue;
                best = spot;
                bestOpen = open;
                bestDistance = distance;
            }
        }
        return best;
    }

    private static boolean hasRoom(ServerLevel level, OWEntity creature, Vec3 spot, List<AABB> taken) {
        AABB box = creature.getDimensions(creature.getPose()).makeBoundingBox(spot);
        for (AABB other : taken) {
            if (other.intersects(box)) return false;
        }
        return level.noCollision(box.deflate(1.0E-3));
    }
}
