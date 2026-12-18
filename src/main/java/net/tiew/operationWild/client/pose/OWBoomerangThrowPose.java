package net.tiew.operationWild.client.pose;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.player.Player;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import net.tiew.operationWild.item.custom.PrimitiveBoomerangItem;

import static net.tiew.operationWild.client.pose.OWPoseMath.add;
import static net.tiew.operationWild.client.pose.OWPoseMath.blend;
import static net.tiew.operationWild.client.pose.OWPoseMath.euler;
import static net.tiew.operationWild.client.pose.OWPoseMath.inBodyFrame;
import static net.tiew.operationWild.client.pose.OWPoseMath.smoothStep;

@OnlyIn(Dist.CLIENT)
public final class OWBoomerangThrowPose extends OWPlayerPose<OWBoomerangThrowPose.ThrowData> {

    public static final OWBoomerangThrowPose INSTANCE = new OWBoomerangThrowPose();

    private static final int THROW_TICKS = 12;
    private static final float WINDUP_TICKS = 5f;
    private static final float WHIP_END = 0.3f;
    private static final float RECOVER_START = 0.5f;

    private static final float ARM_PITCH_WOUND = -1.55f;
    private static final float ARM_YAW_WOUND = 1.45f;
    private static final float ARM_PITCH_RELEASED = -1.25f;
    private static final float ARM_YAW_RELEASED = -0.75f;
    private static final float ARM_ROLL_WOUND = 0.25f;
    private static final float TWIST_WOUND = -24f;
    private static final float TWIST_RELEASED = 18f;
    private static final float LEAN_RELEASED = 10f;
    private static final float TREMBLE = 0.03f;

    private static final float FP_BACK = 0.16f;
    private static final float FP_OUT = 0.1f;
    private static final float FP_LIFT = 0.06f;
    private static final float FP_YAW_WOUND = 28f;
    private static final float FP_SWEEP = 0.42f;
    private static final float FP_REACH = 0.22f;
    private static final float FP_YAW_RELEASED = -34f;
    private static final float FP_PUNCH_END = 0.3f;
    private static final float FP_RETURN_START = 0.45f;
    private static final float FP_HAND_X = 0.56f;
    private static final float FP_HAND_Y = -0.52f;
    private static final float FP_HAND_Z = -0.72f;

    private OWBoomerangThrowPose() {}

    static final class ThrowData {
        HumanoidArm arm = HumanoidArm.RIGHT;
        InteractionHand hand = InteractionHand.MAIN_HAND;
        boolean charging;
        int charge;
        int age = -1;

        float progress(float partialTick) {
            return age < 0 ? -1f : Mth.clamp((age + partialTick) / THROW_TICKS, 0f, 1f);
        }

        float windup(float partialTick) {
            return smoothStep((charge - 1 + partialTick) / WINDUP_TICKS);
        }

        boolean full() {
            return charge >= PrimitiveBoomerangItem.FULL_CHARGE_TICKS;
        }
    }

    @Override
    protected ThrowData createData(Player player) {
        return new ThrowData();
    }

    @Override
    protected boolean tick(Player player, ThrowData data, OWPlayerPoseState state) {
        boolean charging = player.isUsingItem() && player.getUseItem().getItem() instanceof PrimitiveBoomerangItem;
        if (charging) {
            if (!data.charging) data.charge = 0;
            data.charge++;
            data.hand = player.getUsedItemHand();
            data.arm = data.hand == InteractionHand.MAIN_HAND ? player.getMainArm() : player.getMainArm().getOpposite();
            data.age = -1;
        } else if (data.charging && data.charge >= PrimitiveBoomerangItem.MIN_CHARGE_TICKS) {
            data.age = 0;
        } else if (data.age >= 0) {
            data.age++;
            if (data.age >= THROW_TICKS) data.age = -1;
        }
        data.charging = charging;
        return charging || data.age >= 0;
    }

    @Override
    protected float blendIn() {
        return 1f;
    }

