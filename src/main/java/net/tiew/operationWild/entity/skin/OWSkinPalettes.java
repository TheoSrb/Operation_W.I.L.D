package net.tiew.operationWild.entity.skin;

import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import org.jetbrains.annotations.Nullable;

import java.util.HashMap;
import java.util.Map;

public final class OWSkinPalettes {

    public record Palette(int main, int light, Block block) {
    }

    private static final Palette GOLD = new Palette(0xF0B83A, 0xFFF0A8, Blocks.GOLD_BLOCK);
    private static final Map<String, Palette> PALETTES = new HashMap<>();

    static {
        put("boa_rainbow", 0xE0567A, 0xF2D25A, Blocks.PINK_WOOL);
        put("boa_viking", 0x8C6A46, 0xC9CDD2, Blocks.IRON_BLOCK);
        put("boa_cyborg", 0x3FB6D8, 0xC7E6EE, Blocks.IRON_BLOCK);
        put("boa_express", 0xB5402F, 0xD9D3C6, Blocks.COAL_BLOCK);
        put("boa_basilisk", 0x6FAF3A, 0xD9E86A, Blocks.SLIME_BLOCK);
        put("cassowary_punk", 0xD8408E, 0x7CE05A, Blocks.PINK_CONCRETE);
        put("cassowary_flamingo", 0xEE8FA8, 0xFBD3DA, Blocks.PINK_WOOL);
        put("cassowary_raptor", 0x7A8F4A, 0xD9B26A, Blocks.MOSSY_COBBLESTONE);
        put("cassowary_cowboy", 0xB58A54, 0xE8D2A0, Blocks.RED_SAND);
        put("cassowary_phoenix", 0xF07A24, 0xFFD75A, Blocks.MAGMA_BLOCK);
        put("chameleon_candy", 0xF07FB0, 0x8FE0E8, Blocks.PINK_CONCRETE);
        put("chameleon_autumn", 0xD0762E, 0xF0C050, Blocks.ACACIA_LEAVES);
        put("chameleon_glitch", 0x38D0C8, 0xF050C0, Blocks.CYAN_CONCRETE);
        put("chameleon_painter", 0xD9534F, 0x4F9FE0, Blocks.WHITE_CONCRETE);
        put("chameleon_tiki_god", 0xC8702E, 0xF6C84A, Blocks.JUNGLE_LOG);
        put("colossal_squid_ink_painting", 0x2A2A32, 0x8E8E98, Blocks.WHITE_WOOL);
        put("colossal_squid_nautilus", 0xB9853C, 0xE8D9A8, Blocks.COPPER_BLOCK);
        put("colossal_squid_shuttle", 0xD8DCE4, 0xF0873C, Blocks.WHITE_CONCRETE);
        put("colossal_squid_kraken", 0x6B3FA0, 0xB48AE0, Blocks.AMETHYST_BLOCK);
        put("condor_mountaineer", 0xC2503A, 0xF0F2F6, Blocks.SNOW_BLOCK);
        put("condor_valkyrie", 0xD9C27A, 0xF4F2EA, Blocks.GOLD_BLOCK);
        put("condor_thunderbird", 0x3F8FE0, 0xF4E46A, Blocks.YELLOW_STAINED_GLASS);
        put("condor_seraph", 0xF2DC94, 0xFFFFFF, Blocks.QUARTZ_BLOCK);
        put("crocodile_toy", 0x57B947, 0xF2D24A, Blocks.LIME_CONCRETE);
        put("crocodile_vermilion_guardian", 0xC8402E, 0xE8B84A, Blocks.RED_NETHER_BRICKS);
        put("crocodile_holiday", 0x38A4B8, 0xF08C80, Blocks.LIGHT_BLUE_WOOL);
        put("crocodile_knight", 0x98A4AC, 0xF0CC70, Blocks.IRON_BLOCK);
        put("crocodile_dragon", 0x30804C, 0xF0CC70, Blocks.GREEN_TERRACOTTA);
        put("elephant_zombie", 0x6A8F4A, 0xB0C27A, Blocks.SLIME_BLOCK);
        put("elephant_demon", 0xE0482A, 0xFFB03A, Blocks.MAGMA_BLOCK);
        put("elephant_porcelain", 0x3F6FC0, 0xF2F5FA, Blocks.WHITE_GLAZED_TERRACOTTA);
        put("elephant_firefighter", 0x5FB8EC, 0xE6F6FF, Blocks.WHITE_CONCRETE);
        put("elephant_maharaja", 0xC8364A, 0xF2C14E, Blocks.GOLD_BLOCK);
        put("elephant_boreal_mammoth", 0x8FD0F0, 0xF2FAFF, Blocks.PACKED_ICE);
        put("fennec_marshmallow", 0xF2C8D6, 0xFFF4F2, Blocks.WHITE_WOOL);
        put("fennec_ice_cream", 0xF09AB4, 0xFBE6C2, Blocks.PINK_WOOL);
        put("fennec_aviator", 0x9A6A3C, 0xE8D2A0, Blocks.BROWN_WOOL);
        put("fennec_anubis", 0x2F5FB0, 0xF0C850, Blocks.LAPIS_BLOCK);
        put("giraffe_candy_cane", 0xD8404A, 0xFBF4F2, Blocks.SNOW_BLOCK);
        put("giraffe_lighthouse", 0xD84A3E, 0xFFF0B0, Blocks.WHITE_CONCRETE);
        put("giraffe_crane", 0xF0B428, 0x4A4A50, Blocks.YELLOW_CONCRETE);
        put("giraffe_constellation", 0x5A6FE0, 0xDDE6FF, Blocks.AMETHYST_BLOCK);
        put("giraffe_sacred_sakura", 0xF09AC0, 0xFDE0EC, Blocks.CHERRY_LEAVES);
        put("gorilla_chocolate", 0x6A3E24, 0xC08A5A, Blocks.BROWN_CONCRETE);
        put("gorilla_gladiator", 0xB8863C, 0xE8D8A8, Blocks.IRON_BLOCK);
        put("gorilla_dj", 0xA050F0, 0x40E0D8, Blocks.NOTE_BLOCK);
        put("gorilla_magma_king", 0xF0602A, 0xFFC24A, Blocks.MAGMA_BLOCK);
        put("gorilla_deep_captain", 0x3FA8A0, 0xB8E6D0, Blocks.PRISMARINE);
        put("hammerhead_shark_sushi", 0xF0866A, 0xFDF6EA, Blocks.WHITE_WOOL);
        put("hammerhead_shark_skateboard", 0xF0A030, 0x50C0D8, Blocks.OAK_PLANKS);
        put("hammerhead_shark_blacksmith", 0xF07A2A, 0xD0D4DA, Blocks.ANVIL);
        put("hammerhead_shark_police", 0x3B6FE0, 0xD9434E, Blocks.BLUE_CONCRETE);
        put("hammerhead_shark_nether_devourer", 0x9A2A3A, 0xF0803A, Blocks.NETHERRACK);
        put("hippopotamus_watermelon", 0xE0505A, 0x7CC05A, Blocks.MELON);
        put("hippopotamus_piggy_bank", 0xF09AB0, 0xF2C84A, Blocks.GOLD_BLOCK);
        put("hippopotamus_bulldozer", 0xF0B428, 0x8A6A44, Blocks.YELLOW_CONCRETE);
        put("hippopotamus_ballerina", 0xF0A8C8, 0xFDE8F2, Blocks.PINK_WOOL);
        put("hippopotamus_treasure_mimic", 0xB8783A, 0xF7D35C, Blocks.OAK_PLANKS);
        put("hippopotamus_swamp_behemoth", 0x4C6A48, 0xB0B87C, Blocks.MUD);
        put("jellyfish_strawberry", 0xE8485A, 0xFFD0C8, Blocks.PINK_CONCRETE);
        put("jellyfish_toadstool", 0xD8453A, 0xFBEFE2, Blocks.RED_MUSHROOM_BLOCK);
        put("jellyfish_chandelier", 0xF2B04A, 0xFFF0C0, Blocks.GOLD_BLOCK);
        put("jellyfish_balloon", 0xE8628F, 0x4FB3E8, Blocks.PINK_WOOL);
        put("jellyfish_solar_crown", 0xFFB03A, 0xFFF0A8, Blocks.GLOWSTONE);
        put("kangaroo_bunny", 0xF2B8C8, 0xFFFFFF, Blocks.WHITE_WOOL);
        put("kangaroo_denim", 0x3F66A8, 0xE0B878, Blocks.BLUE_WOOL);
        put("kangaroo_boxer", 0xD83A3A, 0xF4F0EA, Blocks.RED_WOOL);
        put("kangaroo_postman", 0x3F6FC0, 0xF6EBD0, Blocks.WHITE_WOOL);
        put("kangaroo_devils_advocate", 0xC82A34, 0xFFA040, Blocks.NETHERRACK);
        put("kangaroo_joker", 0x7C3FB0, 0x6AD04A, Blocks.PURPLE_WOOL);
        put("kangaroo_dark_lord", 0x3A3A44, 0xF07A2A, Blocks.OBSIDIAN);
        put("kodiak_skeleton", 0xD8D4C0, 0x6FD8E0, Blocks.BONE_BLOCK);
        put("kodiak_shade", 0x5FD8D8, 0xD0FFFA, Blocks.SOUL_SAND);
        put("kodiak_honey_bear", 0xF4B83C, 0xFCE080, Blocks.HONEYCOMB_BLOCK);
        put("kodiak_forest_ranger", 0x546C48, 0xDCA858, Blocks.STRIPPED_SPRUCE_LOG);
        put("kodiak_spirit_shaman", 0x28A4DC, 0xE4FFF8, Blocks.SOUL_SOIL);
        put("komodo_dragon_jade_dragon", 0x3FAF82, 0xD8F0C8, Blocks.EMERALD_BLOCK);
        put("komodo_dragon_venom_hydra", 0x8A3FC0, 0xB8F04A, Blocks.SLIME_BLOCK);
        put("komodo_dragon_cursed_skeleton", 0x4FD0E0, 0xE8F4F0, Blocks.BONE_BLOCK);
        put("lion_stone_guardian", 0x8A8E92, 0xC8CCCC, Blocks.STONE);
        put("lion_sunflower", 0xF2C030, 0x8A5A2A, Blocks.HAY_BLOCK);
        put("lion_medieval_king", 0xB8303E, 0xF2C14E, Blocks.GOLD_BLOCK);
        put("lion_chimera", 0x5F9A4A, 0xE08A3A, Blocks.MOSSY_COBBLESTONE);
        put("lion_inferno_titan", 0xF0581E, 0xFFC84A, Blocks.MAGMA_BLOCK);
        put("lion_caustic_fang", 0x6FC02E, 0xD8F05A, Blocks.SLIME_BLOCK);
        put("manta_kite", 0xE05048, 0xF4C83C, Blocks.RED_WOOL);
        put("manta_flying_carpet", 0xA8303E, 0xF0C45A, Blocks.RED_WOOL);
        put("manta_biplane", 0xC84A34, 0xF2EEDC, Blocks.WHITE_WOOL);
        put("manta_nebula", 0x8A4FE0, 0xF09AE0, Blocks.AMETHYST_BLOCK);
        put("manta_phantom_ship", 0x5FC8A8, 0xD8FFF0, Blocks.DARK_OAK_PLANKS);
        put("mole_terracotta", 0xC0704A, 0xE8B088, Blocks.TERRACOTTA);
        put("mole_kiwi", 0x7FB03A, 0xE8F0B0, Blocks.LIME_CONCRETE);
        put("mole_miner", 0x8A8E92, 0xF2C84A, Blocks.COAL_BLOCK);
        put("mole_driller", 0xF0A030, 0xB8BEC6, Blocks.IRON_BLOCK);
        put("mole_underground_king", 0xA070E0, 0xE4CCFF, Blocks.AMETHYST_BLOCK);
        put("oarfish_gift_ribbon", 0xD83A4A, 0xF6E0A0, Blocks.RED_WOOL);
        put("oarfish_caterpillar", 0x7FC040, 0xF2D84A, Blocks.OAK_LEAVES);
        put("oarfish_lunar_dragon", 0x8FA0E0, 0xEEF2FF, Blocks.SEA_LANTERN);
        put("oarfish_feathered_serpent", 0x2FA878, 0xF0B83A, Blocks.EMERALD_BLOCK);
        put("oarfish_abyssal_storm", 0x4A6FE8, 0xD8F0FF, Blocks.PRISMARINE);
        put("orangutan_cotton_candy", 0xF29AC4, 0x8FD0F0, Blocks.PINK_WOOL);
        put("orangutan_yeti", 0xB8D8F0, 0xFFFFFF, Blocks.SNOW_BLOCK);
        put("orangutan_monk", 0xE08A2E, 0xF6D890, Blocks.ORANGE_WOOL);
        put("orangutan_lumberjack", 0x8A5A34, 0xD8B078, Blocks.OAK_LOG);
        put("orangutan_blackbeard_captain", 0x4A3A34, 0xE0B04A, Blocks.DARK_OAK_PLANKS);
        put("orangutan_monkey_king", 0xF0A830, 0xFFF0A0, Blocks.GOLD_BLOCK);
        put("orca_cow", 0x3A3430, 0xF6F2EC, Blocks.WHITE_WOOL);
        put("orca_samurai", 0xC0343C, 0xE8E4DC, Blocks.RED_WOOL);
        put("orca_rocker", 0x9A3FD8, 0xF0E04A, Blocks.NOTE_BLOCK);
        put("orca_abyssal", 0x1F8FA8, 0x7FF0E8, Blocks.PRISMARINE);
        put("orca_sculk", 0x0F6F78, 0x3FE0E0, Blocks.SCULK);
        put("peacock_imperial_fan", 0xC8303E, 0xF2C450, Blocks.RED_WOOL);
        put("peacock_mage", 0x5A3FD0, 0x5FE0F0, Blocks.AMETHYST_BLOCK);
        put("red_panda_giant_panda", 0x3A3A40, 0xF6F4EE, Blocks.BAMBOO_BLOCK);
        put("red_panda_raccoon", 0x7A7E88, 0xD8D8DC, Blocks.GRAY_WOOL);
        put("red_panda_shinobi", 0x34384A, 0xC83A44, Blocks.BLACK_WOOL);
        put("red_panda_baker", 0xD8A860, 0xFFF6E4, Blocks.HAY_BLOCK);
        put("red_panda_kitsune", 0xF08A3A, 0x8FB8FF, Blocks.ORANGE_WOOL);
        put("rhinoceros_football", 0xF4F4F4, 0x5FB04A, Blocks.WHITE_WOOL);
        put("rhinoceros_triceratops", 0x8A9A4A, 0xE8D8A8, Blocks.MOSSY_COBBLESTONE);
        put("rhinoceros_pirate_cannoneer", 0x5A4034, 0xF0A040, Blocks.COAL_BLOCK);
        put("rhinoceros_crystal", 0xA06FE8, 0xE8D0FF, Blocks.AMETHYST_BLOCK);
        put("rhinoceros_mech_titan", 0x4FA8E0, 0xF0B040, Blocks.IRON_BLOCK);
        put("sloth_beehive", 0xE8A028, 0xFBE08A, Blocks.HONEYCOMB_BLOCK);
        put("sloth_pajamas", 0x7FA8E0, 0xF6F2FF, Blocks.LIGHT_BLUE_WOOL);
        put("sloth_astronaut", 0x4F7FD8, 0xF4F8FF, Blocks.END_STONE);
        put("sloth_tourist", 0xF07A4A, 0xFFE07A, Blocks.MELON);
        put("sloth_forest_guardian", 0x3FA85A, 0xC8F08A, Blocks.FLOWERING_AZALEA_LEAVES);
        put("tarantula_ladybug", 0xD8382E, 0x2A2428, Blocks.RED_CONCRETE);
        put("tarantula_clockwork", 0xB8803A, 0xF2D890, Blocks.COPPER_BLOCK);
        put("tarantula_spectral_widow", 0x5FD8C8, 0xE0FFF6, Blocks.SOUL_SAND);
        put("toucan_macaw", 0xE04038, 0x3F8FE0, Blocks.RED_WOOL);
        put("toucan_carnival", 0xB04FD0, 0xF2C83A, Blocks.PURPLE_WOOL);
        put("toucan_explorer", 0xA88A54, 0xE8DCB0, Blocks.JUNGLE_LEAVES);
        put("vulture_bleached_bone", 0xD8D0B8, 0xF6F2E4, Blocks.BONE_BLOCK);
        put("vulture_scarecrow", 0xD8B050, 0x9A6A3A, Blocks.HAY_BLOCK);
        put("vulture_undertaker", 0x4A4450, 0xA8A0B0, Blocks.SOUL_SOIL);
        put("vulture_plague_doctor", 0x6F8F3A, 0xB8D07A, Blocks.SLIME_BLOCK);
        put("vulture_reaper", 0x3A3448, 0x6FE0E8, Blocks.SOUL_SAND);
        put("walrus_snowman", 0xE8F2FA, 0xFFFFFF, Blocks.SNOW_BLOCK);
        put("walrus_caramel_flan", 0xC8762E, 0xF6D88A, Blocks.HONEY_BLOCK);
        put("walrus_captain", 0x2F4F8A, 0xE8C860, Blocks.WHITE_WOOL);
        put("walrus_santa", 0xD0383E, 0xF8FAFF, Blocks.SNOW_BLOCK);
        put("walrus_warlord", 0x6FA8D8, 0xE8F6FF, Blocks.BLUE_ICE);
        put("whale_wooden_toy", 0xB8824A, 0xF0D8A8, Blocks.OAK_PLANKS);
        put("whale_koi", 0xF0703A, 0xFFF6F0, Blocks.ORANGE_WOOL);
        put("whale_airship", 0xB08A54, 0xF2E8D0, Blocks.WHITE_WOOL);
        put("whale_sunken_city", 0x3FB0A0, 0xF08A8A, Blocks.BRAIN_CORAL_BLOCK);
    }

    private OWSkinPalettes() {
    }

    private static void put(String skin, int main, int light, Block block) {
        PALETTES.put(skin, new Palette(main, light, block));
    }

    public static @Nullable Palette of(OWCosmeticSkin skin) {
        return skin.gold() ? GOLD : PALETTES.get(skin.species() + "_" + skin.id());
    }
}
