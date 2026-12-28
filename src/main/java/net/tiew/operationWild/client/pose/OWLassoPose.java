package net.tiew.operationWild.client.pose;

import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.player.Player;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import net.tiew.operationWild.entity.client.render.misc.LassoWhirlRenderer;
import net.tiew.operationWild.entity.misc.PrimitiveLassoEntity;
import net.tiew.operationWild.item.custom.PrimitiveLassoItem;

import static net.tiew.operationWild.client.pose.OWPoseMath.blend;

@OnlyIn(Dist.CLIENT)
public final class OWLassoPose extends OWPlayerPose<OWLassoPose.LassoData> {

    public static final OWLassoPose INSTANCE = new OWLassoPose();

    private OWLassoPose() {}

    static final class LassoData {
        boolean whirling;
        boolean reeling;
        HumanoidArm arm = HumanoidArm.RIGHT;
        float raised;
        float raisedO;
        float reel;
        float reelO;
    }

    @Override
    protected LassoData createData(Player player) {
        return new LassoData();
    }

    @Override
    protected boolean tick(Player player, LassoData data, OWPlayerPoseState state) {
        PrimitiveLassoEntity lasso = PrimitiveLassoEntity.activeOf(player);
        data.whirling = PrimitiveLassoItem.isWhirling(player);
        data.reeling = lasso != null && lasso.isHolding() && PrimitiveLassoItem.isUsing(player);
        boolean active = data.whirling || lasso != null;
        if (active) {
            InteractionHand hand = data.whirling ? player.getUsedItemHand() : PrimitiveLassoItem.carryingHand(player);
            data.arm = hand == InteractionHand.MAIN_HAND ? player.getMainArm() : player.getMainArm().getOpposite();
        }
        data.raisedO = data.raised;
        data.raised = OWPoseMath.approach(data.raised, data.whirling ? 1f : 0f, 0.34f);
        data.reelO = data.reel;
        if (data.reeling) data.reel += 0.55f;
        return active;
    }

    @Override
    protected float blendIn() {
        return 0.34f;
    }

    @Override
    protected void pose(PlayerModel<?> model, Player player, LassoData data, float weight, float partialTick) {
        boolean right = data.arm == HumanoidArm.RIGHT;
        ModelPart arm = right ? model.rightArm : model.leftArm;
        ModelPart other = right ? model.leftArm : model.rightArm;
        float side = right ? 1f : -1f;
        float raised = Mth.lerp(partialTick, data.raisedO, data.raised);
        float angle = (player.getTicksUsingItem() + partialTick) * LassoWhirlRenderer.TURN_PER_TICK;
        float pull = Mth.sin(Mth.lerp(partialTick, data.reelO, data.reel));
        float aim = Mth.clamp(model.head.xRot, -0.9f, 0.9f) * 0.8f;

        float heldPitch = -1.35f + aim + 0.35f * pull;
        float whirlPitch = -2.85f + 0.22f * Mth.sin(angle);
        blend(arm, weight, Mth.lerp(raised, heldPitch, whirlPitch), Mth.lerp(raised, model.head.yRot - 0.15f * side, 0f),
                raised * (0.12f + 0.2f * Mth.cos(angle)) * side);
        blend(other, weight, Mth.lerp(raised, -1.15f + aim - 0.35f * pull, -0.35f), Mth.lerp(raised, model.head.yRot + 0.55f * side, 0f), -0.25f * raised * side);
    }
}
