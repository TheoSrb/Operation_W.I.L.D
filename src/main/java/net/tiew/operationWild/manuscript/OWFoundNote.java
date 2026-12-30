package net.tiew.operationWild.manuscript;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;

public record OWFoundNote(String id, long foundAt, int day) {

    static final Codec<OWFoundNote> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            Codec.STRING.fieldOf("id").forGetter(OWFoundNote::id),
            Codec.LONG.fieldOf("found_at").forGetter(OWFoundNote::foundAt),
            Codec.INT.fieldOf("day").forGetter(OWFoundNote::day)
    ).apply(instance, OWFoundNote::new));

    public static final StreamCodec<ByteBuf, OWFoundNote> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.STRING_UTF8, OWFoundNote::id,
            ByteBufCodecs.VAR_LONG, OWFoundNote::foundAt,
            ByteBufCodecs.VAR_INT, OWFoundNote::day,
            OWFoundNote::new);
}
