package net.tiew.operationWild.networking.packets.to_server;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import net.tiew.operationWild.OperationWild;
import net.tiew.operationWild.entity.animals.aquatic.SpiderCrabEntity;

public record SpiderCrabJumpPacket() implements CustomPacketPayload {

    public static final SpiderCrabJumpPacket INSTANCE = new SpiderCrabJumpPacket();

    public static final CustomPacketPayload.Type<SpiderCrabJumpPacket> TYPE =
            new CustomPacketPayload.Type<>(ResourceLocation.fromNamespaceAndPath(OperationWild.MOD_ID, "spider_crab_jump"));

    public static final StreamCodec<FriendlyByteBuf, SpiderCrabJumpPacket> STREAM_CODEC = StreamCodec.unit(INSTANCE);

    @Override
    public CustomPacketPayload.Type<SpiderCrabJumpPacket> type() {
        return TYPE;
    }

    public static void handle(SpiderCrabJumpPacket packet, IPayloadContext context) {
        context.enqueueWork(() -> {
            if (!(context.player() instanceof ServerPlayer player)) return;
            if (!(player.getVehicle() instanceof SpiderCrabEntity spiderCrab) || spiderCrab.getControllingPassenger() != player) return;
            if (!spiderCrab.canPilotAttacks(player)) return;
            spiderCrab.beginSeabedJump(player);
        });
    }
}
