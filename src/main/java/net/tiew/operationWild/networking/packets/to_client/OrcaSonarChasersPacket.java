package net.tiew.operationWild.networking.packets.to_client;

import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import net.tiew.operationWild.OperationWild;
import net.tiew.operationWild.client.OWSpeciesPassivesClient;

import java.util.List;

public record OrcaSonarChasersPacket(List<Integer> chaserIds) implements CustomPacketPayload {

    public static final CustomPacketPayload.Type<OrcaSonarChasersPacket> TYPE =
            new CustomPacketPayload.Type<>(ResourceLocation.fromNamespaceAndPath(OperationWild.MOD_ID, "orca_sonar_chasers"));

    public static final StreamCodec<ByteBuf, OrcaSonarChasersPacket> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.VAR_INT.apply(ByteBufCodecs.list(64)), OrcaSonarChasersPacket::chaserIds,
            OrcaSonarChasersPacket::new);

    @Override
    public CustomPacketPayload.Type<OrcaSonarChasersPacket> type() {
        return TYPE;
    }

    public static void handle(OrcaSonarChasersPacket packet, IPayloadContext context) {
        context.enqueueWork(() -> OWSpeciesPassivesClient.receiveOrcaChasers(packet.chaserIds()));
    }
}
