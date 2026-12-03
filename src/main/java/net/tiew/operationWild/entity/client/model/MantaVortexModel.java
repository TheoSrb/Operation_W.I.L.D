package net.tiew.operationWild.entity.client.model;

import net.minecraft.client.animation.KeyframeAnimations;
import net.minecraft.client.model.HierarchicalModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.tiew.operationWild.OperationWild;
import net.tiew.operationWild.entity.client.animation.MantaVortexAnimations;
import net.tiew.operationWild.entity.misc.MantaVortexEntity;
import org.joml.Vector3f;

import java.util.EnumSet;
import java.util.Set;

public class MantaVortexModel extends HierarchicalModel<MantaVortexEntity> {

    public static final ModelLayerLocation LAYER_LOCATION = new ModelLayerLocation(ResourceLocation.fromNamespaceAndPath(OperationWild.MOD_ID, "manta_vortex"), "main");

    public static final float SCALE = 2f;

    private static final int SEGMENTS = 4;
    private static final float SEGMENT_HEIGHT = 20f;
    private static final float[] OUTER = {19f, 28f, 39f, 52f};
    private static final float[] INNER = {10f, 16f, 24f, 33f};
    private static final int[] OUTER_ROWS = {0, 20, 0, 20};
    private static final int INNER_ROW = 40;
    private static final Set<Direction> SIDES = EnumSet.of(Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST);
    private static final Vector3f ANIM_VECTOR = new Vector3f();

    private final ModelPart root;

    public MantaVortexModel(ModelPart root) {
        this.root = root;
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition all = mesh.getRoot().addOrReplaceChild("ALL", CubeListBuilder.create(), PartPose.ZERO);
        for (int segment = 0; segment < SEGMENTS; segment++) {
            addSegment(all, "outer_" + segment, segment, OUTER[segment], OUTER_ROWS[segment], 0f);
            addSegment(all, "inner_" + segment, segment, INNER[segment], INNER_ROW, 0.6f);
        }
        return LayerDefinition.create(mesh, 64, 60);
    }

    private static void addSegment(PartDefinition parent, String name, int segment, float half, int row, float yaw) {
        int width = (int) (half * 2f);
        parent.addOrReplaceChild(name, CubeListBuilder.create().texOffs(segment * 17, row - width)
                        .addBox(-half, -SEGMENT_HEIGHT, -half, width, SEGMENT_HEIGHT, width, SIDES),
                PartPose.offsetAndRotation(0.0F, -segment * SEGMENT_HEIGHT, 0.0F, 0.0F, yaw, 0.0F));
    }

    @Override
    public void setupAnim(MantaVortexEntity vortex, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) {
        this.root().getAllParts().forEach(ModelPart::resetPose);
        KeyframeAnimations.animate(this, MantaVortexAnimations.LOOP, (long) (ageInTicks * 50f), 1.0f, ANIM_VECTOR);
        this.animate(vortex.birthAnimationState, MantaVortexAnimations.BIRTH, ageInTicks, 1.0f);
        this.animate(vortex.implodeAnimationState, MantaVortexAnimations.IMPLODE, ageInTicks, 1.0f);
    }

    @Override
    public ModelPart root() {
        return this.root;
    }
}
