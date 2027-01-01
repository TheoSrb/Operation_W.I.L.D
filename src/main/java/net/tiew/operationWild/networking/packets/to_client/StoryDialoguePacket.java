package net.tiew.operationWild.networking.packets.to_client;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.ComponentSerialization;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import net.tiew.operationWild.OperationWild;
import net.tiew.operationWild.client.OWClientStoryQuests;

import java.util.List;

public record StoryDialoguePacket(int speaker, Component name, List<Component> lines) implements CustomPacketPayload {

    public static final Type<StoryDialoguePacket> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath(OperationWild.MOD_ID, "story_dialogue"));

    public static final StreamCodec<RegistryFriendlyByteBuf, StoryDialoguePacket> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.VAR_INT, StoryDialoguePacket::speaker,
            ComponentSerialization.STREAM_CODEC, StoryDialoguePacket::name,
            ComponentSerialization.STREAM_CODEC.apply(ByteBufCodecs.list()), StoryDialoguePacket::lines,
            StoryDialoguePacket::new);

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void handle(StoryDialoguePacket packet, IPayloadContext context) {
        context.enqueueWork(() -> OWClientStoryQuests.openDialogue(packet));
    }
}
