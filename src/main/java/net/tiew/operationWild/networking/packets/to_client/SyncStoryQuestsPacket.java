package net.tiew.operationWild.networking.packets.to_client;

import net.minecraft.core.BlockPos;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.ComponentSerialization;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.network.codec.NeoForgeStreamCodecs;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import net.tiew.operationWild.OperationWild;
import net.tiew.operationWild.client.OWClientStoryQuests;
import net.tiew.operationWild.quests.story.OWStoryChapter;
import net.tiew.operationWild.quests.story.OWStoryQuest;

import java.util.List;
import java.util.Optional;

public record SyncStoryQuestsPacket(List<OWStoryQuest> completed, List<OWStoryQuest> unlocked,
                                    Optional<Active> active) implements CustomPacketPayload {

    private static final StreamCodec<net.minecraft.network.FriendlyByteBuf, OWStoryQuest> QUEST = NeoForgeStreamCodecs.enumCodec(OWStoryQuest.class);
    private static final StreamCodec<net.minecraft.network.FriendlyByteBuf, OWStoryChapter> CHAPTER = NeoForgeStreamCodecs.enumCodec(OWStoryChapter.class);

    public record Active(OWStoryQuest quest, OWStoryChapter chapter, boolean inside, boolean preparing, Optional<BlockPos> site,
                         Optional<Component> objective, Optional<BlockPos> target) {
        private static final StreamCodec<RegistryFriendlyByteBuf, Goal> GOAL = StreamCodec.composite(
                ByteBufCodecs.optional(BlockPos.STREAM_CODEC), Goal::site,
                ByteBufCodecs.optional(ComponentSerialization.STREAM_CODEC), Goal::objective,
                ByteBufCodecs.optional(BlockPos.STREAM_CODEC), Goal::target,
                Goal::new);

        private static final StreamCodec<RegistryFriendlyByteBuf, Active> STREAM_CODEC = StreamCodec.composite(
                QUEST, Active::quest,
                CHAPTER, Active::chapter,
                ByteBufCodecs.BOOL, Active::inside,
                ByteBufCodecs.BOOL, Active::preparing,
                GOAL, active -> new Goal(active.site(), active.objective(), active.target()),
                (quest, chapter, inside, preparing, goal) -> new Active(quest, chapter, inside, preparing, goal.site(), goal.objective(), goal.target()));

        private record Goal(Optional<BlockPos> site, Optional<Component> objective, Optional<BlockPos> target) {
        }
    }

    public static final Type<SyncStoryQuestsPacket> TYPE = new Type<>(
            ResourceLocation.fromNamespaceAndPath(OperationWild.MOD_ID, "sync_story_quests"));

    public static final StreamCodec<RegistryFriendlyByteBuf, SyncStoryQuestsPacket> STREAM_CODEC = StreamCodec.composite(
            QUEST.apply(ByteBufCodecs.list()), SyncStoryQuestsPacket::completed,
            QUEST.apply(ByteBufCodecs.list()), SyncStoryQuestsPacket::unlocked,
            ByteBufCodecs.optional(Active.STREAM_CODEC), SyncStoryQuestsPacket::active,
            SyncStoryQuestsPacket::new);

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void handle(SyncStoryQuestsPacket packet, IPayloadContext context) {
        context.enqueueWork(() -> OWClientStoryQuests.receive(packet));
    }
}
