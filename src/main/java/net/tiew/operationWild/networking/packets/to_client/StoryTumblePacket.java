package net.tiew.operationWild.networking.packets.to_client;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import net.tiew.operationWild.OperationWild;
import net.tiew.operationWild.client.pose.OWTumblePose;

public record StoryTumblePacket(int player, float run, float yaw) implements CustomPacketPayload {

    public static final Type<StoryTumblePacket> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath(OperationWild.MOD_ID, "story_tumble"));

    public static final StreamCodec<RegistryFriendlyByteBuf, StoryTumblePacket> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.VAR_INT, StoryTumblePacket::player,
            ByteBufCodecs.FLOAT, StoryTumblePacket::run,
            ByteBufCodecs.FLOAT, StoryTumblePacket::yaw,
            StoryTumblePacket::new);

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void handle(StoryTumblePacket packet, IPayloadContext context) {
        context.enqueueWork(() -> OWTumblePose.start(packet.player(), packet.run(), packet.yaw()));
    }
}
