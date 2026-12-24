package net.tiew.operationWild.screen.manuscript;

import org.jetbrains.annotations.Nullable;

final class OWManuscriptShowcase {

    private static final float START_YAW = 35.0F;
    private static final float SPIN_PER_SECOND = 14.0F;
    private static final float DRAG_GAIN = 1.4F;
    private static final int PADDING = 9;

    private final int x;
    private final int y;
    private final int w;
    private final int h;
    private float yaw = START_YAW;
    private boolean grabbed;

    OWManuscriptShowcase(int x, int y, int w, int h) {
        this.x = x;
        this.y = y;
        this.w = w;
        this.h = h;
    }

    void render(OWManuscriptCanvas canvas, OWManuscriptFigures.@Nullable Figure figure, boolean known, float seconds) {
        canvas.frame(x, y, w, h);
        if (figure == null) return;
        if (!grabbed) yaw += seconds * SPIN_PER_SECOND;
        canvas.figure(figure, x + w / 2.0F, y + h / 2.0F, w - PADDING * 2, h - PADDING * 2, yaw, true, known);
        if (!known) canvas.question(x + w / 2.0F, y + h / 2.0F, 3.0F);
    }

    void face() {
        yaw = START_YAW;
        grabbed = false;
    }

    boolean drag(double mouseX, double mouseY, double deltaX) {
        if (mouseX < x || mouseX >= x + w || mouseY < y || mouseY >= y + h) return false;
        grabbed = true;
        yaw -= (float) deltaX * DRAG_GAIN;
        return true;
    }
}
