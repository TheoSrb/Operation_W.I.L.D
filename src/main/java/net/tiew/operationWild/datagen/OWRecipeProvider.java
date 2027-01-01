package net.tiew.operationWild.datagen;

import net.minecraft.core.HolderLookup;
import net.minecraft.data.PackOutput;
import net.minecraft.data.recipes.*;
import net.minecraft.tags.ItemTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.AbstractCookingRecipe;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.block.Blocks;
import net.neoforged.neoforge.common.Tags;
import net.neoforged.neoforge.common.conditions.IConditionBuilder;
import net.tiew.operationWild.OperationWild;
import net.tiew.operationWild.block.OWBlocks;
import net.tiew.operationWild.core.OWTags;
import net.tiew.operationWild.item.OWItems;

import java.util.List;
import java.util.concurrent.CompletableFuture;

public class OWRecipeProvider extends RecipeProvider implements IConditionBuilder {
    public OWRecipeProvider(PackOutput output, CompletableFuture<HolderLookup.Provider> future) {
        super(output, future);
    }

    private static void shaped(RecipeOutput output, RecipeCategory category, ItemLike result, int count, ItemLike unlock, String suffix, String[] rows, Object... keys) {
        ShapedRecipeBuilder builder = ShapedRecipeBuilder.shaped(category, result, count);
        for (String row : rows) builder.pattern(row);
        for (int i = 0; i < keys.length; i += 2) builder.define((Character) keys[i], ingredient(keys[i + 1]));
        builder.unlockedBy(getHasName(unlock), has(unlock));
        if (suffix.isEmpty()) builder.save(output);
        else builder.save(output, OperationWild.MOD_ID + ":" + getItemName(result) + suffix);
    }

    @SuppressWarnings("unchecked")
    private static Ingredient ingredient(Object source) {
        if (source instanceof Ingredient ingredient) return ingredient;
        if (source instanceof TagKey<?> tag) return Ingredient.of((TagKey<Item>) tag);
        return Ingredient.of((ItemLike) source);
    }

