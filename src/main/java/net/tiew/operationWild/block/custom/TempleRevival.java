package net.tiew.operationWild.block.custom;

import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;
import net.tiew.operationWild.OperationWild;
import net.tiew.operationWild.quests.story.OWExpeditionManager;
import net.tiew.operationWild.block.entity.TempleDenBlockEntity;
import org.jetbrains.annotations.Nullable;

import java.util.Set;

@EventBusSubscriber(modid = OperationWild.MOD_ID)
public final class TempleRevival {

    private static final String TAG = "owTempleCheckpoint";
    private static final double REACH = 420.0;
    private static final int DARK_TICKS = 40;
    private static final int SAFE_TICKS = 40;

    private TempleRevival() {
    }

    public static boolean remember(ServerPlayer player, BlockPos pos) {
        CompoundTag kept = player.getPersistentData().getCompound(Player.PERSISTED_NBT_TAG);
        CompoundTag last = kept.getCompound(TAG);
        String dimension = player.level().dimension().location().toString();
        if (last.getString("dimension").equals(dimension) && BlockPos.of(last.getLong("pos")).closerThan(pos, 4.0)) return false;
        CompoundTag point = new CompoundTag();
        point.putString("dimension", dimension);
        point.putLong("pos", pos.asLong());
        point.putFloat("yaw", player.getYRot());
        kept.put(TAG, point);
        player.getPersistentData().put(Player.PERSISTED_NBT_TAG, kept);
        OWExpeditionManager.reach(player, pos.above());
        player.playNotifySound(SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.BLOCKS, 1.4F, 0.6F);
        player.displayClientMessage(Component.translatable("owquests.temple.checkpoint"), true);
        return true;
    }

    @SubscribeEvent(priority = EventPriority.HIGH)
    public static void onDeath(LivingDeathEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer player) || player.isCreative() || player.isSpectator()) return;
        if (event.getSource().is(DamageTypes.GENERIC_KILL)) return;
        CompoundTag point = player.getPersistentData().getCompound(Player.PERSISTED_NBT_TAG).getCompound(TAG);
        if (!point.getString("dimension").equals(player.level().dimension().location().toString())) return;
        BlockPos pos = BlockPos.of(point.getLong("pos"));
        Vec3 back = new Vec3(pos.getX() + 0.5, pos.getY() + 1.0, pos.getZ() + 0.5);
        if (player.position().distanceTo(back) > REACH) return;
        event.setCanceled(true);
        revive(player, back, point.getFloat("yaw"));
    }

    static @Nullable BlockPos last(ServerPlayer player) {
        CompoundTag point = player.getPersistentData().getCompound(Player.PERSISTED_NBT_TAG).getCompound(TAG);
        return point.getString("dimension").equals(player.level().dimension().location().toString()) ? BlockPos.of(point.getLong("pos")) : null;
    }

    public static void forget(ServerPlayer player) {
        player.getPersistentData().getCompound(Player.PERSISTED_NBT_TAG).remove(TAG);
    }

    public static boolean recall(ServerPlayer player) {
        if (last(player) == null) return false;
        fall(player);
        return true;
    }

    static void fall(ServerPlayer player) {
        BlockPos pos = last(player);
        if (pos == null) return;
        float yaw = player.getPersistentData().getCompound(Player.PERSISTED_NBT_TAG).getCompound(TAG).getFloat("yaw");
        revive(player, new Vec3(pos.getX() + 0.5, pos.getY() + 1.0, pos.getZ() + 0.5), yaw);
    }

    private static void revive(ServerPlayer player, Vec3 back, float yaw) {
        ServerLevel level = player.serverLevel();
        BlockPos fallen = player.blockPosition();
        level.playSound(null, fallen, SoundEvents.PLAYER_DEATH, SoundSource.PLAYERS, 1.0F, 0.8F);
        player.stopRiding();
        player.setHealth(player.getMaxHealth());
        player.removeAllEffects();
        player.clearFire();
        player.setTicksFrozen(0);
        player.setAirSupply(player.getMaxAirSupply());
        player.getFoodData().setFoodLevel(Math.max(player.getFoodData().getFoodLevel(), 18));
        player.teleportTo(level, back.x, back.y, back.z, Set.of(), yaw, 0.0F);
        player.setDeltaMovement(Vec3.ZERO);
        player.hurtMarked = true;
        player.fallDistance = 0.0F;
        player.invulnerableTime = SAFE_TICKS;
        player.addEffect(new MobEffectInstance(MobEffects.BLINDNESS, DARK_TICKS, 0, false, false));
        level.playSound(null, player.blockPosition(), SoundEvents.SOUL_ESCAPE.value(), SoundSource.PLAYERS, 2.0F, 0.7F);
        TempleDenBlockEntity.calm(level, fallen, player);
        TempleChase.abort(level, fallen);
        TempleFlight.fell(player);
    }
}
