package net.tiew.operationWild.cinematic;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.UUIDUtil;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.phys.Vec3;

import java.util.Locale;
import java.util.Optional;
import java.util.UUID;

public record OWLookTarget(Kind kind, Vec3 point, Optional<UUID> entity) {

    public enum Kind implements StringRepresentable {
        POINT, ENTITY, VIEWER;

        public static final Codec<Kind> CODEC = StringRepresentable.fromEnum(Kind::values);

        @Override
        public String getSerializedName() {
            return name().toLowerCase(Locale.ROOT);
        }
    }

    public static final Codec<OWLookTarget> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            Kind.CODEC.fieldOf("kind").forGetter(OWLookTarget::kind),
            Vec3.CODEC.optionalFieldOf("point", Vec3.ZERO).forGetter(OWLookTarget::point),
            UUIDUtil.STRING_CODEC.optionalFieldOf("entity").forGetter(OWLookTarget::entity)
    ).apply(instance, OWLookTarget::new));

    public static OWLookTarget point(Vec3 point) {
        return new OWLookTarget(Kind.POINT, point, Optional.empty());
    }

    public static OWLookTarget entity(UUID entity) {
        return new OWLookTarget(Kind.ENTITY, Vec3.ZERO, Optional.of(entity));
    }

    public static OWLookTarget viewer() {
        return new OWLookTarget(Kind.VIEWER, Vec3.ZERO, Optional.empty());
    }

    OWLookTarget transformed(Vec3 origin, float yaw) {
        return kind == Kind.POINT ? point(OWCinematic.toWorld(point, origin, yaw)) : this;
    }
}
