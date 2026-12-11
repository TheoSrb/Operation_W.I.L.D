package net.tiew.operationWild.entity.passives;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.OwnableEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.entity.PartEntity;
import net.tiew.operationWild.team.OWTeam;
import net.tiew.operationWild.team.OWTribesSavedData;

import javax.annotation.Nullable;
import java.util.UUID;

public final class OWAllies {

    private OWAllies() {}

    @Nullable
    public static UUID sideOf(@Nullable Entity entity) {
        if (entity == null) return null;
        if (entity instanceof PartEntity<?> part) entity = part.getParent();
        if (entity instanceof Player player) return player.getUUID();
        if (entity instanceof OwnableEntity ownable) return ownable.getOwnerUUID();
        return null;
    }

    public static boolean sameSide(Level level, @Nullable UUID a, @Nullable UUID b) {
        if (a == null || b == null) return false;
        if (a.equals(b)) return true;
        OWTeam team = tribeOf(level, a);
        return team != null && team.isMember(b);
    }

    public static boolean areAllies(@Nullable Entity a, @Nullable Entity b) {
        if (a == null || b == null) return false;
        if (a == b) return true;
        return sameSide(a.level(), sideOf(a), sideOf(b));
    }

    public static boolean isOnSideOf(@Nullable Entity entity, @Nullable UUID side) {
        return entity != null && sameSide(entity.level(), side, sideOf(entity));
    }

    @Nullable
    private static OWTeam tribeOf(Level level, UUID member) {
        if (level.isClientSide()) {
            OWTeam team = net.tiew.operationWild.client.OWClientTribeData.get();
            return team != null && team.isMember(member) ? team : null;
        }
        if (level.getServer() == null) return null;
        return OWTribesSavedData.get(level.getServer()).findTeamByMember(member);
    }
}
