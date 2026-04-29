package com.cassetteecraft.cassetteecraft.network;

import com.cassetteecraft.cassetteecraft.CassetteCraftMod;
import com.cassetteecraft.cassetteecraft.block.entity.RecordingStudioBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.network.handling.IPayloadContext;

/**
 * Sent by the client when the player uploads an MP3 or finishes recording.
 * Contains the OGG-encoded audio bytes and the track title.
 *
 * Note: For large files (up to 10 MB), NeoForge's packet system splits this
 * across multiple TCP packets automatically. The FriendlyByteBuf writeByteArray
 * writes a VarInt length prefix followed by the raw bytes.
 */
public record UploadAudioPacket(BlockPos pos, String title, byte[] audioBytes)
        implements CustomPacketPayload {

    public static final Type<UploadAudioPacket> TYPE = new Type<>(
            ResourceLocation.fromNamespaceAndPath(CassetteCraftMod.MOD_ID, "upload_audio"));

    public static final StreamCodec<FriendlyByteBuf, UploadAudioPacket> STREAM_CODEC =
            StreamCodec.of(
                    (buf, pkt) -> {
                        buf.writeBlockPos(pkt.pos());
                        buf.writeUtf(pkt.title(), 256);
                        buf.writeByteArray(pkt.audioBytes());
                    },
                    buf -> new UploadAudioPacket(
                            buf.readBlockPos(),
                            buf.readUtf(256),
                            buf.readByteArray(10 * 1024 * 1024) // 10 MB max
                    )
            );

    public static void handle(UploadAudioPacket pkt, IPayloadContext ctx) {
        ctx.enqueueWork(() -> {
            var player = ctx.player();
            var level = player.level();
            if (level.getBlockEntity(pkt.pos()) instanceof RecordingStudioBlockEntity studio) {
                // Validate: player must be within 8 blocks
                if (player.distanceToSqr(pkt.pos().getX(), pkt.pos().getY(), pkt.pos().getZ()) > 64) {
                    return;
                }
                // Validate audio size
                if (pkt.audioBytes().length == 0 || pkt.audioBytes().length > 10 * 1024 * 1024) {
                    return;
                }
                String sanitizedTitle = pkt.title().trim();
                if (sanitizedTitle.isEmpty()) sanitizedTitle = "Unnamed Track";
                if (sanitizedTitle.length() > 64) sanitizedTitle = sanitizedTitle.substring(0, 64);

                studio.receiveAudioData(sanitizedTitle, pkt.audioBytes());
            }
        });
    }

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
