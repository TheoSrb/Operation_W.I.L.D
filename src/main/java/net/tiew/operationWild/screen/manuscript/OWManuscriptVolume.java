package net.tiew.operationWild.screen.manuscript;

import com.mojang.blaze3d.pipeline.RenderTarget;
import com.mojang.blaze3d.platform.Window;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.BufferUploader;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.MeshData;
import com.mojang.blaze3d.vertex.Tesselator;
import com.mojang.blaze3d.vertex.VertexFormat;
import com.mojang.blaze3d.vertex.VertexSorting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import org.jetbrains.annotations.Nullable;
import org.joml.Matrix4f;
import org.joml.Vector3f;
import org.lwjgl.opengl.GL11;

import java.util.function.Consumer;

final class OWManuscriptVolume {

    static final int SPINE = 234;
    static final int PAGE_W = 210;
    static final int PAGE_TOP = 3;
    static final int PAGE_H = 238;
    static final int PAGE_TEXELS_W = 210;
    static final int PAGE_TEXELS_H = 119;
    static final int ATLAS = 512;
    static final ResourceLocation TEXTURE = OWManuscriptCanvas.texture("gui/manuscript/book.png");

    private static final int BOARD_W = 232;
    private static final int BOARD_TOP = -13;
    private static final int BOARD_H = 264;
    private static final float BOARD_DEPTH = 5.0F;
    private static final float STACK_DEPTH = 16.0F;
    private static final float STACK_INSET = 2.0F;
    private static final float GEM = 24.0F;
    private static final float GEM_HEIGHT = 5.0F;
    private static final float CLASP_LENGTH = 44.0F;
    private static final float CLASP_WIDTH = 16.0F;
    private static final float CLASP_HEIGHT = 3.0F;
    private static final float JADE_REACH = 2.0F;
    private static final float CAMERA = 900.0F;
    private static final float CAMERA_LOW_Y = 450.0F;
    private static final float CAMERA_LEAF_Y = 170.0F;
    private static final float LEAF_GAP = 0.35F;
    private static final float LEAF_DELAY = 0.24F;
    private static final float STACK_GAP = 1.5F;
    private static final float LIGHT_STEPS = 3.0F;
    private static final float LIGHT_STEP = 0.1F;
    private static final float OPENING_TILT = 52.0F;
    private static final float OPENING_RECOIL = 230.0F;
    private static final float OPENING_SHRINK = 0.35F;
    private static final float DEPTH_RANGE = 1200.0F;
    private static final float SWAY_X = 9.0F;
    private static final float SWAY_LIFT = 3.0F;
    private static final float SWAY_DEGREES = 1.2F;

    private static final Face FRONT = new Face(0, 120, 116, 132);
    private static final Face LINING = new Face(120, 120, 116, 132);
    private static final Face BACKBONE = new Face(400, 120, 24, 132);
    private static final Face STACK_EDGE = new Face(240, 120, 105, STACK_DEPTH / 2.0F);
    private static final Face BOARD_EDGE = new Face(240, 140, 132, 4);
    private static final Face GEM_FACE = new Face(240, 150, 12, 12);
    private static final Face CLASP_ACROSS = new Face(256, 150, 22, 8);
    private static final Face CLASP_DOWN = new Face(256, 164, 8, 22);
    private static final Face JADE_EDGE = new Face(282, 150, 22, 4);

    private record Face(float u, float v, float w, float h) {
    }

    interface Paper {
        void bind();

        float u(float x);

        float v(float y);
    }

    private static final Paper PARCHMENT = new Paper() {
        @Override
        public void bind() {
            RenderSystem.setShaderTexture(0, TEXTURE);
        }

        @Override
        public float u(float x) {
            return (x - SPINE + PAGE_W) / 2.0F / ATLAS;
        }

        @Override
        public float v(float y) {
            return (y - PAGE_TOP) / 2.0F / ATLAS;
        }
    };

    private final Matrix4f pose = new Matrix4f();
    private final Matrix4f sway = new Matrix4f();
    private final Vector3f point = new Vector3f();
    private float cameraX = SPINE;
    private float cameraY = CAMERA_LOW_Y;

    static Paper parchment() {
        return PARCHMENT;
    }

    static Paper captured(RenderTarget target, float originX, float originY, float pixels) {
        return new Paper() {
            @Override
            public void bind() {
                RenderSystem.setShaderTexture(0, target.getColorTextureId());
            }

            @Override
            public float u(float x) {
                return (originX + x * pixels) / target.width;
            }

            @Override
            public float v(float y) {
                return 1.0F - (originY + y * pixels) / target.height;
            }
        };
    }

