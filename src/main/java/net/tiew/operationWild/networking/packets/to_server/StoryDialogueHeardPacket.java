package net.tiew.operationWild.networking.packets.to_server;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import net.tiew.operationWild.OperationWild;
import net.tiew.operationWild.quests.story.temple.OWTempleRun;
import net.tiew.operationWild.quests.story.temple.OWTempleRuns;

public record StoryDialogueHeardPacket(int speaker) implements CustomPacketPayload {

    public static final Type<StoryDialogueHeardPacket> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath(OperationWild.MOD_ID, "story_dialogue_heard"));

    public static final StreamCodec<RegistryFriendlyByteBuf, StoryDialogueHeardPacket> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.VAR_INT, StoryDialogueHeardPacket::speaker,
            StoryDialogueHeardPacket::new);

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void handle(StoryDialogueHeardPacket packet, IPayloadContext context) {
        context.enqueueWork(() -> {
            if (!(context.player() instanceof ServerPlayer player)) return;
            OWTempleRun run = OWTempleRuns.of(player);
            if (run != null) run.outdoors().heard(player, packet.speaker());
        });
    }
}
