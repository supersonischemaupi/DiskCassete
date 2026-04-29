package com.cassetteecraft.cassetteecraft.network;

import com.cassetteecraft.cassetteecraft.CassetteCraftMod;
import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.handling.IPayloadContext;

public record OpenRecordingStudioScreenPacket(BlockPos pos) implements CustomPacketPayload {

    public static final Type<OpenRecordingStudioScreenPacket> TYPE = new Type<>(
            ResourceLocation.fromNamespaceAndPath(CassetteCraftMod.MOD_ID, "open_recording_studio"));

    public static final StreamCodec<FriendlyByteBuf, OpenRecordingStudioScreenPacket> STREAM_CODEC =
            StreamCodec.of(
                    (buf, pkt) -> buf.writeBlockPos(pkt.pos()),
                    buf -> new OpenRecordingStudioScreenPacket(buf.readBlockPos())
            );

    public static void handle(OpenRecordingStudioScreenPacket pkt, IPayloadContext ctx) {
        ctx.enqueueWork(() -> {
            PacketDistributor.sendToPlayer(
                    (net.minecraft.server.level.ServerPlayer) ctx.player(),
                    new S2COpenRecordingStudioPacket(pkt.pos()));
        });
    }

    @Override
    public Type<? extends CustomPacketPayload> type() { return TYPE; }
}
