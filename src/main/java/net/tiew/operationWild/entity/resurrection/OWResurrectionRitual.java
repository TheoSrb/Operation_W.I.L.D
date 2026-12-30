package net.tiew.operationWild.entity.resurrection;

import net.tiew.operationWild.quests.story.OWExpeditionData;
import net.tiew.operationWild.quests.story.OWExpeditionDoubles;
import net.tiew.operationWild.worldgen.dimension.OWDimensions;
import net.tiew.operationWild.advancements.OWAdvancementAwards;
import net.tiew.operationWild.advancements.OWAdvancements;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundSetSubtitleTextPacket;
import net.minecraft.network.protocol.game.ClientboundSetTitleTextPacket;
import net.minecraft.network.protocol.game.ClientboundSetTitlesAnimationPacket;
import net.minecraft.server.level.ServerBossEvent;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.BossEvent;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.ai.memory.MemoryStatus;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.AbstractSkeleton;
import net.minecraft.world.entity.monster.Zombie;
import net.minecraft.world.entity.monster.hoglin.Hoglin;
import net.minecraft.world.entity.monster.piglin.AbstractPiglin;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.DyedItemColor;
import net.minecraft.world.item.component.Unbreakable;
import net.minecraft.world.phys.Vec3;
import net.tiew.operationWild.component.SoulData;
import net.tiew.operationWild.entity.OWEntity;
import net.tiew.operationWild.entity.OWEntityRegistry;
import net.tiew.operationWild.entity.misc.SoulGhostEntity;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.HashSet;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

public class OWResurrectionRitual {

    public static final String TAG_RITUAL = "OWRitualId";
    public static final String TAG_HUNTER = "OWRitualHunter";
    public static final String TAG_MINION = "OWRitualMinion";

    public static final int ANCHOR_TICKS = 260;
    public static final int RESPITE_TICKS = 160;
    public static final int RISING_TICKS = 100;
    public static final int OUTRO_TICKS = 480;
    public static final int TELEGRAPH_TICKS = 30;
    public static final int GUARDIAN_TELEGRAPH_TICKS = 70;
    public static final int SPAWN_INTERVAL_TICKS = 12;
    public static final int MAX_ALIVE = 10;
    public static final int LEASH_GRACE_TICKS = 100;
    public static final int STUCK_STRIKES = 15;
    public static final int REVEAL_AT = 3;
    public static final double SPAWN_MIN = 8.0;
    public static final double SPAWN_MAX = 15.0;
    public static final double VIEW_RADIUS = 48.0;
    public static final float HUNTER_RATIO = 0.3f;
    public static final float RESPITE_HEAL = 0.2f;
    private static final int RING_POINTS = 72;
    private static final int HELMET_COLOR = 0x2D5B66;

    public enum Phase { ANCHORING, WAVE, RESPITE, RISING, OUTRO, DONE, FAILED }

    public enum FailReason {
        GHOST("ghost"), DIED("died"), LEFT("left"), AMULET("amulet"), SOUL("soul"),
        DISCONNECTED("disconnected"), ABANDONED("abandoned"), SERVER("server"), INVALID("invalid");

        private final String key;
        FailReason(String key) { this.key = key; }
        public Component message() { return Component.translatable("ritual.ow.fail." + key); }
    }

    private static final class Tracked {
        final boolean guardian;
        Vec3 lastPos;
        int strikes;

        Tracked(boolean guardian, Vec3 pos) {
            this.guardian = guardian;
            this.lastPos = pos;
        }
    }

    private static final class Telegraph {
        final Mob mob;
        final OWRitualWavePlanner.Entry entry;
        final boolean guardian;
        int timer;

        Telegraph(Mob mob, OWRitualWavePlanner.Entry entry, boolean guardian, int timer) {
            this.mob = mob;
            this.entry = entry;
            this.guardian = guardian;
            this.timer = timer;
        }
    }

    private final ServerLevel level;
    private final UUID ritualId = UUID.randomUUID();
    private final UUID playerUuid;
    private final SoulData soul;
    private final Vec3 anchor;
    private final int tier;
    private final int totalWaves;
    private final boolean guardianFinale;
    private final float maxStability;
    private final long startTick;
    private final List<Vec3> ring = new ArrayList<>();

    private int xpPaid;
    private SoulGhostEntity ghost;
    private Phase phase = Phase.ANCHORING;
    private int timer = ANCHOR_TICKS;
    private int wave = -1;
    private OWRitualWavePlanner.Plan plan;
    private int waveSize;
    private boolean guardianPending;
    private boolean revealed;
    private int spawnCooldown;
    private int failedPlacements;
    private float materialization;
    private float lastHealth;
    private int hurtSoundCooldown;
    private boolean alertedHalf;
    private boolean alertedCritical;
    private int leashTimer = -1;
    private FailReason leashReason;
    private UUID guardianUuid;

    private final Deque<OWRitualWavePlanner.Entry> queue = new ArrayDeque<>();
    private final List<Telegraph> telegraphs = new ArrayList<>();
    private final Map<UUID, Tracked> tracked = new LinkedHashMap<>();
    private final Set<UUID> minions = new HashSet<>();

    private final ServerBossEvent stabilityBar;
    private final ServerBossEvent waveBar;
    private ServerBossEvent guardianBar;

