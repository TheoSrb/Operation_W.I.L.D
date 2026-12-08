package net.tiew.operationWild.client.pose;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.player.Player;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import net.tiew.operationWild.entity.animals.terrestrial.MoleEntity;
import net.tiew.operationWild.entity.attacks.OWAttackLogic;
import net.tiew.operationWild.entity.attacks.OWAttacksConstants;

import static net.tiew.operationWild.client.pose.OWPoseMath.add;
import static net.tiew.operationWild.client.pose.OWPoseMath.blend;
import static net.tiew.operationWild.client.pose.OWPoseMath.euler;
import static net.tiew.operationWild.client.pose.OWPoseMath.inBodyFrame;
import static net.tiew.operationWild.client.pose.OWPoseMath.smoothStep;

@OnlyIn(Dist.CLIENT)
public final class OWMoleTossPose extends OWPlayerPose<OWMoleTossPose.TossData> {

    public static final OWMoleTossPose INSTANCE = new OWMoleTossPose();

    private static final int THROW_TICKS = 15;
    private static final float GRAB_TICKS = 3f;
    private static final float WHIP_END = 0.26f;
    private static final float RECOVER_START = 0.48f;
    private static final long RELEASE_WINDOW_MS = 200L;

    private static final float GRAB_PITCH = -2.35f;
    private static final float WOUND_PITCH = -3.05f;
    private static final float WOUND_YAW = -0.32f;
    private static final float WOUND_ROLL = 0.18f;
    private static final float RELEASED_PITCH = -0.45f;
    private static final float TREMBLE = 0.035f;

    private static final float FP_LIFT = 0.24f;
    private static final float FP_PULL = 0.16f;
    private static final float FP_OUT = 0.05f;
    private static final float FP_TILT_BACK = 32f;
    private static final float FP_PUNCH_END = 0.26f;
    private static final float FP_RETURN_START = 0.45f;
    private static final float FP_REACH = 0.36f;
    private static final float FP_TO_CENTER = 0.14f;
    private static final float FP_ARC = 0.07f;
    private static final float FP_DROP = 0.07f;
    private static final float FP_TILT = 18f;
    private static final float FP_HAND_X = 0.56f;
    private static final float FP_HAND_Y = -0.52f;
    private static final float FP_HAND_Z = -0.72f;

    private OWMoleTossPose() {}

    static final class TossData {
        int moleId = -1;
        boolean charging;
        int chargeTicks;
        int age = -1;
        float heldAtRelease;
        float lastHold;

        float progress(float partialTick) {
            return age < 0 ? -1f : Mth.clamp((age + partialTick) / THROW_TICKS, 0f, 1f);
        }
    }

    @Override
    protected TossData createData(Player player) {
        return new TossData();
    }

    @Override
    protected boolean tick(Player player, TossData data, OWPlayerPoseState state) {
        MoleEntity mole = trackedMole(player, data);
        boolean local = player == Minecraft.getInstance().player;
        boolean charging = mole != null && mole.getVehicle() == player
                && (local ? OWAttackLogic.isMoleTossCharging() && OWAttackLogic.moleTossEntityId() == mole.getId() : mole.isTossCharging());

        if (charging) {
            if (!data.charging) data.chargeTicks = 0;
            data.chargeTicks++;
            data.age = -1;
            data.lastHold = hold(player, data, 1f);
        } else if (data.charging && thrown(local, mole)) {
            data.age = 0;
            data.heldAtRelease = data.lastHold;
        } else if (data.age >= 0 && ++data.age >= THROW_TICKS) {
            data.age = -1;
        }
        data.charging = charging;
        return charging || data.age >= 0;
    }

    private static MoleEntity trackedMole(Player player, TossData data) {
        for (Entity passenger : player.getPassengers()) {
            if (passenger instanceof MoleEntity mole) {
                data.moleId = mole.getId();
                return mole;
            }
        }
        return data.moleId >= 0 && player.level().getEntity(data.moleId) instanceof MoleEntity mole ? mole : null;
    }

    private static boolean thrown(boolean local, MoleEntity mole) {
        if (local) return System.currentTimeMillis() - OWAttackLogic.moleTossReleaseMs() < RELEASE_WINDOW_MS;
        return mole != null && mole.isTossing();
    }

    private static float hold(Player player, TossData data, float partialTick) {
        if (player == Minecraft.getInstance().player && OWAttackLogic.isMoleTossCharging()) return OWAttackLogic.moleTossHoldProgress();
        return Mth.clamp((data.chargeTicks - 1 + partialTick) * 50f / OWAttacksConstants.Mole.TOSS_CHARGE_MAX_MS, 0f, 1f);
    }

    @Override
    protected float blendIn() {
        return 1f;
    }

    @Override
    protected float blendOut() {
        return 0.2f;
    }

