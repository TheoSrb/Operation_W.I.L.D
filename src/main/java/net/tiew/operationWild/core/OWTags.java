package net.tiew.operationWild.core;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.ItemTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.tiew.operationWild.OperationWild;

public class OWTags {

    public static class Entities {
        public static final TagKey<EntityType<?>> FAWNS = tag("fawns");
        public static final TagKey<EntityType<?>> REPTILES = tag("reptiles");
        public static final TagKey<EntityType<?>> DROP_CARCASS = tag("drop_carcass");

        private static TagKey<EntityType<?>> tag(String name) {
            return TagKey.create(Registries.ENTITY_TYPE, ResourceLocation.fromNamespaceAndPath(OperationWild.MOD_ID, name));
        }
    }

    public static class Blocks {
        public static final TagKey<Block> NEEDS_JADE_TOOL = tag("needs_jade_tool");
        public static final TagKey<Block> INCORRECT_FOR_JADE_TOOL = tag("incorrect_for_jade_tool");

        public static final TagKey<Block> NEEDS_RUBY_TOOL = tag("needs_ruby_tool");
        public static final TagKey<Block> INCORRECT_FOR_RUBY_TOOL = tag("incorrect_for_ruby_tool");

        public static final TagKey<Block> NEEDS_PRIMITIVE_TOOL = tag("needs_primitive_tool");
        public static final TagKey<Block> INCORRECT_FOR_PRIMITIVE_TOOL = tag("incorrect_for_primitive_tool");

        public static final TagKey<Block> RED_PANDA_SWEETS = tag("red_panda_sweets");

        public static final TagKey<Block> MOOSE_MOWABLE = tag("moose_mowable");

        public static final TagKey<Block> MOLE_DIGGABLE = tag("mole_diggable");
        public static final TagKey<Block> BATHYNOME_DIGGABLE = tag("bathynome_diggable");

        public static final TagKey<Block> BEAST_PROOF = tag("beast_proof");
        public static final TagKey<Block> BEAST_TOUGHNESS_SOFT = tag("beast_toughness/soft");
        public static final TagKey<Block> BEAST_TOUGHNESS_WOOD = tag("beast_toughness/wood");
        public static final TagKey<Block> BEAST_TOUGHNESS_STONE = tag("beast_toughness/stone");
        public static final TagKey<Block> BEAST_TOUGHNESS_METAL = tag("beast_toughness/metal");
        public static final TagKey<Block> BEAST_TOUGHNESS_OBSIDIAN = tag("beast_toughness/obsidian");

        public static final TagKey<Block> REDWOOD_LOGS = tag("redwood_logs");
        public static final TagKey<Block> EBONY_LOGS = tag("ebony_logs");
        public static final TagKey<Block> CYPRESS_LOGS = tag("cypress_logs");
        public static final TagKey<Block> BAOBAB_LOGS = tag("baobab_logs");
        public static final TagKey<Block> PINE_LOGS = tag("pine_logs");
        public static final TagKey<Block> LARCH_LOGS = tag("larch_logs");
        public static final TagKey<Block> PALM_LOGS = tag("palm_logs");
        public static final TagKey<Block> WILLOW_LOGS = tag("willow_logs");





        private static TagKey<Block> tag(String name) {
            return BlockTags.create(ResourceLocation.fromNamespaceAndPath(OperationWild.MOD_ID, name));
        }
    }

    public static class Items {

        public static final TagKey<Item> TIGER_TAMING_FOOD = tag("tiger_taming_food");
        public static final TagKey<Item> TIGER_SHARK_TAMING_FOOD = tag("tiger_shark_taming_food");

        public static final TagKey<Item> INSECT_BRITTLE = tag("insect_brittle");
        public static final TagKey<Item> INSECT_WEAKENED = tag("insect_weakened");

        public static final TagKey<Item> ACCEPT_PUTRID = tag("accept_putrid");
        public static final TagKey<Item> ACCEPT_EFFECTIVE_WEEDING = tag("accept_effective_weeding");
        public static final TagKey<Item> SLINGSHOT_PROJECTILES = tag("slingshot_projectiles");
        public static final TagKey<Item> IVORY_BOW_ARROWS = tag("ivory_bow_arrows");
        public static final TagKey<Item> SKINNING_YIELDS = tag("skinning_yields");
        public static final TagKey<Item> BLOWPIPE_PROJECTILES = tag("blowpipe_projectiles");

        public static final TagKey<Item> OW_EGGS = tag("ow_eggs");

        public static final TagKey<Item> REDWOOD_LOGS = tag("redwood_logs");
        public static final TagKey<Item> EBONY_LOGS = tag("ebony_logs");
        public static final TagKey<Item> CYPRESS_LOGS = tag("cypress_logs");
        public static final TagKey<Item> BAOBAB_LOGS = tag("baobab_logs");
        public static final TagKey<Item> PINE_LOGS = tag("pine_logs");
        public static final TagKey<Item> LARCH_LOGS = tag("larch_logs");
        public static final TagKey<Item> PALM_LOGS = tag("palm_logs");
        public static final TagKey<Item> WILLOW_LOGS = tag("willow_logs");


