package net.tiew.operationWild.item.custom;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.stats.Stats;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.OwnableEntity;
import net.minecraft.world.entity.animal.AbstractGolem;
import net.minecraft.world.entity.animal.horse.AbstractHorse;
import net.minecraft.world.entity.monster.warden.Warden;
import net.minecraft.world.entity.npc.AbstractVillager;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.UseAnim;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.common.Tags;
import net.tiew.operationWild.advancements.OWAdvancementAwards;
import net.tiew.operationWild.advancements.OWAdvancements;
import net.tiew.operationWild.effect.OWFear;
import net.tiew.operationWild.entity.OWEntity;
import net.tiew.operationWild.entity.bosses.OWBossEntity;
import net.tiew.operationWild.sound.OWSounds;

public class RoyalHornItem extends Item {

    public static final double RADIUS = 20.0;
    public static final int FEAR_TICKS = 160;
    public static final int BLOW_TICKS = 60;
    public static final int COOLDOWN_TICKS = 600;
    private static final int ROYAL_AUDIENCE = 5;

    public RoyalHornItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        player.startUsingItem(hand);
        level.playSound(player, player, OWSounds.ROYAL_HORN.get(), SoundSource.PLAYERS, 3f, 1f);
        level.playSound(player, player, OWSounds.TIGER_ROAR.get(), SoundSource.PLAYERS, 1.6f, 0.7f);
        level.gameEvent(GameEvent.INSTRUMENT_PLAY, player.position(), GameEvent.Context.of(player));
        if (level instanceof ServerLevel server) blow(server, player);
        player.getCooldowns().addCooldown(this, COOLDOWN_TICKS);
        player.awardStat(Stats.ITEM_USED.get(this));
        return InteractionResultHolder.consume(stack);
    }

    private static void blow(ServerLevel level, Player player) {
        Vec3 origin = player.position();
        int scared = 0;
        for (Mob mob : level.getEntitiesOfClass(Mob.class, player.getBoundingBox().inflate(RADIUS),
                mob -> mob.distanceTo(player) <= RADIUS && canScare(mob))) {
            OWFear.scareAway(mob, origin, FEAR_TICKS);
            scared++;
        }
        if (scared >= ROYAL_AUDIENCE) OWAdvancementAwards.grant(player, OWAdvancements.CALL_OF_THE_KING);
    }

    public static boolean canScare(Mob mob) {
        if (!mob.isAlive() || mob.isNoAi() || mob.getControllingPassenger() instanceof Player) return false;
        if (mob instanceof OwnableEntity owned && owned.getOwnerUUID() != null) return false;
        if (mob instanceof AbstractHorse horse && horse.isTamed()) return false;
        if (mob instanceof AbstractVillager || mob instanceof AbstractGolem || mob instanceof Warden) return false;
        if (mob instanceof OWBossEntity || mob.getType().is(Tags.EntityTypes.BOSSES)) return false;
        return !(mob instanceof OWEntity beast) || !(beast.isTame() || beast.isKnockedOut() || beast.isSleeping());
    }

    @Override
    public int getUseDuration(ItemStack stack, LivingEntity entity) {
        return BLOW_TICKS;
    }

    @Override
    public UseAnim getUseAnimation(ItemStack stack) {
        return UseAnim.TOOT_HORN;
    }
}
