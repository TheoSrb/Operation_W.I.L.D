package net.tiew.operationWild.client.pose;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Player;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import net.tiew.operationWild.entity.animals.flying.ToucanEntity;

import static net.tiew.operationWild.client.pose.OWPoseMath.add;
import static net.tiew.operationWild.client.pose.OWPoseMath.blend;
import static net.tiew.operationWild.client.pose.OWPoseMath.euler;
import static net.tiew.operationWild.client.pose.OWPoseMath.inBodyFrame;

@OnlyIn(Dist.CLIENT)
public final class OWToucanFlightPoses {

    public static final OWPlayerPose<FlightData> LIFT = new LiftPose();
    public static final OWPlayerPose<FlightData> GLIDE = new GlidePose();

    private static final float CENTER_OF_MASS = 0.95f;
    private static final float LIFT_HEAD_PITCH = -0.35f;
    private static final float GLIDE_HEAD_PITCH = -0.45f;

    private OWToucanFlightPoses() {}

    static final class FlightData {
        int age = 0;
        float spin, spinO;
    }

    public static float headPitchOffset(Player player, float partialTick) {
        return OWPlayerPoses.weightOf(player, LIFT, partialTick) * LIFT_HEAD_PITCH
                + OWPlayerPoses.weightOf(player, GLIDE, partialTick) * GLIDE_HEAD_PITCH;
    }

    private static boolean lifting(Player player, ToucanEntity toucan) {
        return toucan.visuallyLifting();
    }

    private static boolean gliding(Player player, ToucanEntity toucan) {
        return toucan.visuallyGliding();
    }

    private static final class LiftPose extends OWPlayerPose<FlightData> {

        private static final float ARM_RAISE = -2.85f;
        private static final float ARM_OUT = 0.22f;
        private static final float KICK = 0.32f;
        private static final float KICK_RATE = 0.45f;
        private static final float SWAY_DEGREES = 7f;

        @Override
        protected FlightData createData(Player player) {
            return new FlightData();
        }

        @Override
        protected boolean tick(Player player, FlightData data, OWPlayerPoseState state) {
            ToucanEntity toucan = ToucanEntity.carriedOn(player);
            data.spinO = data.spin;
            data.spin = toucan == null ? 0f : toucan.liftSpin(1f);
            if (data.spin == 0f) data.spinO = 0f;
            boolean active = toucan != null && lifting(player, toucan);
            data.age++;
            return active || data.spin != 0f;
        }

        @Override
        protected float blendIn() {
            return 0.3f;
        }

        @Override
        protected void pose(PlayerModel<?> model, Player player, FlightData data, float weight, float partialTick) {
            float time = data.age + partialTick;
            float kick = Mth.sin(time * KICK_RATE) * KICK;
            blend(model.rightArm, weight, ARM_RAISE + Mth.sin(time * 0.9f) * 0.08f, 0.05f, -ARM_OUT);
            blend(model.leftArm, weight, ARM_RAISE + Mth.cos(time * 0.9f) * 0.08f, -0.05f, ARM_OUT);
            blend(model.rightLeg, weight, 0.12f + kick, 0f, 0.1f);
            blend(model.leftLeg, weight, 0.12f - kick, 0f, -0.1f);
            add(model.head, weight, LIFT_HEAD_PITCH, 0f, 0f);
        }

        @Override
        protected void body(PoseStack poseStack, Player player, FlightData data, float weight, float partialTick, float bodyYaw) {
            float spin = Mth.lerp(partialTick, data.spinO, data.spin);
            float sway = Mth.sin((data.age + partialTick) * 0.3f) * SWAY_DEGREES * weight;
            inBodyFrame(poseStack, bodyYaw, 0f, 1.6f, 0f, euler(sway * 0.5f, -spin, sway), 0f, 0f, 0f);
        }
    }

    private static final class GlidePose extends OWPlayerPose<FlightData> {

        private static final float ARM_SPREAD = 1.4f;
        private static final float LEAN_DEGREES = 26f;
        private static final float DIVE_LEAN_DEGREES = 30f;
        private static final float BANK_DEGREES = 14f;

        @Override
        protected FlightData createData(Player player) {
            return new FlightData();
        }

        @Override
        protected boolean tick(Player player, FlightData data, OWPlayerPoseState state) {
            ToucanEntity toucan = ToucanEntity.carriedOn(player);
            data.spinO = data.spin;
            float yaw = player.getYRot();
            data.spin = Mth.wrapDegrees(yaw - player.yRotO);
            boolean active = toucan != null && gliding(player, toucan) && !lifting(player, toucan);
            data.age++;
            return active;
        }

        @Override
        protected float blendIn() {
            return 0.18f;
        }

        @Override
        protected void pose(PlayerModel<?> model, Player player, FlightData data, float weight, float partialTick) {
            float time = data.age + partialTick;
            float flutter = Mth.sin(time * 0.35f) * 0.05f;
            blend(model.rightArm, weight, -0.2f + flutter, 0f, ARM_SPREAD + flutter);
            blend(model.leftArm, weight, -0.2f - flutter, 0f, -ARM_SPREAD - flutter);
            blend(model.rightLeg, weight, 0.25f, 0f, 0.05f);
            blend(model.leftLeg, weight, 0.25f, 0f, -0.05f);
            add(model.head, weight, GLIDE_HEAD_PITCH, 0f, 0f);
        }

        @Override
        protected void body(PoseStack poseStack, Player player, FlightData data, float weight, float partialTick, float bodyYaw) {
            float dive = Mth.clamp(player.getViewXRot(partialTick) / 60f, 0f, 1f);
            float lean = (LEAN_DEGREES + DIVE_LEAN_DEGREES * dive) * weight;
            float bank = Mth.clamp(Mth.lerp(partialTick, data.spinO, data.spin) / 8f, -1f, 1f) * BANK_DEGREES * weight;
            inBodyFrame(poseStack, bodyYaw, 0f, CENTER_OF_MASS, 0f, euler(lean, 0f, -bank), 0f, 0f, 0f);
        }
    }
}
