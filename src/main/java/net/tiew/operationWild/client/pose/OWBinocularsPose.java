package net.tiew.operationWild.client.pose;

import net.minecraft.client.model.PlayerModel;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Player;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import net.tiew.operationWild.item.custom.NightVisionBinocularsItem;

import static net.tiew.operationWild.client.pose.OWPoseMath.blend;

@OnlyIn(Dist.CLIENT)
public final class OWBinocularsPose extends OWPlayerPose<Void> {

    public static final OWBinocularsPose INSTANCE = new OWBinocularsPose();

    private static final float RAISED = -1.92f;
    private static final float CROUCHED = -0.26f;
    private static final float INWARD = 0.36f;

    private OWBinocularsPose() {}

    @Override
    protected Void createData(Player player) {
        return null;
    }

    @Override
    protected boolean tick(Player player, Void data, OWPlayerPoseState state) {
        return NightVisionBinocularsItem.isLooking(player);
    }

    @Override
    protected float blendIn() {
        return 0.4f;
    }

    @Override
    protected void pose(PlayerModel<?> model, Player player, Void data, float weight, float partialTick) {
        float pitch = Mth.clamp(model.head.xRot + RAISED + (player.isCrouching() ? CROUCHED : 0f), -2.4f, -0.4f);
        blend(model.rightArm, weight, pitch, model.head.yRot - INWARD, 0f);
        blend(model.leftArm, weight, pitch, model.head.yRot + INWARD, 0f);
    }
}
