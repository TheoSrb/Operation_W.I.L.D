package net.tiew.operationWild.networking.packets.to_server;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import net.tiew.operationWild.OperationWild;
import net.tiew.operationWild.entity.misc.GrapplingHookEntity;

public record ReleaseGrapplingHookPacket() implements CustomPacketPayload {

    public static final CustomPacketPayload.Type<ReleaseGrapplingHookPacket> TYPE =
            new CustomPacketPayload.Type<>(ResourceLocation.fromNamespaceAndPath(OperationWild.MOD_ID, "release_grappling_hook"));

    public static final StreamCodec<FriendlyByteBuf, ReleaseGrapplingHookPacket> STREAM_CODEC =
            StreamCodec.unit(new ReleaseGrapplingHookPacket());

    @Override
    public CustomPacketPayload.Type<ReleaseGrapplingHookPacket> type() {
        return TYPE;
    }

    public static void handle(ReleaseGrapplingHookPacket packet, IPayloadContext context) {
        context.enqueueWork(() -> {
            GrapplingHookEntity hook = GrapplingHookEntity.activeOf(context.player());
            if (hook != null && hook.isAnchored()) hook.letGo();
        });
    }
}
