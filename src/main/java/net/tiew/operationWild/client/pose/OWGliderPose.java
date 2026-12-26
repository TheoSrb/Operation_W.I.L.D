package net.tiew.operationWild.client.pose;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Player;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import net.tiew.operationWild.item.custom.CondorGliderItem;

import static net.tiew.operationWild.client.pose.OWPoseMath.blend;
import static net.tiew.operationWild.client.pose.OWPoseMath.euler;
import static net.tiew.operationWild.client.pose.OWPoseMath.inBodyFrame;

@OnlyIn(Dist.CLIENT)
public final class OWGliderPose extends OWPlayerPose<OWGliderPose.GlideData> {

    public static final OWGliderPose INSTANCE = new OWGliderPose();

    private static final float ARM_RAISE = -Mth.PI;
    private static final float HAND_HEIGHT = 2.2f;
    private static final float SWAY_DEGREES = 4f;

    private OWGliderPose() {}

    static final class GlideData {
        int age = 0;
    }

    @Override
    protected GlideData createData(Player player) {
        return new GlideData();
    }

    @Override
    protected boolean tick(Player player, GlideData data, OWPlayerPoseState state) {
        data.age++;
        return CondorGliderItem.isOpen(CondorGliderItem.held(player));
    }

    @Override
    protected float blendIn() {
        return 0.3f;
    }

    @Override
    protected float blendOut() {
        return 0.25f;
    }

    @Override
    protected void pose(PlayerModel<?> model, Player player, GlideData data, float weight, float partialTick) {
        float time = data.age + partialTick;
        float swing = Mth.sin(time * 0.14f) * 0.09f;
        blend(model.rightArm, weight, ARM_RAISE, 0f, 0f);
        blend(model.leftArm, weight, ARM_RAISE, 0f, 0f);
        blend(model.rightLeg, weight, 0.18f + swing, 0f, 0.06f);
        blend(model.leftLeg, weight, 0.3f - swing, 0f, -0.06f);
    }

    @Override
    protected void body(PoseStack poseStack, Player player, GlideData data, float weight, float partialTick, float bodyYaw) {
        float sway = Mth.sin((data.age + partialTick) * 0.1f) * SWAY_DEGREES * weight;
        inBodyFrame(poseStack, bodyYaw, 0f, HAND_HEIGHT, 0f, euler(0f, 0f, sway), 0f, 0f, 0f);
    }
}
