package net.tiew.operationWild.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.RenderHandEvent;
import net.tiew.operationWild.OperationWild;
import net.tiew.operationWild.item.custom.DoubleMantisBladeItem;
import org.joml.Matrix4f;

import java.util.HashMap;
import java.util.Map;

@OnlyIn(Dist.CLIENT)
@EventBusSubscriber(modid = OperationWild.MOD_ID, bus = EventBusSubscriber.Bus.GAME, value = Dist.CLIENT)
public final class MantisBladeFlip {

    private static final float STRIKE_TICKS = 5f;
    private static final float FLIP_TICKS = 7f;
    private static final float HALF_TURN = 180f;
    private static final int LIFT_TICKS = 14;
    private static final float HAND_DIP = 0.6f;

    private static final Map<Integer, Flip> FLIPS = new HashMap<>();

    private MantisBladeFlip() {}

    private static final class Flip {
        float from;
        float target;
        int age = LIFT_TICKS;
        int lastSwing;
        boolean swinging;

        float angle(float partialTick) {
            float t = Mth.clamp((age + partialTick - STRIKE_TICKS) / FLIP_TICKS, 0f, 1f);
            return Mth.lerp(t * t * (3f - 2f * t), from, target);
        }
    }

    @SubscribeEvent
    public static void onClientTick(ClientTickEvent.Post event) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null) {
            FLIPS.clear();
            return;
        }
        if (mc.isPaused()) return;

        FLIPS.keySet().removeIf(id -> !(mc.level.getEntity(id) instanceof Player player) || !holdsBlade(player));
        for (Player player : mc.level.players()) {
            if (holdsBlade(player)) tick(player, FLIPS.computeIfAbsent(player.getId(), id -> new Flip()));
        }
    }

    private static void tick(Player player, Flip flip) {
        boolean swinging = player.swinging && player.swingingArm == InteractionHand.MAIN_HAND;
        if (flip.age < LIFT_TICKS) flip.age++;
        if (swinging && (!flip.swinging || player.swingTime < flip.lastSwing)) {
            float turns = Mth.floor(flip.target / 360f) * 360f;
            flip.from = flip.angle(0f) - turns;
            flip.target = flip.target - turns + HALF_TURN;
            flip.age = 0;
        }
        flip.swinging = swinging;
        flip.lastSwing = player.swingTime;
    }

    private static boolean holdsBlade(Player player) {
        return player.getMainHandItem().getItem() instanceof DoubleMantisBladeItem;
    }

    @SubscribeEvent
    public static void onRenderHand(RenderHandEvent event) {
        Player player = Minecraft.getInstance().player;
        if (player == null || event.getHand() != InteractionHand.MAIN_HAND || !(event.getItemStack().getItem() instanceof DoubleMantisBladeItem)) return;
        Flip flip = FLIPS.get(player.getId());
        if (flip == null || flip.age >= LIFT_TICKS) return;
        float hold = 1f - Mth.clamp((flip.age + event.getPartialTick() - LIFT_TICKS + 3f) / 3f, 0f, 1f);
        event.getPoseStack().translate(0f, event.getEquipProgress() * HAND_DIP * hold, 0f);
    }

    public static boolean push(LivingEntity holder, ItemStack stack, ItemDisplayContext context, boolean leftHand, PoseStack poseStack) {
        if (!(holder instanceof Player) || !(stack.getItem() instanceof DoubleMantisBladeItem) || holder.getMainHandItem() != stack) return false;
        Flip flip = FLIPS.get(holder.getId());
        if (flip == null) return false;
        float angle = flip.angle(Minecraft.getInstance().getTimer().getGameTimeDeltaPartialTick(true));
        if (angle % 360f == 0f) return false;

        PoseStack display = new PoseStack();
        Minecraft.getInstance().getItemRenderer().getModel(stack, holder.level(), holder, 0).applyTransform(context, display, leftHand);
        Matrix4f placed = new Matrix4f(display.last().pose());
        poseStack.pushPose();
        poseStack.mulPose(placed);
        poseStack.mulPose(Axis.ZP.rotationDegrees(angle));
        poseStack.mulPose(placed.invert(new Matrix4f()));
        return true;
    }
}