    public OWResurrectionRitual(ServerLevel level, ServerPlayer player, SoulData soul, Vec3 anchor) {
        this.level = level;
        this.playerUuid = player.getUUID();
        this.soul = soul;
        this.anchor = anchor;
        this.tier = OWRitualRules.powerTier(soul.entityType());
        this.totalWaves = OWRitualRules.waveCount(soul);
        this.guardianFinale = OWRitualRules.hasGuardian(soul);
        this.maxStability = OWRitualRules.maxStability(soul);
        this.startTick = level.getGameTime();
        this.stabilityBar = new ServerBossEvent(Component.translatable("ritual.ow.bar.stability", companionName()),
                BossEvent.BossBarColor.GREEN, BossEvent.BossBarOverlay.NOTCHED_10);
        this.waveBar = new ServerBossEvent(Component.translatable("ritual.ow.bar.anchoring"),
                BossEvent.BossBarColor.BLUE, BossEvent.BossBarOverlay.PROGRESS);
    }

    public UUID getRitualId() { return ritualId; }
    public UUID getPlayerUuid() { return playerUuid; }
    public UUID getSoulId() { return soul.originalUuid(); }
    public Vec3 getAnchor() { return anchor; }
    public Phase getPhase() { return phase; }
    public boolean isFinished() { return phase == Phase.DONE || phase == Phase.FAILED; }

    public boolean isProtecting() {
        return phase == Phase.ANCHORING || phase == Phase.WAVE || phase == Phase.RESPITE || phase == Phase.RISING;
    }

    public boolean isNear(double x, double y, double z, double radius) {
        double dx = x - anchor.x, dy = y - anchor.y, dz = z - anchor.z;
        return dx * dx + dy * dy + dz * dz <= radius * radius;
    }

    public int getMusicPhase() {
        return switch (phase) {
            case ANCHORING -> 0;
            case OUTRO, DONE -> 2;
            default -> 1;
        };
    }

    public int getDisplayedWave() { return Math.max(0, wave + 1); }
    public int getTotalWaves() { return totalWaves; }
    public int getRemaining() { return phase == Phase.WAVE ? remaining() : 0; }
    public SoulGhostEntity getGhost() { return ghost; }

    public boolean start(ServerPlayer player) {
        SoulGhostEntity g = OWEntityRegistry.SOUL_GHOST.get().create(level);
        if (g == null) return false;
        g.moveTo(anchor.x, anchor.y, anchor.z, player.getYRot() + 180f, 0f);
        g.setGhostType(soul.entityType());
        g.setGhostVariant(soul.variant());
        g.setGhostSkin(soul.skinIndex());
        g.setGhostScale(soul.scale());
        if (!soul.ownerUuid().equals(SoulData.NO_UUID)) g.setSoulOwner(soul.ownerUuid());
        g.setMaterialization(0f);
        g.getAttribute(Attributes.MAX_HEALTH).setBaseValue(maxStability);
        g.setHealth(maxStability);
        g.lockPosition(anchor.x, anchor.y, anchor.z);
        level.addFreshEntity(g);
        this.ghost = g;
        this.lastHealth = maxStability;

        if (!OWRitualRules.isFree(player)) {
            this.xpPaid = OWRitualRules.xpCost(soul);
            player.giveExperienceLevels(-xpPaid);
        }

        buildRing();
        refreshViewers(player);
        sendTitle(Component.translatable("ritual.ow.title").withStyle(ChatFormatting.AQUA),
                Component.translatable("ritual.ow.subtitle_start", companionName()).withStyle(ChatFormatting.GRAY),
                10, 70, 20);
        player.sendSystemMessage(Component.translatable("ritual.ow.chat_start", companionName(), totalWaves)
                .withStyle(ChatFormatting.AQUA));
        play(SoundEvents.BEACON_ACTIVATE, 1.2f, 0.7f);
        play(SoundEvents.SOUL_ESCAPE.value(), 1.5f, 0.6f);
        return true;
    }

    public void tick() {
        if (isFinished()) return;
        ServerPlayer player = level.getServer().getPlayerList().getPlayer(playerUuid);

        if (phase == Phase.OUTRO) {
            if (--timer <= 0) phase = Phase.DONE;
            return;
        }
        if (player == null) { fail(null, FailReason.DISCONNECTED); return; }
        if (!player.isAlive()) { fail(player, FailReason.DIED); return; }
        if (ghost == null || !ghost.isAlive()) { fail(player, FailReason.GHOST); return; }

        ghost.pingFromManager();
        if (!checkLink(player)) return;

        long time = level.getGameTime();
        if (time % 20 == 0) refreshViewers(player);
        if (time % 10 == 0) drawRing();
        trackStability(player);

        switch (phase) {
            case ANCHORING -> tickAnchoring();
            case WAVE -> tickWave(player);
            case RESPITE -> tickRespite();
            case RISING -> tickRising(player);
            default -> {}
        }
        if (isFinished() || phase == Phase.OUTRO) return;

        materialization = Mth.lerp(0.03f, materialization, materializationTarget());
        ghost.setMaterialization(materialization);
        if (time % 6 == 0) {
            level.sendParticles(ParticleTypes.SOUL, ghost.getX(), ghost.getY() + ghost.getBbHeight() * 0.5,
                    ghost.getZ(), 2, ghost.getBbWidth() * 0.5, ghost.getBbHeight() * 0.4, ghost.getBbWidth() * 0.5, 0.01);
        }
    }

    private float materializationTarget() {
        return switch (phase) {
            case ANCHORING -> 0.08f * (1f - (float) timer / ANCHOR_TICKS);
            case WAVE -> {
                float done = waveSize <= 0 ? 0f : 1f - (float) remaining() / waveSize;
                yield 0.08f + 0.82f * (wave + done) / totalWaves;
            }
            case RESPITE -> 0.08f + 0.82f * (wave + 1f) / totalWaves;
            case RISING -> 1f;
            default -> materialization;
        };
    }

