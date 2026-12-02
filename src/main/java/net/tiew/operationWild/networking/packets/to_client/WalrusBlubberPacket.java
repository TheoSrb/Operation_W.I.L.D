package net.tiew.operationWild.networking.packets.to_client;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import net.tiew.operationWild.OperationWild;
import net.tiew.operationWild.entity.animals.aquatic.WalrusEntity;
import net.tiew.operationWild.entity.blubber.WalrusStuckProjectile;
import org.jetbrains.annotations.Nullable;

public record WalrusBlubberPacket(int entityId, @Nullable WalrusStuckProjectile caught) implements CustomPacketPayload {

    public static final CustomPacketPayload.Type<WalrusBlubberPacket> TYPE =
            new CustomPacketPayload.Type<>(ResourceLocation.fromNamespaceAndPath(OperationWild.MOD_ID, "walrus_blubber"));

    public static final StreamCodec<RegistryFriendlyByteBuf, WalrusBlubberPacket> STREAM_CODEC =
            StreamCodec.of((buf, packet) -> packet.write(buf), WalrusBlubberPacket::read);

    private static WalrusBlubberPacket read(RegistryFriendlyByteBuf buf) {
        int entityId = buf.readVarInt();
        return new WalrusBlubberPacket(entityId, buf.readBoolean() ? WalrusStuckProjectile.read(buf) : null);
    }

    private void write(RegistryFriendlyByteBuf buf) {
        buf.writeVarInt(entityId);
        buf.writeBoolean(caught != null);
        if (caught != null) caught.write(buf);
    }

    @Override
    public CustomPacketPayload.Type<WalrusBlubberPacket> type() {
        return TYPE;
    }

    public static void handle(WalrusBlubberPacket packet, IPayloadContext context) {
        context.enqueueWork(() -> {
            if (!(context.player().level().getEntity(packet.entityId()) instanceof WalrusEntity walrus)) return;
            if (packet.caught() != null) walrus.onProjectileStuck(packet.caught());
            else walrus.clearStuckProjectiles();
        });
    }
}
