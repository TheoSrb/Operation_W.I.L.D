package net.tiew.operationWild.entity.resurrection;

import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.tiew.operationWild.component.OWDataComponentTypes;
import net.tiew.operationWild.component.SoulData;
import net.tiew.operationWild.item.OWItems;

import java.util.Map;
import java.util.UUID;

public final class OWRitualRules {

    private OWRitualRules() {}

    public static final int AMULET_WEAR = 8;
    public static final int MIN_WAVES = 3;
    public static final int MAX_WAVES = 8;
    public static final int GUARDIAN_MIN_WAVES = 4;
    public static final double ARENA_RADIUS = 20.0;
    public static final double ARENA_HEIGHT = 16.0;
    public static final double MIN_RITUAL_SPACING = 48.0;
    public static final double ANCHOR_FORWARD = 3.0;
    public static final int CLEAR_RADIUS = 3;
    public static final int CLEAR_HEIGHT = 3;
    public static final double MAX_BLOCKED_RATIO = 0.25;

    private static final int DEFAULT_TIER = 2;
    private static final Map<String, Integer> POWER_TIERS = Map.ofEntries(
            Map.entry("red_panda", 1),
            Map.entry("chameleon", 1),
            Map.entry("tarantula", 1),
            Map.entry("peacock", 1),
            Map.entry("jellyfish", 1),
            Map.entry("anglerfish", 1),
            Map.entry("bathynome", 1),
            Map.entry("sloth", 1),
            Map.entry("mole", 1),
            Map.entry("fennec", 1),
            Map.entry("porcupine", 1),
            Map.entry("owl", 1),
            Map.entry("vulture", 1),
            Map.entry("toucan", 1),
            Map.entry("giraffe", 2),
            Map.entry("boa", 2),
            Map.entry("cassowary", 2),
            Map.entry("praying_mantis", 2),
            Map.entry("centipede", 2),
            Map.entry("spider_crab", 2),
            Map.entry("emperor_scorpion", 2),
            Map.entry("kangaroo", 2),
            Map.entry("manta", 2),
            Map.entry("oarfish", 2),
            Map.entry("orangutan", 2),
            Map.entry("tiger", 3),
            Map.entry("lion", 3),
            Map.entry("komodo_dragon", 3),
            Map.entry("goblin_shark", 3),
            Map.entry("crocodile", 3),
            Map.entry("kodiak", 3),
            Map.entry("condor", 3),
            Map.entry("gorilla", 3),
            Map.entry("orca", 4),
            Map.entry("hippopotamus", 4),
            Map.entry("rhinoceros", 4),
            Map.entry("moose", 3),
            Map.entry("buffalo", 3),
            Map.entry("walrus", 4),
            Map.entry("hammerhead_shark", 4),
            Map.entry("whale", 5),
            Map.entry("elephant", 5),
            Map.entry("colossal_squid", 5)
    );

    public enum Check { OWNER, AMULET, XP, SPACE }

    public static int powerTier(ResourceLocation type) {
        if (type == null) return DEFAULT_TIER;
        return POWER_TIERS.getOrDefault(type.getPath(), DEFAULT_TIER);
    }

    public static int waveCount(SoulData data) {
        return Mth.clamp(MIN_WAVES + data.level() / 10, MIN_WAVES, MAX_WAVES);
    }

    public static boolean hasGuardian(SoulData data) {
        return waveCount(data) >= GUARDIAN_MIN_WAVES;
    }

    public static int xpCost(SoulData data) {
        return 5 + data.level() / 3;
    }

    public static float maxStability(SoulData data) {
        return 60f + 30f * powerTier(data.entityType());
    }

    public static boolean isFree(Player player) {
        return player.getAbilities().instabuild;
    }

    public static boolean isOwner(Player player, SoulData data) {
        return data.ownerUuid().equals(player.getUUID());
    }

    public static ItemStack wornAmulet(Player player) {
        ItemStack chest = player.getItemBySlot(EquipmentSlot.CHEST);
        return !chest.isEmpty() && chest.is(OWItems.RESURRECTION_AMULET.get()) ? chest : ItemStack.EMPTY;
    }

    public static boolean hasXp(Player player, SoulData data) {
        return isFree(player) || player.experienceLevel >= xpCost(data);
    }

    public static boolean hasSoul(Player player, UUID soulId) {
        return findSoulSlot(player, soulId) >= 0;
    }

    public static int findSoulSlot(Player player, UUID soulId) {
        for (int i = 0; i < player.getInventory().getContainerSize(); i++) {
            ItemStack stack = player.getInventory().getItem(i);
            if (!stack.is(OWItems.ANIMAL_SOUL.get())) continue;
            SoulData data = stack.get(OWDataComponentTypes.SOUL_DATA.get());
            if (data != null && !data.isEmpty() && data.originalUuid().equals(soulId)) return i;
        }
        return -1;
    }

    public static Vec3 anchorFor(Level level, Player player) {
        Vec3 look = player.getLookAngle();
        Vec3 horizontal = new Vec3(look.x, 0, look.z);
        if (horizontal.lengthSqr() > 1.0E-6) horizontal = horizontal.normalize();
        Vec3 anchor = player.position().add(horizontal.scale(ANCHOR_FORWARD));
        int x = Mth.floor(anchor.x);
        int z = Mth.floor(anchor.z);
        int startY = Mth.floor(anchor.y) + 2;
        for (int y = startY; y > startY - 12; y--) {
            BlockPos p = new BlockPos(x, y, z);
            if (!level.getBlockState(p).getCollisionShape(level, p).isEmpty()) {
                return new Vec3(anchor.x, y + 1, anchor.z);
            }
        }
        return anchor;
    }

    public static boolean hasSpace(Level level, Vec3 anchor) {
        BlockPos center = BlockPos.containing(anchor);
        int total = 0;
        int blocked = 0;
        for (int dx = -CLEAR_RADIUS; dx <= CLEAR_RADIUS; dx++) {
            for (int dz = -CLEAR_RADIUS; dz <= CLEAR_RADIUS; dz++) {
                for (int dy = 0; dy < CLEAR_HEIGHT; dy++) {
                    BlockPos pos = center.offset(dx, dy, dz);
                    total++;
                    if (!level.getBlockState(pos).getCollisionShape(level, pos).isEmpty()) {
                        blocked++;
                    }
                }
            }
        }
        return total > 0 && ((double) blocked / total) <= MAX_BLOCKED_RATIO;
    }

    public static Check firstFailure(Player player, SoulData data) {
        if (!isOwner(player, data)) return Check.OWNER;
        if (wornAmulet(player).isEmpty()) return Check.AMULET;
        if (!hasXp(player, data)) return Check.XP;
        if (!hasSpace(player.level(), anchorFor(player.level(), player))) return Check.SPACE;
        return null;
    }

    public static String denyKey(Check check) {
        return switch (check) {
            case OWNER -> "ritual.ow.deny.not_owner";
            case AMULET -> "ritual.ow.deny.no_amulet";
            case XP -> "ritual.ow.deny.no_xp";
            case SPACE -> "ritual.ow.deny.no_space";
        };
    }

    public static boolean insideArena(Vec3 anchor, Vec3 pos) {
        double dx = pos.x - anchor.x;
        double dz = pos.z - anchor.z;
        return dx * dx + dz * dz <= ARENA_RADIUS * ARENA_RADIUS && Math.abs(pos.y - anchor.y) <= ARENA_HEIGHT;
    }
}