    private void tickAnchoring() {
        timer--;
        waveBar.setProgress(Mth.clamp(1f - (float) timer / ANCHOR_TICKS, 0f, 1f));
        if (timer == 60 || timer == 40 || timer == 20) {
            int n = timer / 20;
            sendTitle(Component.literal(String.valueOf(n)).withStyle(ChatFormatting.AQUA, ChatFormatting.BOLD),
                    Component.empty(), 0, 18, 2);
            play(SoundEvents.NOTE_BLOCK_PLING.value(), 1.0f, 0.8f + (3 - n) * 0.2f);
        }
        if (timer <= 0) startWave(0);
    }

    private void startWave(int index) {
        wave = index;
        boolean finale = index == totalWaves - 1;
        plan = OWRitualWavePlanner.plan(level.random, tier, index, totalWaves, finale && guardianFinale);
        queue.clear();
        queue.addAll(plan.entries());
        guardianPending = plan.guardian() != null;
        waveSize = plan.size();
        revealed = false;
        spawnCooldown = 10;
        failedPlacements = 0;
        phase = Phase.WAVE;
        waveBar.setColor(BossEvent.BossBarColor.RED);
        waveBar.setProgress(1f);

        Component title = finale
                ? Component.translatable("ritual.ow.wave_final").withStyle(ChatFormatting.DARK_RED, ChatFormatting.BOLD)
                : Component.translatable("ritual.ow.wave_title", index + 1, totalWaves).withStyle(ChatFormatting.RED, ChatFormatting.BOLD);
        Component subtitle;
        if (plan.guardian() != null) {
            subtitle = Component.translatable("ritual.ow.wave_sub_guardian").withStyle(ChatFormatting.LIGHT_PURPLE);
        } else if (plan.eliteCount() > 0) {
            subtitle = Component.translatable("ritual.ow.wave_sub_elites", plan.size(), plan.eliteCount()).withStyle(ChatFormatting.GOLD);
        } else {
            subtitle = Component.translatable("ritual.ow.wave_sub_count", plan.size()).withStyle(ChatFormatting.GRAY);
        }
        sendTitle(title, subtitle, 5, 50, 15);
        play(SoundEvents.RAID_HORN.value(), 1.2f, 1.0f);
    }

    private void tickWave(ServerPlayer player) {
        tickTelegraphs(player);

        if (guardianPending) {
            if (beginTelegraph(null, true)) guardianPending = false;
            else if (++failedPlacements > 200) guardianPending = false;
        }
        if (spawnCooldown > 0) spawnCooldown--;
        if (spawnCooldown <= 0 && !queue.isEmpty() && tracked.size() + telegraphs.size() < MAX_ALIVE) {
            OWRitualWavePlanner.Entry entry = queue.poll();
            if (!beginTelegraph(entry, false)) {
                if (++failedPlacements < 80) queue.addLast(entry);
            }
            spawnCooldown = SPAWN_INTERVAL_TICKS;
        }

        pruneDead();
        if (level.getGameTime() % 20 == 0) maintain(player);
        updateGuardianBar();

        int remaining = remaining();
        if (!revealed && remaining > 0 && remaining <= REVEAL_AT && queue.isEmpty() && !guardianPending && telegraphs.isEmpty()) {
            revealed = true;
            for (UUID id : tracked.keySet()) {
                if (level.getEntity(id) instanceof LivingEntity le) glow(le);
            }
            actionBar(Component.translatable("ritual.ow.reveal").withStyle(ChatFormatting.YELLOW));
        }

        waveBar.setName(Component.translatable("ritual.ow.bar.wave", wave + 1, totalWaves, remaining));
        waveBar.setProgress(waveSize <= 0 ? 0f : Mth.clamp((float) remaining / waveSize, 0f, 1f));

        if (remaining == 0) {
            discardMinions();
            if (wave + 1 >= totalWaves) {
                phase = Phase.RISING;
                timer = RISING_TICKS;
                waveBar.setColor(BossEvent.BossBarColor.WHITE);
                waveBar.setName(Component.translatable("ritual.ow.bar.rising"));
                sendTitle(Component.translatable("ritual.ow.rising_title").withStyle(ChatFormatting.AQUA),
                        Component.translatable("ritual.ow.rising_sub", companionName()).withStyle(ChatFormatting.GRAY), 5, 60, 15);
                play(SoundEvents.BEACON_POWER_SELECT, 1.2f, 1.2f);
            } else {
                phase = Phase.RESPITE;
                timer = RESPITE_TICKS;
                waveBar.setColor(BossEvent.BossBarColor.GREEN);
                actionBar(Component.translatable("ritual.ow.respite").withStyle(ChatFormatting.GREEN));
                play(SoundEvents.PLAYER_LEVELUP, 0.7f, 1.4f);
                level.sendParticles(ParticleTypes.HAPPY_VILLAGER, ghost.getX(), ghost.getY() + ghost.getBbHeight() * 0.5,
                        ghost.getZ(), 20, ghost.getBbWidth() * 0.6, ghost.getBbHeight() * 0.5, ghost.getBbWidth() * 0.6, 0.0);
            }
        }
    }

    private void tickRespite() {
        timer--;
        ghost.setHealth(Math.min(ghost.getMaxHealth(), ghost.getHealth() + maxStability * RESPITE_HEAL / RESPITE_TICKS));
        lastHealth = ghost.getHealth();
        int seconds = Mth.ceil(timer / 20f);
        waveBar.setName(Component.translatable("ritual.ow.bar.respite", seconds));
        waveBar.setProgress(Mth.clamp((float) timer / RESPITE_TICKS, 0f, 1f));
        if (timer > 0 && timer <= 60 && timer % 20 == 0) play(SoundEvents.NOTE_BLOCK_HAT.value(), 0.8f, 1.0f);
        if (timer <= 0) startWave(wave + 1);
    }

