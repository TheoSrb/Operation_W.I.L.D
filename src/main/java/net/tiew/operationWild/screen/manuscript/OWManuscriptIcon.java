package net.tiew.operationWild.screen.manuscript;

import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ItemLike;
import net.tiew.operationWild.entity.OWEntityRegistry;

@FunctionalInterface
interface OWManuscriptIcon {

    OWManuscriptIcon EMBLEM = (canvas, x, y, size) -> canvas.emblem(x, y, 1);
    OWManuscriptIcon HEAD = (canvas, x, y, size) -> canvas.head(OWEntityRegistry.TIGER.get(), x, y, size * 1.25F, true);
    OWManuscriptIcon HANGER = (canvas, x, y, size) -> canvas.sheetIcon(176, 18, 16, 12, x, y, size);
    OWManuscriptIcon GEAR = (canvas, x, y, size) -> canvas.sheetIcon(177, 81, 14, 14, x, y, size * 0.875F);

    void draw(OWManuscriptCanvas canvas, float centerX, float centerY, float size);

    static OWManuscriptIcon item(java.util.function.Supplier<? extends ItemLike> item) {
        return (canvas, x, y, size) -> canvas.itemCentered(new ItemStack(item.get()), x, y, size);
    }
}
