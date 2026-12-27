package net.tiew.operationWild.client.pose;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import net.tiew.operationWild.item.custom.CrabClawWrenchItem;
import org.joml.Matrix4f;
import org.joml.Quaternionf;
import org.joml.Vector3f;

import static net.tiew.operationWild.client.pose.OWPoseMath.blend;
import static net.tiew.operationWild.client.pose.OWPoseMath.euler;
import static net.tiew.operationWild.client.pose.OWPoseMath.inBodyFrame;
import static net.tiew.operationWild.client.pose.OWPoseMath.rad;

@OnlyIn(Dist.CLIENT)
public final class OWWrenchPose extends OWPlayerPose<OWWrenchPose.WrenchData> {

    public static final OWWrenchPose INSTANCE = new OWWrenchPose();

    private static final Vector3f JAW = new Vector3f(0.16f, 0.16f, 0f);
    private static final Vector3f GRIP = new Vector3f(-0.22f, -0.22f, 0f);
    private static final float HANDLE_ANGLE = rad(-135f);

    private static final float SHOULDER_X = 5f;
    private static final float SHOULDER_Y = 2f;
    private static final float ARM_LENGTH = 10f;
    private static final float HANDLE_REACH = 7.3f;
    private static final float BOLT_Y = 1f;
    private static final float HELD_SCALE = 0.85f;
    private static final float ARM_SWEEP_START = rad(198f);
    private static final float ARM_SWEEP_END = rad(128f);

    private static final float VIEW_X = 0.05f;
    private static final float VIEW_Y = -0.04f;
    private static final float VIEW_Z = -0.95f;
    private static final float VIEW_SCALE = 0.68f;
    private static final float VIEW_SWEEP_START = rad(8f);
    private static final float VIEW_SWEEP_END = rad(-66f);
    private static final float VIEW_LIFT = 0.09f;

    private OWWrenchPose() {}

    static final class WrenchData {
        HumanoidArm arm = HumanoidArm.RIGHT;
        boolean working;
        int ticks;

        float time(float partialTick) {
            return working ? Math.max(0f, ticks - 1 + partialTick) : ticks;
        }
    }

    @Override
    protected WrenchData createData(Player player) {
        return new WrenchData();
    }

    @Override
    protected boolean tick(Player player, WrenchData data, OWPlayerPoseState state) {
        data.working = player.isUsingItem() && player.getUseItem().getItem() instanceof CrabClawWrenchItem;
        if (data.working) {
            data.ticks = player.getTicksUsingItem();
            data.arm = player.getUsedItemHand() == InteractionHand.MAIN_HAND ? player.getMainArm() : player.getMainArm().getOpposite();
        }
        return data.working && !player.isVisuallySwimming();
    }

    @Override
    protected float blendIn() {
        return 0.25f;
    }

    @Override
    protected float blendOut() {
        return 0.2f;
    }

    @Override
    protected void pose(PlayerModel<?> model, Player player, WrenchData data, float weight, float partialTick) {
        boolean right = data.arm == HumanoidArm.RIGHT;
        float side = right ? 1f : -1f;
        ModelPart wrenchArm = right ? model.rightArm : model.leftArm;
        ModelPart braceArm = right ? model.leftArm : model.rightArm;
        float turn = CrabClawWrenchItem.turn(data.time(partialTick));
        float effort = CrabClawWrenchItem.effort(data.time(partialTick));

        model.body.yRot = Mth.lerp(weight, model.body.yRot, 0f);
        model.rightArm.x = Mth.lerp(weight, model.rightArm.x, -SHOULDER_X);
        model.leftArm.x = Mth.lerp(weight, model.leftArm.x, SHOULDER_X);
        model.rightArm.z = Mth.lerp(weight, model.rightArm.z, 0f);
        model.leftArm.z = Mth.lerp(weight, model.leftArm.z, 0f);

        Quaternionf aim = aim(player, partialTick);
        Vector3f reach = armAngles(aim.transform(handReach(side, turn)));
        blend(wrenchArm, weight, reach.x, reach.y, 0f);
        Vector3f brace = armAngles(aim.transform(new Vector3f(-1.5f * side, 1.2f + effort * 0.8f, -9f)));
        blend(braceArm, weight, brace.x, brace.y, 0f);
        OWPoseMath.add(model.head, weight, 0.05f * effort, 0f, 0.1f * side * (turn - 0.5f));

        if (!player.onGround() || player.walkAnimation.speed() > 0.1f) return;
        ModelPart frontLeg = right ? model.leftLeg : model.rightLeg;
        ModelPart backLeg = right ? model.rightLeg : model.leftLeg;
        blend(frontLeg, weight, -0.32f, 0f, -0.05f * side);
        blend(backLeg, weight, 0.3f, 0f, 0.08f * side);
    }

