package net.tiew.operationWild.networking.packets.to_client;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import net.tiew.operationWild.OperationWild;

public record ElectricMaceShockPacket(int attackerId, int targetId) implements CustomPacketPayload {

    public static final CustomPacketPayload.Type<ElectricMaceShockPacket> TYPE =
            new CustomPacketPayload.Type<>(ResourceLocation.fromNamespaceAndPath(OperationWild.MOD_ID, "electric_mace_shock"));

    public static final StreamCodec<FriendlyByteBuf, ElectricMaceShockPacket> STREAM_CODEC =
            StreamCodec.composite(
                    ByteBufCodecs.VAR_INT, ElectricMaceShockPacket::attackerId,
                    ByteBufCodecs.VAR_INT, ElectricMaceShockPacket::targetId,
                    ElectricMaceShockPacket::new
            );

    @Override
    public CustomPacketPayload.Type<ElectricMaceShockPacket> type() {
        return TYPE;
    }

    public static void handle(ElectricMaceShockPacket packet, IPayloadContext context) {
        context.enqueueWork(() -> net.tiew.operationWild.client.JellyfishLightningRenderer.addMaceShock(packet.attackerId(), packet.targetId()));
    }
}
