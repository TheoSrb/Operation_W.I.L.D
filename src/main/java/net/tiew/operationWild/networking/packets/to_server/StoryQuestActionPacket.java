package net.tiew.operationWild.networking.packets.to_server;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.codec.NeoForgeStreamCodecs;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import net.tiew.operationWild.OperationWild;
import net.tiew.operationWild.quests.story.OWExpeditionManager;
import net.tiew.operationWild.quests.story.OWStoryQuest;

public record StoryQuestActionPacket(Action action, OWStoryQuest quest) implements CustomPacketPayload {

    public enum Action { OPEN, CREW, CHECKPOINT, LEAVE, ABANDON }

    public static final Type<StoryQuestActionPacket> TYPE = new Type<>(
            ResourceLocation.fromNamespaceAndPath(OperationWild.MOD_ID, "story_quest_action"));

    public static final StreamCodec<RegistryFriendlyByteBuf, StoryQuestActionPacket> STREAM_CODEC = StreamCodec.composite(
            NeoForgeStreamCodecs.enumCodec(Action.class), StoryQuestActionPacket::action,
            NeoForgeStreamCodecs.enumCodec(OWStoryQuest.class), StoryQuestActionPacket::quest,
            StoryQuestActionPacket::new);

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void handle(StoryQuestActionPacket packet, IPayloadContext context) {
        context.enqueueWork(() -> {
            if (!(context.player() instanceof ServerPlayer player)) return;
            switch (packet.action()) {
                case OPEN -> OWExpeditionManager.sync(player);
                case CREW -> OWExpeditionManager.sendCrew(player, packet.quest());
                case CHECKPOINT -> OWExpeditionManager.backToCheckpoint(player);
                case LEAVE -> OWExpeditionManager.leave(player);
                case ABANDON -> OWExpeditionManager.abandon(player);
            }
        });
    }
}