    void look(float x, float y) {
        cameraX = SPINE + x;
        cameraY = CAMERA_LOW_Y + y;
    }

    Matrix4f sway(float amount) {
        float centerY = PAGE_TOP + PAGE_H / 2.0F;
        return sway.translation(SPINE + amount * SWAY_X, centerY - Math.abs(amount) * SWAY_LIFT, 0.0F)
                .rotateZ((float) Math.toRadians(amount * SWAY_DEGREES))
                .translate(-SPINE, -centerY, 0.0F);
    }

    void renderBinding(float originX, float originY, float scale) {
        pose.set(sway);
        scene(originX, originY, scale, cameraY, () -> {
            half(1);
            half(-1);
        });
    }

    void renderPages(float originX, float originY, float scale, Paper left, Paper right) {
        pose.set(sway);
        scene(originX, originY, scale, cameraY, () -> {
            page(-1, left);
            page(1, right);
        });
    }

    void renderTurn(float originX, float originY, float scale, Paper before, Paper after, int leaves, boolean forward, float progress) {
        pose.set(sway);
        scene(originX, originY, scale, cameraY, () -> {
            page(-1, forward ? before : after);
            page(1, forward ? after : before);
        });
        scene(originX, originY, scale, CAMERA_LEAF_Y, () -> {
            for (int i = 0; i < leaves; i++) {
                float turned = Mth.clamp(progress * (1.0F + (leaves - 1) * LEAF_DELAY) - i * LEAF_DELAY, 0.0F, 1.0F);
                int rank = forward ? i : leaves - 1 - i;
                Paper front = rank == 0 ? forward ? before : after : null;
                Paper back = rank == leaves - 1 ? forward ? after : before : null;
                leaf(front, back, forward ? turned : 1.0F - turned, (leaves - rank) * LEAF_GAP, (rank + 1) * LEAF_GAP);
            }
        });
    }

    void renderOpening(float originX, float originY, float scale, Paper pages, float progress) {
        float rise = ease(Mth.clamp(progress / 0.6F, 0.0F, 1.0F));
        float swing = ease(Mth.clamp((progress - 0.22F) / 0.78F, 0.0F, 1.0F));
        float closed = 1.0F - swing;
        float centerY = PAGE_TOP + PAGE_H / 2.0F;
        float size = 1.0F - OPENING_SHRINK * (1.0F - rise);
        Matrix4f body = new Matrix4f()
                .translate(SPINE, centerY + (1.0F - rise) * 130.0F, -OPENING_RECOIL * Mth.sin(swing * Mth.PI))
                .rotateX((float) Math.toRadians(OPENING_TILT) * (1.0F - rise * 0.55F - swing * 0.45F))
                .scale(size)
                .translate(-SPINE - closed * PAGE_W / 2.0F, -centerY, 0.0F);
        Matrix4f cover = new Matrix4f(body)
                .translate(SPINE, 0.0F, 0.0F)
                .rotateY(closed * Mth.PI)
                .translate(-SPINE, 0.0F, 0.0F);
        scene(originX, originY, scale, Mth.lerp(swing, CAMERA_LEAF_Y, cameraY), () -> {
            pose.set(body);
            half(1);
            page(1, pages);
            pose.set(cover);
            half(-1);
            page(-1, pages);
            hinge(body, cover);
        });
    }

    static float ease(float t) {
        return t < 0.5F ? 4.0F * t * t * t : 1.0F - (float) Math.pow(-2.0F * t + 2.0F, 3.0D) / 2.0F;
    }