    @Override
    protected void body(PoseStack poseStack, Player player, WrenchData data, float weight, float partialTick, float bodyYaw) {
        float side = data.arm == HumanoidArm.RIGHT ? 1f : -1f;
        float turn = CrabClawWrenchItem.turn(data.time(partialTick));
        float effort = CrabClawWrenchItem.effort(data.time(partialTick));
        inBodyFrame(poseStack, bodyYaw, 0f, 0f, 0f,
                euler((3f + 4f * effort) * weight, -5f * side * (turn - 0.5f) * weight, 4f * side * turn * weight), 0f, -0.03f * weight, 0f);
    }

    public static boolean placeFirstPerson(PoseStack poseStack, Player player, HumanoidArm arm, ItemStack stack, float equipProcess, float partialTick) {
        WrenchData data = OWPlayerPoses.dataOf(player, INSTANCE);
        float weight = OWPlayerPoses.weightOf(player, INSTANCE, partialTick);
        if (data == null || weight <= 0f || arm != data.arm) return false;
        float side = arm == HumanoidArm.RIGHT ? 1f : -1f;
        boolean left = arm == HumanoidArm.LEFT;
        float time = data.time(partialTick);
        float angle = Mth.lerp(CrabClawWrenchItem.turn(time), VIEW_SWEEP_START, VIEW_SWEEP_END);
        float effort = CrabClawWrenchItem.effort(time);
        float lift = CrabClawWrenchItem.release(time) * VIEW_LIFT;

        Matrix4f display = display(stack, player, left ? ItemDisplayContext.FIRST_PERSON_LEFT_HAND : ItemDisplayContext.FIRST_PERSON_RIGHT_HAND, left);
        Matrix4f rest = new Matrix4f().translate(side * 0.56f, -0.52f - 0.6f * equipProcess, -0.72f).mul(display);
        Matrix4f working = new Matrix4f()
                .translate(side * (VIEW_X + lift * 0.4f), VIEW_Y - 0.015f * effort, VIEW_Z + lift)
                .rotateY(rad(-18f * side)).rotateX(rad(-14f))
                .rotateZ(handleRotation(angle, side))
                .scale(VIEW_SCALE)
                .translate(-JAW.x, -JAW.y, 0f);
        poseStack.mulPose(mix(rest, working, weight).mul(display.invert(new Matrix4f())));
        return true;
    }

