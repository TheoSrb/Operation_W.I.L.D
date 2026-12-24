package net.tiew.operationWild.datagen;

import net.minecraft.core.HolderLookup;
import net.minecraft.data.PackOutput;
import net.minecraft.data.recipes.*;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.AbstractCookingRecipe;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.block.Blocks;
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

    @Override
    protected void buildRecipes(RecipeOutput recipeOutput) {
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
                .pattern("   ")
                .pattern("TTT")
                .pattern("IRI")
                .define('T', OWItems.PREDATOR_TOOTH.get())
                .define('I', Items.IRON_INGOT)
                .define('R', Items.REDSTONE)
                .unlockedBy(getHasName(OWItems.PREDATOR_TOOTH.get()), has(OWItems.PREDATOR_TOOTH.get())).save(recipeOutput);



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

        ShapedRecipeBuilder.shaped(RecipeCategory.COMBAT, OWItems.PRIMITIVE_ELECTRIC_MACE.get(), 1)
                .pattern("TLT")
                .pattern("FTF")
                .pattern(" * ")
                .define('T', OWItems.STINGING_FILAMENT.get())
                .define('L', net.minecraft.tags.ItemTags.LOGS)
                .define('F', OWItems.PLANT_FIBER.get())
                .define('*', Items.STICK)
                .unlockedBy(getHasName(OWItems.STINGING_FILAMENT.get()), has(OWItems.STINGING_FILAMENT.get())).save(recipeOutput);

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
