package net.tiew.operationWild.networking.packets.to_server;

import net.minecraft.core.UUIDUtil;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.codec.NeoForgeStreamCodecs;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import net.tiew.operationWild.OperationWild;
import net.tiew.operationWild.quests.story.OWExpeditionCrew;
import net.tiew.operationWild.quests.story.OWExpeditionManager;
import net.tiew.operationWild.quests.story.OWStoryQuest;

import java.util.List;
import java.util.UUID;

public record StoryQuestDepartPacket(OWStoryQuest quest, List<UUID> crew) implements CustomPacketPayload {

    public static final Type<StoryQuestDepartPacket> TYPE = new Type<>(
            ResourceLocation.fromNamespaceAndPath(OperationWild.MOD_ID, "story_quest_depart"));

    public static final StreamCodec<RegistryFriendlyByteBuf, StoryQuestDepartPacket> STREAM_CODEC = StreamCodec.composite(
            NeoForgeStreamCodecs.enumCodec(OWStoryQuest.class), StoryQuestDepartPacket::quest,
            UUIDUtil.STREAM_CODEC.apply(ByteBufCodecs.list(OWExpeditionCrew.MAX)), StoryQuestDepartPacket::crew,
            StoryQuestDepartPacket::new);

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void handle(StoryQuestDepartPacket packet, IPayloadContext context) {
        context.enqueueWork(() -> {
            if (context.player() instanceof ServerPlayer player) OWExpeditionManager.depart(player, packet.quest(), packet.crew());
        });
    }
}
