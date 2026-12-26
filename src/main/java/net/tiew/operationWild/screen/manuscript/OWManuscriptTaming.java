package net.tiew.operationWild.screen.manuscript;

import net.minecraft.ChatFormatting;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.ItemLike;
import net.tiew.operationWild.client.OWClientManuscript;
import net.tiew.operationWild.core.OWTags;
import net.tiew.operationWild.entity.OWEntity;
import net.tiew.operationWild.entity.OWEntityRegistry;
import net.tiew.operationWild.entity.breakout.OWBreakLevel;
import net.tiew.operationWild.entity.taming.OWAggressiveTaming;
import net.tiew.operationWild.item.OWItems;
import net.tiew.operationWild.manuscript.OWManuscriptSpecies;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;

final class OWManuscriptTaming extends OWManuscriptSpeciesChapter {

    private static final int CENTER = RIGHT + PAGE_W / 2;
    private static final int STEP_Y = TOP + 28;
    private static final int STEP_H = 60;
    private static final int CELL_Y = 13;
    private static final int CELL_W = 34;
    private static final int CELL_H = 38;
    private static final int CELL_GAP = 4;
    private static final int CYCLE_MILLIS = 1200;

    private record Ammo(Supplier<? extends EntityType<?>> projectile, Supplier<? extends ItemLike> ammo,
                        Supplier<? extends ItemLike> weapon, int power) {
    }

    private record Wall(ItemLike block, int tier) {
    }

    private record Sheet(OWManuscriptSpecies species, OWEntity probe, List<Ammo> ammo, List<ItemStack> foods) {
    }

    private static final List<Ammo> AMMO = List.of(
            new Ammo(OWEntityRegistry.SLINGSHOT_PROJECTILE, () -> Items.COBBLESTONE, OWItems.PRIMITIVE_SLINGSHOT, 35),
            new Ammo(OWEntityRegistry.TRANQUILIZER_WOODEN_STINGER, OWItems.TRANQUILIZER_WOODEN_STINGER, OWItems.MAYA_BLOWPIPE, 60),
            new Ammo(OWEntityRegistry.TRANQUILIZER_ARROW, OWItems.TRANQUILIZER_ARROW, OWItems.IVORY_BOW, 60),
            new Ammo(OWEntityRegistry.TRANQUILIZER_DART, OWItems.TRANQUILIZER_DART, OWItems.SYRINGE_RIFLE, 120),
            new Ammo(OWEntityRegistry.TRANQUILIZER_DART, OWItems.CONCENTRATED_TRANQUILIZER_DART, OWItems.SYRINGE_RIFLE, 160));

    private static final List<Wall> WALLS = List.of(
            new Wall(Items.HAY_BLOCK, OWBreakLevel.SOFT),
            new Wall(Items.OAK_PLANKS, OWBreakLevel.WOOD),
            new Wall(Items.STONE_BRICKS, OWBreakLevel.STONE),
            new Wall(Items.IRON_BLOCK, OWBreakLevel.METAL),
            new Wall(Items.OBSIDIAN, OWBreakLevel.OBSIDIAN));

    private Sheet sheet;

    OWManuscriptTaming(OWManuscriptScreen book) {
        super(book, OWManuscriptSpecies.all());
    }

    @Override
    protected boolean isNew(OWManuscriptSpecies entry) {
        return false;
    }

    @Override
    protected Component header() {
        return OWManuscriptSection.TAMING.label();
    }

    @Override
    protected void onSelected(OWManuscriptSpecies entry) {
    }

    private Sheet sheet(OWManuscriptSpecies entry) {
        if (sheet != null && sheet.species() == entry) return sheet;
        OWEntity probe = book.figures().probe(entry);
        if (probe == null) return null;
        List<EntityType<?>> projectiles = probe.getValidTamingProjectiles();
        List<ItemStack> foods = new ArrayList<>();
        for (Item item : BuiltInRegistries.ITEM) {
            ItemStack stack = new ItemStack(item);
            if (probe.tamingFoodTier(stack) == 1) foods.add(stack);
        }
        sheet = new Sheet(entry, probe, AMMO.stream().filter(ammo -> projectiles.contains(ammo.projectile().get())).toList(), foods);
        return sheet;
    }

    @Override
    protected void renderSheet(OWManuscriptCanvas canvas, OWManuscriptSpecies entry, float seconds) {
        Sheet current = sheet(entry);
        canvas.title(name(entry), CENTER, TOP + 3, PAGE_W - 60, OWManuscriptCanvas.INK);
        if (OWClientManuscript.isKnown(entry.id())) canvas.tick(CENTER + PAGE_W / 2 - 24, TOP + 1);
        if (current == null) return;
        OWManuscriptBestiary.renderHabitat(canvas, entry, TOP + 15);
        renderAmmo(canvas, current, STEP_Y);
        renderWalls(canvas, current, STEP_Y + STEP_H);
        renderFood(canvas, current, STEP_Y + STEP_H * 2);
    }

    private static void renderStep(OWManuscriptCanvas canvas, int number, String key, int y) {
        canvas.label(Component.literal(Integer.toString(number)), RIGHT + 4, y + 3, 10, OWManuscriptCanvas.INK_RED);
        canvas.label(Component.translatable("ow.manuscript.step." + key), RIGHT + 12, y + 3, PAGE_W - 90, OWManuscriptCanvas.INK);
        if (canvas.over(RIGHT, y, PAGE_W, CELL_Y)) canvas.tooltip(Component.translatable("ow.manuscript.step." + key + ".hint"));
    }

