package net.tiew.operationWild.client.pose;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.player.Player;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import net.tiew.operationWild.item.custom.DoubleMantisBladeItem;
import org.joml.Quaternionf;

import static net.tiew.operationWild.client.pose.OWPoseMath.add;
import static net.tiew.operationWild.client.pose.OWPoseMath.blend;
import static net.tiew.operationWild.client.pose.OWPoseMath.euler;
import static net.tiew.operationWild.client.pose.OWPoseMath.inBodyFrame;
import static net.tiew.operationWild.client.pose.OWPoseMath.smoothStep;

@OnlyIn(Dist.CLIENT)
public final class OWMantisLeapPose extends OWPlayerPose<OWMantisLeapPose.LeapData> {

    public static final OWMantisLeapPose INSTANCE = new OWMantisLeapPose();

    private static final int LEAP_TICKS = 10;
    private static final int LANDING_GRACE = 3;
    private static final float WINDUP_TICKS = 6f;
    private static final float STALK_LEAN = 20f;
    private static final float LEAP_LEAN = 62f;
    private static final float SPIN_END = 0.75f;
    private static final float STALK_ROLL = 24f;
    private static final float HAND_X = 0.56f;
    private static final float HAND_Y = -0.52f;
    private static final float HAND_Z = -0.72f;

    private OWMantisLeapPose() {}

    static final class LeapData {
        HumanoidArm arm = HumanoidArm.RIGHT;
        boolean stalking;
        int charge;
        int age = -1;

        float progress(float partialTick) {
            return age < 0 ? -1f : Mth.clamp((age + partialTick) / LEAP_TICKS, 0f, 1f);
        }

        float windup(float partialTick) {
            return smoothStep((charge - 1 + partialTick) / WINDUP_TICKS);
        }

        boolean full() {
            return charge >= DoubleMantisBladeItem.FULL_CHARGE_TICKS;
        }
    }

    @Override
    protected LeapData createData(Player player) {
        return new LeapData();
    }

    @Override
    protected boolean tick(Player player, LeapData data, OWPlayerPoseState state) {
        boolean stalking = DoubleMantisBladeItem.isStalking(player);
        if (stalking) {
            if (!data.stalking) data.charge = 0;
            data.charge++;
            data.arm = player.getMainArm();
            data.age = -1;
        } else if (data.stalking && data.charge >= DoubleMantisBladeItem.MIN_CHARGE_TICKS
                && player.getMainHandItem().getItem() instanceof DoubleMantisBladeItem) {
            data.age = 0;
        } else if (data.age >= 0) {
            data.age++;
            boolean struck = player.swinging && data.age > 1;
            if (struck || data.age >= LEAP_TICKS || data.age >= LANDING_GRACE && player.onGround()) data.age = -1;
        }
        data.stalking = stalking;
        return stalking || data.age >= 0;
    }

    @Override
    protected float blendIn() {
        return 1f;
    }

    @Override
    protected float blendOut() {
        return 0.25f;
    }

    @Override
    protected void pose(PlayerModel<?> model, Player player, LeapData data, float weight, float partialTick) {
        float progress = data.progress(partialTick);
        if (progress < 0f) {
            if (!data.stalking) return;
            float wind = weight * data.windup(partialTick);
            float tremble = data.full() ? Mth.sin((player.tickCount + partialTick) * 2.4f) * 0.025f : 0f;
            blend(model.rightArm, wind, -1.75f + tremble, -0.35f, 0.25f);
            blend(model.leftArm, wind, -1.75f - tremble, 0.35f, -0.25f);
            add(model.head, wind, -STALK_LEAN * Mth.DEG_TO_RAD, 0f, 0f);
            blend(model.rightLeg, wind, 0.35f, 0f, 0.08f);
            blend(model.leftLeg, wind, -0.65f, 0f, -0.08f);
            return;
        }
        float close = smoothStep((progress - 0.35f) / 0.5f);
        blend(model.rightArm, weight, Mth.lerp(close, -2.5f, -2.9f), 0f, Mth.lerp(close, 1.15f, -0.2f));
        blend(model.leftArm, weight, Mth.lerp(close, -2.5f, -2.9f), 0f, Mth.lerp(close, -1.15f, 0.2f));
        add(model.head, weight, -0.7f, 0f, 0f);
        blend(model.rightLeg, weight, 0.25f, 0f, 0.1f);
        blend(model.leftLeg, weight, 0.05f, 0f, -0.1f);
    }

    @Override
    protected void body(PoseStack poseStack, Player player, LeapData data, float weight, float partialTick, float bodyYaw) {
        float progress = data.progress(partialTick);
        if (progress < 0f) {
            if (!data.stalking) return;
            float wind = weight * data.windup(partialTick);
            inBodyFrame(poseStack, bodyYaw, 0f, 0f, 0f, euler(STALK_LEAN * wind, 0f, 0f), 0f, -0.04f * wind, -0.1f * wind);
            return;
        }
        float rise = smoothStep(progress / 0.25f);
        float spin = smoothStep(progress / SPIN_END) * 360f;
        Quaternionf rotation = Axis.XP.rotationDegrees(Mth.lerp(rise, STALK_LEAN, LEAP_LEAN) * weight);
        rotation.mul(Axis.YP.rotationDegrees(data.arm == HumanoidArm.RIGHT ? spin : -spin));
        inBodyFrame(poseStack, bodyYaw, 0f, 0.9f, 0f, rotation, 0f, 0f, 0f);
    }

    void firstPerson(PoseStack poseStack, LeapData data, InteractionHand hand, float partialTick) {
        if (hand != InteractionHand.MAIN_HAND) return;
        int side = data.arm == HumanoidArm.RIGHT ? 1 : -1;
        float progress = data.progress(partialTick);

        float x;
        float y;
        float z;
        float pitch;
        float roll;
        if (progress < 0f) {
            if (!data.stalking) return;
            float wind = data.windup(partialTick);
            float tremble = data.full() ? Mth.sin((data.charge + partialTick) * 2.4f) * 0.005f : 0f;
            x = 0.06f * side * wind + tremble;
            y = 0.05f * wind;
            z = 0.14f * wind;
            pitch = 8f * wind;
            roll = -STALK_ROLL * side * wind;
        } else {
            float out = smoothStep(progress / 0.3f);
            float back = smoothStep((progress - 0.7f) / 0.3f);
            float held = out * (1f - back);
            x = 0.06f * side * (1f - out) - 0.36f * side * held;
            y = 0.05f * (1f - out) + 0.12f * held;
            z = 0.14f * (1f - out) - 0.2f * held;
            pitch = 8f * (1f - out) - 18f * held;
            roll = (-STALK_ROLL * (1f - out) - 320f * smoothStep(progress / 0.8f) - 2f * held) * side;
            if (progress > 0.8f) roll = Mth.lerp(smoothStep((progress - 0.8f) / 0.2f), roll, -360f * side);
        }

        poseStack.translate(x, y, z);
        poseStack.translate(side * HAND_X, HAND_Y, HAND_Z);
        poseStack.mulPose(Axis.XP.rotationDegrees(pitch));
        poseStack.mulPose(Axis.ZP.rotationDegrees(roll));
        poseStack.translate(side * -HAND_X, -HAND_Y, -HAND_Z);
    }
}
