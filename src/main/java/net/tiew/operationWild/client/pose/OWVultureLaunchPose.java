package net.tiew.operationWild.client.pose;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.entity.player.PlayerRenderer;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.player.Player;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import net.neoforged.neoforge.client.event.RenderHandEvent;
import net.tiew.operationWild.entity.animals.flying.VultureEntity;

import static net.tiew.operationWild.client.pose.OWPoseMath.add;
import static net.tiew.operationWild.client.pose.OWPoseMath.blend;
import static net.tiew.operationWild.client.pose.OWPoseMath.euler;
import static net.tiew.operationWild.client.pose.OWPoseMath.inBodyFrame;
import static net.tiew.operationWild.client.pose.OWPoseMath.smoothStep;

@OnlyIn(Dist.CLIENT)
public final class OWVultureLaunchPose extends OWPlayerPose<OWVultureLaunchPose.LaunchData> {

    public static final OWVultureLaunchPose INSTANCE = new OWVultureLaunchPose();

    private static final int LAUNCH_TICKS = 24;
    private static final float WINDUP_TICKS = 3f;
    private static final float THROW_TICKS = 4f;
    private static final float HOLD_TICKS = 13f;

    private static final float COILED_PITCH = 0.75f;
    private static final float COILED_INWARD = 0.35f;
    private static final float THROWN_PITCH = -2.75f;
    private static final float THROWN_OUTWARD = 0.12f;
    private static final float OVERSHOOT = 0.22f;

    private static final float FP_WINDUP_TICKS = 2f;
    private static final float FP_THROW_TICKS = 4f;
    private static final float FP_DIP = 0.12f;
    private static final float FP_LIFT = 0.5f;
    private static final float FP_REACH = 0.22f;
    private static final float FP_TILT = 26f;
    private static final float FP_TO_CENTER = 0.22f;
    private static final float FP_HIDDEN = 0.55f;
    private static final float FP_HAND_X = 0.56f;
    private static final float FP_HAND_Y = -0.52f;
    private static final float FP_HAND_Z = -0.72f;

    private OWVultureLaunchPose() {}

    static final class LaunchData {
        int age = -1;
        boolean launching;

        float time(float partialTick) {
            return age < 0 ? -1f : Math.min(age + partialTick, LAUNCH_TICKS);
        }
    }

    @Override
    protected LaunchData createData(Player player) {
        return new LaunchData();
    }

    @Override
    protected boolean tick(Player player, LaunchData data, OWPlayerPoseState state) {
        boolean launching = false;
        for (Entity passenger : player.getPassengers()) {
            if (passenger instanceof VultureEntity vulture && vulture.isLaunching()) launching = true;
        }
        if (launching && !data.launching) data.age = 0;
        else if (data.age >= 0 && ++data.age >= LAUNCH_TICKS) data.age = -1;
        data.launching = launching;
        return data.age >= 0;
    }

    @Override
    protected float blendIn() {
        return 1f;
    }

    private static float coil(float time) {
        return smoothStep(time / WINDUP_TICKS);
    }

    private static float thrown(float time) {
        return smoothStep((time - WINDUP_TICKS) / THROW_TICKS);
    }

    private static float recover(float time) {
        return smoothStep((time - HOLD_TICKS) / (LAUNCH_TICKS - HOLD_TICKS));
    }

