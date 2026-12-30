package net.tiew.operationWild.manuscript;

import io.netty.buffer.ByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.util.ByIdMap;
import org.jetbrains.annotations.Nullable;

import java.util.Locale;
import java.util.function.IntFunction;

public enum OWManuscriptNotice {
    SPECIES(OWManuscriptLedger.NEWS_SPECIES),
    VARIANT(OWManuscriptLedger.NEWS_SPECIES),
    SKIN(OWManuscriptLedger.NEWS_SKINS),
    BOSS(OWManuscriptLedger.NEWS_BOSS),
    BIOME(OWManuscriptLedger.NEWS_BIOME),
    VEHICLE(OWManuscriptLedger.NEWS_VEHICLE),
    UPGRADE(OWManuscriptLedger.NEWS_UPGRADE),
    SADDLE(null),
    NOTE(OWManuscriptLedger.NEWS_NOTE),
    QUEST(OWManuscriptLedger.NEWS_QUEST),
    INVITE(OWManuscriptLedger.NEWS_TRIBE),
    REQUEST(OWManuscriptLedger.NEWS_TRIBE),
    MEMBER(OWManuscriptLedger.NEWS_TRIBE),
    CHALLENGE(OWManuscriptLedger.NEWS_TRIBE),
    MATCH(OWManuscriptLedger.NEWS_TRIBE);

    private static final IntFunction<OWManuscriptNotice> BY_ID = ByIdMap.continuous(Enum::ordinal, values(), ByIdMap.OutOfBoundsStrategy.ZERO);
    public static final StreamCodec<ByteBuf, OWManuscriptNotice> STREAM_CODEC = ByteBufCodecs.idMapper(BY_ID, Enum::ordinal);

    private final @Nullable String news;

    OWManuscriptNotice(@Nullable String news) {
        this.news = news;
    }

    public @Nullable String news() {
        return news;
    }

    public Component title() {
        return Component.translatable("ow.manuscript.notice." + name().toLowerCase(Locale.ROOT));
    }
}
