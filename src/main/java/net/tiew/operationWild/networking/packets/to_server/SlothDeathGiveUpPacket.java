package net.tiew.operationWild.networking.packets.to_server;

import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import net.tiew.operationWild.OperationWild;
import net.tiew.operationWild.entity.misc.SlothDeathRewind;

public record SlothDeathGiveUpPacket(boolean rewind) implements CustomPacketPayload {

    public static final CustomPacketPayload.Type<SlothDeathGiveUpPacket> TYPE =
            new CustomPacketPayload.Type<>(ResourceLocation.fromNamespaceAndPath(OperationWild.MOD_ID, "sloth_death_give_up"));

    public static final StreamCodec<ByteBuf, SlothDeathGiveUpPacket> STREAM_CODEC =
            net.minecraft.network.codec.ByteBufCodecs.BOOL.map(SlothDeathGiveUpPacket::new, SlothDeathGiveUpPacket::rewind);

    @Override
    public CustomPacketPayload.Type<SlothDeathGiveUpPacket> type() {
        return TYPE;
    }

    public static void handle(SlothDeathGiveUpPacket packet, IPayloadContext context) {
        context.enqueueWork(() -> {
            if (!(context.player() instanceof ServerPlayer player)) return;
            if (packet.rewind()) SlothDeathRewind.trigger(player);
            else SlothDeathRewind.giveUp(player);
        });
    }
}
