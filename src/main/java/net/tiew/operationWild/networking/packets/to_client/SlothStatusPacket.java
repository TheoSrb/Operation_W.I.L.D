package net.tiew.operationWild.networking.packets.to_client;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import net.tiew.operationWild.OperationWild;

public record SlothStatusPacket(int entityId, int kind, int ticks, String skin) implements CustomPacketPayload {

    public static final CustomPacketPayload.Type<SlothStatusPacket> TYPE =
            new CustomPacketPayload.Type<>(ResourceLocation.fromNamespaceAndPath(OperationWild.MOD_ID, "sloth_status"));

    public static final StreamCodec<FriendlyByteBuf, SlothStatusPacket> STREAM_CODEC =
            StreamCodec.composite(
                    ByteBufCodecs.VAR_INT, SlothStatusPacket::entityId,
                    ByteBufCodecs.VAR_INT, SlothStatusPacket::kind,
                    ByteBufCodecs.VAR_INT, SlothStatusPacket::ticks,
                    ByteBufCodecs.STRING_UTF8, SlothStatusPacket::skin,
                    SlothStatusPacket::new
            );

    @Override
    public CustomPacketPayload.Type<SlothStatusPacket> type() {
        return TYPE;
    }

    public static void handle(SlothStatusPacket packet, IPayloadContext context) {
        context.enqueueWork(() -> net.tiew.operationWild.client.SlothStatusClient.receive(packet.entityId(), packet.kind(), packet.ticks(), packet.skin()));
    }
}