    @Override
    protected void pose(PlayerModel<?> model, Player player, ThrowData data, float weight, float partialTick) {
        int side = data.arm == HumanoidArm.RIGHT ? 1 : -1;
        ModelPart throwing = data.arm == HumanoidArm.RIGHT ? model.rightArm : model.leftArm;
        ModelPart other = data.arm == HumanoidArm.RIGHT ? model.leftArm : model.rightArm;
        ModelPart throwingLeg = data.arm == HumanoidArm.RIGHT ? model.rightLeg : model.leftLeg;
        ModelPart otherLeg = data.arm == HumanoidArm.RIGHT ? model.leftLeg : model.rightLeg;

        float progress = data.progress(partialTick);
        if (progress < 0f) {
            if (!data.charging) return;
            float wind = weight * data.windup(partialTick);
            float tremble = data.full() ? Mth.sin((player.tickCount + partialTick) * 2.4f) * TREMBLE : 0f;
            blend(throwing, wind, ARM_PITCH_WOUND + tremble, ARM_YAW_WOUND * side, ARM_ROLL_WOUND * side);
            blend(other, wind, -1.0f, -0.45f * side, 0.1f * side);
            add(model.head, wind, 0f, TWIST_WOUND * Mth.DEG_TO_RAD * side, 0f);
            add(throwingLeg, wind, 0.28f, 0f, 0.05f * side);
            add(otherLeg, wind, -0.3f, 0f, -0.05f * side);
            return;
        }

        float whip = smoothStep(progress / WHIP_END);
        float recover = smoothStep((progress - RECOVER_START) / (1f - RECOVER_START));
        float follow = Mth.sin(Mth.clamp((progress - 0.2f) / 0.4f, 0f, 1f) * Mth.PI);
        float strength = weight * (1f - recover);
        float twist = Mth.lerp(whip, TWIST_WOUND, TWIST_RELEASED);

        blend(throwing, strength, Mth.lerp(whip, ARM_PITCH_WOUND, ARM_PITCH_RELEASED) + 0.2f * follow,
                Mth.lerp(whip, ARM_YAW_WOUND, ARM_YAW_RELEASED) * side, Mth.lerp(whip, ARM_ROLL_WOUND, -0.1f) * side);
        blend(other, strength, Mth.lerp(whip, -1.0f, 0.35f), Mth.lerp(whip, -0.45f, 0.2f) * side, Mth.lerp(whip, 0.1f, -0.25f) * side);
        add(model.head, strength, 0.12f * follow, twist * Mth.DEG_TO_RAD * side, 0f);
        add(throwingLeg, strength, Mth.lerp(whip, 0.28f, -0.1f), 0f, 0f);
        add(otherLeg, strength, Mth.lerp(whip, -0.3f, 0.2f), 0f, 0f);
    }

    @Override
    protected void body(PoseStack poseStack, Player player, ThrowData data, float weight, float partialTick, float bodyYaw) {
        int side = data.arm == HumanoidArm.RIGHT ? 1 : -1;
        float progress = data.progress(partialTick);
        float twist;
        float lean;
        if (progress < 0f) {
            if (!data.charging) return;
            float wind = weight * data.windup(partialTick);
            twist = TWIST_WOUND * wind;
            lean = -4f * wind;
        } else {
            float whip = smoothStep(progress / WHIP_END);
            float recover = smoothStep((progress - RECOVER_START) / (1f - RECOVER_START));
            float strength = weight * (1f - recover);
            twist = Mth.lerp(whip, TWIST_WOUND, TWIST_RELEASED) * strength;
            lean = Mth.lerp(whip, -4f, LEAN_RELEASED) * strength;
        }
        inBodyFrame(poseStack, bodyYaw, 0f, 0f, 0f, euler(lean, twist * side, 0f), 0f, 0f, 0f);
    }

    void firstPerson(PoseStack poseStack, ThrowData data, InteractionHand hand, float partialTick) {
        if (hand != data.hand) return;
        int side = data.arm == HumanoidArm.RIGHT ? 1 : -1;
        float progress = data.progress(partialTick);

        float x;
        float y;
        float z;
        float yaw;
        if (progress < 0f) {
            if (!data.charging) return;
            float wind = data.windup(partialTick);
            float tremble = data.full() ? Mth.sin((data.charge + partialTick) * 2.4f) * 0.006f : 0f;
            x = FP_OUT * side * wind + tremble;
            y = FP_LIFT * wind;
            z = FP_BACK * wind;
            yaw = FP_YAW_WOUND * side * wind;
        } else {
            float out = smoothStep(progress / FP_PUNCH_END);
            float back = smoothStep((progress - FP_RETURN_START) / (1f - FP_RETURN_START));
            float sweep = out * (1f - back);
            float wound = 1f - out;
            x = (FP_OUT * wound - FP_SWEEP * sweep) * side;
            y = FP_LIFT * wound - 0.04f * sweep;
            z = FP_BACK * wound - FP_REACH * sweep;
            yaw = (FP_YAW_WOUND * wound + FP_YAW_RELEASED * sweep) * side;
        }

        poseStack.translate(x, y, z);
        poseStack.translate(side * FP_HAND_X, FP_HAND_Y, FP_HAND_Z);
        poseStack.mulPose(Axis.YP.rotationDegrees(yaw));
        poseStack.translate(side * -FP_HAND_X, -FP_HAND_Y, -FP_HAND_Z);
    }
}
