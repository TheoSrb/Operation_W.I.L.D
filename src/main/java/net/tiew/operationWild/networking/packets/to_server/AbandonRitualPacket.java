package net.tiew.operationWild.networking.packets.to_server;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import net.tiew.operationWild.OperationWild;
import net.tiew.operationWild.entity.resurrection.OWResurrectionManager;

public record AbandonRitualPacket() implements CustomPacketPayload {

    public static final CustomPacketPayload.Type<AbandonRitualPacket> TYPE =
            new CustomPacketPayload.Type<>(ResourceLocation.fromNamespaceAndPath(OperationWild.MOD_ID, "abandon_ritual"));

    public static final StreamCodec<FriendlyByteBuf, AbandonRitualPacket> STREAM_CODEC =
            StreamCodec.unit(new AbandonRitualPacket());

    @Override
    public CustomPacketPayload.Type<AbandonRitualPacket> type() {
        return TYPE;
    }

    public static void handle(AbandonRitualPacket packet, IPayloadContext context) {
        context.enqueueWork(() -> {
            if (context.player() instanceof ServerPlayer player) OWResurrectionManager.abandon(player);
        });
    }
}
