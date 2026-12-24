package net.tiew.operationWild.manuscript;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import io.netty.buffer.ByteBuf;
import net.minecraft.core.BlockPos;
import net.minecraft.core.UUIDUtil;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.ResourceLocation;
import net.tiew.operationWild.entity.OWEntity;

import java.util.UUID;

public record OWManuscriptCompanion(UUID uuid, String species, String name, Looks looks, ResourceLocation dimension, BlockPos pos) {

    private static final int MOVE_THRESHOLD = 8;

    public record Looks(int level, int variant, int skin, boolean male) {
        public static final Codec<Looks> CODEC = RecordCodecBuilder.create(instance -> instance.group(
                Codec.INT.fieldOf("level").forGetter(Looks::level),
                Codec.INT.fieldOf("variant").forGetter(Looks::variant),
                Codec.INT.fieldOf("skin").forGetter(Looks::skin),
                Codec.BOOL.fieldOf("male").forGetter(Looks::male)
        ).apply(instance, Looks::new));

        public static final StreamCodec<ByteBuf, Looks> STREAM_CODEC = StreamCodec.composite(
                ByteBufCodecs.VAR_INT, Looks::level,
                ByteBufCodecs.VAR_INT, Looks::variant,
                ByteBufCodecs.VAR_INT, Looks::skin,
                ByteBufCodecs.BOOL, Looks::male,
                Looks::new);
    }

    public static final Codec<OWManuscriptCompanion> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            UUIDUtil.CODEC.fieldOf("uuid").forGetter(OWManuscriptCompanion::uuid),
            Codec.STRING.fieldOf("species").forGetter(OWManuscriptCompanion::species),
            Codec.STRING.fieldOf("name").forGetter(OWManuscriptCompanion::name),
            Looks.CODEC.fieldOf("looks").forGetter(OWManuscriptCompanion::looks),
            ResourceLocation.CODEC.fieldOf("dimension").forGetter(OWManuscriptCompanion::dimension),
            BlockPos.CODEC.fieldOf("pos").forGetter(OWManuscriptCompanion::pos)
    ).apply(instance, OWManuscriptCompanion::new));

    public static final StreamCodec<ByteBuf, OWManuscriptCompanion> STREAM_CODEC = StreamCodec.composite(
            UUIDUtil.STREAM_CODEC, OWManuscriptCompanion::uuid,
            ByteBufCodecs.STRING_UTF8, OWManuscriptCompanion::species,
            ByteBufCodecs.STRING_UTF8, OWManuscriptCompanion::name,
            Looks.STREAM_CODEC, OWManuscriptCompanion::looks,
            ResourceLocation.STREAM_CODEC, OWManuscriptCompanion::dimension,
            BlockPos.STREAM_CODEC, OWManuscriptCompanion::pos,
            OWManuscriptCompanion::new);

    public static OWManuscriptCompanion of(OWEntity entity, OWManuscriptSpecies species) {
        String name = entity.getNickname();
        return new OWManuscriptCompanion(entity.getUUID(), species.id(), name == null ? "" : name,
                new Looks(entity.getLevel(), entity.getTypeVariant(), entity.getSkinIndex(), entity.isMale()),
                entity.level().dimension().location(), entity.blockPosition());
    }

    public boolean sameAs(OWManuscriptCompanion other) {
        return species.equals(other.species) && name.equals(other.name) && looks.equals(other.looks)
                && dimension.equals(other.dimension) && pos.closerThan(other.pos, MOVE_THRESHOLD);
    }
}
