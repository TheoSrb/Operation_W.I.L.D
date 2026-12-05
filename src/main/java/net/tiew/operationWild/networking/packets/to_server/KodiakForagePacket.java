package net.tiew.operationWild.networking.packets.to_server;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import net.tiew.operationWild.OperationWild;
import net.tiew.operationWild.entity.animals.terrestrial.KodiakEntity;

public record KodiakForagePacket() implements CustomPacketPayload {

    public static final KodiakForagePacket INSTANCE = new KodiakForagePacket();

    public static final CustomPacketPayload.Type<KodiakForagePacket> TYPE =
            new CustomPacketPayload.Type<>(ResourceLocation.fromNamespaceAndPath(OperationWild.MOD_ID, "kodiak_forage"));

    public static final StreamCodec<FriendlyByteBuf, KodiakForagePacket> STREAM_CODEC = StreamCodec.unit(INSTANCE);

    @Override
    public CustomPacketPayload.Type<KodiakForagePacket> type() {
        return TYPE;
    }

    public static void handle(KodiakForagePacket packet, IPayloadContext context) {
        context.enqueueWork(() -> {
            if (!(context.player() instanceof ServerPlayer player)) return;
            if (!(player.getVehicle() instanceof KodiakEntity kodiak) || kodiak.getControllingPassenger() != player) return;
            if (!kodiak.canPilotAttacks(player)) return;
            kodiak.tryForage(player);
        });
    }
}
