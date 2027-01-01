package net.tiew.operationWild.datagen;

import net.minecraft.core.HolderLookup;
import net.minecraft.data.PackOutput;
import net.minecraft.data.tags.ItemTagsProvider;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.neoforged.neoforge.common.Tags;
import net.neoforged.neoforge.common.data.ExistingFileHelper;
import net.tiew.operationWild.OperationWild;
import net.tiew.operationWild.block.OWBlocks;
import net.tiew.operationWild.item.OWItems;
import net.tiew.operationWild.core.OWTags;

import javax.annotation.Nullable;
import java.util.concurrent.CompletableFuture;

public class OWItemTagProvider extends ItemTagsProvider {

    public OWItemTagProvider(PackOutput output, CompletableFuture<HolderLookup.Provider> lookupProvider,
                             CompletableFuture<TagLookup<Block>> blockTags, @Nullable ExistingFileHelper existingFileHelper) {
        super(output, lookupProvider, blockTags, OperationWild.MOD_ID, existingFileHelper);
    }

    @Override
    protected void addTags(HolderLookup.Provider provider) {

        copy(OWTags.Blocks.REDWOOD_LOGS, OWTags.Items.REDWOOD_LOGS);
        tag(ItemTags.LOGS_THAT_BURN).addTag(OWTags.Items.REDWOOD_LOGS);
        tag(ItemTags.PLANKS).add(OWBlocks.REDWOOD_PLANKS.get().asItem());
        tag(ItemTags.STAIRS).add(OWBlocks.SMOOTH_IVORY_STAIRS.get().asItem()).add(OWBlocks.IVORY_BRICK_STAIRS.get().asItem()).add(OWBlocks.TEMPLE_BRICK_STAIRS.get().asItem()).add(OWBlocks.MOSSY_TEMPLE_BRICK_STAIRS.get().asItem());
        tag(ItemTags.SLABS).add(OWBlocks.SMOOTH_IVORY_SLAB.get().asItem()).add(OWBlocks.IVORY_BRICK_SLAB.get().asItem()).add(OWBlocks.TEMPLE_BRICK_SLAB.get().asItem()).add(OWBlocks.MOSSY_TEMPLE_BRICK_SLAB.get().asItem());
        tag(ItemTags.WALLS).add(OWBlocks.TEMPLE_BRICK_WALL.get().asItem()).add(OWBlocks.MOSSY_TEMPLE_BRICK_WALL.get().asItem());
        tag(ItemTags.STONE_BRICKS).add(OWBlocks.TEMPLE_BRICKS.get().asItem()).add(OWBlocks.MOSSY_TEMPLE_BRICKS.get().asItem()).add(OWBlocks.CRACKED_TEMPLE_BRICKS.get().asItem()).add(OWBlocks.CHISELED_TEMPLE_BRICKS.get().asItem());
        tag(ItemTags.WOODEN_STAIRS).add(OWBlocks.REDWOOD_STAIRS.get().asItem());
        tag(ItemTags.WOODEN_SLABS).add(OWBlocks.REDWOOD_SLAB.get().asItem());
        tag(ItemTags.WOODEN_FENCES).add(OWBlocks.REDWOOD_FENCE.get().asItem());
        tag(ItemTags.FENCE_GATES).add(OWBlocks.REDWOOD_FENCE_GATE.get().asItem());
        tag(ItemTags.WOODEN_DOORS).add(OWBlocks.REDWOOD_DOOR.get().asItem());
        tag(ItemTags.WOODEN_TRAPDOORS).add(OWBlocks.REDWOOD_TRAPDOOR.get().asItem());
        tag(ItemTags.WOODEN_BUTTONS).add(OWBlocks.REDWOOD_BUTTON.get().asItem());
        tag(ItemTags.WOODEN_PRESSURE_PLATES).add(OWBlocks.REDWOOD_PRESSURE_PLATE.get().asItem());
        tag(ItemTags.LEAVES).add(OWBlocks.REDWOOD_LEAVES.get().asItem());
        tag(ItemTags.SAPLINGS).add(OWBlocks.REDWOOD_SAPLING.get().asItem());
        tag(ItemTags.SIGNS).add(OWItems.REDWOOD_SIGN.get());
        tag(ItemTags.HANGING_SIGNS).add(OWItems.REDWOOD_HANGING_SIGN.get());
        tag(ItemTags.BOATS).add(OWItems.REDWOOD_BOAT.get());
        tag(ItemTags.CHEST_BOATS).add(OWItems.REDWOOD_CHEST_BOAT.get());



        copy(OWTags.Blocks.EBONY_LOGS, OWTags.Items.EBONY_LOGS);
        tag(ItemTags.LOGS_THAT_BURN).addTag(OWTags.Items.EBONY_LOGS);
        tag(ItemTags.PLANKS).add(OWBlocks.EBONY_PLANKS.get().asItem());
        tag(ItemTags.WOODEN_STAIRS).add(OWBlocks.EBONY_STAIRS.get().asItem());
        tag(ItemTags.WOODEN_SLABS).add(OWBlocks.EBONY_SLAB.get().asItem());
        tag(ItemTags.WOODEN_FENCES).add(OWBlocks.EBONY_FENCE.get().asItem());
        tag(ItemTags.FENCE_GATES).add(OWBlocks.EBONY_FENCE_GATE.get().asItem());
        tag(ItemTags.WOODEN_DOORS).add(OWBlocks.EBONY_DOOR.get().asItem());
        tag(ItemTags.WOODEN_TRAPDOORS).add(OWBlocks.EBONY_TRAPDOOR.get().asItem());
        tag(ItemTags.WOODEN_BUTTONS).add(OWBlocks.EBONY_BUTTON.get().asItem());
        tag(ItemTags.WOODEN_PRESSURE_PLATES).add(OWBlocks.EBONY_PRESSURE_PLATE.get().asItem());
        tag(ItemTags.LEAVES).add(OWBlocks.EBONY_LEAVES.get().asItem());
        tag(ItemTags.SAPLINGS).add(OWBlocks.EBONY_SAPLING.get().asItem());
        tag(ItemTags.SIGNS).add(OWItems.EBONY_SIGN.get());
        tag(ItemTags.HANGING_SIGNS).add(OWItems.EBONY_HANGING_SIGN.get());
        tag(ItemTags.BOATS).add(OWItems.EBONY_BOAT.get());
        tag(ItemTags.CHEST_BOATS).add(OWItems.EBONY_CHEST_BOAT.get());
        copy(OWTags.Blocks.CYPRESS_LOGS, OWTags.Items.CYPRESS_LOGS);
        tag(ItemTags.LOGS_THAT_BURN).addTag(OWTags.Items.CYPRESS_LOGS);
        tag(ItemTags.PLANKS).add(OWBlocks.CYPRESS_PLANKS.get().asItem());
        tag(ItemTags.WOODEN_STAIRS).add(OWBlocks.CYPRESS_STAIRS.get().asItem());
        tag(ItemTags.WOODEN_SLABS).add(OWBlocks.CYPRESS_SLAB.get().asItem());
        tag(ItemTags.WOODEN_FENCES).add(OWBlocks.CYPRESS_FENCE.get().asItem());
        tag(ItemTags.FENCE_GATES).add(OWBlocks.CYPRESS_FENCE_GATE.get().asItem());
        tag(ItemTags.WOODEN_DOORS).add(OWBlocks.CYPRESS_DOOR.get().asItem());
        tag(ItemTags.WOODEN_TRAPDOORS).add(OWBlocks.CYPRESS_TRAPDOOR.get().asItem());
        tag(ItemTags.WOODEN_BUTTONS).add(OWBlocks.CYPRESS_BUTTON.get().asItem());
        tag(ItemTags.WOODEN_PRESSURE_PLATES).add(OWBlocks.CYPRESS_PRESSURE_PLATE.get().asItem());
        tag(ItemTags.LEAVES).add(OWBlocks.CYPRESS_LEAVES.get().asItem());
        tag(ItemTags.SAPLINGS).add(OWBlocks.CYPRESS_SAPLING.get().asItem());
        tag(ItemTags.SIGNS).add(OWItems.CYPRESS_SIGN.get());
        tag(ItemTags.HANGING_SIGNS).add(OWItems.CYPRESS_HANGING_SIGN.get());
        tag(ItemTags.BOATS).add(OWItems.CYPRESS_BOAT.get());
        tag(ItemTags.CHEST_BOATS).add(OWItems.CYPRESS_CHEST_BOAT.get());
        copy(OWTags.Blocks.BAOBAB_LOGS, OWTags.Items.BAOBAB_LOGS);
        tag(ItemTags.LOGS_THAT_BURN).addTag(OWTags.Items.BAOBAB_LOGS);
        tag(ItemTags.PLANKS).add(OWBlocks.BAOBAB_PLANKS.get().asItem());
        tag(ItemTags.WOODEN_STAIRS).add(OWBlocks.BAOBAB_STAIRS.get().asItem());
        tag(ItemTags.WOODEN_SLABS).add(OWBlocks.BAOBAB_SLAB.get().asItem());
        tag(ItemTags.WOODEN_FENCES).add(OWBlocks.BAOBAB_FENCE.get().asItem());
        tag(ItemTags.FENCE_GATES).add(OWBlocks.BAOBAB_FENCE_GATE.get().asItem());
        tag(ItemTags.WOODEN_DOORS).add(OWBlocks.BAOBAB_DOOR.get().asItem());
        tag(ItemTags.WOODEN_TRAPDOORS).add(OWBlocks.BAOBAB_TRAPDOOR.get().asItem());
        tag(ItemTags.WOODEN_BUTTONS).add(OWBlocks.BAOBAB_BUTTON.get().asItem());
        tag(ItemTags.WOODEN_PRESSURE_PLATES).add(OWBlocks.BAOBAB_PRESSURE_PLATE.get().asItem());
        tag(ItemTags.LEAVES).add(OWBlocks.BAOBAB_LEAVES.get().asItem());
        tag(ItemTags.SAPLINGS).add(OWBlocks.BAOBAB_SAPLING.get().asItem());
        tag(ItemTags.SIGNS).add(OWItems.BAOBAB_SIGN.get());
        tag(ItemTags.HANGING_SIGNS).add(OWItems.BAOBAB_HANGING_SIGN.get());
        tag(ItemTags.BOATS).add(OWItems.BAOBAB_BOAT.get());
        tag(ItemTags.CHEST_BOATS).add(OWItems.BAOBAB_CHEST_BOAT.get());
        copy(OWTags.Blocks.PINE_LOGS, OWTags.Items.PINE_LOGS);
        tag(ItemTags.LOGS_THAT_BURN).addTag(OWTags.Items.PINE_LOGS);
        tag(ItemTags.PLANKS).add(OWBlocks.PINE_PLANKS.get().asItem());
        tag(ItemTags.WOODEN_STAIRS).add(OWBlocks.PINE_STAIRS.get().asItem());
        tag(ItemTags.WOODEN_SLABS).add(OWBlocks.PINE_SLAB.get().asItem());
        tag(ItemTags.WOODEN_FENCES).add(OWBlocks.PINE_FENCE.get().asItem());
        tag(ItemTags.FENCE_GATES).add(OWBlocks.PINE_FENCE_GATE.get().asItem());
        tag(ItemTags.WOODEN_DOORS).add(OWBlocks.PINE_DOOR.get().asItem());
        tag(ItemTags.WOODEN_TRAPDOORS).add(OWBlocks.PINE_TRAPDOOR.get().asItem());
        tag(ItemTags.WOODEN_BUTTONS).add(OWBlocks.PINE_BUTTON.get().asItem());
        tag(ItemTags.WOODEN_PRESSURE_PLATES).add(OWBlocks.PINE_PRESSURE_PLATE.get().asItem());
        tag(ItemTags.LEAVES).add(OWBlocks.PINE_LEAVES.get().asItem());
        tag(ItemTags.SAPLINGS).add(OWBlocks.PINE_SAPLING.get().asItem());
        tag(ItemTags.SIGNS).add(OWItems.PINE_SIGN.get());
        tag(ItemTags.HANGING_SIGNS).add(OWItems.PINE_HANGING_SIGN.get());
        tag(ItemTags.BOATS).add(OWItems.PINE_BOAT.get());
        tag(ItemTags.CHEST_BOATS).add(OWItems.PINE_CHEST_BOAT.get());
        copy(OWTags.Blocks.LARCH_LOGS, OWTags.Items.LARCH_LOGS);
        tag(ItemTags.LOGS_THAT_BURN).addTag(OWTags.Items.LARCH_LOGS);
        tag(ItemTags.PLANKS).add(OWBlocks.LARCH_PLANKS.get().asItem());
        tag(ItemTags.WOODEN_STAIRS).add(OWBlocks.LARCH_STAIRS.get().asItem());
        tag(ItemTags.WOODEN_SLABS).add(OWBlocks.LARCH_SLAB.get().asItem());
        tag(ItemTags.WOODEN_FENCES).add(OWBlocks.LARCH_FENCE.get().asItem());
        tag(ItemTags.FENCE_GATES).add(OWBlocks.LARCH_FENCE_GATE.get().asItem());
        tag(ItemTags.WOODEN_DOORS).add(OWBlocks.LARCH_DOOR.get().asItem());
        tag(ItemTags.WOODEN_TRAPDOORS).add(OWBlocks.LARCH_TRAPDOOR.get().asItem());
        tag(ItemTags.WOODEN_BUTTONS).add(OWBlocks.LARCH_BUTTON.get().asItem());
        tag(ItemTags.WOODEN_PRESSURE_PLATES).add(OWBlocks.LARCH_PRESSURE_PLATE.get().asItem());
        tag(ItemTags.LEAVES).add(OWBlocks.LARCH_LEAVES.get().asItem());
        tag(ItemTags.SAPLINGS).add(OWBlocks.LARCH_SAPLING.get().asItem());
        tag(ItemTags.SIGNS).add(OWItems.LARCH_SIGN.get());
        tag(ItemTags.HANGING_SIGNS).add(OWItems.LARCH_HANGING_SIGN.get());
        tag(ItemTags.BOATS).add(OWItems.LARCH_BOAT.get());
        tag(ItemTags.CHEST_BOATS).add(OWItems.LARCH_CHEST_BOAT.get());
        copy(OWTags.Blocks.PALM_LOGS, OWTags.Items.PALM_LOGS);
        tag(ItemTags.LOGS_THAT_BURN).addTag(OWTags.Items.PALM_LOGS);
        tag(ItemTags.PLANKS).add(OWBlocks.PALM_PLANKS.get().asItem());
        tag(ItemTags.WOODEN_STAIRS).add(OWBlocks.PALM_STAIRS.get().asItem());
        tag(ItemTags.WOODEN_SLABS).add(OWBlocks.PALM_SLAB.get().asItem());
        tag(ItemTags.WOODEN_FENCES).add(OWBlocks.PALM_FENCE.get().asItem());
        tag(ItemTags.FENCE_GATES).add(OWBlocks.PALM_FENCE_GATE.get().asItem());
        tag(ItemTags.WOODEN_DOORS).add(OWBlocks.PALM_DOOR.get().asItem());
        tag(ItemTags.WOODEN_TRAPDOORS).add(OWBlocks.PALM_TRAPDOOR.get().asItem());
        tag(ItemTags.WOODEN_BUTTONS).add(OWBlocks.PALM_BUTTON.get().asItem());
        tag(ItemTags.WOODEN_PRESSURE_PLATES).add(OWBlocks.PALM_PRESSURE_PLATE.get().asItem());
        tag(ItemTags.LEAVES).add(OWBlocks.PALM_LEAVES.get().asItem());
        tag(ItemTags.SAPLINGS).add(OWBlocks.PALM_SAPLING.get().asItem());
        tag(ItemTags.SIGNS).add(OWItems.PALM_SIGN.get());
        tag(ItemTags.HANGING_SIGNS).add(OWItems.PALM_HANGING_SIGN.get());
        tag(ItemTags.BOATS).add(OWItems.PALM_BOAT.get());
        tag(ItemTags.CHEST_BOATS).add(OWItems.PALM_CHEST_BOAT.get());
        copy(OWTags.Blocks.WILLOW_LOGS, OWTags.Items.WILLOW_LOGS);
        tag(ItemTags.LOGS_THAT_BURN).addTag(OWTags.Items.WILLOW_LOGS);
        tag(ItemTags.PLANKS).add(OWBlocks.WILLOW_PLANKS.get().asItem());
        tag(ItemTags.WOODEN_STAIRS).add(OWBlocks.WILLOW_STAIRS.get().asItem());
        tag(ItemTags.WOODEN_SLABS).add(OWBlocks.WILLOW_SLAB.get().asItem());
        tag(ItemTags.WOODEN_FENCES).add(OWBlocks.WILLOW_FENCE.get().asItem());
        tag(ItemTags.FENCE_GATES).add(OWBlocks.WILLOW_FENCE_GATE.get().asItem());
        tag(ItemTags.WOODEN_DOORS).add(OWBlocks.WILLOW_DOOR.get().asItem());
        tag(ItemTags.WOODEN_TRAPDOORS).add(OWBlocks.WILLOW_TRAPDOOR.get().asItem());
        tag(ItemTags.WOODEN_BUTTONS).add(OWBlocks.WILLOW_BUTTON.get().asItem());
        tag(ItemTags.WOODEN_PRESSURE_PLATES).add(OWBlocks.WILLOW_PRESSURE_PLATE.get().asItem());
        tag(ItemTags.LEAVES).add(OWBlocks.WILLOW_LEAVES.get().asItem());
        tag(ItemTags.SAPLINGS).add(OWBlocks.WILLOW_SAPLING.get().asItem());
        tag(ItemTags.SIGNS).add(OWItems.WILLOW_SIGN.get());
        tag(ItemTags.HANGING_SIGNS).add(OWItems.WILLOW_HANGING_SIGN.get());
        tag(ItemTags.BOATS).add(OWItems.WILLOW_BOAT.get());
        tag(ItemTags.CHEST_BOATS).add(OWItems.WILLOW_CHEST_BOAT.get());



        tag(OWTags.Items.IVORY_BOW_ARROWS)
                .add(OWItems.TRANQUILIZER_ARROW.get())
                .add(OWItems.VENOMOUS_ARROW.get());



        tag(OWTags.Items.SKINNING_YIELDS)
                .addTag(ItemTags.MEAT)
                .add(Items.LEATHER)
                .add(Items.RABBIT_HIDE)
                .add(OWItems.THICK_LEATHER.get())
                .add(OWItems.VERY_THICK_LEATHER.get())
                .add(OWItems.TIGER_FUR.get())
                .add(OWItems.LION_FUR.get())
                .add(OWItems.GIRAFFE_HIDE.get())
                .add(OWItems.SQUIRREL_HIDE.get())
                .add(OWItems.CROCODILE_SCALE.get());
        tag(ItemTags.FOOT_ARMOR_ENCHANTABLE).add(OWItems.SHARK_FLIPPERS.get()).add(OWItems.KANGAROO_BOOTS.get());
        tag(ItemTags.EQUIPPABLE_ENCHANTABLE).add(OWItems.SHARK_FLIPPERS.get()).add(OWItems.KANGAROO_BOOTS.get());
        tag(ItemTags.BOW_ENCHANTABLE).add(OWItems.IVORY_BOW.get());
        tag(Tags.Items.TOOLS_BOW).add(OWItems.IVORY_BOW.get());
        tag(Tags.Items.TOOLS_SHIELD).add(OWItems.REPTILIAN_SHIELD.get());
        tag(ItemTags.SWORDS)
                .add(OWItems.DOUBLE_MANTIS_BLADE.get())
                .add(OWItems.SKINNING_KNIFE.get())
                .add(OWItems.JADE_SWORD.get())
                .add(OWItems.RUBY_SWORD.get())
                .add(OWItems.REPTILIAN_DAGGER.get());
        tag(ItemTags.PICKAXES)
                .add(OWItems.JADE_PICKAXE.get())
                .add(OWItems.RUBY_PICKAXE.get());
        tag(ItemTags.AXES)
                .add(OWItems.JADE_AXE.get())
                .add(OWItems.BEAVER_CHAINSAW.get())
                .add(OWItems.RUBY_AXE.get());
        tag(ItemTags.SHOVELS)
                .add(OWItems.BURROWER_CLAWS.get())
                .add(OWItems.JADE_SHOVEL.get())
                .add(OWItems.RUBY_SHOVEL.get());
        tag(ItemTags.HOES)
                .add(OWItems.PRIMITIVE_SICKLE.get())
                .add(OWItems.MANTIS_SICKLE.get())
                .add(OWItems.JADE_HOE.get())
                .add(OWItems.RUBY_HOE.get());


        tag(ItemTags.HEAD_ARMOR)
                .add(OWItems.CHITIN_HELMET.get())
                .add(OWItems.JADE_HELMET.get())
                .add(OWItems.CAMOUFLAGE_HELMET.get())
                .add(OWItems.PRIMITIVE_DIVING_HELMET.get());
        tag(ItemTags.CHEST_ARMOR)
                .add(OWItems.CHITIN_CHESTPLATE.get())
                .add(OWItems.JADE_CHESTPLATE.get())
                .add(OWItems.CAMOUFLAGE_CHESTPLATE.get())
                .add(OWItems.PRIMITIVE_DIVING_CHESTPLATE.get());
        tag(ItemTags.LEG_ARMOR)
                .add(OWItems.CHITIN_LEGGINGS.get())
                .add(OWItems.JADE_LEGGINGS.get())
                .add(OWItems.CAMOUFLAGE_LEGGINGS.get())
                .add(OWItems.PRIMITIVE_DIVING_LEGGINGS.get());
        tag(ItemTags.FOOT_ARMOR)
                .add(OWItems.CHITIN_BOOTS.get())
                .add(OWItems.JADE_BOOTS.get())
                .add(OWItems.CAMOUFLAGE_BOOTS.get())
                .add(OWItems.PRIMITIVE_DIVING_BOOTS.get());



        tag(ItemTags.DURABILITY_ENCHANTABLE)
                .add(OWItems.CRAB_CLAW_WRENCH.get())
                .add(OWItems.DOUBLE_MANTIS_BLADE.get())
                .add(OWItems.IVORY_BOW.get())
                .add(OWItems.REPTILIAN_SHIELD.get())
                .add(OWItems.CONDOR_GLIDER.get())
                .add(OWItems.SHARK_FLIPPERS.get())
                .add(OWItems.PRIMITIVE_SPEAR.get())
                .add(OWItems.CASSOWARY_SPEAR.get())
                .add(OWItems.PRIMITIVE_LASSO.get())
                .add(OWItems.GRAPPLING_HOOK.get())
                .add(OWItems.TOUCAN_FLUTE.get())
                .add(OWItems.KANGAROO_BOOTS.get())
                .add(OWItems.PRIMITIVE_BOOMERANG.get())
                .add(OWItems.PRIMITIVE_ELECTRIC_MACE.get())
                .add(OWItems.PRIMITIVE_HAMMER.get())
                .add(OWItems.PRIMITIVE_SICKLE.get())
                .add(OWItems.MANTIS_SICKLE.get())
                .add(OWItems.PRIMITIVE_SLINGSHOT.get())
                .add(OWItems.MAYA_BLOWPIPE.get())
                .add(OWItems.REPTILIAN_DAGGER.get());
        tag(ItemTags.WEAPON_ENCHANTABLE)
                .add(OWItems.DOUBLE_MANTIS_BLADE.get())
                .add(OWItems.PRIMITIVE_SPEAR.get())
                .add(OWItems.CASSOWARY_SPEAR.get())
                .add(OWItems.PRIMITIVE_BOOMERANG.get())
                .add(OWItems.PRIMITIVE_ELECTRIC_MACE.get())
                .add(OWItems.PRIMITIVE_HAMMER.get())
                .add(OWItems.PRIMITIVE_SICKLE.get())
                .add(OWItems.MANTIS_SICKLE.get())
                .add(OWItems.PRIMITIVE_SLINGSHOT.get())
                .add(OWItems.MAYA_BLOWPIPE.get())
                .add(OWItems.JADE_SWORD.get())
                .add(OWItems.RUBY_SWORD.get())
                .add(OWItems.REPTILIAN_DAGGER.get())
                .add(OWItems.JADE_AXE.get())
                .add(OWItems.RUBY_AXE.get())
                .add(OWItems.JADE_PICKAXE.get())
                .add(OWItems.RUBY_PICKAXE.get())
                .add(OWItems.JADE_SHOVEL.get())
                .add(OWItems.RUBY_SHOVEL.get())
                .add(OWItems.JADE_HOE.get())
                .add(OWItems.RUBY_HOE.get());
        tag(ItemTags.ARMOR_ENCHANTABLE)
                .add(OWItems.CHITIN_HELMET.get())
                .add(OWItems.CHITIN_CHESTPLATE.get())
                .add(OWItems.CHITIN_LEGGINGS.get())
                .add(OWItems.CHITIN_BOOTS.get())
                .add(OWItems.SHARK_FLIPPERS.get())
                .add(OWItems.KANGAROO_BOOTS.get())
                .add(OWItems.JADE_CHESTPLATE.get())
                .add(OWItems.CAMOUFLAGE_CHESTPLATE.get())
                .add(OWItems.JADE_BOOTS.get())
                .add(OWItems.CAMOUFLAGE_BOOTS.get())
                .add(OWItems.JADE_HELMET.get())
                .add(OWItems.CAMOUFLAGE_HELMET.get())
                .add(OWItems.JADE_LEGGINGS.get())
                .add(OWItems.CAMOUFLAGE_LEGGINGS.get())
                .add(OWItems.PRIMITIVE_DIVING_HELMET.get())
                .add(OWItems.PRIMITIVE_DIVING_CHESTPLATE.get())
                .add(OWItems.PRIMITIVE_DIVING_LEGGINGS.get())
                .add(OWItems.PRIMITIVE_DIVING_BOOTS.get());

        tag(Tags.Items.FOODS)
                .add(OWItems.ALPINE_BERRIES.get())
                .add(OWItems.BAOBAB_FRUIT.get())
                .add(OWItems.DRAGON_FRUIT.get())
                .add(OWItems.OPEN_DRAGON_FRUIT.get())
                .add(OWItems.MANGO.get())
                .add(OWItems.BANANA.get())
                .add(OWItems.WHALE_GREASE.get())
                .add(OWItems.RAW_LION.get())
                .add(OWItems.RAW_GORILLA.get())
                .add(OWItems.RAW_ORANGUTAN.get())
                .add(OWItems.RAW_RED_PANDA.get())
                .add(OWItems.RAW_SLOTH.get())
                .add(OWItems.RAW_MOLE.get())
                .add(OWItems.RAW_FENNEC.get())
                .add(OWItems.RAW_HIPPOPOTAMUS.get())
                .add(OWItems.RAW_CROCODILE.get())
                .add(OWItems.RAW_KOMODO_DRAGON.get())
                .add(OWItems.RAW_CHAMELEON.get())
                .add(OWItems.RAW_PRAYING_MANTIS.get())
                .add(OWItems.RAW_CASSOWARY.get())
                .add(OWItems.RAW_CONDOR.get())
                .add(OWItems.RAW_VULTURE.get())
                .add(OWItems.RAW_TOUCAN.get())
                .add(OWItems.RAW_WALRUS.get())
                .add(OWItems.RAW_ORCA.get())
                .add(OWItems.RAW_WHALE.get())
                .add(OWItems.RAW_COLOSSAL_SQUID.get())
                .add(OWItems.RAW_HAMMERHEAD_SHARK.get())
                .add(OWItems.RAW_MANTA.get())
                .add(OWItems.RAW_OARFISH.get())
                .add(OWItems.COOKED_LION.get())
                .add(OWItems.COOKED_GORILLA.get())
                .add(OWItems.COOKED_ORANGUTAN.get())
                .add(OWItems.COOKED_RED_PANDA.get())
                .add(OWItems.COOKED_SLOTH.get())
                .add(OWItems.COOKED_MOLE.get())
                .add(OWItems.COOKED_FENNEC.get())
                .add(OWItems.COOKED_HIPPOPOTAMUS.get())
                .add(OWItems.COOKED_CROCODILE.get())
                .add(OWItems.COOKED_KOMODO_DRAGON.get())
                .add(OWItems.COOKED_CHAMELEON.get())
                .add(OWItems.COOKED_PRAYING_MANTIS.get())
                .add(OWItems.COOKED_CASSOWARY.get())
                .add(OWItems.COOKED_CONDOR.get())
                .add(OWItems.COOKED_VULTURE.get())
                .add(OWItems.COOKED_TOUCAN.get())
                .add(OWItems.COOKED_WALRUS.get())
                .add(OWItems.COOKED_ORCA.get())
                .add(OWItems.COOKED_WHALE.get())
                .add(OWItems.COOKED_COLOSSAL_SQUID.get())
                .add(OWItems.COOKED_HAMMERHEAD_SHARK.get())
                .add(OWItems.COOKED_MANTA.get())
                .add(OWItems.COOKED_OARFISH.get())
                .add(OWItems.RAW_ELEPHANT.get())
                .add(OWItems.RAW_GIRAFFE.get())
                .add(OWItems.RAW_HYENA.get())
                .add(OWItems.RAW_KANGAROO.get())
                .add(OWItems.RAW_RHINOCEROS.get())
                .add(OWItems.RAW_MOOSE.get())
                .add(OWItems.COOKED_ELEPHANT.get())
                .add(OWItems.COOKED_GIRAFFE.get())
                .add(OWItems.COOKED_HYENA.get())
                .add(OWItems.COOKED_KANGAROO.get())
                .add(OWItems.COOKED_RHINOCEROS.get())
                .add(OWItems.COOKED_MOOSE.get())
                .add(OWItems.RAW_KODIAK.get())
                .add(OWItems.RAW_PEACOCK.get())
                .add(OWItems.RAW_TIGER.get())
                .add(OWItems.RAW_BOA.get())
                .add(OWItems.COOKED_PEACOCK.get())
                .add(OWItems.COOKED_KODIAK.get())
                .add(OWItems.COOKED_TIGER.get())
                .add(OWItems.COOKED_BOA.get())
                .add(OWItems.SAVAGE_BERRIES.get());

        tag(Tags.Items.FOODS_RAW_MEAT)
                .add(OWItems.RAW_LION.get())
                .add(OWItems.RAW_GORILLA.get())
                .add(OWItems.RAW_ORANGUTAN.get())
                .add(OWItems.RAW_RED_PANDA.get())
                .add(OWItems.RAW_SLOTH.get())
                .add(OWItems.RAW_MOLE.get())
                .add(OWItems.RAW_FENNEC.get())
                .add(OWItems.RAW_HIPPOPOTAMUS.get())
                .add(OWItems.RAW_CROCODILE.get())
                .add(OWItems.RAW_KOMODO_DRAGON.get())
                .add(OWItems.RAW_CHAMELEON.get())
                .add(OWItems.RAW_PRAYING_MANTIS.get())
                .add(OWItems.RAW_CASSOWARY.get())
                .add(OWItems.RAW_CONDOR.get())
                .add(OWItems.RAW_VULTURE.get())
                .add(OWItems.RAW_TOUCAN.get())
                .add(OWItems.RAW_WALRUS.get())
                .add(OWItems.RAW_ORCA.get())
                .add(OWItems.RAW_WHALE.get())
                .add(OWItems.RAW_COLOSSAL_SQUID.get())
                .add(OWItems.RAW_ELEPHANT.get())
                .add(OWItems.RAW_GIRAFFE.get())
                .add(OWItems.RAW_HYENA.get())
                .add(OWItems.RAW_KANGAROO.get())
                .add(OWItems.RAW_RHINOCEROS.get())
                .add(OWItems.RAW_MOOSE.get())
                .add(OWItems.RAW_KODIAK.get())
                .add(OWItems.RAW_PEACOCK.get())
                .add(OWItems.RAW_TIGER.get())
                .add(OWItems.RAW_BOA.get());

        tag(Tags.Items.FOODS_COOKED_MEAT)
                .add(OWItems.COOKED_LION.get())
                .add(OWItems.COOKED_GORILLA.get())
                .add(OWItems.COOKED_ORANGUTAN.get())
                .add(OWItems.COOKED_RED_PANDA.get())
                .add(OWItems.COOKED_SLOTH.get())
                .add(OWItems.COOKED_MOLE.get())
                .add(OWItems.COOKED_FENNEC.get())
                .add(OWItems.COOKED_HIPPOPOTAMUS.get())
                .add(OWItems.COOKED_CROCODILE.get())
                .add(OWItems.COOKED_KOMODO_DRAGON.get())
                .add(OWItems.COOKED_CHAMELEON.get())
                .add(OWItems.COOKED_PRAYING_MANTIS.get())
                .add(OWItems.COOKED_CASSOWARY.get())
                .add(OWItems.COOKED_CONDOR.get())
                .add(OWItems.COOKED_VULTURE.get())
                .add(OWItems.COOKED_TOUCAN.get())
                .add(OWItems.COOKED_WALRUS.get())
                .add(OWItems.COOKED_ORCA.get())
                .add(OWItems.COOKED_WHALE.get())
                .add(OWItems.COOKED_COLOSSAL_SQUID.get())
                .add(OWItems.COOKED_ELEPHANT.get())
                .add(OWItems.COOKED_GIRAFFE.get())
                .add(OWItems.COOKED_HYENA.get())
                .add(OWItems.COOKED_KANGAROO.get())
                .add(OWItems.COOKED_RHINOCEROS.get())
                .add(OWItems.COOKED_MOOSE.get())
                .add(OWItems.COOKED_PEACOCK.get())
                .add(OWItems.COOKED_KODIAK.get())
                .add(OWItems.COOKED_TIGER.get())
                .add(OWItems.COOKED_BOA.get());

        tag(ItemTags.MEAT)
                .add(OWItems.RAW_LION.get())
                .add(OWItems.RAW_GORILLA.get())
                .add(OWItems.RAW_ORANGUTAN.get())
                .add(OWItems.RAW_RED_PANDA.get())
                .add(OWItems.RAW_SLOTH.get())
                .add(OWItems.RAW_MOLE.get())
                .add(OWItems.RAW_FENNEC.get())
                .add(OWItems.RAW_HIPPOPOTAMUS.get())
                .add(OWItems.RAW_CROCODILE.get())
                .add(OWItems.RAW_KOMODO_DRAGON.get())
                .add(OWItems.RAW_CHAMELEON.get())
                .add(OWItems.RAW_PRAYING_MANTIS.get())
                .add(OWItems.RAW_CASSOWARY.get())
                .add(OWItems.RAW_CONDOR.get())
                .add(OWItems.RAW_VULTURE.get())
                .add(OWItems.RAW_TOUCAN.get())
                .add(OWItems.RAW_WALRUS.get())
                .add(OWItems.RAW_ORCA.get())
                .add(OWItems.RAW_WHALE.get())
                .add(OWItems.RAW_COLOSSAL_SQUID.get())
                .add(OWItems.COOKED_LION.get())
                .add(OWItems.COOKED_GORILLA.get())
                .add(OWItems.COOKED_ORANGUTAN.get())
                .add(OWItems.COOKED_RED_PANDA.get())
                .add(OWItems.COOKED_SLOTH.get())
                .add(OWItems.COOKED_MOLE.get())
                .add(OWItems.COOKED_FENNEC.get())
                .add(OWItems.COOKED_HIPPOPOTAMUS.get())
                .add(OWItems.COOKED_CROCODILE.get())
                .add(OWItems.COOKED_KOMODO_DRAGON.get())
                .add(OWItems.COOKED_CHAMELEON.get())
                .add(OWItems.COOKED_PRAYING_MANTIS.get())
                .add(OWItems.COOKED_CASSOWARY.get())
                .add(OWItems.COOKED_CONDOR.get())
                .add(OWItems.COOKED_VULTURE.get())
                .add(OWItems.COOKED_TOUCAN.get())
                .add(OWItems.COOKED_WALRUS.get())
                .add(OWItems.COOKED_ORCA.get())
                .add(OWItems.COOKED_WHALE.get())
                .add(OWItems.COOKED_COLOSSAL_SQUID.get())
                .add(OWItems.RAW_ELEPHANT.get())
                .add(OWItems.RAW_GIRAFFE.get())
                .add(OWItems.RAW_HYENA.get())
                .add(OWItems.RAW_KANGAROO.get())
                .add(OWItems.RAW_RHINOCEROS.get())
                .add(OWItems.RAW_MOOSE.get())
                .add(OWItems.COOKED_ELEPHANT.get())
                .add(OWItems.COOKED_GIRAFFE.get())
                .add(OWItems.COOKED_HYENA.get())
                .add(OWItems.COOKED_KANGAROO.get())
                .add(OWItems.COOKED_RHINOCEROS.get())
                .add(OWItems.COOKED_MOOSE.get())
                .add(OWItems.RAW_KODIAK.get())
                .add(OWItems.RAW_PEACOCK.get())
                .add(OWItems.RAW_TIGER.get())
                .add(OWItems.RAW_BOA.get())
                .add(OWItems.COOKED_PEACOCK.get())
                .add(OWItems.COOKED_KODIAK.get())
                .add(OWItems.COOKED_TIGER.get())
                .add(OWItems.COOKED_BOA.get());

        tag(Tags.Items.FOODS_RAW_FISH)
                .add(OWItems.RAW_HAMMERHEAD_SHARK.get())
                .add(OWItems.RAW_MANTA.get())
                .add(OWItems.RAW_OARFISH.get());

        tag(Tags.Items.FOODS_COOKED_FISH)
                .add(OWItems.COOKED_HAMMERHEAD_SHARK.get())
                .add(OWItems.COOKED_MANTA.get())
                .add(OWItems.COOKED_OARFISH.get());

        tag(ItemTags.FISHES)
                .add(OWItems.RAW_HAMMERHEAD_SHARK.get())
                .add(OWItems.COOKED_HAMMERHEAD_SHARK.get())
                .add(OWItems.RAW_MANTA.get())
                .add(OWItems.COOKED_MANTA.get())
                .add(OWItems.RAW_OARFISH.get())
                .add(OWItems.COOKED_OARFISH.get());

        tag(Tags.Items.FOODS_FRUIT)
                .add(OWItems.DATES.get())
                .add(OWItems.BAOBAB_FRUIT.get())
                .add(OWItems.DRAGON_FRUIT.get())
                .add(OWItems.OPEN_DRAGON_FRUIT.get())
                .add(OWItems.MANGO.get())
                .add(OWItems.BANANA.get());

        tag(Tags.Items.FOODS_BERRY)
                .add(OWItems.ALPINE_BERRIES.get());

        tag(Tags.Items.FOODS_VEGETABLE)
                .add(OWItems.SAVAGE_BERRIES.get());





        tag(OWTags.Items.KODIAK_FOOD)
                .add(Items.SALMON);

        tag(OWTags.Items.KODIAK_DANGEROUS_FOOD)
                .add(Items.POISONOUS_POTATO)
                .add(Items.PUFFERFISH);


        tag(OWTags.Items.CROCODILE_FOOD)
                .add(OWItems.RAW_TIGER.get());

        tag(OWTags.Items.TIGER_FOOD)
                .add(OWItems.RAW_KODIAK.get())
                .add(OWItems.RAW_BOA.get())
                .add(OWItems.RAW_PEACOCK.get())
                .add(Items.BEEF);

        tag(OWTags.Items.SOMNOLENCE_FOOD)
                .add(OWItems.BOA_TONG.get());


        tag(OWTags.Items.GORILLA_FOOD)
                .add(Items.BAMBOO)
                .add(Items.SUGAR_CANE)
                .add(Items.APPLE)
                .add(Items.MELON_SLICE)
                .add(Items.SWEET_BERRIES)
                .add(Items.CARROT);

        tag(OWTags.Items.HIPPOPOTAMUS_FOOD)
                .add(Items.SHORT_GRASS)
                .add(Items.TALL_GRASS)
                .add(Items.FERN)
                .add(Items.LARGE_FERN)
                .add(Items.WHEAT)
                .add(Items.HAY_BLOCK)
                .add(Items.SUGAR_CANE)
                .add(Items.LILY_PAD)
                .add(Items.KELP)
                .add(OWBlocks.ABYSSAL_KELP.get().asItem())
                .add(Items.SEAGRASS)
                .add(OWBlocks.ABYSSAL_ALGAE.get().asItem())
                .add(OWBlocks.RED_ALGAE.get().asItem())
                .add(OWBlocks.PURPLE_ALGAE.get().asItem())
                .add(Items.CARROT)
                .add(Items.BEETROOT)
                .add(Items.PUMPKIN)
                .add(Items.MELON);

        tag(OWTags.Items.PEACOCK_FOOD)
                .add(Items.WHEAT_SEEDS)
                .add(Items.PUMPKIN_SEEDS)
                .add(Items.MELON_SEEDS)
                .add(Items.BEETROOT_SEEDS)
                .add(Items.TORCHFLOWER_SEEDS)
                .add(Items.SWEET_BERRIES)
                .add(Items.GLOW_BERRIES)
                .add(OWItems.SAVAGE_BERRIES.get());

        tag(OWTags.Items.LION_FOOD)
                .add(Items.BEEF)
                .add(Items.MUTTON)
                .add(Items.PORKCHOP)
                .add(Items.RABBIT);

        tag(OWTags.Items.GIRAFFE_FOOD)
                .add(Items.ACACIA_LEAVES)
                .add(Items.OAK_LEAVES)
                .add(Items.BIRCH_LEAVES)
                .add(Items.JUNGLE_LEAVES)
                .add(Items.DARK_OAK_LEAVES)
                .add(Items.MANGROVE_LEAVES)
                .add(Items.CHERRY_LEAVES)
                .add(Items.APPLE)
                .add(Items.SWEET_BERRIES)
                .add(Items.GLOW_BERRIES)
                .add(OWItems.SAVAGE_BERRIES.get());

        tag(OWTags.Items.CASSOWARY_FOOD)
                .add(Items.APPLE)
                .add(Items.SWEET_BERRIES)
                .add(Items.GLOW_BERRIES)
                .add(Items.MELON_SLICE)
                .add(Items.CHICKEN)
                .add(Items.RABBIT);

        tag(OWTags.Items.KOMODO_DRAGON_FOOD)
                .add(Items.BEEF)
                .add(Items.MUTTON)
                .add(Items.PORKCHOP)
                .add(Items.CHICKEN)
                .add(Items.RABBIT)
                .add(Items.ROTTEN_FLESH);

        tag(OWTags.Items.WALRUS_FOOD)
                .add(Items.COD)
                .add(Items.SALMON)
                .add(Items.TROPICAL_FISH)
                .add(Items.PUFFERFISH);

        tag(OWTags.Items.MANTA_FOOD)
                .add(Items.COD)
                .add(Items.SALMON)
                .add(Items.TROPICAL_FISH)
                .add(Items.PUFFERFISH);

        tag(OWTags.Items.HAMMERHEAD_SHARK_FOOD)
                .add(Items.COD)
                .add(Items.SALMON)
                .add(Items.TROPICAL_FISH)
                .add(Items.PUFFERFISH);

        tag(OWTags.Items.BUFFALO_FOOD)
                .add(Items.WHEAT)
                .add(Items.SHORT_GRASS)
                .add(Items.TALL_GRASS)
                .add(Items.FERN)
                .add(Items.LARGE_FERN)
                .add(Items.HAY_BLOCK)
                .add(Items.GOLDEN_CARROT);

        tag(OWTags.Items.MOOSE_FOOD)
                .add(Items.SPRUCE_LEAVES)
                .add(Items.BIRCH_LEAVES)
                .add(Items.FERN)
                .add(Items.LARGE_FERN)
                .add(Items.LILY_PAD)
                .add(Items.KELP)
                .add(Items.SEAGRASS)
                .add(Items.APPLE)
                .add(Items.SWEET_BERRIES)
                .add(OWItems.ALPINE_BERRIES.get());

        tag(OWTags.Items.RHINOCEROS_FOOD)
                .add(Items.SHORT_GRASS)
                .add(Items.TALL_GRASS)
                .add(Items.FERN)
                .add(Items.LARGE_FERN)
                .add(Items.WHEAT)
                .add(Items.HAY_BLOCK)
                .add(Items.SUGAR_CANE)
                .add(Items.CARROT)
                .add(Items.GOLDEN_CARROT)
                .add(Items.BEETROOT)
                .add(Items.MELON_SLICE);

        tag(OWTags.Items.VULTURE_FOOD)
                .add(Items.ROTTEN_FLESH)
                .add(Items.BONE)
                .add(Items.BEEF)
                .add(Items.PORKCHOP)
                .add(Items.MUTTON)
                .add(Items.CHICKEN)
                .add(Items.RABBIT);

        tag(OWTags.Items.CONDOR_FOOD)
                .add(Items.BEEF)
                .add(Items.MUTTON)
                .add(Items.PORKCHOP)
                .add(Items.RABBIT)
                .add(Items.CHICKEN)
                .add(Items.COOKED_BEEF)
                .add(Items.COOKED_MUTTON)
                .add(Items.COOKED_PORKCHOP)
                .add(Items.COOKED_RABBIT)
                .add(Items.COOKED_CHICKEN);

        tag(OWTags.Items.COLOSSAL_SQUID_FOOD)
                .add(Items.COD)
                .add(Items.SALMON)
                .add(Items.TROPICAL_FISH);

        tag(OWTags.Items.WHALE_FOOD)
                .add(Items.COD)
                .add(Items.SALMON)
                .add(Items.TROPICAL_FISH);

        tag(OWTags.Items.OARFISH_FOOD)
                .add(Items.COD)
                .add(Items.SALMON)
                .add(Items.TROPICAL_FISH);

        tag(OWTags.Items.GOBLIN_SHARK_FOOD)
                .add(Items.COD)
                .add(Items.SALMON)
                .add(Items.TROPICAL_FISH)
                .add(Items.PUFFERFISH);

        tag(OWTags.Items.ANGLERFISH_FOOD)
                .add(Items.COD)
                .add(Items.SALMON)
                .add(Items.TROPICAL_FISH);

        tag(OWTags.Items.BATHYNOME_FOOD)
                .add(Items.COD)
                .add(Items.SALMON)
                .add(Items.TROPICAL_FISH)
                .add(Items.ROTTEN_FLESH);

        tag(Tags.Items.BUCKETS_ENTITY_WATER)
                .add(OWItems.BATHYNOME_BUCKET.get());

        tag(OWTags.Items.JELLYFISH_FOOD)
                .add(Items.COD)
                .add(Items.SALMON)
                .add(Items.TROPICAL_FISH);

        tag(OWTags.Items.RED_PANDA_FOOD)
                .add(Items.BAMBOO)
                .add(Items.SWEET_BERRIES)
                .add(Items.GLOW_BERRIES)
                .add(Items.APPLE)
                .add(Items.CARROT);

        tag(OWTags.Items.CHAMELEON_FOOD)
                .add(Items.SPIDER_EYE)
                .add(Items.FERMENTED_SPIDER_EYE)
                .add(Items.COD)
                .add(Items.SALMON);

        tag(OWTags.Items.TARANTULA_FOOD)
                .add(Items.SPIDER_EYE)
                .add(Items.FERMENTED_SPIDER_EYE)
                .add(Items.CHICKEN)
                .add(Items.RABBIT);

        tag(OWTags.Items.PRAYING_MANTIS_FOOD)
                .add(Items.SPIDER_EYE)
                .add(Items.FERMENTED_SPIDER_EYE)
                .add(Items.CHICKEN)
                .add(Items.RABBIT);

        tag(OWTags.Items.EMPEROR_SCORPION_FOOD)
                .add(Items.CHICKEN)
                .add(Items.RABBIT)
                .add(Items.SPIDER_EYE)
                .add(Items.FERMENTED_SPIDER_EYE);

        tag(OWTags.Items.OWL_FOOD)
                .add(Items.RABBIT)
                .add(Items.CHICKEN)
                .add(Items.RABBIT_FOOT);

        tag(OWTags.Items.PORCUPINE_FOOD)
                .add(Items.CARROT)
                .add(Items.POTATO)
                .add(Items.BEETROOT)
                .add(Items.PUMPKIN)
                .add(Items.MELON)
                .add(Items.MELON_SLICE);

        tag(OWTags.Items.SPIDER_CRAB_FOOD)
                .add(Items.COD)
                .add(Items.SALMON)
                .add(Items.TROPICAL_FISH)
                .add(OWItems.RAW_HAMMERHEAD_SHARK.get())
                .add(OWItems.RAW_MANTA.get())
                .add(OWItems.RAW_OARFISH.get())
                .add(Items.KELP)
                .add(Items.SEAGRASS)
                .add(Items.SEA_PICKLE);

        tag(OWTags.Items.CENTIPEDE_FOOD)
                .add(Items.SPIDER_EYE)
                .add(Items.ROTTEN_FLESH)
                .add(Items.BEEF)
                .add(Items.PORKCHOP)
                .add(Items.MUTTON)
                .add(Items.CHICKEN)
                .add(Items.RABBIT);

        tag(OWTags.Items.INSECT_BRITTLE)
                .add(Items.IRON_HELMET)
                .add(Items.IRON_CHESTPLATE)
                .add(Items.IRON_LEGGINGS)
                .add(Items.IRON_BOOTS)
                .add(Items.IRON_SWORD)
                .add(Items.IRON_PICKAXE)
                .add(Items.IRON_AXE)
                .add(Items.IRON_SHOVEL)
                .add(Items.IRON_HOE)
                .add(Items.SHEARS)
                .add(Items.CHAINMAIL_HELMET)
                .add(Items.CHAINMAIL_CHESTPLATE)
                .add(Items.CHAINMAIL_LEGGINGS)
                .add(Items.CHAINMAIL_BOOTS)
                .add(OWItems.JADE_HELMET.get())
                .add(OWItems.JADE_CHESTPLATE.get())
                .add(OWItems.JADE_LEGGINGS.get())
                .add(OWItems.JADE_BOOTS.get())
                .add(OWItems.JADE_SWORD.get())
                .add(OWItems.JADE_PICKAXE.get())
                .add(OWItems.JADE_AXE.get())
                .add(OWItems.JADE_SHOVEL.get())
                .add(OWItems.JADE_HOE.get())
                .add(OWItems.BEAVER_CHAINSAW.get());

        tag(OWTags.Items.INSECT_WEAKENED)
                .add(Items.DIAMOND_HELMET)
                .add(Items.DIAMOND_CHESTPLATE)
                .add(Items.DIAMOND_LEGGINGS)
                .add(Items.DIAMOND_BOOTS)
                .add(Items.DIAMOND_SWORD)
                .add(Items.DIAMOND_PICKAXE)
                .add(Items.DIAMOND_AXE)
                .add(Items.DIAMOND_SHOVEL)
                .add(Items.DIAMOND_HOE);

        tag(OWTags.Items.ORANGUTAN_FOOD)
                .add(Items.APPLE)
                .add(Items.SWEET_BERRIES)
                .add(Items.MELON_SLICE)
                .add(Items.GLOW_BERRIES)
                .add(Items.COCOA_BEANS)
                .add(Items.CARROT)
                .add(Items.EGG);

        tag(OWTags.Items.SLOTH_FOOD)
                .addTag(ItemTags.LEAVES)
                .add(Items.MOSS_BLOCK)
                .add(Items.MOSS_CARPET)
                .add(Items.AZALEA)
                .add(Items.FLOWERING_AZALEA)
                .add(Items.VINE)
                .add(Items.GLOW_LICHEN);

        tag(OWTags.Items.TOUCAN_FOOD)
                .add(Items.APPLE)
                .add(Items.SWEET_BERRIES)
                .add(Items.GLOW_BERRIES)
                .add(Items.MELON_SLICE);

        tag(OWTags.Items.FENNEC_FOOD)
                .add(Items.SPIDER_EYE)
                .add(Items.CHICKEN)
                .add(Items.RABBIT)
                .add(Items.SWEET_BERRIES)
                .add(Items.APPLE);

        tag(OWTags.Items.MOLE_FOOD)
                .add(Items.SPIDER_EYE)
                .add(Items.ROTTEN_FLESH)
                .add(Items.CHICKEN);

        tag(OWTags.Items.MOLE_COMMON_FINDS)
                .add(Items.COAL)
                .add(Items.RAW_COPPER)
                .add(Items.RAW_IRON)
                .add(Items.REDSTONE)
                .add(Items.LAPIS_LAZULI)
                .add(Items.FLINT);

        tag(OWTags.Items.MOLE_RARE_FINDS)
                .add(Items.RAW_GOLD)
                .add(Items.AMETHYST_SHARD)
                .add(Items.QUARTZ);

        tag(OWTags.Items.MOLE_PRECIOUS_FINDS)
                .add(Items.DIAMOND)
                .add(Items.EMERALD);

        tag(OWTags.Items.SLOTH_MOSS_AMMO)
                .addTag(ItemTags.LEAVES)
                .add(Items.MOSS_BLOCK)
                .add(Items.MOSS_CARPET)
                .add(Items.AZALEA)
                .add(Items.FLOWERING_AZALEA)
                .add(Items.VINE)
                .add(Items.GLOW_LICHEN)
                .add(Items.HANGING_ROOTS)
                .add(Items.SHORT_GRASS)
                .add(Items.FERN);

        tag(OWTags.Items.ELEPHANT_FOOD)
                .add(Items.APPLE)
                .add(Items.MELON_SLICE)
                .add(Items.SWEET_BERRIES)
                .add(Items.GLOW_BERRIES)
                .add(Items.CHORUS_FRUIT)
                .add(Items.CARROT)
                .add(Items.POTATO)
                .add(Items.BAKED_POTATO)
                .add(Items.BEETROOT)
                .add(Items.PUMPKIN)
                .add(Items.SUGAR_CANE)
                .add(Items.BAMBOO)
                .add(Items.HAY_BLOCK)
                .add(Items.WHEAT)
                .add(Items.KELP)
                .add(OWBlocks.ABYSSAL_KELP.get().asItem())
                .add(Items.DRIED_KELP)
                .add(Items.BROWN_MUSHROOM)
                .add(Items.RED_MUSHROOM);


        tag(OWTags.Items.RED_PANDA_EGGS_COMMON)
                .add(Items.EGG);

        tag(OWTags.Items.RED_PANDA_EGGS_RARE)
                .add(Items.TURTLE_EGG);

        tag(OWTags.Items.RED_PANDA_EGGS_PRIZED)
                .add(Items.SNIFFER_EGG);

        tag(OWTags.Items.RED_PANDA_STEALABLE_EGGS)
                .addTag(OWTags.Items.RED_PANDA_EGGS_COMMON)
                .addTag(OWTags.Items.RED_PANDA_EGGS_RARE)
                .addTag(OWTags.Items.RED_PANDA_EGGS_PRIZED);

        tag(OWTags.Items.OW_EGGS)
                .add(OWBlocks.PEACOCK_EGG.asItem());
    }
}