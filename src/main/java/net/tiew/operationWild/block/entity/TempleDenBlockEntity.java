package net.tiew.operationWild.block.entity;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.tiew.operationWild.OperationWild;
import net.tiew.operationWild.block.OWBlockEntities;
import net.tiew.operationWild.block.custom.TempleDenBlock;
import net.tiew.operationWild.block.custom.TempleDenBlock.Beast;
import net.tiew.operationWild.block.custom.TempleDenBlock.Sleep;
import net.tiew.operationWild.block.custom.TempleGates;
import net.tiew.operationWild.entity.OWEntityRegistry;

public class TempleDenBlockEntity extends BlockEntity {

    private static final int CHECK_TICKS = 5;
    private static final double HEARING = 9.0;
    private static final double CLOSE = 5.0;
    private static final float STIRS = 3.0F;
    private static final float WAKES = 10.0F;
    private static final int REST_CHECKS = 160;
    private static final double RING = 9.0;
    private static final double LEASH = 40.0;
    private static final int PACK_REACH = 34;
    private static final int GATE_REACH = 20;
    private static final int GATE_HEIGHT = 10;
    private static final int BREAK_CHECKS = 12;
    private static final double HEALTH_CHANGE = -0.3;
    private static final double DAMAGE_CHANGE = -0.45;
    private static final String TAG = "ow_temple_beast";
    private static final ResourceLocation TEMPLE_BEAST = ResourceLocation.fromNamespaceAndPath(OperationWild.MOD_ID, "temple_beast");

    private final List<UUID> beasts = new ArrayList<>();
    private final List<BlockPos> entrances = new ArrayList<>();
    private float noise;
    private int rest;
    private int wave;
    private int pause;
    private boolean fighting;
    private boolean beaten;

    public TempleDenBlockEntity(BlockPos pos, BlockState state) {
        super(OWBlockEntities.TEMPLE_DEN.get(), pos, state);
    }

    public static void tick(Level level, BlockPos pos, BlockState state, TempleDenBlockEntity den) {
        if (!(level instanceof ServerLevel server) || level.getGameTime() % CHECK_TICKS != 0) return;
        if (state.getValue(TempleDenBlock.ARENA)) den.fight(server, pos);
        else den.listen(server, pos, state);
    }

    public void forget() {
        if (level instanceof ServerLevel server) dismiss(server);
        noise = 0.0F;
        rest = 0;
        wave = 0;
        pause = 0;
        fighting = false;
        beaten = false;
        setChanged();
    }

    public static void calm(ServerLevel level, BlockPos around, ServerPlayer fallen) {
        List<TempleDenBlockEntity> dens = new ArrayList<>();
        for (int x = around.getX() - PACK_REACH >> 4; x <= around.getX() + PACK_REACH >> 4; x++) {
            for (int z = around.getZ() - PACK_REACH >> 4; z <= around.getZ() + PACK_REACH >> 4; z++) {
                for (BlockEntity other : level.getChunk(x, z).getBlockEntities().values()) {
                    if (other instanceof TempleDenBlockEntity den && other.getBlockPos().closerThan(around, PACK_REACH)) dens.add(den);
                }
            }
        }
        for (TempleDenBlockEntity den : dens) {
            BlockPos pos = den.getBlockPos();
            if (level.players().stream().anyMatch(player -> player != fallen && TempleGates.plays(player) && player.position().closerThan(Vec3.atCenterOf(pos), LEASH / 2.0))) continue;
            if (den.getBlockState().getValue(TempleDenBlock.ARENA)) {
                if (den.fighting) {
                    List<BlockPos> pack = pack(level, pos);
                    Vec3 heart = pack.stream().map(Vec3::atCenterOf).reduce(Vec3.ZERO, Vec3::add).scale(1.0 / pack.size());
                    den.surrender(level, BlockPos.containing(heart), pack);
                }
            } else {
                den.forget();
                den.fallAsleep(level, pos, Sleep.DEEP);
            }
        }
    }

    private void listen(ServerLevel level, BlockPos pos, BlockState state) {
        if (state.getValue(TempleDenBlock.SLEEP) == Sleep.EMPTY) {
            if (alive(level).isEmpty() && ++rest > REST_CHECKS) {
                rest = 0;
                noise = 0.0F;
                fallAsleep(level, pos, Sleep.DEEP);
            }
            return;
        }
        ServerPlayer loudest = null;
        float heard = 0.0F;
        for (ServerPlayer player : level.players()) {
            if (!TempleGates.plays(player) || !player.position().closerThan(Vec3.atCenterOf(pos), HEARING) || !hears(level, pos, player)) continue;
            float steps = player.isCrouching() || player.getKnownMovement().horizontalDistanceSqr() < 0.001 ? 0.0F : player.isSprinting() ? 2.5F : 1.0F;
            if (player.position().closerThan(Vec3.atCenterOf(pos), CLOSE)) steps *= 1.6F;
            if (steps > heard) {
                heard = steps;
                loudest = player;
            }
        }
        noise = heard > 0.0F ? noise + heard : Math.max(0.0F, noise - 0.5F);
        if (noise >= WAKES && loudest != null) {
            release(level, pos, loudest);
            fallAsleep(level, pos, Sleep.EMPTY);
            return;
        }
        Sleep sleep = noise >= STIRS ? Sleep.LIGHT : Sleep.DEEP;
        if (state.getValue(TempleDenBlock.SLEEP) != sleep) {
            if (sleep == Sleep.LIGHT) level.playSound(null, pos, SoundEvents.SPIDER_AMBIENT, SoundSource.HOSTILE, 1.4F, 0.5F);
            fallAsleep(level, pos, sleep);
        }
    }