    private void tickRising(ServerPlayer player) {
        timer--;
        waveBar.setProgress(Mth.clamp(1f - (float) timer / RISING_TICKS, 0f, 1f));
        float lift = (1f - (float) timer / RISING_TICKS) * 1.2f;
        ghost.lockPosition(anchor.x, anchor.y + lift, anchor.z);
        if (timer % 2 == 0) {
            double cy = ghost.getY() + ghost.getBbHeight() * 0.5;
            for (int i = 0; i < 6; i++) {
                double a = level.random.nextDouble() * Math.PI * 2;
                double r = 3.0 + level.random.nextDouble() * 2.0;
                double px = ghost.getX() + Math.cos(a) * r;
                double pz = ghost.getZ() + Math.sin(a) * r;
                level.sendParticles(ParticleTypes.SOUL_FIRE_FLAME, px, cy, pz, 0,
                        (ghost.getX() - px) * 0.08, 0.0, (ghost.getZ() - pz) * 0.08, 1.0);
            }
        }
        if (timer % 25 == 0) play(SoundEvents.RESPAWN_ANCHOR_CHARGE, 1.0f, 0.8f + (RISING_TICKS - timer) / 100f);
        if (timer <= 0) resurrect(player);
    }

    private boolean checkLink(ServerPlayer player) {
        if (player.level() != level) { fail(player, FailReason.LEFT); return false; }
        if (level.getGameTime() % 10 == 0 && !OWRitualRules.hasSoul(player, soul.originalUuid())) {
            fail(player, FailReason.SOUL);
            return false;
        }
        FailReason broken = null;
        if (!OWRitualRules.insideArena(anchor, player.position())) broken = FailReason.LEFT;
        else if (OWRitualRules.wornAmulet(player).isEmpty()) broken = FailReason.AMULET;

        if (broken == null) {
            if (leashTimer >= 0) actionBar(Component.translatable("ritual.ow.warn.restored").withStyle(ChatFormatting.GREEN));
            leashTimer = -1;
            leashReason = null;
            return true;
        }
        if (leashTimer < 0 || leashReason != broken) {
            leashTimer = LEASH_GRACE_TICKS;
            leashReason = broken;
        }
        if (leashTimer % 20 == 0) {
            int seconds = Mth.ceil(leashTimer / 20f);
            String key = broken == FailReason.LEFT ? "ritual.ow.warn.circle" : "ritual.ow.warn.amulet";
            player.displayClientMessage(Component.translatable(key, seconds).withStyle(ChatFormatting.RED, ChatFormatting.BOLD), true);
            player.playNotifySound(SoundEvents.NOTE_BLOCK_BASS.value(), SoundSource.PLAYERS, 1.0f, 0.6f);
        }
        if (--leashTimer <= 0) {
            fail(player, broken);
            return false;
        }
        return true;
    }

    private void trackStability(ServerPlayer player) {
        float health = ghost.getHealth();
        float fraction = Mth.clamp(health / maxStability, 0f, 1f);
        if (hurtSoundCooldown > 0) hurtSoundCooldown--;
        if (health < lastHealth - 0.01f && hurtSoundCooldown <= 0) {
            play(SoundEvents.AMETHYST_BLOCK_BREAK, 1.0f, 0.6f);
            level.sendParticles(ParticleTypes.SCULK_SOUL, ghost.getX(), ghost.getY() + ghost.getBbHeight() * 0.6,
                    ghost.getZ(), 4, ghost.getBbWidth() * 0.4, ghost.getBbHeight() * 0.3, ghost.getBbWidth() * 0.4, 0.02);
            hurtSoundCooldown = 8;
        }
        lastHealth = health;

        if (fraction < 0.5f && !alertedHalf) {
            alertedHalf = true;
            actionBar(Component.translatable("ritual.ow.alert.half").withStyle(ChatFormatting.GOLD, ChatFormatting.BOLD));
            player.playNotifySound(SoundEvents.BELL_BLOCK, SoundSource.PLAYERS, 1.0f, 0.8f);
        } else if (fraction < 0.25f && !alertedCritical) {
            alertedCritical = true;
            actionBar(Component.translatable("ritual.ow.alert.critical").withStyle(ChatFormatting.RED, ChatFormatting.BOLD));
            player.playNotifySound(SoundEvents.WARDEN_HEARTBEAT, SoundSource.PLAYERS, 1.5f, 1.0f);
        }
        if (fraction >= 0.6f) alertedHalf = false;
        if (fraction >= 0.35f) alertedCritical = false;

        stabilityBar.setProgress(fraction);
        stabilityBar.setColor(fraction > 0.5f ? BossEvent.BossBarColor.GREEN
                : fraction > 0.25f ? BossEvent.BossBarColor.YELLOW : BossEvent.BossBarColor.RED);
    }

    private int remaining() {
        return tracked.size() + telegraphs.size() + queue.size() + (guardianPending ? 1 : 0);
    }

    private void pruneDead() {
        Iterator<Map.Entry<UUID, Tracked>> it = tracked.entrySet().iterator();
        while (it.hasNext()) {
            Map.Entry<UUID, Tracked> e = it.next();
            Entity entity = level.getEntity(e.getKey());
            if (entity == null || !entity.isAlive()) {
                if (e.getValue().guardian) onGuardianDown();
                it.remove();
            }
        }
        minions.removeIf(id -> {
            Entity entity = level.getEntity(id);
            return entity == null || !entity.isAlive();
        });
    }

