package net.tiew.operationWild.networking.packets.to_client;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import net.tiew.operationWild.OperationWild;
import net.tiew.operationWild.cinematic.OWCinematic;
import net.tiew.operationWild.client.OWClientHooks;

public record PlayCinematicPacket(int id, OWCinematic cinematic) implements CustomPacketPayload {

    public static final CustomPacketPayload.Type<PlayCinematicPacket> TYPE =
            new CustomPacketPayload.Type<>(ResourceLocation.fromNamespaceAndPath(OperationWild.MOD_ID, "play_cinematic"));

    public static final StreamCodec<RegistryFriendlyByteBuf, PlayCinematicPacket> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.VAR_INT, PlayCinematicPacket::id,
            ByteBufCodecs.fromCodecWithRegistries(OWCinematic.CODEC), PlayCinematicPacket::cinematic,
            PlayCinematicPacket::new
    );

    @Override
    public CustomPacketPayload.Type<PlayCinematicPacket> type() {
        return TYPE;
    }

    public static void handle(PlayCinematicPacket packet, IPayloadContext context) {
        context.enqueueWork(() -> OWClientHooks.playCinematic(packet));
    }
}