    private void scene(float originX, float originY, float scale, float eyeY, Runnable drawing) {
        Window window = Minecraft.getInstance().getWindow();
        float w = window.getGuiScaledWidth();
        float h = window.getGuiScaledHeight();
        Matrix4f projection = new Matrix4f().zero();
        projection.m00(2.0F * scale / w);
        projection.m20((1.0F - 2.0F * (originX + scale * cameraX) / w) / CAMERA);
        projection.m30(2.0F * originX / w - 1.0F);
        projection.m11(-2.0F * scale / h);
        projection.m21((2.0F * (originY + scale * eyeY) / h - 1.0F) / CAMERA);
        projection.m31(1.0F - 2.0F * originY / h);
        projection.m22(-1.0F / DEPTH_RANGE);
        projection.m23(-1.0F / CAMERA);
        projection.m33(1.0F);
        RenderSystem.backupProjectionMatrix();
        RenderSystem.setProjectionMatrix(projection, VertexSorting.ORTHOGRAPHIC_Z);
        RenderSystem.getModelViewStack().pushMatrix().identity();
        RenderSystem.applyModelViewMatrix();
        RenderSystem.setShader(GameRenderer::getPositionTexColorShader);
        RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
        RenderSystem.disableBlend();
        RenderSystem.disableCull();
        RenderSystem.enableDepthTest();
        RenderSystem.depthFunc(GL11.GL_LEQUAL);
        RenderSystem.depthMask(true);
        RenderSystem.clear(GL11.GL_DEPTH_BUFFER_BIT, Minecraft.ON_OSX);
        try {
            drawing.run();
        } finally {
            RenderSystem.clear(GL11.GL_DEPTH_BUFFER_BIT, Minecraft.ON_OSX);
            RenderSystem.enableCull();
            RenderSystem.enableBlend();
            RenderSystem.getModelViewStack().popMatrix();
            RenderSystem.applyModelViewMatrix();
            RenderSystem.restoreProjectionMatrix();
        }
    }

