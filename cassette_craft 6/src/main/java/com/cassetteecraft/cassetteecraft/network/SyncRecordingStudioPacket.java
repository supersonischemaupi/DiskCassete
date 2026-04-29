package com.cassetteecraft.cassetteecraft.network;

import com.cassetteecraft.cassetteecraft.CassetteCraftMod;
import com.cassetteecraft.cassetteecraft.block.entity.RecordingStudioBlockEntity;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.network.handling.IPayloadContext;

// ============================================================================
// S→C: Sync Recording Studio state to client
// ============================================================================
public record SyncRecordingStudioPacket(
        BlockPos pos,
        boolean diskReady,
        boolean isEncoding,
        int encodeProgress,
        int encodeDuration,
        String pendingTitle
) implements CustomPacketPayload {

    public static final Type<SyncRecordingStudioPacket> TYPE = new Type<>(
            ResourceLocation.fromNamespaceAndPath(CassetteCraftMod.MOD_ID, "sync_recording_studio"));

    public static final StreamCodec<FriendlyByteBuf, SyncRecordingStudioPacket> STREAM_CODEC =
            StreamCodec.of(
                    (buf, pkt) -> {
                        buf.writeBlockPos(pkt.pos());
                        buf.writeBoolean(pkt.diskReady());
                        buf.writeBoolean(pkt.isEncoding());
                        buf.writeInt(pkt.encodeProgress());
                        buf.writeInt(pkt.encodeDuration());
                        buf.writeUtf(pkt.pendingTitle(), 256);
                    },
                    buf -> new SyncRecordingStudioPacket(
                            buf.readBlockPos(),
                            buf.readBoolean(),
                            buf.readBoolean(),
                            buf.readInt(),
                            buf.readInt(),
                            buf.readUtf(256)
                    )
            );

    public static void handle(SyncRecordingStudioPacket pkt, IPayloadContext ctx) {
        ctx.enqueueWork(() -> {
            var level = Minecraft.getInstance().level;
            if (level == null) return;
            if (level.getBlockEntity(pkt.pos()) instanceof RecordingStudioBlockEntity studio) {
                studio.encodeProgress = pkt.encodeProgress();
                studio.encodeDuration = pkt.encodeDuration();
                // Client doesn't need the full audio bytes, just the UI state
            }
        });
    }

    @Override
    public Type<? extends CustomPacketPayload> type() { return TYPE; }
}