    private void onGuardianDown() {
        if (guardianBar != null) {
            guardianBar.removeAllPlayers();
            guardianBar = null;
        }
        guardianUuid = null;
        sendTitle(Component.empty(), Component.translatable("ritual.ow.guardian_down").withStyle(ChatFormatting.LIGHT_PURPLE), 5, 40, 10);
        play(SoundEvents.EVOKER_DEATH, 1.0f, 0.7f);
    }

    private void updateGuardianBar() {
        if (guardianBar == null || guardianUuid == null) return;
        if (level.getEntity(guardianUuid) instanceof LivingEntity le && le.getMaxHealth() > 0) {
            guardianBar.setProgress(Mth.clamp(le.getHealth() / le.getMaxHealth(), 0f, 1f));
        }
    }

    private void maintain(ServerPlayer player) {
        boolean playerTargetable = !player.isCreative() && !player.isSpectator();
        for (Map.Entry<UUID, Tracked> e : tracked.entrySet()) {
            if (!(level.getEntity(e.getKey()) instanceof Mob mob)) continue;
            Tracked t = e.getValue();
            retarget(mob, player, playerTargetable);

            Vec3 pos = mob.position();
            boolean outside = horizontalDistance(pos) > OWRitualRules.ARENA_RADIUS + 6.0
                    || Math.abs(pos.y - anchor.y) > OWRitualRules.ARENA_HEIGHT;
            LivingEntity target = mob.getTarget();
            boolean idle = pos.distanceToSqr(t.lastPos) < 0.25
                    && (target == null || (mob.distanceToSqr(target) > 16.0 && !mob.getSensing().hasLineOfSight(target)));
            t.lastPos = pos;
            if (outside || idle) t.strikes++;
            else t.strikes = Math.max(0, t.strikes - 1);
            if (t.strikes >= STUCK_STRIKES) {
                Vec3 from = mob.position();
                if (placeAtValidSpawn(mob, level.random)) {
                    level.sendParticles(ParticleTypes.REVERSE_PORTAL, from.x, from.y + 1, from.z, 20, 0.3, 0.6, 0.3, 0.05);
                    level.sendParticles(ParticleTypes.REVERSE_PORTAL, mob.getX(), mob.getY() + 1, mob.getZ(), 20, 0.3, 0.6, 0.3, 0.05);
                    mob.getNavigation().stop();
                    mob.fallDistance = 0f;
                }
                t.strikes = 0;
            }
        }
    }

    private void retarget(Mob mob, ServerPlayer player, boolean playerTargetable) {
        boolean hunter = mob.getPersistentData().getBoolean(TAG_HUNTER);
        LivingEntity desired = hunter && playerTargetable ? player : ghost;
        LivingEntity current = mob.getTarget();
        boolean retaliating = current != null && current.isAlive() && current != ghost
                && mob.getLastHurtByMob() == current && !(current instanceof Player p && (p.isCreative() || p.isSpectator()));
        if (current == null || !current.isAlive() || (current != desired && !retaliating)) {
            mob.setTarget(desired);
            if (mob.getBrain().checkMemory(MemoryModuleType.ATTACK_TARGET, MemoryStatus.REGISTERED)) {
                mob.getBrain().setMemory(MemoryModuleType.ATTACK_TARGET, desired);
            }
        }
    }

    public LivingEntity redirectTarget(Mob mob, LivingEntity proposed) {
        if (ghost == null || !ghost.isAlive()) return proposed;
        if (proposed == ghost) return proposed;
        boolean hunter = mob.getPersistentData().getBoolean(TAG_HUNTER);
        if (proposed instanceof Player p && (p.isCreative() || p.isSpectator())) return ghost;
        if (hunter && proposed instanceof Player) return proposed;
        if (proposed != null && mob.getLastHurtByMob() == proposed) return proposed;
        if (hunter) {
            ServerPlayer owner = level.getServer().getPlayerList().getPlayer(playerUuid);
            if (owner != null && owner.level() == level && !owner.isCreative() && !owner.isSpectator()) return owner;
        }
        return ghost;
    }

    private boolean beginTelegraph(OWRitualWavePlanner.Entry entry, boolean guardian) {
        EntityType<?> type = guardian ? plan.guardian().type() : entry.foe().type();
        Entity created = type.create(level);
        if (!(created instanceof Mob mob)) return false;

        OWRitualElite.modify(mob, Attributes.MAX_HEALTH, "wave_health", plan.healthBonus(), AttributeModifier.Operation.ADD_MULTIPLIED_BASE);
        OWRitualElite.modify(mob, Attributes.ATTACK_DAMAGE, "wave_damage", plan.damageBonus(), AttributeModifier.Operation.ADD_MULTIPLIED_BASE);
        if (guardian) {
            OWRitualGuardian g = plan.guardian();
            OWRitualElite.modify(mob, Attributes.MAX_HEALTH, "guardian_health", g.healthBonus(), AttributeModifier.Operation.ADD_MULTIPLIED_BASE);
            OWRitualElite.modify(mob, Attributes.ATTACK_DAMAGE, "guardian_damage", g.damageBonus(), AttributeModifier.Operation.ADD_MULTIPLIED_BASE);
            OWRitualElite.modify(mob, Attributes.SCALE, "guardian_scale", g.scaleBonus(), AttributeModifier.Operation.ADD_VALUE);
            OWRitualElite.modify(mob, Attributes.KNOCKBACK_RESISTANCE, "guardian_knockback", 0.8, AttributeModifier.Operation.ADD_VALUE);
        } else if (entry.elite() != null) {
            entry.elite().apply(mob);
        }

        if (!placeAtValidSpawn(mob, level.random)) return false;
        telegraphs.add(new Telegraph(mob, entry, guardian, guardian ? GUARDIAN_TELEGRAPH_TICKS : TELEGRAPH_TICKS));
        if (guardian) {
            play(SoundEvents.EVOKER_PREPARE_SUMMON, 1.5f, 0.6f);
            play(SoundEvents.WITHER_SPAWN, 0.5f, 1.4f);
        } else {
            level.playSound(null, mob.getX(), mob.getY(), mob.getZ(), SoundEvents.RESPAWN_ANCHOR_CHARGE, SoundSource.HOSTILE, 0.8f, 1.3f);
        }
        return true;
    }

