package net.tiew.operationWild.item;

import net.minecraft.tags.BlockTags;
import net.minecraft.world.item.Tier;
import net.minecraft.world.item.crafting.Ingredient;
import net.neoforged.neoforge.common.SimpleTier;
import net.tiew.operationWild.core.OWTags;

public class OWToolsTiers {
    public static final Tier JADE = new SimpleTier(
            OWTags.Blocks.INCORRECT_FOR_JADE_TOOL,
            438,
            5.5f,
            2.0f,
            16,
            () -> Ingredient.of(OWItems.JADE.get())
    );

    public static final Tier RUBY = new SimpleTier(
            OWTags.Blocks.INCORRECT_FOR_RUBY_TOOL,
            1734,
            8f,
            3.5f,
            12,
            () -> Ingredient.of(OWItems.RUBY.get())
    );

    public static final Tier STEEL = new SimpleTier(
            BlockTags.INCORRECT_FOR_IRON_TOOL,
            1024,
            7.0f,
            2.0f,
            14,
            () -> Ingredient.of(OWItems.STEEL_INGOT.get())
    );

    public static final Tier MANTIS = new SimpleTier(
            OWTags.Blocks.INCORRECT_FOR_PRIMITIVE_TOOL,
            500,
            5f,
            2f,
            12,
            () -> Ingredient.of(OWItems.MANTIS_ARM.get())
    );

    public static final Tier SCAVENGER = new SimpleTier(
            OWTags.Blocks.INCORRECT_FOR_PRIMITIVE_TOOL,
            350,
            4f,
            1f,
            10,
            () -> Ingredient.of(OWItems.SCAVENGER_BEAK.get())
    );

    public static final Tier BURROWER = new SimpleTier(
            OWTags.Blocks.INCORRECT_FOR_PRIMITIVE_TOOL,
            450,
            4f,
            0f,
            10,
            () -> Ingredient.of(OWItems.MOLE_CLAW.get())
    );

    public static final Tier PRIMITIVE = new SimpleTier(
            OWTags.Blocks.INCORRECT_FOR_PRIMITIVE_TOOL,
            211,
            3f,
            0f,
            6,
            () -> Ingredient.of(OWItems.TIGER_FUR.get())
    );
}