    private boolean hears(ServerLevel level, BlockPos pos, ServerPlayer player) {
        Vec3 mouth = Vec3.atCenterOf(pos).add(Vec3.atLowerCornerOf(getBlockState().getValue(TempleDenBlock.FACING).getNormal()).scale(0.7));
        return level.clip(new ClipContext(mouth, player.getEyePosition(), ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, player)).getType() == HitResult.Type.MISS;
    }

    private void fight(ServerLevel level, BlockPos pos) {
        if (beaten) return;
        List<BlockPos> pack = pack(level, pos);
        if (!pack.get(0).equals(pos)) return;
        Vec3 heart = pack.stream().map(Vec3::atCenterOf).reduce(Vec3.ZERO, Vec3::add).scale(1.0 / pack.size());
        List<ServerPlayer> inside = level.players().stream().filter(player -> TempleGates.plays(player) && player.position().closerThan(heart, LEASH)).toList();
        BlockPos center = BlockPos.containing(heart);
        if (!fighting) {
            if (inside.stream().noneMatch(player -> player.position().multiply(1.0, 0.0, 1.0).closerThan(heart.multiply(1.0, 0.0, 1.0), RING) && Math.abs(player.getY() - heart.y) < 6.0)) return;
            fighting = true;
            wave = 0;
            pause = BREAK_CHECKS;
            entrances.clear();
            entrances.addAll(TempleGates.raised(level, center, GATE_REACH, GATE_HEIGHT));
            entrances.forEach(gate -> TempleGates.lower(level, gate));
            level.playSound(null, center, SoundEvents.RAID_HORN.value(), SoundSource.HOSTILE, 8.0F, 0.6F);
            setChanged();
            return;
        }
        if (inside.isEmpty()) {
            surrender(level, center, pack);
            return;
        }
        List<LivingEntity> alive = alive(level);
        if (!alive.isEmpty()) {
            for (LivingEntity beast : alive) if (beast instanceof Mob mob && (mob.getTarget() == null || !mob.getTarget().isAlive())) mob.setTarget(nearest(inside, beast.position()));
            pause = BREAK_CHECKS;
            return;
        }
        if (--pause > 0) return;
        int released = releasedAfter(wave);
        if (released >= pack.size()) {
            win(level, center, pack);
            return;
        }
        int last = Math.min(pack.size(), releasedAfter(wave + 1));
        beasts.clear();
        for (int i = released; i < last; i++) {
            BlockPos den = pack.get(i);
            if (!(level.getBlockEntity(den) instanceof TempleDenBlockEntity other)) continue;
            Entity beast = other.release(level, den, nearest(inside, Vec3.atCenterOf(den)));
            if (beast != null) beasts.add(beast.getUUID());
            other.fallAsleep(level, den, Sleep.EMPTY);
        }
        wave++;
        pause = BREAK_CHECKS;
        inside.forEach(player -> player.displayClientMessage(Component.translatable("owquests.temple.den_wave", wave), true));
    }

    private static int releasedAfter(int waves) {
        return waves <= 2 ? waves : 2 + (waves - 2) * 2;
    }

    private void win(ServerLevel level, BlockPos center, List<BlockPos> pack) {
        fighting = false;
        beaten = true;
        for (BlockPos den : pack) {
            if (level.getBlockEntity(den) instanceof TempleDenBlockEntity other) {
                other.beaten = true;
                other.setChanged();
            }
        }
        List<BlockPos> gates = TempleGates.shut(level, center, GATE_REACH, GATE_HEIGHT);
        if (gates.isEmpty()) return;
        BlockPos exit = gates.stream().filter(gate -> !isEntrance(gate)).findFirst().orElse(gates.get(gates.size() - 1));
        TempleGates.open(level, center, exit);
        gates.stream().filter(gate -> !gate.equals(exit)).forEach(gate -> TempleGates.raise(level, gate));
    }

    private boolean isEntrance(BlockPos gate) {
        return entrances.stream().anyMatch(entrance -> entrance.getX() == gate.getX() && entrance.getZ() == gate.getZ());
    }

    private void surrender(ServerLevel level, BlockPos center, List<BlockPos> pack) {
        for (BlockPos den : pack) {
            if (!(level.getBlockEntity(den) instanceof TempleDenBlockEntity other)) continue;
            other.forget();
            other.fallAsleep(level, den, Sleep.DEEP);
        }
        entrances.forEach(gate -> TempleGates.raise(level, gate));
    }