    private void tickTelegraphs(ServerPlayer player) {
        Iterator<Telegraph> it = telegraphs.iterator();
        while (it.hasNext()) {
            Telegraph t = it.next();
            Mob mob = t.mob;
            double w = Math.max(0.4, mob.getBbWidth() * 0.5);
            if (t.timer % 2 == 0) {
                ParticleOptions flame = t.guardian ? ParticleTypes.WITCH : ParticleTypes.SOUL_FIRE_FLAME;
                level.sendParticles(flame, mob.getX(), mob.getY() + 0.1, mob.getZ(), t.guardian ? 6 : 3, w, 0.05, w, 0.01);
                level.sendParticles(ParticleTypes.SOUL, mob.getX(), mob.getY() + 0.3, mob.getZ(), 1, w * 0.5, 0.2, w * 0.5, 0.03);
            }
            if (--t.timer > 0) continue;

            if (!level.noCollision(mob) && !placeAtValidSpawn(mob, level.random)) {
                it.remove();
                if (t.guardian) guardianPending = true;
                else if (++failedPlacements < 80) queue.addLast(t.entry);
                continue;
            }
            it.remove();
            release(mob, t, player);
        }
    }

    private void release(Mob mob, Telegraph t, ServerPlayer player) {
        mob.finalizeSpawn(level, level.getCurrentDifficultyAt(mob.blockPosition()), MobSpawnType.EVENT, null);
        forceAdult(mob);
        if (mob instanceof AbstractPiglin piglin) piglin.setImmuneToZombification(true);
        if (mob instanceof Hoglin hoglin) hoglin.setImmuneToZombification(true);
        if (mob instanceof Zombie || mob instanceof AbstractSkeleton) mob.setItemSlot(EquipmentSlot.HEAD, soulHelmet());
        for (EquipmentSlot slot : EquipmentSlot.values()) mob.setDropChance(slot, 0f);
        mob.setPersistenceRequired();
        mob.getPersistentData().putUUID(TAG_RITUAL, ritualId);
        if (mob instanceof net.tiew.operationWild.entity.OWEntity beast) beast.setCanDropSoul(false);
        mob.setHealth(mob.getMaxHealth());
        mob.getPersistentData().putBoolean(TAG_HUNTER, !t.guardian && level.random.nextFloat() < HUNTER_RATIO);
        level.addFreshEntity(mob);
        retarget(mob, player, !player.isCreative() && !player.isSpectator());
        if (t.guardian || (t.entry != null && t.entry.elite() != null) || revealed) glow(mob);

        tracked.put(mob.getUUID(), new Tracked(t.guardian, mob.position()));
        level.sendParticles(ParticleTypes.SOUL, mob.getX(), mob.getY() + mob.getBbHeight() * 0.5, mob.getZ(),
                12, mob.getBbWidth() * 0.4, mob.getBbHeight() * 0.4, mob.getBbWidth() * 0.4, 0.05);
        level.playSound(null, mob.getX(), mob.getY(), mob.getZ(), SoundEvents.SOUL_ESCAPE.value(), SoundSource.HOSTILE, 1.0f, 0.8f);

        if (t.guardian) {
            guardianUuid = mob.getUUID();
            guardianBar = new ServerBossEvent(Component.translatable("ritual.ow.bar.guardian").withStyle(ChatFormatting.LIGHT_PURPLE, ChatFormatting.BOLD), BossEvent.BossBarColor.PURPLE, BossEvent.BossBarOverlay.NOTCHED_6);
            guardianBar.setDarkenScreen(true);
            for (ServerPlayer viewer : waveBar.getPlayers()) guardianBar.addPlayer(viewer);
            play(SoundEvents.RAVAGER_ROAR, 1.0f, 0.7f);
        }
    }

    public void adoptMinion(Mob minion) {
        minion.getPersistentData().putUUID(TAG_RITUAL, ritualId);
        minion.getPersistentData().putBoolean(TAG_MINION, true);
        for (EquipmentSlot slot : EquipmentSlot.values()) minion.setDropChance(slot, 0f);
        minions.add(minion.getUUID());
    }

    private void glow(LivingEntity entity) {
        entity.addEffect(new MobEffectInstance(MobEffects.GLOWING, MobEffectInstance.INFINITE_DURATION, 0, false, false));
    }

    private ItemStack soulHelmet() {
        ItemStack helmet = new ItemStack(Items.LEATHER_HELMET);
        helmet.set(DataComponents.DYED_COLOR, new DyedItemColor(HELMET_COLOR, false));
        helmet.set(DataComponents.UNBREAKABLE, new Unbreakable(false));
        return helmet;
    }

    private void forceAdult(Mob mob) {
        if (mob instanceof AgeableMob ageable) ageable.setBaby(false);
        else if (mob instanceof Zombie zombie) zombie.setBaby(false);
        else if (mob instanceof AbstractPiglin piglin) piglin.setBaby(false);
        if (mob.isPassenger()) mob.stopRiding();
    }

