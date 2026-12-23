package net.tiew.operationWild.quests.story;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

import java.util.List;
import java.util.Optional;

public record OWExpedition(OWStoryQuest quest, OWStoryChapter chapter, Optional<BlockPos> site, Optional<BlockPos> checkpoint,
                           boolean built, boolean inside, Optional<ReturnPoint> returnPoint,
                           List<OWExpeditionCrew.Member> crew) {

    public record ReturnPoint(ResourceKey<Level> dimension, Vec3 position, float yRot, float xRot) {
        public static final Codec<ReturnPoint> CODEC = RecordCodecBuilder.create(instance -> instance.group(
                Level.RESOURCE_KEY_CODEC.fieldOf("dimension").forGetter(ReturnPoint::dimension),
                Vec3.CODEC.fieldOf("position").forGetter(ReturnPoint::position),
                Codec.FLOAT.fieldOf("y_rot").forGetter(ReturnPoint::yRot),
                Codec.FLOAT.fieldOf("x_rot").forGetter(ReturnPoint::xRot)
        ).apply(instance, ReturnPoint::new));
    }

    public static final Codec<OWExpedition> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            OWStoryQuest.CODEC.fieldOf("quest").forGetter(OWExpedition::quest),
            Codec.INT.xmap(OWStoryChapter::byIndex, OWStoryChapter::ordinal).fieldOf("chapter").forGetter(OWExpedition::chapter),
            BlockPos.CODEC.optionalFieldOf("site").forGetter(OWExpedition::site),
            BlockPos.CODEC.optionalFieldOf("checkpoint").forGetter(OWExpedition::checkpoint),
            Codec.BOOL.fieldOf("built").forGetter(OWExpedition::built),
            Codec.BOOL.fieldOf("inside").forGetter(OWExpedition::inside),
            ReturnPoint.CODEC.optionalFieldOf("return_point").forGetter(OWExpedition::returnPoint),
            OWExpeditionCrew.Member.CODEC.listOf().optionalFieldOf("crew", List.of()).forGetter(OWExpedition::crew)
    ).apply(instance, OWExpedition::new));

    public static OWExpedition begin(OWStoryQuest quest) {
        return new OWExpedition(quest, OWStoryChapter.TRAIL, Optional.empty(), Optional.empty(), false, false, Optional.empty(), List.of());
    }

    public OWExpedition located(BlockPos newSite, BlockPos arrival) {
        return new OWExpedition(quest, chapter, Optional.of(newSite), Optional.of(arrival), built, inside, returnPoint, crew);
    }

    public OWExpedition withChapter(OWStoryChapter newChapter) {
        return new OWExpedition(quest, newChapter, site, checkpoint, built, inside, returnPoint, crew);
    }

    public OWExpedition withCheckpoint(BlockPos pos) {
        return new OWExpedition(quest, chapter, site, Optional.of(pos), built, inside, returnPoint, crew);
    }

    public OWExpedition builtAt(BlockPos pos) {
        return new OWExpedition(quest, chapter, Optional.of(pos), checkpoint, true, inside, returnPoint, crew);
    }

    public OWExpedition entered(ReturnPoint point) {
        return new OWExpedition(quest, chapter, site, checkpoint, built, true, Optional.of(point), crew);
    }

    public OWExpedition withCrew(List<OWExpeditionCrew.Member> members) {
        return new OWExpedition(quest, chapter, site, checkpoint, built, inside, returnPoint, List.copyOf(members));
    }

    public OWExpedition left() {
        return new OWExpedition(quest, chapter, site, checkpoint, built, false, returnPoint, List.of());
    }
}