    private static void convert(RecipeOutput output, ItemLike part, ItemLike result, int count) {
        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, result, count)
                .requires(part)
                .unlockedBy(getHasName(part), has(part))
                .save(output, OperationWild.MOD_ID + ":" + getItemName(result) + "_from_" + getItemName(part));
    }

    private void craftedGearRecipes(RecipeOutput output) {
        ItemLike fiber = OWItems.PLANT_FIBER.get();
        ItemLike thickLeather = OWItems.THICK_LEATHER.get();
        ItemLike veryThickLeather = OWItems.VERY_THICK_LEATHER.get();
        ItemLike giantBone = OWItems.GIANT_BONE.get();

        shaped(output, RecipeCategory.COMBAT, OWItems.PRIMITIVE_DIVING_HELMET.get(), 1, Items.COPPER_INGOT, "",
                new String[]{"CCC", "CGC", "ICI"}, 'C', Items.COPPER_INGOT, 'G', Items.GLASS, 'I', Items.IRON_INGOT);
        shaped(output, RecipeCategory.COMBAT, OWItems.PRIMITIVE_DIVING_CHESTPLATE.get(), 1, thickLeather, "",
                new String[]{"C C", "TIT", "TCT"}, 'C', Items.COPPER_INGOT, 'I', Items.IRON_INGOT, 'T', thickLeather);
        shaped(output, RecipeCategory.COMBAT, OWItems.PRIMITIVE_DIVING_LEGGINGS.get(), 1, thickLeather, "",
                new String[]{"TCT", "T T", "C C"}, 'C', Items.COPPER_INGOT, 'T', thickLeather);
        shaped(output, RecipeCategory.COMBAT, OWItems.PRIMITIVE_DIVING_BOOTS.get(), 1, thickLeather, "",
                new String[]{"T T", "C C", "I I"}, 'C', Items.COPPER_INGOT, 'I', Items.IRON_INGOT, 'T', thickLeather);

        shaped(output, RecipeCategory.TOOLS, OWItems.PRIMITIVE_SICKLE.get(), 1, OWItems.MOOSE_ANTLER.get(), "",
                new String[]{"A ", "F ", "* "}, 'A', OWItems.MOOSE_ANTLER.get(), 'F', fiber, '*', Items.STICK);
        shaped(output, RecipeCategory.TOOLS, OWItems.MANTIS_SICKLE.get(), 1, OWItems.MANTIS_ARM.get(), "",
                new String[]{"M ", "F ", "* "}, 'M', OWItems.MANTIS_ARM.get(), 'F', fiber, '*', Items.STICK);
        shaped(output, RecipeCategory.TOOLS, OWItems.BEAVER_CHAINSAW.get(), 1, OWItems.BEAVER_TOOTH.get(), "",
                new String[]{" TS", "FST", "PF "}, 'T', OWItems.BEAVER_TOOTH.get(), 'S', OWItems.STEEL_INGOT.get(), 'F', fiber, 'P', Items.PISTON);
        shaped(output, RecipeCategory.TOOLS, OWItems.CRAB_CLAW_WRENCH.get(), 1, OWItems.SPIDER_CRAB_CLAW.get(), "",
                new String[]{" FC", " *F", "*  "}, 'C', OWItems.SPIDER_CRAB_CLAW.get(), 'F', fiber, '*', Items.STICK);

        shaped(output, RecipeCategory.COMBAT, OWItems.CASSOWARY_SPEAR.get(), 1, OWItems.CASSOWARY_SPUR.get(), "",
                new String[]{"FC", "SF"}, 'F', fiber, 'C', OWItems.CASSOWARY_SPUR.get(), 'S', OWItems.PRIMITIVE_SPEAR.get());
        shaped(output, RecipeCategory.COMBAT, OWItems.PRIMITIVE_JAVELIN.get(), 2, OWItems.MANTA_STING.get(), "",
                new String[]{" FD", " *F", "*  "}, 'D', OWItems.MANTA_STING.get(), 'F', fiber, '*', Items.STICK);
        shaped(output, RecipeCategory.TOOLS, OWItems.PRIMITIVE_LASSO.get(), 1, OWItems.CHAMELEON_TONGUE.get(), "",
                new String[]{"TT", "FL"}, 'T', OWItems.CHAMELEON_TONGUE.get(), 'F', fiber, 'L', thickLeather);
        shaped(output, RecipeCategory.TOOLS, OWItems.NIGHT_VISION_BINOCULARS.get(), 1, OWItems.OWL_EYE.get(), "",
                new String[]{"O O", "PFP", "G G"}, 'O', OWItems.OWL_EYE.get(), 'P', ItemTags.PLANKS, 'F', fiber, 'G', Items.GLASS);
        shaped(output, RecipeCategory.COMBAT, OWItems.SKINNING_KNIFE.get(), 1, OWItems.SCAVENGER_BEAK.get(), "",
                new String[]{"  B", " F ", "*  "}, 'B', OWItems.SCAVENGER_BEAK.get(), 'F', fiber, '*', Items.STICK);
        shaped(output, RecipeCategory.TOOLS, OWItems.GRAPPLING_HOOK.get(), 1, OWItems.HOOKED_TENTACLE.get(), "",
                new String[]{"FF ", "FTC", " C "}, 'F', fiber, 'T', OWItems.HOOKED_TENTACLE.get(), 'C', OWItems.FELINE_CLAW.get());
        shaped(output, RecipeCategory.TOOLS, OWItems.BURROWER_CLAWS.get(), 1, OWItems.MOLE_CLAW.get(), "",
                new String[]{"GGG", "LFL"}, 'G', OWItems.MOLE_CLAW.get(), 'L', thickLeather, 'F', fiber);
        shaped(output, RecipeCategory.COMBAT, OWItems.KANGAROO_BOOTS.get(), 1, OWItems.KANGAROO_FOOT.get(), "",
                new String[]{"L L", "PFP"}, 'L', thickLeather, 'P', OWItems.KANGAROO_FOOT.get(), 'F', fiber);
        shaped(output, RecipeCategory.TOOLS, OWItems.CHAMELEON_BALM.get(), 2, OWItems.CHAMELEON_ESSENCE.get(), "",
                new String[]{" F ", "LEL"}, 'F', fiber, 'L', Items.LEATHER, 'E', OWItems.CHAMELEON_ESSENCE.get());
        shaped(output, RecipeCategory.TOOLS, OWItems.ABYSSAL_LANTERN.get(), 1, OWItems.ANGLERFISH_LANTERN.get(), "",
                new String[]{"SS", "LF", " *"}, 'S', OWItems.STEEL_INGOT.get(), 'L', OWItems.ANGLERFISH_LANTERN.get(), 'F', fiber, '*', Items.STICK);
        shaped(output, RecipeCategory.TOOLS, OWItems.TOUCAN_FLUTE.get(), 1, OWItems.TOUCAN_BEAK.get(), "",
                new String[]{"BB", "FF"}, 'B', OWItems.TOUCAN_BEAK.get(), 'F', fiber);

        shaped(output, RecipeCategory.TRANSPORTATION, OWItems.GIRAFFE_PLATFORM.get(), 1, OWItems.GIRAFFE_SADDLE.get(), "",
                new String[]{"FSF", "PPP", "T T"}, 'F', fiber, 'S', OWItems.GIRAFFE_SADDLE.get(), 'P', ItemTags.PLANKS, 'T', thickLeather);
        shaped(output, RecipeCategory.TRANSPORTATION, OWItems.WHALE_PLATFORM.get(), 1, OWItems.WHALE_SADDLE.get(), "",
                new String[]{"FSF", "PPP", "VLV"}, 'F', fiber, 'S', OWItems.WHALE_SADDLE.get(), 'P', ItemTags.PLANKS, 'L', ItemTags.LOGS, 'V', veryThickLeather);

        shaped(output, RecipeCategory.FOOD, OWBlocks.MEAT_BLOCK.get(), 1, Items.BONE, "",
                new String[]{" M ", "MBM", " M "}, 'M', Tags.Items.FOODS_RAW_MEAT, 'B', Ingredient.of(Items.BONE, giantBone));
    }

    private void steelRecipes(RecipeOutput output) {
        ItemLike ingot = OWItems.STEEL_INGOT.get();
        ItemLike block = OWBlocks.STEEL_BLOCK.get();
        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, ingot)
                .requires(Items.IRON_INGOT)
                .requires(Items.COAL)
                .unlockedBy(getHasName(Items.IRON_INGOT), has(Items.IRON_INGOT)).save(output);
        shaped(output, RecipeCategory.BUILDING_BLOCKS, block, 1, ingot, "", new String[]{"SSS", "SSS", "SSS"}, 'S', ingot);
        convert(output, block, ingot, 9);
        shaped(output, RecipeCategory.MISC, OWItems.FUEL_CAN.get(), 2, OWItems.CRUDE_OIL.get(), "",
                new String[]{" S ", "OOO", "OOO"}, 'S', ingot, 'O', OWItems.CRUDE_OIL.get());
    }

    private void animalPartRecipes(RecipeOutput output) {
        String[] square = {"HH", "HH"};
        shaped(output, RecipeCategory.MISC, OWItems.THICK_LEATHER.get(), 1, Items.LEATHER, "", square, 'H', Items.LEATHER);
        convert(output, OWItems.VERY_THICK_LEATHER.get(), Items.LEATHER, 9);
        shaped(output, RecipeCategory.MISC, Items.LEATHER, 1, OWItems.SQUIRREL_HIDE.get(), "_from_squirrel_hide", square, 'H', OWItems.SQUIRREL_HIDE.get());
        shaped(output, RecipeCategory.MISC, Items.LEATHER, 1, OWItems.BOA_SHED.get(), "_from_boa_shed", square, 'H', OWItems.BOA_SHED.get());
        convert(output, OWItems.GIRAFFE_HIDE.get(), Items.LEATHER, 3);

        convert(output, OWItems.GIANT_BONE.get(), Items.BONE, 6);
        convert(output, OWItems.CENTIPEDE_CARAPACE.get(), OWItems.CHITIN.get(), 3);
        convert(output, OWItems.BATHYNOMUS_SHELL.get(), OWItems.CHITIN.get(), 2);
        convert(output, OWItems.SCORPION_CLAW.get(), OWItems.CHITIN.get(), 2);
        convert(output, OWItems.SPIDER_CRAB_CLAW.get(), OWItems.CHITIN.get(), 2);

        ShapelessRecipeBuilder.shapeless(RecipeCategory.COMBAT, OWItems.SEATITAN_RIVET.get(), 16)
                .requires(Items.IRON_INGOT).requires(Items.GUNPOWDER)
                .unlockedBy(getHasName(OWItems.SEATITAN_RIVETER_ARM.get()), has(OWItems.SEATITAN_RIVETER_ARM.get())).save(output);
        shaped(output, RecipeCategory.COMBAT, Items.ARROW, 2, OWItems.PORCUPINE_QUILL.get(), "_from_porcupine_quill",
                new String[]{"Q", "*", "P"}, 'Q', OWItems.PORCUPINE_QUILL.get(), '*', Items.STICK, 'P', Items.FEATHER);
        shaped(output, RecipeCategory.COMBAT, OWItems.VENOMOUS_ARROW.get(), 1, OWItems.SCORPION_STINGER.get(), "_from_sting",
                new String[]{"  D", " * ", "P  "}, 'D', Ingredient.of(OWItems.SCORPION_STINGER.get(), OWItems.MANTA_STING.get()), '*', Items.STICK, 'P', OWItems.PEACOCK_FEATHER.get());
        shaped(output, RecipeCategory.DECORATIONS, Items.CANDLE, 4, OWItems.WHALE_GREASE.get(), "_from_whale_grease",
                new String[]{"S", "G"}, 'S', Items.STRING, 'G', OWItems.WHALE_GREASE.get());
    }

    private void templeBrickRecipes(RecipeOutput output) {
        ItemLike bricks = OWBlocks.TEMPLE_BRICKS.get();
        ItemLike slab = OWBlocks.TEMPLE_BRICK_SLAB.get();
        ItemLike mossy = OWBlocks.MOSSY_TEMPLE_BRICKS.get();
        masonry(output, bricks, OWBlocks.TEMPLE_BRICK_STAIRS.get(), slab, OWBlocks.TEMPLE_BRICK_WALL.get());
        masonry(output, mossy, OWBlocks.MOSSY_TEMPLE_BRICK_STAIRS.get(), OWBlocks.MOSSY_TEMPLE_BRICK_SLAB.get(), OWBlocks.MOSSY_TEMPLE_BRICK_WALL.get());
        ShapelessRecipeBuilder.shapeless(RecipeCategory.BUILDING_BLOCKS, mossy).requires(bricks).requires(Items.VINE)
                .unlockedBy(getHasName(bricks), has(bricks)).save(output);
        SimpleCookingRecipeBuilder.smelting(Ingredient.of(bricks), RecipeCategory.BUILDING_BLOCKS, OWBlocks.CRACKED_TEMPLE_BRICKS.get(), 0.1F, 200)
                .unlockedBy(getHasName(bricks), has(bricks)).save(output);
        chiseledBuilder(RecipeCategory.BUILDING_BLOCKS, OWBlocks.CHISELED_TEMPLE_BRICKS.get(), Ingredient.of(slab))
                .unlockedBy(getHasName(slab), has(slab)).save(output);
        carve(output, OWBlocks.CHISELED_TEMPLE_BRICKS.get(), bricks, 1);
        carve(output, OWBlocks.TEMPLE_BLOCK.get(), bricks, 1);
    }

    private void masonry(RecipeOutput output, ItemLike bricks, ItemLike stairs, ItemLike slab, ItemLike wall) {
        stairBuilder(stairs, Ingredient.of(bricks)).unlockedBy(getHasName(bricks), has(bricks)).save(output);
        slab(output, RecipeCategory.BUILDING_BLOCKS, slab, bricks);
        wall(output, RecipeCategory.BUILDING_BLOCKS, wall, bricks);
        carve(output, stairs, bricks, 1);
        carve(output, slab, bricks, 2);
        carve(output, wall, bricks, 1);
    }

    private void ivoryRecipes(RecipeOutput recipeOutput) {
        ItemLike ivory = OWBlocks.IVORY_BLOCK.get();
        ItemLike smooth = OWBlocks.SMOOTH_IVORY.get();
        ItemLike smoothStairs = OWBlocks.SMOOTH_IVORY_STAIRS.get();
        ItemLike smoothSlab = OWBlocks.SMOOTH_IVORY_SLAB.get();
        ItemLike bricks = OWBlocks.IVORY_BRICKS.get();
        ItemLike brickStairs = OWBlocks.IVORY_BRICK_STAIRS.get();
        ItemLike brickSlab = OWBlocks.IVORY_BRICK_SLAB.get();
        ItemLike pillar = OWBlocks.IVORY_PILLAR.get();
        ItemLike chiseled = OWBlocks.CHISELED_IVORY_BLOCK.get();
        ItemLike frieze = OWBlocks.IVORY_FRIEZE.get();
        String hasIvory = getHasName(ivory);

        ShapedRecipeBuilder.shaped(RecipeCategory.BUILDING_BLOCKS, ivory)
                .pattern("DD")
                .pattern("DD")
                .define('D', OWItems.TUSK.get())
                .unlockedBy(getHasName(OWItems.TUSK.get()), has(OWItems.TUSK.get())).save(recipeOutput);

        SimpleCookingRecipeBuilder.smelting(Ingredient.of(ivory), RecipeCategory.BUILDING_BLOCKS, smooth, 0.1F, 200)
                .unlockedBy(hasIvory, has(ivory)).save(recipeOutput);
        ShapedRecipeBuilder.shaped(RecipeCategory.BUILDING_BLOCKS, bricks, 4)
                .pattern("II")
                .pattern("II")
                .define('I', ivory)
                .unlockedBy(hasIvory, has(ivory)).save(recipeOutput);
        ShapedRecipeBuilder.shaped(RecipeCategory.BUILDING_BLOCKS, pillar, 2)
                .pattern("I")
                .pattern("I")
                .define('I', ivory)
                .unlockedBy(hasIvory, has(ivory)).save(recipeOutput);
        chiseledBuilder(RecipeCategory.BUILDING_BLOCKS, chiseled, Ingredient.of(smoothSlab))
                .unlockedBy(getHasName(smoothSlab), has(smoothSlab)).save(recipeOutput);

        stairBuilder(smoothStairs, Ingredient.of(smooth)).unlockedBy(getHasName(smooth), has(smooth)).save(recipeOutput);
        slab(recipeOutput, RecipeCategory.BUILDING_BLOCKS, smoothSlab, smooth);
        stairBuilder(brickStairs, Ingredient.of(bricks)).unlockedBy(getHasName(bricks), has(bricks)).save(recipeOutput);
        slab(recipeOutput, RecipeCategory.BUILDING_BLOCKS, brickSlab, bricks);

        carve(recipeOutput, smooth, ivory, 1);
        carve(recipeOutput, bricks, ivory, 1);
        carve(recipeOutput, pillar, ivory, 1);
        carve(recipeOutput, chiseled, ivory, 1);
        carve(recipeOutput, frieze, ivory, 1);
        carve(recipeOutput, smoothStairs, ivory, 1);
        carve(recipeOutput, smoothSlab, ivory, 2);
        carve(recipeOutput, brickStairs, ivory, 1);
        carve(recipeOutput, brickSlab, ivory, 2);
        carve(recipeOutput, smoothStairs, smooth, 1);
        carve(recipeOutput, smoothSlab, smooth, 2);
        carve(recipeOutput, brickStairs, bricks, 1);
        carve(recipeOutput, brickSlab, bricks, 2);
    }

    private void carve(RecipeOutput recipeOutput, ItemLike result, ItemLike ingredient, int count) {
        SingleItemRecipeBuilder.stonecutting(Ingredient.of(ingredient), RecipeCategory.BUILDING_BLOCKS, result, count)
                .unlockedBy(getHasName(ingredient), has(ingredient))
                .save(recipeOutput, OperationWild.MOD_ID + ":" + getConversionRecipeName(result, ingredient) + "_stonecutting");
    }

    @Override
    protected void buildRecipes(RecipeOutput recipeOutput) {
        ivoryRecipes(recipeOutput);
        templeBrickRecipes(recipeOutput);
        craftedGearRecipes(recipeOutput);
        animalPartRecipes(recipeOutput);
        steelRecipes(recipeOutput);

        ShapelessRecipeBuilder.shapeless(RecipeCategory.FOOD, OWItems.OPEN_DRAGON_FRUIT.get(), 2)
                .requires(OWItems.DRAGON_FRUIT.get())
                .unlockedBy(getHasName(OWItems.DRAGON_FRUIT.get()), has(OWItems.DRAGON_FRUIT.get())).save(recipeOutput);

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, OWItems.EMPTY_SYRINGE.get(), 2)
                .pattern("  I")
                .pattern(" G ")
                .pattern("I  ")
                .define('I', Items.IRON_INGOT)
                .define('G', Blocks.GLASS)
                .unlockedBy(getHasName(Items.IRON_INGOT), has(Items.GLASS)).save(recipeOutput);

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, OWItems.CAMOUFLAGE_HELMET.get())
                .pattern("LLL")
                .pattern("T T")
                .pattern("   ")
                .define('L', ItemTags.LEAVES)
                .define('T', OWItems.TIGER_FUR.get()).unlockedBy(getHasName(OWItems.TIGER_FUR.get()), has(OWItems.TIGER_FUR.get())).unlockedBy("leaves", has(ItemTags.LEAVES)).save(recipeOutput);
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, OWItems.CAMOUFLAGE_CHESTPLATE.get())
                .pattern("L L")
                .pattern("LLL")
                .pattern("TTT")
                .define('L', ItemTags.LEAVES)
                .define('T', OWItems.TIGER_FUR.get()).unlockedBy(getHasName(OWItems.TIGER_FUR.get()), has(OWItems.TIGER_FUR.get())).unlockedBy("leaves", has(ItemTags.LEAVES)).save(recipeOutput);
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, OWItems.CAMOUFLAGE_LEGGINGS.get())
                .pattern("TTT")
                .pattern("L L")
                .pattern("L L")
                .define('L', ItemTags.LEAVES)
                .define('T', OWItems.TIGER_FUR.get()).unlockedBy(getHasName(OWItems.TIGER_FUR.get()), has(OWItems.TIGER_FUR.get())).unlockedBy("leaves", has(ItemTags.LEAVES)).save(recipeOutput);
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, OWItems.CAMOUFLAGE_BOOTS.get())
                .pattern("T T")
                .pattern("L L")
                .pattern("   ")
                .define('L', ItemTags.LEAVES)
                .define('T', OWItems.TIGER_FUR.get()).unlockedBy(getHasName(OWItems.TIGER_FUR.get()), has(OWItems.TIGER_FUR.get())).unlockedBy("leaves", has(ItemTags.LEAVES)).save(recipeOutput);


        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, OWItems.PRIMITIVE_SPEAR.get())
                .pattern(" TF")
                .pattern(" ST")
                .pattern("S  ")
                .define('S', Items.STICK)
                .define('T', OWItems.TIGER_FUR.get())
                .define('F', OWItems.PREDATOR_TOOTH.get())
                .unlockedBy(getHasName(OWItems.TIGER_FUR.get()), has(OWItems.TIGER_FUR.get())).save(recipeOutput);

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, OWItems.REPTILIAN_DAGGER.get())
                .pattern("  F")
                .pattern("CF ")
                .pattern("CC ")
                .define('C', OWItems.CROCODILE_SCALE.get())
                .define('F', OWItems.PREDATOR_TOOTH.get())
                .unlockedBy(getHasName(OWItems.CROCODILE_SCALE.get()), has(OWItems.CROCODILE_SCALE.get())).save(recipeOutput);

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, OWItems.TRANQUILIZER_ARROW.get(), 2)
                .pattern("  T")
                .pattern(" A ")
                .pattern("   ")
                .define('T', OWItems.BOA_TONG.get())
                .define('A', Items.ARROW)
                .unlockedBy(getHasName(OWItems.BOA_TONG.get()), has(OWItems.BOA_TONG.get())).save(recipeOutput);

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, OWItems.VENOMOUS_TOOTH.get(), 1)
                .pattern(" V ")
                .pattern("VTV")
                .pattern(" V ")
                .define('T', OWItems.PREDATOR_TOOTH.get())
                .define('V', OWItems.VENOMOUS_GLANDS.get())
                .unlockedBy(getHasName(OWItems.PREDATOR_TOOTH.get()), has(OWItems.PREDATOR_TOOTH.get())).save(recipeOutput);

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, OWItems.VENOMOUS_ARROW.get(), 1)
                .pattern("  V")
                .pattern(" S ")
                .pattern("P  ")
                .define('P', OWItems.PEACOCK_FEATHER.get())
                .define('S', Items.STICK)
                .define('V', OWItems.VENOMOUS_TOOTH.get())
                .unlockedBy(getHasName(OWItems.PEACOCK_FEATHER.get()), has(OWItems.PEACOCK_FEATHER.get())).save(recipeOutput);




        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, OWItems.JADE_SWORD.get())
                .pattern("  J")
                .pattern(" J ")
                .pattern("S  ")
                .define('S', Items.STICK)
                .define('J', OWItems.JADE.get())
                .unlockedBy(getHasName(OWItems.JADE.get()), has(OWItems.JADE.get())).save(recipeOutput);
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, OWItems.JADE_PICKAXE.get())
                .pattern("JJJ")
                .pattern(" S ")
                .pattern(" S ")
                .define('S', Items.STICK)
                .define('J', OWItems.JADE.get())
                .unlockedBy(getHasName(OWItems.JADE.get()), has(OWItems.JADE.get())).save(recipeOutput);
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, OWItems.JADE_AXE.get())
                .pattern("JJ ")
                .pattern("JS ")
                .pattern(" S ")
                .define('S', Items.STICK)
                .define('J', OWItems.JADE.get())
                .unlockedBy(getHasName(OWItems.JADE.get()), has(OWItems.JADE.get())).save(recipeOutput);
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, OWItems.JADE_SHOVEL.get())
                .pattern(" J ")
                .pattern(" S ")
                .pattern(" S ")
                .define('S', Items.STICK)
                .define('J', OWItems.JADE.get())
                .unlockedBy(getHasName(OWItems.JADE.get()), has(OWItems.JADE.get())).save(recipeOutput);
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, OWItems.JADE_HOE.get())
                .pattern("JJ ")
                .pattern(" S ")
                .pattern(" S ")
                .define('S', Items.STICK)
                .define('J', OWItems.JADE.get())
                .unlockedBy(getHasName(OWItems.JADE.get()), has(OWItems.JADE.get())).save(recipeOutput);


        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, OWItems.RUBY_SWORD.get())
                .pattern("  R")
                .pattern(" R ")
                .pattern("S  ")
                .define('S', Items.STICK)
                .define('R', OWItems.RUBY.get())
                .unlockedBy(getHasName(OWItems.RUBY.get()), has(OWItems.RUBY.get())).save(recipeOutput);
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, OWItems.RUBY_PICKAXE.get())
                .pattern("RRR")
                .pattern(" S ")
                .pattern(" S ")
                .define('S', Items.STICK)
                .define('R', OWItems.RUBY.get())
                .unlockedBy(getHasName(OWItems.RUBY.get()), has(OWItems.RUBY.get())).save(recipeOutput);
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, OWItems.RUBY_AXE.get())
                .pattern("RR ")
                .pattern("RS ")
                .pattern(" S ")
                .define('S', Items.STICK)
                .define('R', OWItems.RUBY.get())
                .unlockedBy(getHasName(OWItems.RUBY.get()), has(OWItems.RUBY.get())).save(recipeOutput);
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, OWItems.RUBY_SHOVEL.get())
                .pattern(" R ")
                .pattern(" S ")
                .pattern(" S ")
                .define('S', Items.STICK)
                .define('R', OWItems.RUBY.get())
                .unlockedBy(getHasName(OWItems.RUBY.get()), has(OWItems.RUBY.get())).save(recipeOutput);
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, OWItems.RUBY_HOE.get())
                .pattern("RR ")
                .pattern(" S ")
                .pattern(" S ")
                .define('S', Items.STICK)
                .define('R', OWItems.RUBY.get())
                .unlockedBy(getHasName(OWItems.RUBY.get()), has(OWItems.RUBY.get())).save(recipeOutput);

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, OWItems.WOODEN_STINGER.get())
                .pattern("   ")
                .pattern(" S ")
                .pattern("F  ")
                .define('S', Items.STICK)
                .define('F', Items.FEATHER)
                .unlockedBy(getHasName(Items.FEATHER), has(Items.FEATHER)).save(recipeOutput);
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, OWItems.TRANQUILIZER_WOODEN_STINGER.get(), 2)
                .pattern("   ")
                .pattern(" T ")
                .pattern("W  ")
                .define('W', OWItems.WOODEN_STINGER.get())
                .define('T', OWItems.BOA_TONG.get())
                .unlockedBy(getHasName(OWItems.BOA_TONG.get()), has(OWItems.BOA_TONG.get())).save(recipeOutput);



        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, OWItems.JADE_HELMET.get())
                .pattern("JJJ")
                .pattern("J J")
                .pattern("   ")
                .define('J', OWItems.JADE.get()).unlockedBy(getHasName(OWItems.JADE.get()), has(OWItems.JADE.get())).save(recipeOutput);
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, OWItems.JADE_CHESTPLATE.get())
                .pattern("J J")
                .pattern("JJJ")
                .pattern("JJJ")
                .define('J', OWItems.JADE.get()).unlockedBy(getHasName(OWItems.JADE.get()), has(OWItems.JADE.get())).save(recipeOutput);
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, OWItems.JADE_LEGGINGS.get())
                .pattern("JJJ")
                .pattern("J J")
                .pattern("J J")
                .define('J', OWItems.JADE.get()).unlockedBy(getHasName(OWItems.JADE.get()), has(OWItems.JADE.get())).save(recipeOutput);
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, OWItems.JADE_BOOTS.get())
                .pattern("J J")
                .pattern("J J")
                .pattern("   ")
                .define('J', OWItems.JADE.get()).unlockedBy(getHasName(OWItems.JADE.get()), has(OWItems.JADE.get())).save(recipeOutput);



        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, OWBlocks.BEAR_TRAP.get())
                .pattern("TTT")
                .pattern("LFL")
                .define('T', OWItems.PREDATOR_TOOTH.get())
                .define('L', ItemTags.LOGS)
                .define('F', OWItems.PLANT_FIBER.get())
                .unlockedBy(getHasName(OWItems.PREDATOR_TOOTH.get()), has(OWItems.PREDATOR_TOOTH.get())).save(recipeOutput);

        ShapedRecipeBuilder.shaped(RecipeCategory.DECORATIONS, OWBlocks.TIGER_RUG.get())
                .pattern("FTF")
                .pattern(" F ")
                .pattern("F F")
                .define('F', OWItems.TIGER_FUR.get())
                .define('T', OWItems.PREDATOR_TOOTH.get())
                .unlockedBy(getHasName(OWItems.TIGER_FUR.get()), has(OWItems.TIGER_FUR.get())).save(recipeOutput);

        ShapedRecipeBuilder.shaped(RecipeCategory.DECORATIONS, OWBlocks.LION_RUG.get())
                .pattern("FTF")
                .pattern(" F ")
                .pattern("F F")
                .define('F', OWItems.LION_FUR.get())
                .define('T', OWItems.PREDATOR_TOOTH.get())
                .unlockedBy(getHasName(OWItems.LION_FUR.get()), has(OWItems.LION_FUR.get())).save(recipeOutput);

        OWBlocks.TERRARIUMS.forEach(terrarium -> {
            String planksName = terrarium.getId().getPath().replace("_terrarium", "_planks");
            net.minecraft.world.item.Item planks = net.minecraft.core.registries.BuiltInRegistries.ITEM
                    .getOptional(net.minecraft.resources.ResourceLocation.fromNamespaceAndPath(net.tiew.operationWild.OperationWild.MOD_ID, planksName))
                    .orElseGet(() -> net.minecraft.core.registries.BuiltInRegistries.ITEM.getOptional(net.minecraft.resources.ResourceLocation.withDefaultNamespace(planksName)).orElseThrow());
            ShapedRecipeBuilder.shaped(RecipeCategory.DECORATIONS, terrarium.get(), 2)
                    .pattern("GGG")
                    .pattern("G G")
                    .pattern("PPP")
                    .define('G', Items.GLASS)
                    .define('P', planks)
                    .group("terrarium")
                    .unlockedBy(getHasName(Items.GLASS), has(Items.GLASS)).save(recipeOutput);
        });



        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, Blocks.OAK_PLANKS, 4)
                .pattern("   ")
                .pattern(" L ")
                .pattern("   ")
                .define('L', OWBlocks.SCARIFIED_OAK_LOG)
                .unlockedBy(getHasName(OWBlocks.SCARIFIED_OAK_LOG.get()), has(OWBlocks.SCARIFIED_OAK_LOG.get()))
                .save(recipeOutput, OperationWild.MOD_ID + ":oak_planks_from_scarified_log");

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, Blocks.DARK_OAK_PLANKS, 4)
                .pattern("   ")
                .pattern(" L ")
                .pattern("   ")
                .define('L', OWBlocks.SCARIFIED_DARK_OAK_LOG)
                .unlockedBy(getHasName(OWBlocks.SCARIFIED_DARK_OAK_LOG.get()), has(OWBlocks.SCARIFIED_DARK_OAK_LOG.get()))
                .save(recipeOutput, OperationWild.MOD_ID + ":dark_oak_planks_from_scarified_log");

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, Blocks.SPRUCE_PLANKS, 4)
                .pattern("   ")
                .pattern(" L ")
                .pattern("   ")
                .define('L', OWBlocks.SCARIFIED_SPRUCE_LOG)
                .unlockedBy(getHasName(OWBlocks.SCARIFIED_SPRUCE_LOG.get()), has(OWBlocks.SCARIFIED_SPRUCE_LOG.get()))
                .save(recipeOutput, OperationWild.MOD_ID + ":spruce_planks_from_scarified_log");

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, Blocks.MANGROVE_PLANKS, 4)
                .pattern("   ")
                .pattern(" L ")
                .pattern("   ")
                .define('L', OWBlocks.SCARIFIED_MANGROVE_LOG)
                .unlockedBy(getHasName(OWBlocks.SCARIFIED_MANGROVE_LOG.get()), has(OWBlocks.SCARIFIED_MANGROVE_LOG.get()))
                .save(recipeOutput, OperationWild.MOD_ID + ":mangrove_planks_from_scarified_log");

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, Blocks.CHERRY_PLANKS, 4)
                .pattern("   ")
                .pattern(" L ")
                .pattern("   ")
                .define('L', OWBlocks.SCARIFIED_CHERRY_LOG)
                .unlockedBy(getHasName(OWBlocks.SCARIFIED_CHERRY_LOG.get()), has(OWBlocks.SCARIFIED_CHERRY_LOG.get()))
                .save(recipeOutput, OperationWild.MOD_ID + ":cherry_planks_from_scarified_log");

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, Blocks.BIRCH_PLANKS, 4)
                .pattern("   ")
                .pattern(" L ")
                .pattern("   ")
                .define('L', OWBlocks.SCARIFIED_BIRCH_LOG)
                .unlockedBy(getHasName(OWBlocks.SCARIFIED_BIRCH_LOG.get()), has(OWBlocks.SCARIFIED_BIRCH_LOG.get()))
                .save(recipeOutput, OperationWild.MOD_ID + ":birch_planks_from_scarified_log");

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, Blocks.ACACIA_PLANKS, 4)
                .pattern("   ")
                .pattern(" L ")
                .pattern("   ")
                .define('L', OWBlocks.SCARIFIED_ACACIA_LOG)
                .unlockedBy(getHasName(OWBlocks.SCARIFIED_ACACIA_LOG.get()), has(OWBlocks.SCARIFIED_ACACIA_LOG.get()))
                .save(recipeOutput, OperationWild.MOD_ID + ":acacia_planks_from_scarified_log");

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, Blocks.JUNGLE_PLANKS, 4)
                .pattern("   ")
                .pattern(" L ")
                .pattern("   ")
                .define('L', OWBlocks.SCARIFIED_JUNGLE_LOG)
                .unlockedBy(getHasName(OWBlocks.SCARIFIED_JUNGLE_LOG.get()), has(OWBlocks.SCARIFIED_JUNGLE_LOG.get()))
                .save(recipeOutput, OperationWild.MOD_ID + ":jungle_planks_from_scarified_log");
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, OWBlocks.TEDDY_BEAR.get(), 1)
                .pattern(" C ")
                .pattern("CCC")
                .pattern("C C")
                .define('C', OWItems.KODIAK_COAT.get())
                .unlockedBy(getHasName(OWItems.KODIAK_COAT.get()), has(OWItems.KODIAK_COAT.get())).save(recipeOutput);


        ShapedRecipeBuilder.shaped(RecipeCategory.COMBAT, OWItems.PRIMITIVE_BOOMERANG.get(), 1)
                .pattern("*F")
                .pattern(" *")
                .define('F', OWItems.PLANT_FIBER.get())
                .define('*', Items.STICK)
                .unlockedBy(getHasName(OWItems.PLANT_FIBER.get()), has(OWItems.PLANT_FIBER.get())).save(recipeOutput);

        ShapedRecipeBuilder.shaped(RecipeCategory.COMBAT, OWItems.CHITIN_HELMET.get(), 1)
                .pattern("CCC")
                .pattern("CFC")
                .define('C', OWItems.CHITIN.get())
                .define('F', OWItems.PLANT_FIBER.get())
                .unlockedBy(getHasName(OWItems.CHITIN.get()), has(OWItems.CHITIN.get())).save(recipeOutput);

        ShapedRecipeBuilder.shaped(RecipeCategory.COMBAT, OWItems.CHITIN_CHESTPLATE.get(), 1)
                .pattern("C C")
                .pattern("CFC")
                .pattern("CCC")
                .define('C', OWItems.CHITIN.get())
                .define('F', OWItems.PLANT_FIBER.get())
                .unlockedBy(getHasName(OWItems.CHITIN.get()), has(OWItems.CHITIN.get())).save(recipeOutput);

        ShapedRecipeBuilder.shaped(RecipeCategory.COMBAT, OWItems.CHITIN_LEGGINGS.get(), 1)
                .pattern("CCC")
                .pattern("CFC")
                .pattern("C C")
                .define('C', OWItems.CHITIN.get())
                .define('F', OWItems.PLANT_FIBER.get())
                .unlockedBy(getHasName(OWItems.CHITIN.get()), has(OWItems.CHITIN.get())).save(recipeOutput);

        ShapedRecipeBuilder.shaped(RecipeCategory.COMBAT, OWItems.CHITIN_BOOTS.get(), 1)
                .pattern("CFC")
                .pattern("C C")
                .define('C', OWItems.CHITIN.get())
                .define('F', OWItems.PLANT_FIBER.get())
                .unlockedBy(getHasName(OWItems.CHITIN.get()), has(OWItems.CHITIN.get())).save(recipeOutput);

        ShapedRecipeBuilder.shaped(RecipeCategory.COMBAT, OWItems.DOUBLE_MANTIS_BLADE.get(), 1)
                .pattern(" FM")
                .pattern(" S ")
                .pattern("MF ")
                .define('M', OWItems.MANTIS_ARM.get())
                .define('F', OWItems.PLANT_FIBER.get())
                .define('S', Items.STICK)
                .unlockedBy(getHasName(OWItems.MANTIS_ARM.get()), has(OWItems.MANTIS_ARM.get())).save(recipeOutput);

        ShapedRecipeBuilder.shaped(RecipeCategory.COMBAT, OWItems.IVORY_BOW.get(), 1)
                .pattern(" TS")
                .pattern("F S")
                .pattern(" TS")
                .define('T', OWItems.TUSK.get())
                .define('F', OWItems.PLANT_FIBER.get())
                .define('S', Items.STRING)
                .unlockedBy(getHasName(OWItems.TUSK.get()), has(OWItems.TUSK.get())).save(recipeOutput);

        ShapedRecipeBuilder.shaped(RecipeCategory.COMBAT, OWItems.REPTILIAN_SHIELD.get(), 1)
                .pattern("CLC")
                .pattern("CCC")
                .pattern(" C ")
                .define('C', OWItems.CROCODILE_SCALE.get())
                .define('L', Items.LEATHER)
                .unlockedBy(getHasName(OWItems.CROCODILE_SCALE.get()), has(OWItems.CROCODILE_SCALE.get())).save(recipeOutput);

        ShapedRecipeBuilder.shaped(RecipeCategory.TOOLS, OWItems.CONDOR_GLIDER.get(), 1)
                .pattern("PPP")
                .pattern("F F")
                .pattern(" * ")
                .define('P', OWItems.CONDOR_FEATHER.get())
                .define('F', OWItems.PLANT_FIBER.get())
                .define('*', Items.STICK)
                .unlockedBy(getHasName(OWItems.CONDOR_FEATHER.get()), has(OWItems.CONDOR_FEATHER.get())).save(recipeOutput);

        ShapedRecipeBuilder.shaped(RecipeCategory.TOOLS, OWItems.SHARK_FLIPPERS.get(), 1)
                .pattern("F F")
                .pattern("L L")
                .pattern("S S")
                .define('F', OWItems.PLANT_FIBER.get())
                .define('L', Items.LEATHER)
                .define('S', OWItems.SHARK_FIN.get())
                .unlockedBy(getHasName(OWItems.SHARK_FIN.get()), has(OWItems.SHARK_FIN.get())).save(recipeOutput);

        ShapedRecipeBuilder.shaped(RecipeCategory.TOOLS, OWItems.ROYAL_HORN.get(), 1)
                .pattern("  T")
                .pattern("THT")
                .pattern("TT ")
                .define('T', OWItems.TOPAZ.get())
                .define('H', OWItems.LION_HEART.get())
                .unlockedBy(getHasName(OWItems.LION_HEART.get()), has(OWItems.LION_HEART.get())).save(recipeOutput);

        ShapedRecipeBuilder.shaped(RecipeCategory.COMBAT, OWItems.PRIMITIVE_ELECTRIC_MACE.get(), 1)
                .pattern("TLT")
                .pattern("FTF")
                .pattern(" * ")
                .define('T', OWItems.STINGING_FILAMENT.get())
                .define('L', net.minecraft.tags.ItemTags.LOGS)
                .define('F', OWItems.PLANT_FIBER.get())
                .define('*', Items.STICK)
                .unlockedBy(getHasName(OWItems.STINGING_FILAMENT.get()), has(OWItems.STINGING_FILAMENT.get())).save(recipeOutput);

        ShapedRecipeBuilder.shaped(RecipeCategory.COMBAT, OWItems.PRIMITIVE_HAMMER.get(), 1)
                .pattern("FHF")
                .pattern(" * ")
                .pattern(" * ")
                .define('H', OWItems.HAMMERHEAD_SHARK_HEAD.get())
                .define('F', OWItems.PLANT_FIBER.get())
                .define('*', Items.STICK)
                .unlockedBy(getHasName(OWItems.HAMMERHEAD_SHARK_HEAD.get()), has(OWItems.HAMMERHEAD_SHARK_HEAD.get())).save(recipeOutput);

        SimpleCookingRecipeBuilder.smelting(Ingredient.of(OWBlocks.MEAT_BLOCK.get()),
                        RecipeCategory.FOOD, OWBlocks.COOKED_MEAT_BLOCK.get(), 0.35F, 200)
                .unlockedBy(getHasName(OWBlocks.MEAT_BLOCK.get()), has(OWBlocks.MEAT_BLOCK.get()))
                .save(recipeOutput, OperationWild.MOD_ID + ":cooked_meat_block_from_smelting");

        SimpleCookingRecipeBuilder.smoking(Ingredient.of(OWBlocks.MEAT_BLOCK.get()),
                        RecipeCategory.FOOD, OWBlocks.COOKED_MEAT_BLOCK.get(), 0.35F, 100)
                .unlockedBy(getHasName(OWBlocks.MEAT_BLOCK.get()), has(OWBlocks.MEAT_BLOCK.get()))
                .save(recipeOutput, OperationWild.MOD_ID + ":cooked_meat_block_from_smoking");

        SimpleCookingRecipeBuilder.campfireCooking(Ingredient.of(OWBlocks.MEAT_BLOCK.get()),
                        RecipeCategory.FOOD, OWBlocks.COOKED_MEAT_BLOCK.get(), 0.35F, 600)
                .unlockedBy(getHasName(OWBlocks.MEAT_BLOCK.get()), has(OWBlocks.MEAT_BLOCK.get()))
                .save(recipeOutput, OperationWild.MOD_ID + ":cooked_meat_block_from_campfire_cooking");

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, OWItems.PRIMITIVE_SLINGSHOT.get(), 1)
                .pattern("* *")
                .pattern("SFS")
                .pattern(" * ")
                .define('F', OWItems.PLANT_FIBER.get())
                .define('S', Items.STRING)
                .define('*', Items.STICK)
                .unlockedBy(getHasName(OWItems.PLANT_FIBER.get()), has(OWItems.PLANT_FIBER.get())).save(recipeOutput);


        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, OWBlocks.SADDLER.get(), 1)
                .pattern("ISI")
                .pattern("ICI")
                .pattern("III")
                .define('S', Items.SADDLE)
                .define('I', Items.IRON_INGOT)
                .define('C', Blocks.CRAFTING_TABLE)
                .unlockedBy(getHasName(Items.SADDLE), has(Items.SADDLE)).save(recipeOutput);

        net.minecraft.data.recipes.ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, OWItems.STEEL_INGOT.get(), 1)
                .requires(net.minecraft.world.item.crafting.Ingredient.of(
                        OWBlocks.CORRODED_STEEL_PLATING.get(),
                        OWBlocks.CORRODED_STEEL_FLOOR.get(),
                        OWBlocks.CORRODED_STEEL_FLOOR_STAIRS.get(),
                        OWBlocks.CORRODED_STEEL_BEAM.get(),
                        OWBlocks.CORRODED_STEEL_GRATE.get(),
                        OWBlocks.CORRODED_STEEL_LAMP.get(),
                        OWBlocks.PATINATED_STEEL_PLATING.get(),
                        OWBlocks.PATINATED_STEEL_FLOOR.get(),
                        OWBlocks.PATINATED_STEEL_FLOOR_STAIRS.get(),
                        OWBlocks.PATINATED_STEEL_BEAM.get(),
                        OWBlocks.PATINATED_STEEL_GRATE.get(),
                        OWBlocks.PATINATED_STEEL_LAMP.get()), 9)
                .unlockedBy("has_wreck_steel", has(OWBlocks.CORRODED_STEEL_PLATING.get()))
                .save(recipeOutput, net.minecraft.resources.ResourceLocation.fromNamespaceAndPath("ow", "steel_ingot_from_wreck"));

        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, OWItems.STEEL_INGOT.get(), 1)
                .requires(OWBlocks.SEATITAN_WRECK_ARM.get())
                .unlockedBy("has_seatitan_wreck", has(OWBlocks.SEATITAN_WRECK_ARM.get()))
                .save(recipeOutput, net.minecraft.resources.ResourceLocation.fromNamespaceAndPath("ow", "steel_ingot_from_seatitan_arm"));
        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, OWItems.STEEL_INGOT.get(), 1)
                .requires(OWBlocks.SEATITAN_WRECK_LEG.get())
                .unlockedBy("has_seatitan_wreck", has(OWBlocks.SEATITAN_WRECK_LEG.get()))
                .save(recipeOutput, net.minecraft.resources.ResourceLocation.fromNamespaceAndPath("ow", "steel_ingot_from_seatitan_leg"));
        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, OWItems.STEEL_INGOT.get(), 2)
                .requires(OWBlocks.SEATITAN_WRECK_TORSO.get())
                .unlockedBy("has_seatitan_wreck", has(OWBlocks.SEATITAN_WRECK_TORSO.get()))
                .save(recipeOutput, net.minecraft.resources.ResourceLocation.fromNamespaceAndPath("ow", "steel_ingot_from_seatitan_torso"));
        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, OWItems.STEEL_INGOT.get(), 3)
                .requires(OWBlocks.SEATITAN_WRECK_HUSK.get())
                .unlockedBy("has_seatitan_wreck", has(OWBlocks.SEATITAN_WRECK_HUSK.get()))
                .save(recipeOutput, net.minecraft.resources.ResourceLocation.fromNamespaceAndPath("ow", "steel_ingot_from_seatitan_husk"));

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, OWBlocks.SUBMARINE_SHIPYARD.get(), 1)
                .pattern("SSS")
                .pattern("PBP")
                .pattern("LCL")
                .define('S', OWBlocks.STEEL_BLOCK.get())
                .define('P', Items.PISTON)
                .define('B', OWItems.SHIPYARD_BLUEPRINT.get())
                .define('L', OWItems.BIOLUMINESCENT_BULB.get())
                .define('C', Blocks.CRAFTING_TABLE)
                .unlockedBy(getHasName(OWItems.SHIPYARD_BLUEPRINT.get()), has(OWItems.SHIPYARD_BLUEPRINT.get())).save(recipeOutput);

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, OWItems.SEABUG.get(), 1)
                .pattern("  P")
                .pattern(" C ")
                .pattern("H  ")
                .define('C', OWItems.SEABUG_COCKPIT.get())
                .define('H', OWItems.SEABUG_HULL.get())
                .define('P', OWItems.SEABUG_PORTHOLE.get())
                .unlockedBy(getHasName(OWItems.SEABUG_COCKPIT.get()), has(OWItems.SEABUG_COCKPIT.get())).save(recipeOutput);


        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, Items.PINK_DYE)
                .pattern("   ")
                .pattern(" C ")
                .pattern("   ")
                .define('C', OWBlocks.CAMELLIA.get()).unlockedBy(getHasName(OWBlocks.CAMELLIA.get()), has(OWBlocks.CAMELLIA.get())).save(recipeOutput);

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, OWItems.LAVENDER_BOUQUET.get())
                .pattern("   ")
                .pattern(" L ")
                .pattern("   ")
                .define('L', OWBlocks.LAVENDER.get()).unlockedBy(getHasName(OWBlocks.LAVENDER.get()), has(OWBlocks.LAVENDER.get())).save(recipeOutput);





        redwoodRecipes(recipeOutput);

        ebonyRecipes(recipeOutput);
        cypressRecipes(recipeOutput);
        baobabRecipes(recipeOutput);
        pineRecipes(recipeOutput);
        larchRecipes(recipeOutput);
        palmRecipes(recipeOutput);
        willowRecipes(recipeOutput);






        SimpleCookingRecipeBuilder.smelting(Ingredient.of(OWItems.RAW_TIGER.get()),
                        RecipeCategory.FOOD, OWItems.COOKED_TIGER.get(), 0.35F, 200)
                .unlockedBy(getHasName(OWItems.RAW_TIGER.get()), has(OWItems.RAW_TIGER.get()))
                .save(recipeOutput, OperationWild.MOD_ID + ":cooked_tiger_from_smelting");

        SimpleCookingRecipeBuilder.smoking(Ingredient.of(OWItems.RAW_TIGER.get()),
                        RecipeCategory.FOOD, OWItems.COOKED_TIGER.get(), 0.35F, 100)
                .unlockedBy(getHasName(OWItems.RAW_TIGER.get()), has(OWItems.RAW_TIGER.get()))
                .save(recipeOutput, OperationWild.MOD_ID + ":cooked_tiger_from_smoking");

        SimpleCookingRecipeBuilder.campfireCooking(Ingredient.of(OWItems.RAW_TIGER.get()),
                        RecipeCategory.FOOD, OWItems.COOKED_TIGER.get(), 0.35F, 600)
                .unlockedBy(getHasName(OWItems.RAW_TIGER.get()), has(OWItems.RAW_TIGER.get()))
                .save(recipeOutput, OperationWild.MOD_ID + ":cooked_tiger_from_campfire_cooking");


        SimpleCookingRecipeBuilder.smelting(Ingredient.of(OWItems.RAW_KODIAK.get()),
                        RecipeCategory.FOOD, OWItems.COOKED_KODIAK.get(), 0.35F, 200)
                .unlockedBy(getHasName(OWItems.RAW_KODIAK.get()), has(OWItems.RAW_KODIAK.get()))
                .save(recipeOutput, OperationWild.MOD_ID + ":cooked_kodiak_from_smelting");

        SimpleCookingRecipeBuilder.smoking(Ingredient.of(OWItems.RAW_KODIAK.get()),
                        RecipeCategory.FOOD, OWItems.COOKED_KODIAK.get(), 0.35F, 100)
                .unlockedBy(getHasName(OWItems.RAW_KODIAK.get()), has(OWItems.RAW_KODIAK.get()))
                .save(recipeOutput, OperationWild.MOD_ID + ":cooked_kodiak_from_smoking");

        SimpleCookingRecipeBuilder.campfireCooking(Ingredient.of(OWItems.RAW_KODIAK.get()),
                        RecipeCategory.FOOD, OWItems.COOKED_KODIAK.get(), 0.35F, 600)
                .unlockedBy(getHasName(OWItems.RAW_KODIAK.get()), has(OWItems.RAW_KODIAK.get()))
                .save(recipeOutput, OperationWild.MOD_ID + ":cooked_kodiak_from_campfire_cooking");



        SimpleCookingRecipeBuilder.smelting(Ingredient.of(OWItems.RAW_BOA.get()),
                        RecipeCategory.FOOD, OWItems.COOKED_BOA.get(), 0.35F, 200)
                .unlockedBy(getHasName(OWItems.RAW_BOA.get()), has(OWItems.RAW_BOA.get()))
                .save(recipeOutput, OperationWild.MOD_ID + ":cooked_boa_from_smelting");

        SimpleCookingRecipeBuilder.smoking(Ingredient.of(OWItems.RAW_BOA.get()),
                        RecipeCategory.FOOD, OWItems.COOKED_BOA.get(), 0.35F, 100)
                .unlockedBy(getHasName(OWItems.RAW_BOA.get()), has(OWItems.RAW_BOA.get()))
                .save(recipeOutput, OperationWild.MOD_ID + ":cooked_boa_from_smoking");

        SimpleCookingRecipeBuilder.campfireCooking(Ingredient.of(OWItems.RAW_BOA.get()),
                        RecipeCategory.FOOD, OWItems.COOKED_BOA.get(), 0.35F, 600)
                .unlockedBy(getHasName(OWItems.RAW_BOA.get()), has(OWItems.RAW_BOA.get()))
                .save(recipeOutput, OperationWild.MOD_ID + ":cooked_boa_from_campfire_cooking");



        SimpleCookingRecipeBuilder.smelting(Ingredient.of(OWItems.RAW_PEACOCK.get()),
                        RecipeCategory.FOOD, OWItems.COOKED_PEACOCK.get(), 0.35F, 200)
                .unlockedBy(getHasName(OWItems.RAW_PEACOCK.get()), has(OWItems.RAW_PEACOCK.get()))
                .save(recipeOutput, OperationWild.MOD_ID + ":cooked_peacock_from_smelting");

        SimpleCookingRecipeBuilder.smoking(Ingredient.of(OWItems.RAW_PEACOCK.get()),
                        RecipeCategory.FOOD, OWItems.COOKED_PEACOCK.get(), 0.35F, 100)
                .unlockedBy(getHasName(OWItems.RAW_PEACOCK.get()), has(OWItems.RAW_PEACOCK.get()))
                .save(recipeOutput, OperationWild.MOD_ID + ":cooked_peacock_from_smoking");

        SimpleCookingRecipeBuilder.campfireCooking(Ingredient.of(OWItems.RAW_PEACOCK.get()),
                        RecipeCategory.FOOD, OWItems.COOKED_PEACOCK.get(), 0.35F, 600)
                .unlockedBy(getHasName(OWItems.RAW_PEACOCK.get()), has(OWItems.RAW_PEACOCK.get()))
                .save(recipeOutput, OperationWild.MOD_ID + ":cooked_peacock_from_campfire_cooking");

        SimpleCookingRecipeBuilder.smelting(Ingredient.of(OWItems.RAW_ELEPHANT.get()),
                        RecipeCategory.FOOD, OWItems.COOKED_ELEPHANT.get(), 0.35F, 200)
                .unlockedBy(getHasName(OWItems.RAW_ELEPHANT.get()), has(OWItems.RAW_ELEPHANT.get()))
                .save(recipeOutput, OperationWild.MOD_ID + ":cooked_elephant_from_smelting");

        SimpleCookingRecipeBuilder.smoking(Ingredient.of(OWItems.RAW_ELEPHANT.get()),
                        RecipeCategory.FOOD, OWItems.COOKED_ELEPHANT.get(), 0.35F, 100)
                .unlockedBy(getHasName(OWItems.RAW_ELEPHANT.get()), has(OWItems.RAW_ELEPHANT.get()))
                .save(recipeOutput, OperationWild.MOD_ID + ":cooked_elephant_from_smoking");

        SimpleCookingRecipeBuilder.campfireCooking(Ingredient.of(OWItems.RAW_ELEPHANT.get()),
                        RecipeCategory.FOOD, OWItems.COOKED_ELEPHANT.get(), 0.35F, 600)
                .unlockedBy(getHasName(OWItems.RAW_ELEPHANT.get()), has(OWItems.RAW_ELEPHANT.get()))
                .save(recipeOutput, OperationWild.MOD_ID + ":cooked_elephant_from_campfire_cooking");

        SimpleCookingRecipeBuilder.smelting(Ingredient.of(OWItems.RAW_GIRAFFE.get()),
                        RecipeCategory.FOOD, OWItems.COOKED_GIRAFFE.get(), 0.35F, 200)
                .unlockedBy(getHasName(OWItems.RAW_GIRAFFE.get()), has(OWItems.RAW_GIRAFFE.get()))
                .save(recipeOutput, OperationWild.MOD_ID + ":cooked_giraffe_from_smelting");

        SimpleCookingRecipeBuilder.smoking(Ingredient.of(OWItems.RAW_GIRAFFE.get()),
                        RecipeCategory.FOOD, OWItems.COOKED_GIRAFFE.get(), 0.35F, 100)
                .unlockedBy(getHasName(OWItems.RAW_GIRAFFE.get()), has(OWItems.RAW_GIRAFFE.get()))
                .save(recipeOutput, OperationWild.MOD_ID + ":cooked_giraffe_from_smoking");

        SimpleCookingRecipeBuilder.campfireCooking(Ingredient.of(OWItems.RAW_GIRAFFE.get()),
                        RecipeCategory.FOOD, OWItems.COOKED_GIRAFFE.get(), 0.35F, 600)
                .unlockedBy(getHasName(OWItems.RAW_GIRAFFE.get()), has(OWItems.RAW_GIRAFFE.get()))
                .save(recipeOutput, OperationWild.MOD_ID + ":cooked_giraffe_from_campfire_cooking");

        SimpleCookingRecipeBuilder.smelting(Ingredient.of(OWItems.RAW_HYENA.get()),
                        RecipeCategory.FOOD, OWItems.COOKED_HYENA.get(), 0.35F, 200)
                .unlockedBy(getHasName(OWItems.RAW_HYENA.get()), has(OWItems.RAW_HYENA.get()))
                .save(recipeOutput, OperationWild.MOD_ID + ":cooked_hyena_from_smelting");

        SimpleCookingRecipeBuilder.smoking(Ingredient.of(OWItems.RAW_HYENA.get()),
                        RecipeCategory.FOOD, OWItems.COOKED_HYENA.get(), 0.35F, 100)
                .unlockedBy(getHasName(OWItems.RAW_HYENA.get()), has(OWItems.RAW_HYENA.get()))
                .save(recipeOutput, OperationWild.MOD_ID + ":cooked_hyena_from_smoking");

        SimpleCookingRecipeBuilder.campfireCooking(Ingredient.of(OWItems.RAW_HYENA.get()),
                        RecipeCategory.FOOD, OWItems.COOKED_HYENA.get(), 0.35F, 600)
                .unlockedBy(getHasName(OWItems.RAW_HYENA.get()), has(OWItems.RAW_HYENA.get()))
                .save(recipeOutput, OperationWild.MOD_ID + ":cooked_hyena_from_campfire_cooking");

        SimpleCookingRecipeBuilder.smelting(Ingredient.of(OWItems.RAW_KANGAROO.get()),
                        RecipeCategory.FOOD, OWItems.COOKED_KANGAROO.get(), 0.35F, 200)
                .unlockedBy(getHasName(OWItems.RAW_KANGAROO.get()), has(OWItems.RAW_KANGAROO.get()))
                .save(recipeOutput, OperationWild.MOD_ID + ":cooked_kangaroo_from_smelting");

        SimpleCookingRecipeBuilder.smoking(Ingredient.of(OWItems.RAW_KANGAROO.get()),
                        RecipeCategory.FOOD, OWItems.COOKED_KANGAROO.get(), 0.35F, 100)
                .unlockedBy(getHasName(OWItems.RAW_KANGAROO.get()), has(OWItems.RAW_KANGAROO.get()))
                .save(recipeOutput, OperationWild.MOD_ID + ":cooked_kangaroo_from_smoking");

        SimpleCookingRecipeBuilder.campfireCooking(Ingredient.of(OWItems.RAW_KANGAROO.get()),
                        RecipeCategory.FOOD, OWItems.COOKED_KANGAROO.get(), 0.35F, 600)
                .unlockedBy(getHasName(OWItems.RAW_KANGAROO.get()), has(OWItems.RAW_KANGAROO.get()))
                .save(recipeOutput, OperationWild.MOD_ID + ":cooked_kangaroo_from_campfire_cooking");

        SimpleCookingRecipeBuilder.smelting(Ingredient.of(OWItems.RAW_RHINOCEROS.get()),
                        RecipeCategory.FOOD, OWItems.COOKED_RHINOCEROS.get(), 0.35F, 200)
                .unlockedBy(getHasName(OWItems.RAW_RHINOCEROS.get()), has(OWItems.RAW_RHINOCEROS.get()))
                .save(recipeOutput, OperationWild.MOD_ID + ":cooked_rhinoceros_from_smelting");

        SimpleCookingRecipeBuilder.smoking(Ingredient.of(OWItems.RAW_RHINOCEROS.get()),
                        RecipeCategory.FOOD, OWItems.COOKED_RHINOCEROS.get(), 0.35F, 100)
                .unlockedBy(getHasName(OWItems.RAW_RHINOCEROS.get()), has(OWItems.RAW_RHINOCEROS.get()))
                .save(recipeOutput, OperationWild.MOD_ID + ":cooked_rhinoceros_from_smoking");

        SimpleCookingRecipeBuilder.campfireCooking(Ingredient.of(OWItems.RAW_RHINOCEROS.get()),
                        RecipeCategory.FOOD, OWItems.COOKED_RHINOCEROS.get(), 0.35F, 600)
                .unlockedBy(getHasName(OWItems.RAW_RHINOCEROS.get()), has(OWItems.RAW_RHINOCEROS.get()))
                .save(recipeOutput, OperationWild.MOD_ID + ":cooked_rhinoceros_from_campfire_cooking");

        SimpleCookingRecipeBuilder.smelting(Ingredient.of(OWItems.RAW_MOOSE.get()),
                        RecipeCategory.FOOD, OWItems.COOKED_MOOSE.get(), 0.35F, 200)
                .unlockedBy(getHasName(OWItems.RAW_MOOSE.get()), has(OWItems.RAW_MOOSE.get()))
                .save(recipeOutput, OperationWild.MOD_ID + ":cooked_moose_from_smelting");

        SimpleCookingRecipeBuilder.smoking(Ingredient.of(OWItems.RAW_MOOSE.get()),
                        RecipeCategory.FOOD, OWItems.COOKED_MOOSE.get(), 0.35F, 100)
                .unlockedBy(getHasName(OWItems.RAW_MOOSE.get()), has(OWItems.RAW_MOOSE.get()))
                .save(recipeOutput, OperationWild.MOD_ID + ":cooked_moose_from_smoking");

        SimpleCookingRecipeBuilder.campfireCooking(Ingredient.of(OWItems.RAW_MOOSE.get()),
                        RecipeCategory.FOOD, OWItems.COOKED_MOOSE.get(), 0.35F, 600)
                .unlockedBy(getHasName(OWItems.RAW_MOOSE.get()), has(OWItems.RAW_MOOSE.get()))
                .save(recipeOutput, OperationWild.MOD_ID + ":cooked_moose_from_campfire_cooking");

        SimpleCookingRecipeBuilder.smelting(Ingredient.of(OWItems.RAW_LION.get()),
                        RecipeCategory.FOOD, OWItems.COOKED_LION.get(), 0.35F, 200)
                .unlockedBy(getHasName(OWItems.RAW_LION.get()), has(OWItems.RAW_LION.get()))
                .save(recipeOutput, OperationWild.MOD_ID + ":cooked_lion_from_smelting");

        SimpleCookingRecipeBuilder.smoking(Ingredient.of(OWItems.RAW_LION.get()),
                        RecipeCategory.FOOD, OWItems.COOKED_LION.get(), 0.35F, 100)
                .unlockedBy(getHasName(OWItems.RAW_LION.get()), has(OWItems.RAW_LION.get()))
                .save(recipeOutput, OperationWild.MOD_ID + ":cooked_lion_from_smoking");

        SimpleCookingRecipeBuilder.campfireCooking(Ingredient.of(OWItems.RAW_LION.get()),
                        RecipeCategory.FOOD, OWItems.COOKED_LION.get(), 0.35F, 600)
                .unlockedBy(getHasName(OWItems.RAW_LION.get()), has(OWItems.RAW_LION.get()))
                .save(recipeOutput, OperationWild.MOD_ID + ":cooked_lion_from_campfire_cooking");

        SimpleCookingRecipeBuilder.smelting(Ingredient.of(OWItems.RAW_GORILLA.get()),
                        RecipeCategory.FOOD, OWItems.COOKED_GORILLA.get(), 0.35F, 200)
                .unlockedBy(getHasName(OWItems.RAW_GORILLA.get()), has(OWItems.RAW_GORILLA.get()))
                .save(recipeOutput, OperationWild.MOD_ID + ":cooked_gorilla_from_smelting");

        SimpleCookingRecipeBuilder.smoking(Ingredient.of(OWItems.RAW_GORILLA.get()),
                        RecipeCategory.FOOD, OWItems.COOKED_GORILLA.get(), 0.35F, 100)
                .unlockedBy(getHasName(OWItems.RAW_GORILLA.get()), has(OWItems.RAW_GORILLA.get()))
                .save(recipeOutput, OperationWild.MOD_ID + ":cooked_gorilla_from_smoking");

        SimpleCookingRecipeBuilder.campfireCooking(Ingredient.of(OWItems.RAW_GORILLA.get()),
                        RecipeCategory.FOOD, OWItems.COOKED_GORILLA.get(), 0.35F, 600)
                .unlockedBy(getHasName(OWItems.RAW_GORILLA.get()), has(OWItems.RAW_GORILLA.get()))
                .save(recipeOutput, OperationWild.MOD_ID + ":cooked_gorilla_from_campfire_cooking");

        SimpleCookingRecipeBuilder.smelting(Ingredient.of(OWItems.RAW_ORANGUTAN.get()),
                        RecipeCategory.FOOD, OWItems.COOKED_ORANGUTAN.get(), 0.35F, 200)
                .unlockedBy(getHasName(OWItems.RAW_ORANGUTAN.get()), has(OWItems.RAW_ORANGUTAN.get()))
                .save(recipeOutput, OperationWild.MOD_ID + ":cooked_orangutan_from_smelting");

        SimpleCookingRecipeBuilder.smoking(Ingredient.of(OWItems.RAW_ORANGUTAN.get()),
                        RecipeCategory.FOOD, OWItems.COOKED_ORANGUTAN.get(), 0.35F, 100)
                .unlockedBy(getHasName(OWItems.RAW_ORANGUTAN.get()), has(OWItems.RAW_ORANGUTAN.get()))
                .save(recipeOutput, OperationWild.MOD_ID + ":cooked_orangutan_from_smoking");

        SimpleCookingRecipeBuilder.campfireCooking(Ingredient.of(OWItems.RAW_ORANGUTAN.get()),
                        RecipeCategory.FOOD, OWItems.COOKED_ORANGUTAN.get(), 0.35F, 600)
                .unlockedBy(getHasName(OWItems.RAW_ORANGUTAN.get()), has(OWItems.RAW_ORANGUTAN.get()))
                .save(recipeOutput, OperationWild.MOD_ID + ":cooked_orangutan_from_campfire_cooking");

        SimpleCookingRecipeBuilder.smelting(Ingredient.of(OWItems.RAW_RED_PANDA.get()),
                        RecipeCategory.FOOD, OWItems.COOKED_RED_PANDA.get(), 0.35F, 200)
                .unlockedBy(getHasName(OWItems.RAW_RED_PANDA.get()), has(OWItems.RAW_RED_PANDA.get()))
                .save(recipeOutput, OperationWild.MOD_ID + ":cooked_red_panda_from_smelting");

        SimpleCookingRecipeBuilder.smoking(Ingredient.of(OWItems.RAW_RED_PANDA.get()),
                        RecipeCategory.FOOD, OWItems.COOKED_RED_PANDA.get(), 0.35F, 100)
                .unlockedBy(getHasName(OWItems.RAW_RED_PANDA.get()), has(OWItems.RAW_RED_PANDA.get()))
                .save(recipeOutput, OperationWild.MOD_ID + ":cooked_red_panda_from_smoking");

        SimpleCookingRecipeBuilder.campfireCooking(Ingredient.of(OWItems.RAW_RED_PANDA.get()),
                        RecipeCategory.FOOD, OWItems.COOKED_RED_PANDA.get(), 0.35F, 600)
                .unlockedBy(getHasName(OWItems.RAW_RED_PANDA.get()), has(OWItems.RAW_RED_PANDA.get()))
                .save(recipeOutput, OperationWild.MOD_ID + ":cooked_red_panda_from_campfire_cooking");

        SimpleCookingRecipeBuilder.smelting(Ingredient.of(OWItems.RAW_SLOTH.get()),
                        RecipeCategory.FOOD, OWItems.COOKED_SLOTH.get(), 0.35F, 200)
                .unlockedBy(getHasName(OWItems.RAW_SLOTH.get()), has(OWItems.RAW_SLOTH.get()))
                .save(recipeOutput, OperationWild.MOD_ID + ":cooked_sloth_from_smelting");

        SimpleCookingRecipeBuilder.smoking(Ingredient.of(OWItems.RAW_SLOTH.get()),
                        RecipeCategory.FOOD, OWItems.COOKED_SLOTH.get(), 0.35F, 100)
                .unlockedBy(getHasName(OWItems.RAW_SLOTH.get()), has(OWItems.RAW_SLOTH.get()))
                .save(recipeOutput, OperationWild.MOD_ID + ":cooked_sloth_from_smoking");

        SimpleCookingRecipeBuilder.campfireCooking(Ingredient.of(OWItems.RAW_SLOTH.get()),
                        RecipeCategory.FOOD, OWItems.COOKED_SLOTH.get(), 0.35F, 600)
                .unlockedBy(getHasName(OWItems.RAW_SLOTH.get()), has(OWItems.RAW_SLOTH.get()))
                .save(recipeOutput, OperationWild.MOD_ID + ":cooked_sloth_from_campfire_cooking");

        SimpleCookingRecipeBuilder.smelting(Ingredient.of(OWItems.RAW_MOLE.get()),
                        RecipeCategory.FOOD, OWItems.COOKED_MOLE.get(), 0.35F, 200)
                .unlockedBy(getHasName(OWItems.RAW_MOLE.get()), has(OWItems.RAW_MOLE.get()))
                .save(recipeOutput, OperationWild.MOD_ID + ":cooked_mole_from_smelting");

        SimpleCookingRecipeBuilder.smoking(Ingredient.of(OWItems.RAW_MOLE.get()),
                        RecipeCategory.FOOD, OWItems.COOKED_MOLE.get(), 0.35F, 100)
                .unlockedBy(getHasName(OWItems.RAW_MOLE.get()), has(OWItems.RAW_MOLE.get()))
                .save(recipeOutput, OperationWild.MOD_ID + ":cooked_mole_from_smoking");

        SimpleCookingRecipeBuilder.campfireCooking(Ingredient.of(OWItems.RAW_MOLE.get()),
                        RecipeCategory.FOOD, OWItems.COOKED_MOLE.get(), 0.35F, 600)
                .unlockedBy(getHasName(OWItems.RAW_MOLE.get()), has(OWItems.RAW_MOLE.get()))
                .save(recipeOutput, OperationWild.MOD_ID + ":cooked_mole_from_campfire_cooking");

        SimpleCookingRecipeBuilder.smelting(Ingredient.of(OWItems.RAW_FENNEC.get()),
                        RecipeCategory.FOOD, OWItems.COOKED_FENNEC.get(), 0.35F, 200)
                .unlockedBy(getHasName(OWItems.RAW_FENNEC.get()), has(OWItems.RAW_FENNEC.get()))
                .save(recipeOutput, OperationWild.MOD_ID + ":cooked_fennec_from_smelting");

        SimpleCookingRecipeBuilder.smoking(Ingredient.of(OWItems.RAW_FENNEC.get()),
                        RecipeCategory.FOOD, OWItems.COOKED_FENNEC.get(), 0.35F, 100)
                .unlockedBy(getHasName(OWItems.RAW_FENNEC.get()), has(OWItems.RAW_FENNEC.get()))
                .save(recipeOutput, OperationWild.MOD_ID + ":cooked_fennec_from_smoking");

        SimpleCookingRecipeBuilder.campfireCooking(Ingredient.of(OWItems.RAW_FENNEC.get()),
                        RecipeCategory.FOOD, OWItems.COOKED_FENNEC.get(), 0.35F, 600)
                .unlockedBy(getHasName(OWItems.RAW_FENNEC.get()), has(OWItems.RAW_FENNEC.get()))
                .save(recipeOutput, OperationWild.MOD_ID + ":cooked_fennec_from_campfire_cooking");

        SimpleCookingRecipeBuilder.smelting(Ingredient.of(OWItems.RAW_HIPPOPOTAMUS.get()),
                        RecipeCategory.FOOD, OWItems.COOKED_HIPPOPOTAMUS.get(), 0.35F, 200)
                .unlockedBy(getHasName(OWItems.RAW_HIPPOPOTAMUS.get()), has(OWItems.RAW_HIPPOPOTAMUS.get()))
                .save(recipeOutput, OperationWild.MOD_ID + ":cooked_hippopotamus_from_smelting");

        SimpleCookingRecipeBuilder.smoking(Ingredient.of(OWItems.RAW_HIPPOPOTAMUS.get()),
                        RecipeCategory.FOOD, OWItems.COOKED_HIPPOPOTAMUS.get(), 0.35F, 100)
                .unlockedBy(getHasName(OWItems.RAW_HIPPOPOTAMUS.get()), has(OWItems.RAW_HIPPOPOTAMUS.get()))
                .save(recipeOutput, OperationWild.MOD_ID + ":cooked_hippopotamus_from_smoking");

        SimpleCookingRecipeBuilder.campfireCooking(Ingredient.of(OWItems.RAW_HIPPOPOTAMUS.get()),
                        RecipeCategory.FOOD, OWItems.COOKED_HIPPOPOTAMUS.get(), 0.35F, 600)
                .unlockedBy(getHasName(OWItems.RAW_HIPPOPOTAMUS.get()), has(OWItems.RAW_HIPPOPOTAMUS.get()))
                .save(recipeOutput, OperationWild.MOD_ID + ":cooked_hippopotamus_from_campfire_cooking");

        SimpleCookingRecipeBuilder.smelting(Ingredient.of(OWItems.RAW_CROCODILE.get()),
                        RecipeCategory.FOOD, OWItems.COOKED_CROCODILE.get(), 0.35F, 200)
                .unlockedBy(getHasName(OWItems.RAW_CROCODILE.get()), has(OWItems.RAW_CROCODILE.get()))
                .save(recipeOutput, OperationWild.MOD_ID + ":cooked_crocodile_from_smelting");

        SimpleCookingRecipeBuilder.smoking(Ingredient.of(OWItems.RAW_CROCODILE.get()),
                        RecipeCategory.FOOD, OWItems.COOKED_CROCODILE.get(), 0.35F, 100)
                .unlockedBy(getHasName(OWItems.RAW_CROCODILE.get()), has(OWItems.RAW_CROCODILE.get()))
                .save(recipeOutput, OperationWild.MOD_ID + ":cooked_crocodile_from_smoking");

        SimpleCookingRecipeBuilder.campfireCooking(Ingredient.of(OWItems.RAW_CROCODILE.get()),
                        RecipeCategory.FOOD, OWItems.COOKED_CROCODILE.get(), 0.35F, 600)
                .unlockedBy(getHasName(OWItems.RAW_CROCODILE.get()), has(OWItems.RAW_CROCODILE.get()))
                .save(recipeOutput, OperationWild.MOD_ID + ":cooked_crocodile_from_campfire_cooking");

        SimpleCookingRecipeBuilder.smelting(Ingredient.of(OWItems.RAW_KOMODO_DRAGON.get()),
                        RecipeCategory.FOOD, OWItems.COOKED_KOMODO_DRAGON.get(), 0.35F, 200)
                .unlockedBy(getHasName(OWItems.RAW_KOMODO_DRAGON.get()), has(OWItems.RAW_KOMODO_DRAGON.get()))
                .save(recipeOutput, OperationWild.MOD_ID + ":cooked_komodo_dragon_from_smelting");

        SimpleCookingRecipeBuilder.smoking(Ingredient.of(OWItems.RAW_KOMODO_DRAGON.get()),
                        RecipeCategory.FOOD, OWItems.COOKED_KOMODO_DRAGON.get(), 0.35F, 100)
                .unlockedBy(getHasName(OWItems.RAW_KOMODO_DRAGON.get()), has(OWItems.RAW_KOMODO_DRAGON.get()))
                .save(recipeOutput, OperationWild.MOD_ID + ":cooked_komodo_dragon_from_smoking");

        SimpleCookingRecipeBuilder.campfireCooking(Ingredient.of(OWItems.RAW_KOMODO_DRAGON.get()),
                        RecipeCategory.FOOD, OWItems.COOKED_KOMODO_DRAGON.get(), 0.35F, 600)
                .unlockedBy(getHasName(OWItems.RAW_KOMODO_DRAGON.get()), has(OWItems.RAW_KOMODO_DRAGON.get()))
                .save(recipeOutput, OperationWild.MOD_ID + ":cooked_komodo_dragon_from_campfire_cooking");

        SimpleCookingRecipeBuilder.smelting(Ingredient.of(OWItems.RAW_CHAMELEON.get()),
                        RecipeCategory.FOOD, OWItems.COOKED_CHAMELEON.get(), 0.35F, 200)
                .unlockedBy(getHasName(OWItems.RAW_CHAMELEON.get()), has(OWItems.RAW_CHAMELEON.get()))
                .save(recipeOutput, OperationWild.MOD_ID + ":cooked_chameleon_from_smelting");

        SimpleCookingRecipeBuilder.smoking(Ingredient.of(OWItems.RAW_CHAMELEON.get()),
                        RecipeCategory.FOOD, OWItems.COOKED_CHAMELEON.get(), 0.35F, 100)
                .unlockedBy(getHasName(OWItems.RAW_CHAMELEON.get()), has(OWItems.RAW_CHAMELEON.get()))
                .save(recipeOutput, OperationWild.MOD_ID + ":cooked_chameleon_from_smoking");

        SimpleCookingRecipeBuilder.campfireCooking(Ingredient.of(OWItems.RAW_CHAMELEON.get()),
                        RecipeCategory.FOOD, OWItems.COOKED_CHAMELEON.get(), 0.35F, 600)
                .unlockedBy(getHasName(OWItems.RAW_CHAMELEON.get()), has(OWItems.RAW_CHAMELEON.get()))
                .save(recipeOutput, OperationWild.MOD_ID + ":cooked_chameleon_from_campfire_cooking");

        SimpleCookingRecipeBuilder.smelting(Ingredient.of(OWItems.RAW_PRAYING_MANTIS.get()),
                        RecipeCategory.FOOD, OWItems.COOKED_PRAYING_MANTIS.get(), 0.35F, 200)
                .unlockedBy(getHasName(OWItems.RAW_PRAYING_MANTIS.get()), has(OWItems.RAW_PRAYING_MANTIS.get()))
                .save(recipeOutput, OperationWild.MOD_ID + ":cooked_praying_mantis_from_smelting");

        SimpleCookingRecipeBuilder.smoking(Ingredient.of(OWItems.RAW_PRAYING_MANTIS.get()),
                        RecipeCategory.FOOD, OWItems.COOKED_PRAYING_MANTIS.get(), 0.35F, 100)
                .unlockedBy(getHasName(OWItems.RAW_PRAYING_MANTIS.get()), has(OWItems.RAW_PRAYING_MANTIS.get()))
                .save(recipeOutput, OperationWild.MOD_ID + ":cooked_praying_mantis_from_smoking");

        SimpleCookingRecipeBuilder.campfireCooking(Ingredient.of(OWItems.RAW_PRAYING_MANTIS.get()),
                        RecipeCategory.FOOD, OWItems.COOKED_PRAYING_MANTIS.get(), 0.35F, 600)
                .unlockedBy(getHasName(OWItems.RAW_PRAYING_MANTIS.get()), has(OWItems.RAW_PRAYING_MANTIS.get()))
                .save(recipeOutput, OperationWild.MOD_ID + ":cooked_praying_mantis_from_campfire_cooking");

        SimpleCookingRecipeBuilder.smelting(Ingredient.of(OWItems.RAW_CASSOWARY.get()),
                        RecipeCategory.FOOD, OWItems.COOKED_CASSOWARY.get(), 0.35F, 200)
                .unlockedBy(getHasName(OWItems.RAW_CASSOWARY.get()), has(OWItems.RAW_CASSOWARY.get()))
                .save(recipeOutput, OperationWild.MOD_ID + ":cooked_cassowary_from_smelting");

        SimpleCookingRecipeBuilder.smoking(Ingredient.of(OWItems.RAW_CASSOWARY.get()),
                        RecipeCategory.FOOD, OWItems.COOKED_CASSOWARY.get(), 0.35F, 100)
                .unlockedBy(getHasName(OWItems.RAW_CASSOWARY.get()), has(OWItems.RAW_CASSOWARY.get()))
                .save(recipeOutput, OperationWild.MOD_ID + ":cooked_cassowary_from_smoking");

        SimpleCookingRecipeBuilder.campfireCooking(Ingredient.of(OWItems.RAW_CASSOWARY.get()),
                        RecipeCategory.FOOD, OWItems.COOKED_CASSOWARY.get(), 0.35F, 600)
                .unlockedBy(getHasName(OWItems.RAW_CASSOWARY.get()), has(OWItems.RAW_CASSOWARY.get()))
                .save(recipeOutput, OperationWild.MOD_ID + ":cooked_cassowary_from_campfire_cooking");

        SimpleCookingRecipeBuilder.smelting(Ingredient.of(OWItems.RAW_CONDOR.get()),
                        RecipeCategory.FOOD, OWItems.COOKED_CONDOR.get(), 0.35F, 200)
                .unlockedBy(getHasName(OWItems.RAW_CONDOR.get()), has(OWItems.RAW_CONDOR.get()))
                .save(recipeOutput, OperationWild.MOD_ID + ":cooked_condor_from_smelting");

        SimpleCookingRecipeBuilder.smoking(Ingredient.of(OWItems.RAW_CONDOR.get()),
                        RecipeCategory.FOOD, OWItems.COOKED_CONDOR.get(), 0.35F, 100)
                .unlockedBy(getHasName(OWItems.RAW_CONDOR.get()), has(OWItems.RAW_CONDOR.get()))
                .save(recipeOutput, OperationWild.MOD_ID + ":cooked_condor_from_smoking");

        SimpleCookingRecipeBuilder.campfireCooking(Ingredient.of(OWItems.RAW_CONDOR.get()),
                        RecipeCategory.FOOD, OWItems.COOKED_CONDOR.get(), 0.35F, 600)
                .unlockedBy(getHasName(OWItems.RAW_CONDOR.get()), has(OWItems.RAW_CONDOR.get()))
                .save(recipeOutput, OperationWild.MOD_ID + ":cooked_condor_from_campfire_cooking");

        SimpleCookingRecipeBuilder.smelting(Ingredient.of(OWItems.RAW_VULTURE.get()),
                        RecipeCategory.FOOD, OWItems.COOKED_VULTURE.get(), 0.35F, 200)
                .unlockedBy(getHasName(OWItems.RAW_VULTURE.get()), has(OWItems.RAW_VULTURE.get()))
                .save(recipeOutput, OperationWild.MOD_ID + ":cooked_vulture_from_smelting");

        SimpleCookingRecipeBuilder.smoking(Ingredient.of(OWItems.RAW_VULTURE.get()),
                        RecipeCategory.FOOD, OWItems.COOKED_VULTURE.get(), 0.35F, 100)
                .unlockedBy(getHasName(OWItems.RAW_VULTURE.get()), has(OWItems.RAW_VULTURE.get()))
                .save(recipeOutput, OperationWild.MOD_ID + ":cooked_vulture_from_smoking");

        SimpleCookingRecipeBuilder.campfireCooking(Ingredient.of(OWItems.RAW_VULTURE.get()),
                        RecipeCategory.FOOD, OWItems.COOKED_VULTURE.get(), 0.35F, 600)
                .unlockedBy(getHasName(OWItems.RAW_VULTURE.get()), has(OWItems.RAW_VULTURE.get()))
                .save(recipeOutput, OperationWild.MOD_ID + ":cooked_vulture_from_campfire_cooking");

        SimpleCookingRecipeBuilder.smelting(Ingredient.of(OWItems.RAW_TOUCAN.get()),
                        RecipeCategory.FOOD, OWItems.COOKED_TOUCAN.get(), 0.35F, 200)
                .unlockedBy(getHasName(OWItems.RAW_TOUCAN.get()), has(OWItems.RAW_TOUCAN.get()))
                .save(recipeOutput, OperationWild.MOD_ID + ":cooked_toucan_from_smelting");

        SimpleCookingRecipeBuilder.smoking(Ingredient.of(OWItems.RAW_TOUCAN.get()),
                        RecipeCategory.FOOD, OWItems.COOKED_TOUCAN.get(), 0.35F, 100)
                .unlockedBy(getHasName(OWItems.RAW_TOUCAN.get()), has(OWItems.RAW_TOUCAN.get()))
                .save(recipeOutput, OperationWild.MOD_ID + ":cooked_toucan_from_smoking");

        SimpleCookingRecipeBuilder.campfireCooking(Ingredient.of(OWItems.RAW_TOUCAN.get()),
                        RecipeCategory.FOOD, OWItems.COOKED_TOUCAN.get(), 0.35F, 600)
                .unlockedBy(getHasName(OWItems.RAW_TOUCAN.get()), has(OWItems.RAW_TOUCAN.get()))
                .save(recipeOutput, OperationWild.MOD_ID + ":cooked_toucan_from_campfire_cooking");

        SimpleCookingRecipeBuilder.smelting(Ingredient.of(OWItems.RAW_WALRUS.get()),
                        RecipeCategory.FOOD, OWItems.COOKED_WALRUS.get(), 0.35F, 200)
                .unlockedBy(getHasName(OWItems.RAW_WALRUS.get()), has(OWItems.RAW_WALRUS.get()))
                .save(recipeOutput, OperationWild.MOD_ID + ":cooked_walrus_from_smelting");

        SimpleCookingRecipeBuilder.smoking(Ingredient.of(OWItems.RAW_WALRUS.get()),
                        RecipeCategory.FOOD, OWItems.COOKED_WALRUS.get(), 0.35F, 100)
                .unlockedBy(getHasName(OWItems.RAW_WALRUS.get()), has(OWItems.RAW_WALRUS.get()))
                .save(recipeOutput, OperationWild.MOD_ID + ":cooked_walrus_from_smoking");

        SimpleCookingRecipeBuilder.campfireCooking(Ingredient.of(OWItems.RAW_WALRUS.get()),
                        RecipeCategory.FOOD, OWItems.COOKED_WALRUS.get(), 0.35F, 600)
                .unlockedBy(getHasName(OWItems.RAW_WALRUS.get()), has(OWItems.RAW_WALRUS.get()))
                .save(recipeOutput, OperationWild.MOD_ID + ":cooked_walrus_from_campfire_cooking");

        SimpleCookingRecipeBuilder.smelting(Ingredient.of(OWItems.RAW_ORCA.get()),
                        RecipeCategory.FOOD, OWItems.COOKED_ORCA.get(), 0.35F, 200)
                .unlockedBy(getHasName(OWItems.RAW_ORCA.get()), has(OWItems.RAW_ORCA.get()))
                .save(recipeOutput, OperationWild.MOD_ID + ":cooked_orca_from_smelting");

        SimpleCookingRecipeBuilder.smoking(Ingredient.of(OWItems.RAW_ORCA.get()),
                        RecipeCategory.FOOD, OWItems.COOKED_ORCA.get(), 0.35F, 100)
                .unlockedBy(getHasName(OWItems.RAW_ORCA.get()), has(OWItems.RAW_ORCA.get()))
                .save(recipeOutput, OperationWild.MOD_ID + ":cooked_orca_from_smoking");

        SimpleCookingRecipeBuilder.campfireCooking(Ingredient.of(OWItems.RAW_ORCA.get()),
                        RecipeCategory.FOOD, OWItems.COOKED_ORCA.get(), 0.35F, 600)
                .unlockedBy(getHasName(OWItems.RAW_ORCA.get()), has(OWItems.RAW_ORCA.get()))
                .save(recipeOutput, OperationWild.MOD_ID + ":cooked_orca_from_campfire_cooking");

        SimpleCookingRecipeBuilder.smelting(Ingredient.of(OWItems.RAW_WHALE.get()),
                        RecipeCategory.FOOD, OWItems.COOKED_WHALE.get(), 0.35F, 200)
                .unlockedBy(getHasName(OWItems.RAW_WHALE.get()), has(OWItems.RAW_WHALE.get()))
                .save(recipeOutput, OperationWild.MOD_ID + ":cooked_whale_from_smelting");

        SimpleCookingRecipeBuilder.smoking(Ingredient.of(OWItems.RAW_WHALE.get()),
                        RecipeCategory.FOOD, OWItems.COOKED_WHALE.get(), 0.35F, 100)
                .unlockedBy(getHasName(OWItems.RAW_WHALE.get()), has(OWItems.RAW_WHALE.get()))
                .save(recipeOutput, OperationWild.MOD_ID + ":cooked_whale_from_smoking");

        SimpleCookingRecipeBuilder.campfireCooking(Ingredient.of(OWItems.RAW_WHALE.get()),
                        RecipeCategory.FOOD, OWItems.COOKED_WHALE.get(), 0.35F, 600)
                .unlockedBy(getHasName(OWItems.RAW_WHALE.get()), has(OWItems.RAW_WHALE.get()))
                .save(recipeOutput, OperationWild.MOD_ID + ":cooked_whale_from_campfire_cooking");

        SimpleCookingRecipeBuilder.smelting(Ingredient.of(OWItems.RAW_COLOSSAL_SQUID.get()),
                        RecipeCategory.FOOD, OWItems.COOKED_COLOSSAL_SQUID.get(), 0.35F, 200)
                .unlockedBy(getHasName(OWItems.RAW_COLOSSAL_SQUID.get()), has(OWItems.RAW_COLOSSAL_SQUID.get()))
                .save(recipeOutput, OperationWild.MOD_ID + ":cooked_colossal_squid_from_smelting");

        SimpleCookingRecipeBuilder.smoking(Ingredient.of(OWItems.RAW_COLOSSAL_SQUID.get()),
                        RecipeCategory.FOOD, OWItems.COOKED_COLOSSAL_SQUID.get(), 0.35F, 100)
                .unlockedBy(getHasName(OWItems.RAW_COLOSSAL_SQUID.get()), has(OWItems.RAW_COLOSSAL_SQUID.get()))
                .save(recipeOutput, OperationWild.MOD_ID + ":cooked_colossal_squid_from_smoking");

        SimpleCookingRecipeBuilder.campfireCooking(Ingredient.of(OWItems.RAW_COLOSSAL_SQUID.get()),
                        RecipeCategory.FOOD, OWItems.COOKED_COLOSSAL_SQUID.get(), 0.35F, 600)
                .unlockedBy(getHasName(OWItems.RAW_COLOSSAL_SQUID.get()), has(OWItems.RAW_COLOSSAL_SQUID.get()))
                .save(recipeOutput, OperationWild.MOD_ID + ":cooked_colossal_squid_from_campfire_cooking");

        SimpleCookingRecipeBuilder.smelting(Ingredient.of(OWItems.RAW_HAMMERHEAD_SHARK.get()),
                        RecipeCategory.FOOD, OWItems.COOKED_HAMMERHEAD_SHARK.get(), 0.35F, 200)
                .unlockedBy(getHasName(OWItems.RAW_HAMMERHEAD_SHARK.get()), has(OWItems.RAW_HAMMERHEAD_SHARK.get()))
                .save(recipeOutput, OperationWild.MOD_ID + ":cooked_hammerhead_shark_from_smelting");

        SimpleCookingRecipeBuilder.smoking(Ingredient.of(OWItems.RAW_HAMMERHEAD_SHARK.get()),
                        RecipeCategory.FOOD, OWItems.COOKED_HAMMERHEAD_SHARK.get(), 0.35F, 100)
                .unlockedBy(getHasName(OWItems.RAW_HAMMERHEAD_SHARK.get()), has(OWItems.RAW_HAMMERHEAD_SHARK.get()))
                .save(recipeOutput, OperationWild.MOD_ID + ":cooked_hammerhead_shark_from_smoking");

        SimpleCookingRecipeBuilder.campfireCooking(Ingredient.of(OWItems.RAW_HAMMERHEAD_SHARK.get()),
                        RecipeCategory.FOOD, OWItems.COOKED_HAMMERHEAD_SHARK.get(), 0.35F, 600)
                .unlockedBy(getHasName(OWItems.RAW_HAMMERHEAD_SHARK.get()), has(OWItems.RAW_HAMMERHEAD_SHARK.get()))
                .save(recipeOutput, OperationWild.MOD_ID + ":cooked_hammerhead_shark_from_campfire_cooking");

        SimpleCookingRecipeBuilder.smelting(Ingredient.of(OWItems.RAW_MANTA.get()),
                        RecipeCategory.FOOD, OWItems.COOKED_MANTA.get(), 0.35F, 200)
                .unlockedBy(getHasName(OWItems.RAW_MANTA.get()), has(OWItems.RAW_MANTA.get()))
                .save(recipeOutput, OperationWild.MOD_ID + ":cooked_manta_from_smelting");

        SimpleCookingRecipeBuilder.smoking(Ingredient.of(OWItems.RAW_MANTA.get()),
                        RecipeCategory.FOOD, OWItems.COOKED_MANTA.get(), 0.35F, 100)
                .unlockedBy(getHasName(OWItems.RAW_MANTA.get()), has(OWItems.RAW_MANTA.get()))
                .save(recipeOutput, OperationWild.MOD_ID + ":cooked_manta_from_smoking");

        SimpleCookingRecipeBuilder.campfireCooking(Ingredient.of(OWItems.RAW_MANTA.get()),
                        RecipeCategory.FOOD, OWItems.COOKED_MANTA.get(), 0.35F, 600)
                .unlockedBy(getHasName(OWItems.RAW_MANTA.get()), has(OWItems.RAW_MANTA.get()))
                .save(recipeOutput, OperationWild.MOD_ID + ":cooked_manta_from_campfire_cooking");

        SimpleCookingRecipeBuilder.smelting(Ingredient.of(OWItems.RAW_OARFISH.get()),
                        RecipeCategory.FOOD, OWItems.COOKED_OARFISH.get(), 0.35F, 200)
                .unlockedBy(getHasName(OWItems.RAW_OARFISH.get()), has(OWItems.RAW_OARFISH.get()))
                .save(recipeOutput, OperationWild.MOD_ID + ":cooked_oarfish_from_smelting");

        SimpleCookingRecipeBuilder.smoking(Ingredient.of(OWItems.RAW_OARFISH.get()),
                        RecipeCategory.FOOD, OWItems.COOKED_OARFISH.get(), 0.35F, 100)
                .unlockedBy(getHasName(OWItems.RAW_OARFISH.get()), has(OWItems.RAW_OARFISH.get()))
                .save(recipeOutput, OperationWild.MOD_ID + ":cooked_oarfish_from_smoking");

        SimpleCookingRecipeBuilder.campfireCooking(Ingredient.of(OWItems.RAW_OARFISH.get()),
                        RecipeCategory.FOOD, OWItems.COOKED_OARFISH.get(), 0.35F, 600)
                .unlockedBy(getHasName(OWItems.RAW_OARFISH.get()), has(OWItems.RAW_OARFISH.get()))
                .save(recipeOutput, OperationWild.MOD_ID + ":cooked_oarfish_from_campfire_cooking");


    }

    protected static <T extends AbstractCookingRecipe> void oreCooking(RecipeOutput recipeOutput, RecipeSerializer<T> pCookingSerializer, AbstractCookingRecipe.Factory<T> factory,
                                                                       List<ItemLike> pIngredients, RecipeCategory pCategory, ItemLike pResult, float pExperience, int pCookingTime, String pGroup, String pRecipeName) {
        for(ItemLike itemlike : pIngredients) {
            SimpleCookingRecipeBuilder.generic(Ingredient.of(itemlike), pCategory, pResult, pExperience, pCookingTime, pCookingSerializer, factory).group(pGroup).unlockedBy(getHasName(itemlike), has(itemlike))
                    .save(recipeOutput, OperationWild.MOD_ID + ":" + getItemName(pResult) + pRecipeName + "_" + getItemName(itemlike));
        }
    }


    private void ebonyRecipes(RecipeOutput recipeOutput) {
        String group = "ebony_planks";
        var planks = OWBlocks.EBONY_PLANKS.get();
        String hasPlanks = getHasName(planks);

        planksFromLogs(recipeOutput, planks, OWTags.Items.EBONY_LOGS, 4);
        woodFromLogs(recipeOutput, OWBlocks.EBONY_WOOD.get(), OWBlocks.EBONY_LOG.get());
        woodFromLogs(recipeOutput, OWBlocks.STRIPPED_EBONY_WOOD.get(), OWBlocks.STRIPPED_EBONY_LOG.get());
        stairBuilder(OWBlocks.EBONY_STAIRS.get(), Ingredient.of(planks)).group(group).unlockedBy(hasPlanks, has(planks)).save(recipeOutput);
        slab(recipeOutput, RecipeCategory.BUILDING_BLOCKS, OWBlocks.EBONY_SLAB.get(), planks);
        buttonBuilder(OWBlocks.EBONY_BUTTON.get(), Ingredient.of(planks)).group(group).unlockedBy(hasPlanks, has(planks)).save(recipeOutput);
        pressurePlate(recipeOutput, OWBlocks.EBONY_PRESSURE_PLATE.get(), planks);
        fenceBuilder(OWBlocks.EBONY_FENCE.get(), Ingredient.of(planks)).group(group).unlockedBy(hasPlanks, has(planks)).save(recipeOutput);
        fenceGateBuilder(OWBlocks.EBONY_FENCE_GATE.get(), Ingredient.of(planks)).group(group).unlockedBy(hasPlanks, has(planks)).save(recipeOutput);
        doorBuilder(OWBlocks.EBONY_DOOR.get(), Ingredient.of(planks)).group(group).unlockedBy(hasPlanks, has(planks)).save(recipeOutput);
        trapdoorBuilder(OWBlocks.EBONY_TRAPDOOR.get(), Ingredient.of(planks)).group(group).unlockedBy(hasPlanks, has(planks)).save(recipeOutput);
        signBuilder(OWItems.EBONY_SIGN.get(), Ingredient.of(planks)).group(group).unlockedBy(hasPlanks, has(planks)).save(recipeOutput);
        hangingSign(recipeOutput, OWItems.EBONY_HANGING_SIGN.get(), OWBlocks.STRIPPED_EBONY_LOG.get());
        woodenBoat(recipeOutput, OWItems.EBONY_BOAT.get(), planks);
        chestBoat(recipeOutput, OWItems.EBONY_CHEST_BOAT.get(), OWItems.EBONY_BOAT.get());
    }

    private void cypressRecipes(RecipeOutput recipeOutput) {
        String group = "cypress_planks";
        var planks = OWBlocks.CYPRESS_PLANKS.get();
        String hasPlanks = getHasName(planks);

        planksFromLogs(recipeOutput, planks, OWTags.Items.CYPRESS_LOGS, 4);
        woodFromLogs(recipeOutput, OWBlocks.CYPRESS_WOOD.get(), OWBlocks.CYPRESS_LOG.get());
        woodFromLogs(recipeOutput, OWBlocks.STRIPPED_CYPRESS_WOOD.get(), OWBlocks.STRIPPED_CYPRESS_LOG.get());
        stairBuilder(OWBlocks.CYPRESS_STAIRS.get(), Ingredient.of(planks)).group(group).unlockedBy(hasPlanks, has(planks)).save(recipeOutput);
        slab(recipeOutput, RecipeCategory.BUILDING_BLOCKS, OWBlocks.CYPRESS_SLAB.get(), planks);
        buttonBuilder(OWBlocks.CYPRESS_BUTTON.get(), Ingredient.of(planks)).group(group).unlockedBy(hasPlanks, has(planks)).save(recipeOutput);
        pressurePlate(recipeOutput, OWBlocks.CYPRESS_PRESSURE_PLATE.get(), planks);
        fenceBuilder(OWBlocks.CYPRESS_FENCE.get(), Ingredient.of(planks)).group(group).unlockedBy(hasPlanks, has(planks)).save(recipeOutput);
        fenceGateBuilder(OWBlocks.CYPRESS_FENCE_GATE.get(), Ingredient.of(planks)).group(group).unlockedBy(hasPlanks, has(planks)).save(recipeOutput);
        doorBuilder(OWBlocks.CYPRESS_DOOR.get(), Ingredient.of(planks)).group(group).unlockedBy(hasPlanks, has(planks)).save(recipeOutput);
        trapdoorBuilder(OWBlocks.CYPRESS_TRAPDOOR.get(), Ingredient.of(planks)).group(group).unlockedBy(hasPlanks, has(planks)).save(recipeOutput);
        signBuilder(OWItems.CYPRESS_SIGN.get(), Ingredient.of(planks)).group(group).unlockedBy(hasPlanks, has(planks)).save(recipeOutput);
        hangingSign(recipeOutput, OWItems.CYPRESS_HANGING_SIGN.get(), OWBlocks.STRIPPED_CYPRESS_LOG.get());
        woodenBoat(recipeOutput, OWItems.CYPRESS_BOAT.get(), planks);
        chestBoat(recipeOutput, OWItems.CYPRESS_CHEST_BOAT.get(), OWItems.CYPRESS_BOAT.get());
    }

    private void baobabRecipes(RecipeOutput recipeOutput) {
        String group = "baobab_planks";
        var planks = OWBlocks.BAOBAB_PLANKS.get();
        String hasPlanks = getHasName(planks);

        planksFromLogs(recipeOutput, planks, OWTags.Items.BAOBAB_LOGS, 4);
        woodFromLogs(recipeOutput, OWBlocks.BAOBAB_WOOD.get(), OWBlocks.BAOBAB_LOG.get());
        woodFromLogs(recipeOutput, OWBlocks.STRIPPED_BAOBAB_WOOD.get(), OWBlocks.STRIPPED_BAOBAB_LOG.get());
        stairBuilder(OWBlocks.BAOBAB_STAIRS.get(), Ingredient.of(planks)).group(group).unlockedBy(hasPlanks, has(planks)).save(recipeOutput);
        slab(recipeOutput, RecipeCategory.BUILDING_BLOCKS, OWBlocks.BAOBAB_SLAB.get(), planks);
        buttonBuilder(OWBlocks.BAOBAB_BUTTON.get(), Ingredient.of(planks)).group(group).unlockedBy(hasPlanks, has(planks)).save(recipeOutput);
        pressurePlate(recipeOutput, OWBlocks.BAOBAB_PRESSURE_PLATE.get(), planks);
        fenceBuilder(OWBlocks.BAOBAB_FENCE.get(), Ingredient.of(planks)).group(group).unlockedBy(hasPlanks, has(planks)).save(recipeOutput);
        fenceGateBuilder(OWBlocks.BAOBAB_FENCE_GATE.get(), Ingredient.of(planks)).group(group).unlockedBy(hasPlanks, has(planks)).save(recipeOutput);
        doorBuilder(OWBlocks.BAOBAB_DOOR.get(), Ingredient.of(planks)).group(group).unlockedBy(hasPlanks, has(planks)).save(recipeOutput);
        trapdoorBuilder(OWBlocks.BAOBAB_TRAPDOOR.get(), Ingredient.of(planks)).group(group).unlockedBy(hasPlanks, has(planks)).save(recipeOutput);
        signBuilder(OWItems.BAOBAB_SIGN.get(), Ingredient.of(planks)).group(group).unlockedBy(hasPlanks, has(planks)).save(recipeOutput);
        hangingSign(recipeOutput, OWItems.BAOBAB_HANGING_SIGN.get(), OWBlocks.STRIPPED_BAOBAB_LOG.get());
        woodenBoat(recipeOutput, OWItems.BAOBAB_BOAT.get(), planks);
        chestBoat(recipeOutput, OWItems.BAOBAB_CHEST_BOAT.get(), OWItems.BAOBAB_BOAT.get());
    }

    private void pineRecipes(RecipeOutput recipeOutput) {
        String group = "pine_planks";
        var planks = OWBlocks.PINE_PLANKS.get();
        String hasPlanks = getHasName(planks);

        planksFromLogs(recipeOutput, planks, OWTags.Items.PINE_LOGS, 4);
        woodFromLogs(recipeOutput, OWBlocks.PINE_WOOD.get(), OWBlocks.PINE_LOG.get());
        woodFromLogs(recipeOutput, OWBlocks.STRIPPED_PINE_WOOD.get(), OWBlocks.STRIPPED_PINE_LOG.get());
        stairBuilder(OWBlocks.PINE_STAIRS.get(), Ingredient.of(planks)).group(group).unlockedBy(hasPlanks, has(planks)).save(recipeOutput);
        slab(recipeOutput, RecipeCategory.BUILDING_BLOCKS, OWBlocks.PINE_SLAB.get(), planks);
        buttonBuilder(OWBlocks.PINE_BUTTON.get(), Ingredient.of(planks)).group(group).unlockedBy(hasPlanks, has(planks)).save(recipeOutput);
        pressurePlate(recipeOutput, OWBlocks.PINE_PRESSURE_PLATE.get(), planks);
        fenceBuilder(OWBlocks.PINE_FENCE.get(), Ingredient.of(planks)).group(group).unlockedBy(hasPlanks, has(planks)).save(recipeOutput);
        fenceGateBuilder(OWBlocks.PINE_FENCE_GATE.get(), Ingredient.of(planks)).group(group).unlockedBy(hasPlanks, has(planks)).save(recipeOutput);
        doorBuilder(OWBlocks.PINE_DOOR.get(), Ingredient.of(planks)).group(group).unlockedBy(hasPlanks, has(planks)).save(recipeOutput);
        trapdoorBuilder(OWBlocks.PINE_TRAPDOOR.get(), Ingredient.of(planks)).group(group).unlockedBy(hasPlanks, has(planks)).save(recipeOutput);
        signBuilder(OWItems.PINE_SIGN.get(), Ingredient.of(planks)).group(group).unlockedBy(hasPlanks, has(planks)).save(recipeOutput);
        hangingSign(recipeOutput, OWItems.PINE_HANGING_SIGN.get(), OWBlocks.STRIPPED_PINE_LOG.get());
        woodenBoat(recipeOutput, OWItems.PINE_BOAT.get(), planks);
        chestBoat(recipeOutput, OWItems.PINE_CHEST_BOAT.get(), OWItems.PINE_BOAT.get());
    }

    private void larchRecipes(RecipeOutput recipeOutput) {
        String group = "larch_planks";
        var planks = OWBlocks.LARCH_PLANKS.get();
        String hasPlanks = getHasName(planks);

        planksFromLogs(recipeOutput, planks, OWTags.Items.LARCH_LOGS, 4);
        woodFromLogs(recipeOutput, OWBlocks.LARCH_WOOD.get(), OWBlocks.LARCH_LOG.get());
        woodFromLogs(recipeOutput, OWBlocks.STRIPPED_LARCH_WOOD.get(), OWBlocks.STRIPPED_LARCH_LOG.get());
        stairBuilder(OWBlocks.LARCH_STAIRS.get(), Ingredient.of(planks)).group(group).unlockedBy(hasPlanks, has(planks)).save(recipeOutput);
        slab(recipeOutput, RecipeCategory.BUILDING_BLOCKS, OWBlocks.LARCH_SLAB.get(), planks);
        buttonBuilder(OWBlocks.LARCH_BUTTON.get(), Ingredient.of(planks)).group(group).unlockedBy(hasPlanks, has(planks)).save(recipeOutput);
        pressurePlate(recipeOutput, OWBlocks.LARCH_PRESSURE_PLATE.get(), planks);
        fenceBuilder(OWBlocks.LARCH_FENCE.get(), Ingredient.of(planks)).group(group).unlockedBy(hasPlanks, has(planks)).save(recipeOutput);
        fenceGateBuilder(OWBlocks.LARCH_FENCE_GATE.get(), Ingredient.of(planks)).group(group).unlockedBy(hasPlanks, has(planks)).save(recipeOutput);
        doorBuilder(OWBlocks.LARCH_DOOR.get(), Ingredient.of(planks)).group(group).unlockedBy(hasPlanks, has(planks)).save(recipeOutput);
        trapdoorBuilder(OWBlocks.LARCH_TRAPDOOR.get(), Ingredient.of(planks)).group(group).unlockedBy(hasPlanks, has(planks)).save(recipeOutput);
        signBuilder(OWItems.LARCH_SIGN.get(), Ingredient.of(planks)).group(group).unlockedBy(hasPlanks, has(planks)).save(recipeOutput);
        hangingSign(recipeOutput, OWItems.LARCH_HANGING_SIGN.get(), OWBlocks.STRIPPED_LARCH_LOG.get());
        woodenBoat(recipeOutput, OWItems.LARCH_BOAT.get(), planks);
        chestBoat(recipeOutput, OWItems.LARCH_CHEST_BOAT.get(), OWItems.LARCH_BOAT.get());
    }

    private void palmRecipes(RecipeOutput recipeOutput) {
        String group = "palm_planks";
        var planks = OWBlocks.PALM_PLANKS.get();
        String hasPlanks = getHasName(planks);

        planksFromLogs(recipeOutput, planks, OWTags.Items.PALM_LOGS, 4);
        woodFromLogs(recipeOutput, OWBlocks.PALM_WOOD.get(), OWBlocks.PALM_LOG.get());
        woodFromLogs(recipeOutput, OWBlocks.STRIPPED_PALM_WOOD.get(), OWBlocks.STRIPPED_PALM_LOG.get());
        stairBuilder(OWBlocks.PALM_STAIRS.get(), Ingredient.of(planks)).group(group).unlockedBy(hasPlanks, has(planks)).save(recipeOutput);
        slab(recipeOutput, RecipeCategory.BUILDING_BLOCKS, OWBlocks.PALM_SLAB.get(), planks);
        buttonBuilder(OWBlocks.PALM_BUTTON.get(), Ingredient.of(planks)).group(group).unlockedBy(hasPlanks, has(planks)).save(recipeOutput);
        pressurePlate(recipeOutput, OWBlocks.PALM_PRESSURE_PLATE.get(), planks);
        fenceBuilder(OWBlocks.PALM_FENCE.get(), Ingredient.of(planks)).group(group).unlockedBy(hasPlanks, has(planks)).save(recipeOutput);
        fenceGateBuilder(OWBlocks.PALM_FENCE_GATE.get(), Ingredient.of(planks)).group(group).unlockedBy(hasPlanks, has(planks)).save(recipeOutput);
        doorBuilder(OWBlocks.PALM_DOOR.get(), Ingredient.of(planks)).group(group).unlockedBy(hasPlanks, has(planks)).save(recipeOutput);
        trapdoorBuilder(OWBlocks.PALM_TRAPDOOR.get(), Ingredient.of(planks)).group(group).unlockedBy(hasPlanks, has(planks)).save(recipeOutput);
        signBuilder(OWItems.PALM_SIGN.get(), Ingredient.of(planks)).group(group).unlockedBy(hasPlanks, has(planks)).save(recipeOutput);
        hangingSign(recipeOutput, OWItems.PALM_HANGING_SIGN.get(), OWBlocks.STRIPPED_PALM_LOG.get());
        woodenBoat(recipeOutput, OWItems.PALM_BOAT.get(), planks);
        chestBoat(recipeOutput, OWItems.PALM_CHEST_BOAT.get(), OWItems.PALM_BOAT.get());
    }

    private void redwoodRecipes(RecipeOutput recipeOutput) {
        String group = "redwood_planks";
        var planks = OWBlocks.REDWOOD_PLANKS.get();
        String hasPlanks = getHasName(planks);

        planksFromLogs(recipeOutput, planks, OWTags.Items.REDWOOD_LOGS, 4);
        woodFromLogs(recipeOutput, OWBlocks.REDWOOD_WOOD.get(), OWBlocks.REDWOOD_LOG.get());
        woodFromLogs(recipeOutput, OWBlocks.STRIPPED_REDWOOD_WOOD.get(), OWBlocks.STRIPPED_REDWOOD_LOG.get());
        stairBuilder(OWBlocks.REDWOOD_STAIRS.get(), Ingredient.of(planks)).group(group).unlockedBy(hasPlanks, has(planks)).save(recipeOutput);
        slab(recipeOutput, RecipeCategory.BUILDING_BLOCKS, OWBlocks.REDWOOD_SLAB.get(), planks);
        buttonBuilder(OWBlocks.REDWOOD_BUTTON.get(), Ingredient.of(planks)).group(group).unlockedBy(hasPlanks, has(planks)).save(recipeOutput);
        pressurePlate(recipeOutput, OWBlocks.REDWOOD_PRESSURE_PLATE.get(), planks);
        fenceBuilder(OWBlocks.REDWOOD_FENCE.get(), Ingredient.of(planks)).group(group).unlockedBy(hasPlanks, has(planks)).save(recipeOutput);
        fenceGateBuilder(OWBlocks.REDWOOD_FENCE_GATE.get(), Ingredient.of(planks)).group(group).unlockedBy(hasPlanks, has(planks)).save(recipeOutput);
        doorBuilder(OWBlocks.REDWOOD_DOOR.get(), Ingredient.of(planks)).group(group).unlockedBy(hasPlanks, has(planks)).save(recipeOutput);
        trapdoorBuilder(OWBlocks.REDWOOD_TRAPDOOR.get(), Ingredient.of(planks)).group(group).unlockedBy(hasPlanks, has(planks)).save(recipeOutput);
        signBuilder(OWItems.REDWOOD_SIGN.get(), Ingredient.of(planks)).group(group).unlockedBy(hasPlanks, has(planks)).save(recipeOutput);
        hangingSign(recipeOutput, OWItems.REDWOOD_HANGING_SIGN.get(), OWBlocks.STRIPPED_REDWOOD_LOG.get());
        woodenBoat(recipeOutput, OWItems.REDWOOD_BOAT.get(), planks);
        chestBoat(recipeOutput, OWItems.REDWOOD_CHEST_BOAT.get(), OWItems.REDWOOD_BOAT.get());
    }

    private void willowRecipes(RecipeOutput recipeOutput) {
        String group = "willow_planks";
        var planks = OWBlocks.WILLOW_PLANKS.get();
        String hasPlanks = getHasName(planks);

        planksFromLogs(recipeOutput, planks, OWTags.Items.WILLOW_LOGS, 4);
        woodFromLogs(recipeOutput, OWBlocks.WILLOW_WOOD.get(), OWBlocks.WILLOW_LOG.get());
        woodFromLogs(recipeOutput, OWBlocks.STRIPPED_WILLOW_WOOD.get(), OWBlocks.STRIPPED_WILLOW_LOG.get());
        stairBuilder(OWBlocks.WILLOW_STAIRS.get(), Ingredient.of(planks)).group(group).unlockedBy(hasPlanks, has(planks)).save(recipeOutput);
        slab(recipeOutput, RecipeCategory.BUILDING_BLOCKS, OWBlocks.WILLOW_SLAB.get(), planks);
        buttonBuilder(OWBlocks.WILLOW_BUTTON.get(), Ingredient.of(planks)).group(group).unlockedBy(hasPlanks, has(planks)).save(recipeOutput);
        pressurePlate(recipeOutput, OWBlocks.WILLOW_PRESSURE_PLATE.get(), planks);
        fenceBuilder(OWBlocks.WILLOW_FENCE.get(), Ingredient.of(planks)).group(group).unlockedBy(hasPlanks, has(planks)).save(recipeOutput);
        fenceGateBuilder(OWBlocks.WILLOW_FENCE_GATE.get(), Ingredient.of(planks)).group(group).unlockedBy(hasPlanks, has(planks)).save(recipeOutput);
        doorBuilder(OWBlocks.WILLOW_DOOR.get(), Ingredient.of(planks)).group(group).unlockedBy(hasPlanks, has(planks)).save(recipeOutput);
        trapdoorBuilder(OWBlocks.WILLOW_TRAPDOOR.get(), Ingredient.of(planks)).group(group).unlockedBy(hasPlanks, has(planks)).save(recipeOutput);
        signBuilder(OWItems.WILLOW_SIGN.get(), Ingredient.of(planks)).group(group).unlockedBy(hasPlanks, has(planks)).save(recipeOutput);
        hangingSign(recipeOutput, OWItems.WILLOW_HANGING_SIGN.get(), OWBlocks.STRIPPED_WILLOW_LOG.get());
        woodenBoat(recipeOutput, OWItems.WILLOW_BOAT.get(), planks);
        chestBoat(recipeOutput, OWItems.WILLOW_CHEST_BOAT.get(), OWItems.WILLOW_BOAT.get());
    }
}