    private boolean placeAtValidSpawn(Mob mob, RandomSource rng) {
        for (int attempt = 0; attempt < 24; attempt++) {
            double angle = rng.nextDouble() * Math.PI * 2;
            double radius = attempt < 16
                    ? SPAWN_MIN + rng.nextDouble() * (SPAWN_MAX - SPAWN_MIN)
                    : 4.0 + rng.nextDouble() * 4.0;
            int ix = Mth.floor(anchor.x + Math.cos(angle) * radius);
            int iz = Mth.floor(anchor.z + Math.sin(angle) * radius);
            Integer top = findFooting(ix, iz);
            if (top == null) continue;
            float yaw = (float) Math.toDegrees(Math.atan2(anchor.z - (iz + 0.5), anchor.x - (ix + 0.5))) - 90f;
            mob.moveTo(ix + 0.5, top, iz + 0.5, yaw, 0f);
            mob.setYHeadRot(yaw);
            if (level.noCollision(mob)) return true;
        }
        return false;
    }

    private Integer findFooting(int ix, int iz) {
        int startY = Mth.floor(anchor.y) + 8;
        for (int y = startY; y > startY - 24; y--) {
            BlockPos ground = new BlockPos(ix, y, iz);
            BlockPos feet = ground.above();
            BlockPos head = feet.above();
            boolean solid = !level.getBlockState(ground).getCollisionShape(level, ground).isEmpty();
            boolean feetFree = level.getBlockState(feet).getCollisionShape(level, feet).isEmpty()
                    && level.getFluidState(feet).isEmpty();
            boolean headFree = level.getBlockState(head).getCollisionShape(level, head).isEmpty()
                    && level.getFluidState(head).isEmpty();
            if (solid && feetFree && headFree) return y + 1;
        }
        return null;
    }

    private void buildRing() {
        for (int i = 0; i < RING_POINTS; i++) {
            double a = Math.PI * 2 * i / RING_POINTS;
            double x = anchor.x + Math.cos(a) * OWRitualRules.ARENA_RADIUS;
            double z = anchor.z + Math.sin(a) * OWRitualRules.ARENA_RADIUS;
            Integer top = findFooting(Mth.floor(x), Mth.floor(z));
            ring.add(new Vec3(x, top != null ? top + 0.15 : anchor.y + 0.15, z));
        }
    }

    private void drawRing() {
        int visible = phase == Phase.ANCHORING
                ? Mth.clamp(Mth.ceil(RING_POINTS * (1f - (float) timer / ANCHOR_TICKS) * 1.4f), 1, RING_POINTS)
                : RING_POINTS;
        ParticleOptions particle = leashTimer >= 0 ? ParticleTypes.FLAME : ParticleTypes.SOUL_FIRE_FLAME;
        for (int i = 0; i < visible; i++) {
            Vec3 p = ring.get(i);
            level.sendParticles(particle, p.x, p.y, p.z, 1, 0.0, 0.0, 0.0, 0.0);
        }
    }

    private double horizontalDistance(Vec3 pos) {
        double dx = pos.x - anchor.x;
        double dz = pos.z - anchor.z;
        return Math.sqrt(dx * dx + dz * dz);
    }

    private void refreshViewers(ServerPlayer caster) {
        Set<ServerPlayer> desired = new HashSet<>();
        if (caster != null) desired.add(caster);
        for (ServerPlayer p : level.players()) {
            if (p.distanceToSqr(anchor) <= VIEW_RADIUS * VIEW_RADIUS) desired.add(p);
        }
        syncBar(stabilityBar, desired);
        syncBar(waveBar, desired);
        if (guardianBar != null) syncBar(guardianBar, desired);
    }

    private void syncBar(ServerBossEvent bar, Set<ServerPlayer> desired) {
        for (ServerPlayer p : new ArrayList<>(bar.getPlayers())) {
            if (!desired.contains(p)) bar.removePlayer(p);
        }
        for (ServerPlayer p : desired) {
            if (!bar.getPlayers().contains(p)) bar.addPlayer(p);
        }
    }

    private void clearBars() {
        stabilityBar.removeAllPlayers();
        waveBar.removeAllPlayers();
        if (guardianBar != null) guardianBar.removeAllPlayers();
        guardianBar = null;
    }

    private Set<ServerPlayer> audience() {
        Set<ServerPlayer> set = new HashSet<>(waveBar.getPlayers());
        ServerPlayer caster = level.getServer().getPlayerList().getPlayer(playerUuid);
        if (caster != null) set.add(caster);
        return set;
    }

    private void sendTitle(Component title, Component subtitle, int fadeIn, int stay, int fadeOut) {
        for (ServerPlayer p : audience()) {
            p.connection.send(new ClientboundSetTitlesAnimationPacket(fadeIn, stay, fadeOut));
            p.connection.send(new ClientboundSetSubtitleTextPacket(subtitle));
            p.connection.send(new ClientboundSetTitleTextPacket(title));
        }
    }

    private void actionBar(Component message) {
        for (ServerPlayer p : audience()) p.displayClientMessage(message, true);
    }

    private void play(SoundEvent sound, float volume, float pitch) {
        level.playSound(null, anchor.x, anchor.y, anchor.z, sound, SoundSource.HOSTILE, volume, pitch);
    }

    private Component companionName() {
        if (!soul.nickname().isEmpty()) return Component.literal(soul.nickname());
        return Component.translatable("entity.ow." + soul.entityType().getPath());
    }

