package net.tiew.operationWild.networking.packets.to_client;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import net.tiew.operationWild.OperationWild;
import net.tiew.operationWild.client.OWStoryShake;

public record StoryShakePacket(float strength, int ticks) implements CustomPacketPayload {

    public static final Type<StoryShakePacket> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath(OperationWild.MOD_ID, "story_shake"));

    public static final StreamCodec<RegistryFriendlyByteBuf, StoryShakePacket> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.FLOAT, StoryShakePacket::strength,
            ByteBufCodecs.VAR_INT, StoryShakePacket::ticks,
            StoryShakePacket::new);

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void handle(StoryShakePacket packet, IPayloadContext context) {
        context.enqueueWork(() -> OWStoryShake.start(packet.strength(), packet.ticks()));
    }
}