    @Override
    protected void pose(PlayerModel<?> model, Player player, LaunchData data, float weight, float partialTick) {
        float time = data.time(partialTick);
        if (time < 0f) return;

        float coil = coil(time);
        float thrown = thrown(time);
        float strength = weight * coil * (1f - recover(time));
        float overshoot = Mth.sin(Mth.clamp((time - WINDUP_TICKS - THROW_TICKS * 0.6f) / 6f, 0f, 1f) * Mth.PI) * OVERSHOOT;

        blend(model.leftArm, strength, Mth.lerp(thrown, COILED_PITCH, THROWN_PITCH) - overshoot,
                Mth.lerp(thrown, COILED_INWARD, -0.1f), Mth.lerp(thrown, -0.35f, -THROWN_OUTWARD));
        blend(model.rightArm, strength, Mth.lerp(thrown, -0.55f, 0.7f), Mth.lerp(thrown, -0.25f, 0f), Mth.lerp(thrown, 0.1f, 0.3f));
        add(model.head, strength, Mth.lerp(thrown, 0.12f, -0.22f), Mth.lerp(thrown, -0.18f, 0f), 0f);
        add(model.leftLeg, strength, Mth.lerp(thrown, -0.12f, 0.38f), 0f, 0f);
        add(model.rightLeg, strength, Mth.lerp(thrown, 0.12f, -0.34f), 0f, 0f);
    }

    @Override
    protected void body(PoseStack poseStack, Player player, LaunchData data, float weight, float partialTick, float bodyYaw) {
        float time = data.time(partialTick);
        if (time < 0f) return;

        float thrown = thrown(time);
        float strength = weight * thrown * (1f - recover(time));
        inBodyFrame(poseStack, bodyYaw, 0f, 0f, 0f, euler(9f * strength, -14f * strength, 0f), 0f, 0f, 0f);
    }

    void firstPerson(RenderHandEvent event, AbstractClientPlayer player, LaunchData data) {
        float time = data.time(event.getPartialTick());
        boolean mainHand = player.getMainArm() == HumanoidArm.LEFT;
        InteractionHand throwing = mainHand ? InteractionHand.MAIN_HAND : InteractionHand.OFF_HAND;
        if (time < 0f || event.getHand() != throwing) return;

        float raised = smoothStep((time - FP_WINDUP_TICKS) / FP_THROW_TICKS);
        float shown = smoothStep(time / FP_WINDUP_TICKS);
        float dip = shown * (1f - raised);
        float lift = raised * (1f - recover(time));
        boolean bareOffHand = !mainHand && event.getItemStack().isEmpty() && !player.isInvisible();

        PoseStack poseStack = event.getPoseStack();
        if (!bareOffHand) {
            applyFirstPerson(poseStack, lift, dip, 0f);
            return;
        }
        poseStack.pushPose();
        applyFirstPerson(poseStack, lift, dip, FP_HIDDEN * (1f - shown));
        renderBareArm(poseStack, event, player);
        poseStack.popPose();
    }

    private static void applyFirstPerson(PoseStack poseStack, float lift, float dip, float hidden) {
        poseStack.translate(FP_TO_CENTER * lift, FP_LIFT * lift - FP_DIP * dip - hidden, -FP_REACH * lift + 0.08f * dip);
        poseStack.translate(-FP_HAND_X, FP_HAND_Y, FP_HAND_Z);
        poseStack.mulPose(Axis.XP.rotationDegrees(FP_TILT * (lift - 0.5f * dip)));
        poseStack.translate(FP_HAND_X, -FP_HAND_Y, -FP_HAND_Z);
    }

    private static void renderBareArm(PoseStack poseStack, RenderHandEvent event, AbstractClientPlayer player) {
        if (!(Minecraft.getInstance().getEntityRenderDispatcher().getRenderer(player) instanceof PlayerRenderer renderer)) return;
        poseStack.translate(-0.64f, -0.6f, -0.72f);
        poseStack.mulPose(Axis.YP.rotationDegrees(-45f));
        poseStack.translate(1f, 3.6f, 3.5f);
        poseStack.mulPose(Axis.ZP.rotationDegrees(-120f));
        poseStack.mulPose(Axis.XP.rotationDegrees(200f));
        poseStack.mulPose(Axis.YP.rotationDegrees(135f));
        poseStack.translate(-5.6f, 0f, 0f);
        renderer.renderLeftHand(poseStack, event.getMultiBufferSource(), event.getPackedLight(), player);
    }
}
