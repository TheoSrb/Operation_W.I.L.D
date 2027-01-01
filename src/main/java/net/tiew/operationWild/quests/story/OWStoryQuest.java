package net.tiew.operationWild.quests.story;

import com.mojang.serialization.Codec;
import net.minecraft.core.Holder;
import net.minecraft.network.chat.Component;
import net.minecraft.tags.BiomeTags;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.Biomes;
import net.tiew.operationWild.worldgen.biome.OWBiomes;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.function.Predicate;

public enum OWStoryQuest implements StringRepresentable {
    BURIED_TEMPLE("buried_temple", 10, 15, 40, 80, false,
            biome -> biome.is(BiomeTags.IS_JUNGLE) || biome.is(OWBiomes.CANOPY_RAINFOREST_BIOME)),
    WEAVER_NEST("weaver_nest", 25, 25, 80, 80, false,
            biome -> biome.is(Biomes.DARK_FOREST)),
    SUNKEN_SANDS("sunken_sands", 50, 40, 140, 80, false,
            biome -> biome.is(Biomes.DESERT)),
    LAST_ERROR("last_error", 100, 100, 300, -80, true,
            biome -> biome.is(OWBiomes.BIOLOGICAL_ABYSS_BIOME));

    public static final Codec<OWStoryQuest> CODEC = StringRepresentable.fromEnum(OWStoryQuest::values);
    private static final List<OWStoryQuest> OFFERED = List.of(BURIED_TEMPLE);
    public static final int COUNT = OFFERED.size();

    private final String id;
    private final int tamingXpCost;
    private final int coinReward;
    private final int tamingXpReward;
    private final int biomeY;
    private final boolean submerged;
    private final Predicate<Holder<Biome>> biome;

    OWStoryQuest(String id, int tamingXpCost, int coinReward, int tamingXpReward, int biomeY,
                 boolean submerged, Predicate<Holder<Biome>> biome) {
        this.id = id;
        this.tamingXpCost = tamingXpCost;
        this.coinReward = coinReward;
        this.tamingXpReward = tamingXpReward;
        this.biomeY = biomeY;
        this.submerged = submerged;
        this.biome = biome;
    }

    public static @Nullable OWStoryQuest byIndex(int index) {
        return index >= 0 && index < COUNT ? OFFERED.get(index) : null;
    }

    public static List<OWStoryQuest> offered() {
        return OFFERED;
    }

    public int index() {
        return OFFERED.indexOf(this);
    }

    public boolean isOffered() {
        return OFFERED.contains(this);
    }

    public @Nullable OWStoryQuest next() {
        return isOffered() ? byIndex(index() + 1) : null;
    }

    public @Nullable OWStoryQuest previous() {
        return byIndex(index() - 1);
    }

    @Override
    public String getSerializedName() {
        return id;
    }

    public Component title() {
        return Component.translatable("owquests.quest." + id + ".title");
    }

    public Component description() {
        return Component.translatable("owquests.quest." + id + ".description");
    }

    public int tamingXpCost() {
        return tamingXpCost;
    }

    public int coinReward() {
        return coinReward;
    }

    public int tamingXpReward() {
        return tamingXpReward;
    }

    public int biomeY() {
        return biomeY;
    }

    public boolean submerged() {
        return submerged;
    }

    public boolean matches(Holder<Biome> holder) {
        return biome.test(holder);
    }
}