    private static List<BlockPos> pack(ServerLevel level, BlockPos pos) {
        List<BlockPos> pack = new ArrayList<>();
        AABB around = new AABB(pos).inflate(PACK_REACH);
        for (int x = pos.getX() - PACK_REACH >> 4; x <= pos.getX() + PACK_REACH >> 4; x++) {
            for (int z = pos.getZ() - PACK_REACH >> 4; z <= pos.getZ() + PACK_REACH >> 4; z++) {
                LevelChunk chunk = level.getChunkSource().getChunkNow(x, z);
                if (chunk == null) continue;
                for (BlockEntity other : chunk.getBlockEntities().values()) {
                    if (other instanceof TempleDenBlockEntity && other.getBlockState().getValue(TempleDenBlock.ARENA) && around.contains(Vec3.atCenterOf(other.getBlockPos()))) pack.add(other.getBlockPos());
                }
            }
        }
        pack.sort(Comparator.<BlockPos, Beast>comparing(den -> level.getBlockState(den).getValue(TempleDenBlock.BEAST)).thenComparing(Comparator.naturalOrder()));
        return pack;
    }

    private static ServerPlayer nearest(List<ServerPlayer> players, Vec3 from) {
        return players.stream().min(Comparator.comparingDouble(player -> player.distanceToSqr(from))).orElseThrow();
    }

    private List<LivingEntity> alive(ServerLevel level) {
        List<LivingEntity> alive = new ArrayList<>();
        for (UUID id : beasts) if (level.getEntity(id) instanceof LivingEntity beast && beast.isAlive()) alive.add(beast);
        return alive;
    }

    private void dismiss(ServerLevel level) {
        level.getEntitiesOfClass(LivingEntity.class, new AABB(worldPosition).inflate(LEASH), beast -> beast.getTags().contains(TAG)).forEach(Entity::discard);
        beasts.clear();
    }

    private Entity release(ServerLevel level, BlockPos pos, ServerPlayer prey) {
        BlockState state = getBlockState();
        BlockPos mouth = pos.relative(state.getValue(TempleDenBlock.FACING), 2);
        Entity beast = species(state.getValue(TempleDenBlock.BEAST)).spawn(level, mouth, MobSpawnType.TRIGGERED);
        if (beast == null) return null;
        beast.addTag(TAG);
        if (beast instanceof LivingEntity living) {
            temper(living, Attributes.MAX_HEALTH, HEALTH_CHANGE);
            temper(living, Attributes.ATTACK_DAMAGE, DAMAGE_CHANGE);
            living.setHealth(living.getMaxHealth());
        }
        beast.setYRot(state.getValue(TempleDenBlock.FACING).toYRot());
        if (beast instanceof Mob mob) {
            mob.setPersistenceRequired();
            mob.setTarget(prey);
        }
        beasts.add(beast.getUUID());
        level.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, state), mouth.getX() + 0.5, mouth.getY() + 0.6, mouth.getZ() + 0.5, 60, 0.7, 0.5, 0.7, 0.1);
        level.playSound(null, pos, SoundEvents.DEEPSLATE_BRICKS_BREAK, SoundSource.HOSTILE, 1.8F, 0.6F);
        return beast;
    }

    private static void temper(LivingEntity beast, Holder<Attribute> attribute, double change) {
        AttributeInstance instance = beast.getAttribute(attribute);
        if (instance != null) instance.addOrReplacePermanentModifier(new AttributeModifier(TEMPLE_BEAST, change, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL));
    }

    private static EntityType<?> species(Beast beast) {
        return switch (beast) {
            case CENTIPEDE -> OWEntityRegistry.CENTIPEDE.get();
            case PRAYING_MANTIS -> OWEntityRegistry.PRAYING_MANTIS.get();
            case KOMODO_DRAGON -> OWEntityRegistry.KOMODO_DRAGON.get();
            case EMPEROR_SCORPION -> OWEntityRegistry.EMPEROR_SCORPION.get();
            case CROCODILE -> OWEntityRegistry.CROCODILE.get();
        };
    }

    private void fallAsleep(ServerLevel level, BlockPos pos, Sleep sleep) {
        level.setBlock(pos, level.getBlockState(pos).setValue(TempleDenBlock.SLEEP, sleep), Block.UPDATE_ALL);
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.putBoolean("beaten", beaten);
        tag.putBoolean("fighting", fighting);
        tag.putInt("wave", wave);
        tag.putLongArray("entrances", entrances.stream().mapToLong(BlockPos::asLong).toArray());
        CompoundTag pack = new CompoundTag();
        for (int i = 0; i < beasts.size(); i++) pack.putUUID(String.valueOf(i), beasts.get(i));
        tag.put("beasts", pack);
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        beaten = tag.getBoolean("beaten");
        fighting = tag.getBoolean("fighting");
        wave = tag.getInt("wave");
        entrances.clear();
        for (long gate : tag.getLongArray("entrances")) entrances.add(BlockPos.of(gate));
        pause = BREAK_CHECKS;
        beasts.clear();
        CompoundTag pack = tag.getCompound("beasts");
        for (String key : pack.getAllKeys()) beasts.add(pack.getUUID(key));
    }
}
