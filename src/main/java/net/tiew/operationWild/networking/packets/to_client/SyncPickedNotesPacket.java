package net.tiew.operationWild.networking.packets.to_client;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import net.tiew.operationWild.OperationWild;
import net.tiew.operationWild.note.OWPickedNotes;

import java.util.List;

public record SyncPickedNotesPacket(List<String> notes) implements CustomPacketPayload {

    public static final Type<SyncPickedNotesPacket> TYPE =
            new Type<>(ResourceLocation.fromNamespaceAndPath(OperationWild.MOD_ID, "sync_picked_notes"));

    public static final StreamCodec<RegistryFriendlyByteBuf, SyncPickedNotesPacket> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.STRING_UTF8.apply(ByteBufCodecs.list()), SyncPickedNotesPacket::notes,
            SyncPickedNotesPacket::new);

    @Override
    public Type<SyncPickedNotesPacket> type() {
        return TYPE;
    }

    public static void handle(SyncPickedNotesPacket packet, IPayloadContext context) {
        context.enqueueWork(() -> OWPickedNotes.receive(packet.notes()));
    }
}
