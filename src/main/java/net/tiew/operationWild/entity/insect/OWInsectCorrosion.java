package net.tiew.operationWild.entity.insect;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.tags.TagKey;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.tiew.operationWild.OperationWild;
import net.tiew.operationWild.core.OWTags;
import net.tiew.operationWild.entity.misc.SlingshotProjectile;
import net.tiew.operationWild.entity.misc.TranquilizerArrow;
import net.tiew.operationWild.entity.misc.TranquilizerDart;
import net.tiew.operationWild.entity.misc.TranquilizerWoodenStinger;
import org.jetbrains.annotations.Nullable;

import java.util.List;

@EventBusSubscriber(modid = OperationWild.MOD_ID)
public final class OWInsectCorrosion {

    private static final EquipmentSlot[] ARMOR_SLOTS = {EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET};

    public record Weakness(TagKey<Item> items, int minHits, int maxHits) {
    }

    public static final List<Weakness> WEAKNESSES = List.of(
            new Weakness(OWTags.Items.INSECT_BRITTLE, 9, 13),
            new Weakness(OWTags.Items.INSECT_WEAKENED, 17, 25)
    );

    private OWInsectCorrosion() {
    }

    @SubscribeEvent
    public static void onInsectWounded(LivingIncomingDamageEvent event) {
        if (!(event.getEntity() instanceof OWInsect insect) || event.getAmount() <= 0f) return;
        DamageSource source = event.getSource();
        if (isSedative(source.getDirectEntity())) return;
        if (isRanged(source)) event.setAmount(event.getAmount() * insect.rangedDamageFactor());
        else if (isMelee(source)) event.setAmount(event.getAmount() * insect.meleeDamageFactor());
    }

    @SubscribeEvent
    public static void onInsectBlow(LivingDamageEvent.Post event) {
        LivingEntity victim = event.getEntity();
        if (!(victim.level() instanceof ServerLevel level)) return;
        DamageSource source = event.getSource();
        if (!isMelee(source)) return;

        if (source.getDirectEntity() instanceof OWInsect insect) {
            boolean corroded = false;
            for (EquipmentSlot slot : ARMOR_SLOTS) corroded |= corrode(victim, slot, insect.corrosionFactor());
            if (corroded) playCorrosion(level, victim.position().add(0, victim.getBbHeight() * 0.6, 0), victim);
        }
        if (victim instanceof OWInsect insect && source.getDirectEntity() instanceof LivingEntity attacker
                && corrode(attacker, EquipmentSlot.MAINHAND, insect.corrosionFactor())) {
            playCorrosion(level, attacker.getEyePosition().add(attacker.getLookAngle().scale(0.7)), attacker);
        }
    }

    public static boolean isRanged(DamageSource source) {
        return source.is(DamageTypeTags.IS_PROJECTILE) || source.getDirectEntity() instanceof Projectile;
    }

    public static boolean isMelee(DamageSource source) {
        return !isRanged(source) && !source.is(DamageTypeTags.IS_EXPLOSION) && !source.is(DamageTypeTags.IS_FIRE)
                && source.getDirectEntity() instanceof LivingEntity direct && direct == source.getEntity();
    }

    private static boolean isSedative(@Nullable Entity direct) {
        return direct instanceof TranquilizerArrow || direct instanceof TranquilizerDart
                || direct instanceof TranquilizerWoodenStinger || direct instanceof SlingshotProjectile;
    }

    @Nullable
    public static Weakness weaknessOf(ItemStack stack) {
        if (stack.isEmpty() || !stack.isDamageableItem()) return null;
        for (Weakness weakness : WEAKNESSES) if (stack.is(weakness.items())) return weakness;
        return null;
    }

    public static int wearPerHit(ItemStack stack, Weakness weakness, float factor, RandomSource random) {
        int hits = Mth.nextInt(random, weakness.minHits(), weakness.maxHits());
        return Math.max(1, Mth.ceil(stack.getMaxDamage() * factor / hits));
    }

    private static boolean corrode(LivingEntity bearer, EquipmentSlot slot, float factor) {
        ItemStack stack = bearer.getItemBySlot(slot);
        Weakness weakness = weaknessOf(stack);
        if (weakness == null || factor <= 0f || bearer.hasInfiniteMaterials()) return false;

        int worn = stack.getDamageValue() + wearPerHit(stack, weakness, factor, bearer.getRandom());
        if (worn < stack.getMaxDamage()) {
            stack.setDamageValue(worn);
            return true;
        }
        Item broken = stack.getItem();
        stack.shrink(1);
        bearer.onEquippedItemBroken(broken, slot);
        return true;
    }

    private static void playCorrosion(ServerLevel level, Vec3 at, LivingEntity bearer) {
        level.playSound(null, at.x, at.y, at.z, SoundEvents.GENERIC_EXTINGUISH_FIRE, bearer.getSoundSource(), 0.25f, 1.7f + bearer.getRandom().nextFloat() * 0.3f);
        level.sendParticles(ParticleTypes.SMOKE, at.x, at.y, at.z, 6, 0.25, 0.3, 0.25, 0.01);
    }
}
