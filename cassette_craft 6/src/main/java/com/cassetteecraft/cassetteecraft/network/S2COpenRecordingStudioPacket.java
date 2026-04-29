package com.cassetteecraft.cassetteecraft.network;

import com.cassetteecraft.cassetteecraft.CassetteCraftMod;
import com.cassetteecraft.cassetteecraft.client.screen.RecordingStudioScreen;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.network.handling.IPayloadContext;

public record S2COpenRecordingStudioPacket(BlockPos pos) implements CustomPacketPayload {

    public static final Type<S2COpenRecordingStudioPacket> TYPE = new Type<>(
            ResourceLocation.fromNamespaceAndPath(CassetteCraftMod.MOD_ID, "s2c_open_recording_studio"));

    public static final StreamCodec<FriendlyByteBuf, S2COpenRecordingStudioPacket> STREAM_CODEC =
            StreamCodec.of(
                    (buf, pkt) -> buf.writeBlockPos(pkt.pos()),
                    buf -> new S2COpenRecordingStudioPacket(buf.readBlockPos())
            );

    public static void handle(S2COpenRecordingStudioPacket pkt, IPayloadContext ctx) {
        ctx.enqueueWork(() -> Minecraft.getInstance().setScreen(new RecordingStudioScreen(pkt.pos())));
    }

    @Override
    public Type<? extends CustomPacketPayload> type() { return TYPE; }
}