    public static boolean pushHeld(LivingEntity holder, ItemStack stack, ItemDisplayContext context, boolean leftHand, PoseStack poseStack) {
        if (!(holder instanceof Player player) || !(stack.getItem() instanceof CrabClawWrenchItem)) return false;
        if (context != ItemDisplayContext.THIRD_PERSON_RIGHT_HAND && context != ItemDisplayContext.THIRD_PERSON_LEFT_HAND) return false;
        float partialTick = Minecraft.getInstance().getTimer().getGameTimeDeltaPartialTick(true);
        WrenchData data = OWPlayerPoses.dataOf(player, INSTANCE);
        float weight = OWPlayerPoses.weightOf(player, INSTANCE, partialTick);
        if (data == null || weight <= 0f || leftHand != (data.arm == HumanoidArm.LEFT)) return false;

        float side = leftHand ? -1f : 1f;
        float turn = CrabClawWrenchItem.turn(data.time(partialTick));
        Quaternionf aim = aim(player, partialTick);
        Vector3f arm = armAngles(aim.transform(handReach(side, turn)));
        Quaternionf hand = new Quaternionf().rotationZYX(0f, arm.y, arm.x).mul(Axis.XP.rotationDegrees(-90f)).mul(Axis.YP.rotationDegrees(180f));
        Quaternionf tool = hand.conjugate().mul(aim).rotateZ(handleRotation(sweep(turn), side));

        Matrix4f rest = display(stack, player, context, leftHand);
        Vector3f fist = rest.transformPosition(new Vector3f(GRIP));
        Matrix4f working = new Matrix4f().translate(fist).rotate(tool).scale(HELD_SCALE).translate(-GRIP.x, -GRIP.y, 0f);
        poseStack.pushPose();
        poseStack.mulPose(mix(rest, working, weight).mul(rest.invert(new Matrix4f())));
        return true;
    }

    private static float sweep(float turn) {
        return Mth.lerp(turn, ARM_SWEEP_START, ARM_SWEEP_END);
    }

    private static float handleRotation(float angle, float side) {
        return (side > 0f ? angle : Mth.PI - angle) - HANDLE_ANGLE;
    }

    private static Vector3f handReach(float side, float turn) {
        float angle = sweep(turn);
        float x = HANDLE_REACH * Mth.cos(angle) + SHOULDER_X;
        float y = BOLT_Y + HANDLE_REACH * Mth.sin(angle) - SHOULDER_Y;
        float z = -Mth.sqrt(Math.max(1f, ARM_LENGTH * ARM_LENGTH - x * x - y * y));
        return new Vector3f(x * side, y, z);
    }

    private static Vector3f armAngles(Vector3f direction) {
        float flat = Mth.sqrt(direction.x * direction.x + direction.z * direction.z);
        return new Vector3f(-(float) Mth.atan2(flat, direction.y), (float) Mth.atan2(-direction.x, -direction.z), 0f);
    }

    private static Quaternionf aim(Player player, float partialTick) {
        float bodyYaw = Mth.rotLerp(partialTick, player.yBodyRotO, player.yBodyRot);
        float headYaw = Mth.rotLerp(partialTick, player.yHeadRotO, player.yHeadRot);
        float yaw = Mth.clamp(Mth.wrapDegrees(headYaw - bodyYaw), -50f, 50f);
        float pitch = Mth.clamp(Mth.lerp(partialTick, player.xRotO, player.getXRot()), -60f, 50f);
        return new Quaternionf().rotationYXZ(rad(yaw), rad(pitch), 0f);
    }

    private static Matrix4f display(ItemStack stack, LivingEntity holder, ItemDisplayContext context, boolean left) {
        PoseStack display = new PoseStack();
        Minecraft.getInstance().getItemRenderer().getModel(stack, holder.level(), holder, 0).applyTransform(context, display, left);
        return new Matrix4f(display.last().pose());
    }

    private static Matrix4f mix(Matrix4f from, Matrix4f to, float weight) {
        Vector3f position = from.getTranslation(new Vector3f()).lerp(to.getTranslation(new Vector3f()), weight);
        Quaternionf rotation = from.getUnnormalizedRotation(new Quaternionf()).slerp(to.getUnnormalizedRotation(new Quaternionf()), weight);
        Vector3f scale = from.getScale(new Vector3f()).lerp(to.getScale(new Vector3f()), weight);
        return new Matrix4f().translationRotateScale(position, rotation, scale);
    }
}
