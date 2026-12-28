package net.tiew.operationWild.manuscript;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;

public record OWManuscriptPage(int variants, long skins, int level, int tamed) {

    private static final int CATALOGUE_START = 100;
    private static final int CATALOGUE_SLOT = 32;

    public static final long ALL_SKINS = Long.MAX_VALUE - 1;
    public static final OWManuscriptPage EMPTY = new OWManuscriptPage(0, 0, 0, 0);

    public static final Codec<OWManuscriptPage> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            Codec.INT.fieldOf("variants").forGetter(OWManuscriptPage::variants),
            Codec.LONG.fieldOf("skins").forGetter(OWManuscriptPage::skins),
            Codec.INT.fieldOf("level").forGetter(OWManuscriptPage::level),
            Codec.INT.fieldOf("tamed").forGetter(OWManuscriptPage::tamed)
    ).apply(instance, OWManuscriptPage::new));

    public static final StreamCodec<ByteBuf, OWManuscriptPage> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.VAR_INT, OWManuscriptPage::variants,
            ByteBufCodecs.VAR_LONG, OWManuscriptPage::skins,
            ByteBufCodecs.VAR_INT, OWManuscriptPage::level,
            ByteBufCodecs.VAR_INT, OWManuscriptPage::tamed,
            OWManuscriptPage::new);

    public boolean knowsVariant(int variant) {
        return (variants & 1 << variant) != 0;
    }

    public boolean knowsSkin(int skin) {
        return (skins & skinBit(skin)) != 0;
    }

    public static long skinBit(int skin) {
        int slot = skin >= CATALOGUE_START ? skin - CATALOGUE_START + CATALOGUE_SLOT : skin;
        boolean fits = skin > 0 && slot < Long.SIZE - 1 && (skin >= CATALOGUE_START || skin < CATALOGUE_SLOT);
        return fits ? 1L << slot : 0L;
    }

    public int variantCount() {
        return Integer.bitCount(variants);
    }
}
