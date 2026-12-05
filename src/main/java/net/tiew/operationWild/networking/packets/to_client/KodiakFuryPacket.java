package net.tiew.operationWild.networking.packets.to_client;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import net.tiew.operationWild.OperationWild;

public record KodiakFuryPacket(int entityId, int attackId, int ms) implements CustomPacketPayload {

    public static final CustomPacketPayload.Type<KodiakFuryPacket> TYPE =
            new CustomPacketPayload.Type<>(ResourceLocation.fromNamespaceAndPath(OperationWild.MOD_ID, "kodiak_fury"));

    public static final StreamCodec<FriendlyByteBuf, KodiakFuryPacket> STREAM_CODEC =
            StreamCodec.composite(
                    ByteBufCodecs.VAR_INT, KodiakFuryPacket::entityId,
                    ByteBufCodecs.VAR_INT, KodiakFuryPacket::attackId,
                    ByteBufCodecs.VAR_INT, KodiakFuryPacket::ms,
                    KodiakFuryPacket::new
            );

    @Override
    public CustomPacketPayload.Type<KodiakFuryPacket> type() {
        return TYPE;
    }

    public static void handle(KodiakFuryPacket packet, IPayloadContext context) {
        context.enqueueWork(() -> net.tiew.operationWild.entity.attacks.OWAttackLogic.shortenCooldown(packet.entityId(), packet.attackId(), packet.ms()));
    }
}