    private static void mesh(Consumer<BufferBuilder> content) {
        BufferBuilder buffer = Tesselator.getInstance().begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_TEX_COLOR);
        content.accept(buffer);
        MeshData data = buffer.build();
        if (data != null) BufferUploader.drawWithShader(data);
    }

    private void vertex(BufferBuilder buffer, float x, float y, float z, float u, float v, float light) {
        pose.transformPosition(x, y, z, point);
        buffer.addVertex(point.x, point.y, point.z).setUv(u, v).setColor(light, light, light, 1.0F);
    }

    private void quad(BufferBuilder buffer, Face face, float light, float x0, float y0, float z0, float x1, float y1, float z1,
                      float x2, float y2, float z2, float x3, float y3, float z3) {
        float u0 = face.u / ATLAS;
        float v0 = face.v / ATLAS;
        float u1 = (face.u + face.w) / ATLAS;
        float v1 = (face.v + face.h) / ATLAS;
        vertex(buffer, x0, y0, z0, u0, v0, light);
        vertex(buffer, x1, y1, z1, u1, v0, light);
        vertex(buffer, x2, y2, z2, u1, v1, light);
        vertex(buffer, x3, y3, z3, u0, v1, light);
    }

    private void box(BufferBuilder buffer, Face top, Face side, Face under, float x0, float y0, float z0, float x1, float y1, float z1) {
        quad(buffer, top, 1.0F, x0, y0, z1, x1, y0, z1, x1, y1, z1, x0, y1, z1);
        quad(buffer, under, 1.0F, x0, y0, z0, x1, y0, z0, x1, y1, z0, x0, y1, z0);
        quad(buffer, side, 0.88F, x0, y1, z1, x1, y1, z1, x1, y1, z0, x0, y1, z0);
        quad(buffer, side, 0.7F, x0, y0, z1, x1, y0, z1, x1, y0, z0, x0, y0, z0);
        quad(buffer, side, 0.78F, x0, y0, z1, x0, y1, z1, x0, y1, z0, x0, y0, z0);
        quad(buffer, side, 0.78F, x1, y0, z1, x1, y1, z1, x1, y1, z0, x1, y0, z0);
    }

    private void half(int side) {
        RenderSystem.setShaderTexture(0, TEXTURE);
        mesh(buffer -> {
            box(buffer, LINING, BOARD_EDGE, FRONT,
                    SPINE, BOARD_TOP, -STACK_DEPTH - BOARD_DEPTH, SPINE + side * BOARD_W, BOARD_TOP + BOARD_H, -STACK_DEPTH);
            box(buffer, page(side), STACK_EDGE, page(side),
                    SPINE, PAGE_TOP + STACK_INSET, -STACK_DEPTH, SPINE + side * (PAGE_W - STACK_INSET), PAGE_TOP + PAGE_H - STACK_INSET, -STACK_GAP);
            float outer = SPINE + side * (BOARD_W + JADE_REACH);
            float top = BOARD_TOP - JADE_REACH;
            float bottom = BOARD_TOP + BOARD_H + JADE_REACH;
            jade(buffer, GEM_FACE, outer, side * GEM, top, GEM, GEM_HEIGHT);
            jade(buffer, GEM_FACE, outer, side * GEM, bottom, -GEM, GEM_HEIGHT);
            jade(buffer, CLASP_ACROSS, outer, side * CLASP_LENGTH, top, CLASP_WIDTH, CLASP_HEIGHT);
            jade(buffer, CLASP_ACROSS, outer, side * CLASP_LENGTH, bottom, -CLASP_WIDTH, CLASP_HEIGHT);
            jade(buffer, CLASP_DOWN, outer, side * CLASP_WIDTH, top, CLASP_LENGTH, CLASP_HEIGHT);
            jade(buffer, CLASP_DOWN, outer, side * CLASP_WIDTH, bottom, -CLASP_LENGTH, CLASP_HEIGHT);
        });
    }

    private void jade(BufferBuilder buffer, Face face, float outerX, float width, float outerY, float height, float thickness) {
        box(buffer, face, JADE_EDGE, face, Math.min(outerX, outerX - width), Math.min(outerY, outerY + height),
                -STACK_DEPTH - BOARD_DEPTH - thickness, Math.max(outerX, outerX - width), Math.max(outerY, outerY + height), -STACK_DEPTH + thickness);
    }

    private static Face page(int side) {
        float inner = PAGE_TEXELS_W / 2.0F + side * 12.0F;
        return new Face(inner, 6.0F, side * 84.0F, PAGE_TEXELS_H - 12.0F);
    }

    private void hinge(Matrix4f body, Matrix4f cover) {
        float under = STACK_DEPTH + BOARD_DEPTH;
        Vector3f a = body.transformPosition(new Vector3f(SPINE, BOARD_TOP, -under));
        Vector3f b = cover.transformPosition(new Vector3f(SPINE, BOARD_TOP, -under));
        Vector3f c = cover.transformPosition(new Vector3f(SPINE, BOARD_TOP + BOARD_H, -under));
        Vector3f d = body.transformPosition(new Vector3f(SPINE, BOARD_TOP + BOARD_H, -under));
        pose.identity();
        RenderSystem.setShaderTexture(0, TEXTURE);
        mesh(buffer -> quad(buffer, BACKBONE, 1.0F, a.x, a.y, a.z, b.x, b.y, b.z, c.x, c.y, c.z, d.x, d.y, d.z));
    }

    private void page(int side, Paper paper) {
        paper.bind();
        mesh(buffer -> {
            float edge = SPINE + side * PAGE_W;
            float bottom = PAGE_TOP + PAGE_H;
            vertex(buffer, SPINE, PAGE_TOP, 0.0F, paper.u(SPINE), paper.v(PAGE_TOP), 1.0F);
            vertex(buffer, edge, PAGE_TOP, 0.0F, paper.u(edge), paper.v(PAGE_TOP), 1.0F);
            vertex(buffer, edge, bottom, 0.0F, paper.u(edge), paper.v(bottom), 1.0F);
            vertex(buffer, SPINE, bottom, 0.0F, paper.u(SPINE), paper.v(bottom), 1.0F);
        });
    }

    private void leaf(@Nullable Paper front, @Nullable Paper back, float turned, float rightHeight, float leftHeight) {
        float eased = Mth.lerp(0.5F, turned, ease(turned));
        float angle = Mth.PI * eased;
        float height = Mth.lerp(eased, rightHeight, leftHeight);
        boolean showsFront = Mth.cos(angle) * CAMERA > Mth.sin(angle) * (cameraX - SPINE);
        Paper paper = showsFront ? front : back;
        leafFace(paper == null ? PARCHMENT : paper, showsFront ? 1 : -1, angle, height);
    }

    private void leafFace(Paper paper, int side, float angle, float height) {
        float x = SPINE + Mth.cos(angle) * PAGE_W;
        float z = height + Mth.sin(angle) * PAGE_W;
        float bottom = PAGE_TOP + PAGE_H;
        float edge = SPINE + side * PAGE_W;
        float light = 1.0F - Math.round(Mth.sin(angle) * LIGHT_STEPS) * LIGHT_STEP;
        paper.bind();
        mesh(buffer -> {
            vertex(buffer, SPINE, PAGE_TOP, height, paper.u(SPINE), paper.v(PAGE_TOP), light);
            vertex(buffer, x, PAGE_TOP, z, paper.u(edge), paper.v(PAGE_TOP), light);
            vertex(buffer, x, bottom, z, paper.u(edge), paper.v(bottom), light);
            vertex(buffer, SPINE, bottom, height, paper.u(SPINE), paper.v(bottom), light);
        });
    }
}
