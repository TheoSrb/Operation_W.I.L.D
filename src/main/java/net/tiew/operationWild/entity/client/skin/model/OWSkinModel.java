package net.tiew.operationWild.entity.client.skin.model;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.tiew.operationWild.OperationWild;
import net.tiew.operationWild.mixin.LayerDefinitionAccessor;
import net.tiew.operationWild.mixin.PartDefinitionAccessor;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public final class OWSkinModel {

    private static final float IDLE_LENGTH = 4f;
    private static final float ATTACK_LENGTH = 0.9f;
    private static final float TICKS_PER_FRAME = 3f;
    private static final float WALK_AMPLITUDE = 0.6f;
    private static final String CUBES_PREFIX = "ow_skin_cubes_";
    private static final String RIDER_HIDDEN = "rider_";
    private static final String GLOVES_HIDDEN = "gloves_";

    private record Bone(String name, ModelPart part, List<Bone> children, boolean added) {
    }

    private record Track(ModelPart part, boolean rotation, float[] times, float[][] values, boolean linear) {
    }

    private record Hideable(ModelPart part, boolean rider, boolean gloves) {
    }

    public final boolean overlay;
    public final boolean glow;
    public final boolean translucent;
    public final int width;
    private final List<Hideable> hideables = new ArrayList<>();
    private final ResourceLocation[] textures;
    private final ResourceLocation[] glowTextures;
    private final Bone root;
    private final Map<String, Bone> bones = new HashMap<>();
    private final List<ModelPart> animated = new ArrayList<>();
    private final List<Track> idle = new ArrayList<>();
    private final List<Track> attack = new ArrayList<>();

    private OWSkinModel(JsonObject json, Bone root) {
        this.root = root;
        this.overlay = json.get("overlay").getAsBoolean();
        this.glow = json.get("glow").getAsBoolean();
        this.translucent = json.get("translucent").getAsBoolean();
        this.width = json.get("width").getAsInt();
        int frames = json.get("frames").getAsInt();
        String path = "textures/entity/" + json.get("animal").getAsString() + "/skins/" + json.get("texture").getAsString();
        this.textures = frames(path, frames);
        this.glowTextures = this.glow ? frames(path + "_glowing", frames) : new ResourceLocation[0];
        index(root);
        collectHideables(root);
    }

    private static ResourceLocation[] frames(String path, int count) {
        ResourceLocation[] result = new ResourceLocation[count];
        for (int i = 0; i < count; i++) {
            result[i] = ResourceLocation.fromNamespaceAndPath(OperationWild.MOD_ID, path + (i == 0 ? "" : "_" + i) + ".png");
        }
        return result;
    }

    private void index(Bone bone) {
        this.bones.putIfAbsent(bone.name(), bone);
        bone.children().forEach(this::index);
    }

    private void collectHideables(Bone bone) {
        if (bone.name().startsWith(CUBES_PREFIX)) {
            String name = bone.name().substring(CUBES_PREFIX.length());
            boolean rider = name.startsWith(RIDER_HIDDEN);
            boolean gloves = name.startsWith(GLOVES_HIDDEN, rider ? RIDER_HIDDEN.length() : 0);
            if (rider || gloves) this.hideables.add(new Hideable(bone.part(), rider, gloves));
        }
        bone.children().forEach(this::collectHideables);
    }

    private static String cubesPrefix(JsonObject cube) {
        return CUBES_PREFIX + (cube.has("rider_hidden") ? RIDER_HIDDEN : "") + (cube.has("gloves_hidden") ? GLOVES_HIDDEN : "");
    }

    public static OWSkinModel bake(JsonObject json, LayerDefinition base) {
        MeshDefinition mesh = ((LayerDefinitionAccessor) (Object) base).ow$mesh();
        Map<String, PartDefinition> parts = new HashMap<>();
        collect(mesh.getRoot(), parts);
        java.util.Set<String> added = new java.util.HashSet<>();

        for (JsonElement element : json.getAsJsonArray("bones")) {
            JsonObject bone = element.getAsJsonObject();
            String name = bone.get("name").getAsString();
            float[] origin = vector(bone, "origin");
            float[] parentOrigin = vector(bone, "parentOrigin");
            float[] rotation = bone.has("rotation") ? vector(bone, "rotation") : new float[3];
            PartDefinition part = require(parts, bone.get("parent").getAsString(), json).addOrReplaceChild(name, CubeListBuilder.create(),
                    PartPose.offsetAndRotation(parentOrigin[0] - origin[0], parentOrigin[1] - origin[1], origin[2] - parentOrigin[2],
                            -rotation[0] * Mth.DEG_TO_RAD, -rotation[1] * Mth.DEG_TO_RAD, rotation[2] * Mth.DEG_TO_RAD));
            parts.put(name, part);
            added.add(name);
        }

        Map<String, Map<String, CubeListBuilder>> straight = new HashMap<>();
        int rotated = 0;
        for (JsonElement element : json.getAsJsonArray("cubes")) {
            JsonObject cube = element.getAsJsonObject();
            String bone = cube.get("bone").getAsString();
            float[] boneOrigin = vector(cube, "boneOrigin");
            String prefix = cubesPrefix(cube);
            if (!cube.has("rotation")) {
                addCube(straight.computeIfAbsent(prefix, key -> new HashMap<>()).computeIfAbsent(bone, key -> CubeListBuilder.create()), cube, boneOrigin);
                continue;
            }
            float[] origin = vector(cube, "origin");
            float[] rotation = vector(cube, "rotation");
            CubeListBuilder builder = CubeListBuilder.create();
            addCube(builder, cube, origin);
            String name = prefix + "r" + rotated++;
            added.add(name);
            require(parts, bone, json).addOrReplaceChild(name, builder, PartPose.offsetAndRotation(
                    boneOrigin[0] - origin[0], boneOrigin[1] - origin[1], origin[2] - boneOrigin[2],
                    -rotation[0] * Mth.DEG_TO_RAD, -rotation[1] * Mth.DEG_TO_RAD, rotation[2] * Mth.DEG_TO_RAD));
        }
        straight.forEach((prefix, cubes) -> attach(cubes, prefix, parts, added, json));

        ModelPart baked = LayerDefinition.create(mesh, json.get("width").getAsInt(), json.get("height").getAsInt()).bakeRoot();
        String rootName = ((PartDefinitionAccessor) mesh.getRoot()).ow$children().keySet().iterator().next();
        PartDefinition rootDefinition = ((PartDefinitionAccessor) mesh.getRoot()).ow$children().get(rootName);
        OWSkinModel model = new OWSkinModel(json, bone(rootName, rootDefinition, baked.getChild(rootName), added));
        model.readTracks(json.getAsJsonObject("idle"), model.idle);
        model.readTracks(json.getAsJsonObject("attack"), model.attack);
        return model;
    }

    private static void attach(Map<String, CubeListBuilder> cubes, String prefix, Map<String, PartDefinition> parts,
                               java.util.Set<String> added, JsonObject json) {
        for (Map.Entry<String, CubeListBuilder> entry : cubes.entrySet()) {
            String name = prefix + entry.getKey();
            added.add(name);
            require(parts, entry.getKey(), json).addOrReplaceChild(name, entry.getValue(), PartPose.ZERO);
        }
    }

    private static void collect(PartDefinition part, Map<String, PartDefinition> parts) {
        for (Map.Entry<String, PartDefinition> child : ((PartDefinitionAccessor) part).ow$children().entrySet()) {
            parts.putIfAbsent(child.getKey(), child.getValue());
            collect(child.getValue(), parts);
        }
    }

    private static PartDefinition require(Map<String, PartDefinition> parts, String name, JsonObject json) {
        PartDefinition part = parts.get(name);
        if (part == null) throw new IllegalStateException("Unknown bone " + name + " in skin " + json.get("name").getAsString());
        return part;
    }

    private static Bone bone(String name, PartDefinition definition, ModelPart part, java.util.Set<String> added) {
        List<Bone> children = new ArrayList<>();
        for (Map.Entry<String, PartDefinition> child : ((PartDefinitionAccessor) definition).ow$children().entrySet()) {
            children.add(bone(child.getKey(), child.getValue(), part.getChild(child.getKey()), added));
        }
        return new Bone(name, part, children, added.contains(name));
    }

    private static void addCube(CubeListBuilder builder, JsonObject cube, float[] pivot) {
        float[] from = vector(cube, "from");
        float[] to = vector(cube, "to");
        float[] size = {to[0] - from[0], to[1] - from[1], to[2] - from[2]};
        float[] grow = new float[3];
        if (cube.has("size")) {
            float[] texels = vector(cube, "size");
            for (int axis = 0; axis < 3; axis++) grow[axis] = (size[axis] - texels[axis]) / 2.0F;
            size = texels;
        }
        float inflate = cube.get("inflate").getAsFloat();
        JsonArray uv = cube.getAsJsonArray("uv");
        builder.texOffs(uv.get(0).getAsInt(), uv.get(1).getAsInt()).mirror(cube.has("mirror"))
                .addBox(pivot[0] - to[0] + grow[0], pivot[1] - to[1] + grow[1], from[2] - pivot[2] + grow[2],
                        size[0], size[1], size[2],
                        new CubeDeformation(inflate + grow[0], inflate + grow[1], inflate + grow[2]));
    }

    private static float[] vector(JsonObject json, String key) {
        JsonArray array = json.getAsJsonArray(key);
        return new float[]{array.get(0).getAsFloat(), array.get(1).getAsFloat(), array.get(2).getAsFloat()};
    }

    private void readTracks(JsonObject json, List<Track> tracks) {
        for (Map.Entry<String, JsonElement> entry : json.entrySet()) {
            ModelPart part = this.bones.get(entry.getKey()).part();
            if (!this.animated.contains(part)) this.animated.add(part);
            for (Map.Entry<String, JsonElement> channel : entry.getValue().getAsJsonObject().entrySet()) {
                JsonArray keys = channel.getValue().getAsJsonArray();
                float[] times = new float[keys.size()];
                float[][] values = new float[keys.size()][];
                boolean linear = false;
                for (int i = 0; i < times.length; i++) {
                    JsonArray key = keys.get(i).getAsJsonArray();
                    times[i] = key.get(0).getAsFloat();
                    values[i] = new float[]{key.get(1).getAsFloat(), key.get(2).getAsFloat(), key.get(3).getAsFloat()};
                    linear |= key.size() > 4;
                }
                tracks.add(new Track(part, channel.getKey().equals("rotation"), times, values, linear));
            }
        }
    }

    public void copyPose(ModelPart source) {
        copyPose(source, this.root);
    }

    private static void copyPose(ModelPart source, Bone target) {
        target.part().copyFrom(source);
        target.part().visible = source.visible;
        target.part().skipDraw = source.skipDraw;
        for (Bone child : target.children()) {
            if (!child.added() && source.hasChild(child.name())) copyPose(source.getChild(child.name()), child);
        }
    }

    public void animate(float ageInTicks, float walk, float attackTicks) {
        if (this.animated.isEmpty()) return;
        this.animated.forEach(ModelPart::resetPose);
        float idleTime = (ageInTicks / 20f) % IDLE_LENGTH;
        for (Track track : this.idle) apply(track, idleTime, track.linear() ? 1f : 1f + WALK_AMPLITUDE * Math.min(walk, 1f));
        float attackTime = attackTicks / 20f;
        if (attackTime >= 0f && attackTime < ATTACK_LENGTH) this.attack.forEach(track -> apply(track, attackTime, 1f));
    }

    private static void apply(Track track, float time, float amplitude) {
        float[] times = track.times();
        int next = 1;
        while (next < times.length - 1 && time > times[next]) next++;
        int previous = next - 1;
        float span = times[next] - times[previous];
        float delta = span <= 0f ? 1f : Mth.clamp((time - times[previous]) / span, 0f, 1f);
        float x = sample(track, previous, next, delta, 0) * amplitude;
        float y = sample(track, previous, next, delta, 1) * amplitude;
        float z = sample(track, previous, next, delta, 2) * amplitude;
        ModelPart part = track.part();
        if (track.rotation()) {
            part.xRot -= x * Mth.DEG_TO_RAD;
            part.yRot -= y * Mth.DEG_TO_RAD;
            part.zRot += z * Mth.DEG_TO_RAD;
        } else {
            part.x -= x;
            part.y -= y;
            part.z += z;
        }
    }

    private static float sample(Track track, int previous, int next, float delta, int axis) {
        float[][] values = track.values();
        float from = values[previous][axis];
        float to = values[next][axis];
        if (track.linear()) return Mth.lerp(delta, from, to);
        return Mth.catmullrom(delta, values[Math.max(0, previous - 1)][axis], from, to, values[Math.min(values.length - 1, next + 1)][axis]);
    }

    public ResourceLocation texture(float ageInTicks) {
        return this.textures[frame(ageInTicks, this.textures.length)];
    }

    public ResourceLocation glowTexture(float ageInTicks) {
        return this.glowTextures[frame(ageInTicks, this.glowTextures.length)];
    }

    private static int frame(float ageInTicks, int count) {
        return count == 1 ? 0 : Math.floorMod((int) (ageInTicks / TICKS_PER_FRAME), count);
    }

    public void setHidden(boolean riderView, boolean gloves) {
        for (Hideable hideable : this.hideables) {
            hideable.part().visible = !(hideable.rider() && riderView) && !(hideable.gloves() && gloves);
        }
    }

    public ModelPart root() {
        return this.root.part();
    }

    public void render(PoseStack poseStack, VertexConsumer consumer, int packedLight, int packedOverlay, int color) {
        this.root.part().render(poseStack, consumer, packedLight, packedOverlay, color);
    }

    public @Nullable ModelPart copySegment(String name, String nextSegmentPrefix, ModelPart source) {
        Bone bone = this.bones.get(name);
        if (bone == null) return null;
        copyPose(source, bone);
        bone.part().visible = true;
        for (Bone child : bone.children()) {
            if (child.name().startsWith(nextSegmentPrefix)) child.part().visible = false;
        }
        return bone.part();
    }
}
