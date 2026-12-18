package net.tiew.operationWild.networking.packets.to_server;

import net.minecraft.core.UUIDUtil;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import net.tiew.operationWild.OperationWild;
import net.tiew.operationWild.entity.resurrection.OWResurrectionManager;
import net.tiew.operationWild.networking.OWNetworkHandler;
import net.tiew.operationWild.networking.packets.to_client.RitualStartResultPacket;

import java.util.UUID;

public record StartRitualPacket(UUID soulId) implements CustomPacketPayload {

    public static final CustomPacketPayload.Type<StartRitualPacket> TYPE =
            new CustomPacketPayload.Type<>(ResourceLocation.fromNamespaceAndPath(OperationWild.MOD_ID, "start_ritual"));

    public static final StreamCodec<FriendlyByteBuf, StartRitualPacket> STREAM_CODEC = StreamCodec.composite(
            UUIDUtil.STREAM_CODEC, StartRitualPacket::soulId,
            StartRitualPacket::new
    );

    @Override
    public CustomPacketPayload.Type<StartRitualPacket> type() {
        return TYPE;
    }

    public static void handle(StartRitualPacket packet, IPayloadContext context) {
        context.enqueueWork(() -> {
            if (!(context.player() instanceof ServerPlayer player)) return;
            String denial = OWResurrectionManager.tryStart(player, packet.soulId());
            OWNetworkHandler.sendToClient(new RitualStartResultPacket(denial == null, denial == null ? "" : denial), player);
        });
    }
}