    private static int cellX(int index) {
        return RIGHT + index * (CELL_W + CELL_GAP);
    }

    private static boolean renderCell(OWManuscriptCanvas canvas, int index, int y, ItemStack stack, Component caption) {
        int x = cellX(index);
        boolean hovered = canvas.over(x, y + CELL_Y, CELL_W, CELL_H);
        canvas.cell(x, y + CELL_Y, CELL_W, CELL_H, hovered, false);
        canvas.item(stack, x + CELL_W / 2.0F - 10.0F, y + CELL_Y + 3, 1.25F);
        canvas.labelCentered(caption, x + CELL_W / 2.0F, y + CELL_Y + 28, CELL_W - 4, OWManuscriptCanvas.INK);
        return hovered;
    }

    private static void renderAmmo(OWManuscriptCanvas canvas, Sheet sheet, int y) {
        renderStep(canvas, 1, "sedate", y);
        for (int i = 0; i < sheet.ammo().size(); i++) {
            Ammo ammo = sheet.ammo().get(i);
            int shots = Mth.ceil(sheet.species().somnolence() / (ammo.power() * sheet.probe().sedativeResistanceFactor()));
            ItemStack stack = new ItemStack(ammo.ammo().get());
            if (renderCell(canvas, i, y, stack, Component.literal("×" + shots))) {
                canvas.tooltip(stack, List.of(new ItemStack(ammo.weapon().get()).getHoverName().copy().withStyle(ChatFormatting.GRAY)));
            }
        }
    }

    private static void renderWalls(OWManuscriptCanvas canvas, Sheet sheet, int y) {
        renderStep(canvas, 2, "contain", y);
        canvas.labelRight(Component.translatable("ow.manuscript.flees", OWAggressiveTaming.FLEE_THRESHOLD), RIGHT + PAGE_W - 4, y + 3, OWManuscriptCanvas.INK_SOFT);
        int level = sheet.probe().blockBreakLevel();
        for (int i = 0; i < WALLS.size(); i++) {
            Wall wall = WALLS.get(i);
            boolean holds = !OWBreakLevel.canBreak(level, wall.tier());
            ItemStack stack = new ItemStack(wall.block());
            boolean hovered = renderCell(canvas, i, y, stack, Component.empty());
            int x = cellX(i);
            if (holds) canvas.tick(x + CELL_W / 2 - 6, y + CELL_Y + 25);
            else canvas.cross(x + CELL_W / 2 - 4, y + CELL_Y + 27);
            if (hovered) {
                canvas.tooltip(stack, List.of(Component.translatable(holds ? "ow.manuscript.holds" : "ow.manuscript.breaks")
                        .withStyle(holds ? ChatFormatting.GREEN : ChatFormatting.RED)));
            }
        }
    }

    private static void renderFood(OWManuscriptCanvas canvas, Sheet sheet, int y) {
        renderStep(canvas, 3, "feed", y);
        Component reward = Component.literal("+" + (int) sheet.probe().getTamingExperience());
        canvas.labelRight(reward, RIGHT + PAGE_W - 4, y + 3, OWManuscriptCanvas.INK_GREEN);
        float iconX = RIGHT + PAGE_W - 16 - canvas.labelWidth(reward);
        canvas.tamingIcon(iconX, y + 1);
        if (canvas.over(iconX, y, RIGHT + PAGE_W - iconX, CELL_Y)) canvas.tooltip(Component.translatable("ow.manuscript.reward"));
        int index = 0;
        Item best = sheet.probe().favoriteFoodTier3();
        Item good = sheet.probe().favoriteFoodTier2();
        if (best != null) renderMeal(canvas, sheet, index++, y, new ItemStack(best), 3, List.of());
        if (good != null) renderMeal(canvas, sheet, index++, y, new ItemStack(good), 2, List.of());
        if (!sheet.foods().isEmpty()) renderMeal(canvas, sheet, index++, y, cycle(sheet.foods()), 1, sheet.foods());
        List<ItemStack> sleepy = sleepyFoods();
        if (!sleepy.isEmpty()) {
            ItemStack stack = cycle(sleepy);
            if (renderCell(canvas, index, y, stack, Component.literal("zZ"))) {
                canvas.tooltip(stack, List.of(Component.translatable("ow.manuscript.sleepy").withStyle(ChatFormatting.GRAY)));
            }
        }
    }

    private static void renderMeal(OWManuscriptCanvas canvas, Sheet sheet, int index, int y, ItemStack stack, int tier, List<ItemStack> others) {
        int most = Mth.positiveCeilDiv(sheet.species().foodMax(), tier);
        int least = Mth.positiveCeilDiv(sheet.species().foodMin(), tier);
        Component amount = Component.literal(least == most ? "×" + most : least + "-" + most);
        if (!renderCell(canvas, index, y, stack, amount)) return;
        List<Component> extra = new ArrayList<>();
        others.stream().filter(other -> other != stack).limit(8)
                .forEach(other -> extra.add(other.getHoverName().copy().withStyle(ChatFormatting.GRAY)));
        canvas.tooltip(stack, extra);
    }

    private static List<ItemStack> sleepyFoods() {
        List<ItemStack> foods = new ArrayList<>();
        BuiltInRegistries.ITEM.getTagOrEmpty(OWTags.Items.SOMNOLENCE_FOOD).forEach(holder -> foods.add(new ItemStack(holder)));
        return foods;
    }

    private static ItemStack cycle(List<ItemStack> stacks) {
        return stacks.get((int) (net.minecraft.Util.getMillis() / CYCLE_MILLIS % stacks.size()));
    }
}