        public static final TagKey<Item> KODIAK_FOOD = tag("kodiak_food");
        public static final TagKey<Item> KODIAK_DANGEROUS_FOOD = tag("kodiak_dangerous_food");

        public static final TagKey<Item> TIGER_FOOD = tag("tiger_food");

        public static final TagKey<Item> CROCODILE_FOOD = tag("crocodile_food");

        public static final TagKey<Item> ELEPHANT_FOOD = tag("elephant_food");

        public static final TagKey<Item> RED_PANDA_FOOD = tag("red_panda_food");
        public static final TagKey<Item> CHAMELEON_FOOD = tag("chameleon_food");
        public static final TagKey<Item> TARANTULA_FOOD = tag("tarantula_food");
        public static final TagKey<Item> SLOTH_FOOD = tag("sloth_food");
        public static final TagKey<Item> SLOTH_MOSS_AMMO = tag("sloth_moss_ammo");
        public static final TagKey<Item> MOLE_FOOD = tag("mole_food");
        public static final TagKey<Item> FENNEC_FOOD = tag("fennec_food");
        public static final TagKey<Item> MOLE_COMMON_FINDS = tag("mole_common_finds");
        public static final TagKey<Item> MOLE_RARE_FINDS = tag("mole_rare_finds");
        public static final TagKey<Item> MOLE_PRECIOUS_FINDS = tag("mole_precious_finds");

        public static final TagKey<Item> GORILLA_FOOD = tag("gorilla_food");

        public static final TagKey<Item> HIPPOPOTAMUS_FOOD = tag("hippopotamus_food");

        public static final TagKey<Item> LION_FOOD = tag("lion_food");

        public static final TagKey<Item> PEACOCK_FOOD = tag("peacock_food");
        public static final TagKey<Item> GIRAFFE_FOOD = tag("giraffe_food");

        public static final TagKey<Item> CONDOR_FOOD = tag("condor_food");

        public static final TagKey<Item> COLOSSAL_SQUID_FOOD = tag("colossal_squid_food");

        public static final TagKey<Item> WHALE_FOOD = tag("whale_food");

        public static final TagKey<Item> KOMODO_DRAGON_FOOD = tag("komodo_dragon_food");
        public static final TagKey<Item> CASSOWARY_FOOD = tag("cassowary_food");
        public static final TagKey<Item> PRAYING_MANTIS_FOOD = tag("praying_mantis_food");
        public static final TagKey<Item> CENTIPEDE_FOOD = tag("centipede_food");
        public static final TagKey<Item> EMPEROR_SCORPION_FOOD = tag("emperor_scorpion_food");
        public static final TagKey<Item> MOOSE_FOOD = tag("moose_food");
        public static final TagKey<Item> BUFFALO_FOOD = tag("buffalo_food");
        public static final TagKey<Item> PORCUPINE_FOOD = tag("porcupine_food");
        public static final TagKey<Item> OWL_FOOD = tag("owl_food");

        public static final TagKey<Item> RHINOCEROS_FOOD = tag("rhinoceros_food");
        public static final TagKey<Item> ORANGUTAN_FOOD = tag("orangutan_food");

        public static final TagKey<Item> WALRUS_FOOD = tag("walrus_food");

        public static final TagKey<Item> MANTA_FOOD = tag("manta_food");
        public static final TagKey<Item> HAMMERHEAD_SHARK_FOOD = tag("hammerhead_shark_food");
        public static final TagKey<Item> OARFISH_FOOD = tag("oarfish_food");
        public static final TagKey<Item> JELLYFISH_FOOD = tag("jellyfish_food");
        public static final TagKey<Item> GOBLIN_SHARK_FOOD = tag("goblin_shark_food");
        public static final TagKey<Item> ANGLERFISH_FOOD = tag("anglerfish_food");
        public static final TagKey<Item> BATHYNOME_FOOD = tag("bathynome_food");
        public static final TagKey<Item> SPIDER_CRAB_FOOD = tag("spider_crab_food");

        public static final TagKey<Item> VULTURE_FOOD = tag("vulture_food");
        public static final TagKey<Item> TOUCAN_FOOD = tag("toucan_food");

        public static final TagKey<Item> SOMNOLENCE_FOOD = tag("somnolence_food");

        public static final TagKey<Item> RED_PANDA_STEALABLE_EGGS = tag("red_panda_stealable_eggs");
        public static final TagKey<Item> RED_PANDA_EGGS_COMMON = tag("red_panda_eggs_common");
        public static final TagKey<Item> RED_PANDA_EGGS_RARE = tag("red_panda_eggs_rare");
        public static final TagKey<Item> RED_PANDA_EGGS_PRIZED = tag("red_panda_eggs_prized");


        private static TagKey<Item> tag(String name) {
            return ItemTags.create(ResourceLocation.fromNamespaceAndPath(OperationWild.MOD_ID, name));
        }
    }
}
