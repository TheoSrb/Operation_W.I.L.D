package net.tiew.operationWild.client.pose;

import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import net.tiew.operationWild.entity.misc.GrapplingHookEntity;
import net.tiew.operationWild.item.custom.GrapplingHookItem;

import static net.tiew.operationWild.client.pose.OWPoseMath.blend;

@OnlyIn(Dist.CLIENT)
public final class OWGrapplePose extends OWPlayerPose<OWGrapplePose.GrappleData> {

    public static final OWGrapplePose INSTANCE = new OWGrapplePose();

    private OWGrapplePose() {}

    static final class GrappleData {
        HumanoidArm arm = HumanoidArm.RIGHT;
        float pitch = -Mth.HALF_PI;
        float yaw;
        boolean anchored;
    }

    @Override
    protected GrappleData createData(Player player) {
        return new GrappleData();
    }

    @Override
    protected boolean tick(Player player, GrappleData data, OWPlayerPoseState state) {
        GrapplingHookEntity hook = GrapplingHookEntity.activeOf(player);
        if (hook == null) return false;
        data.arm = GrapplingHookItem.carryingHand(player) == InteractionHand.MAIN_HAND ? player.getMainArm() : player.getMainArm().getOpposite();
        data.anchored = hook.isAnchored();
        Vec3 way = hook.position().subtract(player.getEyePosition());
        double flat = way.horizontalDistance();
        data.pitch = (float) (-Mth.HALF_PI - Mth.atan2(way.y, flat));
        float heading = (float) (Mth.atan2(way.z, way.x) * Mth.RAD_TO_DEG) - 90f;
        data.yaw = Mth.clamp(Mth.wrapDegrees(heading - player.yBodyRot), -70f, 70f) * Mth.DEG_TO_RAD;
        return true;
    }

    @Override
    protected float blendIn() {
        return 0.4f;
    }

    @Override
    protected void pose(PlayerModel<?> model, Player player, GrappleData data, float weight, float partialTick) {
        boolean right = data.arm == HumanoidArm.RIGHT;
        ModelPart arm = right ? model.rightArm : model.leftArm;
        ModelPart other = right ? model.leftArm : model.rightArm;
        float side = right ? 1f : -1f;
        blend(arm, weight, data.pitch, data.yaw - 0.1f * side, 0f);
        if (data.anchored) blend(other, weight, data.pitch + 0.25f, data.yaw + 0.45f * side, 0f);
    }
}
