package net.tiew.operationWild.entity.client.animation;

import net.minecraft.client.animation.AnimationChannel;
import net.minecraft.client.animation.AnimationDefinition;
import net.minecraft.client.animation.Keyframe;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.util.Mth;
import org.joml.Vector3f;

import java.util.Map;

public final class OWLoopSampler {

    private static final float SAME_TIME = 1.0E-3f;

    @FunctionalInterface
    public interface BoneWeight {
        float of(String bone);
    }

    private OWLoopSampler() {
    }

    public static void animate(Map<String, ModelPart> bones, AnimationDefinition definition, float cycle, BoneWeight weights) {
        float length = definition.lengthInSeconds();
        float time = Mth.positiveModulo(cycle, 1f) * length;
        definition.boneAnimations().forEach((name, channels) -> {
            ModelPart part = bones.get(name);
            float weight = part == null ? 0f : weights.of(name);
            if (weight <= 0.001f) return;
            for (AnimationChannel channel : channels) {
                channel.target().apply(part, sample(channel.keyframes(), time, length).mul(weight));
            }
        });
    }

    private static Vector3f sample(Keyframe[] keys, float time, float length) {
        int count = keys.length;
        if (count > 1 && keys[count - 1].timestamp() - keys[0].timestamp() > length - SAME_TIME) count--;
        if (count == 1) return new Vector3f(keys[0].target());

        int after = 0;
        while (after < count && keys[after].timestamp() <= time) after++;
        int from = after - 1;
        float start = at(keys, count, from, length);
        float end = at(keys, count, after, length);
        float span = Math.max(SAME_TIME, end - start);
        float share = Mth.clamp((time - start) / span, 0f, 1f);
        Vector3f a = value(keys, count, from);
        Vector3f b = value(keys, count, after);
        if (keys[Math.floorMod(after, count)].interpolation() == AnimationChannel.Interpolations.LINEAR) return a.lerp(b, share);

        Vector3f slopeA = slope(keys, count, from, length).mul(span);
        Vector3f slopeB = slope(keys, count, after, length).mul(span);
        float t2 = share * share;
        float t3 = t2 * share;
        return a.mul(2f * t3 - 3f * t2 + 1f)
                .add(slopeA.mul(t3 - 2f * t2 + share))
                .add(b.mul(3f * t2 - 2f * t3))
                .add(slopeB.mul(t3 - t2));
    }

    private static Vector3f slope(Keyframe[] keys, int count, int index, float length) {
        float here = at(keys, count, index, length);
        float before = Math.max(SAME_TIME, here - at(keys, count, index - 1, length));
        float after = Math.max(SAME_TIME, at(keys, count, index + 1, length) - here);
        Vector3f middle = value(keys, count, index);
        Vector3f incoming = new Vector3f(middle).sub(value(keys, count, index - 1)).div(before);
        Vector3f outgoing = value(keys, count, index + 1).sub(middle).div(after);
        return incoming.mul(after).add(outgoing.mul(before)).div(before + after);
    }

    private static float at(Keyframe[] keys, int count, int index, float length) {
        return keys[Math.floorMod(index, count)].timestamp() + Math.floorDiv(index, count) * length;
    }

    private static Vector3f value(Keyframe[] keys, int count, int index) {
        return new Vector3f(keys[Math.floorMod(index, count)].target());
    }
}
