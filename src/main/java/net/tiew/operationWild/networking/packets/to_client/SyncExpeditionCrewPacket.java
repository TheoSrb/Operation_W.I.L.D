package net.tiew.operationWild.networking.packets.to_client;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.network.codec.NeoForgeStreamCodecs;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import net.tiew.operationWild.OperationWild;
import net.tiew.operationWild.client.OWClientStoryQuests;
import net.tiew.operationWild.quests.story.OWStoryQuest;
import net.tiew.operationWild.team.OWArenaFighter;

import java.util.List;

public record SyncExpeditionCrewPacket(OWStoryQuest quest, List<OWArenaFighter> candidates) implements CustomPacketPayload {

    public static final Type<SyncExpeditionCrewPacket> TYPE = new Type<>(
            ResourceLocation.fromNamespaceAndPath(OperationWild.MOD_ID, "sync_expedition_crew"));

    public static final StreamCodec<RegistryFriendlyByteBuf, SyncExpeditionCrewPacket> STREAM_CODEC = StreamCodec.composite(
            NeoForgeStreamCodecs.enumCodec(OWStoryQuest.class), SyncExpeditionCrewPacket::quest,
            OWArenaFighter.LIST_STREAM_CODEC, SyncExpeditionCrewPacket::candidates,
            SyncExpeditionCrewPacket::new);

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void handle(SyncExpeditionCrewPacket packet, IPayloadContext context) {
        context.enqueueWork(() -> OWClientStoryQuests.receiveCrew(packet));
    }
}
