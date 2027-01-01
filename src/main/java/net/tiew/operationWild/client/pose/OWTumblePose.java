package net.tiew.operationWild.client.pose;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Player;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;

import java.util.HashMap;
import java.util.Map;

import static net.tiew.operationWild.client.pose.OWPoseMath.blend;
import static net.tiew.operationWild.client.pose.OWPoseMath.euler;
import static net.tiew.operationWild.client.pose.OWPoseMath.inBodyFrame;
import static net.tiew.operationWild.client.pose.OWPoseMath.smoothStep;

@OnlyIn(Dist.CLIENT)
public final class OWTumblePose extends OWPlayerPose<OWTumblePose.Tumble> {

    public static final OWTumblePose INSTANCE = new OWTumblePose();

    private static final int OVER = 340;
    private static final float DIVE = 24.0F;
    private static final float IMPACT = 34.0F;
    private static final float SLID = 48.0F;
    private static final float WAKES = 78.0F;
    private static final float REACHES = 112.0F;
    private static final float GIVES_UP = 208.0F;
    private static final float TRIP = 1.9F;
    private static final float SLIDE = 0.6F;
    private static final float LYING = 0.2F;
    private static final float HOP = 0.5F;
    private static final float LEAN = 14.0F;
    private static final float FLAT = 89.0F;
    private static final float STRIDE = 0.62F;

    private static final Map<Integer, Tumble> STARTED = new HashMap<>();

    static final class Tumble {
        int age = -1;
        float run;
        float yaw;

        float time(float partialTick) {
            return Math.min(age + partialTick, OVER);
        }
    }

    private OWTumblePose() {
    }

    public static void start(int player, float run, float yaw) {
        Tumble tumble = new Tumble();
        tumble.run = run;
        tumble.yaw = yaw;
        STARTED.put(player, tumble);
    }

    @Override
    protected Tumble createData(Player player) {
        return new Tumble();
    }

    @Override
    protected boolean tick(Player player, Tumble data, OWPlayerPoseState state) {
        Tumble started = STARTED.remove(player.getId());
        if (started != null) {
            data.age = -1;
            data.run = started.run;
            data.yaw = started.yaw;
        } else if (data.age < 0) {
            return false;
        }
        data.age++;
        boolean local = player == Minecraft.getInstance().player;
        if (local) Minecraft.getInstance().getEntityRenderDispatcher().setRenderShadow(data.age > IMPACT);
        if (data.age >= OVER) {
            data.age = -1;
            return false;
        }
        player.setYRot(data.yaw);
        player.yRotO = data.yaw;
        player.setXRot(0.0F);
        player.yBodyRot = data.yaw;
        player.yBodyRotO = data.yaw;
        player.yHeadRot = data.yaw;
        player.yHeadRotO = data.yaw;
        return true;
    }

    @Override
    protected float blendIn() {
        return 1.0F;
    }

    @Override
    protected float blendOut() {
        return 1.0F;
    }

    private static float between(float time, float from, float to) {
        return Mth.clamp((time - from) / (to - from), 0.0F, 1.0F);
    }

    private static float forward(Tumble data, float time) {
        float run = Mth.lerp(between(time, 0.0F, DIVE), -data.run, -TRIP);
        float dive = TRIP * between(time, DIVE, IMPACT);
        float slide = between(time, IMPACT, SLID);
        return run + dive + SLIDE * (1.0F - (1.0F - slide) * (1.0F - slide)) - SLIDE;
    }

    private static float up(float time) {
        float dive = between(time, DIVE, IMPACT);
        float bounce = between(time, IMPACT, IMPACT + 6.0F);
        float step = time < DIVE ? Math.abs(Mth.sin(time * STRIDE)) * 0.06F : 0.0F;
        return step + LYING * dive + HOP * Mth.sin(dive * Mth.PI) + 0.14F * Mth.sin(bounce * Mth.PI);
    }

    private static float pitch(float time) {
        float trip = between(time, DIVE - 5.0F, IMPACT);
        return Mth.lerp(trip * trip * (3.0F - 2.0F * trip), LEAN, FLAT);
    }

    @Override
    protected void body(PoseStack poseStack, Player player, Tumble data, float weight, float partialTick, float bodyYaw) {
        float time = data.time(partialTick);
        float sway = time < DIVE ? Mth.sin(time * STRIDE) * 3.0F : 0.0F;
        inBodyFrame(poseStack, bodyYaw, 0.0F, 0.0F, 0.0F, euler(pitch(time), 0.0F, sway), 0.0F, up(time), forward(data, time));
    }

    @Override
    protected void pose(PlayerModel<?> model, Player player, Tumble data, float weight, float partialTick) {
        float time = data.time(partialTick);
        if (time < DIVE) run(model, weight, time);
        else fall(model, weight, time);
    }

    private static void run(PlayerModel<?> model, float weight, float time) {
        float swing = Mth.sin(time * STRIDE);
        float trip = smoothStep(between(time, DIVE - 6.0F, DIVE));
        blend(model.rightLeg, weight, Mth.lerp(trip, swing * 1.05F, 0.7F), 0.0F, 0.03F);
        blend(model.leftLeg, weight, Mth.lerp(trip, -swing * 1.05F, -0.35F), 0.0F, -0.03F);
        blend(model.rightArm, weight, Mth.lerp(trip, -swing * 0.95F - 0.35F, -1.7F), 0.0F, Mth.lerp(trip, 0.12F, 0.5F));
        blend(model.leftArm, weight, Mth.lerp(trip, swing * 0.95F - 0.35F, -1.4F), 0.0F, Mth.lerp(trip, -0.12F, -0.7F));
        blend(model.head, weight, Mth.lerp(trip, -0.1F, 0.25F), 0.0F, 0.0F);
    }

    private static void fall(PlayerModel<?> model, float weight, float time) {
        float dive = smoothStep(between(time, DIVE, IMPACT));
        float hit = between(time, IMPACT, IMPACT + 12.0F);
        float kick = Mth.sin(hit * Mth.PI) * (1.0F - hit);
        float awake = smoothStep(between(time, WAKES, WAKES + 16.0F));
        float reach = smoothStep(between(time, REACHES, REACHES + 14.0F));
        float quit = smoothStep(between(time, GIVES_UP, GIVES_UP + 10.0F));
        float strain = reach * (1.0F - quit);
        float breath = Mth.sin(time * 0.16F) * 0.03F;
        float tremble = Mth.sin(time * 1.7F) * 0.025F * strain;

        blend(model.rightLeg, weight, Mth.lerp(dive, 0.7F, 0.04F) + kick * 1.1F, 0.0F, 0.12F);
        blend(model.leftLeg, weight, Mth.lerp(dive, -0.35F, 0.02F) + kick * 0.8F, 0.0F, -0.16F);
        blend(model.rightArm, weight, Mth.lerp(dive, -1.7F, -2.95F) - 0.28F * strain + 0.16F * (1.0F - strain) * hit + tremble, 0.0F, Mth.lerp(dive, 0.5F, -0.12F - 0.3F * (1.0F - strain)));
        blend(model.leftArm, weight, Mth.lerp(dive, -1.4F, -2.35F) + 0.12F * awake, 0.0F, Mth.lerp(dive, -0.7F, 0.55F));
        float raised = Mth.lerp(Math.max(0.0F, awake - quit), -0.3F, -1.12F);
        blend(model.head, weight, Mth.lerp(dive, 0.25F, raised) + kick * 0.25F + breath, 0.0F, 0.3F * (1.0F - awake) * hit + 0.22F * quit);
    }
}