    private void resurrect(ServerPlayer player) {
        int soulSlot = OWRitualRules.findSoulSlot(player, soul.originalUuid());
        if (soulSlot < 0) { fail(player, FailReason.SOUL); return; }
        EntityType<?> type = BuiltInRegistries.ENTITY_TYPE.getOptional(soul.entityType()).orElse(null);
        Entity created = type == null ? null : type.create(level);
        if (!(created instanceof OWEntity companion)) { fail(player, FailReason.INVALID); return; }

        if (!soul.originalUuid().equals(SoulData.NO_UUID) && level.getEntity(soul.originalUuid()) == null) {
            companion.setUUID(soul.originalUuid());
        }
        companion.moveTo(anchor.x, anchor.y, anchor.z, ghost.getYRot(), 0f);
        if (!soul.ownerUuid().equals(SoulData.NO_UUID)) companion.setOwnerUUID(soul.ownerUuid());
        companion.skipNameSelection = true;
        companion.setTame(true, player);
        companion.restoreFromSoul(soul);
        companion.setResurrection(false);
        companion.setHealth(companion.getMaxHealth());
        companion.setCanDropSoul(false);
        if (OWDimensions.isExpedition(level.dimension()) && !OWExpeditionData.get(player.server).isCrew(soul.originalUuid())) {
            OWExpeditionDoubles.mark(companion);
        }
        level.addFreshEntity(companion);
        OWAdvancementAwards.grant(player, OWAdvancements.BACK_FROM_THE_DEAD);

        player.getInventory().getItem(soulSlot).shrink(1);
        ItemStack amulet = OWRitualRules.wornAmulet(player);
        if (!amulet.isEmpty() && amulet.isDamageableItem() && !OWRitualRules.isFree(player)) {
            net.tiew.operationWild.item.custom.ResurrectionAmuletItem.wearOut(amulet, player);
        }

        level.sendParticles(ParticleTypes.TOTEM_OF_UNDYING, anchor.x, anchor.y + companion.getBbHeight() * 0.6, anchor.z,
                80, companion.getBbWidth() * 0.6, companion.getBbHeight() * 0.5, companion.getBbWidth() * 0.6, 0.4);
        level.sendParticles(ParticleTypes.SOUL, anchor.x, anchor.y + companion.getBbHeight() * 0.5, anchor.z,
                50, companion.getBbWidth() * 0.6, companion.getBbHeight() * 0.5, companion.getBbWidth() * 0.6, 0.05);
        play(SoundEvents.TOTEM_USE, 1.0f, 1.0f);
        play(SoundEvents.PLAYER_LEVELUP, 1.0f, 1.2f);

        Component name = companion.getName();
        sendTitle(Component.translatable("ritual.ow.success_title", name).withStyle(ChatFormatting.AQUA, ChatFormatting.BOLD),
                Component.translatable("ritual.ow.success_sub").withStyle(ChatFormatting.GRAY), 10, 80, 30);
        long seconds = (level.getGameTime() - startTick) / 20;
        int stability = Math.round(Mth.clamp(ghost.getHealth() / maxStability, 0f, 1f) * 100f);
        player.sendSystemMessage(Component.translatable("ritual.ow.success_chat", totalWaves,
                Component.translatable("ritual.ow.duration", seconds / 60, seconds % 60), stability)
                .withStyle(ChatFormatting.AQUA));

        ghost.discard();
        clearBars();
        discardMinions();
        phase = Phase.OUTRO;
        timer = OUTRO_TICKS;
    }

    public void fail(ServerPlayer player, FailReason reason) {
        if (isFinished() || phase == Phase.OUTRO) return;
        Set<ServerPlayer> viewers = audience();
        phase = Phase.FAILED;

        if (ghost != null && ghost.isAlive()) {
            level.playSound(null, ghost.getX(), ghost.getY(), ghost.getZ(), SoundEvents.SOUL_ESCAPE.value(), SoundSource.PLAYERS, 1.2f, 0.5f);
            level.sendParticles(ParticleTypes.LARGE_SMOKE, ghost.getX(), ghost.getY() + 0.5, ghost.getZ(), 30, 0.4, 0.6, 0.4, 0.02);
            ghost.discard();
        }
        for (UUID id : tracked.keySet()) {
            Entity e = level.getEntity(id);
            if (e != null) {
                level.sendParticles(ParticleTypes.SOUL, e.getX(), e.getY() + 0.5, e.getZ(), 6, 0.3, 0.4, 0.3, 0.02);
                e.discard();
            }
        }
        tracked.clear();
        for (Telegraph t : telegraphs) t.mob.discard();
        telegraphs.clear();
        queue.clear();
        discardMinions();
        clearBars();

        if (player != null && xpPaid > 0) player.giveExperienceLevels(xpPaid);
        xpPaid = 0;

        for (ServerPlayer p : viewers) {
            p.connection.send(new ClientboundSetTitlesAnimationPacket(5, 60, 20));
            p.connection.send(new ClientboundSetSubtitleTextPacket(reason.message().copy().withStyle(ChatFormatting.GRAY)));
            p.connection.send(new ClientboundSetTitleTextPacket(Component.translatable("ritual.ow.fail_title").withStyle(ChatFormatting.DARK_RED, ChatFormatting.BOLD)));
        }
        if (player != null) {
            player.sendSystemMessage(Component.translatable("ritual.ow.fail_chat", reason.message())
                    .withStyle(ChatFormatting.RED));
            player.sendSystemMessage(Component.translatable("ritual.ow.fail_kept").withStyle(ChatFormatting.GRAY));
        }
    }

    private void discardMinions() {
        for (UUID id : minions) {
            Entity e = level.getEntity(id);
            if (e != null) e.discard();
        }
        minions.clear();
    }
}
