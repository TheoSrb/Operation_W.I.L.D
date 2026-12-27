package net.tiew.operationWild.client.pose;

import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.player.Player;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import net.tiew.operationWild.client.ChainsawClient;

import static net.tiew.operationWild.client.pose.OWPoseMath.blend;

@OnlyIn(Dist.CLIENT)
public final class OWChainsawPose extends OWPlayerPose<Void> {

    public static final OWChainsawPose INSTANCE = new OWChainsawPose();

    private static final float SHOULDER = 5f;

    private OWChainsawPose() {}

    @Override
    protected Void createData(Player player) {
        return null;
    }

    @Override
    protected boolean tick(Player player, Void data, OWPlayerPoseState state) {
        return ChainsawClient.isRunning(player);
    }

    @Override
    protected float blendIn() {
        return 0.34f;
    }

    @Override
    protected void pose(PlayerModel<?> model, Player player, Void data, float weight, float partialTick) {
        boolean right = player.getMainArm() == HumanoidArm.RIGHT;
        ModelPart sawArm = right ? model.rightArm : model.leftArm;
        ModelPart gripArm = right ? model.leftArm : model.rightArm;
        float side = right ? 1f : -1f;
        float shake = Mth.sin((player.tickCount + partialTick) * 5.3f) * 0.025f;
        float aim = Mth.clamp(model.head.xRot, -0.8f, 0.8f);

        model.body.yRot = Mth.lerp(weight, model.body.yRot, 0f);
        model.rightArm.x = Mth.lerp(weight, model.rightArm.x, -SHOULDER);
        model.leftArm.x = Mth.lerp(weight, model.leftArm.x, SHOULDER);
        model.rightArm.z = Mth.lerp(weight, model.rightArm.z, 0f);
        model.leftArm.z = Mth.lerp(weight, model.leftArm.z, 0f);
        blend(sawArm, weight, -0.95f + aim * 0.8f + shake, model.head.yRot - 0.1f * side, 0f);
        blend(gripArm, weight, -1.05f + aim * 0.8f - shake, model.head.yRot + 0.6f * side, 0f);
    }
}