    @Override
    protected void pose(PlayerModel<?> model, Player player, TossData data, float weight, float partialTick) {
        float progress = data.progress(partialTick);
        if (progress < 0f) {
            if (!data.charging) return;
            float grab = smoothStep((data.chargeTicks - 1 + partialTick) / GRAB_TICKS);
            float pull = smoothStep(hold(player, data, partialTick));
            float tremble = pull >= 0.999f ? Mth.sin((player.tickCount + partialTick) * 2.6f) * TREMBLE : 0f;
            blend(model.rightArm, weight * grab, Mth.lerp(pull, GRAB_PITCH, WOUND_PITCH) + tremble, WOUND_YAW * pull, WOUND_ROLL * pull);
            add(model.leftArm, weight * grab * pull, -0.55f, 0.15f, -0.12f);
            add(model.head, weight * grab, -0.06f * pull, 0f, 0f);
            add(model.rightLeg, weight * grab * pull, 0.22f, 0f, 0f);
            add(model.leftLeg, weight * grab * pull, -0.18f, 0f, 0f);
            return;
        }

        float whip = smoothStep(progress / WHIP_END);
        float recover = smoothStep((progress - RECOVER_START) / (1f - RECOVER_START));
        float follow = Mth.sin(Mth.clamp((progress - 0.18f) / 0.4f, 0f, 1f) * Mth.PI);
        float strength = weight * (1f - recover);
        float wound = Mth.lerp(data.heldAtRelease, GRAB_PITCH, WOUND_PITCH);

        blend(model.rightArm, strength, Mth.lerp(whip, wound, RELEASED_PITCH) + 0.32f * follow, Mth.lerp(whip, WOUND_YAW, 0.3f),
                Mth.lerp(whip, WOUND_ROLL, -0.08f));
        blend(model.leftArm, strength, 0.5f * whip, -0.12f * whip, 0.28f * whip);
        add(model.rightLeg, strength, -0.3f * whip, 0f, 0f);
        add(model.leftLeg, strength, 0.32f * whip, 0f, 0f);
        add(model.head, strength, 0.14f * whip, 0f, 0f);
    }

    @Override
    protected void body(PoseStack poseStack, Player player, TossData data, float weight, float partialTick, float bodyYaw) {
        float progress = data.progress(partialTick);
        if (progress < 0f) {
            if (!data.charging) return;
            float grab = smoothStep((data.chargeTicks - 1 + partialTick) / GRAB_TICKS);
            float pull = weight * grab * smoothStep(hold(player, data, partialTick));
            inBodyFrame(poseStack, bodyYaw, 0f, 0f, 0f, euler(-5f * pull, -13f * pull, 0f), 0f, 0f, 0f);
            return;
        }

        float whip = smoothStep(progress / WHIP_END);
        float recover = smoothStep((progress - RECOVER_START) / (1f - RECOVER_START));
        float held = data.heldAtRelease * (1f - whip);
        float strength = weight * whip * (1f - recover);
        inBodyFrame(poseStack, bodyYaw, 0f, 0f, 0f,
                euler(13f * strength - 5f * held * weight, 15f * strength - 13f * held * weight, 0f), 0f, 0f, 0f);
    }

    void firstPerson(PoseStack poseStack, Player player, TossData data, InteractionHand hand, float partialTick) {
        InteractionHand throwing = player.getMainArm() == HumanoidArm.RIGHT ? InteractionHand.MAIN_HAND : InteractionHand.OFF_HAND;
        if (hand != throwing) return;

        float progress = data.progress(partialTick);
        float wound;
        float thrust = 0f;
        float arc = 0f;
        if (progress < 0f) {
            if (!data.charging) return;
            float grab = smoothStep((data.chargeTicks - 1 + partialTick) / GRAB_TICKS);
            wound = grab * (0.45f + 0.55f * smoothStep(hold(player, data, partialTick)));
        } else {
            float out = smoothStep(progress / FP_PUNCH_END);
            float back = smoothStep((progress - FP_RETURN_START) / (1f - FP_RETURN_START));
            wound = (0.45f + 0.55f * data.heldAtRelease) * (1f - out);
            thrust = out * (1f - back);
            arc = Mth.sin(thrust * Mth.PI) * (1f - back);
        }
        float tremble = wound > 0.99f ? Mth.sin((player.tickCount + partialTick) * 2.6f) * 0.006f : 0f;

        poseStack.translate(FP_OUT * wound - FP_TO_CENTER * thrust, FP_LIFT * wound + tremble + FP_ARC * arc - FP_DROP * thrust,
                FP_PULL * wound - FP_REACH * thrust);
        poseStack.translate(FP_HAND_X, FP_HAND_Y, FP_HAND_Z);
        poseStack.mulPose(Axis.XP.rotationDegrees(FP_TILT_BACK * wound - FP_TILT * thrust));
        poseStack.translate(-FP_HAND_X, -FP_HAND_Y, -FP_HAND_Z);
    }
}
