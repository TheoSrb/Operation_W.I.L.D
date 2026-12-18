package net.tiew.operationWild.networking.packets.to_client;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import net.tiew.operationWild.OperationWild;

public record RitualStartResultPacket(boolean success, String denialKey) implements CustomPacketPayload {

    public static final CustomPacketPayload.Type<RitualStartResultPacket> TYPE =
            new CustomPacketPayload.Type<>(ResourceLocation.fromNamespaceAndPath(OperationWild.MOD_ID, "ritual_start_result"));

    public static final StreamCodec<FriendlyByteBuf, RitualStartResultPacket> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.BOOL, RitualStartResultPacket::success,
            ByteBufCodecs.STRING_UTF8, RitualStartResultPacket::denialKey,
            RitualStartResultPacket::new
    );

    @Override
    public CustomPacketPayload.Type<RitualStartResultPacket> type() {
        return TYPE;
    }

    public static void handle(RitualStartResultPacket packet, IPayloadContext context) {
        context.enqueueWork(() -> net.tiew.operationWild.client.OWClientHooks.onRitualStartResult(packet.success(), packet.denialKey()));
    }
}
