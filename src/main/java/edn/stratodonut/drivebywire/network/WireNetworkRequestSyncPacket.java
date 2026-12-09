package edn.stratodonut.drivebywire.network;

import edn.stratodonut.drivebywire.DriveByWireMod;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.handling.IPayloadContext;

public record WireNetworkRequestSyncPacket(long knownVersion) implements CustomPacketPayload {
    public static final long FORCE_SYNC_VERSION = -1L;
    public static final Type<WireNetworkRequestSyncPacket> TYPE = new Type<>(DriveByWireMod.asResource("wire_network_request_sync"));
    public static final StreamCodec<ByteBuf, WireNetworkRequestSyncPacket> STREAM_CODEC = StreamCodec.composite(
        ByteBufCodecs.VAR_LONG, WireNetworkRequestSyncPacket::knownVersion,
        WireNetworkRequestSyncPacket::new
    );

    @Override
    public Type<WireNetworkRequestSyncPacket> type() {
        return TYPE;
    }

    public static void handle(final WireNetworkRequestSyncPacket payload, final IPayloadContext context) {
        if (!(context.player() instanceof final ServerPlayer player)) {
            return;
        }

        if (payload.knownVersion() == FORCE_SYNC_VERSION) {
            WireNetworkFullSyncPacket.sendTo(player);
            return;
        }
        WireNetworkFullSyncPacket.sendIfOutdated(player, payload.knownVersion());
    }
}
