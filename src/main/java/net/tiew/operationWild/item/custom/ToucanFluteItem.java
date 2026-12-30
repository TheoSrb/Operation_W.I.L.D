package net.tiew.operationWild.item.custom;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.stats.Stats;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.UseAnim;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.phys.Vec3;
import net.tiew.operationWild.advancements.OWAdvancements;
import net.tiew.operationWild.advancements.OWAdvancementAwards;
import net.tiew.operationWild.entity.OWEntity;
import net.tiew.operationWild.entity.OWSemiWaterEntity;
import net.tiew.operationWild.entity.OWWaterEntity;
import net.tiew.operationWild.entity.misc.Submarine;
import net.tiew.operationWild.item.OWItems;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;

public class ToucanFluteItem extends Item {

    private static final int PLAY_TICKS = 30;
    private static final int COOLDOWN_TICKS = 200;
    private static final int[] NOTE_TICKS = {0, 5, 10, 15, 22};
    private static final int[] NOTES = {6, 10, 13, 10, 18};
    private static final double WALKING_DISTANCE = 12.0;
    private static final int ATTEMPTS = 80;
    private static final int PROCESSION = 5;
    private static final double EXTRA_RADIUS = 5.0;

    public ToucanFluteItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        player.startUsingItem(hand);
        return InteractionResultHolder.consume(player.getItemInHand(hand));
    }

    @Override
    public void onUseTick(Level level, LivingEntity living, ItemStack stack, int remaining) {
        if (level.isClientSide) return;
        int elapsed = PLAY_TICKS - remaining;
        for (int i = 0; i < NOTE_TICKS.length; i++) {
            if (NOTE_TICKS[i] != elapsed) continue;
            float pitch = (float) Math.pow(2.0, (NOTES[i] - 12) / 12.0);
            level.playSound(null, living.getX(), living.getEyeY(), living.getZ(), SoundEvents.NOTE_BLOCK_FLUTE, SoundSource.PLAYERS, 2.0f, pitch);
        }
    }

    @Override
    public ItemStack finishUsingItem(ItemStack stack, Level level, LivingEntity living) {
        if (!(living instanceof Player player)) return stack;
        player.getCooldowns().addCooldown(this, COOLDOWN_TICKS);
        player.awardStat(Stats.ITEM_USED.get(this));
        if (!(level instanceof ServerLevel server)) return stack;
        level.gameEvent(GameEvent.INSTRUMENT_PLAY, player.position(), GameEvent.Context.of(player));
        int called = recall(server, player, player.isShiftKeyDown());
        player.displayClientMessage(called == 0 ? Component.translatable("message.ow.toucan_flute.none")
                : Component.translatable("message.ow.toucan_flute.recalled", called), true);
        if (called >= PROCESSION) OWAdvancementAwards.grant(player, OWAdvancements.FLUTE_PLAYER);
        if (called > 0) stack.hurtAndBreak(1, player, LivingEntity.getSlotForHand(player.getUsedItemHand()));
        return stack;
    }

    public static int recall(ServerLevel level, Player player, boolean seated) {
        List<TamableAnimal> beasts = new ArrayList<>();
        for (Entity entity : level.getAllEntities()) {
            if (entity instanceof TamableAnimal beast && canHear(beast, player, seated)) beasts.add(beast);
        }
        int called = 0;
        for (TamableAnimal beast : beasts) {
            if (beast.distanceTo(player) > WALKING_DISTANCE) {
                Vec3 spot = findSpot(level, player, beast);
                if (spot == null) continue;
                standUp(beast);
                beast.setTarget(null);
                beast.getNavigation().stop();
                beast.moveTo(spot.x, spot.y, spot.z, beast.getYRot(), beast.getXRot());
                beast.setDeltaMovement(Vec3.ZERO);
                beast.resetFallDistance();
            } else {
                standUp(beast);
                beast.getNavigation().moveTo(player, 1.2);
            }
            called++;
        }
        return called;
    }

    private static boolean canHear(TamableAnimal beast, Player player, boolean seated) {
        if (!beast.isAlive() || !beast.isOwnedBy(player) || beast instanceof Submarine) return false;
        if (beast.isPassenger() || beast.isVehicle() || beast.isLeashed() || beast.isNoAi()) return false;
        if (beast instanceof OWEntity wild && (wild.isInResurrection() || wild.isKnockedOut())) return false;
        return seated || !isSeated(beast);
    }

    private static boolean isSeated(TamableAnimal beast) {
        return beast.isOrderedToSit() || beast instanceof OWEntity wild && wild.isSitting();
    }

    private static void standUp(TamableAnimal beast) {
        if (!isSeated(beast)) return;
        if (beast instanceof OWEntity wild) wild.setSitting(false);
        else beast.setOrderedToSit(false);
        beast.setInSittingPose(false);
    }

    @Nullable
    private static Vec3 findSpot(ServerLevel level, Player player, TamableAnimal beast) {
        boolean swims = beast instanceof OWWaterEntity;
        boolean amphibious = beast instanceof OWSemiWaterEntity;
        double near = 2.0 + beast.getBbWidth() * 0.5;
        for (int i = 0; i < ATTEMPTS; i++) {
            double angle = beast.getRandom().nextDouble() * Mth.TWO_PI;
            double radius = near + beast.getRandom().nextDouble() * EXTRA_RADIUS;
            int x = Mth.floor(player.getX() + Math.cos(angle) * radius);
            int z = Mth.floor(player.getZ() + Math.sin(angle) * radius);
            for (int dy = 2; dy >= -4; dy--) {
                BlockPos pos = new BlockPos(x, player.getBlockY() + dy, z);
                boolean wet = level.getFluidState(pos).is(FluidTags.WATER);
                boolean dry = level.getFluidState(pos).isEmpty() && level.getBlockState(pos.below()).entityCanStandOn(level, pos.below(), beast);
                if (!(swims ? wet : dry || amphibious && wet)) continue;
                Vec3 spot = Vec3.atBottomCenterOf(pos);
                if (level.noCollision(beast, beast.getBoundingBox().move(spot.subtract(beast.position())))) return spot;
            }
        }
        return null;
    }

    @Override
    public UseAnim getUseAnimation(ItemStack stack) {
        return UseAnim.TOOT_HORN;
    }

    @Override
    public int getUseDuration(ItemStack stack, LivingEntity living) {
        return PLAY_TICKS;
    }

    @Override
    public boolean isValidRepairItem(ItemStack stack, ItemStack material) {
        return material.is(OWItems.TOUCAN_BEAK.get());
    }

    @Override
    public int getEnchantmentValue() {
        return 6;
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.translatable("tooltip.ow.toucan_flute").withStyle(ChatFormatting.GRAY));
        tooltip.add(Component.translatable("tooltip.ow.toucan_flute.seated").withStyle(ChatFormatting.GRAY));
    }
}
