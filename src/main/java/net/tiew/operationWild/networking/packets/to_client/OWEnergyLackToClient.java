package net.tiew.operationWild.networking.packets.to_client;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import net.tiew.operationWild.OperationWild;
import net.tiew.operationWild.entity.OWEntity;

public record OWEnergyLackToClient(int entityId) implements CustomPacketPayload {

    public static final CustomPacketPayload.Type<OWEnergyLackToClient> TYPE =
            new CustomPacketPayload.Type<>(ResourceLocation.fromNamespaceAndPath(OperationWild.MOD_ID, "ow_energy_lack_to_client"));

    public static final StreamCodec<FriendlyByteBuf, OWEnergyLackToClient> STREAM_CODEC =
            StreamCodec.composite(
                    ByteBufCodecs.INT, OWEnergyLackToClient::entityId,
                    OWEnergyLackToClient::new
            );

    @Override
    public CustomPacketPayload.Type<OWEnergyLackToClient> type() {
        return TYPE;
    }

    public static void handle(OWEnergyLackToClient packet, IPayloadContext context) {
        context.enqueueWork(() -> {
            Entity entity = net.tiew.operationWild.client.OWClientHooks.clientEntity(packet.entityId());
            if (entity instanceof OWEntity owEntity) owEntity.canShowVitalEnergyLack = true;
        });
    }
}
